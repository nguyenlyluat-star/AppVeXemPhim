package com.cineticket.app.ui.manhinh.datve

import android.view.Gravity
import android.widget.LinearLayout
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.manhinh.ve.ManHinhChiTietVe
import com.cineticket.app.ui.theme.BangMauUngDung
import com.cineticket.app.tienich.TienIchDinhDang

/** Màn hình Thông báo đặt vé thành công, mở `TicketDetailActivity` qua explicit `Intent`. */
class ManHinhDatVeThanhCong : ManHinhCoSo {
    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        val cart = ctx.state.bookingCart
        val booking = ctx.bookingRepository.getBookingById(cart.currentBookingId)
        val bookingCode = booking?.bookingCode ?: cart.currentBookingCode.ifBlank { "CT-DEMO" }

        ui.addScreenHeader(
            container,
            heading = if (cart.isDuoMode) "Đặt vé đôi thành công!" else "Đặt vé thành công!",
            caption = "Ghế đẹp đã sẵn sàng. Hẹn bạn tại rạp!"
        )
        ui.addViewWithMargin(
            container,
            ui.textView("✓", 64f, BangMauUngDung.GoldHighlight, bold = true).apply { gravity = Gravity.CENTER },
            10
        )

        ui.addCard(container) { card ->
            ui.addInfoRow(card, "Mã đặt vé", bookingCode)
            ui.addViewWithMargin(card, ui.textView(booking?.movieTitle ?: cart.movieTitle, 20f, BangMauUngDung.TextPrimary, bold = true), 10)
            ui.addInfoRow(card, "Rạp", booking?.cinemaName ?: cart.cinemaName)
            ui.addInfoRow(card, "Ngày giờ", "${booking?.showDate ?: cart.showDate} • ${booking?.startTime ?: cart.showTime}")
            ui.addInfoRow(card, "Ghế", booking?.seats?.joinToString(", ") ?: cart.selectedSeats.sorted().joinToString(", "))
            ui.addInfoRow(
                card,
                "Đã thanh toán • ${booking?.paymentMethod ?: cart.paymentMethod}",
                TienIchDinhDang.formatCurrency(booking?.totalAmount ?: cart.grandTotal())
            )
        }

        if (cart.isDuoMode) {
            ui.addButton(container, "Xem vé A • ${ctx.state.userName}") {
                ctx.openTicketActivity(cart.currentBookingId, ManHinhChiTietVe.TicketMode.DUO_MEMBER_A)
            }
            ui.addButton(container, "Xem vé B • ${ctx.state.cineConnect.partnerName}", primary = false) {
                ctx.openTicketActivity(cart.currentBookingId, ManHinhChiTietVe.TicketMode.DUO_MEMBER_B)
            }
            ui.addButton(container, "Về CineConnect", primary = false) {
                ctx.navigate(DuongDanManHinh.CINE_CONNECT)
            }
        } else {
            ui.addButton(container, "Xem vé điện tử (QR)") {
                ctx.openTicketActivity(cart.currentBookingId, ManHinhChiTietVe.TicketMode.SINGLE)
            }
            ui.addButton(container, "Về trang chủ", primary = false) {
                ctx.navigate(DuongDanManHinh.HOME)
            }
        }
    }
}
