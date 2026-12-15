package com.cineticket.app.ui.manhinh.datve

import android.view.Gravity
import android.widget.LinearLayout
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung
import com.cineticket.app.tienich.TienIchDinhDang
import com.cineticket.app.tienich.ThongBaoHeThongAndroid

/**
 * Màn hình Thanh toán:
 * - Đồng bộ đồng hồ đếm ngược `SeatHoldTimer`.
 * - Tạo đơn đặt vé bằng SQLite Transaction (`bookingRepository.createBooking`).
 * - Bắn **Thông báo hệ thống Android thật** (`LocalNotificationHelper`) lên thanh trạng thái.
 */
class ManHinhThanhToan : ManHinhCoSo {

    private data class PaymentOption(val name: String, val icon: String, val subtitle: String, val duoSupported: Boolean)

    private val paymentOptions = listOf(
        PaymentOption("MoMo", "M", "Ví MoMo •••• 4567", duoSupported = true),
        PaymentOption("ZaloPay", "Z", "Ví điện tử ZaloPay", duoSupported = true),
        PaymentOption("VNPay", "V", "Quét mã thanh toán", duoSupported = true),
        PaymentOption("Thẻ ATM/Visa", "▣", "Thẻ nội địa & quốc tế", duoSupported = false),
        PaymentOption("Apple Pay", "▯", "Thanh toán qua Apple Pay", duoSupported = false)
    )

    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        val cart = ctx.state.bookingCart

        // Thanh đồng hồ đếm ngược đồng bộ từ bước Chọn ghế
        val timerBanner = ui.linearLayout(horizontal = true).apply {
            background = ui.roundedBackground(BangMauUngDung.TimerBannerSurface, 12)
            setPadding(ui.dp(14), ui.dp(13), ui.dp(14), ui.dp(13))
        }
        timerBanner.addView(
            ui.textView("⏱  Thời gian giữ ghế", 13f, BangMauUngDung.TextPrimary),
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        )
        val countdownView = ui.textView(ctx.state.seatHoldTimer.formattedRemaining(), 14f, BangMauUngDung.AccentRed, bold = true)
        timerBanner.addView(countdownView)
        ui.addViewWithMargin(container, timerBanner, 18)
        ctx.state.seatHoldTimer.attachTextView(countdownView)

        if (cart.isDuoMode) {
            ui.addViewWithMargin(container, ui.textView(cart.movieTitle, 20f, BangMauUngDung.TextPrimary, bold = true), 10)
            ui.addSectionBlock(
                parent = container,
                heading = "THÀNH VIÊN CINE DUO",
                description = "${ctx.state.userName}  &  ${ctx.state.cineConnect.partnerName}"
            ) {}
            ui.addChipRow(
                container,
                listOf("Một người", "Chia đều"),
                if (cart.isSplitPayment) "Chia đều" else "Một người"
            ) { choice ->
                cart.isSplitPayment = choice == "Chia đều"
                ctx.rerender()
            }
            val perPersonAmount = if (cart.isSplitPayment) cart.grandTotal() / 2 else cart.grandTotal()
            ui.addInfoRow(container, "Số tiền mỗi người", TienIchDinhDang.formatCurrency(perPersonAmount))
        } else {
            ui.addViewWithMargin(container, ui.textView("Thanh toán an tâm.", 24f, BangMauUngDung.TextPrimary, bold = true), 7)
            ui.addViewWithMargin(container, ui.textView("Chọn phương thức phù hợp với bạn.", 14f, BangMauUngDung.TextSecondary), 18)
        }

