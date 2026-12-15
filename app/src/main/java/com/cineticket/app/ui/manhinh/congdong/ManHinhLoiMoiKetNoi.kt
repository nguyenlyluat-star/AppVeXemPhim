package com.cineticket.app.ui.manhinh.congdong

import android.widget.LinearLayout
import com.cineticket.app.model.LoiMoiKetNoi
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung

/** Màn hình Quản lý lời mời kết nối CineMatch (đọc/ghi bảng `cine_match_invites`). */
class ManHinhLoiMoiKetNoi : ManHinhCoSo {
    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        val connect = ctx.state.cineConnect

        ui.addScreenHeader(container, "Lời mời kết nối", "Chỉ khi hai bên đồng ý mới có thể xem phim chung.")

        ctx.socialRepository.getMatchInvites(ctx.state.currentUserId).forEach { invite ->
            ui.addCard(container) { card ->
                ui.addViewWithMargin(
                    card,
                    ui.textView("${invite.profileName} • ${invite.compatibility}% hợp gu", 17f, BangMauUngDung.TextPrimary, bold = true),
                    8
                )
                if (invite.status == LoiMoiKetNoi.STATUS_PENDING) {
                    ui.addButton(card, "Chấp nhận") {
                        ctx.socialRepository.updateMatchInvite(ctx.state.currentUserId, invite.profileName, accepted = true)
                        connect.isInviteAccepted = true
                        connect.isRoomJoined = true
                        ui.showToast("Đã lưu chấp nhận lời mời")
                        ctx.rerender()
                    }
                    ui.addButton(card, "Từ chối", primary = false) {
                        ctx.socialRepository.updateMatchInvite(ctx.state.currentUserId, invite.profileName, accepted = false)
                        ui.showToast("Đã lưu từ chối lời mời")
                        ctx.rerender()
                    }
                } else {
                    val statusLabel = if (invite.status == LoiMoiKetNoi.STATUS_ACCEPTED) "Đã chấp nhận" else "Đã từ chối"
                    ui.addViewWithMargin(card, ui.textView(statusLabel, 13f, BangMauUngDung.GoldHighlight), 0)
                }
            }
        }

        ui.addViewWithMargin(
            container,
            ui.textView(
                "Kết nối an toàn: chỉ sau khi hai bên đồng ý mới tạo phòng xem phim chung.",
                12f,
                BangMauUngDung.TextSecondary
            )
        )
    }
}
