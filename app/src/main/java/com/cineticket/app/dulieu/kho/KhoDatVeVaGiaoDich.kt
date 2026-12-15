package com.cineticket.app.dulieu.kho

import android.content.ContentValues
import com.cineticket.app.dulieu.csdl.CoSoDuLieuCineTicket
import com.cineticket.app.dulieu.csdl.CauTrucBangSQLite.Tables
import com.cineticket.app.model.DonDatVe
import com.cineticket.app.model.ComboBapNuoc
import com.cineticket.app.model.ThongBao
import com.cineticket.app.model.KhuyenMai
import com.cineticket.app.model.GiaoDich
import com.cineticket.app.model.ThongKeNguoiDung
import com.cineticket.app.tienich.TienIchDinhDang

/**
 * Repository quản lý toàn bộ luồng đặt vé: Combo, Khuyến mãi, Tạo đơn (SQLite Transaction
 * có tính đúng phụ thu ghế VIP), Vé của tôi, Check-in, Hủy vé, Lịch sử giao dịch và Thống kê điểm thưởng.
 */
class KhoDatVeVaGiaoDich(
    private val dbHelper: CoSoDuLieuCineTicket,
    private val movieRepository: KhoPhimVaSuatChieu
) {

    fun getCombos(): List<ComboBapNuoc> = dbHelper.readableDatabase.rawQuery(
        "SELECT id, name, description, price FROM ${Tables.COMBOS} WHERE active = 1 ORDER BY id",
        null
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) {
                add(ComboBapNuoc(cursor.getLong(0), cursor.getString(1), cursor.getString(2), cursor.getInt(3)))
            }
        }
    }

    fun getPromotion(code: String): KhuyenMai? = dbHelper.readableDatabase.rawQuery(
        """SELECT code, title, discount_amount, min_order, expiry_date
           FROM ${Tables.PROMOTIONS}
           WHERE code = ? COLLATE NOCASE AND active = 1""",
        arrayOf(code.trim())
    ).use { cursor ->
        if (!cursor.moveToFirst()) return null
        val promo = KhuyenMai(
            code = cursor.getString(0),
            title = cursor.getString(1),
            discountAmount = cursor.getInt(2),
            minOrder = cursor.getInt(3),
            expiryDate = cursor.getString(4)
        )
        promo.takeIf { it.expiryDate >= TienIchDinhDang.todayIsoDate() }
    }

    fun getPromotions(): List<KhuyenMai> = dbHelper.readableDatabase.rawQuery(
        """SELECT code, title, discount_amount, min_order, expiry_date
           FROM ${Tables.PROMOTIONS}
           WHERE active = 1
           ORDER BY discount_amount DESC""",
        null
    ).use { cursor ->
        val today = TienIchDinhDang.todayIsoDate()
        buildList {
            while (cursor.moveToNext()) {
                val item = KhuyenMai(
                    code = cursor.getString(0),
                    title = cursor.getString(1),
                    discountAmount = cursor.getInt(2),
                    minOrder = cursor.getInt(3),
                    expiryDate = cursor.getString(4)
                )
                if (item.expiryDate >= today) add(item)
            }
        }
    }

    /**
     * Tạo đơn đặt vé trong một SQLite Transaction duy nhất (ACID):
     * kiểm tra ghế trống -> đọc giá thực từng ghế (Thường / VIP) -> khóa ghế -> lưu 5 bảng liên quan.
     */
    fun createBooking(
        userId: Long,
        showtimeId: Long,
        seatCodes: List<String>,
        comboQuantities: Map<String, Int>,
        promoCode: String?,
        discount: Int,
        expectedTotal: Int,
        paymentMethod: String,
        isDuo: Boolean
    ): Long {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            val showtime = movieRepository.getShowtimeById(showtimeId)
                ?: throw IllegalStateException("Suất chiếu không còn tồn tại")
            if (seatCodes.isEmpty()) throw IllegalStateException("Bạn chưa chọn ghế")

            // 1. Kiểm tra trạng thái & lấy giá thực của từng ghế (ghế VIP có phụ thu +20.000đ)
            val seatPriceMap = mutableMapOf<String, Int>()
            seatCodes.forEach { seatCode ->
                db.rawQuery(
                    "SELECT status, price FROM ${Tables.SEATS} WHERE showtime_id = ? AND seat_code = ?",
                    arrayOf(showtimeId.toString(), seatCode)
                ).use { cursor ->
                    if (!cursor.moveToFirst()) {
                        throw IllegalStateException("Ghế $seatCode không tồn tại")
                    }
                    if (cursor.getString(0) != "AVAILABLE") {
                        throw IllegalStateException("Ghế $seatCode vừa được đặt. Vui lòng chọn ghế khác.")
                    }
                    seatPriceMap[seatCode] = cursor.getInt(1)
                }
            }

            // 2. Tính tổng tiền từ giá thực ghế + combo
            val seatsSubtotal = seatPriceMap.values.sum()
            val combosByName = getCombos().associateBy { it.name }
            val comboSubtotal = comboQuantities.entries.sumOf { (name, qty) ->
                (combosByName[name]?.price ?: 0) * qty.coerceAtLeast(0)
            }
            val subtotal = seatsSubtotal + comboSubtotal
            val appliedDiscount = discount.coerceIn(0, subtotal)
            val calculatedTotal = (subtotal - appliedDiscount).coerceAtLeast(0)
            if (expectedTotal != calculatedTotal) {
                throw IllegalStateException("Tổng đơn đã thay đổi. Vui lòng kiểm tra lại đơn hàng.")
            }

            // 3. Tạo bản ghi đơn hàng
            val now = System.currentTimeMillis()
            val bookingCode = (if (isDuo) "CTDUO" else "CT") + now.toString().takeLast(10)
            val bookingId = db.insertOrThrow(
                Tables.BOOKINGS,
                null,
                ContentValues().apply {
                    put("booking_code", bookingCode)
                    put("user_id", userId)
                    put("showtime_id", showtimeId)
                    put("status", DonDatVe.STATUS_PAID)
                    put("subtotal", subtotal)
                    put("discount_amount", appliedDiscount)
                    put("promo_code", promoCode)
                    put("total_amount", calculatedTotal)
                    put("payment_method", paymentMethod)
                    put("is_duo", if (isDuo) 1 else 0)
                    put("checked_in", 0)
                    put("created_at", now)
                }
            )

            // 4. Khóa ghế sang BOOKED và lưu từng ghế với đúng giá vé của ghế đó
            seatCodes.forEach { seatCode ->
                val updatedRows = db.update(
                    Tables.SEATS,
                    ContentValues().apply { put("status", "BOOKED") },
                    "showtime_id = ? AND seat_code = ? AND status = 'AVAILABLE'",
                    arrayOf(showtimeId.toString(), seatCode)
                )
                if (updatedRows != 1) {
                    throw IllegalStateException("Ghế $seatCode vừa được người khác đặt")
                }
                db.insertOrThrow(
                    Tables.BOOKING_SEATS,
                    null,
                    ContentValues().apply {
                        put("booking_id", bookingId)
                        put("seat_code", seatCode)
                        put("ticket_price", seatPriceMap[seatCode] ?: showtime.price)
                    }
                )
            }

            // 5. Lưu combo đi kèm
            comboQuantities.filterValues { it > 0 }.forEach { (name, quantity) ->
                val combo = combosByName[name] ?: return@forEach
                db.insertOrThrow(
                    Tables.BOOKING_COMBOS,
                    null,
                    ContentValues().apply {
                        put("booking_id", bookingId)
                        put("combo_id", combo.id)
                        put("quantity", quantity)
                        put("unit_price", combo.price)
                    }
                )
            }

            // 6. Ghi lịch sử giao dịch và thông báo đặt vé thành công
            db.insertOrThrow(
                Tables.TRANSACTIONS,
                null,
                ContentValues().apply {
                    put("booking_id", bookingId)
                    put("amount", calculatedTotal)
                    put("payment_method", paymentMethod)
                    put("status", "SUCCESS_DEMO")
                    put("created_at", now)
                }
            )
            db.insert(
                Tables.NOTIFICATIONS,
                null,
                ContentValues().apply {
                    put("user_id", userId)
                    put("title", "Đặt vé thành công")
                    put("message", "Mã đặt vé $bookingCode • ${showtime.movieTitle} • ${seatCodes.joinToString(", ")}")
                    put("category", ThongBao.CATEGORY_TICKET)
                    put("created_at", now)
                }
            )

            db.setTransactionSuccessful()
            return bookingId
        } finally {
            db.endTransaction()
        }
    }

    fun getBookings(userId: Long): List<DonDatVe> = dbHelper.readableDatabase.rawQuery(
        """SELECT b.id, b.booking_code, m.title, c.name, s.room_name, s.show_date, s.start_time,
                  b.total_amount, b.discount_amount, b.payment_method, b.status, b.is_duo, b.checked_in
           FROM ${Tables.BOOKINGS} b
           JOIN ${Tables.SHOWTIMES} s ON s.id = b.showtime_id
           JOIN ${Tables.MOVIES} m ON m.id = s.movie_id
           JOIN ${Tables.CINEMAS} c ON c.id = s.cinema_id
           WHERE b.user_id = ?
           ORDER BY b.created_at DESC""",
        arrayOf(userId.toString())
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) {
                val id = cursor.getLong(0)
                add(
                    DonDatVe(
                        id = id,
                        bookingCode = cursor.getString(1),
                        movieTitle = cursor.getString(2),
                        cinemaName = cursor.getString(3),
                        roomName = cursor.getString(4),
                        showDate = cursor.getString(5),
                        startTime = cursor.getString(6),
                        seats = getBookingSeats(id),
                        totalAmount = cursor.getInt(7),
                        discountAmount = cursor.getInt(8),
                        paymentMethod = cursor.getString(9),
                        status = cursor.getString(10),
                        isDuo = cursor.getInt(11) == 1,
                        checkedIn = cursor.getInt(12) == 1
                    )
                )
            }
        }
    }

    fun getBookingById(bookingId: Long): DonDatVe? = dbHelper.readableDatabase.rawQuery(
        """SELECT b.id, b.booking_code, m.title, c.name, s.room_name, s.show_date, s.start_time,
                  b.total_amount, b.discount_amount, b.payment_method, b.status, b.is_duo, b.checked_in
           FROM ${Tables.BOOKINGS} b
           JOIN ${Tables.SHOWTIMES} s ON s.id = b.showtime_id
           JOIN ${Tables.MOVIES} m ON m.id = s.movie_id
           JOIN ${Tables.CINEMAS} c ON c.id = s.cinema_id
           WHERE b.id = ?""",
        arrayOf(bookingId.toString())
    ).use { cursor ->
        if (cursor.moveToFirst()) {
            DonDatVe(
                id = cursor.getLong(0),
                bookingCode = cursor.getString(1),
                movieTitle = cursor.getString(2),
                cinemaName = cursor.getString(3),
                roomName = cursor.getString(4),
                showDate = cursor.getString(5),
                startTime = cursor.getString(6),
                seats = getBookingSeats(bookingId),
                totalAmount = cursor.getInt(7),
                discountAmount = cursor.getInt(8),
                paymentMethod = cursor.getString(9),
                status = cursor.getString(10),
                isDuo = cursor.getInt(11) == 1,
                checkedIn = cursor.getInt(12) == 1
            )
        } else null
    }

    private fun getBookingSeats(bookingId: Long): List<String> = dbHelper.readableDatabase.rawQuery(
        "SELECT seat_code FROM ${Tables.BOOKING_SEATS} WHERE booking_id = ? ORDER BY seat_code",
        arrayOf(bookingId.toString())
    ).use { cursor ->
        buildList { while (cursor.moveToNext()) add(cursor.getString(0)) }
    }

    fun getTransactions(userId: Long): List<GiaoDich> = dbHelper.readableDatabase.rawQuery(
        """SELECT b.booking_code, m.title, t.created_at, t.payment_method, t.amount, t.status
           FROM ${Tables.TRANSACTIONS} t
           JOIN ${Tables.BOOKINGS} b ON b.id = t.booking_id
           JOIN ${Tables.SHOWTIMES} s ON s.id = b.showtime_id
           JOIN ${Tables.MOVIES} m ON m.id = s.movie_id
           WHERE b.user_id = ?
           ORDER BY t.created_at DESC""",
        arrayOf(userId.toString())
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) {
                add(
                    GiaoDich(
                        bookingCode = cursor.getString(0),
                        movieTitle = cursor.getString(1),
                        createdAt = cursor.getLong(2),
                        paymentMethod = cursor.getString(3),
                        amount = cursor.getInt(4),
                        status = cursor.getString(5)
                    )
                )
            }
        }
    }

    /** Tính thống kê động từ SQLite cho Điểm thưởng, Hạng thành viên, CinePass và Thử thách. */
    fun getUserStats(userId: Long): ThongKeNguoiDung {
        var activeCount = 0
        var checkedInCount = 0
        var totalSpent = 0
        var sciFiCount = 0
        var imaxCount = 0
        val watchedTitles = mutableSetOf<String>()
        val watchedGenres = mutableSetOf<String>()

        dbHelper.readableDatabase.rawQuery(
            """SELECT b.total_amount, b.checked_in, m.title, m.genre, s.format
               FROM ${Tables.BOOKINGS} b
               JOIN ${Tables.SHOWTIMES} s ON s.id = b.showtime_id
               JOIN ${Tables.MOVIES} m ON m.id = s.movie_id
               WHERE b.user_id = ? AND b.status != 'CANCELLED'""",
            arrayOf(userId.toString())
        ).use { cursor ->
            while (cursor.moveToNext()) {
                activeCount++
                totalSpent += cursor.getInt(0)
                val checkedIn = cursor.getInt(1) == 1
                val title = cursor.getString(2)
                val genre = cursor.getString(3)
                val format = cursor.getString(4)

                if (checkedIn) {
                    checkedInCount++
                    watchedTitles.add(title)
                    genre.split("•").map { it.trim() }.filter { it.isNotEmpty() }.forEach { watchedGenres.add(it) }
                    if (genre.contains("viễn tưởng", ignoreCase = true)) sciFiCount++
                    if (format.contains("IMAX", ignoreCase = true)) imaxCount++
                }
            }
        }

        return ThongKeNguoiDung(
            activeBookingCount = activeCount,
            checkedInCount = checkedInCount,
            totalSpent = totalSpent,
            sciFiWatchedCount = sciFiCount,
            imaxWatchedCount = imaxCount,
            watchedMovieTitles = watchedTitles,
            watchedGenres = watchedGenres
        )
    }

    fun checkInBooking(bookingId: Long) {
        dbHelper.writableDatabase.update(
            Tables.BOOKINGS,
            ContentValues().apply {
                put("checked_in", 1)
                put("status", DonDatVe.STATUS_CHECKED_IN)
            },
            "id = ?",
            arrayOf(bookingId.toString())
        )
    }

    /** Hủy vé trong Transaction: trả ghế về `AVAILABLE`, cập nhật đơn và giao dịch. */
    fun cancelBooking(bookingId: Long) {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            val showtimeId = db.rawQuery(
                "SELECT showtime_id FROM ${Tables.BOOKINGS} WHERE id = ?",
                arrayOf(bookingId.toString())
            ).use { cursor -> if (cursor.moveToFirst()) cursor.getLong(0) else -1L }

            if (showtimeId > 0) {
                db.rawQuery(
                    "SELECT seat_code FROM ${Tables.BOOKING_SEATS} WHERE booking_id = ?",
                    arrayOf(bookingId.toString())
                ).use { cursor ->
                    while (cursor.moveToNext()) {
                        db.update(
                            Tables.SEATS,
                            ContentValues().apply { put("status", "AVAILABLE") },
                            "showtime_id = ? AND seat_code = ?",
                            arrayOf(showtimeId.toString(), cursor.getString(0))
                        )
                    }
                }
                db.update(
                    Tables.BOOKINGS,
                    ContentValues().apply { put("status", DonDatVe.STATUS_CANCELLED) },
                    "id = ?",
                    arrayOf(bookingId.toString())
                )
                db.update(
                    Tables.TRANSACTIONS,
                    ContentValues().apply { put("status", "CANCELLED_DEMO") },
                    "booking_id = ?",
                    arrayOf(bookingId.toString())
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }
}
