package com.cineticket.app.ui.manhinh.canhan

import android.widget.LinearLayout
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung
import com.cineticket.app.tienich.TienIchHeThong

/** Màn hình Thẻ kỷ niệm sau khi người dùng check-in xem phim. */
class ManHinhTheKyNiem : ManHinhCoSo {
    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        val cart = ctx.state.bookingCart
        val booking = ctx.bookingRepository.getBookingById(cart.currentBookingId)

        val movieTitle = booking?.movieTitle ?: cart.movieTitle
        val cinemaName = booking?.cinemaName ?: cart.cinemaName
        val showDate = booking?.showDate ?: cart.showDate
        val seatsLabel = booking?.seats?.joinToString(", ") ?: cart.selectedSeats.sorted().joinToString(", ")
        val shortTag = movieTitle.substringBefore(":").uppercase()

        ui.addScreenHeader(container, "Thẻ kỷ niệm", "CineTicket • CinePass")

        ui.addCard(container) { card ->
            ui.addViewWithMargin(card, ui.textView("$shortTag  •  ĐÃ XEM", 25f, BangMauUngDung.GoldHighlight, bold = true), 18)
            ui.addViewWithMargin(card, ui.textView(movieTitle, 18f, BangMauUngDung.TextPrimary, bold = true), 8)
            ui.addInfoRow(card, "Rạp", cinemaName)
            ui.addInfoRow(card, "Ngày xem", showDate)
            ui.addInfoRow(card, "Ghế", seatsLabel)
            ui.addViewWithMargin(card, ui.textView("🎖️  Fan Khoa học viễn tưởng", 15f, BangMauUngDung.GoldHighlight, bold = true))
        }

        ui.addButton(container, "Chia sẻ") {
            TienIchHeThong.shareText(ctx.activity, "Kỷ niệm CinePass: $movieTitle • $showDate")
        }
        ui.addButton(container, "Lưu ảnh (bản demo)", primary = false) {
            ui.showToast("Có thể dùng tính năng chụp màn hình của điện thoại để lưu thẻ")
        }
        ui.addButton(container, "Bộ sưu tập", primary = false) {
            ctx.navigate(DuongDanManHinh.CINE_PASS)
        }
    }
}
