package com.cineticket.app.model

/** Thông báo gửi đến người dùng (bảng `notifications`). */
data class ThongBao(
    val title: String,
    val message: String,
    val category: String
) {
    companion object {
        const val CATEGORY_SYSTEM = "SYSTEM"
        const val CATEGORY_PROMOTION = "PROMOTION"
        const val CATEGORY_TICKET = "TICKET"
    }
}
