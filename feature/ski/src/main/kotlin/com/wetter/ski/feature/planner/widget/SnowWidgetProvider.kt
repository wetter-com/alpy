package com.wetter.ski.feature.planner.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.view.View
import android.widget.RemoteViews
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.data.PlannerRepository
import com.wetter.ski.feature.planner.data.PlannerStore
import com.wetter.ski.feature.planner.data.Resort
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * Snow report widget: fresh snow, snow depth and open lifts of up to three favourite resorts. Tapping a resort opens
 * it in the app.
 */
class SnowWidgetProvider : AppWidgetProvider(), KoinComponent {
    private val store: PlannerStore by inject()
    private val repository: PlannerRepository by inject()

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        val resorts = snowWidgetResorts(store.settings.value, repository)
        manager.updateAppWidget(appWidgetIds, render(context, resorts))
    }

    private fun render(context: Context, resorts: List<Resort>): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.ski_widget_snow)
        val time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
        views.setTextViewText(R.id.ski_widget_updated, context.getString(R.string.ski_planner_widget_updated, time))
        Rows.forEachIndexed { i, row ->
            val resort = resorts.getOrNull(i)
            views.setViewVisibility(row.root, if (resort == null) View.GONE else View.VISIBLE)
            if (resort != null) {
                views.setImageViewBitmap(row.weather, PlannerWidgets.weatherBitmap(context, resort.weather, WEATHER_DP))
                views.setTextViewText(row.name, resort.name)
                views.setTextViewText(row.fresh, "+${resort.newSnowCm} cm")
                views.setTextViewText(row.depth, "${resort.snowSummitCm} cm")
                views.setTextViewText(row.lifts, if (resort.isLive) "${resort.liftsOpen}/${resort.liftsTotal}" else "–")
                views.setOnClickPendingIntent(
                    row.root,
                    PlannerWidgets.openApp(context, PlannerWidgets.resortDestination(resort.id), REQUEST_RESORT + i),
                )
            }
        }
        views.setViewVisibility(R.id.ski_widget_empty, if (resorts.isEmpty()) View.VISIBLE else View.GONE)
        views.setOnClickPendingIntent(
            R.id.ski_widget_root,
            PlannerWidgets.openApp(context, PlannerWidgets.DESTINATION_BRIEF, REQUEST_OPEN)
        )
        return views
    }

    private class Row(val root: Int, val weather: Int, val name: Int, val fresh: Int, val depth: Int, val lifts: Int)

    private companion object {
        const val REQUEST_OPEN = 200
        const val REQUEST_RESORT = 210
        const val WEATHER_DP = 24

        val Rows = listOf(
            Row(
                R.id.ski_widget_row1,
                R.id.ski_widget_row1_weather,
                R.id.ski_widget_row1_name,
                R.id.ski_widget_row1_fresh,
                R.id.ski_widget_row1_depth,
                R.id.ski_widget_row1_lifts
            ),
            Row(
                R.id.ski_widget_row2,
                R.id.ski_widget_row2_weather,
                R.id.ski_widget_row2_name,
                R.id.ski_widget_row2_fresh,
                R.id.ski_widget_row2_depth,
                R.id.ski_widget_row2_lifts
            ),
            Row(
                R.id.ski_widget_row3,
                R.id.ski_widget_row3_weather,
                R.id.ski_widget_row3_name,
                R.id.ski_widget_row3_fresh,
                R.id.ski_widget_row3_depth,
                R.id.ski_widget_row3_lifts
            ),
        )
    }
}
