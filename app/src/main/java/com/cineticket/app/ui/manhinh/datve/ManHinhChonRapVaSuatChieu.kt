package com.cineticket.app.ui.manhinh.datve

import android.view.Gravity
import android.widget.LinearLayout
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung
import com.cineticket.app.tienich.TienIchDinhDang

/** Màn hình Chọn rạp chiếu, ngày chiếu và khung giờ suất chiếu từ SQLite. */
class ManHinhChonRapVaSuatChieu : ManHinhCoSo {
    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        val cart = ctx.state.bookingCart

        ui.addScreenHeader(container, "Chọn rạp & suất chiếu", cart.movieTitle)
        ui.addViewWithMargin(container, ui.textView("Chọn ngày chiếu", 17f, BangMauUngDung.TextPrimary, bold = true), 12)

        val availableDates = ctx.movieRepository.getDatesForMovie(cart.movieTitle)
        if (availableDates.isNotEmpty()) {
            if (cart.showDate !in availableDates) {
                cart.showDate = availableDates.first()
                cart.syncShowtimeFromDatabase(ctx.movieRepository)
            }
            val shortDateLabels = availableDates.take(3).map { it.take(5) }
            ui.addChipRow(container, shortDateLabels, cart.showDate.take(5)) { chosenLabel ->
                cart.showDate = availableDates.first { it.startsWith(chosenLabel) }
                cart.syncShowtimeFromDatabase(ctx.movieRepository)
                ctx.rerender()
            }
        }

        val showtimes = ctx.movieRepository.getShowtimes(cart.movieTitle, cart.showDate)
        if (showtimes.isEmpty()) {
            ui.addViewWithMargin(container, ui.textView("Chưa có suất chiếu cho ngày này.", 14f, BangMauUngDung.TextSecondary), 12)
        } else {
            showtimes.groupBy { it.cinemaName }.forEach { (cinemaName, cinemaShowtimes) ->
                val sampleShowtime = cinemaShowtimes.first()
                val distanceLabel = if (cinemaName.contains("Saigon")) "2,4 km" else "1,2 km"
                ui.addCard(container) { card ->
                    ui.addViewWithMargin(card, ui.textView(cinemaName, 17f, BangMauUngDung.TextPrimary, bold = true), 7)
                    ui.addViewWithMargin(
                        card,
                        ui.textView("${sampleShowtime.cinemaAddress} • $distanceLabel", 12f, BangMauUngDung.TextSecondary),
                        10
                    )
                    ui.addViewWithMargin(
                        card,
                        ui.textView(
                            "${sampleShowtime.format} • ${TienIchDinhDang.formatCurrency(sampleShowtime.price)} / vé",
                            12f,
                            BangMauUngDung.TextSecondary
                        ),
                        12
                    )

                    val timeRow = ui.linearLayout(horizontal = true)
                    cinemaShowtimes.forEach { show ->
                        val isSelected = cart.selectedShowtimeId == show.id
                        val timeChip = ui.textView(show.startTime, 13f, BangMauUngDung.TextPrimary, bold = isSelected).apply {
                            gravity = Gravity.CENTER
                            background = ui.roundedBackground(
                                if (isSelected) BangMauUngDung.AccentRed else BangMauUngDung.ElevatedSurface,
                                9
                            )
                            setPadding(ui.dp(7), ui.dp(12), ui.dp(7), ui.dp(12))
                            setOnClickListener {
                                cart.applySelectedShowtime(show, ctx.movieRepository)
                                ctx.rerender()
                            }
                        }
                        timeRow.addView(
                            timeChip,
                            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                                marginEnd = ui.dp(5)
                            }
                        )
                    }
                    ui.addViewWithMargin(card, timeRow)
                }
            }
        }

        ui.addButton(container, "Chọn ghế • ${cart.showTime}") {
            if (cart.selectedShowtimeId <= 0L) {
                ui.showToast("Vui lòng chọn suất chiếu")
            } else {
                ctx.state.seatHoldTimer.reset()
                ctx.navigate(DuongDanManHinh.SEAT_SELECTION)
            }
        }
    }
}
