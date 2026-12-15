package com.cineticket.app.ui.manhinh.canhan

import android.widget.LinearLayout
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung

/**
 * Màn hình Hộ chiếu điện ảnh CinePass nối dữ liệu động 100% từ SQLite:
 * Tem phim tự mở khóa khi người dùng check-in vé của bộ phim đó.
 */
class ManHinhCinePass : ManHinhCoSo {
    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        val state = ctx.state
        val stats = ctx.bookingRepository.getUserStats(state.currentUserId)
        val allMovies = ctx.movieRepository.getMovies()

        ui.addScreenHeader(
            container,
            heading = "CinePass",
            caption = "HỘ CHIẾU ĐIỆN ẢNH  •  ${stats.watchedMovieTitles.size} phim đã xem  •  ${stats.watchedGenres.size} thể loại  •  ${stats.unlockedBadgeCount} huy hiệu"
        )
        ui.addChipRow(container, listOf("Tem phim", "Huy hiệu", "Thử thách"), state.cinePassTab) { selected ->
            state.cinePassTab = selected
            ctx.rerender()
        }

        when (state.cinePassTab) {
            "Tem phim" -> {
                allMovies.forEach { movie ->
                    val unlocked = movie.title in stats.watchedMovieTitles
                    val statusText = if (unlocked) {
                        "✓ Đã mở khóa tem phim (Đã check-in)"
                    } else {
                        "🔒 Chưa mở khóa • Đặt vé và check-in để nhận tem"
                    }
                    ui.addMovieCard(container, movie.title, statusText) {
                        if (unlocked) {
                            ctx.state.bookingCart.movieTitle = movie.title
                            ctx.navigate(DuongDanManHinh.MEMORY_CARD)
                        } else {
                            ctx.state.bookingCart.selectMovieForBooking(movie.title, ctx.movieRepository)
                            ctx.navigate(DuongDanManHinh.MOVIE_DETAIL)
                        }
                    }
                }
            }
            "Huy hiệu" -> {
                ui.addCard(container) { card ->
                    val badges = buildList {
                        add("🏅 Khởi đầu (Đã đạt)")
                        if (stats.activeBookingCount >= 1) add("🎟 Đặt vé đầu tiên (Đã đạt)")
                        if (stats.checkedInCount >= 1) add("🧭 Khám phá rạp chiếu (Đã đạt)")
                        if (stats.imaxWatchedCount >= 1) add("✦ Tín đồ IMAX (Đã đạt)")
                        if (stats.sciFiWatchedCount >= 3) add("🚀 Fan Khoa học viễn tưởng (Đã đạt)")
                    }
                    badges.forEach { badge ->
                        ui.addViewWithMargin(card, ui.textView(badge, 15f, BangMauUngDung.TextPrimary, bold = true), 8)
                    }
                }
                ui.addButton(container, "Xem thử thách") {
                    ctx.navigate(DuongDanManHinh.CHALLENGES)
                }
            }
            else -> {
                ui.addButton(container, "Xem tiến độ thử thách") {
                    ctx.navigate(DuongDanManHinh.CHALLENGES)
                }
            }
        }
    }
}
