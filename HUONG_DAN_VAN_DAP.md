# Hướng dẫn Vấn đáp – Dự án CineTicket v2.0 (Bản tên file Tiếng Việt)

Toàn bộ thư mục và tên file đã được Việt hóa không dấu chuẩn Android để bạn **nhìn tên file là mở đúng ngay trong 2 giây** khi giảng viên hỏi.

---

## 1. Bảng tra cứu nhanh theo kỹ thuật Android

| Giảng viên hỏi về... | File mở ngay |
|---|---|
| Activity chính & cấu hình khởi chạy | `MainActivity.kt` |
| Activity thứ 2 mở bằng `Intent` | `ui/activity/ChiTietVeActivity.kt` + `res/layout/activity_chi_tiet_ve.xml` |
| `Fragment` & hiệu ứng trượt chuyển trang | `ui/fragment/KhungManHinhFragment.kt` + `res/anim/truot_vao_phai.xml`, `truot_vao_trai.xml`, `mo_dan_ra.xml` |
| `RecyclerView` + `Adapter` + XML Item | `ui/adapter/DanhSachPhimAdapter.kt`, `DanhSachVeAdapter.kt`, `LichSuGiaoDichAdapter.kt`, `DanhSachThongBaoAdapter.kt` + `res/layout/item_*.xml` |
| Cơ sở dữ liệu SQLite (20 bảng, v2, Migration) | `dulieu/csdl/CoSoDuLieuCineTicket.kt`, `CauTrucBangSQLite.kt`, `DuLieuMauKhoiTao.kt` |
| SQLite Transaction chống trùng ghế & Hoàn ghế | `dulieu/kho/KhoDatVeVaGiaoDich.kt` (`createBooking`, `cancelBooking`) |
| Mã hóa mật khẩu SHA-256 | `tienich/MaHoaMatKhau.kt` & `dulieu/kho/KhoTaiKhoan.kt` |
| Thông báo hệ thống Android thật (`NotificationManager`) | `tienich/ThongBaoHeThongAndroid.kt` |
| Đồng hồ đếm ngược giữ ghế (`CountDownTimer`) | `trangthai/DongHoGiuGhe.kt` |
| Custom View 2D Canvas (QR, Biểu đồ, Poster, Màn chiếu) | `ui/thanhphan/VeMaQrView.kt`, `VeBieuDoDoanhThuView.kt`, `VePosterPhimView.kt`, `VeManChieuCongView.kt` |
| Chế độ Sáng / Tối (`Dark / Light Mode`) | `ui/theme/BangMauUngDung.kt` & `dulieu/cucbo/QuanLyPhienDangNhap.kt` |
| Icon Vector Drawable | `res/drawable/ic_*.xml` & `ui/thanhphan/ThanhTieuDeTren.kt`, `ThanhDieuHuongDuoi.kt` |

---

## 2. Bảng tra cứu nhanh 7 thư mục màn hình (`ui/manhinh/`)

| Thư mục | Các file màn hình tiếng Việt | Kho dữ liệu (`dulieu/kho/`) |
|---|---|---|
| **`xacthuc/`** | `ManHinhChaoMung.kt`, `ManHinhGioiThieu.kt`, `ManHinhDangNhap.kt`, `ManHinhDangKy.kt`, `ManHinhQuenMatKhau.kt` | `KhoTaiKhoan.kt` |
| **`trangchu/`** | `ManHinhTrangChu.kt`, `ManHinhChiTietPhim.kt`, `ManHinhTimKiemVaLocPhim.kt`, `ManHinhKhuyenMai.kt` | `KhoPhimVaSuatChieu.kt`, `KhoDanhGiaPhim.kt` |
| **`datve/`** | `ManHinhChonRapVaSuatChieu.kt`, `ManHinhChonGhe.kt`, `ManHinhChonComboBapNuoc.kt`, `ManHinhXacNhanDonHang.kt`, `ManHinhThanhToan.kt`, `ManHinhDatVeThanhCong.kt` | `KhoDatVeVaGiaoDich.kt`, `TrangThaiGioDatVe.kt` |
| **`ve/`** | `ManHinhVeCuaToi.kt`, `ManHinhChiTietVe.kt`, `ManHinhLichSuGiaoDich.kt` | `KhoDatVeVaGiaoDich.kt`, `ChiTietVeActivity.kt` |
| **`canhan/`** | `ManHinhCaNhan.kt`, `ManHinhChinhSuaHoSo.kt`, `ManHinhDoiMatKhau.kt`, `ManHinhThongBao.kt`, `ManHinhCinePass.kt`, `ManHinhTheKyNiem.kt`, `ManHinhThuThach.kt` | `KhoDatVeVaGiaoDich.kt`, `KhoTaiKhoan.kt`, `KhoThongBao.kt` |
| **`quantri/`** | `ManHinhQuanTriAdmin.kt` | `KhoQuanTriAdmin.kt` |
| **`congdong/`** | `ManHinhTrungTamCineConnect.kt`, `ManHinhTaoPhongXemChung.kt`, `ManHinhXacNhanPhongChung.kt`, `ManHinhChonGuPhim.kt`, `ManHinhVuotChonPhim.kt`, `ManHinhKetQuaHopGu.kt`, `ManHinhKeHoachXemChung.kt`, `ManHinhTimBanCungGu.kt`, `ManHinhHoSoBanBe.kt`, `ManHinhLoiMoiKetNoi.kt`, `ManHinhQuyenRiengTu.kt` | `KhoCongDongCineConnect.kt` |

---

## 3. Tài khoản demo nhanh
- **Khách hàng**: `minhanh@email.com` / `123456`
- **Quản trị viên (Admin)**: `admin@cineticket.com` / `admin123`
- **OTP Quên mật khẩu**: `241026`
