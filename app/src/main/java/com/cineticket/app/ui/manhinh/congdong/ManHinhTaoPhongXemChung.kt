package com.cineticket.app.ui.manhinh.congdong

import android.view.Gravity
import android.widget.LinearLayout
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung
import com.cineticket.app.tienich.TienIchHeThong

/** Màn hình Tạo & chia sẻ mã phòng xem chung CineDuo (`duo_rooms`, `duo_members`). */
class ManHinhTaoPhongXemChung : ManHinhCoSo {
    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        val connect = ctx.state.cineConnect
        ctx.socialRepository.ensureDuoRoom(ctx.state.currentUserId, connect.roomCode)

        ui.addScreenHeader(container, "Phòng xem chung", "01 / Mời bạn  •  02 / Chọn gu  •  03 / Đặt vé")

        ui.addCard(container) { card ->
            ui.addViewWithMargin(card, ui.textView("PHÒNG CỦA BẠN", 13f, BangMauUngDung.GoldHighlight, bold = true), 15)
            ui.addInfoRow(card, "Thành viên 1", ctx.state.userName)
            ui.addInfoRow(card, "Thành viên 2", if (connect.isRoomJoined) connect.partnerName else "Đang chờ...")
            ui.addViewWithMargin(
                card,
                ui.textView(connect.roomCode.replace("-", " - "), 25f, BangMauUngDung.TextPrimary, bold = true).apply {
                    gravity = Gravity.CENTER
                },
                12
            )
            ui.addButton(card, "Sao chép mã mời") {
                TienIchHeThong.copyToClipboard(ctx.activity, "CineDuo Room", connect.roomCode)
            }
            ui.addButton(card, "Gửi lời mời", primary = false) {
                TienIchHeThong.shareText(
                    ctx.activity,
                    "Tham gia CineDuo của mình bằng mã ${connect.roomCode}"
                )
            }
        }

        ui.addButton(container, "Mô phỏng bạn tham gia phòng") {
            ctx.socialRepository.joinDuoRoom(connect.roomCode, ctx.state.currentUserId, connect.partnerName)
            connect.isRoomJoined = true
            ctx.navigate(DuongDanManHinh.DUO_ROOM_CONFIRM)
        }
    }
}
