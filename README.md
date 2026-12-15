# CineTicket v2.0 – Ứng dụng Đặt Vé Xem Phim Android (Kotlin + AndroidX + SQLite)

Ứng dụng **CineTicket** được xây dựng trên Android Studio bằng **Kotlin + AndroidX (`AppCompat`, `Fragment`, `RecyclerView`, `Core-KTX`) + SQLite cục bộ (`SQLiteOpenHelper` v2)**. Toàn bộ tên thư mục nghiệp vụ, file mã nguồn và file giao diện đã được **Việt hóa không dấu chuẩn Android** để thành viên trong nhóm nhận biết và mở đúng màn hình ngay lập tức khi vấn đáp.

> Xem thêm tài liệu **[HUONG_DAN_VAN_DAP.md](HUONG_DAN_VAN_DAP.md)** để tra cứu nhanh bảng ánh xạ màn hình → file code tiếng Việt.

---

## 1. Tài khoản dùng thử

| Vai trò | Email | Mật khẩu | Ghi chú |
|---|---|---|---|
| **Khách hàng** | `minhanh@email.com` | `123456` | Đặt vé, đánh giá phim, CinePass, CineConnect |
| **Quản trị viên (Admin)** | `admin@cineticket.com` | `admin123` | Mở thêm `ManHinhQuanTriAdmin` (Biểu đồ doanh thu, CRUD Phim & Suất chiếu) |

- **Mã OTP demo (Quên mật khẩu)**: `241026`
- **Mã khuyến mãi mẫu**: `CINETICKET30`, `CINEMAX30`, `CINEWED`

---

## 2. Cấu trúc thư mục mã nguồn (đã Việt hóa)

```text
app/src/main/
├── AndroidManifest.xml
├── res/
│   ├── anim/                           # truot_vao_phai.xml, truot_vao_trai.xml, mo_dan_ra.xml
│   ├── drawable/                       # ic_trang_chu, ic_rap_chieu, ic_ve_phim, ic_khuyen_mai, ic_ca_nhan, ...
│   ├── layout/                         # activity_main, activity_chi_tiet_ve, fragment_khung_man_hinh, item_the_phim, item_the_ve, item_giao_dich, item_thong_bao
│   └── values/                         # colors.xml, dimens.xml, strings.xml, themes.xml
└── java/com/cineticket/app/
    ├── MainActivity.kt                 # Entry point chuẩn Android: quản lý FragmentManager, Intent & Theme
    ├── model/                          # 14 lớp dữ liệu: NguoiDung, Phim, SuatChieu, ThongTinGhe, DonDatVe, GiaoDich, DanhGiaPhim...
    ├── dulieu/
    │   ├── csdl/                       # CoSoDuLieuCineTicket, CauTrucBangSQLite (20 bảng, v2), DuLieuMauKhoiTao
    │   ├── cucbo/                      # QuanLyPhienDangNhap (SharedPreferences)
    │   └── kho/                        # 7 Kho truy vấn SQLite: KhoTaiKhoan, KhoPhimVaSuatChieu, KhoDatVeVaGiaoDich, KhoThongBao, KhoCongDongCineConnect, KhoDanhGiaPhim, KhoQuanTriAdmin
    ├── dieuhuong/                      # DuongDanManHinh (Enum 45 route), BoDieuHuongManHinh
    ├── trangthai/                      # TrangThaiUngDung, TrangThaiGioDatVe (giá VIP), TrangThaiCineConnect, DongHoGiuGhe (CountDownTimer)
    ├── tienich/                        # TienIchDinhDang, MaHoaMatKhau (SHA-256), TienIchHeThong, ThongBaoHeThongAndroid
    └── ui/
        ├── activity/                   # ChiTietVeActivity (Activity thứ 2 mở bằng Intent)
        ├── fragment/                   # KhungManHinhFragment (Fragment chuẩn Android)
        ├── adapter/                    # DanhSachPhimAdapter, DanhSachVeAdapter, LichSuGiaoDichAdapter, DanhSachThongBaoAdapter
        ├── theme/                      # BangMauUngDung (Dark / Light Mode)
        ├── thanhphan/                  # ThanhPhanGiaoDien, ThanhTieuDeTren, ThanhDieuHuongDuoi, VePosterPhimView, VeManChieuCongView, VeMaQrView, VeBieuDoDoanhThuView
        └── manhinh/                    # 37 file màn hình chia theo 7 thư mục:
            ├── xacthuc/                # ManHinhChaoMung, ManHinhGioiThieu, ManHinhDangNhap, ManHinhDangKy, ManHinhQuenMatKhau
            ├── trangchu/               # ManHinhTrangChu, ManHinhChiTietPhim, ManHinhTimKiemVaLocPhim, ManHinhKhuyenMai
            ├── datve/                  # ManHinhChonRapVaSuatChieu, ManHinhChonGhe, ManHinhChonComboBapNuoc, ManHinhXacNhanDonHang, ManHinhThanhToan, ManHinhDatVeThanhCong
            ├── ve/                     # ManHinhVeCuaToi, ManHinhChiTietVe, ManHinhLichSuGiaoDich
            ├── canhan/                 # ManHinhCaNhan, ManHinhChinhSuaHoSo, ManHinhDoiMatKhau, ManHinhThongBao, ManHinhCinePass, ManHinhTheKyNiem, ManHinhThuThach
            ├── quantri/                # ManHinhQuanTriAdmin
            └── congdong/               # 11 màn hình CineConnect / CineDuo / CineMatch
```

---

## 3. Mở và chạy dự án

1. Mở **Android Studio** → **Open** → chọn thư mục `CineTicket_AndroidStudio`.
2. Chọn **JDK 17** và **Android SDK Platform 35** nếu được yêu cầu.
3. Chờ **Gradle Sync** hoàn tất → chọn máy ảo (AVD) hoặc điện thoại Android → nhấn **Run**.
