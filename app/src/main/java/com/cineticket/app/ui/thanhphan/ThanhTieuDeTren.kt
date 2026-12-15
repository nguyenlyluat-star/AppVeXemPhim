package com.cineticket.app.ui.thanhphan

import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import com.cineticket.app.R
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.theme.BangMauUngDung
import com.cineticket.app.tienich.TienIchDinhDang

/**
 * Thành phần thanh tiêu đề phía trên (Header / TopBar) sử dụng Vector Drawable Icons sắc nét:
 * - Ở Trang chủ: cụm Avatar + lời chào (bấm vào mở Cá nhân), nút Admin (nếu là Admin) và nút Chuông (mở Thông báo).
 * - Ở các màn hình con: nút Quay lại (`42dp × 42dp`) và tiêu đề màn hình từ `DuongDanManHinh`.
 */
object ThanhTieuDeTren {

    fun render(
        headerContainer: LinearLayout,
        route: DuongDanManHinh,
        userName: String,
        isAdmin: Boolean,
        ui: ThanhPhanGiaoDien,
        onBackClick: () -> Unit,
        onProfileClick: () -> Unit,
        onNotificationClick: () -> Unit,
        onAdminClick: () -> Unit
    ) {
        headerContainer.removeAllViews()
        headerContainer.setBackgroundColor(BangMauUngDung.Background)
        if (route == DuongDanManHinh.SPLASH || route == DuongDanManHinh.ONBOARDING) return

        val topBar = ui.linearLayout(horizontal = true).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(ui.dp(16), ui.dp(12), ui.dp(16), ui.dp(12))
        }

        if (route == DuongDanManHinh.HOME) {
            // Cụm Avatar + lời chào đều bấm được để mở Trang Cá nhân
            val profileArea = ui.linearLayout(horizontal = true).apply {
                gravity = Gravity.CENTER_VERTICAL
                isClickable = true
                isFocusable = true
                setPadding(ui.dp(4), ui.dp(4), ui.dp(8), ui.dp(4))
                setOnClickListener { onProfileClick() }
            }

            val avatarView = ui.textView(
                text = TienIchDinhDang.extractInitials(userName),
                sizeSp = 14f,
                color = BangMauUngDung.AvatarText,
                bold = true
            ).apply {
                gravity = Gravity.CENTER
                isClickable = true
                isFocusable = true
                background = ui.borderedBackground(BangMauUngDung.BorderGold, BangMauUngDung.AvatarSurface, 50)
                setOnClickListener { onProfileClick() }
            }
            profileArea.addView(
                avatarView,
                LinearLayout.LayoutParams(ui.dp(44), ui.dp(44)).apply { marginEnd = ui.dp(12) }
            )

            val greeting = ui.linearLayout().apply {
                ui.addViewWithMargin(this, ui.textView("Chào buổi tối,", 12f, BangMauUngDung.TextSecondary), 0)
                ui.addViewWithMargin(this, ui.textView(userName, 18f, BangMauUngDung.TextPrimary, bold = true), 0)
            }
            profileArea.addView(greeting, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            topBar.addView(profileArea, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

            if (isAdmin) {
                val adminIcon = ImageView(headerContainer.context).apply {
                    setImageResource(R.drawable.ic_quan_tri)
                    setColorFilter(BangMauUngDung.GoldHighlight)
                    setPadding(ui.dp(9), ui.dp(9), ui.dp(9), ui.dp(9))
                    background = ui.roundedBackground(BangMauUngDung.ElevatedSurface, 12)
                    contentDescription = "Quản trị"
                    isClickable = true
                    isFocusable = true
                    setOnClickListener { onAdminClick() }
                }
                topBar.addView(
                    adminIcon,
                    LinearLayout.LayoutParams(ui.dp(44), ui.dp(44)).apply { marginEnd = ui.dp(8) }
                )
            }

            val bellIcon = ImageView(headerContainer.context).apply {
                setImageResource(R.drawable.ic_chuong_thong_bao)
                setColorFilter(BangMauUngDung.TextPrimary)
                setPadding(ui.dp(9), ui.dp(9), ui.dp(9), ui.dp(9))
                background = ui.roundedBackground(BangMauUngDung.ElevatedSurface, 12)
                contentDescription = "Thông báo"
                isClickable = true
                isFocusable = true
                setOnClickListener { onNotificationClick() }
            }
            topBar.addView(bellIcon, LinearLayout.LayoutParams(ui.dp(44), ui.dp(44)))
        } else {
            val backButton = ui.linearLayout(horizontal = true).apply {
                gravity = Gravity.CENTER_VERTICAL
                isClickable = true
                isFocusable = true
                setPadding(0, ui.dp(4), ui.dp(12), ui.dp(4))
                setOnClickListener { onBackClick() }
            }
            val backIcon = ImageView(headerContainer.context).apply {
                setImageResource(R.drawable.ic_quay_lai)
                setColorFilter(BangMauUngDung.TextPrimary)
                setPadding(ui.dp(6), ui.dp(8), ui.dp(6), ui.dp(8))
                contentDescription = "Quay lại"
                isClickable = true
                isFocusable = true
                background = ui.roundedBackground(BangMauUngDung.ElevatedSurface, 12)
                setOnClickListener { onBackClick() }
            }
            backButton.addView(
                backIcon,
                LinearLayout.LayoutParams(ui.dp(44), ui.dp(44)).apply { marginEnd = ui.dp(10) }
            )
            backButton.addView(
                ui.textView(route.title, 18f, BangMauUngDung.TextPrimary, bold = true)
            )
            topBar.addView(
                backButton,
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            )
        }

        headerContainer.addView(
            topBar,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )
    }
}
