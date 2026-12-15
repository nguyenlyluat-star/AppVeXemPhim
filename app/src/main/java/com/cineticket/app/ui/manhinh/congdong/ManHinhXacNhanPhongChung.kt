package com.cineticket.app.ui.manhinh.congdong

import android.widget.LinearLayout
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung

/** Màn hình Xác nhận cả hai thành viên đã sẵn sàng trong phòng CineDuo. */
class ManHinhXacNhanPhongChung : ManHinhCoSo {
    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        val connect = ctx.state.cineConnect

        ui.addScreenHeader(container, "Cả hai đã có mặt!", "PHÒNG DUO2048 • 2/2 THÀNH VIÊN")

        ui.addCard(container) { card ->
            ui.addInfoRow(card, "Thành viên", ctx.state.userName)
            ui.addInfoRow(card, "Người được mời", connect.partnerName)
            ui.addViewWithMargin(card, ui.textView("✓ Sẵn sàng khám phá gu phim", 15f, BangMauUngDung.GoldHighlight, bold = true))
        }

        listOf("01 • Mời bạn ✓", "02 • Chọn gu phim", "03 • Chọn suất chiếu").forEach { stepLabel ->
            ui.addViewWithMargin(container, ui.textView(stepLabel, 17f, BangMauUngDung.TextPrimary, bold = true), 16)
        }

        ui.addButton(container, "Cùng chọn sở thích") {
            ctx.navigate(DuongDanManHinh.TASTE_PREFERENCES)
        }
    }
}
