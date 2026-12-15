package com.cineticket.app.model

/** Mã khuyến mãi áp dụng khi đặt vé (bảng `promotions`). */
data class KhuyenMai(
    val code: String,
    val title: String,
    val discountAmount: Int,
    val minOrder: Int,
    val expiryDate: String
)
