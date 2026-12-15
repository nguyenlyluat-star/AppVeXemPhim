package com.cineticket.app.ui.manhinh.xacthuc

import android.widget.LinearLayout
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh

/** Màn hình Đăng ký tài khoản mới và lưu xuống bảng `users` trong SQLite. */
class ManHinhDangKy : ManHinhCoSo {
    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        ui.addScreenHeader(
            container,
            heading = "Bắt đầu câu chuyện mới.",
            caption = "Một tài khoản, ngàn trải nghiệm điện ảnh."
        )

        val nameInput = ui.addTextInput(container, "Họ tên")
        val emailInput = ui.addTextInput(container, "Email")
        val phoneInput = ui.addTextInput(container, "Số điện thoại")
        val passInput = ui.addTextInput(container, "Mật khẩu", isPassword = true)
        val confirmInput = ui.addTextInput(container, "Xác nhận mật khẩu", isPassword = true)
        val termsCheckBox = ui.addCheckBox(
            container,
            label = "Tôi đồng ý với Điều khoản sử dụng và Chính sách bảo mật"
        )

        ui.addButton(container, "Tạo tài khoản") {
            val fullName = nameInput.text.toString().trim()
            val email = emailInput.text.toString().trim()
            val phone = phoneInput.text.toString().trim()
            val password = passInput.text.toString()
            val confirmPassword = confirmInput.text.toString()

            when {
                fullName.isBlank() || !email.contains("@") || phone.length < 9 ->
                    ui.showToast("Thông tin đăng ký chưa hợp lệ")
                password.length < 6 ->
                    ui.showToast("Mật khẩu cần ít nhất 6 ký tự")
                password != confirmPassword ->
                    ui.showToast("Mật khẩu xác nhận không khớp")
                !termsCheckBox.isChecked ->
                    ui.showToast("Bạn cần đồng ý với điều khoản")
                else -> {
                    val newUserId = ctx.authRepository.registerUser(fullName, email, phone, password)
                    if (newUserId <= 0L) {
                        ui.showToast("Email này đã được đăng ký")
                    } else {
                        ctx.state.userName = fullName
                        ctx.state.userEmail = email
                        ctx.state.userPhone = phone
                        ctx.state.userRole = com.cineticket.app.model.NguoiDung.ROLE_USER
                        ctx.state.isSignedIn = true
                        ctx.sessionManager.saveSignedInUser(newUserId, fullName, email, com.cineticket.app.model.NguoiDung.ROLE_USER)
                        ctx.syncUserData(newUserId)
                        ctx.navigator.navigateAndClearHistory(DuongDanManHinh.HOME)
                    }
                }
            }
        }
    }
}
