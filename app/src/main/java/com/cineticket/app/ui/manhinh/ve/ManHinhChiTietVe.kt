package com.cineticket.app.ui.manhinh.ve

import android.view.Gravity
import android.widget.LinearLayout
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.thanhphan.VeMaQrView
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung
import com.cineticket.app.tienich.TienIchDinhDang
import com.cineticket.app.tienich.ThongBaoHeThongAndroid
import com.cineticket.app.tienich.TienIchHeThong
import com.cineticket.app.model.DonDatVe

/**
 * Màn hình Chi tiết vé điện tử sử dụng **QrCodeView (Canvas 2D)** sinh mã QR thật theo `bookingCode`.
 * (Cũng có phiên bản Activity độc lập `TicketDetailActivity` được mở bằng explicit `Intent`.)
 */
class ManHinhChiTietVe(private val mode: TicketMode) : ManHinhCoSo {

    enum class TicketMode { SINGLE, DUO_MEMBER_A, DUO_MEMBER_B }

    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        val cart = ctx.state.bookingCart
        val booking = ctx.bookingRepository.getBookingById(cart.currentBookingId)
        val isDuoTicket = mode != TicketMode.SINGLE
        val memberName = if (mode == TicketMode.DUO_MEMBER_B) {
            ctx.state.cineConnect.partnerName
        } else {
            ctx.state.userName
        }

        val seatLabel = when {
            booking != null && mode == TicketMode.DUO_MEMBER_B ->
                booking.seats.getOrNull(1) ?: booking.seats.lastOrNull().orEmpty()
            booking != null && mode == TicketMode.DUO_MEMBER_A ->
                booking.seats.firstOrNull().orEmpty()
            booking != null -> booking.seats.joinToString(", ")
            else -> cart.selectedSeats.sorted().joinToString(", ")
        }

        val movieTitle = booking?.movieTitle ?: cart.movieTitle
        val showDate = booking?.showDate ?: cart.showDate
        val showTime = booking?.startTime ?: cart.showTime
        val bookingCode = booking?.bookingCode ?: cart.currentBookingCode.ifBlank { "CT-DEMO" }

        ui.addScreenHeader(
            container,
            heading = if (isDuoTicket) "Vé CineDuo • $memberName" else "Chi tiết vé",
            caption = "VÉ ĐIỆN TỬ • MÃ QR ĐỒ HỌA"
        )

        ui.addCard(container) { card ->
            ui.addViewWithMargin(card, ui.textView("CineTicket", 23f, BangMauUngDung.GoldHighlight, bold = true), 10)
            ui.addViewWithMargin(card, ui.textView(movieTitle, 20f, BangMauUngDung.TextPrimary, bold = true), 14)

            val qrHolder = ui.linearLayout().apply {
                gravity = Gravity.CENTER
                setPadding(0, ui.dp(6), 0, ui.dp(10))
            }
            qrHolder.addView(VeMaQrView(ctx.activity, "$bookingCode|$seatLabel", sizeDp = 186))
            ui.addViewWithMargin(card, qrHolder, 6)

            ui.addViewWithMargin(
                card,
                ui.textView("QR sinh từ mã $bookingCode • Chỉ dùng minh họa", 11f, BangMauUngDung.TextSecondary).apply {
                    gravity = Gravity.CENTER
                },
                18
            )
            ui.addInfoRow(card, "Ngày", "$showDate • $showTime")
            ui.addInfoRow(card, "Rạp", booking?.cinemaName ?: cart.cinemaName)
            ui.addInfoRow(card, "Phòng", booking?.roomName ?: "03")
            ui.addInfoRow(card, "Ghế", seatLabel)
            ui.addInfoRow(card, "Mã vé", bookingCode)
            ui.addInfoRow(card, "Tổng đơn", TienIchDinhDang.formatCurrency(booking?.totalAmount ?: cart.grandTotal()))
            ui.addInfoRow(
                card,
                "Trạng thái",
                when (booking?.status) {
                    DonDatVe.STATUS_PAID -> "Đã đặt"
                    DonDatVe.STATUS_CANCELLED -> "Đã hủy"
                    DonDatVe.STATUS_CHECKED_IN -> "Đã sử dụng"
                    else -> "Chưa xác định"
                }
            )
        }

        if (isDuoTicket) {
            val switchLabel = if (mode == TicketMode.DUO_MEMBER_A) {
                "Xem vé ${ctx.state.cineConnect.partnerName}"
            } else {
                "Xem vé ${ctx.state.userName}"
            }
            ui.addButton(container, switchLabel) {
                ctx.navigate(if (mode == TicketMode.DUO_MEMBER_A) DuongDanManHinh.DUO_TICKET_B else DuongDanManHinh.DUO_TICKET_A)
            }
            ui.addButton(container, "Về vé đôi", primary = false) {
                ctx.navigate(DuongDanManHinh.DUO_BOOKING_SUCCESS)
            }
        } else {
            val isCancelled = booking?.status == DonDatVe.STATUS_CANCELLED
            val isCheckedIn = booking?.status == DonDatVe.STATUS_CHECKED_IN ||
                    booking?.checkedIn == true || cart.isTicketCheckedIn

            if (isCancelled) {
                ui.addButton(container, "Vé đã hủy", primary = false) {
                    ctx.navigate(DuongDanManHinh.MY_TICKETS)
                }
            } else if (isCheckedIn) {
                ui.addButton(container, "✓ Đã sử dụng", primary = false) {
                    ctx.navigate(DuongDanManHinh.MY_TICKETS)
                }
            } else {
                ui.addButton(container, "Check-in đã xem") {
                    if (cart.currentBookingId > 0L) {
                        ctx.bookingRepository.checkInBooking(cart.currentBookingId)
                    }

                    cart.isTicketCheckedIn = true
                    ctx.sessionManager.isTicketCheckedIn = true
                    ctx.navigate(DuongDanManHinh.MEMORY_CARD)
                }

                ui.addButton(container, "Hủy vé demo", primary = false) {
                    ui.showConfirmDialog(
                        title = "Hủy vé",
                        message = "Hủy vé trong bản demo? Ghế sẽ được mở lại trong dữ liệu local.",
                        confirmText = "Xác nhận"
                    ) {
                        if (cart.currentBookingId > 0L) {
                            ctx.bookingRepository.cancelBooking(cart.currentBookingId)
                        }

                        cart.hasCreatedTicket = false
                        ctx.sessionManager.hasTicket = false

                        ThongBaoHeThongAndroid.sendBookingNotification(
                            context = ctx.activity,
                            title = "Đã hủy vé • $bookingCode",
                            message = "Ghế $seatLabel của phim $movieTitle đã được trả về trạng thái trống."
                        )

                        ctx.navigate(DuongDanManHinh.MY_TICKETS)
                    }
                }
            }

            ui.addButton(container, "Chia sẻ thông tin vé", primary = false) {
                TienIchHeThong.shareText(
                    ctx.activity,
                    "CineTicket DEMO • $movieTitle • $showDate $showTime • Ghế $seatLabel • Mã $bookingCode"
                )
            }
        }
    }
}
