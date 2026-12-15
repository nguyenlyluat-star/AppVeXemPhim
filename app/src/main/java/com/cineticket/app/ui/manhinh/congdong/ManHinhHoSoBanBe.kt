package com.cineticket.app.ui.manhinh.congdong

import android.widget.LinearLayout
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung

/** Màn hình Hồ sơ điện ảnh của người bạn cùng gu trong CineMatch. */
class ManHinhHoSoBanBe : ManHinhCoSo {
    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        val connect = ctx.state.cineConnect

        ui.addScreenHeader(container, "Hồ sơ điện ảnh", "${connect.partnerName}  •  91% hợp gu")

        ui.addCard(container) { card ->
            ui.addViewWithMargin(card, ui.textView("THỂ LOẠI YÊU THÍCH", 13f, BangMauUngDung.GoldHighlight, bold = true))
            ui.addViewWithMargin(card, ui.textView("Viễn tưởng • Hành động • Phiêu lưu", 16f, BangMauUngDung.TextPrimary))
            ui.addViewWithMargin(card, ui.textView("Quan tâm: Orbit: Vùng Tối", 14f, BangMauUngDung.TextSecondary))
        }

        ui.addButton(container, "Gửi lời mời kết nối") {
            connect.isInviteAccepted = false
            ui.showToast("Đã gửi lời mời mô phỏng")
            ctx.navigate(DuongDanManHinh.MATCH_INVITES)
        }
        ui.addButton(container, "Chặn / báo cáo hồ sơ (demo)", primary = false) {
            ui.showConfirmDialog(
                title = "Bảo vệ quyền riêng tư",
                message = "Đây là hành động mô phỏng, không liên hệ người thật.",
                confirmText = "Đồng ý"
            ) {
                ui.showToast("Đã ghi nhận trong bản demo")
            }
        }
    }
}
