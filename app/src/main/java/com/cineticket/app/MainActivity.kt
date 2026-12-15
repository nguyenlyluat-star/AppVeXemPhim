package com.cineticket.app

import android.app.Activity
import android.os.Bundle
import android.widget.LinearLayout
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.cineticket.app.dulieu.csdl.CoSoDuLieuCineTicket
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
import com.cineticket.app.ui.activity.ChiTietVeActivity
import com.cineticket.app.ui.thanhphan.ThanhDieuHuongDuoi
import com.cineticket.app.ui.thanhphan.ThanhTieuDeTren
import com.cineticket.app.ui.thanhphan.ThanhPhanGiaoDien
import com.cineticket.app.ui.fragment.KhungManHinhFragment
import com.cineticket.app.ui.manhinh.ManHinhCoSo
import com.cineticket.app.ui.manhinh.NguCanhManHinh
import com.cineticket.app.ui.manhinh.quantri.ManHinhQuanTriAdmin
import com.cineticket.app.ui.manhinh.xacthuc.ManHinhQuenMatKhau
import com.cineticket.app.ui.manhinh.xacthuc.ManHinhDangNhap
import com.cineticket.app.ui.manhinh.xacthuc.ManHinhGioiThieu
import com.cineticket.app.ui.manhinh.xacthuc.ManHinhDangKy
import com.cineticket.app.ui.manhinh.xacthuc.ManHinhChaoMung
import com.cineticket.app.ui.manhinh.datve.ManHinhDatVeThanhCong
import com.cineticket.app.ui.manhinh.datve.ManHinhChonComboBapNuoc
import com.cineticket.app.ui.manhinh.datve.ManHinhXacNhanDonHang
import com.cineticket.app.ui.manhinh.datve.ManHinhThanhToan
import com.cineticket.app.ui.manhinh.datve.ManHinhChonGhe
import com.cineticket.app.ui.manhinh.datve.ManHinhChonRapVaSuatChieu
import com.cineticket.app.ui.manhinh.trangchu.ManHinhTrangChu
import com.cineticket.app.ui.manhinh.trangchu.ManHinhChiTietPhim
import com.cineticket.app.ui.manhinh.trangchu.ManHinhKhuyenMai
import com.cineticket.app.ui.manhinh.trangchu.ManHinhTimKiemVaLocPhim
import com.cineticket.app.ui.manhinh.canhan.ManHinhThuThach
import com.cineticket.app.ui.manhinh.canhan.ManHinhDoiMatKhau
import com.cineticket.app.ui.manhinh.canhan.ManHinhCinePass
import com.cineticket.app.ui.manhinh.canhan.ManHinhChinhSuaHoSo
import com.cineticket.app.ui.manhinh.canhan.ManHinhTheKyNiem
import com.cineticket.app.ui.manhinh.canhan.ManHinhThongBao
import com.cineticket.app.ui.manhinh.canhan.ManHinhCaNhan
import com.cineticket.app.ui.manhinh.congdong.ManHinhTrungTamCineConnect
import com.cineticket.app.ui.manhinh.congdong.ManHinhKeHoachXemChung
import com.cineticket.app.ui.manhinh.congdong.ManHinhXacNhanPhongChung
import com.cineticket.app.ui.manhinh.congdong.ManHinhTaoPhongXemChung
import com.cineticket.app.ui.manhinh.congdong.ManHinhTimBanCungGu
import com.cineticket.app.ui.manhinh.congdong.ManHinhHoSoBanBe
import com.cineticket.app.ui.manhinh.congdong.ManHinhLoiMoiKetNoi
import com.cineticket.app.ui.manhinh.congdong.ManHinhKetQuaHopGu
import com.cineticket.app.ui.manhinh.congdong.ManHinhVuotChonPhim
import com.cineticket.app.ui.manhinh.congdong.ManHinhQuyenRiengTu
import com.cineticket.app.ui.manhinh.congdong.ManHinhChonGuPhim
import com.cineticket.app.ui.manhinh.ve.ManHinhVeCuaToi
import com.cineticket.app.ui.manhinh.ve.ManHinhChiTietVe
import com.cineticket.app.ui.manhinh.ve.ManHinhLichSuGiaoDich
import com.cineticket.app.ui.theme.BangMauUngDung
import com.cineticket.app.tienich.ThongBaoHeThongAndroid

