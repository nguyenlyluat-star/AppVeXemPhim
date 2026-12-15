package com.cineticket.app.ui.manhinh.congdong

import android.widget.LinearLayout
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung

/** Màn hình Tìm bạn cùng gu điện ảnh (CineMatch). */
class ManHinhTimBanCungGu : ManHinhCoSo {
    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        val connect = ctx.state.cineConnect

        ui.addScreenHeader(container, "Tìm bạn cùng gu", "Kết nối vì phim ảnh • Tôn trọng quyền riêng tư")

        if (!connect.isDiscoveryEnabled) {
            ui.addViewWithMargin(
                container,
                ui.textView(
                    "Khám phá hồ sơ đang tắt. Bạn có thể bật trong quyền riêng tư.",
                    13f,
                    BangMauUngDung.TextSecondary
                ),
                12
            )
        }

        ui.addMovieCard(
            parent = container,
            movieTitle = "${connect.partnerName} • 91% hợp gu",
            subtitle = "Cùng yêu phim viễn tưởng và hành động"
        ) {
            ctx.navigate(DuongDanManHinh.FRIEND_PROFILE)
        }

        ui.addButton(container, "Lời mời kết nối", primary = false) {
            ctx.navigate(DuongDanManHinh.MATCH_INVITES)
        }
        ui.addButton(container, "Cài đặt khám phá", primary = false) {
            ctx.navigate(DuongDanManHinh.PRIVACY_SETTINGS)
        }
    }
}
