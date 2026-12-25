package com.cineticket.app.model

/**
 * Thống kê thành viên tính động 100% từ dữ liệu SQLite (`bookings`, `showtimes`, `movies`):
 * dùng cho Điểm thưởng, Hạng thành viên, Tem phim CinePass và tiến độ Thử thách.
 */
data class ThongKeNguoiDung(
    val activeBookingCount: Int,
    val checkedInCount: Int,
    val totalSpent: Int,
    val sciFiWatchedCount: Int,
    val imaxWatchedCount: Int,
    val watchedMovieTitles: Set<String>,
    val watchedGenres: Set<String>
) {
    /** Điểm thưởng: 250 điểm chào mừng + 1 điểm cho mỗi 1.000đ chi tiêu vé. */
    val rewardPoints: Int
        get() = 250 + (totalSpent / 1_000)

    val memberTier: String
        get() = when {
            rewardPoints >= 1_500 -> "Thành viên Kim Cương"
            rewardPoints >= 600 -> "Thành viên Vàng"
            else -> "Thành viên Bạc"
        }

    val unlockedBadgeCount: Int
        get() {
            var count = 1 // Huy hiệu Khởi đầu luôn mở
            if (activeBookingCount >= 1) count++
            if (checkedInCount >= 1) count++
            if (imaxWatchedCount >= 1) count++
            if (sciFiWatchedCount >= 3) count++
            return count
        }
}
