package com.cineticket.app.trangthai

import com.cineticket.app.dulieu.kho.KhoPhimVaSuatChieu
import com.cineticket.app.model.ComboBapNuoc
import com.cineticket.app.model.ThongTinGhe
import com.cineticket.app.model.SuatChieu
import com.cineticket.app.model.Phim
import kotlin.math.abs
import kotlin.math.max

/**
 * Lưu trữ và tính toán toàn bộ trạng thái giỏ đặt vé hiện tại:
 * phim, rạp, suất chiếu, sơ đồ giá từng ghế (Thường / VIP +20.000đ), combo, mã giảm giá và thanh toán.
 */
class TrangThaiGioDatVe {
    var isDuoMode: Boolean = false
    var movieTitle: String = DEFAULT_SINGLE_MOVIE
    var cinemaName: String = DEFAULT_CINEMA
    var showDate: String = DEFAULT_SINGLE_DATE
    var showTime: String = DEFAULT_TIME
    var selectedShowtimeId: Long = 0L
    var ticketPrice: Int = 120_000

    val selectedSeats: LinkedHashSet<String> = linkedSetOf("F5", "F6")
    var seatInfoMap: Map<String, ThongTinGhe> = emptyMap()
        private set

    var catalogCombos: List<ComboBapNuoc> = defaultCombos()
        private set
    val comboQuantities: MutableMap<Long, Int> = mutableMapOf(1L to 1)

    var promoCode: String = DEFAULT_PROMO_CODE
    var discountAmount: Int = DEFAULT_DISCOUNT
    var paymentMethod: String = "MoMo"
    var isSplitPayment: Boolean = false

    // Thông tin đơn vé mới nhất / đang xem chi tiết
    var currentBookingId: Long = 0L
    var currentBookingCode: String = ""
    var hasCreatedTicket: Boolean = false
    var isTicketCheckedIn: Boolean = false

    fun loadComboCatalog(combos: List<ComboBapNuoc>) {
        if (combos.isEmpty()) return
        catalogCombos = combos
        comboQuantities.clear()
        combos.forEachIndexed { index, combo ->
            comboQuantities[combo.id] = if (index == 0) 1 else 0
        }
    }

    fun getComboQuantity(comboId: Long): Int = comboQuantities[comboId] ?: 0

    fun setComboQuantity(comboId: Long, quantity: Int) {
        comboQuantities[comboId] = max(0, quantity)
    }

    fun clearAllCombos() {
        catalogCombos.forEach { comboQuantities[it.id] = 0 }
    }

    fun comboQuantitiesByName(): Map<String, Int> {
        return catalogCombos.associate { it.name to getComboQuantity(it.id) }
    }

    /** Lấy giá thực tế của một ghế (tính đúng phụ thu ghế VIP +20.000đ từ SQLite). */
    fun priceForSeat(seatCode: String): Int {
        seatInfoMap[seatCode]?.let { return it.price }
        val isVipRow = seatCode.firstOrNull() in listOf('E', 'F', 'G')
        return if (isVipRow) ticketPrice + ThongTinGhe.VIP_SURCHARGE else ticketPrice
    }

    fun isVipSeat(seatCode: String): Boolean {
        seatInfoMap[seatCode]?.let { return it.isVip }
        return seatCode.firstOrNull() in listOf('E', 'F', 'G')
    }

    fun seatTotal(): Int = selectedSeats.sumOf { priceForSeat(it) }

    fun vipSeatCount(): Int = selectedSeats.count { isVipSeat(it) }

    fun comboTotal(): Int = catalogCombos.sumOf { combo ->
        getComboQuantity(combo.id) * combo.price
    }

    fun grandTotal(): Int = max(0, seatTotal() + comboTotal() - discountAmount)

    /** Kiểm tra 2 ghế đang chọn có nằm liền kề nhau trên cùng một hàng hay không (dành cho CineDuo). */
    fun areSelectedSeatsAdjacent(): Boolean {
        val sorted = selectedSeats.sorted()
        if (sorted.size != 2) return false
        val sameRow = sorted[0].first() == sorted[1].first()
        val num1 = sorted[0].substring(1).toIntOrNull() ?: return false
        val num2 = sorted[1].substring(1).toIntOrNull() ?: return false
        return sameRow && abs(num1 - num2) == 1
    }

    fun refreshSeatMap(movieRepository: KhoPhimVaSuatChieu) {
        seatInfoMap = if (selectedShowtimeId > 0L) {
            movieRepository.getSeatsForShowtime(selectedShowtimeId)
        } else {
            emptyMap()
        }
    }

    fun resetForNewBooking(isDuo: Boolean, movieRepository: KhoPhimVaSuatChieu) {
        isDuoMode = isDuo
        movieTitle = if (isDuo) DEFAULT_DUO_MOVIE else DEFAULT_SINGLE_MOVIE
        cinemaName = DEFAULT_CINEMA
        showDate = if (isDuo) DEFAULT_DUO_DATE else DEFAULT_SINGLE_DATE
        showTime = DEFAULT_TIME
        promoCode = DEFAULT_PROMO_CODE
        discountAmount = DEFAULT_DISCOUNT
        isSplitPayment = false

        comboQuantities.clear()
        catalogCombos.forEachIndexed { index, combo ->
            comboQuantities[combo.id] = if (index == 0) 1 else 0
        }

        syncShowtimeFromDatabase(movieRepository)
        autoPickDefaultSeats(movieRepository)
    }

