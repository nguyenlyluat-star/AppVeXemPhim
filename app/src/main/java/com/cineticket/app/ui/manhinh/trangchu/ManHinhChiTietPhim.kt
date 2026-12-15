package com.cineticket.app.ui.manhinh.trangchu

import android.view.Gravity
import android.widget.LinearLayout
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.thanhphan.VePosterPhimView
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung
import com.cineticket.app.tienich.TienIchDinhDang
import java.util.Locale

/**
 * Màn hình Chi tiết phim: Poster, điểm đánh giá thực từ SQLite, mô tả, nút Đặt vé,
 * và khu vực **Đánh giá & Bình luận** (đọc/ghi bảng `movie_reviews` và tự tính lại điểm phim).
 */
class ManHinhChiTietPhim : ManHinhCoSo {
    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        val movieTitle = ctx.state.bookingCart.movieTitle
        val film = ctx.movieRepository.getMovieByTitle(movieTitle)
        val posterKey = when (film?.posterKey) {
            "ORBIT" -> "ORBIT"
            "DREAM" -> "MƠ"
            else -> "DUNE"
        }

        val hero = ui.linearLayout(horizontal = true).apply {
            background = ui.roundedBackground(BangMauUngDung.DetailHeroSurface, 16)
            setPadding(ui.dp(8), ui.dp(8), ui.dp(8), ui.dp(8))
            gravity = Gravity.CENTER_VERTICAL
        }
        hero.addView(
            VePosterPhimView(ctx.activity, posterKey, widthDp = 112, heightDp = 176),
            LinearLayout.LayoutParams(ui.dp(112), ui.dp(176)).apply { marginEnd = ui.dp(12) }
        )

        val trailerBox = ui.linearLayout().apply {
            gravity = Gravity.CENTER
            setOnClickListener { ui.showToast("Trailer chưa được tích hợp vào bản demo") }
        }
        ui.addViewWithMargin(trailerBox, ui.textView("▶", 40f, BangMauUngDung.TextPrimary).apply { gravity = Gravity.CENTER }, 7)
        ui.addViewWithMargin(trailerBox, ui.textView("Play trailer", 12f, BangMauUngDung.TextPrimary).apply { gravity = Gravity.CENTER }, 10)
        ui.addViewWithMargin(
            trailerBox,
            ui.textView(
                if (film?.id == "DUNE") "IMAX • PHỤ ĐỀ VIỆT" else "2D • PHỤ ĐỀ VIỆT",
                12f,
                BangMauUngDung.TextSecondary
            ).apply { gravity = Gravity.CENTER },
            0
        )
        hero.addView(trailerBox, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f))
        ui.addViewWithMargin(container, hero, 12)

        ui.addViewWithMargin(container, ui.textView(movieTitle, 24f, BangMauUngDung.TextPrimary, bold = true), 12)
        ui.addViewWithMargin(
            container,
            ui.textView(
                "★ ${"%.1f".format(Locale.US, film?.rating ?: 8.8)} / 10      ${film?.durationMinutes ?: 166} phút       ${film?.ageRating ?: "T13"}",
                14f,
                BangMauUngDung.GoldHighlight,
                bold = true
            ),
            14
        )
        ui.addViewWithMargin(container, ui.textView(film?.genre ?: "Khoa học viễn tưởng • Phiêu lưu", 13f, BangMauUngDung.TextSecondary), 12)
        ui.addViewWithMargin(container, ui.textView(film?.description ?: "Thông tin phim đang được cập nhật.", 13f, BangMauUngDung.TextSecondary), 14)

        ui.addSectionBlock(
            parent = container,
            heading = "Rủ bạn cùng xem phim",
            description = "Ghép sở thích và đặt vé đôi với CineDuo"
        ) {
            ctx.navigate(DuongDanManHinh.CINE_CONNECT)
        }

        ui.addButton(container, "Đặt vé ngay") {
            ctx.navigate(DuongDanManHinh.SHOWTIME_SELECTION)
        }

        // --- Khu vực Đánh giá & Bình luận (bảng `movie_reviews`) ---
        if (film != null) {
            renderReviewsSection(container, ctx, film.id)
        }
    }

    private fun renderReviewsSection(container: LinearLayout, ctx: NguCanhManHinh, movieId: String) {
        val ui = ctx.ui
        val reviews = ctx.reviewRepository.getReviewsForMovie(movieId)

        ui.addViewWithMargin(
            container,
            ui.textView("Đánh giá khán giả (${reviews.size})", 18f, BangMauUngDung.TextPrimary, bold = true),
            10
        )

        // Form viết đánh giá mới
        ui.addCard(container) { card ->
            ui.addViewWithMargin(card, ui.textView("Gửi đánh giá của bạn", 14f, BangMauUngDung.GoldHighlight, bold = true), 8)
            val starOptions = listOf("1★", "2★", "3★", "4★", "5★")
            ui.addChipRow(card, starOptions, "${ctx.state.reviewSelectedStars}★") { picked ->
                ctx.state.reviewSelectedStars = picked.first().digitToIntOrNull() ?: 5
                ctx.rerender()
            }
            val commentInput = ui.addTextInput(card, "Chia sẻ cảm nhận về bộ phim...")
            ui.addButton(card, "Đăng đánh giá", primary = false) {
                val comment = commentInput.text.toString().trim()
                if (comment.length < 4) {
                    ui.showToast("Vui lòng nhập nhận xét ít nhất 4 ký tự")
                    return@addButton
                }
                ctx.reviewRepository.addReview(
                    movieId = movieId,
                    userId = ctx.state.currentUserId,
                    authorName = ctx.state.userName,
                    stars = ctx.state.reviewSelectedStars,
                    comment = comment
                )
                ui.showToast("Đã lưu đánh giá và cập nhật điểm phim!")
                ctx.rerender()
            }
        }

        // Danh sách đánh giá đã lưu trong SQLite
        if (reviews.isEmpty()) {
            ui.addViewWithMargin(container, ui.textView("Chưa có đánh giá nào. Hãy là người đầu tiên!", 13f, BangMauUngDung.TextSecondary), 10)
        } else {
            reviews.forEach { review ->
                ui.addCard(container) { card ->
                    val starsText = "★".repeat(review.rating) + "☆".repeat((5 - review.rating).coerceAtLeast(0))
                    ui.addInfoRow(card, review.authorName, starsText)
                    ui.addViewWithMargin(card, ui.textView(review.comment, 13f, BangMauUngDung.TextPrimary), 6)
                    ui.addViewWithMargin(card, ui.textView(TienIchDinhDang.formatDateTime(review.createdAt), 11f, BangMauUngDung.TextSecondary), 0)
                }
            }
        }
    }
}
