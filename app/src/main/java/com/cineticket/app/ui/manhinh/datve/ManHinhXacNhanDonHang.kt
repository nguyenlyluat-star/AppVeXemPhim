package com.cineticket.app.ui.manhinh.datve

import android.widget.LinearLayout
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.theme.BangMauUngDung
import com.cineticket.app.tienich.TienIchDinhDang
import java.util.Locale

/** Màn hình Xác nhận đơn hàng hiển thị rõ phụ thu ghế VIP & áp dụng mã khuyến mãi. */
class ManHinhXacNhanDonHang : ManHinhCoSo {
    override fun render(container: LinearLayout, ctx: NguCanhManHinh) {
        val ui = ctx.ui
        val cart = ctx.state.bookingCart

        ui.addScreenHeader(
            container,
            heading = if (cart.isDuoMode) "Đơn hàng CineDuo" else "Xác nhận đơn hàng",
            caption = cart.movieTitle
        )

        val seatDetails = cart.selectedSeats.sorted().joinToString(", ") { code ->
            if (cart.isVipSeat(code)) "$code (VIP)" else code
        }

        ui.addCard(container) { card ->
            ui.addInfoRow(card, "Rạp", cart.cinemaName)
            ui.addInfoRow(card, "Suất chiếu", "${cart.showDate} • ${cart.showTime}")
            ui.addInfoRow(card, "Ghế", seatDetails)
            if (cart.vipSeatCount() > 0) {
                ui.addInfoRow(card, "Phụ thu ghế VIP", "${cart.vipSeatCount()} ghế × 20.000đ")
            }
            cart.catalogCombos.forEach { combo ->
                val qty = cart.getComboQuantity(combo.id)
                if (qty > 0) {
                    ui.addInfoRow(card, "$qty × ${combo.name}", TienIchDinhDang.formatCurrency(qty * combo.price))
                }
            }
        }

        ui.addViewWithMargin(container, ui.textView("Mã khuyến mãi", 16f, BangMauUngDung.TextPrimary, bold = true), 7)
        val promoInput = ui.addTextInput(container, "Nhập mã giảm giá", cart.promoCode)
        ui.addButton(container, "Áp dụng", primary = false) {
            val code = promoInput.text.toString().trim().uppercase(Locale.ROOT)
            val subtotal = cart.seatTotal() + cart.comboTotal()
            val promotion = ctx.bookingRepository.getPromotion(code)
            if (promotion != null && subtotal >= promotion.minOrder) {
                cart.promoCode = promotion.code
                cart.discountAmount = promotion.discountAmount.coerceAtMost(subtotal)
                ui.showToast("Đã áp dụng ${TienIchDinhDang.formatCurrency(cart.discountAmount)}")
            } else {
                cart.promoCode = code
                cart.discountAmount = 0
                ui.showToast("Mã không hợp lệ, hết hạn hoặc chưa đạt giá trị tối thiểu")
            }
            ctx.rerender()
        }

        ui.addCard(container) { card ->
            ui.addInfoRow(card, "Tiền vé (${cart.selectedSeats.size} ghế)", TienIchDinhDang.formatCurrency(cart.seatTotal()))
            ui.addInfoRow(card, "Combo", TienIchDinhDang.formatCurrency(cart.comboTotal()))
            ui.addInfoRow(card, "Giảm giá", "−${TienIchDinhDang.formatCurrency(cart.discountAmount)}")
            ui.addInfoRow(card, "TỔNG THANH TOÁN", TienIchDinhDang.formatCurrency(cart.grandTotal()))
        }

        ui.addViewWithMargin(
            container,
            ui.textView("Giá minh họa • Không thu tiền thật", 12f, BangMauUngDung.TextSecondary),
            12
        )

        ui.addButton(container, "Thanh toán") {
            ctx.navigate(if (cart.isDuoMode) DuongDanManHinh.DUO_PAYMENT else DuongDanManHinh.PAYMENT)
        }
    }
}
