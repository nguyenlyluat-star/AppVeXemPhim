package com.cineticket.app.dulieu.csdl

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import com.cineticket.app.dulieu.csdl.CauTrucBangSQLite.Tables
import com.cineticket.app.model.ThongTinGhe
import com.cineticket.app.model.NguoiDung
import com.cineticket.app.tienich.MaHoaMatKhau

/**
 * Nạp dữ liệu mẫu ban đầu khi ứng dụng chạy lần đầu tiên:
 * - 1 tài khoản khách hàng demo (`minhanh@email.com` / `123456`)
 * - 1 tài khoản quản trị viên (`admin@cineticket.com` / `admin123`)
 * - 5 phim, 2 rạp, 120 suất chiếu, 9.600 ghế (có phụ thu ghế VIP +20.000đ)
 * - 3 combo bắp nước, 3 mã khuyến mãi, đánh giá mẫu, thông báo và dữ liệu CineConnect
 */
object DuLieuMauKhoiTao {

    val defaultBookedSeats = setOf("A3", "A4", "B7", "C2", "C3", "D6", "E7", "G2", "H8")

    fun seed(db: SQLiteDatabase) {
        val now = System.currentTimeMillis()
        seedUsers(db, now)
        val movies = seedMovies(db)
        seedCinemas(db)
        seedShowtimesAndSeats(db, movies)
        seedCombos(db)
        seedPromotions(db)
        seedNotifications(db, now)
        seedSocialData(db, now)
        seedSampleReviews(db, now)
    }

    fun seedAdminAndReviews(db: SQLiteDatabase, now: Long) {
        db.insertWithOnConflict(
            Tables.USERS,
            null,
            ContentValues().apply {
                put("full_name", "Quản trị CineTicket")
                put("email", "admin@cineticket.com")
                put("phone", "0909999888")
                put("password_hash", MaHoaMatKhau.sha256("admin123"))
                put("role", NguoiDung.ROLE_ADMIN)
                put("created_at", now)
            },
            SQLiteDatabase.CONFLICT_IGNORE
        )
        seedSampleReviews(db, now)
    }

    private fun seedUsers(db: SQLiteDatabase, now: Long) {
        db.insertOrThrow(
            Tables.USERS,
            null,
            ContentValues().apply {
                put("full_name", "Minh Anh")
                put("email", "minhanh@email.com")
                put("phone", "0901234567")
                put("password_hash", MaHoaMatKhau.sha256("123456"))
                put("role", NguoiDung.ROLE_USER)
                put("created_at", now)
            }
        )
        db.insertOrThrow(
            Tables.USERS,
            null,
            ContentValues().apply {
                put("full_name", "Quản trị CineTicket")
                put("email", "admin@cineticket.com")
                put("phone", "0909999888")
                put("password_hash", MaHoaMatKhau.sha256("admin123"))
                put("role", NguoiDung.ROLE_ADMIN)
                put("created_at", now)
            }
        )
    }

    private fun seedMovies(db: SQLiteDatabase): List<Array<String>> {
        val movies = listOf(
            arrayOf(
                "DUNE", "Dune: Hành Tinh Cát – Phần Hai", "Khoa học viễn tưởng • Phiêu lưu",
                "166", "T13", "8.8", "DUNE",
                "Paul Atreides sát cánh cùng Chani và người Fremen trên hành trình định đoạt số phận Arrakis.",
                "NOW_SHOWING"
            ),
            arrayOf(
                "ORBIT", "Orbit: Vùng Tối", "Viễn tưởng • Hành động",
                "125", "T13", "8.4", "ORBIT",
                "Một hành trình khám phá vùng tối bí ẩn ngoài không gian.",
                "NOW_SHOWING"
            ),
            arrayOf(
                "DREAM", "Một Giấc Mơ", "Tình cảm",
                "112", "T13", "8.1", "DREAM",
                "Một câu chuyện tình cảm về những lựa chọn và ký ức.",
                "NOW_SHOWING"
            ),
            arrayOf(
                "BLIND", "Mắt Biếc", "Tình cảm",
                "117", "T13", "8.2", "DREAM",
                "Câu chuyện về tình yêu và tuổi trẻ.",
                "NOW_SHOWING"
            ),
            arrayOf(
                "TRAIN", "Chuyến Tàu Bình Minh", "Phiêu lưu",
                "108", "P", "8.0", "ORBIT",
                "Chuyến hành trình mở ra những cuộc gặp gỡ bất ngờ.",
                "COMING_SOON"
            )
        )
        movies.forEach { m ->
            val values = ContentValues().apply {
                put("id", m[0])
                put("title", m[1])
                put("genre", m[2])
                put("duration_minutes", m[3].toInt())
                put("age_rating", m[4])
                put("rating", m[5].toDouble())
                put("poster_key", m[6])
                put("description", m[7])
                put("status", m[8])
            }
            db.insertOrThrow(Tables.MOVIES, null, values)
        }
        return movies
    }

