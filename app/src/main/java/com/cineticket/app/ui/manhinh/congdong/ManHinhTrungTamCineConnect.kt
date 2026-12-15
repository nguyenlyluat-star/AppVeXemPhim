package com.cineticket.app.ui.manhinh.congdong

import android.view.Gravity
import android.widget.LinearLayout
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung

/** Màn hình Trung tâm CineConnect: lựa chọn CineDuo (xem cùng bạn) hoặc CineMatch (tìm bạn cùng gu). */
class ManHinhTrungTamCineConnect : ManHinhCoSo {
    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui

        ui.addViewWithMargin(container, ui.textView("CINETICKET / CINECONNECT", 11f, BangMauUngDung.GoldWarmLabel, bold = true), 9)
        ui.addViewWithMargin(container, ui.textView("CineConnect", 25f, BangMauUngDung.TextPrimary, bold = true), 20)

        // Banner giới thiệu
        val banner = ui.linearLayout().apply {
            background = ui.roundedBackground(BangMauUngDung.ConnectBannerSurface, 20)
            setPadding(ui.dp(16), ui.dp(21), ui.dp(14), ui.dp(22))
        }
        ui.addViewWithMargin(banner, ui.textView("KHÁM PHÁ CÙNG NHAU", 11f, BangMauUngDung.GoldBannerTag, bold = true), 15)
        ui.addViewWithMargin(banner, ui.textView("Phim hay hơn\nkhi có bạn\nđồng hành.", 25f, BangMauUngDung.TextPrimary, bold = true), 17)
        ui.addViewWithMargin(banner, ui.textView("Mỗi câu chuyện hay đều có người để sẻ chia.", 12f, BangMauUngDung.TextBannerSub), 0)
        ui.addViewWithMargin(container, banner, 24)

        ui.addViewWithMargin(container, ui.textView("CHỌN CÁCH BẠN XEM PHIM", 11f, BangMauUngDung.TextSecondary, bold = true), 15)

        // Thẻ 01: CineDuo
        val duoCard = ui.linearLayout().apply {
            background = ui.roundedBackground(BangMauUngDung.CardSurface, 19)
            setPadding(ui.dp(18), ui.dp(18), ui.dp(18), ui.dp(18))
            setOnClickListener {
                ctx.state.bookingCart.resetForNewBooking(isDuo = true, movieRepository = ctx.movieRepository)
                ctx.navigate(DuongDanManHinh.DUO_ROOM_CREATE)
            }
        }
        ui.addViewWithMargin(duoCard, ui.textView("01 / CINE DUO", 12f, BangMauUngDung.GoldSoft, bold = true), 14)
        ui.addViewWithMargin(duoCard, ui.textView("Xem cùng bạn bè           ♧", 20f, BangMauUngDung.TextPrimary, bold = true), 9)
        ui.addViewWithMargin(duoCard, ui.textView("Mời bạn, ghép gu và chọn phim hợp cả hai.", 13f, BangMauUngDung.TextSecondary), 6)
        ui.addViewWithMargin(duoCard, ui.textView("→", 22f, BangMauUngDung.GoldArrow, bold = true).apply { gravity = Gravity.END }, 0)
        ui.addViewWithMargin(container, duoCard, 15)

        // Thẻ 02: CineMatch
        val matchCard = ui.linearLayout().apply {
            background = ui.roundedBackground(BangMauUngDung.CardSurface, 19)
            setPadding(ui.dp(18), ui.dp(18), ui.dp(18), ui.dp(18))
            setOnClickListener { ctx.navigate(DuongDanManHinh.FIND_FRIENDS) }
        }
        ui.addViewWithMargin(matchCard, ui.textView("02 / CINE MATCH", 12f, BangMauUngDung.GoldSoft, bold = true), 13)
        ui.addViewWithMargin(matchCard, ui.textView("Khám phá cùng gu             ♡", 19f, BangMauUngDung.TextPrimary, bold = true), 10)
        ui.addViewWithMargin(matchCard, ui.textView("Tìm cộng đồng điện ảnh và kết nối an toàn.", 13f, BangMauUngDung.TextSecondary), 5)
        ui.addViewWithMargin(matchCard, ui.textView("→", 22f, BangMauUngDung.GoldArrow, bold = true).apply { gravity = Gravity.END }, 0)
        ui.addViewWithMargin(container, matchCard, 22)

        ui.addViewWithMargin(container, ui.textView("ĐANG DIỄN RA", 12f, BangMauUngDung.GoldSoft, bold = true), 10)
        ui.addSectionBlock(
            parent = container,
            heading = "Phòng DUO2048 · Đã ghép đôi",
            description = "Hai bạn đã có kế hoạch • Xem chi tiết"
        ) {
            ctx.state.cineConnect.isRoomJoined = true
            ctx.navigate(DuongDanManHinh.DUO_ROOM_CONFIRM)
        }

        ui.addButton(container, "Quyền riêng tư & cài đặt", primary = false) {
            ctx.navigate(DuongDanManHinh.PRIVACY_SETTINGS)
        }
    }
}
