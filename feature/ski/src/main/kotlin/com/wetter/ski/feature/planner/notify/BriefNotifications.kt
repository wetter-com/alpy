package com.wetter.ski.feature.planner.notify

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.data.ChangeVerdict
import com.wetter.ski.feature.planner.data.MockPlannerRepository
import com.wetter.ski.feature.planner.data.PlannerSettings
import com.wetter.ski.feature.planner.data.PlannerStore
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

/**
 * Evening brief (19:00) and morning update (06:30) notifications (journey O3, O9, O12).
 * The morning update is readable right in the notification: only what changed overnight.
 */
object BriefNotifications {
    const val EXTRA_DESTINATION = "planner_destination"
    val EVENING_TIME: LocalTime = LocalTime.parse("19:00")
    val MORNING_TIME: LocalTime = LocalTime.parse("06:30")
    private const val EVENING_NOTIFICATION_ID = 1901
    private const val MORNING_NOTIFICATION_ID = 630
    const val DESTINATION_EVENING = "evening_brief"
    const val DESTINATION_MORNING = "morning_update"
    private const val CHANNEL_EVENING = "evening_brief"
    private const val CHANNEL_MORNING = "morning_update"

    /** Evening brief: only when tomorrow is a ski day of the trip. Morning update: only on ski days. */
    fun isDue(s: PlannerSettings, evening: Boolean, today: LocalDate): Boolean {
        val trip = s.trip ?: return false
        val day = if (evening) today.plusDays(1) else today
        return !day.isBefore(trip.startDate) && !day.isAfter(trip.startDate.plusDays(trip.days - 1L))
    }

    /** Time from [now] to the next [at] in the device's time zone (stays on the wall-clock time across DST). */
    fun delayUntil(at: LocalTime, now: ZonedDateTime): Duration {
        var next = now.with(at).withSecond(0).withNano(0)
        if (!next.isAfter(now)) next = next.plusDays(1)
        return Duration.between(now, next)
    }

    fun createChannels(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(
                CHANNEL_EVENING,
                context.getString(R.string.ski_planner_notify_channel_evening),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.ski_planner_notify_channel_evening_desc)
            }
        )
        nm.createNotificationChannel(
            NotificationChannel(
                CHANNEL_MORNING,
                context.getString(R.string.ski_planner_notify_channel_morning),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.ski_planner_notify_channel_morning_desc)
            }
        )
    }

    @Suppress("LongMethod") // permission check, two notification styles and their texts
    fun post(context: Context, evening: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        createChannels(context)
        val store = PlannerStore(context)
        val repo = MockPlannerRepository { store.settings.value.pickedSkiAreas.values }
        val resortId = store.settings.value.trip?.resortId ?: repo.resorts().first().id
        val resort = repo.resort(resortId) ?: repo.resorts().first()
        val (title, text, big) = if (evening) {
            val b = repo.eveningBrief(resort.id)
            Triple(
                context.getString(R.string.ski_planner_notify_evening_title, resort.name, b.bestFrom, b.bestTo),
                context.getString(R.string.ski_planner_notify_evening_text, b.firstLift, b.leaveBy),
                b.steps.joinToString("\n") { "${it.time}  ${it.title}" } +
                    "\n" + b.highlights.joinToString(" · ") { it.text },
            )
        } else {
            val m = repo.morningUpdate(resort.id)
            val lines = m.changes.joinToString("\n") { c ->
                val change = if (c.from.isNotEmpty()) "${c.from} → ${c.to}" else c.note.orEmpty()
                "${c.title}: $change (${c.verdict.label(context)})"
            }
            Triple(
                context.getString(
                    if (m.planStillHolds) {
                        R.string.ski_planner_notify_plan_holds
                    } else {
                        R.string.ski_planner_notify_plan_changed
                    },
                ),
                context.getString(R.string.ski_planner_notify_morning_text, m.summary, m.leaveBy),
                lines
            )
        }
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
            putExtra(EXTRA_DESTINATION, if (evening) DESTINATION_EVENING else DESTINATION_MORNING)
            // SINGLE_TOP: a running app gets onNewIntent and keeps its tabs and map instead of being recreated
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pending = launch?.let {
            PendingIntent.getActivity(
                context,
                if (evening) 1 else 2,
                it,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
        }
        val notification = NotificationCompat.Builder(context, if (evening) CHANNEL_EVENING else CHANNEL_MORNING)
            .setSmallIcon(android.R.drawable.ic_menu_today)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText("$text\n$big"))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(
            context
        ).notify(if (evening) EVENING_NOTIFICATION_ID else MORNING_NOTIFICATION_ID, notification)
    }

    private fun ChangeVerdict.label(context: Context) = context.getString(
        when (this) {
            ChangeVerdict.BETTER -> R.string.ski_planner_notify_verdict_better
            ChangeVerdict.LATER -> R.string.ski_planner_notify_verdict_later
            ChangeVerdict.WORSE -> R.string.ski_planner_notify_verdict_worse
            ChangeVerdict.WATCH -> R.string.ski_planner_notify_verdict_watch
        }
    )
}

class BriefWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val evening = inputData.getBoolean(KEY_EVENING, true)
        if (inputData.getBoolean(KEY_TEST, false)) {
            BriefNotifications.post(applicationContext, evening)
            return Result.success()
        }
        val settings = PlannerStore(applicationContext).settings.value
        if (BriefNotifications.isDue(
                settings,
                evening,
                LocalDate.now()
            )
        ) {
            BriefNotifications.post(applicationContext, evening)
        }
        // chain the next run at the exact time (a 24 h periodic job drifts and keeps stale enqueue times)
        if (if (evening) settings.eveningBrief else settings.morningUpdate) {
            BriefScheduler(applicationContext).scheduleNext(evening, afterCurrent = true)
        }
        return Result.success()
    }

    companion object {
        const val KEY_EVENING = "evening"
        const val KEY_TEST = "test"
    }
}

/** Schedules the daily notifications with WorkManager. */
class BriefScheduler(private val context: Context) {

    fun apply(evening: Boolean, morning: Boolean) {
        val wm = WorkManager.getInstance(context)
        if (evening) scheduleNext(evening = true, afterCurrent = false) else wm.cancelUniqueWork(EVENING)
        if (morning) scheduleNext(evening = false, afterCurrent = false) else wm.cancelUniqueWork(MORNING)
    }

    /** Test buttons in Profile: post right away, whatever the trip dates. */
    fun sendNow(evening: Boolean) {
        WorkManager.getInstance(context).enqueue(
            OneTimeWorkRequestBuilder<BriefWorker>().setInputData(
                Data.Builder().putBoolean(
                    BriefWorker.KEY_EVENING,
                    evening
                ).putBoolean(BriefWorker.KEY_TEST, true).build(),
            ).build(),
        )
    }

    /**
     * One run at the next 19:00 / 06:30. [afterCurrent] is used by the running worker itself: the next run is
     * appended behind it instead of replacing (and so cancelling) the work that is still finishing.
     */
    fun scheduleNext(evening: Boolean, afterCurrent: Boolean) {
        val at = if (evening) BriefNotifications.EVENING_TIME else BriefNotifications.MORNING_TIME
        val request = OneTimeWorkRequestBuilder<BriefWorker>()
            .setInitialDelay(BriefNotifications.delayUntil(at, ZonedDateTime.now()).toMillis(), TimeUnit.MILLISECONDS)
            .setInputData(Data.Builder().putBoolean(BriefWorker.KEY_EVENING, evening).build())
            .build()
        val wm = WorkManager.getInstance(context)
        LEGACY_PERIODIC.forEach(wm::cancelUniqueWork) // the old 24 h periodic jobs of earlier builds
        wm.enqueueUniqueWork(
            if (evening) EVENING else MORNING,
            if (afterCurrent) ExistingWorkPolicy.APPEND_OR_REPLACE else ExistingWorkPolicy.REPLACE,
            request,
        )
    }

    private companion object {
        const val EVENING = "brief_evening"
        const val MORNING = "brief_morning"
        val LEGACY_PERIODIC = listOf("evening_brief", "morning_update")
    }
}
