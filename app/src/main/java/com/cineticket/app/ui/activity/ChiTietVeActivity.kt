package com.cineticket.app.ui.activity

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.cineticket.app.R
import com.cineticket.app.dulieu.csdl.CoSoDuLieuCineTicket
import com.cineticket.app.dulieu.cucbo.QuanLyPhienDangNhap
import com.cineticket.app.dulieu.kho.KhoDatVeVaGiaoDich
import com.cineticket.app.dulieu.kho.KhoPhimVaSuatChieu
import com.cineticket.app.ui.thanhphan.VeMaQrView
import com.cineticket.app.ui.thanhphan.ThanhPhanGiaoDien
import com.cineticket.app.ui.manhinh.ve.ManHinhChiTietVe
import com.cineticket.app.ui.theme.BangMauUngDung
import com.cineticket.app.tienich.TienIchDinhDang
import com.cineticket.app.tienich.ThongBaoHeThongAndroid
import com.cineticket.app.tienich.TienIchHeThong

/**
 * Activity độc lập thứ 2 của ứng dụng (Multi-Activity + explicit `Intent`),
 * nhận `bookingId` qua `Intent.putExtra`, đọc trực tiếp từ SQLite, vẽ mã QR 2D bằng `QrCodeView`
 * và trả kết quả (`CHECKED_IN` / `CANCELLED`) về `MainActivity` qua `setResult(...)`.
 */
class ChiTietVeActivity : AppCompatActivity() {

    private lateinit var database: CoSoDuLieuCineTicket
    private lateinit var bookingRepository: KhoDatVeVaGiaoDich
    private lateinit var sessionManager: QuanLyPhienDangNhap
    private lateinit var ui: ThanhPhanGiaoDien

    private lateinit var rootLayout: LinearLayout
    private lateinit var topBarTitle: TextView
    private lateinit var backButton: ImageView
    private lateinit var contentContainer: LinearLayout

