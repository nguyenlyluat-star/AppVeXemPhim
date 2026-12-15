package com.cineticket.app.ui.manhinh.xacthuc

import android.widget.LinearLayout
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung

/** Màn hình Đăng nhập hỗ trợ phân quyền Người dùng (USER) và Quản trị viên (ADMIN). */
class ManHinhDangNhap : ManHinhCoSo {
    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        ui.addScreenHeader(
            container,
            heading = "Chào mừng trở lại.",
            caption = "Đăng nhập để tiếp tục hành trình điện ảnh cùng CineTicket."
        )

        val accountInput = ui.addTextInput(container, "Email / SĐT", ctx.state.userEmail)
        val passwordInput = ui.addTextInput(container, "Mật khẩu", isPassword = true)

        ui.addButton(container, "Quên mật khẩu?", primary = false) {
            ctx.state.forgotPasswordVerifiedEmail = null
            ctx.navigate(DuongDanManHinh.FORGOT_PASSWORD)
        }

        ui.addButton(container, "Đăng nhập") {
            val account = accountInput.text.toString().trim()
            val password = passwordInput.text.toString()
            if (account.isBlank() || password.isBlank()) {
                ui.showToast("Vui lòng nhập tài khoản và mật khẩu")
                return@addButton
            }
            val user = ctx.authRepository.authenticate(account, password)
            if (user == null) {
                ui.showToast("Email/SĐT hoặc mật khẩu không chính xác")
                return@addButton
            }
            ctx.state.userName = user.fullName
            ctx.state.userEmail = user.email
            ctx.state.userPhone = user.phone.orEmpty()
            ctx.state.userRole = user.role
            ctx.state.isSignedIn = true
            ctx.sessionManager.saveSignedInUser(user.id, user.fullName, user.email, user.role)
            ctx.syncUserData(user.id)
            ctx.navigator.navigateAndClearHistory(DuongDanManHinh.HOME)
        }

        ui.addCard(container) { card ->
            ui.addViewWithMargin(card, ui.textView("TÀI KHOẢN DÙNG THỬ", 11f, BangMauUngDung.GoldHighlight, bold = true), 6)
            ui.addViewWithMargin(card, ui.textView("• Khách hàng: minhanh@email.com / 123456", 12f, BangMauUngDung.TextSecondary), 4)
            ui.addViewWithMargin(card, ui.textView("• Quản trị (Admin): admin@cineticket.com / admin123", 12f, BangMauUngDung.TextSecondary), 0)
        }

        ui.addButton(container, "Chưa có tài khoản? Đăng ký", primary = false) {
            ctx.navigate(DuongDanManHinh.REGISTER)
        }
    }
}
