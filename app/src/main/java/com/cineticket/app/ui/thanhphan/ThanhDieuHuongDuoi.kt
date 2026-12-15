package com.cineticket.app.ui.thanhphan

import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import com.cineticket.app.R
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.theme.BangMauUngDung

/**
 * Thanh điều hướng dưới cùng (Bottom Navigation Bar) với 5 mục chính sử dụng Vector Drawables (`.xml`).
 */
object ThanhDieuHuongDuoi {

    private data class NavTab(val iconRes: Int, val label: String, val route: DuongDanManHinh)

    private val tabs = listOf(
        NavTab(R.drawable.ic_trang_chu, "Trang chủ", DuongDanManHinh.HOME),
        NavTab(R.drawable.ic_rap_chieu, "Rạp", DuongDanManHinh.SHOWTIME_SELECTION),
        NavTab(R.drawable.ic_ve_phim, "Vé của tôi", DuongDanManHinh.MY_TICKETS),
        NavTab(R.drawable.ic_khuyen_mai, "Khuyến mãi", DuongDanManHinh.PROMOTIONS),
        NavTab(R.drawable.ic_ca_nhan, "Cá nhân", DuongDanManHinh.PROFILE)
    )

    fun render(
        footerContainer: LinearLayout,
        currentRoute: DuongDanManHinh,
        ui: ThanhPhanGiaoDien,
        onTabSelected: (DuongDanManHinh) -> Unit
    ) {
        footerContainer.removeAllViews()
        footerContainer.setBackgroundColor(BangMauUngDung.Background)
        if (!currentRoute.showBottomNav) return

        tabs.forEach { tab ->
            val isActive = currentRoute == tab.route
            val tintColor = if (isActive) BangMauUngDung.AccentRed else BangMauUngDung.TextSecondary

            val column = ui.linearLayout().apply {
                gravity = Gravity.CENTER
                setPadding(0, ui.dp(6), 0, ui.dp(4))
                setOnClickListener { onTabSelected(tab.route) }
            }

            val iconView = ImageView(footerContainer.context).apply {
                setImageResource(tab.iconRes)
                setColorFilter(tintColor)
                contentDescription = tab.label
            }
            column.addView(
                iconView,
                LinearLayout.LayoutParams(ui.dp(22), ui.dp(22)).apply { bottomMargin = ui.dp(3) }
            )

            ui.addViewWithMargin(
                column,
                ui.textView(tab.label, 11f, tintColor, bold = isActive).apply { gravity = Gravity.CENTER },
                0
            )
            footerContainer.addView(column, LinearLayout.LayoutParams(0, ui.dp(58), 1f))
        }
    }
}
