package com.cineticket.app.ui.manhinh.ve

import android.widget.LinearLayout
import com.cineticket.app.model.DonDatVe
import com.cineticket.app.ui.adapter.DanhSachVeAdapter
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung

/** Màn hình Danh sách Vé của tôi dùng `RecyclerView` + mở `TicketDetailActivity` qua `Intent`. */
class ManHinhVeCuaToi : ManHinhCoSo {
    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        val state = ctx.state

        ui.addScreenHeader(container, "Vé của tôi", "Vé điện tử được lưu trong cơ sở dữ liệu trên thiết bị.")
        ui.addChipRow(container, listOf("Sắp chiếu", "Đã xem"), state.myTicketsTab) { selectedTab ->
            state.myTicketsTab = selectedTab
            ctx.rerender()
        }

        val activeBookings = ctx.bookingRepository
            .getBookings(state.currentUserId)
            .filter { it.status != DonDatVe.STATUS_CANCELLED }

        val filtered = if (state.myTicketsTab == "Đã xem") {
            activeBookings.filter { it.checkedIn }
        } else {
            activeBookings.filterNot { it.checkedIn }
        }

        if (filtered.isEmpty()) {
            val emptyMessage = if (state.myTicketsTab == "Đã xem") {
                "Bạn chưa check-in vé nào."
            } else {
                "Chưa có vé. Hãy đặt một bộ phim để vé xuất hiện tại đây."
            }
            ui.addViewWithMargin(container, ui.textView(emptyMessage, 14f, BangMauUngDung.TextSecondary))
        } else {
            val adapter = DanhSachVeAdapter(filtered, ui) { booking ->
                val cart = state.bookingCart
                cart.currentBookingId = booking.id
                cart.currentBookingCode = booking.bookingCode
                cart.movieTitle = booking.movieTitle
                cart.cinemaName = booking.cinemaName
                cart.showDate = booking.showDate
                cart.showTime = booking.startTime
                cart.isDuoMode = booking.isDuo
                cart.isTicketCheckedIn = booking.checkedIn
                ctx.sessionManager.saveLatestBooking(
                    bookingId = booking.id,
                    bookingCode = booking.bookingCode,
                    hasTicket = true,
                    checkedIn = booking.checkedIn
                )
                val mode = if (booking.isDuo) {
                    ManHinhChiTietVe.TicketMode.DUO_MEMBER_A
                } else {
                    ManHinhChiTietVe.TicketMode.SINGLE
                }
                ctx.openTicketActivity(booking.id, mode)
            }
            ui.addRecyclerView(container, adapter)
        }

        ui.addViewWithMargin(
            container,
            ui.textView("Mã QR trong bản demo chỉ để minh họa, không dùng để vào rạp.", 12f, BangMauUngDung.TextSecondary),
            8
        )
    }
}
