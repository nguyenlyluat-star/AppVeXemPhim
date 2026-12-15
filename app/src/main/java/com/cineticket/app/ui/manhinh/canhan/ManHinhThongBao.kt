package com.cineticket.app.ui.manhinh.canhan

import android.widget.LinearLayout
import com.cineticket.app.model.ThongBao
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.adapter.DanhSachThongBaoAdapter
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung

/** Màn hình Thông báo sử dụng `RecyclerView` + `NotificationListAdapter` chuẩn Android. */
class ManHinhThongBao : ManHinhCoSo {
    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        val state = ctx.state

        ui.addScreenHeader(container, "Thông báo", "Cập nhật vé, ưu đãi và tin điện ảnh")
        ui.addChipRow(container, listOf("Tất cả", "Vé", "Ưu đãi"), state.notificationTab) { selected ->
            state.notificationTab = selected
            ctx.rerender()
        }

        val categoryFilter = when (state.notificationTab) {
            "Vé" -> ThongBao.CATEGORY_TICKET
            "Ưu đãi" -> ThongBao.CATEGORY_PROMOTION
            else -> null
        }

        val notifications = ctx.notificationRepository.getNotifications(state.currentUserId, categoryFilter)
        if (notifications.isEmpty()) {
            ui.addViewWithMargin(container, ui.textView("Chưa có thông báo.", 14f, BangMauUngDung.TextSecondary))
            return
        }

        val adapter = DanhSachThongBaoAdapter(notifications, ui) { item ->
            val target = if (item.category == ThongBao.CATEGORY_TICKET) {
                DuongDanManHinh.MY_TICKETS
            } else {
                DuongDanManHinh.PROMOTIONS
            }
            ctx.navigate(target)
        }
        ui.addRecyclerView(container, adapter)
    }
}
