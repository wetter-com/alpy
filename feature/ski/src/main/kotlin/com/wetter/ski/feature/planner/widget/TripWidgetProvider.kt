package com.wetter.ski.feature.planner.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.os.Bundle
import android.widget.RemoteViews
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.ShortDateFormat
import com.wetter.ski.feature.planner.data.EveningBrief
import com.wetter.ski.feature.planner.data.Freshness
import com.wetter.ski.feature.planner.data.PlannerRepository
import com.wetter.ski.feature.planner.data.PlannerStore
import com.wetter.ski.feature.planner.data.Resort
import com.wetter.ski.feature.planner.dotted
import com.wetter.ski.feature.planner.formatDrive
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.time.LocalDate

/**
 * Trip widget in the style of Apple's weather widgets, over the skier photo with falling snow:
 * - small: the resort, the countdown and the snow expected;
 * - medium: plus the trip date, the snow before the trip and the summit hours;
 * - large: plus snow on top, fresh snow, lifts open and the day's plan.
 * On a ski day it shows whether the plan still holds; without a trip where the fresh snow is. Opens the Brief tab.
 */
class TripWidgetProvider : AppWidgetProvider(), KoinComponent {
    private val store: PlannerStore by inject()
    private val repository: PlannerRepository by inject()

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        val content = TripWidgetContent.of(store.settings.value, repository, LocalDate.now())
        appWidgetIds.forEach { id ->
            manager.updateAppWidget(
                id,
                PlannerWidgets.responsive(manager, id) { size -> render(context, content, size) },
            )
        }
    }

    /** Resized: Android 11 and older pick the layout for the new size here. */
    override fun onAppWidgetOptionsChanged(
        context: Context,
        manager: AppWidgetManager,
        appWidgetId: Int,
        options: Bundle,
    ) = onUpdate(context, manager, intArrayOf(appWidgetId))

    private fun render(context: Context, content: TripWidgetContent, size: WidgetSize): RemoteViews {
        val layout = when (size) {
            WidgetSize.SMALL -> R.layout.ski_widget_trip_small
            WidgetSize.MEDIUM -> R.layout.ski_widget_trip
            WidgetSize.LARGE -> R.layout.ski_widget_trip_large
        }
        val views = RemoteViews(context.packageName, layout)
        val trip = TripViews(context, views, size)
        when (content) {
            is TripWidgetContent.NoTrip -> trip.noTrip(content)
            is TripWidgetContent.Countdown -> trip.countdown(content)
            is TripWidgetContent.SkiDay -> trip.skiDay(content)
        }
        views.setOnClickPendingIntent(
            android.R.id.background,
            PlannerWidgets.openApp(context, PlannerWidgets.DESTINATION_BRIEF, REQUEST_OPEN),
        )
        return views
    }

    /** Fills one layout; only touches the views that layout has. */
    @Suppress("TooManyFunctions") // one small writer per part of the widget
    private class TripViews(val context: Context, val views: RemoteViews, val size: WidgetSize) {
        private val small = size == WidgetSize.SMALL
        private val large = size == WidgetSize.LARGE

        fun noTrip(content: TripWidgetContent.NoTrip) {
            set(R.id.ski_widget_place, string(R.string.ski_planner_widget_no_trip_title))
            val top = content.freshSnow.firstOrNull()
            if (top == null) {
                set(R.id.ski_widget_detail, string(R.string.ski_planner_widget_no_trip_text))
                return
            }
            weather(top)
            set(R.id.ski_widget_big, "+${top.newSnowCm} cm")
            if (small) {
                set(R.id.ski_widget_kicker, string(R.string.ski_planner_widget_fresh_now))
                set(R.id.ski_widget_detail, top.name)
                return
            }
            set(R.id.ski_widget_detail, string(R.string.ski_planner_widget_fresh_at, top.name))
            side("${top.temperatureSummit}°", string(R.string.ski_planner_widget_chip_on_top))
            hours(top)
            if (large) {
                stats(content.freshSnow.map { it.name to "+${it.newSnowCm} cm" })
                set(R.id.ski_widget_footer, string(R.string.ski_planner_widget_no_trip_text))
            }
        }

        fun countdown(content: TripWidgetContent.Countdown) {
            val resort = content.resort
            val days = content.daysToGo.toInt()
            set(R.id.ski_widget_place, resort.name)
            weather(resort)
            set(R.id.ski_widget_big, quantity(R.plurals.ski_planner_widget_days, days))
            if (small) {
                set(R.id.ski_widget_kicker, string(R.string.ski_planner_widget_kicker_countdown))
                set(R.id.ski_widget_detail, string(R.string.ski_planner_widget_small_snow, content.snowRange))
                return
            }
            live(resort)
            set(
                R.id.ski_widget_detail,
                dotted(content.startDate.format(ShortDateFormat), formatDrive(resort.driveMinutes))
            )
            side(content.snowRange, string(R.string.ski_planner_widget_chip_snow_before))
            hours(resort)
            if (large) {
                stats(
                    listOf(
                        string(R.string.ski_planner_brief_snow_before_trip) to content.snowRange,
                        string(R.string.ski_planner_widget_stat_on_top) to "${resort.snowSummitCm} cm",
                        string(R.string.ski_planner_widget_stat_fresh) to "${resort.newSnowCm} cm",
                        string(R.string.ski_planner_widget_stat_lifts) to "${resort.liftsOpen}/${resort.liftsTotal}",
                    ),
                )
                plan(content.plan)
            }
        }

        fun skiDay(content: TripWidgetContent.SkiDay) {
            val resort = content.resort
            set(R.id.ski_widget_place, resort.name)
            weather(resort)
            val verdict = if (content.planStillHolds) {
                R.string.ski_planner_widget_plan_holds
            } else {
                R.string.ski_planner_widget_plan_changed
            }
            set(R.id.ski_widget_big, string(verdict))
            if (small) {
                set(R.id.ski_widget_kicker, string(R.string.ski_planner_widget_day_of, content.day, content.days))
                set(
                    R.id.ski_widget_detail,
                    string(R.string.ski_planner_widget_leave_by, content.leaveBy, content.plan.firstLift)
                )
                return
            }
            live(resort)
            set(
                R.id.ski_widget_detail,
                string(R.string.ski_planner_widget_day_leave, content.day, content.days, content.leaveBy),
            )
            side("${resort.newSnowCm} cm", string(R.string.ski_planner_widget_chip_fresh))
            hours(resort)
            if (large) {
                stats(
                    listOf(
                        string(R.string.ski_planner_widget_stat_fresh) to "${resort.newSnowCm} cm",
                        string(R.string.ski_planner_widget_stat_on_top) to "${resort.snowSummitCm} cm",
                        string(R.string.ski_planner_widget_stat_lifts) to "${resort.liftsOpen}/${resort.liftsTotal}",
                        string(R.string.ski_planner_widget_stat_best) to bestHours(content.plan),
                    ),
                )
                set(
                    R.id.ski_widget_footer,
                    string(R.string.ski_planner_widget_leave_by, content.leaveBy, content.plan.firstLift)
                )
            }
        }

        private fun plan(plan: EveningBrief) = set(
            R.id.ski_widget_footer,
            string(
                R.string.ski_planner_widget_footer,
                plan.firstLift,
                "${plan.bestFrom}–${plan.bestTo} h",
                plan.leaveBy
            ),
        )

        /** A small red dot after the resort name while its data is live. */
        private fun live(resort: Resort) = views.setTextViewCompoundDrawablesRelative(
            R.id.ski_widget_place,
            0,
            0,
            if (resort.freshness is Freshness.Live) R.drawable.ski_widget_live_dot else 0,
            0,
        )

        private fun side(value: String, label: String) {
            set(R.id.ski_widget_side_value, value)
            set(R.id.ski_widget_side_label, label)
        }

        private fun weather(resort: Resort) = views.setImageViewBitmap(
            R.id.ski_widget_weather,
            PlannerWidgets.weatherBitmap(context, resort.weather, if (small) SMALL_ICON_DP else ICON_DP),
        )

        private fun hours(resort: Resort) {
            Hours.forEachIndexed { i, (hour, icon, temperature) ->
                val h = resort.hourlySummit.getOrNull(i) ?: return@forEachIndexed
                set(hour, "%02d".format(h.hour))
                views.setImageViewBitmap(icon, PlannerWidgets.weatherBitmap(context, h.state, HOUR_ICON_DP))
                set(temperature, "${h.temperature}°")
            }
        }

        private fun stats(rows: List<Pair<String, String>>) {
            Stats.forEachIndexed { i, (label, value) ->
                set(label, rows.getOrNull(i)?.first.orEmpty())
                set(value, rows.getOrNull(i)?.second.orEmpty())
            }
        }

        private fun string(id: Int, vararg args: Any): String = context.getString(id, *args)

        private fun quantity(id: Int, count: Int): String = context.resources.getQuantityString(id, count, count)

        private fun set(id: Int, text: CharSequence) = views.setTextViewText(id, text)
    }

    private companion object {
        const val REQUEST_OPEN = 100
        const val ICON_DP = 30
        const val SMALL_ICON_DP = 26
        const val HOUR_ICON_DP = 22

        val Hours = listOf(
            Triple(R.id.ski_widget_hour1, R.id.ski_widget_hour1_icon, R.id.ski_widget_hour1_temp),
            Triple(R.id.ski_widget_hour2, R.id.ski_widget_hour2_icon, R.id.ski_widget_hour2_temp),
            Triple(R.id.ski_widget_hour3, R.id.ski_widget_hour3_icon, R.id.ski_widget_hour3_temp),
            Triple(R.id.ski_widget_hour4, R.id.ski_widget_hour4_icon, R.id.ski_widget_hour4_temp),
            Triple(R.id.ski_widget_hour5, R.id.ski_widget_hour5_icon, R.id.ski_widget_hour5_temp),
        )
        val Stats = listOf(
            R.id.ski_widget_stat1_label to R.id.ski_widget_stat1_value,
            R.id.ski_widget_stat2_label to R.id.ski_widget_stat2_value,
            R.id.ski_widget_stat3_label to R.id.ski_widget_stat3_value,
            R.id.ski_widget_stat4_label to R.id.ski_widget_stat4_value,
        )

        /** "9–12 h": the best hours of the day's plan. */
        fun bestHours(plan: EveningBrief) = "${plan.bestFrom}–${plan.bestTo} h"
    }
}
