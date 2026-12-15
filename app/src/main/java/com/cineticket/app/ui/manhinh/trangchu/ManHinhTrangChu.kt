package com.cineticket.app.ui.manhinh.trangchu

import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import com.cineticket.app.R
import com.cineticket.app.model.Phim
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.thanhphan.VePosterPhimView
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung
import java.util.Locale

/**
 * Màn hình Trang chủ: Thanh tìm kiếm (Vector Icon), Banner tâm điểm,
 * Danh sách phim Đang chiếu / Sắp chiếu đọc động hoàn toàn từ SQLite và lối vào CineConnect.
 */
class ManHinhTrangChu : ManHinhCoSo {
    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui

        // 1. Thanh tìm kiếm nhanh có icon Vector Drawable
        val searchBar = ui.linearLayout(horizontal = true).apply {
            gravity = Gravity.CENTER_VERTICAL
            background = ui.borderedBackground(BangMauUngDung.BorderDefault, BangMauUngDung.CardSurface, 15)
            setPadding(ui.dp(14), ui.dp(12), ui.dp(12), ui.dp(12))
            setOnClickListener { ctx.navigate(DuongDanManHinh.SEARCH) }
        }
        val searchIcon = ImageView(ctx.activity).apply {
            setImageResource(R.drawable.ic_tim_kiem)
            setColorFilter(BangMauUngDung.TextSecondary)
        }
        searchBar.addView(searchIcon, LinearLayout.LayoutParams(ui.dp(20), ui.dp(20)).apply { marginEnd = ui.dp(10) })
        searchBar.addView(ui.textView("Tìm phim, rạp chiếu...", 14f, BangMauUngDung.TextSecondary))
        ui.addViewWithMargin(container, searchBar, 12)