/**
 * Activity chính của ứng dụng CineTicket (`AppCompatActivity` + `FragmentManager`):
 * - Điều phối hiển thị TopBar, `ScreenHostFragment` (có hiệu ứng chuyển cảnh XML) và BottomNav.
 * - Mở `TicketDetailActivity` bằng explicit `Intent` + `ActivityResultLauncher`.
 * - Hỗ trợ chuyển đổi Dark/Light Mode động và bắn thông báo hệ thống Android thật.
 */
class MainActivity : AppCompatActivity(), KhungManHinhFragment.HostCallback {

    private lateinit var rootContainer: LinearLayout
    private lateinit var headerContainer: LinearLayout
    private lateinit var footerContainer: LinearLayout

    private lateinit var database: CoSoDuLieuCineTicket
    private lateinit var sessionManager: QuanLyPhienDangNhap
    private lateinit var authRepository: KhoTaiKhoan
    private lateinit var movieRepository: KhoPhimVaSuatChieu
    private lateinit var bookingRepository: KhoDatVeVaGiaoDich
    private lateinit var notificationRepository: KhoThongBao
    private lateinit var socialRepository: KhoCongDongCineConnect
    private lateinit var reviewRepository: KhoDanhGiaPhim
    private lateinit var adminRepository: KhoQuanTriAdmin

    private lateinit var ui: ThanhPhanGiaoDien
    private lateinit var appState: TrangThaiUngDung
    private lateinit var navigator: BoDieuHuongManHinh
    private lateinit var screenContext: NguCanhManHinh

