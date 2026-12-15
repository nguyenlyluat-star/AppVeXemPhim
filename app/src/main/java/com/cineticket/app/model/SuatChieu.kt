package com.cineticket.app.model

/** Suất chiếu kết hợp thông tin phim và rạp (JOIN `showtimes`, `movies`, `cinemas`). */
data class SuatChieu(
    val id: Long,
    val movieId: String,
    val movieTitle: String,
    val cinemaId: String,
    val cinemaName: String,
    val cinemaAddress: String,
    val roomName: String,
    val showDate: String,
    val startTime: String,
    val format: String,
    val price: Int
)
