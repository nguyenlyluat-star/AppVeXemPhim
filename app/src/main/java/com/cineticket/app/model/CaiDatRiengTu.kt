package com.cineticket.app.model

/** Cài đặt quyền riêng tư CineConnect (bảng `privacy_settings`). */
data class CaiDatRiengTu(
    val discoveryEnabled: Boolean = false,
    val publicProfile: Boolean = true
)
