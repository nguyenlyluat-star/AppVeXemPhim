package com.cineticket.app.tienich

import java.security.MessageDigest

/** Tiện ích băm mật khẩu một chiều bằng thuật toán SHA-256 trước khi lưu vào SQLite. */
object MaHoaMatKhau {
    fun sha256(rawPassword: String): String {
        return MessageDigest.getInstance("SHA-256")
            .digest(rawPassword.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
    }
}
