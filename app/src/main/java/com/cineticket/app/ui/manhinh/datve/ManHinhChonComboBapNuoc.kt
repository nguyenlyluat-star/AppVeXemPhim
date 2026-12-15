package com.cineticket.app.ui.manhinh.datve

import android.view.Gravity
import android.widget.LinearLayout
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung
import com.cineticket.app.tienich.TienIchDinhDang

/** Màn hình Chọn combo bắp nước đi kèm (hỗ trợ cả đặt vé đơn và CineDuo). */
class ManHinhChonComboBapNuoc : ManHinhCoSo {
    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        val cart = ctx.state.bookingCart

        ui.addScreenHeader(
            container,
            heading = if (cart.isDuoMode) "Bắp nước cho hai người" else "Thêm vị cho buổi phim",
            caption = "Combo ưu đãi chỉ dành cho đặt vé online."
        )

        cart.catalogCombos.forEach { combo ->
            val currentQty = cart.getComboQuantity(combo.id)
            ui.addCard(container) { card ->
                ui.addViewWithMargin(card, ui.textView("🍿 ${combo.name}", 18f, BangMauUngDung.TextPrimary, bold = true), 7)
                ui.addViewWithMargin(card, ui.textView(combo.description, 14f, BangMauUngDung.TextSecondary), 8)
                ui.addInfoRow(card, "Giá", TienIchDinhDang.formatCurrency(combo.price))

                val counterRow = ui.linearLayout(horizontal = true).apply { gravity = Gravity.CENTER_VERTICAL }
                val minusBtn = ui.textView("  −  ", 24f, BangMauUngDung.GoldHighlight, bold = true).apply {
                    setOnClickListener {
                        cart.setComboQuantity(combo.id, currentQty - 1)
                        ctx.rerender()
                    }
                }
                val qtyText = ui.textView(currentQty.toString(), 19f, BangMauUngDung.TextPrimary, bold = true)
                val plusBtn = ui.textView("  +  ", 24f, BangMauUngDung.GoldHighlight, bold = true).apply {
                    setOnClickListener {
                        cart.setComboQuantity(combo.id, currentQty + 1)
                        ctx.rerender()
                    }
                }
                counterRow.addView(minusBtn)
                counterRow.addView(qtyText)
                counterRow.addView(plusBtn)
                ui.addViewWithMargin(card, counterRow)
            }
        }

        ui.addInfoRow(
            container,
            "Tạm tính • vé + combo",
            TienIchDinhDang.formatCurrency(cart.seatTotal() + cart.comboTotal())
        )

        ui.addButton(container, "Tiếp tục") {
            ctx.navigate(if (cart.isDuoMode) DuongDanManHinh.DUO_ORDER_SUMMARY else DuongDanManHinh.ORDER_SUMMARY)
        }

        if (!cart.isDuoMode) {
            ui.addButton(container, "Bỏ qua combo", primary = false) {
                cart.clearAllCombos()
                ctx.navigate(DuongDanManHinh.ORDER_SUMMARY)
            }
        }
    }
}
