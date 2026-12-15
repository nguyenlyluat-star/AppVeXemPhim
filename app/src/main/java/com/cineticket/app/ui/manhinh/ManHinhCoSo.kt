package com.cineticket.app.ui.manhinh

import android.app.Activity
import android.widget.LinearLayout
import com.cineticket.app.dulieu.cucbo.QuanLyPhienDangNhap
import com.cineticket.app.dulieu.kho.KhoQuanTriAdmin
import com.cineticket.app.dulieu.kho.KhoTaiKhoan
import com.cineticket.app.dulieu.kho.KhoDatVeVaGiaoDich
import com.cineticket.app.dulieu.kho.KhoPhimVaSuatChieu
import com.cineticket.app.dulieu.kho.KhoThongBao
import com.cineticket.app.dulieu.kho.KhoDanhGiaPhim
import com.cineticket.app.dulieu.kho.KhoCongDongCineConnect
import com.cineticket.app.dieuhuong.BoDieuHuongManHinh
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.trangthai.TrangThaiUngDung
import com.cineticket.app.ui.thanhphan.ThanhPhanGiaoDien
import com.cineticket.app.ui.manhinh.ve.ManHinhChiTietVe

/**
 * Ngữ cảnh dùng chung truyền vào từng màn hình, cung cấp quyền truy cập sạch sẽ
 * vào State, Navigator, toàn bộ 7 Repository, chuyển đổi Theme và mở `TicketDetailActivity` qua `Intent`.
 */
data class NguCanhManHinh(
    val activity: Activity,
    val ui: ThanhPhanGiaoDien,
    val state: TrangThaiUngDung,
    val navigator: BoDieuHuongManHinh,
    val sessionManager: QuanLyPhienDangNhap,
    val authRepository: KhoTaiKhoan,
    val movieRepository: KhoPhimVaSuatChieu,
    val bookingRepository: KhoDatVeVaGiaoDich,
    val notificationRepository: KhoThongBao,
    val socialRepository: KhoCongDongCineConnect,
    val reviewRepository: KhoDanhGiaPhim,
    val adminRepository: KhoQuanTriAdmin,
    val rerender: () -> Unit,
    val toggleTheme: () -> Unit,
    val openTicketActivity: (bookingId: Long, mode: ManHinhChiTietVe.TicketMode) -> Unit
) {
    fun navigate(route: DuongDanManHinh) = navigator.navigate(route)

    fun syncUserData(userId: Long) {
        state.syncUserData(
            userId = userId,
            socialRepository = socialRepository,
            bookingRepository = bookingRepository,
            sessionManager = sessionManager
        )
    }
}

/** Giao diện chuẩn mà tất cả các màn hình trong `ui/screens/` đều triển khai. */
interface ManHinhCoSo {
    fun render(container: LinearLayout, ctx: NguCanhManHinh)
}
