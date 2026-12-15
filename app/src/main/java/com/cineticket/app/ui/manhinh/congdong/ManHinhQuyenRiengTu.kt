package com.cineticket.app.ui.manhinh.congdong

import android.widget.LinearLayout
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung

/** Màn hình Cài đặt quyền riêng tư CineConnect (đọc/ghi bảng `privacy_settings`). */
class ManHinhQuyenRiengTu : ManHinhCoSo {
    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        val saved = ctx.socialRepository.getPrivacySettings(ctx.state.currentUserId)
        ctx.state.cineConnect.isDiscoveryEnabled = saved.discoveryEnabled

        ui.addScreenHeader(container, "Quyền riêng tư", "Bạn làm chủ kết nối của mình")
        ui.addViewWithMargin(
            container,
            ui.textView(
                "Không hiển thị thông tin liên hệ hay vị trí chính xác trên hồ sơ công khai.",
                14f,
                BangMauUngDung.TextSecondary
            ),
            18
        )

        val discoveryCheck = ui.addCheckBox(
            container,
            label = "Cho phép khám phá hồ sơ",
            checked = saved.discoveryEnabled,
            textColor = BangMauUngDung.TextPrimary
        )
        val publicProfileCheck = ui.addCheckBox(
            container,
            label = "Hiển thị biệt danh và gu phim",
            checked = saved.publicProfile,
            textColor = BangMauUngDung.TextPrimary
        )

        ui.addViewWithMargin(
            container,
            ui.textView("Kết nối phù hợp độ tuổi • Giới hạn lời mời", 13f, BangMauUngDung.TextSecondary),
            14
        )

        ui.addButton(container, "Lưu cài đặt") {
            ctx.state.cineConnect.isDiscoveryEnabled = discoveryCheck.isChecked
            ctx.socialRepository.savePrivacySettings(
                userId = ctx.state.currentUserId,
                discoveryEnabled = discoveryCheck.isChecked,
                publicProfile = publicProfileCheck.isChecked
            )
            ui.showToast("Đã lưu cài đặt quyền riêng tư vào SQLite")
            ctx.navigate(DuongDanManHinh.CINE_CONNECT)
        }
        ui.addButton(container, "Đã chặn & báo cáo", primary = false) {
            ui.showToast("Danh sách đang trống")
        }
    }
}
