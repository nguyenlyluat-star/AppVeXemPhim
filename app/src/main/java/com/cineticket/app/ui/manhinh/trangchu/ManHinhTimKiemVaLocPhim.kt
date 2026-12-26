package com.cineticket.app.ui.manhinh.trangchu

import android.widget.LinearLayout
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.adapter.DanhSachPhimAdapter
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung
import java.text.Normalizer
import java.util.Locale

class ManHinhTimKiemVaLocPhim(private val showFilters: Boolean) : ManHinhCoSo {
    private fun normalizeSearchText(value: String): String {
        return Normalizer.normalize(value.trim(), Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
            .replace('đ', 'd')
            .replace('Đ', 'D')
            .lowercase(Locale.ROOT)
    }
    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        val state = ctx.state

        ui.addScreenHeader(container, "Tìm kiếm", "Tìm phim theo tên hoặc thể loại")
        val searchInput = ui.addTextInput(container, "Tìm phim, thể loại...", state.searchKeyword)

        ui.addButton(container, "Tìm kiếm") {
            state.searchKeyword = searchInput.text.toString().trim()
            ctx.rerender()
        }
        ui.addButton(container, if (showFilters) "Ẩn bộ lọc" else "Mở bộ lọc nâng cao", primary = false) {
            ctx.navigate(if (showFilters) DuongDanManHinh.SEARCH else DuongDanManHinh.MOVIE_FILTER)
        }

        if (showFilters) {
            ui.addChipRow(container, listOf("Tất cả", "Phiêu lưu", "Hành động", "Tình cảm"), state.filterGenre) {
                state.filterGenre = it
                ctx.rerender()
            }
            ui.addChipRow(container, listOf("Tất cả", "P", "T13", "T16"), state.filterAgeRating) {
                state.filterAgeRating = it
                ctx.rerender()
            }
            ui.addButton(container, "Áp dụng bộ lọc") {
                ctx.navigate(DuongDanManHinh.SEARCH)
            }
        }

        val matches = ctx.movieRepository.getMovies().filter { movie ->
            val matchesKeyword = state.searchKeyword.isBlank() ||
                movie.title.contains(state.searchKeyword, ignoreCase = true) ||
                movie.genre.contains(state.searchKeyword, ignoreCase = true)
            val matchesGenre = state.filterGenre == "Tất cả" ||
                movie.genre.contains(state.filterGenre, ignoreCase = true)
            val matchesAge = state.filterAgeRating == "Tất cả" ||
                movie.ageRating == state.filterAgeRating
            matchesKeyword && matchesGenre && matchesAge
        }

        ui.addViewWithMargin(
            container,
            ui.textView("Kết quả phù hợp • ${matches.size} phim", 17f, BangMauUngDung.TextPrimary, bold = true),
            10
        )

        if (matches.isEmpty()) {
            ui.addViewWithMargin(container, ui.textView("Không có phim phù hợp với bộ lọc", 14f, BangMauUngDung.TextSecondary))
        } else {
            val adapter = DanhSachPhimAdapter(matches, ui) { movie ->
                state.bookingCart.selectMovieForBooking(movie.title, ctx.movieRepository)
                ctx.navigate(DuongDanManHinh.MOVIE_DETAIL)
            }
            ui.addRecyclerView(container, adapter)
        }

        ui.addButton(container, "Xóa lọc", primary = false) {
            state.searchKeyword = ""
            state.filterGenre = "Tất cả"
            state.filterAgeRating = "Tất cả"
            ctx.rerender()
        }
    }
}
