package com.cineticket.app.dulieu.cucbo

import android.content.Context
import com.cineticket.app.model.NguoiDung

/**
 * Quản lý phiên đăng nhập, phân quyền, giao diện Sáng/Tối và thông tin đặt vé gần nhất bằng SharedPreferences.
 */
class QuanLyPhienDangNhap(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var userId: Long
        get() = prefs.getLong(KEY_USER_ID, 1L)
        set(value) = prefs.edit().putLong(KEY_USER_ID, value).apply()

    var isSignedIn: Boolean
        get() = prefs.getBoolean(KEY_SIGNED_IN, false)
        set(value) = prefs.edit().putBoolean(KEY_SIGNED_IN, value).apply()

    var userName: String?
        get() = prefs.getString(KEY_NAME, null)
        set(value) = prefs.edit().putString(KEY_NAME, value).apply()

    var userEmail: String?
        get() = prefs.getString(KEY_EMAIL, null)
        set(value) = prefs.edit().putString(KEY_EMAIL, value).apply()

    var userRole: String
        get() = prefs.getString(KEY_ROLE, NguoiDung.ROLE_USER) ?: NguoiDung.ROLE_USER
        set(value) = prefs.edit().putString(KEY_ROLE, value).apply()

    var isDarkTheme: Boolean
        get() = prefs.getBoolean(KEY_DARK_THEME, true)
        set(value) = prefs.edit().putBoolean(KEY_DARK_THEME, value).apply()

    var lastBookingId: Long
        get() = prefs.getLong(KEY_BOOKING_ID, 0L)
        set(value) = prefs.edit().putLong(KEY_BOOKING_ID, value).apply()

    var lastBookingCode: String
        get() = prefs.getString(KEY_BOOKING_CODE, "") ?: ""
        set(value) = prefs.edit().putString(KEY_BOOKING_CODE, value).apply()

    var hasTicket: Boolean
        get() = prefs.getBoolean(KEY_TICKET, false)
        set(value) = prefs.edit().putBoolean(KEY_TICKET, value).apply()

    var isTicketCheckedIn: Boolean
        get() = prefs.getBoolean(KEY_CHECKED, false)
        set(value) = prefs.edit().putBoolean(KEY_CHECKED, value).apply()

    fun saveSignedInUser(userId: Long, fullName: String, email: String, role: String = NguoiDung.ROLE_USER) {
        prefs.edit()
            .putLong(KEY_USER_ID, userId)
            .putString(KEY_NAME, fullName)
            .putString(KEY_EMAIL, email)
            .putString(KEY_ROLE, role)
            .putBoolean(KEY_SIGNED_IN, true)
            .apply()
    }

    fun saveLatestBooking(bookingId: Long, bookingCode: String, hasTicket: Boolean, checkedIn: Boolean) {
        prefs.edit()
            .putLong(KEY_BOOKING_ID, bookingId)
            .putString(KEY_BOOKING_CODE, bookingCode)
            .putBoolean(KEY_TICKET, hasTicket)
            .putBoolean(KEY_CHECKED, checkedIn)
            .apply()
    }

    fun signOut() {
        prefs.edit().putBoolean(KEY_SIGNED_IN, false).apply()
    }

    companion object {
        private const val PREFS_NAME = "cineticket_demo"
        private const val KEY_USER_ID = "userId"
        private const val KEY_SIGNED_IN = "signedIn"
        private const val KEY_NAME = "name"
        private const val KEY_EMAIL = "email"
        private const val KEY_ROLE = "role"
        private const val KEY_DARK_THEME = "darkTheme"
        private const val KEY_BOOKING_ID = "bookingId"
        private const val KEY_BOOKING_CODE = "bookingCode"
        private const val KEY_TICKET = "ticket"
        private const val KEY_CHECKED = "checked"
    }
}
