package com.cineticket.app.model

/** Thông tin người dùng lưu trong bảng `users` (hỗ trợ phân quyền `USER` / `ADMIN`). */
data class NguoiDung(
    val id: Long,
    val fullName: String,
    val email: String,
    val phone: String?,
    val role: String = ROLE_USER
) {
    val isAdmin: Boolean
        get() = role.equals(ROLE_ADMIN, ignoreCase = true)

    companion object {
        const val ROLE_USER = "USER"
        const val ROLE_ADMIN = "ADMIN"
    }
}
