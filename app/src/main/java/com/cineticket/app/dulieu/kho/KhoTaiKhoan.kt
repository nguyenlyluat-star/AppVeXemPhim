package com.cineticket.app.dulieu.kho

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteConstraintException
import com.cineticket.app.dulieu.csdl.CoSoDuLieuCineTicket
import com.cineticket.app.dulieu.csdl.CauTrucBangSQLite.Tables
import com.cineticket.app.model.NguoiDung
import com.cineticket.app.tienich.MaHoaMatKhau
import java.util.Locale

/** Repository quản lý xác thực, phân quyền, đổi/khôi phục mật khẩu và hồ sơ người dùng. */
class KhoTaiKhoan(private val dbHelper: CoSoDuLieuCineTicket) {

    fun getDemoUser(): NguoiDung? = dbHelper.readableDatabase.rawQuery(
        "SELECT id, full_name, email, phone, role FROM ${Tables.USERS} WHERE email = ?",
        arrayOf("minhanh@email.com")
    ).use { cursor -> if (cursor.moveToFirst()) cursor.toUser() else null }

    fun getUserById(userId: Long): NguoiDung? = dbHelper.readableDatabase.rawQuery(
        "SELECT id, full_name, email, phone, role FROM ${Tables.USERS} WHERE id = ?",
        arrayOf(userId.toString())
    ).use { cursor -> if (cursor.moveToFirst()) cursor.toUser() else null }

    fun authenticate(account: String, password: String): NguoiDung? {
        val trimmedAccount = account.trim()
        val passwordHash = MaHoaMatKhau.sha256(password)
        return dbHelper.readableDatabase.rawQuery(
            """SELECT id, full_name, email, phone, role
               FROM ${Tables.USERS}
               WHERE (email = ? OR phone = ?) AND password_hash = ?
               LIMIT 1""",
            arrayOf(trimmedAccount, trimmedAccount, passwordHash)
        ).use { cursor -> if (cursor.moveToFirst()) cursor.toUser() else null }
    }

    fun registerUser(fullName: String, email: String, phone: String, password: String): Long {
        return try {
            dbHelper.writableDatabase.insertOrThrow(
                Tables.USERS,
                null,
                ContentValues().apply {
                    put("full_name", fullName.trim())
                    put("email", email.trim().lowercase(Locale.ROOT))
                    put("phone", phone.trim())
                    put("password_hash", MaHoaMatKhau.sha256(password))
                    put("role", NguoiDung.ROLE_USER)
                    put("created_at", System.currentTimeMillis())
                }
            )
        } catch (_: SQLiteConstraintException) {
            -1L
        }
    }

    fun updateUserProfile(userId: Long, fullName: String, email: String, phone: String? = null): Boolean {
        return try {
            val values = ContentValues().apply {
                put("full_name", fullName.trim())
                put("email", email.trim().lowercase(Locale.ROOT))
                if (phone != null) put("phone", phone.trim())
            }
            dbHelper.writableDatabase.update(
                Tables.USERS,
                values,
                "id = ?",
                arrayOf(userId.toString())
            ) > 0
        } catch (_: SQLiteConstraintException) {
            false
        }
    }

    /** Đặt lại mật khẩu mới thật vào SQLite sau khi xác minh OTP. */
    fun resetPasswordByEmail(email: String, newPassword: String): Boolean {
        val updated = dbHelper.writableDatabase.update(
            Tables.USERS,
            ContentValues().apply {
                put("password_hash", MaHoaMatKhau.sha256(newPassword))
            },
            "email = ? COLLATE NOCASE",
            arrayOf(email.trim().lowercase(Locale.ROOT))
        )
        return updated > 0
    }

    /** Đổi mật khẩu tài khoản đang đăng nhập sau khi kiểm tra mật khẩu cũ bằng SHA-256. */
    fun changePassword(userId: Long, currentPassword: String, newPassword: String): Boolean {
        val currentHash = MaHoaMatKhau.sha256(currentPassword)
        val updated = dbHelper.writableDatabase.update(
            Tables.USERS,
            ContentValues().apply {
                put("password_hash", MaHoaMatKhau.sha256(newPassword))
            },
            "id = ? AND password_hash = ?",
            arrayOf(userId.toString(), currentHash)
        )
        return updated > 0
    }

    private fun Cursor.toUser() = NguoiDung(
        id = getLong(0),
        fullName = getString(1),
        email = getString(2),
        phone = getString(3),
        role = getString(4) ?: NguoiDung.ROLE_USER
    )
}
