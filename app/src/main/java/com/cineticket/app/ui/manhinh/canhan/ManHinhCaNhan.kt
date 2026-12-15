package com.cineticket.app.ui.manhinh.canhan

import android.widget.LinearLayout
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung
import com.cineticket.app.tienich.TienIchDinhDang

/**
 * Màn hình Trang Cá nhân:
 * - Hiển thị Điểm thưởng & Hạng thành viên tính động 100% từ SQLite (`getUserStats`).
 * - Nút chuyển đổi Chế độ Sáng / Tối (`Dark / Light Mode`).
 * - Lối tắt Đổi mật khẩu và Bảng điều khiển Quản trị viên (nếu là Admin).
 */
class ManHinhCaNhan : ManHinhCoSo {
    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        val state = ctx.state
        val stats = ctx.bookingRepository.getUserStats(state.currentUserId)

        val roleBadge = if (state.isAdmin) " • ADMIN" else ""
        ui.addScreenHeader(container, "Cá nhân", "${state.userName}$roleBadge   •   ${state.userEmail}")

        ui.addCard(container) { card ->
            ui.addViewWithMargin(card, ui.textView("♛  ${stats.memberTier}", 18f, BangMauUngDung.GoldHighlight, bold = true))
            ui.addInfoRow(card, "Điểm thưởng CineTicket", "${stats.rewardPoints} điểm")
            ui.addInfoRow(card, "Tổng chi tiêu", TienIchDinhDang.formatCurrency(stats.totalSpent))
            ui.addInfoRow(card, "Vé đã đặt / Check-in", "${stats.activeBookingCount} vé / ${stats.checkedInCount} đã xem")
        }

        if (state.isAdmin) {
            ui.addButton(container, "🛡  Quản trị hệ thống (Admin Dashboard)") {
                ctx.navigate(DuongDanManHinh.ADMIN_DASHBOARD)
            }
        }

        val themeLabel = if (BangMauUngDung.isDarkMode) {
            "☀  Chuyển sang chế độ Sáng (Light Mode)"
        } else {
            "🌙  Chuyển sang chế độ Tối (Dark Mode)"
        }
        ui.addButton(container, themeLabel, primary = false) {
            ctx.toggleTheme()
        }

        val menuItems = listOf(
            "Thông tin cá nhân" to DuongDanManHinh.EDIT_PROFILE,
            "Đổi mật khẩu" to DuongDanManHinh.CHANGE_PASSWORD,
            "Lịch sử giao dịch" to DuongDanManHinh.TRANSACTION_HISTORY,
            "Vé của tôi" to DuongDanManHinh.MY_TICKETS,
            "CinePass của tôi" to DuongDanManHinh.CINE_PASS,
            "Gu điện ảnh & CineConnect" to DuongDanManHinh.CINE_CONNECT,
            "Quyền riêng tư" to DuongDanManHinh.PRIVACY_SETTINGS,
            "Thông báo" to DuongDanManHinh.NOTIFICATIONS
        )
        menuItems.forEach { (label, targetRoute) ->
            ui.addButton(container, "$label  ›", primary = false) {
                ctx.navigate(targetRoute)
            }
        }

        ui.addButton(container, "Đăng xuất", primary = false) {
            ui.showConfirmDialog(
                title = "Đăng xuất",
                message = "Bạn muốn đăng xuất tài khoản?",
                confirmText = "Đăng xuất"
            ) {
                state.isSignedIn = false
                ctx.sessionManager.signOut()
                ctx.navigator.navigateAndClearHistory(DuongDanManHinh.LOGIN)
            }
        }
    }
}