        paymentOptions
            .filter { !cart.isDuoMode || it.duoSupported }
            .forEach { option ->
                val isSelected = cart.paymentMethod == option.name
                val row = ui.linearLayout(horizontal = true).apply {
                    gravity = Gravity.CENTER_VERTICAL
                    background = ui.borderedBackground(
                        strokeColor = if (isSelected) BangMauUngDung.AccentRed else BangMauUngDung.BorderSubtle,
                        fillColor = if (isSelected) BangMauUngDung.PaymentSelectedSurface else BangMauUngDung.CardSurface,
                        radiusDp = 16
                    )
                    setPadding(ui.dp(12), ui.dp(12), ui.dp(12), ui.dp(12))
                    setOnClickListener {
                        cart.paymentMethod = option.name
                        ctx.rerender()
                    }
                }
                val emblem = ui.textView(
                    text = option.icon,
                    sizeSp = 20f,
                    color = if (option.name == "MoMo") BangMauUngDung.AccentRed else BangMauUngDung.TextPrimary,
                    bold = true
                ).apply {
                    gravity = Gravity.CENTER
                    background = ui.roundedBackground(BangMauUngDung.Background, 11)
                }
                row.addView(
                    emblem,
                    LinearLayout.LayoutParams(ui.dp(42), ui.dp(42)).apply { marginEnd = ui.dp(12) }
                )

                val labels = ui.linearLayout().apply {
                    ui.addViewWithMargin(this, ui.textView(option.name, 14f, BangMauUngDung.TextPrimary, bold = true), 4)
                    ui.addViewWithMargin(this, ui.textView(option.subtitle, 12f, BangMauUngDung.TextSecondary), 0)
                }
                row.addView(labels, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
                row.addView(
                    ui.textView(
                        if (isSelected) "◉" else "◯",
                        23f,
                        if (isSelected) BangMauUngDung.AccentRed else BangMauUngDung.TextSecondary
                    )
                )
                ui.addViewWithMargin(container, row, 11)
            }

        ui.addViewWithMargin(
            container,
            ui.textView("Thông tin thanh toán được bảo mật và mã hóa.", 12f, BangMauUngDung.TextSecondary),
            20
        )
        ui.addInfoRow(container, "Tổng thanh toán", TienIchDinhDang.formatCurrency(cart.grandTotal()))

        ui.addButton(container, "Xác nhận thanh toán") {
            if (cart.selectedSeats.isEmpty()) {
                ui.showToast("Chưa chọn ghế")
                return@addButton
            }
            if (cart.selectedShowtimeId <= 0L) {
                ui.showToast("Không tìm thấy suất chiếu trong cơ sở dữ liệu")
                return@addButton
            }
            try {
                val seatList = cart.selectedSeats.sorted()
                val bookingId = ctx.bookingRepository.createBooking(
                    userId = ctx.state.currentUserId,
                    showtimeId = cart.selectedShowtimeId,
                    seatCodes = seatList,
                    comboQuantities = cart.comboQuantitiesByName(),
                    promoCode = if (cart.discountAmount > 0) cart.promoCode else null,
                    discount = cart.discountAmount,
                    expectedTotal = cart.grandTotal(),
                    paymentMethod = cart.paymentMethod,
                    isDuo = cart.isDuoMode
                )
                ctx.state.seatHoldTimer.stop()

                val savedBooking = ctx.bookingRepository.getBookingById(bookingId)
                cart.currentBookingId = bookingId
                cart.currentBookingCode = savedBooking?.bookingCode.orEmpty()
                cart.hasCreatedTicket = true
                cart.isTicketCheckedIn = false
                ctx.sessionManager.saveLatestBooking(
                    bookingId = cart.currentBookingId,
                    bookingCode = cart.currentBookingCode,
                    hasTicket = true,
                    checkedIn = false
                )

                // Bắn thông báo hệ thống Android thực tế lên thanh trạng thái
                ThongBaoHeThongAndroid.sendBookingNotification(
                    context = ctx.activity,
                    title = "Đặt vé thành công • ${cart.currentBookingCode}",
                    message = "${cart.movieTitle} • ${cart.showDate} ${cart.showTime} • Ghế ${seatList.joinToString(", ")}"
                )

                ctx.navigate(if (cart.isDuoMode) DuongDanManHinh.DUO_BOOKING_SUCCESS else DuongDanManHinh.BOOKING_SUCCESS)
            } catch (error: IllegalStateException) {
                ui.showToast(error.message ?: "Không thể tạo đơn hàng")
                cart.autoPickDefaultSeats(ctx.movieRepository)
                ctx.rerender()
            }
        }
    }
}
