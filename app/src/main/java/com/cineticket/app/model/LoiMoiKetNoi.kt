package com.cineticket.app.model

/** Lời mời kết nối bạn xem phim CineMatch (bảng `cine_match_invites`). */
data class LoiMoiKetNoi(
    val profileName: String,
    val compatibility: Int,
    val status: String
) {
    companion object {
        const val STATUS_PENDING = "PENDING"
        const val STATUS_ACCEPTED = "ACCEPTED"
        const val STATUS_DECLINED = "DECLINED"
    }
}
