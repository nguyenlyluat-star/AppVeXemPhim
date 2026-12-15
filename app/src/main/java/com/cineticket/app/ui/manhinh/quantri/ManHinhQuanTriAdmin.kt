package com.cineticket.app.ui.manhinh.quantri

import android.widget.LinearLayout
import com.cineticket.app.model.Phim
import com.cineticket.app.ui.thanhphan.VeBieuDoDoanhThuView
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung
import com.cineticket.app.tienich.TienIchDinhDang

/**
 * Bảng điều khiển Quản trị viên mini (Admin Panel) dành cho tài khoản `admin@cineticket.com`:
 * 1. Thống kê doanh thu & biểu đồ cột tự vẽ bằng Canvas (`RevenueBarChartView`).
 * 2. Quản lý Phim (CRUD: Thêm phim kèm tự tạo suất chiếu + 80 ghế, đổi trạng thái, xóa phim).
 * 3. Thêm Suất chiếu mới vào SQLite (tự sinh 80 ghế Thường + VIP).
 */
class ManHinhQuanTriAdmin : ManHinhCoSo {

    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        if (!ctx.state.isAdmin) {
            ui.addScreenHeader(container, "Không có quyền truy cập", "Vui lòng đăng nhập tài khoản quản trị viên.")
            return
        }

        ui.addScreenHeader(
            container,
            heading = "Quản trị CineTicket",
            caption = "CRUD trực tiếp SQLite • Thống kê doanh thu & suất chiếu"
        )

        ui.addChipRow(
            container,
            listOf("Thống kê", "Quản lý phim", "Thêm suất chiếu"),
            ctx.state.adminTab
        ) { selected ->
            ctx.state.adminTab = selected
            ctx.rerender()
        }

