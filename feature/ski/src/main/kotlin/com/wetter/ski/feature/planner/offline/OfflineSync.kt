package com.wetter.ski.feature.planner.offline

import android.content.Context
import androidx.core.content.edit
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.wetter.ski.core.host.ConsentProvider
import com.wetter.ski.core.host.ConsentPurpose
import com.wetter.ski.feature.planner.conditions.ConditionsAlertWorker
import com.wetter.ski.feature.planner.data.PlannerRepository
import com.wetter.ski.feature.planner.data.PlannerSettings
import com.wetter.ski.feature.planner.data.PlannerStore
import com.wetter.ski.feature.planner.data.Resort
import com.wetter.ski.feature.planner.data.SkiAreaHit
import com.wetter.ski.feature.planner.data.SkiAreaSearchRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import java.util.concurrent.TimeUnit

/** The places a user saved: the trip's resort, the favourites and the ski areas picked in the search. */
fun PlannerSettings.savedPlaceIds(): Set<String> =
    setOfNotNull(trip?.resortId) + favourites + pickedSkiAreas.keys

/**
 * Keeps the saved places' data on the device for the mountain, where the connection is often bad: right after a place
 * is saved, then once a day. The map terrain of saved areas follows on Wi-Fi; the snow and safety alerts are checked
 * every few hours.
 */
class OfflineSync(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("ski_offline", Context.MODE_PRIVATE)
    private val synced = MutableStateFlow(prefs.getLong(KEY_LAST_SYNC, 0L).takeIf { it > 0 })

    /** When the saved places' data was last brought up to date (epoch millis); null before the first time. */
    val lastSync: StateFlow<Long?> = synced.asStateFlow()

    /** [placesChanged]: a place was just saved, so its data is loaded now rather than with the next daily run. */
    fun schedule(placesChanged: Boolean) = withWorkManager { work ->
        val online = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
        work.enqueueUniquePeriodicWork(
            DAILY,
            ExistingPeriodicWorkPolicy.KEEP,
            // the first daily run a day later: the one-off run below covers now
            PeriodicWorkRequestBuilder<OfflineSyncWorker>(1, TimeUnit.DAYS).setConstraints(online)
                .setInitialDelay(1, TimeUnit.DAYS).build(),
        )
        // snow and safety alerts: forecasts change through the day
        work.enqueueUniquePeriodicWork(
            ALERTS,
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<ConditionsAlertWorker>(ALERT_CHECK_HOURS, TimeUnit.HOURS)
                .setConstraints(online).build(),
        )
        work.enqueueUniqueWork(
            NOW,
            if (placesChanged) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP,
            OneTimeWorkRequestBuilder<OfflineSyncWorker>().setConstraints(online).build(),
        )
    }

    internal fun scheduleMapDownload() = withWorkManager { work ->
        val wifi = Constraints.Builder().setRequiredNetworkType(NetworkType.UNMETERED).build()
        // behind a running download, which may not have the newest place yet
        work.enqueueUniqueWork(
            MAPS,
            ExistingWorkPolicy.APPEND_OR_REPLACE,
            OneTimeWorkRequestBuilder<OfflineMapWorker>().setConstraints(wifi).build(),
        )
    }

    internal fun markSynced(atMillis: Long) {
        prefs.edit { putLong(KEY_LAST_SYNC, atMillis) }
        synced.value = atMillis
    }

    /** WorkManager is not set up in previews and Robolectric tests. */
    private fun withWorkManager(block: (WorkManager) -> Unit) {
        runCatching { WorkManager.getInstance(appContext) }.getOrNull()?.let(block)
    }

    private companion object {
        const val KEY_LAST_SYNC = "last_sync"
        const val DAILY = "offline_sync_daily"
        const val NOW = "offline_sync_now"
        const val MAPS = "offline_maps"
        const val ALERTS = "conditions_alerts"
        const val ALERT_CHECK_HOURS = 6L
    }
}

/** The saved resorts that have a 3D map. */
internal fun PlannerRepository.savedMapResorts(settings: PlannerSettings): List<Resort> =
    settings.savedPlaceIds().mapNotNull(::resort).filter { it.mapArea != null }

/**
 * Brings the picked ski areas up to date (snow, lifts, temperature); their API answers stay in the HTTP cache, the
 * areas themselves in the settings.
 */
class OfflineSyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params), KoinComponent {
    override suspend fun doWork(): Result {
        val store = get<PlannerStore>()
        val search = get<SkiAreaSearchRepository>()
        val sync = get<OfflineSync>()
        val picked = store.settings.value.pickedSkiAreas.values
        val fresh = picked.mapNotNull { area ->
            search.details(SkiAreaHit(area.id, area.name, area.countryName, area.distanceKm), null, null)
        }
        if (fresh.isNotEmpty()) {
            store.update { settings ->
                // only areas still saved: one may have been removed meanwhile
                settings.copy(
                    pickedSkiAreas = settings.pickedSkiAreas + fresh.filter { it.id in settings.pickedSkiAreas }
                        .associateBy { it.id },
                )
            }
        }
        if (fresh.size < picked.size && runAttemptCount < MAX_ATTEMPTS) return Result.retry()
        sync.markSynced(System.currentTimeMillis())
        if (get<PlannerRepository>().savedMapResorts(store.settings.value).isNotEmpty()) sync.scheduleMapDownload()
        return Result.success()
    }
}

/** A few attempts with WorkManager's backoff; a place the API no longer knows must not keep the job running. */
private const val MAX_ATTEMPTS = 3

/** Downloads the terrain and fonts of the saved resorts' map areas, once the user allowed the map services. */
class OfflineMapWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params), KoinComponent {
    override suspend fun doWork(): Result {
        if (!get<ConsentProvider>().state.value.allows(ConsentPurpose.MAP_SERVICES)) return Result.success()
        val areas = get<PlannerRepository>().savedMapResorts(get<PlannerStore>().settings.value)
            .mapNotNull { it.mapArea }
            .toSet()
        val urls = OfflineMapTiles.urls(areas)
        val stored = get<MapTileCache>().prefetch(urls)
        return if (stored < urls.size && runAttemptCount < MAX_ATTEMPTS) Result.retry() else Result.success()
    }
}
