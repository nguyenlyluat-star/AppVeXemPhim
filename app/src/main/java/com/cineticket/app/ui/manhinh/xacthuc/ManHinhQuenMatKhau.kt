package com.cineticket.app.ui.manhinh.xacthuc

import android.widget.LinearLayout
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung

/**
 * Màn hình Khôi phục mật khẩu 2 bước:
 * Bước 1: Xác minh Email + mã OTP demo (`241026`).
 * Bước 2: Nhập mật khẩu mới và cập nhật trực tiếp SHA-256 vào bảng `users` trong SQLite.
 */
class ManHinhQuenMatKhau : ManHinhCoSo {
    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        val verifiedEmail = ctx.state.forgotPasswordVerifiedEmail

        if (verifiedEmail == null) {
            ui.addScreenHeader(
                container,
                heading = "Xác minh đó là bạn.",
                caption = "Nhập email đã đăng ký. Mã OTP trong bản offline là $DEMO_OTP."
            )

            val emailInput = ui.addTextInput(container, "Email", ctx.state.userEmail)
            ui.addButton(container, "Gửi mã OTP demo") {
                if (emailInput.text.contains("@")) {
                    ui.showToast("Mã OTP demo của bạn là: $DEMO_OTP")
                } else {
                    ui.showToast("Email không hợp lệ")
                }
            }

            val otpInput = ui.addTextInput(container, "Nhập 6 chữ số OTP")
            ui.addButton(container, "Xác nhận OTP") {
                val email = emailInput.text.toString().trim()
                if (!email.contains("@")) {
                    ui.showToast("Vui lòng nhập email hợp lệ")
                } else if (otpInput.text.toString().trim() != DEMO_OTP) {
                    ui.showToast("Mã OTP không đúng")
                } else {
                    ctx.state.forgotPasswordVerifiedEmail = email
                    ui.showToast("Xác thực thành công! Hãy đặt mật khẩu mới.")
                    ctx.rerender()
                }
            }
        } else {
            ui.addScreenHeader(
                container,
                heading = "Đặt mật khẩu mới.",
                caption = "Cập nhật mật khẩu mới cho tài khoản $verifiedEmail trong SQLite."
            )

            val newPassInput = ui.addTextInput(container, "Mật khẩu mới (ít nhất 6 ký tự)", isPassword = true)
            val confirmInput = ui.addTextInput(container, "Xác nhận mật khẩu mới", isPassword = true)

            ui.addButton(container, "Cập nhật mật khẩu") {
                val newPass = newPassInput.text.toString()
                val confirm = confirmInput.text.toString()
                when {
                    newPass.length < 6 -> ui.showToast("Mật khẩu mới cần ít nhất 6 ký tự")
                    newPass != confirm -> ui.showToast("Mật khẩu xác nhận không khớp")
                    else -> {
                        val ok = ctx.authRepository.resetPasswordByEmail(verifiedEmail, newPass)
                        if (!ok) {
                            ui.showToast("Không tìm thấy tài khoản với email $verifiedEmail")
                        } else {
                            ctx.state.forgotPasswordVerifiedEmail = null
                            ctx.state.userEmail = verifiedEmail
                            ui.showConfirmDialog(
                                title = "Đổi mật khẩu thành công",
                                message = "Mật khẩu mới đã được băm SHA-256 và lưu vào SQLite. Bạn có thể đăng nhập ngay.",
                                confirmText = "Về đăng nhập"
                            ) {
                                ctx.navigate(DuongDanManHinh.LOGIN)
                            }
                        }
                    }
                }
            }

            ui.addViewWithMargin(
                container,
                ui.textView("Tài khoản đang khôi phục: $verifiedEmail", 12f, BangMauUngDung.TextSecondary),
                8
            )
        }
    }

    companion object {
        private const val DEMO_OTP = "241026"
    }
}
