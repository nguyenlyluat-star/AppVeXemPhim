package com.cineticket.app.ui.thanhphan

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import android.widget.LinearLayout
import com.cineticket.app.ui.theme.BangMauUngDung

/**
 * Custom View vẽ đường cong mô phỏng màn hình chiếu phim trong giao diện Chọn ghế.
 */
class VeManChieuCongView(context: Context) : View(context) {

    private val density = context.resources.displayMetrics.density
    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = BangMauUngDung.ScreenArcLine
        strokeWidth = 2f * density
        style = Paint.Style.STROKE
    }

    init {
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            (23 * density).toInt()
        )
    }

    override fun onDraw(canvas: Canvas) {
        val horizontalInset = 28f * density
        val topInset = 8f * density
        val bottomExtend = 38f * density
        canvas.drawArc(
            RectF(horizontalInset, topInset, width - horizontalInset, height + bottomExtend),
            198f,
            144f,
            false,
            arcPaint
        )
    }
}
