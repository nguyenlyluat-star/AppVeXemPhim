package com.cineticket.app.ui.manhinh.datve

import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.cineticket.app.model.ThongTinGhe
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.trangthai.TrangThaiGioDatVe
import com.cineticket.app.ui.thanhphan.VeManChieuCongView
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung
import com.cineticket.app.tienich.TienIchDinhDang

/**
 * Màn hình Chọn ghế trực quan 8 hàng (A–H) x 10 cột (1–10):
 * - Đồng hồ đếm ngược giữ ghế thật (`CountDownTimer`).
 * - Phân biệt giá Ghế thường vs. Ghế VIP (+20.000đ) đọc từ SQLite.
 * - Hỗ trợ đặt vé đơn và đặt vé đôi CineDuo (yêu cầu 2 ghế liền kề).
 */
class ManHinhChonGhe(private val isDuoMode: Boolean) : ManHinhCoSo {

    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        val cart = ctx.state.bookingCart
        cart.refreshSeatMap(ctx.movieRepository)

        val showtime = if (cart.selectedShowtimeId > 0L) {
            ctx.movieRepository.getShowtimeById(cart.selectedShowtimeId)
        } else null

        val roomName = showtime?.roomName ?: if (isDuoMode) "02" else "03"
        val formatLabel = showtime?.format ?: if (isDuoMode) "2D phụ đề Việt" else "IMAX 2D phụ đề Việt"

        ui.addViewWithMargin(container, ui.textView(cart.movieTitle, 14f, BangMauUngDung.TextPrimary, bold = true), 5)
        ui.addViewWithMargin(container, ui.textView("${cart.cinemaName} • Phòng $roomName", 12f, BangMauUngDung.TextPrimary), 6)
        ui.addViewWithMargin(
            container,
            ui.textView("${cart.showDate} • ${cart.showTime} • $formatLabel", 12f, BangMauUngDung.TextSecondary),
            15
        )

        // Thanh đồng hồ giữ ghế đếm ngược thực tế (CountDownTimer)
        val timerBanner = ui.linearLayout(horizontal = true).apply {
            background = ui.roundedBackground(BangMauUngDung.TimerBannerSurface, 12)
            setPadding(ui.dp(13), ui.dp(12), ui.dp(13), ui.dp(12))
        }
        timerBanner.addView(
            ui.textView("⏱  Thời gian giữ ghế", 13f, BangMauUngDung.TextPrimary),
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        )
        val countdownText = ui.textView(ctx.state.seatHoldTimer.formattedRemaining(), 15f, BangMauUngDung.AccentRed, bold = true)
        timerBanner.addView(countdownText)
        ui.addViewWithMargin(container, timerBanner, 22)

        ctx.state.seatHoldTimer.attachTextView(countdownText)
        ctx.state.seatHoldTimer.startIfNeeded {
            cart.selectedSeats.clear()
            ui.showConfirmDialog(
                title = "Hết thời gian giữ ghế",
                message = "Phiên giữ ghế 10 phút đã hết. Vui lòng chọn lại vị trí ghế.",
                confirmText = "Chọn lại"
            ) {
                ctx.state.seatHoldTimer.reset()
                ctx.rerender()
            }
        }

        // Đường cong màn hình chiếu
        ui.addViewWithMargin(container, VeManChieuCongView(ctx.activity), 6)
        ui.addViewWithMargin(
            container,
            ui.textView("MÀN HÌNH", 12f, BangMauUngDung.TextSecondary).apply { gravity = Gravity.CENTER },
            20
        )

        // Sơ đồ ghế lấy trạng thái & giá thực từ SQLite
        val seatMap = cart.seatInfoMap
        val fallbackBooked = TrangThaiGioDatVe.fallbackOccupiedSeats

