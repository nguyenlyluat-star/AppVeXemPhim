package com.cineticket.app.ui.manhinh.canhan

import android.widget.LinearLayout
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung

/** Màn hình Chỉnh sửa hồ sơ cá nhân và cập nhật vào bảng `users` trong SQLite. */
class ManHinhChinhSuaHoSo : ManHinhCoSo {
    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        val state = ctx.state
        val latestUser = ctx.authRepository.getUserById(state.currentUserId)

        ui.addScreenHeader(container, "Chỉnh sửa hồ sơ", "Cập nhật thông tin cá nhân")

        val nameInput = ui.addTextInput(container, "Họ tên", latestUser?.fullName ?: state.userName)
        val emailInput = ui.addTextInput(container, "Email", latestUser?.email ?: state.userEmail)
        ui.addTextInput(container, "Ngày sinh", "15/08/1998")
        val phoneInput = ui.addTextInput(container, "Số điện thoại", latestUser?.phone ?: state.userPhone)
        ui.addCheckBox(container, "Nhận thông báo", checked = true, textColor = BangMauUngDung.TextPrimary)

        ui.addButton(container, "Lưu thay đổi") {
            val newName = nameInput.text.toString().trim()
            val newEmail = emailInput.text.toString().trim()
            val newPhone = phoneInput.text.toString().trim()

            if (newName.isBlank() || !newEmail.contains("@")) {
                ui.showToast("Tên hoặc email chưa hợp lệ")
                return@addButton
            }
            val updated = ctx.authRepository.updateUserProfile(
                userId = state.currentUserId,
                fullName = newName,
                email = newEmail,
                phone = newPhone
            )
            if (!updated) {
                ui.showToast("Email này đang được tài khoản khác sử dụng")
            } else {
                state.userName = newName
                state.userEmail = newEmail
                state.userPhone = newPhone
                ctx.sessionManager.userName = newName
                ctx.sessionManager.userEmail = newEmail
                ui.showToast("Đã cập nhật hồ sơ")
                ctx.navigate(DuongDanManHinh.PROFILE)
            }
        }
    }
}
