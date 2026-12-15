package com.cineticket.app.dieuhuong

/**
 * Định nghĩa kiểu an toàn (Type-safe Enum) cho toàn bộ màn hình của CineTicket.
 */
enum class DuongDanManHinh(
    val title: String,
    val showDefaultHeader: Boolean = true,
    val showBottomNav: Boolean = false
) {
    // --- 1. Khởi động & Xác thực (auth) ---
    SPLASH("CineTicket", showDefaultHeader = false),
    ONBOARDING("Giới thiệu", showDefaultHeader = false),
    LOGIN("Đăng nhập"),
    REGISTER("Tạo tài khoản"),
    FORGOT_PASSWORD("Khôi phục mật khẩu"),

    // --- 2. Trang chủ, Khám phá & Khuyến mãi (home) ---
    HOME("Trang chủ", showDefaultHeader = false, showBottomNav = true),
    MOVIE_DETAIL("Chi tiết phim"),
    SEARCH("Tìm kiếm"),
    MOVIE_FILTER("Bộ lọc phim"),
    PROMOTIONS("Khuyến mãi", showBottomNav = true),

    // --- 3. Luồng Đặt vé đơn & Đặt vé đôi (booking) ---
    SHOWTIME_SELECTION("Chọn rạp & suất chiếu"),
    SEAT_SELECTION("Chọn ghế"),
    DUO_SEAT_SELECTION("Chọn ghế đôi"),
    COMBO_SELECTION("Bắp ngon, phim hay"),
    DUO_COMBO_SELECTION("Combo cho hai người"),
    ORDER_SUMMARY("Xác nhận đơn hàng"),
    DUO_ORDER_SUMMARY("Đơn hàng CineDuo"),
    PAYMENT("Phương thức thanh toán"),
    DUO_PAYMENT("Thanh toán vé đôi"),
    BOOKING_SUCCESS("Đặt vé thành công"),
    DUO_BOOKING_SUCCESS("Đặt vé đôi thành công"),

    // --- 4. Vé điện tử & Lịch sử giao dịch (ticket) ---
    MY_TICKETS("Vé của tôi", showBottomNav = true),
    TICKET_DETAIL("Chi tiết vé"),
    DUO_TICKET_A("Vé CineDuo · A"),
    DUO_TICKET_B("Vé CineDuo · B"),
    TRANSACTION_HISTORY("Lịch sử giao dịch"),

    // --- 5. Hồ sơ, Thông báo, CinePass & Quản trị (profile / admin) ---
    NOTIFICATIONS("Thông báo"),
    PROFILE("Cá nhân", showBottomNav = true),
    EDIT_PROFILE("Chỉnh sửa hồ sơ"),
    CHANGE_PASSWORD("Đổi mật khẩu"),
    CINE_PASS("CinePass", showBottomNav = true),
    MEMORY_CARD("Thẻ kỷ niệm"),
    CHALLENGES("Thử thách", showBottomNav = true),
    ADMIN_DASHBOARD("Quản trị CineTicket"),

    // --- 6. Cộng đồng CineConnect / CineDuo / CineMatch (social) ---
    CINE_CONNECT("CineConnect"),
    DUO_ROOM_CREATE("Phòng xem chung"),
    DUO_ROOM_CONFIRM("Xác nhận thành viên"),
    TASTE_PREFERENCES("Gu phim của bạn"),
    MOVIE_SWIPE("Movie Swipe"),
    MATCH_RESULTS("Hai bạn hợp gu!"),
    DUO_PLAN("Lên kế hoạch chung"),
    FIND_FRIENDS("Tìm bạn cùng gu"),
    FRIEND_PROFILE("Hồ sơ điện ảnh"),
    MATCH_INVITES("Lời mời kết nối"),
    PRIVACY_SETTINGS("Quyền riêng tư")
}
