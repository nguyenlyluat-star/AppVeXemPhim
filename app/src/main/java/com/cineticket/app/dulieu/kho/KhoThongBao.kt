package com.cineticket.app.dulieu.kho

import com.cineticket.app.dulieu.csdl.CoSoDuLieuCineTicket
import com.cineticket.app.dulieu.csdl.CauTrucBangSQLite.Tables
import com.cineticket.app.model.ThongBao

/** Repository truy vấn thông báo của người dùng (bảng `notifications`). */
class KhoThongBao(private val dbHelper: CoSoDuLieuCineTicket) {

    fun getNotifications(userId: Long, category: String? = null): List<ThongBao> {
        val sql = if (category == null) {
            "SELECT title, message, category FROM ${Tables.NOTIFICATIONS} WHERE user_id = ? ORDER BY created_at DESC"
        } else {
            "SELECT title, message, category FROM ${Tables.NOTIFICATIONS} WHERE user_id = ? AND category = ? ORDER BY created_at DESC"
        }
        val args = if (category == null) arrayOf(userId.toString()) else arrayOf(userId.toString(), category)

        return dbHelper.readableDatabase.rawQuery(sql, args).use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add(ThongBao(cursor.getString(0), cursor.getString(1), cursor.getString(2)))
                }
            }
        }
    }
}
