package com.cineticket.app.model

/** Thông tin chi tiết từng ghế trong một suất chiếu (bảng `seats`), bao gồm loại ghế và giá riêng. */
data class ThongTinGhe(
    val seatCode: String,
    val seatType: String,
    val status: String,
    val price: Int
) {
    val isVip: Boolean get() = seatType.equals(TYPE_VIP, ignoreCase = true)
    val isBooked: Boolean get() = status.equals(STATUS_BOOKED, ignoreCase = true)

    companion object {
        const val TYPE_STANDARD = "STANDARD"
        const val TYPE_VIP = "VIP"
        const val STATUS_AVAILABLE = "AVAILABLE"
        const val STATUS_BOOKED = "BOOKED"
        const val VIP_SURCHARGE = 20_000
    }
}
