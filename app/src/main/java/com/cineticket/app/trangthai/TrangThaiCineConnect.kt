package com.cineticket.app.trangthai

/**
 * Lưu trữ trạng thái tính năng kết nối bạn xem phim CineConnect (CineDuo & CineMatch).
 */
class TrangThaiCineConnect {
    var roomCode: String = "DUO-2048"
    var partnerName: String = "Đức Thắng"
    var isRoomJoined: Boolean = false
    var swipedMovieCount: Int = 0
    var isDiscoveryEnabled: Boolean = false
    var isInviteAccepted: Boolean = false

    val selectedGenres: MutableSet<String> = mutableSetOf("Viễn tưởng", "Hành động")
    val favoriteMovieIds: MutableSet<String> = mutableSetOf()
}
