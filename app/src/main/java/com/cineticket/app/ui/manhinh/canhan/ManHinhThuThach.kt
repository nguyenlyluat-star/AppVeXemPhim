package com.cineticket.app.ui.manhinh.canhan

import android.widget.LinearLayout
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung

/** Màn hình Thử thách cập nhật tiến độ động theo dữ liệu thực trong bảng `bookings`. */
class ManHinhThuThach : ManHinhCoSo {
    private data class ChallengeItem(val title: String, val current: Int, val target: Int, val reward: String)

    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        val stats = ctx.bookingRepository.getUserStats(ctx.state.currentUserId)

        val challenges = listOf(
            ChallengeItem("Xem 3 phim Khoa học viễn tưởng", stats.sciFiWatchedCount.coerceAtMost(3), 3, "100 điểm thưởng"),
            ChallengeItem("Đặt thành công 3 đơn vé CineTicket", stats.activeBookingCount.coerceAtMost(3), 3, "Voucher bắp nước"),
            ChallengeItem("Trải nghiệm phòng chiếu IMAX", stats.imaxWatchedCount.coerceAtMost(1), 1, "Huy hiệu IMAX")
        )
        val completed = challenges.count { it.current >= it.target }

        ui.addScreenHeader(
            container,
            heading = "Thử thách",
            caption = "Hoàn thành $completed/${challenges.size} thử thách • Đồng bộ trực tiếp từ SQLite"
        )

        challenges.forEach { item ->
            val done = item.current >= item.target
            ui.addCard(container) { card ->
                val prefix = if (done) "✓ " else "✦ "
                ui.addViewWithMargin(card, ui.textView("$prefix${item.title}", 16f, BangMauUngDung.TextPrimary, bold = true), 10)
                ui.addInfoRow(card, "Tiến độ", "${item.current}/${item.target}" + if (done) " (Hoàn thành)" else "")
                ui.addInfoRow(card, "Phần thưởng", item.reward)
            }
        }
    }
}
