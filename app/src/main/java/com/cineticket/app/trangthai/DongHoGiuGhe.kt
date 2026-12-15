package com.cineticket.app.trangthai

import android.os.CountDownTimer
import android.widget.TextView
import java.lang.ref.WeakReference
import java.util.Locale

/**
 * Đồng hồ đếm ngược giữ ghế thực tế sử dụng `android.os.CountDownTimer` (mặc định 10 phút).
 * Cập nhật trực tiếp lên `TextView` mỗi giây ở cả màn Chọn ghế và Thanh toán.
 */
class DongHoGiuGhe {

    private var timer: CountDownTimer? = null
    private var remainingMs: Long = HOLD_DURATION_MS
    private var isRunning: Boolean = false
    private var boundViewRef: WeakReference<TextView>? = null
    private var onExpireCallback: (() -> Unit)? = null

    fun attachTextView(view: TextView) {
        boundViewRef = WeakReference(view)
        view.text = formattedRemaining()
    }

    fun startIfNeeded(onExpire: () -> Unit) {
        onExpireCallback = onExpire
        if (isRunning) return
        startCountdown(HOLD_DURATION_MS)
    }

    fun reset(onExpire: (() -> Unit)? = null) {
        if (onExpire != null) onExpireCallback = onExpire
        stop()
        startCountdown(HOLD_DURATION_MS)
    }

    fun stop() {
        timer?.cancel()
        timer = null
        isRunning = false
        remainingMs = HOLD_DURATION_MS
    }

    fun formattedRemaining(): String {
        val totalSeconds = (remainingMs / 1000L).coerceAtLeast(0L)
        val minutes = totalSeconds / 60L
        val seconds = totalSeconds % 60L
        return String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }

    private fun startCountdown(durationMs: Long) {
        remainingMs = durationMs
        isRunning = true
        timer = object : CountDownTimer(durationMs, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                remainingMs = millisUntilFinished
                boundViewRef?.get()?.text = formattedRemaining()
            }

            override fun onFinish() {
                remainingMs = 0L
                isRunning = false
                boundViewRef?.get()?.text = "00:00"
                onExpireCallback?.invoke()
            }
        }.start()
    }

    companion object {
        private const val HOLD_DURATION_MS = 10 * 60 * 1000L // 10 phút
    }
}
