package com.wetter.ski.feature.planner.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.os.Bundle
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
 * Snow report in the style of Apple's weather widgets, over a snowy forest with falling snow:
 * - small: the resort with the most fresh snow;
 * - medium: three favourites with fresh snow, depth, temperature and lifts;
 * - large: four, each with a bar of the lifts open.
 * Tapping a resort opens it in the app.
 */
class SnowWidgetProvider : AppWidgetProvider(), KoinComponent {
    private val store: PlannerStore by inject()
    private val repository: PlannerRepository by inject()

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        val resorts = snowWidgetResorts(store.settings.value, repository)
        val updated = context.getString(
            R.string.ski_planner_widget_updated,
            LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")),
        )
        appWidgetIds.forEach { id ->
            manager.updateAppWidget(
                id,
                PlannerWidgets.responsive(manager, id) { size -> render(context, resorts, updated, size) },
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

    private fun render(context: Context, resorts: List<Resort>, updated: String, size: WidgetSize): RemoteViews =
        when (size) {
            WidgetSize.SMALL -> small(context, resorts.firstOrNull())
            WidgetSize.MEDIUM -> list(
                context,
                R.layout.ski_widget_snow,
                resorts.take(MEDIUM_ROWS),
                updated,
                bars = false
            )
            WidgetSize.LARGE -> list(context, R.layout.ski_widget_snow_large, resorts, updated, bars = true)
        }

    private fun small(context: Context, resort: Resort?): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.ski_widget_snow_small)
        if (resort != null) {
            views.setTextViewText(R.id.ski_widget_place, resort.name)
            views.setTextViewText(R.id.ski_widget_kicker, context.getString(R.string.ski_planner_widget_snow_name))
            views.setImageViewBitmap(
                R.id.ski_widget_weather,
                PlannerWidgets.weatherBitmap(context, resort.weather, SMALL_ICON_DP),
            )
            views.setTextViewText(R.id.ski_widget_big, "+${resort.newSnowCm} cm")
            views.setTextViewText(
                R.id.ski_widget_detail,
                context.getString(
                    R.string.ski_planner_widget_small_detail,
                    resort.snowSummitCm,
                    "${resort.temperatureSummit}°",
                ),
            )
            views.setOnClickPendingIntent(android.R.id.background, openResort(context, resort, 0))
        }
        return views
    }

    private fun list(
        context: Context,
        layout: Int,
        resorts: List<Resort>,
        updated: String,
        bars: Boolean,
    ): RemoteViews {
        val views = RemoteViews(context.packageName, layout)
        views.setTextViewText(R.id.ski_widget_updated, updated)
        val rows = if (bars) Rows else Rows.take(MEDIUM_ROWS)
        rows.forEachIndexed { i, row ->
            val resort = resorts.getOrNull(i)
            views.setViewVisibility(row.root, if (resort == null) View.GONE else View.VISIBLE)
            if (resort == null) return@forEachIndexed
            views.setImageViewBitmap(row.icon, PlannerWidgets.weatherBitmap(context, resort.weather, ROW_ICON_DP))
            views.setTextViewText(row.name, resort.name)
            val lifts = if (resort.isLive) "${resort.liftsOpen}/${resort.liftsTotal}" else "–"
            views.setTextViewText(
                row.sub,
                context.getString(R.string.ski_planner_widget_row_sub, "${resort.temperatureSummit}°", lifts),
            )
            views.setTextViewText(row.fresh, "+${resort.newSnowCm} cm")
            views.setTextViewText(
                row.depth,
                context.getString(R.string.ski_planner_widget_row_depth, resort.snowSummitCm)
            )
            if (bars) {
                val percent = if (resort.liftsTotal > 0) resort.liftsOpen * PERCENT / resort.liftsTotal else 0
                views.setProgressBar(row.lifts, PERCENT, percent, false)
            }
            views.setOnClickPendingIntent(row.root, openResort(context, resort, i))
        }
        views.setViewVisibility(R.id.ski_widget_empty, if (resorts.isEmpty()) View.VISIBLE else View.GONE)
        views.setOnClickPendingIntent(
            android.R.id.background,
            PlannerWidgets.openApp(context, PlannerWidgets.DESTINATION_BRIEF, REQUEST_OPEN),
        )
        return views
    }

    private fun openResort(context: Context, resort: Resort, index: Int) =
        PlannerWidgets.openApp(context, PlannerWidgets.resortDestination(resort.id), REQUEST_RESORT + index)

    @Suppress("LongParameterList") // the view ids of one row
    private class Row(
        val root: Int,
        val icon: Int,
        val name: Int,
        val sub: Int,
        val fresh: Int,
        val depth: Int,
        val lifts: Int,
    )

    private companion object {
        const val REQUEST_OPEN = 200
        const val REQUEST_RESORT = 210
        const val SMALL_ICON_DP = 26
        const val ROW_ICON_DP = 24
        const val MEDIUM_ROWS = 3
        const val PERCENT = 100

        val Rows = listOf(
            Row(
                R.id.ski_widget_row1,
                R.id.ski_widget_row1_icon,
                R.id.ski_widget_row1_name,
                R.id.ski_widget_row1_sub,
                R.id.ski_widget_row1_fresh,
                R.id.ski_widget_row1_depth,
                R.id.ski_widget_row1_lifts,
            ),
            Row(
                R.id.ski_widget_row2,
                R.id.ski_widget_row2_icon,
                R.id.ski_widget_row2_name,
                R.id.ski_widget_row2_sub,
                R.id.ski_widget_row2_fresh,
                R.id.ski_widget_row2_depth,
                R.id.ski_widget_row2_lifts,
            ),
            Row(
                R.id.ski_widget_row3,
                R.id.ski_widget_row3_icon,
                R.id.ski_widget_row3_name,
                R.id.ski_widget_row3_sub,
                R.id.ski_widget_row3_fresh,
                R.id.ski_widget_row3_depth,
                R.id.ski_widget_row3_lifts,
            ),
            Row(
                R.id.ski_widget_row4,
                R.id.ski_widget_row4_icon,
                R.id.ski_widget_row4_name,
                R.id.ski_widget_row4_sub,
                R.id.ski_widget_row4_fresh,
                R.id.ski_widget_row4_depth,
                R.id.ski_widget_row4_lifts,
            ),
        )
    }
}
