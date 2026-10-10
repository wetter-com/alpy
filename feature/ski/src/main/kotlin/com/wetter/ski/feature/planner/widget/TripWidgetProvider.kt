package com.wetter.ski.feature.planner.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.view.View
import android.widget.RemoteViews
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.data.PlannerRepository
import com.wetter.ski.feature.planner.data.PlannerStore
import com.wetter.ski.feature.planner.data.WeatherState
import com.wetter.ski.feature.planner.formatDrive
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.time.LocalDate

/**
 * Trip widget: the countdown to the trip and the snow expected until then; on a ski day whether the plan still
 * holds and when to leave. Tapping it opens the Brief tab.
 */
class TripWidgetProvider : AppWidgetProvider(), KoinComponent {
    private val store: PlannerStore by inject()
    private val repository: PlannerRepository by inject()

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        val content = TripWidgetContent.of(store.settings.value, repository, LocalDate.now())
        val views = RemoteViews(context.packageName, R.layout.ski_widget_trip)
        when (content) {
            TripWidgetContent.NoTrip -> views.noTrip(context)
            is TripWidgetContent.Countdown -> views.countdown(context, content)
            is TripWidgetContent.SkiDay -> views.skiDay(context, content)
        }
        views.setOnClickPendingIntent(
            R.id.ski_widget_root,
            PlannerWidgets.openApp(context, PlannerWidgets.DESTINATION_BRIEF, REQUEST_OPEN),
        )
        manager.updateAppWidget(appWidgetIds, views)
    }

    private fun RemoteViews.noTrip(context: Context) {
        setTextViewText(R.id.ski_widget_eyebrow, context.getString(R.string.ski_planner_widget_trip_name))
        setTextViewText(R.id.ski_widget_title, context.getString(R.string.ski_planner_widget_no_trip_title))
        setTextViewText(R.id.ski_widget_line1, context.getString(R.string.ski_planner_widget_no_trip_text))
        setViewVisibility(R.id.ski_widget_line2, View.GONE)
        setViewVisibility(R.id.ski_widget_weather, View.GONE)
    }

    private fun RemoteViews.countdown(context: Context, content: TripWidgetContent.Countdown) {
        val resort = content.resort
        val days = content.daysToGo.toInt()
        setTextViewText(R.id.ski_widget_eyebrow, context.getString(R.string.ski_planner_widget_countdown, resort.name))
        setTextViewText(
            R.id.ski_widget_title,
            context.resources.getQuantityString(R.plurals.ski_planner_brief_days_to_go, days, days),
        )
        setTextViewText(
            R.id.ski_widget_line1,
            context.getString(R.string.ski_planner_widget_snow_before, content.snowRange),
        )
        setTextViewText(
            R.id.ski_widget_line2,
            context.getString(
                R.string.ski_planner_widget_first_lift,
                resort.openFrom,
                formatDrive(resort.driveMinutes)
            ),
        )
        showWeather(context, resort.weather)
    }

    private fun RemoteViews.skiDay(context: Context, content: TripWidgetContent.SkiDay) {
        setTextViewText(R.id.ski_widget_eyebrow, content.resort.name)
        setTextViewText(
            R.id.ski_widget_title,
            if (content.days == 1) {
                context.getString(R.string.ski_planner_widget_ski_day_today)
            } else {
                context.getString(R.string.ski_planner_widget_ski_day_of, content.day, content.days)
            },
        )
        val verdict = if (content.planStillHolds) {
            R.string.ski_planner_widget_plan_holds
        } else {
            R.string.ski_planner_widget_plan_changed
        }
        setTextViewText(R.id.ski_widget_line1, context.getString(verdict))
        setTextViewText(
            R.id.ski_widget_line2,
            context.getString(R.string.ski_planner_widget_leave_by, content.leaveBy, content.firstLift),
        )
        showWeather(context, content.resort.weather)
    }

    private fun RemoteViews.showWeather(context: Context, state: WeatherState) {
        setViewVisibility(R.id.ski_widget_line2, View.VISIBLE)
        setViewVisibility(R.id.ski_widget_weather, View.VISIBLE)
        setImageViewBitmap(R.id.ski_widget_weather, PlannerWidgets.weatherBitmap(context, state, WEATHER_DP))
    }

    private companion object {
        const val REQUEST_OPEN = 100
        const val WEATHER_DP = 44
    }
}
