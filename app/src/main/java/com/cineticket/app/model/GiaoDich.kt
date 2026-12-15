package com.cineticket.app.model

/** Lịch sử giao dịch thanh toán mô phỏng (bảng `transactions`). */
data class GiaoDich(
    val bookingCode: String,
    val movieTitle: String,
    val createdAt: Long,
    val paymentMethod: String,
    val amount: Int,
    val status: String
)
