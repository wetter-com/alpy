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
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.wetter.ski.feature.planner.data.ChangeVerdict
import com.wetter.ski.feature.planner.data.MockPlannerRepository
import com.wetter.ski.feature.planner.data.PlannerStore
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

/**
 * Evening brief (19:00) and morning update (06:30) notifications (journey O3, O9, O12).
 * The morning update is readable right in the notification: only what changed overnight.
 */
object BriefNotifications {
    const val EXTRA_DESTINATION = "planner_destination"
    const val DESTINATION_EVENING = "evening_brief"
    const val DESTINATION_MORNING = "morning_update"
    private const val CHANNEL_EVENING = "evening_brief"
    private const val CHANNEL_MORNING = "morning_update"

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CHANNEL_EVENING, "Evening brief", NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = "Where to ski tomorrow, when to start and why · every evening at 19:00"
        })
        nm.createNotificationChannel(NotificationChannel(CHANNEL_MORNING, "Morning update", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Only what changed overnight · every ski morning at 06:30"
        })
    }

    fun post(context: Context, evening: Boolean) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        createChannels(context)
        val repo = MockPlannerRepository()
        val resortId = PlannerStore(context).settings.value.trip?.resortId ?: repo.resorts().first().id
        val resort = repo.resort(resortId) ?: repo.resorts().first()
        val (title, text, big) = if (evening) {
            val b = repo.eveningBrief(resort.id)
            Triple(
                "Tomorrow: ${resort.name}, best ${b.bestFrom} to ${b.bestTo}",
                "First lift ${b.firstLift} · leave by ${b.leaveBy}",
                b.steps.joinToString("\n") { "${it.time}  ${it.title}" } + "\n" + b.highlights.joinToString(" · ") { it.text },
            )
        } else {
            val m = repo.morningUpdate(resort.id)
            val lines = m.changes.joinToString("\n") { c ->
                val change = if (c.from.isNotEmpty()) "${c.from} → ${c.to}" else c.note.orEmpty()
                "${c.title}: $change (${c.verdict.label()})"
            }
            Triple(if (m.planStillHolds) "Your plan still holds" else "Your plan changed", "${m.summary} · leave by ${m.leaveBy}", lines)
        }
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
            putExtra(EXTRA_DESTINATION, if (evening) DESTINATION_EVENING else DESTINATION_MORNING)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = launch?.let { PendingIntent.getActivity(context, if (evening) 1 else 2, it, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT) }
        val notification = NotificationCompat.Builder(context, if (evening) CHANNEL_EVENING else CHANNEL_MORNING)
            .setSmallIcon(android.R.drawable.ic_menu_today)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText("$text\n$big"))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(if (evening) 1901 else 630, notification)
    }

    private fun ChangeVerdict.label() = when (this) {
        ChangeVerdict.BETTER -> "better"; ChangeVerdict.LATER -> "later"; ChangeVerdict.WORSE -> "worse"; ChangeVerdict.WATCH -> "watch"
    }
}

class BriefWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        BriefNotifications.post(applicationContext, evening = inputData.getBoolean(KEY_EVENING, true))
        return Result.success()
    }

    companion object { const val KEY_EVENING = "evening" }
}

/** Schedules the daily notifications with WorkManager. */
class BriefScheduler(private val context: Context) {

    fun apply(evening: Boolean, morning: Boolean) {
        schedule("evening_brief", enabled = evening, at = LocalTime.of(19, 0), isEvening = true)
        schedule("morning_update", enabled = morning, at = LocalTime.of(6, 30), isEvening = false)
    }

    fun sendNow(evening: Boolean) {
        WorkManager.getInstance(context).enqueue(
            OneTimeWorkRequestBuilder<BriefWorker>().setInputData(Data.Builder().putBoolean(BriefWorker.KEY_EVENING, evening).build()).build(),
        )
    }

    private fun schedule(name: String, enabled: Boolean, at: LocalTime, isEvening: Boolean) {
        val wm = WorkManager.getInstance(context)
        if (!enabled) { wm.cancelUniqueWork(name); return }
        val now = LocalDateTime.now()
        var next = now.toLocalDate().atTime(at)
        if (!next.isAfter(now)) next = next.plusDays(1)
        val request = PeriodicWorkRequestBuilder<BriefWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(Duration.between(now, next).toMinutes(), TimeUnit.MINUTES)
            .setInputData(Data.Builder().putBoolean(BriefWorker.KEY_EVENING, isEvening).build())
            .build()
        wm.enqueueUniquePeriodicWork(name, ExistingPeriodicWorkPolicy.UPDATE, request)
    }
}