        when (ctx.state.adminTab) {
            "Thống kê" -> renderStatsTab(container, ctx)
            "Quản lý phim" -> renderMoviesCrudTab(container, ctx)
            else -> renderAddShowtimeTab(container, ctx)
        }
    }

    private fun renderStatsTab(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        val stats = ctx.adminRepository.getDashboardStats()

        ui.addCard(container) { card ->
            ui.addViewWithMargin(card, ui.textView("TỔNG QUAN HỆ THỐNG", 12f, BangMauUngDung.GoldHighlight, bold = true), 10)
            ui.addInfoRow(card, "Tổng doanh thu", TienIchDinhDang.formatCurrency(stats.totalRevenue))
            ui.addInfoRow(card, "Đơn đặt vé hợp lệ", "${stats.totalActiveBookings} đơn")
            ui.addInfoRow(card, "Tổng số phim", "${stats.totalMovies} phim")
            ui.addInfoRow(card, "Tài khoản đã đăng ký", "${stats.totalUsers} tài khoản")
        }

        ui.addCard(container) { card ->
            ui.addViewWithMargin(card, ui.textView("BIỂU ĐỒ DOANH THU THEO PHIM", 12f, BangMauUngDung.GoldHighlight, bold = true), 12)
            ui.addViewWithMargin(card, VeBieuDoDoanhThuView(ctx.activity, stats.revenueByMovie), 4)
        }
    }

    private fun renderMoviesCrudTab(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui

        // Form thêm phim mới
        ui.addCard(container) { card ->
            ui.addViewWithMargin(card, ui.textView("+ THÊM PHIM MỚI", 13f, BangMauUngDung.GoldHighlight, bold = true), 10)
            val titleInput = ui.addTextInput(card, "Tên phim (vd: Interstellar)")
            val genreInput = ui.addTextInput(card, "Thể loại (vd: Khoa học viễn tưởng)")
            val durationInput = ui.addTextInput(card, "Thời lượng phút (vd: 145)", "130")
            val ageInput = ui.addTextInput(card, "Độ tuổi (P / T13 / T16)", "T13")
            val priceInput = ui.addTextInput(card, "Giá vé cơ bản VNĐ (vd: 110000)", "110000")
            val descInput = ui.addTextInput(card, "Mô tả ngắn")

            ui.addButton(card, "Thêm phim & tự tạo suất chiếu") {
                val title = titleInput.text.toString().trim()
                val duration = durationInput.text.toString().toIntOrNull() ?: 120
                val price = priceInput.text.toString().toIntOrNull() ?: 100_000
                if (title.length < 2) {
                    ui.showToast("Vui lòng nhập tên phim hợp lệ")
                    return@addButton
                }
                val added = ctx.adminRepository.addMovieWithDefaultShowtimes(
                    title = title,
                    genre = genreInput.text.toString(),
                    durationMinutes = duration,
                    ageRating = ageInput.text.toString(),
                    description = descInput.text.toString(),
                    basePrice = price
                )
                if (added) {
                    ui.showToast("Đã thêm phim \"$title\" kèm 2 suất chiếu và 160 ghế!")
                    ctx.rerender()
                } else {
                    ui.showToast("Tên phim đã tồn tại trong CSDL")
                }
            }
        }

        // Danh sách phim hiện có trong SQLite
        val movies = ctx.movieRepository.getMovies()
        ui.addViewWithMargin(container, ui.textView("Danh sách phim trong SQLite (${movies.size})", 16f, BangMauUngDung.TextPrimary, bold = true), 10)

        movies.forEach { movie ->
            ui.addCard(container) { card ->
                val isNowShowing = movie.status == Phim.STATUS_NOW_SHOWING
                ui.addViewWithMargin(card, ui.textView(movie.title, 16f, BangMauUngDung.TextPrimary, bold = true), 5)
                ui.addViewWithMargin(
                    card,
                    ui.textView(
                        "${movie.genre} • ${movie.durationMinutes}p • ${if (isNowShowing) "Đang chiếu" else "Sắp chiếu"}",
                        12f,
                        BangMauUngDung.TextSecondary
                    ),
                    10
                )
                ui.addButton(
                    card,
                    if (isNowShowing) "Chuyển sang Sắp chiếu" else "Mở Đang chiếu",
                    primary = false
                ) {
                    ctx.adminRepository.toggleMovieStatus(movie.id, movie.status)
                    ui.showToast("Đã cập nhật trạng thái phim")
                    ctx.rerender()
                }
                ui.addButton(card, "Xóa phim", primary = false) {
                    ui.showConfirmDialog(
                        title = "Xóa phim",
                        message = "Xóa \"${movie.title}\" khỏi SQLite? (Chỉ xóa được phim chưa có đơn đặt vé)",
                        confirmText = "Xóa"
                    ) {
                        val deleted = ctx.adminRepository.deleteMovie(movie.id)
                        ui.showToast(if (deleted) "Đã xóa phim" else "Không thể xóa phim đã có đơn đặt vé")
                        ctx.rerender()
                    }
                }
            }
        }
    }

    private fun renderAddShowtimeTab(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        val movies = ctx.movieRepository.getMovies()
        val cinemas = ctx.movieRepository.getCinemas()
        if (movies.isEmpty() || cinemas.isEmpty()) {
            ui.addViewWithMargin(container, ui.textView("Cần có ít nhất 1 phim và 1 rạp chiếu.", 14f, BangMauUngDung.TextSecondary))
            return
        }

        var selectedMovieIdx = 0
        var selectedCinemaIdx = 0

        ui.addCard(container) { card ->
            ui.addViewWithMargin(card, ui.textView("+ THÊM SUẤT CHIẾU MỚI (TỰ SINH 80 GHẾ)", 13f, BangMauUngDung.GoldHighlight, bold = true), 10)
            ui.addViewWithMargin(card, ui.textView("Phim mặc định: ${movies[selectedMovieIdx].title}", 13f, BangMauUngDung.TextPrimary, bold = true), 6)
            ui.addChipRow(card, movies.take(3).map { it.id }, movies[selectedMovieIdx].id) { id ->
                selectedMovieIdx = movies.indexOfFirst { it.id == id }.coerceAtLeast(0)
                ui.showToast("Đã chọn phim ${movies[selectedMovieIdx].title}")
            }

            ui.addChipRow(card, cinemas.map { it.second.removePrefix("CGV ") }, cinemas[selectedCinemaIdx].second.removePrefix("CGV ")) { label ->
                selectedCinemaIdx = cinemas.indexOfFirst { it.second.contains(label) }.coerceAtLeast(0)
            }

            val dateInput = ui.addTextInput(card, "Ngày chiếu (dd/MM/yyyy)", "27/10/2026")
            val timeInput = ui.addTextInput(card, "Giờ chiếu (HH:mm)", "20:00")
            val roomInput = ui.addTextInput(card, "Phòng chiếu", "04")
            val formatInput = ui.addTextInput(card, "Định dạng", "IMAX 2D phụ đề Việt")
            val priceInput = ui.addTextInput(card, "Giá vé thường VNĐ (VIP +20.000đ)", "120000")

            ui.addButton(card, "Tạo suất chiếu & sinh 80 ghế") {
                val movie = movies[selectedMovieIdx]
                val cinema = cinemas[selectedCinemaIdx]
                val price = priceInput.text.toString().toIntOrNull() ?: 120_000
                val created = ctx.adminRepository.addShowtime(
                    movieId = movie.id,
                    cinemaId = cinema.first,
                    showDate = dateInput.text.toString(),
                    startTime = timeInput.text.toString(),
                    roomName = roomInput.text.toString(),
                    format = formatInput.text.toString(),
                    basePrice = price
                )
                if (created) {
                    ui.showToast("Đã thêm suất ${timeInput.text} ngày ${dateInput.text} (+80 ghế)!")
                } else {
                    ui.showToast("Suất chiếu này đã tồn tại trong CSDL")
                }
            }
        }
    }
}
