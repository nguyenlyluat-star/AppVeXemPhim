package com.cineticket.app.dulieu.kho

import android.database.Cursor
import com.cineticket.app.dulieu.csdl.CoSoDuLieuCineTicket
import com.cineticket.app.dulieu.csdl.CauTrucBangSQLite.Tables
import com.cineticket.app.model.Phim
import com.cineticket.app.model.ThongTinGhe
import com.cineticket.app.model.SuatChieu

/** Repository truy vấn danh mục phim, rạp, suất chiếu và thông tin giá từng ghế (Thường / VIP). */
class KhoPhimVaSuatChieu(private val dbHelper: CoSoDuLieuCineTicket) {

    fun getMovies(): List<Phim> = dbHelper.readableDatabase.rawQuery(
        """SELECT id, title, genre, duration_minutes, age_rating, rating, poster_key, description, status
           FROM ${Tables.MOVIES}
           ORDER BY CASE status WHEN 'NOW_SHOWING' THEN 0 ELSE 1 END, title""",
        null
    ).use { cursor ->
        buildList { while (cursor.moveToNext()) add(cursor.toMovie()) }
    }

    fun getMovieByTitle(title: String): Phim? = dbHelper.readableDatabase.rawQuery(
        """SELECT id, title, genre, duration_minutes, age_rating, rating, poster_key, description, status
           FROM ${Tables.MOVIES}
           WHERE title = ?""",
        arrayOf(title)
    ).use { cursor -> if (cursor.moveToFirst()) cursor.toMovie() else null }

    fun getCinemas(): List<Pair<String, String>> = dbHelper.readableDatabase.rawQuery(
        "SELECT id, name FROM ${Tables.CINEMAS} ORDER BY name",
        null
    ).use { cursor ->
        buildList { while (cursor.moveToNext()) add(cursor.getString(0) to cursor.getString(1)) }
    }

    fun getDatesForMovie(movieTitle: String): List<String> = dbHelper.readableDatabase.rawQuery(
        """SELECT DISTINCT s.show_date
           FROM ${Tables.SHOWTIMES} s
           JOIN ${Tables.MOVIES} m ON m.id = s.movie_id
           WHERE m.title = ?
           ORDER BY s.id""",
        arrayOf(movieTitle)
    ).use { cursor ->
        buildList { while (cursor.moveToNext()) add(cursor.getString(0)) }
    }

    fun getShowtimes(movieTitle: String, showDate: String): List<SuatChieu> = dbHelper.readableDatabase.rawQuery(
        """SELECT s.id, s.movie_id, m.title, s.cinema_id, c.name, c.address,
                  s.room_name, s.show_date, s.start_time, s.format, s.ticket_price
           FROM ${Tables.SHOWTIMES} s
           JOIN ${Tables.MOVIES} m ON m.id = s.movie_id
           JOIN ${Tables.CINEMAS} c ON c.id = s.cinema_id
           WHERE m.title = ? AND s.show_date = ?
           ORDER BY c.name, s.start_time""",
        arrayOf(movieTitle, showDate)
    ).use { cursor ->
        buildList { while (cursor.moveToNext()) add(cursor.toShowtime()) }
    }

    fun findShowtime(movieTitle: String, cinemaName: String, date: String, time: String): SuatChieu? =
        dbHelper.readableDatabase.rawQuery(
            """SELECT s.id, s.movie_id, m.title, s.cinema_id, c.name, c.address,
                      s.room_name, s.show_date, s.start_time, s.format, s.ticket_price
               FROM ${Tables.SHOWTIMES} s
               JOIN ${Tables.MOVIES} m ON m.id = s.movie_id
               JOIN ${Tables.CINEMAS} c ON c.id = s.cinema_id
               WHERE m.title = ? AND c.name = ? AND s.show_date = ? AND s.start_time = ?
               LIMIT 1""",
            arrayOf(movieTitle, cinemaName, date, time)
        ).use { cursor -> if (cursor.moveToFirst()) cursor.toShowtime() else null }

    fun getShowtimeById(showtimeId: Long): SuatChieu? = dbHelper.readableDatabase.rawQuery(
        """SELECT s.id, s.movie_id, m.title, s.cinema_id, c.name, c.address,
                  s.room_name, s.show_date, s.start_time, s.format, s.ticket_price
           FROM ${Tables.SHOWTIMES} s
           JOIN ${Tables.MOVIES} m ON m.id = s.movie_id
           JOIN ${Tables.CINEMAS} c ON c.id = s.cinema_id
           WHERE s.id = ?""",
        arrayOf(showtimeId.toString())
    ).use { cursor -> if (cursor.moveToFirst()) cursor.toShowtime() else null }

    /** Trả về toàn bộ bản đồ ghế kèm loại ghế (STANDARD/VIP), trạng thái và giá thực từng ghế. */
    fun getSeatsForShowtime(showtimeId: Long): Map<String, ThongTinGhe> = dbHelper.readableDatabase.rawQuery(
        "SELECT seat_code, seat_type, status, price FROM ${Tables.SEATS} WHERE showtime_id = ?",
        arrayOf(showtimeId.toString())
    ).use { cursor ->
        buildMap {
            while (cursor.moveToNext()) {
                val info = ThongTinGhe(
                    seatCode = cursor.getString(0),
                    seatType = cursor.getString(1),
                    status = cursor.getString(2),
                    price = cursor.getInt(3)
                )
                put(info.seatCode, info)
            }
        }
    }

    fun getBookedSeats(showtimeId: Long): Set<String> = dbHelper.readableDatabase.rawQuery(
        "SELECT seat_code FROM ${Tables.SEATS} WHERE showtime_id = ? AND status = 'BOOKED'",
        arrayOf(showtimeId.toString())
    ).use { cursor ->
        buildSet { while (cursor.moveToNext()) add(cursor.getString(0)) }
    }

    fun getAvailableSeats(showtimeId: Long): List<String> = dbHelper.readableDatabase.rawQuery(
        """SELECT seat_code
           FROM ${Tables.SEATS}
           WHERE showtime_id = ? AND status = 'AVAILABLE'
           ORDER BY substr(seat_code, 1, 1), CAST(substr(seat_code, 2) AS INTEGER)""",
        arrayOf(showtimeId.toString())
    ).use { cursor ->
        buildList { while (cursor.moveToNext()) add(cursor.getString(0)) }
    }

    private fun Cursor.toMovie() = Phim(
        id = getString(0),
        title = getString(1),
        genre = getString(2),
        durationMinutes = getInt(3),
        ageRating = getString(4),
        rating = getDouble(5),
        posterKey = getString(6),
        description = getString(7),
        status = getString(8)
    )

    private fun Cursor.toShowtime() = SuatChieu(
        id = getLong(0),
        movieId = getString(1),
        movieTitle = getString(2),
        cinemaId = getString(3),
        cinemaName = getString(4),
        cinemaAddress = getString(5),
        roomName = getString(6),
        showDate = getString(7),
        startTime = getString(8),
        format = getString(9),
        price = getInt(10)
    )
}
