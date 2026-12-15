package com.cineticket.app.tienich

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Các hàm định dạng hiển thị (tiền tệ VNĐ, ngày giờ, tên viết tắt). */
object TienIchDinhDang {
    private val vietnamLocale = Locale("vi", "VN")

    /** Định dạng số tiền sang chuẩn Việt Nam, ví dụ: 120000 -> "120.000đ". */
    fun formatCurrency(amount: Int): String {
        return NumberFormat.getNumberInstance(vietnamLocale).format(amount) + "đ"
    }

    /** Định dạng timestamp mili-giây sang chuỗi "dd/MM/yyyy HH:mm". */
    fun formatDateTime(timestampMs: Long): String {
        return SimpleDateFormat("dd/MM/yyyy HH:mm", vietnamLocale).format(Date(timestampMs))
    }

    /** Lấy ngày hiện tại theo chuẩn ISO "yyyy-MM-dd" để so sánh hạn mã giảm giá. */
    fun todayIsoDate(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date())
    }

    /** Lấy tối đa 2 chữ cái viết tắt từ họ tên để hiển thị trên avatar (vd: "Minh Anh" -> "MA"). */
    fun extractInitials(fullName: String): String {
        val parts = fullName.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (parts.isEmpty()) return "CT"
        if (parts.size == 1) return parts[0].take(2).uppercase(vietnamLocale)
        val first = parts[parts.size - 2].first()
        val last = parts[parts.size - 1].first()
        return "$first$last".uppercase(vietnamLocale)
    }
}
