package com.wetter.ski.feature.planner.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.graphics.createBitmap
import com.wetter.ski.feature.planner.data.WeatherState
import com.wetter.ski.feature.planner.designsystem.DarkPalette
import com.wetter.ski.feature.planner.designsystem.LightPalette
import com.wetter.ski.feature.planner.designsystem.drawWeatherGlyph
import com.wetter.ski.feature.planner.notify.BriefNotifications

/** The planner's home-screen widgets: trip ([TripWidgetProvider]) and snow report ([SnowWidgetProvider]). */
object PlannerWidgets {
    /** Opens the Brief tab. */
    const val DESTINATION_BRIEF = "widget_brief"
    private const val RESORT_PREFIX = "widget_resort:"

    fun resortDestination(resortId: String) = RESORT_PREFIX + resortId

    /** The resort a widget link opens, or null for other links. */
    fun resortId(link: String): String? = link.takeIf { it.startsWith(RESORT_PREFIX) }?.removePrefix(RESORT_PREFIX)

    /** Redraws the planner widgets on the home screen, e.g. after the trip or the favourites changed. */
    fun refresh(context: Context) {
        val manager = AppWidgetManager.getInstance(context) ?: return
        listOf(TripWidgetProvider::class.java, SnowWidgetProvider::class.java).forEach { provider ->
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

    /** The app's weather icon as a bitmap, in the colours of the home screen's light or dark theme. */
    internal fun weatherBitmap(context: Context, state: WeatherState, sizeDp: Int): Bitmap {
        val metrics = context.resources.displayMetrics
        val px = (sizeDp * metrics.density).toInt()
        val night = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK ==
            Configuration.UI_MODE_NIGHT_YES
        val bitmap = createBitmap(px, px)
        CanvasDrawScope().draw(
            Density(metrics.density),
            LayoutDirection.Ltr,
            Canvas(bitmap.asImageBitmap()),
            Size(px.toFloat(), px.toFloat()),
        ) { drawWeatherGlyph(state, if (night) DarkPalette else LightPalette) }
        return bitmap
    }
}
