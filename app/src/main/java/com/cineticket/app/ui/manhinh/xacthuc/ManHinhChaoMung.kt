package com.cineticket.app.ui.manhinh.xacthuc

import android.view.Gravity
import android.widget.LinearLayout
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung

/** Màn hình chào mừng khởi động ứng dụng (Splash Screen). */
class ManHinhChaoMung : ManHinhCoSo {
    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        ui.addViewWithMargin(
            container,
            ui.textView("🎬", 80f).apply { gravity = Gravity.CENTER },
            22
        )
        ui.addViewWithMargin(
            container,
            ui.textView("CineTicket", 37f, BangMauUngDung.TextPrimary, bold = true).apply {
                gravity = Gravity.CENTER
            },
            12
        )
        ui.addViewWithMargin(
            container,
            ui.textView("Đặt vé nhanh – Xem phim đã", 17f, BangMauUngDung.TextSecondary).apply {
                gravity = Gravity.CENTER
            },
            34
        )
        ui.addButton(container, "Bắt đầu khám phá") {
            ctx.navigate(DuongDanManHinh.ONBOARDING)
        }
        ui.addButton(container, "Đăng nhập", primary = false) {
            ctx.navigate(DuongDanManHinh.LOGIN)
        }
    }
}
