package com.wetter.ski.feature.planner.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.graphics.Bitmap
import android.os.Bundle
import android.widget.RemoteViews
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.data.DayForecast
import com.wetter.ski.feature.planner.data.PlannerRepository
import com.wetter.ski.feature.planner.data.PlannerStore
import com.wetter.ski.feature.planner.data.Resort
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * 3D map widget: the view of the resort the user framed in the set-up ([MapWidgetConfigActivity]), with falling
 * snow, today's summit temperature and the coming days (one, four or six, depending on the size). Opens the map.
 */
class MapWidgetProvider : AppWidgetProvider(), KoinComponent {
    private val store: PlannerStore by inject()
    private val repository: PlannerRepository by inject()

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        val widgets = MapWidgetStore(context)
        appWidgetIds.forEach { id ->
            val resort = widgets.resortId(id)?.let(repository::resort) ?: defaultResort() ?: return@forEach
            val snapshot = widgets.snapshot(id)
            manager.updateAppWidget(
                id,
                PlannerWidgets.responsive(manager, id) { size -> render(context, resort, snapshot, size) },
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

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val widgets = MapWidgetStore(context)
        appWidgetIds.forEach(widgets::remove)
    }

    /** Before a view is chosen: the trip's resort if it has a 3D map, otherwise the first resort that has one. */
    private fun defaultResort(): Resort? {
        val mapped = repository.resorts().filter { it.mapArea != null }
        return mapped.firstOrNull { it.id == store.settings.value.trip?.resortId } ?: mapped.firstOrNull()
    }

    private fun render(context: Context, resort: Resort, snapshot: Bitmap?, size: WidgetSize): RemoteViews {
        val layout = when (size) {
            WidgetSize.SMALL -> R.layout.ski_widget_map_small
            WidgetSize.MEDIUM -> R.layout.ski_widget_map
            WidgetSize.LARGE -> R.layout.ski_widget_map_large
        }
        val views = RemoteViews(context.packageName, layout)
        snapshot?.let { views.setImageViewBitmap(R.id.ski_widget_snapshot, it) }
        views.setTextViewText(R.id.ski_widget_place, resort.name)
        views.setTextViewText(R.id.ski_widget_kicker, dottedKicker(context, resort))
        views.setImageViewBitmap(
            R.id.ski_widget_weather,
            PlannerWidgets.weatherBitmap(context, resort.weather, ICON_DP)
        )
        views.setTextViewText(R.id.ski_widget_big, "${resort.temperatureSummit}°")
        val outlook = repository.insights(resort.id).days.drop(1) // index 0 is yesterday
        when (size) {
            WidgetSize.SMALL -> views.setTextViewText(
                R.id.ski_widget_detail,
                context.getString(R.string.ski_planner_widget_map_fresh, resort.newSnowCm),
            )
            WidgetSize.MEDIUM -> days(context, views, outlook.take(MEDIUM_DAYS))
            WidgetSize.LARGE -> days(context, views, outlook.take(LARGE_DAYS))
        }
        views.setOnClickPendingIntent(
            android.R.id.background,
            PlannerWidgets.openApp(context, PlannerWidgets.mapDestination(resort.id), REQUEST_OPEN),
        )
        return views
    }

    private fun dottedKicker(context: Context, resort: Resort) =
        listOf(context.getString(R.string.ski_planner_widget_map_name), resort.region).filter { it.isNotBlank() }
            .joinToString(" · ")

    private fun days(context: Context, views: RemoteViews, days: List<DayForecast>) {
        val dayName = DateTimeFormatter.ofPattern("EEE", Locale.getDefault())
        days.forEachIndexed { i, day ->
            val ids = Days[i]
            views.setTextViewText(
                ids.label,
                if (i == 0) context.getString(R.string.ski_planner_widget_map_today) else day.date.format(dayName),
            )
            views.setImageViewBitmap(ids.icon, PlannerWidgets.weatherBitmap(context, day.state, DAY_ICON_DP))
            val high = day.high?.let { "$it°" } ?: "–"
            views.setTextViewText(ids.temperature, day.low?.let { "$high / $it°" } ?: high)
            views.setTextViewText(ids.snow, if (day.newSnowCm > 0) "+${day.newSnowCm} cm" else "")
        }
    }

    private data class DayViews(val label: Int, val icon: Int, val temperature: Int, val snow: Int)

    private companion object {
        const val REQUEST_OPEN = 300
        const val ICON_DP = 30
        const val DAY_ICON_DP = 24
        const val MEDIUM_DAYS = 4
        const val LARGE_DAYS = 6

        val Days = listOf(
            DayViews(
                R.id.ski_widget_day1,
                R.id.ski_widget_day1_icon,
                R.id.ski_widget_day1_temp,
                R.id.ski_widget_day1_snow
            ),
            DayViews(
                R.id.ski_widget_day2,
                R.id.ski_widget_day2_icon,
                R.id.ski_widget_day2_temp,
                R.id.ski_widget_day2_snow
            ),
            DayViews(
                R.id.ski_widget_day3,
                R.id.ski_widget_day3_icon,
                R.id.ski_widget_day3_temp,
                R.id.ski_widget_day3_snow
            ),
            DayViews(
                R.id.ski_widget_day4,
                R.id.ski_widget_day4_icon,
                R.id.ski_widget_day4_temp,
                R.id.ski_widget_day4_snow
            ),
            DayViews(
                R.id.ski_widget_day5,
                R.id.ski_widget_day5_icon,
                R.id.ski_widget_day5_temp,
                R.id.ski_widget_day5_snow
            ),
            DayViews(
                R.id.ski_widget_day6,
                R.id.ski_widget_day6_icon,
                R.id.ski_widget_day6_temp,
                R.id.ski_widget_day6_snow
            ),
        )
    }
}
