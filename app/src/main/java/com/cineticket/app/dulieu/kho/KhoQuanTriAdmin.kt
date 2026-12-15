package com.cineticket.app.dulieu.kho

import android.content.ContentValues
import android.database.sqlite.SQLiteConstraintException
import com.cineticket.app.dulieu.csdl.CoSoDuLieuCineTicket
import com.cineticket.app.dulieu.csdl.CauTrucBangSQLite.Tables
import com.cineticket.app.dulieu.csdl.DuLieuMauKhoiTao
import com.cineticket.app.model.ThongKeQuanTri
import com.cineticket.app.model.Phim
import com.cineticket.app.model.DoanhThuTheoPhim
import java.util.Locale

/**
 * Repository dành riêng cho chế độ Quản trị viên (Admin):
 * - Thống kê doanh thu tổng quan và theo từng bộ phim.
 * - CRUD Phim (thêm phim mới tự sinh suất chiếu + 80 ghế, chuyển trạng thái, xóa phim).
 * - Thêm suất chiếu mới (tự sinh 80 ghế Thường & VIP trong Transaction).
 */
class KhoQuanTriAdmin(private val dbHelper: CoSoDuLieuCineTicket) {

    fun getDashboardStats(): ThongKeQuanTri {
        val db = dbHelper.readableDatabase
        val totalUsers = queryInt(db, "SELECT COUNT(*) FROM ${Tables.USERS}")
        val totalMovies = queryInt(db, "SELECT COUNT(*) FROM ${Tables.MOVIES}")
        val totalBookings = queryInt(db, "SELECT COUNT(*) FROM ${Tables.BOOKINGS} WHERE status != 'CANCELLED'")
        val totalRevenue = queryInt(
            db,
            "SELECT COALESCE(SUM(total_amount), 0) FROM ${Tables.BOOKINGS} WHERE status != 'CANCELLED'"
        )

        val revenueByMovie = db.rawQuery(
            """SELECT m.title, COUNT(b.id) AS cnt, COALESCE(SUM(b.total_amount), 0) AS rev
               FROM ${Tables.MOVIES} m
               LEFT JOIN ${Tables.SHOWTIMES} s ON s.movie_id = m.id
               LEFT JOIN ${Tables.BOOKINGS} b ON b.showtime_id = s.id AND b.status != 'CANCELLED'
               GROUP BY m.id, m.title
               ORDER BY rev DESC, m.title ASC""",
            null
        ).use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add(
                        DoanhThuTheoPhim(
                            movieTitle = cursor.getString(0),
                            bookingCount = cursor.getInt(1),
                            revenue = cursor.getInt(2)
                        )
                    )
                }
            }
        }

        return ThongKeQuanTri(
            totalUsers = totalUsers,
            totalMovies = totalMovies,
            totalActiveBookings = totalBookings,
            totalRevenue = totalRevenue,
            revenueByMovie = revenueByMovie
        )
    }

    /** Thêm phim mới kèm tự động tạo 2 suất chiếu mặc định (và 80 ghế/suất) trong 1 Transaction. */
    fun addMovieWithDefaultShowtimes(
        title: String,
        genre: String,
        durationMinutes: Int,
        ageRating: String,
        description: String,
        basePrice: Int
    ): Boolean {
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) return false
        val movieId = "MOV_" + System.currentTimeMillis().toString().takeLast(6)

        val db = dbHelper.writableDatabase
        db.beginTransaction()
        return try {
            db.insertOrThrow(
                Tables.MOVIES,
                null,
                ContentValues().apply {
                    put("id", movieId)
                    put("title", cleanTitle)
                    put("genre", genre.trim().ifBlank { "Hành động • Phiêu lưu" })
                    put("duration_minutes", durationMinutes.coerceIn(60, 240))
                    put("age_rating", ageRating.uppercase(Locale.ROOT).ifBlank { "T13" })
                    put("rating", 8.5)
                    put("poster_key", "ORBIT")
                    put("description", description.trim().ifBlank { "Phim mới được thêm từ trang quản trị CineTicket." })
                    put("status", Phim.STATUS_NOW_SHOWING)
                }
            )

            // Tự động tạo suất chiếu mẫu cho 2 rạp để người dùng đặt vé ngay được
            listOf("CGV_DONGKHOI" to "19:00", "CGV_SAIGON" to "20:30").forEach { (cinemaId, time) ->
                val showtimeId = db.insertOrThrow(
                    Tables.SHOWTIMES,
                    null,
                    ContentValues().apply {
                        put("movie_id", movieId)
                        put("cinema_id", cinemaId)
                        put("room_name", "01")
                        put("show_date", "24/10/2026")
                        put("start_time", time)
                        put("format", "2D phụ đề Việt")
                        put("ticket_price", basePrice.coerceAtLeast(50_000))
                    }
                )
                DuLieuMauKhoiTao.generateSeatsForShowtime(
                    db = db,
                    showtimeId = showtimeId,
                    basePrice = basePrice.coerceAtLeast(50_000),
                    seedBookedSamples = false
                )
            }

            db.setTransactionSuccessful()
            true
        } catch (_: SQLiteConstraintException) {
            false
        } finally {
            db.endTransaction()
        }
    }

    /** Chuyển đổi trạng thái phim giữa Đang chiếu (NOW_SHOWING) và Sắp chiếu (COMING_SOON). */
    fun toggleMovieStatus(movieId: String, currentStatus: String) {
        val nextStatus = if (currentStatus == Phim.STATUS_NOW_SHOWING) {
            Phim.STATUS_COMING_SOON
        } else {
            Phim.STATUS_NOW_SHOWING
        }
        dbHelper.writableDatabase.update(
            Tables.MOVIES,
            ContentValues().apply { put("status", nextStatus) },
            "id = ?",
            arrayOf(movieId)
        )
    }

    /**
     * Xóa phim trong 1 Transaction an toàn cho cả DB cài mới v2 lẫn DB nâng cấp từ v1:
     * chỉ từ chối khi phim thật sự đã có đơn đặt vé; nếu chưa có đơn thì dọn sạch dữ liệu con rồi xóa phim.
     */
    fun deleteMovie(movieId: String): Boolean {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        return try {
            val bookingCount = db.rawQuery(
                """SELECT COUNT(*) FROM ${Tables.BOOKINGS} b
                   JOIN ${Tables.SHOWTIMES} s ON s.id = b.showtime_id
                   WHERE s.movie_id = ?""",
                arrayOf(movieId)
            ).use { cursor -> if (cursor.moveToFirst()) cursor.getInt(0) else 0 }

            if (bookingCount > 0) return false

            db.delete(Tables.MOVIE_REVIEWS, "movie_id = ?", arrayOf(movieId))
            db.delete(Tables.MOVIE_FAVORITES, "movie_id = ?", arrayOf(movieId))
            db.delete(Tables.MOVIE_SWIPES, "movie_id = ?", arrayOf(movieId))
            db.execSQL(
                "DELETE FROM ${Tables.SEATS} WHERE showtime_id IN (SELECT id FROM ${Tables.SHOWTIMES} WHERE movie_id = ?)",
                arrayOf(movieId)
            )
            db.delete(Tables.SHOWTIMES, "movie_id = ?", arrayOf(movieId))
            val deleted = db.delete(Tables.MOVIES, "id = ?", arrayOf(movieId)) > 0

            if (deleted) db.setTransactionSuccessful()
            deleted
        } catch (_: Exception) {
            false
        } finally {
            db.endTransaction()
        }
    }

    /** Thêm suất chiếu mới kèm tự động sinh 80 ghế (Thường + VIP) trong Transaction. */
    fun addShowtime(
        movieId: String,
        cinemaId: String,
        showDate: String,
        startTime: String,
        roomName: String,
        format: String,
        basePrice: Int
    ): Boolean {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        return try {
            val showtimeId = db.insertOrThrow(
                Tables.SHOWTIMES,
                null,
                ContentValues().apply {
                    put("movie_id", movieId)
                    put("cinema_id", cinemaId)
                    put("room_name", roomName.ifBlank { "01" })
                    put("show_date", showDate.trim())
                    put("start_time", startTime.trim())
                    put("format", format.ifBlank { "2D phụ đề Việt" })
                    put("ticket_price", basePrice.coerceAtLeast(50_000))
                }
            )
            DuLieuMauKhoiTao.generateSeatsForShowtime(
                db = db,
                showtimeId = showtimeId,
                basePrice = basePrice.coerceAtLeast(50_000),
                seedBookedSamples = false
            )
            db.setTransactionSuccessful()
            true
        } catch (_: SQLiteConstraintException) {
            false
        } finally {
            db.endTransaction()
        }
    }

    private fun queryInt(db: android.database.sqlite.SQLiteDatabase, sql: String): Int {
        return db.rawQuery(sql, null).use { cursor ->
            if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }
}
