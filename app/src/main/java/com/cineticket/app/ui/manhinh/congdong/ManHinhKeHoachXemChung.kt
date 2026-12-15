package com.cineticket.app.ui.manhinh.congdong

import android.widget.LinearLayout
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung

/** Màn hình Tóm tắt kế hoạch xem phim chung trước khi chuyển sang chọn ghế đôi. */
class ManHinhKeHoachXemChung : ManHinhCoSo {
    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        ui.addScreenHeader(container, "Lên kế hoạch chung", "Hai bạn đã sẵn sàng!")

        ui.addCard(container) { card ->
            ui.addViewWithMargin(card, ui.textView("Orbit: Vùng Tối", 22f, BangMauUngDung.TextPrimary, bold = true), 12)
            ui.addInfoRow(card, "Độ hợp gu", "92%")
            ui.addInfoRow(card, "Suất chiếu", "Thứ Bảy • 19:00")
            ui.addInfoRow(card, "Rạp", "CGV Vincom Đồng Khởi")
            ui.addInfoRow(card, "Ghế gợi ý", "F4 – F5")
        }

        ui.addButton(container, "Xem gợi ý ghế đôi") {
            ctx.state.bookingCart.resetForNewBooking(isDuo = true, movieRepository = ctx.movieRepository)
            ctx.state.seatHoldTimer.reset()
            ctx.navigate(DuongDanManHinh.DUO_SEAT_SELECTION)
        }
    }
}