    fun selectMovieForBooking(title: String, movieRepository: KhoPhimVaSuatChieu) {
        resetForNewBooking(isDuo = false, movieRepository = movieRepository)
        movieTitle = title
        showDate = movieRepository.getDatesForMovie(title).firstOrNull() ?: showDate
        syncShowtimeFromDatabase(movieRepository)
        autoPickDefaultSeats(movieRepository)
    }

    fun syncShowtimeFromDatabase(movieRepository: KhoPhimVaSuatChieu) {
        val found = movieRepository.findShowtime(movieTitle, cinemaName, showDate, showTime)
            ?: movieRepository.getShowtimes(movieTitle, showDate).firstOrNull()
        if (found != null) {
            selectedShowtimeId = found.id
            cinemaName = found.cinemaName
            showDate = found.showDate
            showTime = found.startTime
            ticketPrice = found.price
            seatInfoMap = movieRepository.getSeatsForShowtime(found.id)
        } else {
            selectedShowtimeId = 0L
            ticketPrice = if (isDuoMode) 90_000 else 120_000
            seatInfoMap = emptyMap()
        }
    }

    fun applySelectedShowtime(showtime: SuatChieu, movieRepository: KhoPhimVaSuatChieu) {
        selectedShowtimeId = showtime.id
        cinemaName = showtime.cinemaName
        showDate = showtime.showDate
        showTime = showtime.startTime
        ticketPrice = showtime.price
        seatInfoMap = movieRepository.getSeatsForShowtime(showtime.id)
        autoPickDefaultSeats(movieRepository)
    }

    fun autoPickDefaultSeats(movieRepository: KhoPhimVaSuatChieu) {
        selectedSeats.clear()
        val preferred = if (isDuoMode) listOf("F4", "F5") else listOf("F5", "F6")
        if (selectedShowtimeId <= 0L) {
            selectedSeats.addAll(preferred)
            return
        }
        refreshSeatMap(movieRepository)
        val booked = seatInfoMap.values.filter { it.isBooked }.map { it.seatCode }.toSet()
        val freePreferred = preferred.filterNot { it in booked }
        if (freePreferred.size == preferred.size) {
            selectedSeats.addAll(preferred)
        } else {
            selectedSeats.addAll(movieRepository.getAvailableSeats(selectedShowtimeId).take(2))
        }
    }
    fun validateBookingSelection(
        movieRepository: KhoPhimVaSuatChieu,
        isDuo: Boolean,
        maxSeats: Int = 4
    ): String? {
        if (movieTitle.isBlank()) return "Chưa chọn phim để đặt vé"
        val movie = movieRepository.getMovieByTitle(movieTitle)
            ?: return "Phim không tồn tại trong hệ thống"
        if (movie.status != Phim.STATUS_NOW_SHOWING) {
            return "Phim \"$movieTitle\" đang Sắp chiếu, chưa mở bán vé"
        }

        if (selectedShowtimeId <= 0L || movieRepository.getShowtimeById(selectedShowtimeId) == null) {
            return "Suất chiếu không hợp lệ, vui lòng chọn lại"
        }

        if (selectedSeats.isEmpty()) return "Vui lòng chọn ít nhất 1 ghế"
        if (isDuo && selectedSeats.size != 2) return "CineDuo yêu cầu chọn đúng 2 ghế"
        if (!isDuo && selectedSeats.size > maxSeats) {
            return "Số lượng vé vượt quá giới hạn (tối đa $maxSeats vé)"
        }

        refreshSeatMap(movieRepository)
        for (seatCode in selectedSeats) {
            val info = seatInfoMap[seatCode]
                ?: return "Ghế $seatCode không tồn tại trong phòng chiếu"
            if (info.isBooked) {
                return "Ghế $seatCode đã được đặt, vui lòng chọn ghế khác"
            }
        }

        if (isDuo && !areSelectedSeatsAdjacent()) {
            return "CineDuo yêu cầu chọn 2 ghế liền kề nhau"
        }
        return null
    }

    companion object {
        const val DEFAULT_SINGLE_MOVIE = "Dune: Hành Tinh Cát – Phần Hai"
        const val DEFAULT_DUO_MOVIE = "Orbit: Vùng Tối"
        const val DEFAULT_CINEMA = "CGV Vincom Đồng Khởi"
        const val DEFAULT_SINGLE_DATE = "24/10/2026"
        const val DEFAULT_DUO_DATE = "21/11/2026"
        const val DEFAULT_TIME = "19:00"
        const val DEFAULT_PROMO_CODE = "CINETICKET30"
        const val DEFAULT_DISCOUNT = 30_000

        val fallbackOccupiedSeats = setOf("A3", "A4", "B7", "C2", "C3", "D6", "E7", "G2", "H8")

        private fun defaultCombos() = listOf(
            ComboBapNuoc(1L, "Combo Đôi", "1 bắp lớn + 2 nước ngọt 700ml", 99_000),
            ComboBapNuoc(2L, "Combo Một Mình", "1 bắp vừa + 1 nước ngọt 500ml", 69_000),
            ComboBapNuoc(3L, "Combo Phô Mai", "1 bắp phô mai lớn + 2 nước 700ml", 119_000)
        )
    }
}
