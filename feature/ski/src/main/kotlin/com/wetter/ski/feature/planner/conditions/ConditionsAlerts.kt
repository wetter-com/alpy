package com.wetter.ski.feature.planner.conditions

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.ShortDateFormat
import com.wetter.ski.feature.planner.data.PlannerRepository
import com.wetter.ski.feature.planner.data.PlannerSettings
import com.wetter.ski.feature.planner.data.PlannerStore
import com.wetter.ski.feature.planner.data.Resort
import com.wetter.ski.feature.planner.offline.savedPlaceIds
import com.wetter.ski.feature.planner.widget.PlannerWidgets
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Checks the saved resorts a few times a day and sends each snow and safety alert once: the powder alarm for every
 * saved resort; wind holds, avalanche danger and weather warnings for the trip's resort around the trip.
 */
class ConditionsAlertWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params),
    KoinComponent {
    override suspend fun doWork(): Result {
        val settings = get<PlannerStore>().settings.value
        val planner = get<PlannerRepository>()
        val repository = get<ConditionsRepository>()
        val alerts = ConditionsAlerts(applicationContext)
        val today = LocalDate.now()
        if (settings.powderAlerts) {
            settings.savedPlaceIds().mapNotNull(planner::resort).take(MAX_RESORTS).forEach { resort ->
                repository.forecast(resort)?.powder(today)?.let { alerts.powder(resort, it) }
            }
        }
        val trip = settings.trip
        val day = alertDay(settings, today)
        val resort = trip?.let { planner.resort(it.resortId) }
        if (settings.safetyAlerts && day != null && resort != null) {
            repository.forecast(resort)?.windHolds(day, resort.lifts)?.maxByOrNull { it.maxGustKmh }?.let {
                alerts.wind(resort, it)
            }
            val safety = repository.safety(resort)
            safety.avalancheLevel?.takeIf { it >= AVALANCHE_ALERT_LEVEL }?.let { alerts.avalanche(resort, it, today) }
            safety.warnings.filter { it.severity >= WARNING_ALERT_SEVERITY }.forEach { alerts.warning(resort, it) }
        }
        alerts.forgetOld(today)
        return Result.success()
    }

    private companion object {
        const val MAX_RESORTS = 8
        const val AVALANCHE_ALERT_LEVEL = 3
        const val WARNING_ALERT_SEVERITY = 2
    }
}

/**
 * The trip day the safety alerts look at: today or tomorrow, as long as it is a trip day. Null outside the trip, so
 * nobody gets wind alerts for a resort weeks before going there.
 */
fun alertDay(settings: PlannerSettings, today: LocalDate): LocalDate? {
    val trip = settings.trip ?: return null
    val lastDay = trip.startDate.plusDays(trip.days - 1L)
    return listOf(today, today.plusDays(1)).firstOrNull { !it.isBefore(trip.startDate) && !it.isAfter(lastDay) }
}

/** Posts the alerts on their own channel, each at most once (remembered for two weeks). */
class ConditionsAlerts(private val context: Context) {
    private val prefs = context.getSharedPreferences("ski_alerts", Context.MODE_PRIVATE)

    fun powder(resort: Resort, alert: PowderAlert) = post(
        key = "powder:${resort.id}:${alert.peakDate}",
        resort = resort,
        title = context.getString(R.string.ski_planner_alert_powder_title, resort.name),
        text = context.getString(
            R.string.ski_planner_alert_powder_text,
            alert.totalCm,
            alert.peakDate.format(ShortDateFormat),
        ),
    )

    fun wind(resort: Resort, hold: WindHold) = post(
        key = "wind:${resort.id}:${hold.date}",
        resort = resort,
        title = context.getString(R.string.ski_planner_alert_wind_title, resort.name),
        text = hold.date.format(ShortDateFormat) + ": " + context.getString(
            R.string.ski_planner_wind_period,
            hold.from.format(TIME),
            hold.until.format(TIME),
            hold.maxGustKmh,
        ) + ". " + context.getString(
            if (hold.risk == WindRisk.MOST_LIFTS) {
                R.string.ski_planner_wind_most_lifts
            } else {
                R.string.ski_planner_wind_some_lifts
            },
        ),
    )

    fun avalanche(resort: Resort, level: Int, today: LocalDate) = post(
        key = "avalanche:${resort.id}:$today:$level",
        resort = resort,
        title = context.getString(R.string.ski_planner_alert_avalanche_title, level, resort.name),
        text = context.getString(R.string.ski_planner_avalanche_advice_high),
    )

    fun warning(resort: Resort, warning: WeatherWarning) = post(
        key = "warning:${resort.id}:${warning.id}",
        resort = resort,
        title = context.getString(R.string.ski_planner_alert_warning_title, resort.name),
        text = warning.headline,
    )

    /** Keys older than two weeks are dropped; the days they were about are over. */
    fun forgetOld(today: LocalDate) {
        val keep = sent().filter { entry ->
            entry.substringAfterLast('@').toLongOrNull()?.let { today.toEpochDay() - it <= REMEMBER_DAYS } ?: false
        }.toSet()
        prefs.edit { putStringSet(KEY_SENT, keep) }
    }

    private fun sent(): Set<String> = prefs.getStringSet(KEY_SENT, null).orEmpty()

    private fun post(key: String, resort: Resort, title: String, text: String) {
        if (sent().any { it.substringBeforeLast('@') == key }) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        createChannel(context)
        val notification = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(android.R.drawable.stat_sys_warning)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(
                PlannerWidgets.openApp(context, PlannerWidgets.resortDestination(resort.id), key.hashCode())
            )
            .setAutoCancel(true)
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(key.hashCode(), notification) }
        prefs.edit { putStringSet(KEY_SENT, sent() + "$key@${LocalDate.now().toEpochDay()}") }
    }

    companion object {
        const val CHANNEL = "ski_alerts"
        private const val KEY_SENT = "sent"
        private const val REMEMBER_DAYS = 14
        private val TIME: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

        fun createChannel(context: Context) {
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(
                    CHANNEL,
                    context.getString(R.string.ski_planner_alerts_channel),
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply { description = context.getString(R.string.ski_planner_alerts_channel_desc) },
            )
        }
    }
}