        for (rowChar in 'A'..'H') {
            val rowLayout = ui.linearLayout(horizontal = true).apply { gravity = Gravity.CENTER_VERTICAL }
            rowLayout.addView(
                ui.textView(rowChar.toString(), 12f, BangMauUngDung.TextSecondary),
                LinearLayout.LayoutParams(ui.dp(27), ui.dp(28))
            )

            for (seatNumber in 1..10) {
                val seatCode = "$rowChar$seatNumber"
                val seatInfo = seatMap[seatCode]
                val isBooked = seatInfo?.isBooked ?: (seatCode in fallbackBooked)
                val isSelected = seatCode in cart.selectedSeats
                val isVip = seatInfo?.isVip ?: (rowChar in listOf('E', 'F', 'G'))

                val fillColor = when {
                    isSelected -> BangMauUngDung.AccentRed
                    isBooked -> BangMauUngDung.SeatBooked
                    isVip -> BangMauUngDung.SeatVipBackground
                    else -> BangMauUngDung.SeatAvailable
                }

                val seatView = TextView(ctx.activity).apply {
                    text = ""
                    gravity = Gravity.CENTER
                    background = if (isVip && !isSelected && !isBooked) {
                        ui.borderedBackground(BangMauUngDung.GoldHighlight, fillColor, 5)
                    } else {
                        ui.roundedBackground(fillColor, 5)
                    }
                    setOnClickListener {
                        if (isBooked) {
                            ui.showToast("Ghế đã được đặt")
                            return@setOnClickListener
                        }
                        if (isSelected) {
                            cart.selectedSeats.remove(seatCode)
                        } else if (cart.selectedSeats.size >= MAX_SEATS_PER_ORDER) {
                            ui.showToast("Chọn tối đa $MAX_SEATS_PER_ORDER ghế")
                        } else {
                            cart.selectedSeats.add(seatCode)
                        }
                        ctx.rerender()
                    }
                }
                rowLayout.addView(
                    seatView,
                    LinearLayout.LayoutParams(0, ui.dp(23), 1f).apply {
                        marginEnd = ui.dp(5)
                        bottomMargin = ui.dp(5)
                    }
                )
                if (seatNumber == 5) {
                    rowLayout.addView(View(ctx.activity), LinearLayout.LayoutParams(ui.dp(10), ui.dp(1)))
                }
            }
            ui.addViewWithMargin(container, rowLayout, 3)
        }

        val stdPrice = TienIchDinhDang.formatCurrency(cart.ticketPrice)
        val vipPrice = TienIchDinhDang.formatCurrency(cart.ticketPrice + ThongTinGhe.VIP_SURCHARGE)

        if (isDuoMode) {
            ui.addSectionBlock(
                parent = container,
                heading = "BEST DUO · F4 – F5 (Ghế VIP)",
                description = "Hai ghế liền nhau • Thường $stdPrice • VIP $vipPrice"
            ) {
                ui.showToast("Gợi ý ghế đôi trung tâm")
            }
        } else {
            ui.addViewWithMargin(
                container,
                ui.textView("■ Trống ($stdPrice)   🟥 Đang chọn   ■ Đã đặt   □ VIP ($vipPrice)", 11f, BangMauUngDung.TextSecondary),
                12
            )
            ui.addViewWithMargin(
                container,
                ui.textView("Ghế hàng E, F, G là ghế VIP trung tâm (+20.000đ / ghế).", 11f, BangMauUngDung.GoldHighlight),
                16
            )
        }

        val seatSummary = cart.selectedSeats.sorted().joinToString(", ") { code ->
            if (cart.isVipSeat(code)) "$code (VIP)" else code
        }
        ui.addInfoRow(container, "Ghế đang chọn", seatSummary.ifBlank { "Chưa chọn" })
        ui.addViewWithMargin(
            container,
            ui.textView(TienIchDinhDang.formatCurrency(cart.seatTotal()), 21f, BangMauUngDung.GoldHighlight, bold = true).apply {
                gravity = Gravity.END
            },
            13
        )

        ui.addButton(container, "Tiếp tục") {
            when {
                cart.selectedSeats.isEmpty() -> ui.showToast("Hãy chọn ít nhất một ghế")
                isDuoMode && (cart.selectedSeats.size != 2 || !cart.areSelectedSeatsAdjacent()) ->
                    ui.showToast("Chọn hai ghế liền nhau")
                else -> ctx.navigate(
                    if (isDuoMode) DuongDanManHinh.DUO_COMBO_SELECTION else DuongDanManHinh.COMBO_SELECTION
                )
            }
        }
    }

    companion object {
        private const val MAX_SEATS_PER_ORDER = 2
    }
}
