package app.gpsstamp.stamp

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint

/**
 * Draws the classic stamp onto a copy of the photo. Every size is a fraction of the
 * image width (see design/tokens.json "stamp"), so any resolution looks the same.
 * The photo must already be rotated upright.
 */
object StampRenderer {
    private const val PADDING = 0.020f
    private const val TITLE = 0.034f
    private const val BODY = 0.026f
    private const val LINE_GAP = 0.010f
    private const val RADIUS = 0.012f
    private const val PANEL_ALPHA = 0.55f   // never below 0.55, see components.md

    fun render(photo: Bitmap, data: StampData): Bitmap {
        val out = photo.copy(Bitmap.Config.ARGB_8888, true)
        val w = out.width.toFloat()
        val canvas = Canvas(out)

        val pad = w * PADDING
        val gap = w * LINE_GAP
        val lines = StampText.classicLines(data)

        val title = textPaint(w * TITLE, bold = true)
        val body = textPaint(w * BODY, bold = false)

        val textWidth = (w - 2 * pad).toInt()
        val layouts = lines.mapIndexed { i, text ->
            val paint = if (i == 0) title else body
            StaticLayout.Builder.obtain(text, 0, text.length, paint, textWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .build()
        }

        val contentHeight = layouts.sumOf { it.height.toDouble() }.toFloat() + gap * (layouts.size - 1)
        val panelHeight = contentHeight + 2 * pad
        val top = out.height - panelHeight

        val panel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb((PANEL_ALPHA * 255).toInt(), 0, 0, 0)
        }
        val r = w * RADIUS
        canvas.drawRoundRect(RectF(0f, top, w, out.height + r), r, r, panel)

        var y = top + pad
        for (layout in layouts) {
            canvas.save()
            canvas.translate(pad, y)
            layout.draw(canvas)
            canvas.restore()
            y += layout.height + gap
        }
        return out
    }

    private fun textPaint(sizePx: Float, bold: Boolean) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = sizePx
        typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
    }
}