    private fun seedCinemas(db: SQLiteDatabase) {
        val cinemas = listOf(
            arrayOf("CGV_DONGKHOI", "CGV Vincom Đồng Khởi", "72 Lê Thánh Tôn, Quận 1"),
            arrayOf("CGV_SAIGON", "CGV Saigon Centre", "65 Lê Lợi, Quận 1")
        )
        cinemas.forEach { c ->
            db.insertOrThrow(
                Tables.CINEMAS,
                null,
                ContentValues().apply {
                    put("id", c[0])
                    put("name", c[1])
                    put("address", c[2])
                }
            )
        }
    }

    fun generateSeatsForShowtime(
        db: SQLiteDatabase,
        showtimeId: Long,
        basePrice: Int,
        seedBookedSamples: Boolean = true
    ) {
        for (row in 'A'..'H') {
            for (number in 1..10) {
                val seatCode = "$row$number"
                val isVip = row in listOf('E', 'F', 'G')
                val isBooked = seedBookedSamples && seatCode in defaultBookedSeats
                val seatPrice = if (isVip) basePrice + ThongTinGhe.VIP_SURCHARGE else basePrice
                val seatValues = ContentValues().apply {
                    put("showtime_id", showtimeId)
                    put("seat_code", seatCode)
                    put("seat_type", if (isVip) ThongTinGhe.TYPE_VIP else ThongTinGhe.TYPE_STANDARD)
                    put("status", if (isBooked) ThongTinGhe.STATUS_BOOKED else ThongTinGhe.STATUS_AVAILABLE)
                    put("price", seatPrice)
                }
                db.insertOrThrow(Tables.SEATS, null, seatValues)
            }
        }
    }

    private fun seedShowtimesAndSeats(db: SQLiteDatabase, movies: List<Array<String>>) {
        val baseDates = mapOf(
            "DUNE" to listOf("24/10/2026", "25/10/2026", "26/10/2026"),
            "ORBIT" to listOf("21/11/2026", "22/11/2026", "23/11/2026"),
            "DREAM" to listOf("18/10/2026", "19/10/2026", "20/10/2026"),
            "BLIND" to listOf("04/10/2026", "05/10/2026", "06/10/2026"),
            "TRAIN" to listOf("21/09/2026", "22/09/2026", "23/09/2026")
        )
        val startTimes = listOf("18:15", "19:00", "20:45", "21:30")
        val cinemaIds = listOf("CGV_DONGKHOI", "CGV_SAIGON")

        movies.forEach { m ->
            val movieId = m[0]
            val priceBase = when (movieId) {
                "ORBIT" -> 90_000
                "DREAM" -> 85_000
                else -> 120_000
            }
            baseDates[movieId].orEmpty().forEach { date ->
                cinemaIds.forEach { cinemaId ->
                    startTimes.forEach { time ->
                        val price = if (cinemaId == "CGV_SAIGON") priceBase - 25_000 else priceBase
                        val room = if (movieId == "DUNE" && cinemaId == "CGV_DONGKHOI") "03" else "02"
                        val format = if (movieId == "DUNE") "IMAX 2D phụ đề Việt" else "2D phụ đề Việt"

                        val showtimeValues = ContentValues().apply {
                            put("movie_id", movieId)
                            put("cinema_id", cinemaId)
                            put("room_name", room)
                            put("show_date", date)
                            put("start_time", time)
                            put("format", format)
                            put("ticket_price", price)
                        }
                        val showtimeId = db.insertOrThrow(Tables.SHOWTIMES, null, showtimeValues)
                        generateSeatsForShowtime(db, showtimeId, price, seedBookedSamples = true)
                    }
                }
            }
        }
    }

    private fun seedCombos(db: SQLiteDatabase) {
        val combos = listOf(
            arrayOf("Combo Đôi", "1 bắp lớn + 2 nước ngọt 700ml", "99000"),
            arrayOf("Combo Một Mình", "1 bắp vừa + 1 nước ngọt 500ml", "69000"),
            arrayOf("Combo Phô Mai", "1 bắp phô mai lớn + 2 nước 700ml", "119000")
        )
        combos.forEach { combo ->
            db.insertOrThrow(
                Tables.COMBOS,
                null,
                ContentValues().apply {
                    put("name", combo[0])
                    put("description", combo[1])
                    put("price", combo[2].toInt())
                    put("active", 1)
                }
            )
        }
    }

