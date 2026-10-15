package com.wetter.ski.feature.planner.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.core.content.edit
import androidx.core.graphics.scale
import java.io.File

/**
 * What each map widget shows: the resort the user picked and the view they framed (a JPEG in the app's files).
 * One entry per widget id; removed with the widget.
 */
class MapWidgetStore(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("ski_map_widgets", Context.MODE_PRIVATE)
    private val folder = File(appContext.filesDir, "map_widgets")

    fun resortId(appWidgetId: Int): String? = prefs.getString(key(appWidgetId), null)

    fun save(appWidgetId: Int, resortId: String, snapshotJpeg: ByteArray) {
        folder.mkdirs()
        file(appWidgetId).writeBytes(snapshotJpeg)
        prefs.edit { putString(key(appWidgetId), resortId) }
    }

    /** The framed view, decoded small and in RGB_565: widget bitmaps travel to the launcher and must stay light. */
    fun snapshot(appWidgetId: Int): Bitmap? = file(appWidgetId).takeIf { it.exists() }?.let(::decodeSmall)

    private fun decodeSmall(file: File): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= MAX_WIDTH_PX) sample *= 2
        val options = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.RGB_565
        }
        return BitmapFactory.decodeFile(file.path, options)?.let { decoded ->
            if (decoded.width <= MAX_WIDTH_PX) {
                decoded
            } else {
                decoded.scale(MAX_WIDTH_PX, decoded.height * MAX_WIDTH_PX / decoded.width)
            }
        }
    }

    fun remove(appWidgetId: Int) {
        file(appWidgetId).delete()
        prefs.edit { remove(key(appWidgetId)) }
    }

    private fun key(appWidgetId: Int) = "resort_$appWidgetId"

    private fun file(appWidgetId: Int) = File(folder, "map_$appWidgetId.jpg")

    private companion object {
        const val MAX_WIDTH_PX = 480
    }
}
