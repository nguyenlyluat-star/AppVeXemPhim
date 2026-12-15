package com.cineticket.app.ui.manhinh.congdong

import android.widget.LinearLayout
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung

/**
 * Màn hình Vuốt phim (Movie Swipe) để ghi nhận sở thích vào bảng `movie_swipes`.
 * Hiển thị đúng thể loại và thời lượng từng phim lấy từ SQLite và hỗ trợ vuốt lại từ đầu.
 */
class ManHinhVuotChonPhim : ManHinhCoSo {
    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        val connect = ctx.state.cineConnect

        val moviesById = ctx.movieRepository.getMovies().associateBy { it.id }
        val candidates = listOf("ORBIT", "DUNE", "DREAM").mapNotNull { moviesById[it] }
        val totalCards = candidates.size.coerceAtLeast(1)
        val currentIndex = connect.swipedMovieCount

        ui.addScreenHeader(
            container,
            heading = "Vuốt phim, tìm gu chung",
            caption = "${currentIndex.coerceAtMost(totalCards)}/$totalCards phim đã khám phá"
        )

        if (currentIndex < candidates.size) {
            val movie = candidates[currentIndex]
            ui.addCard(container) { card ->
                ui.addViewWithMargin(card, ui.textView("ĐỀ CỬ 0${currentIndex + 1}", 13f, BangMauUngDung.GoldHighlight, bold = true), 12)
                ui.addViewWithMargin(card, ui.textView(movie.title, 25f, BangMauUngDung.TextPrimary, bold = true), 12)
                ui.addViewWithMargin(
                    card,
                    ui.textView("${movie.genre} • ${movie.durationMinutes} phút", 14f, BangMauUngDung.TextSecondary)
                )
            }

            ui.addButton(container, "♥ Thích phim") {
                ctx.socialRepository.saveMovieSwipe(ctx.state.currentUserId, movie.id, liked = true)
                connect.swipedMovieCount++
                ctx.rerender()
            }
            ui.addButton(container, "× Bỏ qua", primary = false) {
                ctx.socialRepository.saveMovieSwipe(ctx.state.currentUserId, movie.id, liked = false)
                connect.swipedMovieCount++
                ctx.rerender()
            }
            ui.addButton(container, "Để sau", primary = false) {
                ctx.navigate(DuongDanManHinh.CINE_CONNECT)
            }
        } else {
            ui.addButton(container, "Xem các phim hợp gu") {
                ctx.navigate(DuongDanManHinh.MATCH_RESULTS)
            }
            ui.addButton(container, "Vuốt lại từ đầu", primary = false) {
                ctx.socialRepository.clearMovieSwipes(ctx.state.currentUserId)
                connect.swipedMovieCount = 0
                ctx.rerender()
            }
        }
    }
}
