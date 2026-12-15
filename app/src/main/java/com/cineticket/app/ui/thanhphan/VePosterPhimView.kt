package com.cineticket.app.ui.thanhphan

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.view.View
import android.widget.LinearLayout

/**
 * Custom View tự vẽ Poster phim bằng Android 2D Canvas (LinearGradient + Path).
 * Hoạt động hoàn toàn offline mà không phụ thuộc tài nguyên ảnh mạng.
 */
class VePosterPhimView(
    context: Context,
    private val posterKey: String,
    widthDp: Int = 105,
    heightDp: Int = 163
) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    init {
        val density = context.resources.displayMetrics.density
        layoutParams = LinearLayout.LayoutParams(
            (widthDp * density).toInt(),
            (heightDp * density).toInt()
        )
    }

    override fun onDraw(canvas: Canvas) {
        val scaleX = width / BASE_WIDTH
        val scaleY = height / BASE_HEIGHT
        canvas.save()
        canvas.scale(scaleX, scaleY)

        val isOrbit = posterKey.contains("ORBIT", ignoreCase = true)
        val isDream = posterKey.contains("MƠ", ignoreCase = true) ||
            posterKey.contains("GIẤC", ignoreCase = true) ||
            posterKey.contains("DREAM", ignoreCase = true)

        val topColor = when {
            isOrbit -> Color.rgb(17, 47, 62)
            isDream -> Color.rgb(69, 34, 54)
            else -> Color.rgb(55, 35, 25)
        }
        val bottomColor = when {
            isOrbit -> Color.rgb(24, 81, 98)
            isDream -> Color.rgb(106, 60, 93)
            else -> Color.rgb(121, 66, 39)
        }

        // Nền chuyển sắc
        paint.shader = LinearGradient(0f, 0f, BASE_WIDTH, BASE_HEIGHT, topColor, bottomColor, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(RectF(0f, 0f, BASE_WIDTH, BASE_HEIGHT), 12f, 12f, paint)
        paint.shader = null

        // Hành tinh / Mặt trăng
        paint.color = if (isOrbit) Color.rgb(130, 194, 203) else Color.rgb(214, 167, 106)
        canvas.drawCircle(if (isOrbit) 73f else 72f, 40f, 18f, paint)

        // Lớp đồi phía sau
        paint.color = when {
            isOrbit -> Color.rgb(24, 72, 87)
            isDream -> Color.rgb(134, 75, 110)
            else -> Color.rgb(150, 87, 58)
        }
        val backHill = Path().apply {
            moveTo(0f, 99f)
            cubicTo(30f, 39f, 60f, 51f, BASE_WIDTH, 91f)
            lineTo(BASE_WIDTH, BASE_HEIGHT)
            lineTo(0f, BASE_HEIGHT)
            close()
        }
        canvas.drawPath(backHill, paint)

        // Lớp đồi phía trước
        paint.color = when {
            isOrbit -> Color.rgb(17, 55, 72)
            isDream -> Color.rgb(69, 40, 65)
            else -> Color.rgb(85, 48, 31)
        }
        val frontHill = Path().apply {
            moveTo(0f, 91f)
            cubicTo(40f, 66f, 80f, 91f, BASE_WIDTH, 122f)
            lineTo(BASE_WIDTH, BASE_HEIGHT)
            lineTo(0f, BASE_HEIGHT)
            close()
        }
        canvas.drawPath(frontHill, paint)

        // Tiêu đề trên Poster
        paint.color = Color.WHITE
        paint.textSize = 23f
        paint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
        val mainTitle = when {
            isOrbit -> "ORBIT"
            isDream -> "MƠ"
            else -> "DUNE"
        }
        canvas.drawText(mainTitle, 13f, 125f, paint)

        paint.textSize = 11f
        paint.typeface = Typeface.DEFAULT
        val subtitle = if (isOrbit || isDream) "CineTicket" else "PHẦN HAI"
        canvas.drawText(subtitle, 13f, 145f, paint)

        canvas.restore()
    }

    companion object {
        private const val BASE_WIDTH = 105f
        private const val BASE_HEIGHT = 163f
    }
}