    private val ticketActivityLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val action = result.data?.getStringExtra(ChiTietVeActivity.EXTRA_RESULT_ACTION)
            appState.syncUserData(
                userId = appState.currentUserId,
                socialRepository = socialRepository,
                bookingRepository = bookingRepository,
                sessionManager = sessionManager
            )
            when (action) {
                ChiTietVeActivity.ACTION_CHECKED_IN -> navigator.navigate(DuongDanManHinh.MEMORY_CARD)
                ChiTietVeActivity.ACTION_CANCELLED -> navigator.navigate(DuongDanManHinh.MY_TICKETS)
                else -> refreshCurrentScreen()
            }
        } else {
            refreshCurrentScreen()
        }
    }

    /** Bảng ánh xạ trực tiếp từ `ScreenRoute` sang lớp màn hình tương ứng. */
    private val screenRegistry: Map<DuongDanManHinh, ManHinhCoSo> by lazy {
        mapOf(
            // 1. Khởi động & Xác thực
            DuongDanManHinh.SPLASH to ManHinhChaoMung(),
            DuongDanManHinh.ONBOARDING to ManHinhGioiThieu(),
            DuongDanManHinh.LOGIN to ManHinhDangNhap(),
            DuongDanManHinh.REGISTER to ManHinhDangKy(),
            DuongDanManHinh.FORGOT_PASSWORD to ManHinhQuenMatKhau(),

            // 2. Trang chủ, Phim & Tìm kiếm
            DuongDanManHinh.HOME to ManHinhTrangChu(),
            DuongDanManHinh.MOVIE_DETAIL to ManHinhChiTietPhim(),
            DuongDanManHinh.SEARCH to ManHinhTimKiemVaLocPhim(showFilters = false),
            DuongDanManHinh.MOVIE_FILTER to ManHinhTimKiemVaLocPhim(showFilters = true),
            DuongDanManHinh.PROMOTIONS to ManHinhKhuyenMai(),

            // 3. Luồng Đặt vé đơn & Đặt vé đôi
            DuongDanManHinh.SHOWTIME_SELECTION to ManHinhChonRapVaSuatChieu(),
            DuongDanManHinh.SEAT_SELECTION to ManHinhChonGhe(isDuoMode = false),
            DuongDanManHinh.DUO_SEAT_SELECTION to ManHinhChonGhe(isDuoMode = true),
            DuongDanManHinh.COMBO_SELECTION to ManHinhChonComboBapNuoc(),
            DuongDanManHinh.DUO_COMBO_SELECTION to ManHinhChonComboBapNuoc(),
            DuongDanManHinh.ORDER_SUMMARY to ManHinhXacNhanDonHang(),
            DuongDanManHinh.DUO_ORDER_SUMMARY to ManHinhXacNhanDonHang(),
            DuongDanManHinh.PAYMENT to ManHinhThanhToan(),
            DuongDanManHinh.DUO_PAYMENT to ManHinhThanhToan(),
            DuongDanManHinh.BOOKING_SUCCESS to ManHinhDatVeThanhCong(),
            DuongDanManHinh.DUO_BOOKING_SUCCESS to ManHinhDatVeThanhCong(),

            // 4. Vé điện tử & Giao dịch
            DuongDanManHinh.MY_TICKETS to ManHinhVeCuaToi(),
            DuongDanManHinh.TICKET_DETAIL to ManHinhChiTietVe(ManHinhChiTietVe.TicketMode.SINGLE),
            DuongDanManHinh.DUO_TICKET_A to ManHinhChiTietVe(ManHinhChiTietVe.TicketMode.DUO_MEMBER_A),
            DuongDanManHinh.DUO_TICKET_B to ManHinhChiTietVe(ManHinhChiTietVe.TicketMode.DUO_MEMBER_B),
            DuongDanManHinh.TRANSACTION_HISTORY to ManHinhLichSuGiaoDich(),

            // 5. Hồ sơ, Thông báo, CinePass & Quản trị Admin
            DuongDanManHinh.NOTIFICATIONS to ManHinhThongBao(),
            DuongDanManHinh.PROFILE to ManHinhCaNhan(),
            DuongDanManHinh.EDIT_PROFILE to ManHinhChinhSuaHoSo(),
            DuongDanManHinh.CHANGE_PASSWORD to ManHinhDoiMatKhau(),
            DuongDanManHinh.CINE_PASS to ManHinhCinePass(),
            DuongDanManHinh.MEMORY_CARD to ManHinhTheKyNiem(),
            DuongDanManHinh.CHALLENGES to ManHinhThuThach(),
            DuongDanManHinh.ADMIN_DASHBOARD to ManHinhQuanTriAdmin(),

            // 6. Cộng đồng CineConnect / CineDuo / CineMatch
            DuongDanManHinh.CINE_CONNECT to ManHinhTrungTamCineConnect(),
            DuongDanManHinh.DUO_ROOM_CREATE to ManHinhTaoPhongXemChung(),
            DuongDanManHinh.DUO_ROOM_CONFIRM to ManHinhXacNhanPhongChung(),
            DuongDanManHinh.TASTE_PREFERENCES to ManHinhChonGuPhim(),
            DuongDanManHinh.MOVIE_SWIPE to ManHinhVuotChonPhim(),
            DuongDanManHinh.MATCH_RESULTS to ManHinhKetQuaHopGu(),
            DuongDanManHinh.DUO_PLAN to ManHinhKeHoachXemChung(),
            DuongDanManHinh.FIND_FRIENDS to ManHinhTimBanCungGu(),
            DuongDanManHinh.FRIEND_PROFILE to ManHinhHoSoBanBe(),
            DuongDanManHinh.MATCH_INVITES to ManHinhLoiMoiKetNoi(),
            DuongDanManHinh.PRIVACY_SETTINGS to ManHinhQuyenRiengTu()
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bindViews()
        applySystemBarInsets()
        initDependencies()
        restoreInitialState()
        setupBackDispatcher()

        ThongBaoHeThongAndroid.ensureChannel(this)
        ThongBaoHeThongAndroid.requestPermissionIfNeeded(this)

        showRouteFragment(navigator.currentRoute, isForward = true, animate = false)
    }

    private fun bindViews() {
        rootContainer = findViewById(R.id.rootContainer)
        headerContainer = findViewById(R.id.headerContainer)
        footerContainer = findViewById(R.id.footerContainer)
    }

    /** Tránh thanh tiêu đề (Avatar, Chuông, Back) bị che dưới thanh trạng thái trên Android 15+ (Edge-to-Edge). */
    private fun applySystemBarInsets() {
        val fallbackTop = getStatusBarHeightFallback()
        rootContainer.setPadding(0, fallbackTop, 0, 0)
        headerContainer.elevation = 8f

        ViewCompat.setOnApplyWindowInsetsListener(rootContainer) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                    WindowInsetsCompat.Type.displayCutout() or
                    WindowInsetsCompat.Type.ime()
            )
            val safeTop = maxOf(bars.top, fallbackTop)
            view.setPadding(bars.left, safeTop, bars.right, bars.bottom)
            insets
        }
        rootContainer.addOnAttachStateChangeListener(object : android.view.View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: android.view.View) {
                ViewCompat.requestApplyInsets(v)
            }

            override fun onViewDetachedFromWindow(v: android.view.View) = Unit
        })
        ViewCompat.requestApplyInsets(rootContainer)
    }

    private fun getStatusBarHeightFallback(): Int {
        val resId = resources.getIdentifier("status_bar_height", "dimen", "android")
        return if (resId > 0) resources.getDimensionPixelSize(resId) else (28 * resources.displayMetrics.density).toInt()
    }

    private fun initDependencies() {
        database = CoSoDuLieuCineTicket(this)
        sessionManager = QuanLyPhienDangNhap(this)
        BangMauUngDung.applyMode(sessionManager.isDarkTheme)

        authRepository = KhoTaiKhoan(database)
        movieRepository = KhoPhimVaSuatChieu(database)
        bookingRepository = KhoDatVeVaGiaoDich(database, movieRepository)
        notificationRepository = KhoThongBao(database)
        socialRepository = KhoCongDongCineConnect(database)
        reviewRepository = KhoDanhGiaPhim(database)
        adminRepository = KhoQuanTriAdmin(database)

        ui = ThanhPhanGiaoDien(this)
        appState = TrangThaiUngDung()

        val initialRoute = if (sessionManager.isSignedIn) DuongDanManHinh.HOME else DuongDanManHinh.SPLASH
        navigator = BoDieuHuongManHinh(initialRoute) { isForward ->
            showRouteFragment(navigator.currentRoute, isForward = isForward, animate = true)
        }

        screenContext = NguCanhManHinh(
            activity = this,
            ui = ui,
            state = appState,
            navigator = navigator,
            sessionManager = sessionManager,
            authRepository = authRepository,
            movieRepository = movieRepository,
            bookingRepository = bookingRepository,
            notificationRepository = notificationRepository,
            socialRepository = socialRepository,
            reviewRepository = reviewRepository,
            adminRepository = adminRepository,
            rerender = { refreshCurrentScreen() },
            toggleTheme = { toggleDarkLightTheme() },
            openTicketActivity = { bookingId, mode -> launchTicketDetailActivity(bookingId, mode) }
        )
    }

    private fun restoreInitialState() {
        appState.bookingCart.loadComboCatalog(bookingRepository.getCombos())

        val savedUser = authRepository.getUserById(sessionManager.userId) ?: authRepository.getDemoUser()
        if (savedUser != null) {
            appState.currentUserId = savedUser.id
            appState.userName = sessionManager.userName ?: savedUser.fullName
            appState.userEmail = sessionManager.userEmail ?: savedUser.email
            appState.userPhone = savedUser.phone.orEmpty()
            appState.userRole = savedUser.role
        }

        appState.isSignedIn = sessionManager.isSignedIn
        appState.bookingCart.hasCreatedTicket = sessionManager.hasTicket
        appState.bookingCart.isTicketCheckedIn = sessionManager.isTicketCheckedIn
        appState.bookingCart.currentBookingId = sessionManager.lastBookingId
        appState.bookingCart.currentBookingCode = sessionManager.lastBookingCode
        appState.bookingCart.syncShowtimeFromDatabase(movieRepository)

        appState.syncUserData(
            userId = appState.currentUserId,
            socialRepository = socialRepository,
            bookingRepository = bookingRepository,
            sessionManager = sessionManager
        )
    }

    private fun setupBackDispatcher() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                handleBackNavigation()
            }
        })
    }

    /** Điều hướng bằng `FragmentManager` kèm hiệu ứng trượt chuyển màn hình (Transition Animation). */
    private fun showRouteFragment(route: DuongDanManHinh, isForward: Boolean, animate: Boolean) {
        applyChromeColors()
        renderTopAndBottomBars(route)

        val transaction = supportFragmentManager.beginTransaction()
        if (animate) {
            val enterAnim = if (isForward) R.anim.truot_vao_phai else R.anim.truot_vao_trai
            transaction.setCustomAnimations(enterAnim, R.anim.mo_dan_ra)
        }
        transaction.replace(R.id.fragmentContainer, KhungManHinhFragment.newInstance(route), TAG_ACTIVE_SCREEN)
        transaction.commitAllowingStateLoss()
    }

    /** Vẽ lại màn hình hiện tại tại chỗ mà không làm giật Fragment. */
    private fun refreshCurrentScreen() {
        applyChromeColors()
        renderTopAndBottomBars(navigator.currentRoute)
        val activeFragment = supportFragmentManager.findFragmentByTag(TAG_ACTIVE_SCREEN) as? KhungManHinhFragment
        activeFragment?.refreshContent(scrollToTop = false)
    }

    private fun applyChromeColors() {
        rootContainer.setBackgroundColor(BangMauUngDung.Background)
        headerContainer.setBackgroundColor(BangMauUngDung.Background)
        footerContainer.setBackgroundColor(BangMauUngDung.Background)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.isAppearanceLightStatusBars = !BangMauUngDung.isDarkMode
        controller.isAppearanceLightNavigationBars = !BangMauUngDung.isDarkMode
    }

    private fun renderTopAndBottomBars(route: DuongDanManHinh) {
        ThanhTieuDeTren.render(
            headerContainer = headerContainer,
            route = route,
            userName = appState.userName,
            isAdmin = appState.isAdmin,
            ui = ui,
            onBackClick = { handleBackNavigation() },
            onProfileClick = { navigator.navigate(DuongDanManHinh.PROFILE) },
            onNotificationClick = { navigator.navigate(DuongDanManHinh.NOTIFICATIONS) },
            onAdminClick = { navigator.navigate(DuongDanManHinh.ADMIN_DASHBOARD) }
        )

        ThanhDieuHuongDuoi.render(
            footerContainer = footerContainer,
            currentRoute = route,
            ui = ui,
            onTabSelected = { targetRoute -> navigator.navigate(targetRoute) }
        )
    }

    override fun renderRouteInto(route: DuongDanManHinh, container: LinearLayout) {
        screenRegistry[route]?.render(container, screenContext)
    }

    private fun toggleDarkLightTheme() {
        val nextDark = !BangMauUngDung.isDarkMode
        sessionManager.isDarkTheme = nextDark
        BangMauUngDung.applyMode(nextDark)
        ui.showToast(if (nextDark) "Đã chuyển sang chế độ Tối" else "Đã chuyển sang chế độ Sáng")
        refreshCurrentScreen()
    }

    private fun launchTicketDetailActivity(bookingId: Long, mode: ManHinhChiTietVe.TicketMode) {
        val intent = ChiTietVeActivity.createIntent(
            context = this,
            bookingId = bookingId,
            mode = mode,
            userName = appState.userName,
            partnerName = appState.cineConnect.partnerName
        )
        ticketActivityLauncher.launch(intent)
    }

    private fun handleBackNavigation() {
        if (!navigator.goBack(isSignedIn = appState.isSignedIn)) {
            ui.showConfirmDialog(
                title = "Thoát CineTicket",
                message = "Bạn muốn thoát ứng dụng?",
                confirmText = "Thoát"
            ) {
                finish()
            }
        }
    }

    override fun onDestroy() {
        appState.seatHoldTimer.stop()
        database.close()
        super.onDestroy()
    }

    companion object {
        private const val TAG_ACTIVE_SCREEN = "active_screen_fragment"
    }
}
