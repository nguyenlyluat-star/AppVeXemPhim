package com.cineticket.app.trangthai

import com.cineticket.app.dulieu.cucbo.QuanLyPhienDangNhap
import com.cineticket.app.dulieu.kho.KhoDatVeVaGiaoDich
import com.cineticket.app.dulieu.kho.KhoCongDongCineConnect
import com.cineticket.app.model.DonDatVe
import com.cineticket.app.model.NguoiDung

/**
 * Trạng thái tổng thể của ứng dụng, tách bạch thành các nhóm rõ ràng:
 * phiên người dùng (kèm phân quyền Admin), bộ lọc giao diện, giỏ đặt vé, cộng đồng & đồng hồ giữ ghế.
 */
class TrangThaiUngDung {
    // 1. Phiên người dùng & phân quyền
    var currentUserId: Long = 1L
    var isSignedIn: Boolean = false
    var userName: String = "Minh Anh"
    var userEmail: String = "minhanh@email.com"
    var userPhone: String = "0901234567"
    var userRole: String = NguoiDung.ROLE_USER

    val isAdmin: Boolean
        get() = userRole.equals(NguoiDung.ROLE_ADMIN, ignoreCase = true)

    // 2. Trạng thái tab, bộ lọc & biểu mẫu
    var homeMovieTab: String = "Đang chiếu"
    var myTicketsTab: String = "Sắp chiếu"
    var notificationTab: String = "Tất cả"
    var cinePassTab: String = "Tem phim"
    var adminTab: String = "Thống kê"
    var searchKeyword: String = ""
    var filterGenre: String = "Tất cả"
    var filterAgeRating: String = "Tất cả"
    var reviewSelectedStars: Int = 5
    var forgotPasswordVerifiedEmail: String? = null

    // 3. Trạng thái nghiệp vụ chuyên biệt
    val bookingCart = TrangThaiGioDatVe()
    val cineConnect = TrangThaiCineConnect()
    val seatHoldTimer = DongHoGiuGhe()

    fun syncUserData(
        userId: Long,
        socialRepository: KhoCongDongCineConnect,
        bookingRepository: KhoDatVeVaGiaoDich,
        sessionManager: QuanLyPhienDangNhap
    ) {
        currentUserId = userId

        val privacy = socialRepository.getPrivacySettings(userId)
        cineConnect.isDiscoveryEnabled = privacy.discoveryEnabled

        cineConnect.selectedGenres.clear()
        cineConnect.selectedGenres.addAll(
            socialRepository.getUserInterests(userId).ifEmpty { setOf("Viễn tưởng", "Hành động") }
        )

        cineConnect.favoriteMovieIds.clear()
        cineConnect.favoriteMovieIds.addAll(socialRepository.getFavoriteMovieIds(userId))

        cineConnect.swipedMovieCount = socialRepository.getMovieSwipeCount(userId)

        val latestActiveBooking = bookingRepository
            .getBookings(userId)
            .firstOrNull { it.status != DonDatVe.STATUS_CANCELLED }

        bookingCart.currentBookingId = latestActiveBooking?.id ?: 0L
        bookingCart.currentBookingCode = latestActiveBooking?.bookingCode.orEmpty()
        bookingCart.hasCreatedTicket = latestActiveBooking != null
        bookingCart.isTicketCheckedIn = latestActiveBooking?.checkedIn == true

        sessionManager.userId = userId
        sessionManager.saveLatestBooking(
            bookingId = bookingCart.currentBookingId,
            bookingCode = bookingCart.currentBookingCode,
            hasTicket = bookingCart.hasCreatedTicket,
            checkedIn = bookingCart.isTicketCheckedIn
        )
    }
}
