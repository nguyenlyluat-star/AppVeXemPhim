package com.cineticket.app.ui.manhinh.xacthuc

import android.widget.LinearLayout
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung

/** Màn hình giới thiệu các tính năng nổi bật của ứng dụng (Onboarding). */
class ManHinhGioiThieu : ManHinhCoSo {
    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        ui.addScreenHeader(
            container,
            heading = "Cả thế giới điện ảnh, trong tay bạn.",
            caption = "Khám phá phim, chọn suất chiếu và đặt vé chỉ trong vài bước."
        )

        val highlights = listOf(
            "🎞️  Phim hay mỗi ngày" to "Hàng loạt bộ phim và gợi ý theo sở thích.",
            "🎟️  Chọn ghế nhanh" to "Xem sơ đồ ghế, thêm combo và ưu đãi.",
            "👥  CineConnect" to "Cùng bạn bè chọn phim và đặt vé đôi."
        )
        highlights.forEach { (title, desc) ->
            ui.addCard(container) { card ->
                ui.addViewWithMargin(card, ui.textView(title, 19f, BangMauUngDung.TextPrimary, bold = true))
                ui.addViewWithMargin(card, ui.textView(desc, 14f, BangMauUngDung.TextSecondary))
            }
        }

        ui.addButton(container, "Tiếp tục") {
            ctx.navigate(DuongDanManHinh.LOGIN)
        }
        ui.addButton(container, "Bỏ qua", primary = false) {
            val demoUser = ctx.authRepository.getDemoUser()
            val userId = demoUser?.id ?: 1L
            ctx.state.isSignedIn = true
            if (demoUser != null) {
                ctx.state.userName = demoUser.fullName
                ctx.state.userEmail = demoUser.email
                ctx.state.userPhone = demoUser.phone.orEmpty()
                ctx.state.userRole = demoUser.role
                ctx.sessionManager.saveSignedInUser(demoUser.id, demoUser.fullName, demoUser.email, demoUser.role)
            } else {
                ctx.sessionManager.isSignedIn = true
            }
            ctx.syncUserData(userId)
            ctx.navigator.navigateAndClearHistory(DuongDanManHinh.HOME)
        }
    }
}
