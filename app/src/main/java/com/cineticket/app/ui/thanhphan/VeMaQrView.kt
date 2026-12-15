package com.cineticket.app.ui.thanhphan

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import android.widget.LinearLayout
import com.cineticket.app.tienich.MaHoaMatKhau

/**
 * Custom View tự vẽ mã QR đồ họa 2D (25x25 module) bằng Android Canvas dựa trên `bookingCode`.
 * Có đầy đủ 3 cụm định vị QR (Finder Patterns) ở 3 góc, đường timing và vùng dữ liệu băm SHA-256
 * đảm bảo mỗi mã vé điện tử tạo ra một hình QR riêng biệt.
 */
class VeMaQrView(
    context: Context,
    private val payload: String,
    sizeDp: Int = 188
) : View(context) {

    private val matrixSize = 25
    private val modules: Array<BooleanArray> = buildMatrix(payload)
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    private val modulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(18, 20, 28) }
    private val density = context.resources.displayMetrics.density

    init {
        val px = (sizeDp * density).toInt()
        layoutParams = LinearLayout.LayoutParams(px, px)
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val radius = 14f * density
        canvas.drawRoundRect(RectF(0f, 0f, w, h), radius, radius, bgPaint)

        val quietZone = 14f * density
        val usable = (minOf(w, h) - quietZone * 2f).coerceAtLeast(1f)
        val cellSize = usable / matrixSize

        for (r in 0 until matrixSize) {
            for (c in 0 until matrixSize) {
                if (modules[r][c]) {
                    val left = quietZone + c * cellSize
                    val top = quietZone + r * cellSize
                    canvas.drawRect(left, top, left + cellSize + 0.4f, top + cellSize + 0.4f, modulePaint)
                }
            }
        }
    }

    private fun buildMatrix(content: String): Array<BooleanArray> {
        val grid = Array(matrixSize) { BooleanArray(matrixSize) }
        val reserved = Array(matrixSize) { BooleanArray(matrixSize) }

        fun placeFinder(startR: Int, startC: Int) {
            for (r in -1..7) {
                for (c in -1..7) {
                    val rr = startR + r
                    val cc = startC + c
                    if (rr !in 0 until matrixSize || cc !in 0 until matrixSize) continue
                    reserved[rr][cc] = true
                    val isBorder = r in 0..6 && c in 0..6 && (r == 0 || r == 6 || c == 0 || c == 6)
                    val isCenter = r in 2..4 && c in 2..4
                    grid[rr][cc] = isBorder || isCenter
                }
            }
        }

        // 3 cụm định vị QR ở 3 góc (Trên-Trái, Trên-Phải, Dưới-Trái)
        placeFinder(0, 0)
        placeFinder(0, matrixSize - 7)
        placeFinder(matrixSize - 7, 0)

        // Cụm căn chỉnh nhỏ ở góc Dưới-Phải
        for (r in 16..20) {
            for (c in 16..20) {
                reserved[r][c] = true
                grid[r][c] = (r == 16 || r == 20 || c == 16 || c == 20 || (r == 18 && c == 18))
            }
        }

        // Đường Timing ngang & dọc (hàng 6, cột 6)
        for (i in 8 until matrixSize - 8) {
            reserved[6][i] = true
            grid[6][i] = i % 2 == 0
            reserved[i][6] = true
            grid[i][6] = i % 2 == 0
        }

        // Dữ liệu xác định (deterministic) từ SHA-256 của mã vé
        val hashHex = MaHoaMatKhau.sha256(content) + MaHoaMatKhau.sha256("CINETICKET:$content")
        val bits = buildList {
            hashHex.forEach { ch ->
                val value = ch.digitToInt(16)
                add((value and 8) != 0)
                add((value and 4) != 0)
                add((value and 2) != 0)
                add((value and 1) != 0)
            }
        }

        var bitIdx = 0
        for (r in 0 until matrixSize) {
            for (c in 0 until matrixSize) {
                if (!reserved[r][c]) {
                    grid[r][c] = bits[bitIdx % bits.size]
                    bitIdx++
                }
            }
        }
        return grid
    }
}
