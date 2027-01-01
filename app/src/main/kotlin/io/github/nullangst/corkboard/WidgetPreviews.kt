/*
 * Corkboard, a minimal home screen launcher for Android.
 * Copyright (C) 2026 Corkboard contributors
 * Licensed under the GNU General Public License v3.0 or later. See LICENSE.
 */
package io.github.nullangst.corkboard

import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import java.util.concurrent.Executors
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * The pictures in the widget picker. They come out of other apps, can be any size, and there can be
 * a hundred of them, so they're loaded one by one off the main thread and shrunk to [maxW] x [maxH]
 * before they reach the screen. Android refuses to draw an oversized one and takes the launcher down.
 */
class WidgetPreviews(private val ctx: Context, private val maxW: Int, private val maxH: Int) {
    private val main = Handler(Looper.getMainLooper())
    private val io = Executors.newSingleThreadExecutor()
    private val loaded = HashMap<AppWidgetProviderInfo, Bitmap?>()
    private val waiting = HashMap<AppWidgetProviderInfo, ArrayList<ImageView>>()

    /** Puts [info]'s picture into [view], now or as soon as it's loaded. Each is loaded once per picker. */
    fun into(view: ImageView, info: AppWidgetProviderInfo) {
        if (info in loaded) {
            view.setImageBitmap(loaded[info])
            return
        }
        // The list is rebuilt on every letter typed in the search: a picture on its way goes to the new rows too.
        waiting[info]?.let {
            it.add(view)
            return
        }
        if (io.isShutdown) return
        waiting[info] = arrayListOf(view)
        io.execute {
            val bmp = load(info)
            main.post {
                loaded[info] = bmp
                waiting.remove(info)?.forEach { it.setImageBitmap(bmp) }
            }
        }
    }

    /** The picker is gone: don't load the rest. */
    fun close() {
        io.shutdownNow()
    }

    private fun load(info: AppWidgetProviderInfo): Bitmap? = try {
        (info.loadPreviewImage(ctx, 0) ?: info.loadIcon(ctx, 0))?.let { d ->
            val w = d.intrinsicWidth.takeIf { it > 0 } ?: maxW
            val h = d.intrinsicHeight.takeIf { it > 0 } ?: maxH
            val k = min(1f, min(maxW / w.toFloat(), maxH / h.toFloat()))
            val out = Bitmap.createBitmap((w * k).roundToInt().coerceAtLeast(1), (h * k).roundToInt().coerceAtLeast(1), Bitmap.Config.ARGB_8888)
            d.setBounds(0, 0, out.width, out.height)
            d.draw(Canvas(out))
            out
        }
    } catch (_: Throwable) {
        // Out of memory included: that widget goes without a picture.
        null
    }
}
