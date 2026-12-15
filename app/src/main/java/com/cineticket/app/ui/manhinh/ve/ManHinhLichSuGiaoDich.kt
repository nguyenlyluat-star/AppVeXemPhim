package com.cineticket.app.ui.manhinh.ve

import android.widget.LinearLayout
import com.cineticket.app.ui.adapter.LichSuGiaoDichAdapter
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung

/** Màn hình Lịch sử giao dịch sử dụng `RecyclerView` + `TransactionListAdapter`. */
class ManHinhLichSuGiaoDich : ManHinhCoSo {
    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        val transactions = ctx.bookingRepository.getTransactions(ctx.state.currentUserId)

        ui.addScreenHeader(
            container,
            heading = "Lịch sử giao dịch",
            caption = "${transactions.size} giao dịch đã lưu trong thiết bị"
        )

        if (transactions.isEmpty()) {
            ui.addViewWithMargin(
                container,
                ui.textView(
                    "Chưa có giao dịch nào. Sau khi đặt vé, lịch sử thanh toán sẽ xuất hiện tại đây.",
                    14f,
                    BangMauUngDung.TextSecondary
                )
            )
            return
        }

        ui.addRecyclerView(container, LichSuGiaoDichAdapter(transactions, ui))
    }
}