    private var bookingId: Long = 0L
    private var mode: ManHinhChiTietVe.TicketMode = ManHinhChiTietVe.TicketMode.SINGLE
    private var userName: String = "Minh Anh"
    private var partnerName: String = "Đức Thắng"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chi_tiet_ve)

        sessionManager = QuanLyPhienDangNhap(this)
        BangMauUngDung.applyMode(sessionManager.isDarkTheme)

        database = CoSoDuLieuCineTicket(this)
        val movieRepository = KhoPhimVaSuatChieu(database)
        bookingRepository = KhoDatVeVaGiaoDich(database, movieRepository)
        ui = ThanhPhanGiaoDien(this)

        bookingId = intent.getLongExtra(EXTRA_BOOKING_ID, sessionManager.lastBookingId)
        val modeName = intent.getStringExtra(EXTRA_TICKET_MODE) ?: ManHinhChiTietVe.TicketMode.SINGLE.name
        mode = runCatching { ManHinhChiTietVe.TicketMode.valueOf(modeName) }
            .getOrDefault(ManHinhChiTietVe.TicketMode.SINGLE)
        userName = intent.getStringExtra(EXTRA_USER_NAME) ?: sessionManager.userName ?: "Minh Anh"
        partnerName = intent.getStringExtra(EXTRA_PARTNER_NAME) ?: "Đức Thắng"

        rootLayout = findViewById(R.id.ticketDetailRoot)
        topBarTitle = findViewById(R.id.tvTicketTopTitle)
        backButton = findViewById(R.id.btnTicketBack)
        contentContainer = findViewById(R.id.ticketDetailContent)

        ViewCompat.setOnApplyWindowInsetsListener(rootLayout) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        ViewCompat.requestApplyInsets(rootLayout)

        backButton.setOnClickListener { finish() }
        topBarTitle.setOnClickListener { finish() }
        renderTicket()
    }

    private fun renderTicket() {
        rootLayout.setBackgroundColor(BangMauUngDung.Background)
        topBarTitle.setTextColor(BangMauUngDung.TextPrimary)
        backButton.setColorFilter(BangMauUngDung.TextPrimary)
        backButton.background = ui.roundedBackground(BangMauUngDung.ElevatedSurface, 12)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.isAppearanceLightStatusBars = !BangMauUngDung.isDarkMode
        controller.isAppearanceLightNavigationBars = !BangMauUngDung.isDarkMode
        contentContainer.removeAllViews()

        val booking = bookingRepository.getBookingById(bookingId)
        val isDuoTicket = mode != ManHinhChiTietVe.TicketMode.SINGLE
        val memberName = if (mode == ManHinhChiTietVe.TicketMode.DUO_MEMBER_B) partnerName else userName

        topBarTitle.text = if (isDuoTicket) "Vé CineDuo · $memberName" else "Chi tiết vé điện tử"

        if (booking == null) {
            ui.addScreenHeader(contentContainer, "Không tìm thấy vé", "Đơn vé không tồn tại trong cơ sở dữ liệu.")
            ui.addButton(contentContainer, "Quay lại") { finish() }
            return
        }

        val seatLabel = when (mode) {
            ManHinhChiTietVe.TicketMode.DUO_MEMBER_B ->
                booking.seats.getOrNull(1) ?: booking.seats.lastOrNull().orEmpty()
            ManHinhChiTietVe.TicketMode.DUO_MEMBER_A ->
                booking.seats.firstOrNull().orEmpty()
            ManHinhChiTietVe.TicketMode.SINGLE ->
                booking.seats.joinToString(", ")
        }

        ui.addScreenHeader(
            contentContainer,
            heading = if (isDuoTicket) "Vé CineDuo • $memberName" else "Chi tiết vé",
            caption = "Mở bằng TicketDetailActivity (Intent) • Mã QR đồ họa Canvas"
        )

        ui.addCard(contentContainer) { card ->
            ui.addViewWithMargin(card, ui.textView("CineTicket", 23f, BangMauUngDung.GoldHighlight, bold = true), 10)
            ui.addViewWithMargin(card, ui.textView(booking.movieTitle, 20f, BangMauUngDung.TextPrimary, bold = true), 14)

            val qrHolder = ui.linearLayout().apply {
                gravity = Gravity.CENTER
                setPadding(0, ui.dp(6), 0, ui.dp(10))
            }
            qrHolder.addView(VeMaQrView(this, "${booking.bookingCode}|$seatLabel", sizeDp = 192))
            ui.addViewWithMargin(card, qrHolder, 6)

            ui.addViewWithMargin(
                card,
                ui.textView("Mã QR duy nhất cho ${booking.bookingCode} • Chỉ dùng minh họa", 11f, BangMauUngDung.TextSecondary).apply {
                    gravity = Gravity.CENTER
                },
                18
            )
            ui.addInfoRow(card, "Ngày giờ", "${booking.showDate} • ${booking.startTime}")
            ui.addInfoRow(card, "Rạp", booking.cinemaName)
            ui.addInfoRow(card, "Phòng", booking.roomName)
            ui.addInfoRow(card, "Ghế", seatLabel)
            ui.addInfoRow(card, "Mã vé", booking.bookingCode)
            ui.addInfoRow(card, "Thanh toán", booking.paymentMethod)
            ui.addInfoRow(card, "Tổng đơn", TienIchDinhDang.formatCurrency(booking.totalAmount))
            ui.addInfoRow(card, "Trạng thái", booking.status)
        }

        if (isDuoTicket) {
            val switchText = if (mode == ManHinhChiTietVe.TicketMode.DUO_MEMBER_A) {
                "Xem vé $partnerName"
            } else {
                "Xem vé $userName"
            }
            ui.addButton(contentContainer, switchText) {
                mode = if (mode == ManHinhChiTietVe.TicketMode.DUO_MEMBER_A) {
                    ManHinhChiTietVe.TicketMode.DUO_MEMBER_B
                } else {
                    ManHinhChiTietVe.TicketMode.DUO_MEMBER_A
                }
                renderTicket()
            }
        }

        ui.addButton(contentContainer, if (booking.checkedIn) "✓ Đã check-in" else "Check-in đã xem") {
            bookingRepository.checkInBooking(booking.id)
            sessionManager.isTicketCheckedIn = true
            setResult(Activity.RESULT_OK, Intent().putExtra(EXTRA_RESULT_ACTION, ACTION_CHECKED_IN))
            finish()
        }

        ui.addButton(contentContainer, "Chia sẻ thông tin vé", primary = false) {
            TienIchHeThong.shareText(
                this,
                "CineTicket DEMO • ${booking.movieTitle} • ${booking.showDate} ${booking.startTime} • Ghế $seatLabel • Mã ${booking.bookingCode}"
            )
        }

        if (booking.status != "CANCELLED") {
            ui.addButton(contentContainer, "Hủy vé demo", primary = false) {
                ui.showConfirmDialog(
                    title = "Hủy vé",
                    message = "Hủy vé và mở lại ghế $seatLabel trong SQLite?",
                    confirmText = "Xác nhận hủy"
                ) {
                    bookingRepository.cancelBooking(booking.id)
                    sessionManager.hasTicket = false
                    ThongBaoHeThongAndroid.sendBookingNotification(
                        context = this,
                        title = "Đã hủy vé • ${booking.bookingCode}",
                        message = "Ghế $seatLabel của phim ${booking.movieTitle} đã được mở lại."
                    )
                    setResult(Activity.RESULT_OK, Intent().putExtra(EXTRA_RESULT_ACTION, ACTION_CANCELLED))
                    finish()
                }
            }
        }
    }

    override fun onDestroy() {
        database.close()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_BOOKING_ID = "extra_booking_id"
        const val EXTRA_TICKET_MODE = "extra_ticket_mode"
        const val EXTRA_USER_NAME = "extra_user_name"
        const val EXTRA_PARTNER_NAME = "extra_partner_name"
        const val EXTRA_RESULT_ACTION = "extra_result_action"
        const val ACTION_CHECKED_IN = "CHECKED_IN"
        const val ACTION_CANCELLED = "CANCELLED"

        fun createIntent(
            context: Context,
            bookingId: Long,
            mode: ManHinhChiTietVe.TicketMode,
            userName: String,
            partnerName: String
        ): Intent = Intent(context, ChiTietVeActivity::class.java).apply {
            putExtra(EXTRA_BOOKING_ID, bookingId)
            putExtra(EXTRA_TICKET_MODE, mode.name)
            putExtra(EXTRA_USER_NAME, userName)
            putExtra(EXTRA_PARTNER_NAME, partnerName)
        }
    }
}
