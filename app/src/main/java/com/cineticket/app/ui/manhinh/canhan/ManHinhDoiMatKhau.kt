package com.cineticket.app.ui.manhinh.canhan

import android.widget.LinearLayout
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh

/** Màn hình Đổi mật khẩu: kiểm tra mật khẩu hiện tại bằng SHA-256 và cập nhật mật khẩu mới vào SQLite. */
class ManHinhDoiMatKhau : ManHinhCoSo {
    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        ui.addScreenHeader(
            container,
            heading = "Đổi mật khẩu",
            caption = "Mật khẩu mới sẽ được mã hóa SHA-256 trước khi lưu vào cơ sở dữ liệu."
        )

        val currentPass = ui.addTextInput(container, "Mật khẩu hiện tại", isPassword = true)
        val newPass = ui.addTextInput(container, "Mật khẩu mới (ít nhất 6 ký tự)", isPassword = true)
        val confirmPass = ui.addTextInput(container, "Xác nhận mật khẩu mới", isPassword = true)

        ui.addButton(container, "Lưu mật khẩu mới") {
            val oldValue = currentPass.text.toString()
            val newValue = newPass.text.toString()
            val confirmValue = confirmPass.text.toString()

            when {
                oldValue.isBlank() -> ui.showToast("Vui lòng nhập mật khẩu hiện tại")
                newValue.length < 6 -> ui.showToast("Mật khẩu mới cần ít nhất 6 ký tự")
                newValue != confirmValue -> ui.showToast("Mật khẩu xác nhận không khớp")
                else -> {
                    val updated = ctx.authRepository.changePassword(ctx.state.currentUserId, oldValue, newValue)
                    if (!updated) {
                        ui.showToast("Mật khẩu hiện tại không chính xác")
                    } else {
                        ui.showToast("Đã cập nhật mật khẩu mới thành công!")
                        ctx.navigate(DuongDanManHinh.PROFILE)
                    }
                }
            }
        }
    }
}
