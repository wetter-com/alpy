package com.wetter.ski.feature.planner.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.util.SizeF
import android.widget.RemoteViews
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.graphics.createBitmap
import com.wetter.ski.feature.planner.data.WeatherState
import com.wetter.ski.feature.planner.designsystem.DarkPalette
import com.wetter.ski.feature.planner.designsystem.drawWeatherGlyph
import com.wetter.ski.feature.planner.notify.BriefNotifications

/**
 * The planner's home-screen widgets: trip ([TripWidgetProvider]), snow report ([SnowWidgetProvider]) and 3D map
 * ([MapWidgetProvider]).
 */
object PlannerWidgets {
    /** Opens the Brief tab. */
    const val DESTINATION_BRIEF = "widget_brief"
    private const val RESORT_PREFIX = "widget_resort:"

    private const val MAP_PREFIX = "widget_map:"

    fun resortDestination(resortId: String) = RESORT_PREFIX + resortId

    /** Opens the 3D map at a resort. */
    fun mapDestination(resortId: String) = MAP_PREFIX + resortId

    /** The resort a map widget link opens, or null for other links. */
    fun mapResortId(link: String): String? = link.takeIf { it.startsWith(MAP_PREFIX) }?.removePrefix(MAP_PREFIX)

    /** The resort a widget link opens, or null for other links. */
    fun resortId(link: String): String? = link.takeIf { it.startsWith(RESORT_PREFIX) }?.removePrefix(RESORT_PREFIX)

    /** Redraws the planner widgets on the home screen, e.g. after the trip or the favourites changed. */
    fun refresh(context: Context) {
        val manager = AppWidgetManager.getInstance(context) ?: return
        listOf(
            TripWidgetProvider::class.java,
            SnowWidgetProvider::class.java,
            MapWidgetProvider::class.java
        ).forEach { provider ->
            val ids = manager.getAppWidgetIds(ComponentName(context, provider))
            if (ids.isNotEmpty()) {
                context.sendBroadcast(
                    Intent(context, provider)
                        .setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
                        .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids),
                )
            }
        }
    }

    /** Opens the app at [destination]; a running app keeps its tabs (same flags as the brief notifications). */
    internal fun openApp(context: Context, destination: String, requestCode: Int): PendingIntent? =
        context.packageManager.getLaunchIntentForPackage(context.packageName)?.let { launch ->
            launch.putExtra(BriefNotifications.EXTRA_DESTINATION, destination)
            launch.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            PendingIntent.getActivity(
                context,
                requestCode,
                launch,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
        }

    /**
     * The views for every size the widget can have: on Android 12+ the launcher picks the matching layout while the
     * user resizes; before that the current size from the widget options decides.
     */
    internal fun responsive(
        manager: AppWidgetManager,
        appWidgetId: Int,
        build: (WidgetSize) -> RemoteViews
    ): RemoteViews =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            RemoteViews(WidgetSize.entries.associate { SizeF(it.minWidthDp, it.minHeightDp) to build(it) })
        } else {
            val options = manager.getAppWidgetOptions(appWidgetId)
            // portrait: the width is the smallest, the height the largest of the reported values
            val width = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH).toFloat()
            val height = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT).toFloat()
            val fits = WidgetSize.entries.lastOrNull { width >= it.minWidthDp && height >= it.minHeightDp }
            build(fits ?: WidgetSize.MEDIUM)
        }

    /** The app's weather icon as a bitmap, in the night colours that suit the widgets' navy veil. */
    internal fun weatherBitmap(context: Context, state: WeatherState, sizeDp: Int): Bitmap {
        val density = context.resources.displayMetrics.density
        val px = (sizeDp * density).toInt()
        val bitmap = createBitmap(px, px)
        CanvasDrawScope().draw(
            Density(density),
            LayoutDirection.Ltr,
            Canvas(bitmap.asImageBitmap()),
            Size(px.toFloat(), px.toFloat()),
        ) { drawWeatherGlyph(state, DarkPalette) }
        return bitmap
    }
}

/** Size classes of the widgets (2×2, 4×2, 4×3 and larger), smallest width and height in dp. */
internal enum class WidgetSize(val minWidthDp: Float, val minHeightDp: Float) {
    SMALL(0f, 0f),
    MEDIUM(WIDE_DP, 0f),
    LARGE(WIDE_DP, TALL_DP),
}

/** From about four cells wide the widgets show more columns, from three cells tall more rows. */
private const val WIDE_DP = 220f
private const val TALL_DP = 230f
