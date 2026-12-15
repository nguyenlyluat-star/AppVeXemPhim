package com.cineticket.app.ui.thanhphan

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.view.View
import android.widget.LinearLayout
import com.cineticket.app.model.DoanhThuTheoPhim
import com.cineticket.app.ui.theme.BangMauUngDung
import com.cineticket.app.tienich.TienIchDinhDang

/**
 * Custom View vẽ biểu đồ cột doanh thu theo từng bộ phim bằng Android Canvas 2D
 * dùng trong màn hình Quản trị viên (Admin Dashboard).
 */
class VeBieuDoDoanhThuView(
    context: Context,
    private val stats: List<DoanhThuTheoPhim>
) : View(context) {

    private val density = context.resources.displayMetrics.density
    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = BangMauUngDung.ElevatedSurface }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = BangMauUngDung.TextPrimary
        textSize = 12f * density
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }
    private val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = BangMauUngDung.GoldHighlight
        textSize = 11f * density
        textAlign = Paint.Align.RIGHT
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }

    init {
        val rowHeightDp = 46
        val totalHeightDp = (stats.size.coerceAtLeast(1) * rowHeightDp) + 12
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            (totalHeightDp * density).toInt()
        )
    }

    override fun onDraw(canvas: Canvas) {
        if (stats.isEmpty()) return

        val maxRevenue = stats.maxOf { it.revenue }.coerceAtLeast(1)
        val rowHeight = 46f * density
        val barHeight = 14f * density
        val radius = 7f * density
        val chartWidth = width.toFloat()

        stats.forEachIndexed { index, item ->
            val topY = index * rowHeight + 4f * density
            val shortName = if (item.movieTitle.length > 26) {
                item.movieTitle.take(25) + "…"
            } else {
                item.movieTitle
            }

            // Tên phim bên trái & giá trị doanh thu bên phải
            canvas.drawText(shortName, 0f, topY + 13f * density, labelPaint)
            val rightText = "${TienIchDinhDang.formatCurrency(item.revenue)} (${item.bookingCount} đơn)"
            canvas.drawText(rightText, chartWidth, topY + 13f * density, valuePaint)

            // Thanh nền
            val barTop = topY + 20f * density
            val barBottom = barTop + barHeight
            canvas.drawRoundRect(RectF(0f, barTop, chartWidth, barBottom), radius, radius, trackPaint)

            // Thanh doanh thu theo tỷ lệ
            val ratio = (item.revenue.toFloat() / maxRevenue.toFloat()).coerceIn(0f, 1f)
            val filledWidth = if (item.revenue > 0) (chartWidth * ratio).coerceAtLeast(18f * density) else 0f
            if (filledWidth > 0f) {
                barPaint.shader = LinearGradient(
                    0f, barTop, filledWidth, barTop,
                    BangMauUngDung.AccentGradientStart,
                    BangMauUngDung.AccentGradientEnd,
                    Shader.TileMode.CLAMP
                )
                canvas.drawRoundRect(RectF(0f, barTop, filledWidth, barBottom), radius, radius, barPaint)
                barPaint.shader = null
            }
        }
    }
}
