package com.cineticket.app.model

/** Thông tin bộ phim lưu trong bảng `movies`. */
data class Phim(
    val id: String,
    val title: String,
    val genre: String,
    val durationMinutes: Int,
    val ageRating: String,
    val rating: Double,
    val posterKey: String,
    val description: String,
    val status: String = STATUS_NOW_SHOWING
) {
    companion object {
        const val STATUS_NOW_SHOWING = "NOW_SHOWING"
        const val STATUS_COMING_SOON = "COMING_SOON"
    }
}