    private fun seedPromotions(db: SQLiteDatabase) {
        val promotions = listOf(
            arrayOf("CINETICKET30", "Giảm 30.000đ cho đơn vé", "30000", "0", "2027-12-31"),
            arrayOf("CINEMAX30", "Ưu đãi 30.000đ cho vé IMAX", "30000", "0", "2027-12-31"),
            arrayOf("CINEWED", "Ưu đãi vé thứ Tư", "20000", "69000", "2027-12-31")
        )
        promotions.forEach { promo ->
            db.insertOrThrow(
                Tables.PROMOTIONS,
                null,
                ContentValues().apply {
                    put("code", promo[0])
                    put("title", promo[1])
                    put("discount_amount", promo[2].toInt())
                    put("min_order", promo[3].toInt())
                    put("expiry_date", promo[4])
                    put("active", 1)
                }
            )
        }
    }

    private fun seedNotifications(db: SQLiteDatabase, now: Long) {
        db.insert(
            Tables.NOTIFICATIONS,
            null,
            ContentValues().apply {
                put("user_id", 1)
                put("title", "Chào mừng đến CineTicket")
                put("message", "Khám phá phim đang chiếu và đặt vé yêu thích của bạn.")
                put("category", "SYSTEM")
                put("created_at", now)
            }
        )
        db.insert(
            Tables.NOTIFICATIONS,
            null,
            ContentValues().apply {
                put("user_id", 1)
                put("title", "Một đêm phim, thêm ưu đãi")
                put("message", "Nhập CINETICKET30 để được giảm 30.000đ trên đơn hàng demo.")
                put("category", "PROMOTION")
                put("created_at", now - 60_000)
            }
        )
    }

    private fun seedSocialData(db: SQLiteDatabase, now: Long) {
        val roomId = db.insert(
            Tables.DUO_ROOMS,
            null,
            ContentValues().apply {
                put("room_code", "DUO-2048")
                put("owner_id", 1)
                put("status", "WAITING")
                put("created_at", now)
            }
        )
        db.insert(
            Tables.DUO_MEMBERS,
            null,
            ContentValues().apply {
                put("room_id", roomId)
                put("user_id", 1)
                put("display_name", "Minh Anh")
                put("role", "OWNER")
                put("status", "JOINED")
            }
        )
        listOf("Viễn tưởng", "Hành động").forEach { genre ->
            db.insert(
                Tables.USER_INTERESTS,
                null,
                ContentValues().apply {
                    put("user_id", 1)
                    put("genre", genre)
                }
            )
        }
        db.insert(
            Tables.PRIVACY_SETTINGS,
            null,
            ContentValues().apply {
                put("user_id", 1)
                put("discovery_enabled", 0)
                put("public_profile", 1)
                put("age_safe", 1)
                put("updated_at", now)
            }
        )
        listOf("Đức Thắng" to 91, "Lý Luật" to 86).forEach { (person, score) ->
            db.insert(
                Tables.CINE_MATCH_INVITES,
                null,
                ContentValues().apply {
                    put("owner_user_id", 1)
                    put("profile_name", person)
                    put("compatibility", score)
                    put("direction", "RECEIVED")
                    put("status", "PENDING")
                    put("created_at", now)
                }
            )
        }
    }

    private fun seedSampleReviews(db: SQLiteDatabase, now: Long) {
        val count = db.rawQuery("SELECT COUNT(*) FROM ${Tables.MOVIE_REVIEWS}", null).use { c ->
            if (c.moveToFirst()) c.getInt(0) else 0
        }
        if (count > 0) return

        val reviews = listOf(
            Triple("DUNE", 5, "Âm thanh IMAX choáng ngợp, hình ảnh sa mạc Arrakis quá mãn nhãn!"),
            Triple("ORBIT", 4, "Nhịp phim nhanh, hành động ngoài không gian rất kịch tính."),
            Triple("DREAM", 4, "Cốt truyện nhẹ nhàng sâu lắng, nhạc phim cực kỳ cảm xúc.")
        )
        reviews.forEachIndexed { idx, (movieId, stars, comment) ->
            db.insert(
                Tables.MOVIE_REVIEWS,
                null,
                ContentValues().apply {
                    put("movie_id", movieId)
                    put("user_id", 1)
                    put("author_name", "Minh Anh")
                    put("rating", stars)
                    put("comment", comment)
                    put("created_at", now - (idx * 3_600_000L))
                }
            )
        }
    }
}
