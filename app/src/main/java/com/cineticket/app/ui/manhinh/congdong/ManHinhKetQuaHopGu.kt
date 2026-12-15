package com.cineticket.app.ui.manhinh.congdong

import android.widget.LinearLayout
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung

/** Màn hình Kết quả gợi ý các bộ phim hợp gu giữa hai người bạn. */
class ManHinhKetQuaHopGu : ManHinhCoSo {
    private data class MatchSuggestion(val title: String, val score: String, val reason: String)

    private val suggestions = listOf(
        MatchSuggestion("Orbit: Vùng Tối", "92%", "Cùng thích viễn tưởng"),
        MatchSuggestion("Dune: Phần Hai", "87%", "Phù hợp tối thứ Bảy"),
        MatchSuggestion("Một Giấc Mơ", "73%", "Khám phá thể loại mới")
    )

    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        ui.addScreenHeader(container, "Hai bạn hợp gu!", "88% HỢP GU  •  Kết quả mẫu từ sở thích")

        suggestions.forEach { item ->
            ui.addCard(container) { card ->
                ui.addViewWithMargin(card, ui.textView("${item.score}  ${item.title}", 19f, BangMauUngDung.TextPrimary, bold = true))
                ui.addViewWithMargin(card, ui.textView(item.reason, 14f, BangMauUngDung.TextSecondary))
            }
        }

        ui.addButton(container, "Chọn phim cùng xem") {
            ctx.state.bookingCart.resetForNewBooking(isDuo = true, movieRepository = ctx.movieRepository)
            ctx.navigate(DuongDanManHinh.DUO_PLAN)
        }
    }
}
