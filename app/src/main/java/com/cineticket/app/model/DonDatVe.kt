package com.cineticket.app.model

/** Đơn đặt vé điện tử (bảng `bookings` kèm danh sách ghế từ `booking_seats`). */
data class DonDatVe(
    val id: Long,
    val bookingCode: String,
    val movieTitle: String,
    val cinemaName: String,
    val roomName: String,
    val showDate: String,
    val startTime: String,
    val seats: List<String>,
    val totalAmount: Int,
    val discountAmount: Int,
    val paymentMethod: String,
    val status: String,
    val isDuo: Boolean,
    val checkedIn: Boolean
) {
    companion object {
        const val STATUS_PAID = "PAID"
        const val STATUS_CHECKED_IN = "CHECKED_IN"
        const val STATUS_CANCELLED = "CANCELLED"
    }
}
