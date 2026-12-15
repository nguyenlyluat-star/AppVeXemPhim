package com.cineticket.app.ui.manhinh.trangchu

import android.widget.LinearLayout
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung
import com.cineticket.app.tienich.TienIchHeThong

/** Màn hình Danh sách mã khuyến mãi đang hoạt động từ SQLite. */
class ManHinhKhuyenMai : ManHinhCoSo {
    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        ui.addScreenHeader(container, "Khuyến mãi", "Ưu đãi cho tín đồ điện ảnh")

        ctx.bookingRepository.getPromotions().forEach { promo ->
            ui.addCard(container) { card ->
                ui.addViewWithMargin(card, ui.textView(promo.title, 18f, BangMauUngDung.TextPrimary, bold = true), 9)
                ui.addViewWithMargin(card, ui.textView(promo.code, 17f, BangMauUngDung.GoldHighlight, bold = true), 9)
                ui.addViewWithMargin(card, ui.textView("Hạn đến ${promo.expiryDate}", 12f, BangMauUngDung.TextSecondary), 8)
                ui.addButton(card, "Sao chép mã") {
                    TienIchHeThong.copyToClipboard(ctx.activity, "CineTicket Promo", promo.code)
                }
            }
        }

        ui.addButton(container, "Đặt vé ngay", primary = false) {
            ctx.state.bookingCart.resetForNewBooking(isDuo = false, movieRepository = ctx.movieRepository)
            ctx.navigate(DuongDanManHinh.SHOWTIME_SELECTION)
        }
    }
}