        // 2. Banner phim nổi bật tuần này
        val allMovies = ctx.movieRepository.getMovies()
        val spotlight = allMovies.firstOrNull { it.id == "DUNE" } ?: allMovies.firstOrNull()
        if (spotlight != null) {
            val heroBanner = ui.linearLayout(horizontal = true).apply {
                background = ui.roundedBackground(BangMauUngDung.HeroBannerSurface, 17)
                setPadding(ui.dp(12), ui.dp(14), ui.dp(10), ui.dp(14))
                gravity = Gravity.CENTER_VERTICAL
                setOnClickListener {
                    ctx.state.bookingCart.selectMovieForBooking(spotlight.title, ctx.movieRepository)
                    ctx.navigate(DuongDanManHinh.MOVIE_DETAIL)
                }
            }
            heroBanner.addView(
                VePosterPhimView(ctx.activity, spotlight.posterKey, widthDp = 64, heightDp = 84),
                LinearLayout.LayoutParams(ui.dp(64), ui.dp(84)).apply { marginEnd = ui.dp(13) }
            )
            val heroInfo = ui.linearLayout().apply {
                ui.addViewWithMargin(this, ui.textView("TÂM ĐIỂM TUẦN NÀY • ★ ${"%.1f".format(Locale.US, spotlight.rating)}", 11f, BangMauUngDung.GoldHighlight, bold = true), 6)
                ui.addViewWithMargin(this, ui.textView(spotlight.title, 14f, BangMauUngDung.TextPrimary, bold = true), 6)
                ui.addViewWithMargin(this, ui.textView("Xem chi tiết & đặt vé  →", 12f, BangMauUngDung.TextWarm), 0)
            }
            heroBanner.addView(heroInfo, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            ui.addViewWithMargin(container, heroBanner, 14)
        }

        // 3. Tab Đang chiếu / Sắp chiếu
        val tabRow = ui.linearLayout(horizontal = true)
        listOf("Đang chiếu", "Sắp chiếu").forEach { tabLabel ->
            val isChosen = tabLabel == ctx.state.homeMovieTab
            val tabView = ui.textView(
                text = tabLabel,
                sizeSp = 14f,
                color = if (isChosen) BangMauUngDung.AccentRed else BangMauUngDung.TextSecondary,
                bold = isChosen
            ).apply {
                setPadding(0, 0, ui.dp(24), ui.dp(13))
                setOnClickListener {
                    ctx.state.homeMovieTab = tabLabel
                    ctx.rerender()
                }
            }
            tabRow.addView(tabView)
        }
        ui.addViewWithMargin(container, tabRow, 10)

        // 4. Lưới thẻ phim lấy động theo trạng thái SQLite (phim mới thêm từ Admin tự hiện tại đây)
        val targetStatus = if (ctx.state.homeMovieTab == "Đang chiếu") {
            Phim.STATUS_NOW_SHOWING
        } else {
            Phim.STATUS_COMING_SOON
        }
        val filteredMovies = allMovies.filter { it.status == targetStatus }
        if (filteredMovies.isEmpty()) {
            ui.addViewWithMargin(container, ui.textView("Chưa có phim nào trong mục này.", 13f, BangMauUngDung.TextSecondary), 12)
        } else {
            filteredMovies.chunked(3).forEach { chunk ->
                val moviesRow = ui.linearLayout(horizontal = true).apply { gravity = Gravity.TOP }
                chunk.forEach { movie ->
                    val tile = ui.linearLayout().apply {
                        setOnClickListener {
                            ctx.state.bookingCart.selectMovieForBooking(movie.title, ctx.movieRepository)
                            ctx.navigate(DuongDanManHinh.MOVIE_DETAIL)
                        }
                    }
                    val posterKey = if (movie.posterKey == "DREAM") "MƠ" else movie.posterKey
                    val shortTitle = movie.title.substringBefore(" – ")
                    ui.addViewWithMargin(tile, VePosterPhimView(ctx.activity, posterKey, widthDp = 105, heightDp = 158), 6)
                    ui.addViewWithMargin(
                        tile,
                        ui.textView(shortTitle, 12f, BangMauUngDung.TextPrimary, bold = true).apply { maxLines = 1 },
                        5
                    )
                    ui.addViewWithMargin(
                        tile,
                        ui.textView("★ ${"%.1f".format(Locale.US, movie.rating)}", 12f, BangMauUngDung.GoldHighlight, bold = true),
                        4
                    )
                    ui.addViewWithMargin(tile, ui.textView(movie.genre.substringBefore(" • "), 11f, BangMauUngDung.TextSecondary), 0)

                    moviesRow.addView(
                        tile,
                        LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                            marginEnd = ui.dp(8)
                        }
                    )
                }
                // Chèn ô trống để giữ cột đều nhau nếu hàng ít hơn 3 phim
                repeat(3 - chunk.size) {
                    moviesRow.addView(
                        LinearLayout(ctx.activity),
                        LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    )
                }
                ui.addViewWithMargin(container, moviesRow, 12)
            }
        }

        // 5. Gợi ý & Cổng vào CineConnect
        ui.addSectionBlock(
            parent = container,
            heading = "✧   Gợi ý & Tìm kiếm nâng cao",
            description = "Lọc phim theo thể loại, độ tuổi và điểm đánh giá   ›"
        ) {
            ctx.navigate(DuongDanManHinh.SEARCH)
        }

        val connectBanner = ui.linearLayout().apply {
            background = ui.roundedBackground(BangMauUngDung.ConnectCardSurface, 15)
            setPadding(ui.dp(16), ui.dp(16), ui.dp(16), ui.dp(17))
            setOnClickListener { ctx.navigate(DuongDanManHinh.CINE_CONNECT) }
        }
        ui.addViewWithMargin(connectBanner, ui.textView("CineConnect • Tìm bạn cùng gu", 14f, BangMauUngDung.TextPrimary, bold = true), 9)
        ui.addViewWithMargin(connectBanner, ui.textView("Xem cùng bạn bè hoặc khám phá người hợp sở thích", 11f, BangMauUngDung.TextConnectSub), 0)
        ui.addViewWithMargin(container, connectBanner, 10)
    }
}
