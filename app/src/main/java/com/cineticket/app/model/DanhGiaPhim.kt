package com.cineticket.app.model

/** Đánh giá và bình luận của người dùng cho từng bộ phim (bảng `movie_reviews`). */
data class DanhGiaPhim(
    val id: Long,
    val movieId: String,
    val userId: Long,
    val authorName: String,
    val rating: Int,
    val comment: String,
    val createdAt: Long
)
