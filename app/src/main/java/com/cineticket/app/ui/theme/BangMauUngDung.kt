package com.cineticket.app.ui.theme

import android.graphics.Color

/**
 * Hệ thống màu sắc động hỗ trợ 2 chế độ: **Tối (Dark Cinema)** và **Sáng (Light Cinema)**.
 * Lưu lựa chọn người dùng trong `SharedPreferences` thông qua `SessionManager.isDarkTheme`.
 */
object BangMauUngDung {

    var isDarkMode: Boolean = true
        private set

    fun applyMode(dark: Boolean) {
        isDarkMode = dark
    }

    // Nền & thẻ bề mặt
    val Background: Int
        get() = if (isDarkMode) Color.rgb(15, 16, 23) else Color.rgb(244, 245, 249)

    val CardSurface: Int
        get() = if (isDarkMode) Color.rgb(27, 30, 40) else Color.rgb(255, 255, 255)

    val ElevatedSurface: Int
        get() = if (isDarkMode) Color.rgb(34, 38, 48) else Color.rgb(232, 235, 243)

    val HeroBannerSurface: Int
        get() = if (isDarkMode) Color.rgb(49, 37, 32) else Color.rgb(255, 240, 234)

    val DetailHeroSurface: Int
        get() = if (isDarkMode) Color.rgb(31, 25, 27) else Color.rgb(245, 235, 237)

    val ConnectBannerSurface: Int
        get() = if (isDarkMode) Color.rgb(42, 35, 45) else Color.rgb(242, 235, 248)

    val ConnectCardSurface: Int
        get() = if (isDarkMode) Color.rgb(42, 38, 44) else Color.rgb(246, 240, 248)

    val TimerBannerSurface: Int
        get() = if (isDarkMode) Color.rgb(52, 33, 40) else Color.rgb(255, 234, 236)

    val PaymentSelectedSurface: Int
        get() = if (isDarkMode) Color.rgb(49, 32, 40) else Color.rgb(255, 238, 240)

    // Viền & Avatar
    val BorderDefault: Int
        get() = if (isDarkMode) Color.rgb(47, 51, 64) else Color.rgb(209, 214, 226)

    val BorderSubtle: Int
        get() = if (isDarkMode) Color.rgb(52, 56, 69) else Color.rgb(218, 222, 232)

    val BorderGold: Int
        get() = Color.rgb(150, 110, 53)

    val AvatarSurface: Int
        get() = if (isDarkMode) Color.rgb(57, 46, 32) else Color.rgb(254, 243, 215)

    val AvatarText: Int
        get() = if (isDarkMode) Color.rgb(215, 173, 106) else Color.rgb(161, 106, 20)

    // Màu chữ
    val TextPrimary: Int
        get() = if (isDarkMode) Color.rgb(246, 246, 250) else Color.rgb(24, 27, 38)

    val TextSecondary: Int
        get() = if (isDarkMode) Color.rgb(156, 158, 171) else Color.rgb(98, 104, 122)

    val TextWarm: Int
        get() = if (isDarkMode) Color.rgb(208, 180, 153) else Color.rgb(158, 92, 46)

    val TextConnectSub: Int
        get() = if (isDarkMode) Color.rgb(189, 176, 170) else Color.rgb(104, 88, 112)

    val TextBannerSub: Int
        get() = if (isDarkMode) Color.rgb(214, 182, 151) else Color.rgb(122, 92, 130)

    // Điểm nhấn thương hiệu (giữ đồng nhất cả 2 chế độ)
    val AccentRed: Int get() = Color.rgb(255, 71, 79)
    val AccentGradientStart: Int get() = Color.rgb(255, 72, 79)
    val AccentGradientEnd: Int get() = Color.rgb(255, 111, 61)
    val GoldHighlight: Int
        get() = if (isDarkMode) Color.rgb(255, 195, 15) else Color.rgb(204, 136, 0)
    val GoldSoft: Int
        get() = if (isDarkMode) Color.rgb(231, 180, 107) else Color.rgb(176, 112, 24)
    val GoldWarmLabel: Int
        get() = if (isDarkMode) Color.rgb(208, 165, 103) else Color.rgb(168, 108, 28)
    val GoldBannerTag: Int
        get() = if (isDarkMode) Color.rgb(222, 177, 111) else Color.rgb(165, 104, 24)
    val GoldArrow: Int
        get() = if (isDarkMode) Color.rgb(234, 185, 105) else Color.rgb(184, 116, 20)

    // Sơ đồ ghế
    val SeatAvailable: Int
        get() = if (isDarkMode) Color.rgb(108, 118, 134) else Color.rgb(176, 184, 198)
    val SeatVipBackground: Int
        get() = if (isDarkMode) Color.rgb(18, 19, 25) else Color.rgb(255, 248, 224)
    val SeatBooked: Int
        get() = if (isDarkMode) Color.rgb(43, 53, 72) else Color.rgb(88, 96, 114)
    val ScreenArcLine: Int
        get() = if (isDarkMode) Color.rgb(185, 192, 207) else Color.rgb(112, 120, 138)
}
