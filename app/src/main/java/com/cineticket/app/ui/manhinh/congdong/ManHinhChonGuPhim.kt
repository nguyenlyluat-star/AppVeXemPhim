package com.cineticket.app.ui.manhinh.congdong

import android.widget.LinearLayout
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung

/**
 * Màn hình Chọn gu thể loại yêu thích & danh sách phim muốn xem.
 * Lưu trực tiếp vào bảng `user_interests` và `movie_favorites` trong SQLite.
 */
class ManHinhChonGuPhim : ManHinhCoSo {
    private val availableGenres = listOf("Hành động", "Viễn tưởng", "Hài", "Tình cảm", "Kinh dị", "Hoạt hình")

    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        val connect = ctx.state.cineConnect

        ui.addScreenHeader(container, "Gu phim của bạn", "Chọn ít nhất 2 thể loại yêu thích")

        availableGenres.forEach { genre ->
            val isSelected = genre in connect.selectedGenres
            ui.addButton(container, "${if (isSelected) "✓" else "+"} $genre", primary = isSelected) {
                if (isSelected) connect.selectedGenres.remove(genre) else connect.selectedGenres.add(genre)
                ctx.rerender()
            }
        }

        ui.addViewWithMargin(container, ui.textView("PHIM MUỐN XEM", 17f, BangMauUngDung.TextPrimary, bold = true), 10)

        // Lấy danh sách phim trực tiếp từ SQLite để ánh xạ chính xác theo `movie.id`
        val featuredMovies = ctx.movieRepository.getMovies().filter { it.id in listOf("ORBIT", "DUNE", "DREAM") }
        featuredMovies.forEach { movie ->
            val isFav = movie.id in connect.favoriteMovieIds
            ui.addButton(container, "${if (isFav) "♥" else "♡"}  ${movie.title}", primary = isFav) {
                if (isFav) connect.favoriteMovieIds.remove(movie.id) else connect.favoriteMovieIds.add(movie.id)
                ctx.socialRepository.saveFavorite(ctx.state.currentUserId, movie.id, !isFav)
                ctx.rerender()
            }
        }

        ui.addCard(container) { card ->
            ui.addViewWithMargin(card, ui.textView("Lịch rảnh: Thứ Bảy • 18:00–22:00", 14f, BangMauUngDung.TextPrimary))
            ui.addViewWithMargin(card, ui.textView("Ngân sách: 120.000đ / vé", 14f, BangMauUngDung.TextSecondary))
        }

        ui.addButton(container, "Lưu sở thích & tiếp tục") {
            if (connect.selectedGenres.size < 2) {
                ui.showToast("Vui lòng chọn ít nhất 2 thể loại")
            } else {
                ctx.socialRepository.saveInterests(ctx.state.currentUserId, connect.selectedGenres)
                ctx.navigate(DuongDanManHinh.MOVIE_SWIPE)
            }
        }
    }
}
