package com.cineticket.app.ui.fragment

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import androidx.core.widget.NestedScrollView
import androidx.fragment.app.Fragment
import com.cineticket.app.R
import com.cineticket.app.dieuhuong.DuongDanManHinh
import com.cineticket.app.ui.theme.BangMauUngDung

/**
 * `Fragment` chuẩn Android làm khung hiển thị cho từng màn hình trong `MainActivity`.
 * Kết hợp với `FragmentManager` để hỗ trợ vòng đời Fragment và hiệu ứng chuyển trang mượt mà.
 */
class KhungManHinhFragment : Fragment(R.layout.fragment_khung_man_hinh) {

    interface HostCallback {
        fun renderRouteInto(route: DuongDanManHinh, container: LinearLayout)
    }

    private var contentContainer: LinearLayout? = null
    private var scrollView: NestedScrollView? = null

    private val route: DuongDanManHinh
        get() {
            val name = arguments?.getString(ARG_ROUTE_NAME) ?: DuongDanManHinh.HOME.name
            return runCatching { DuongDanManHinh.valueOf(name) }.getOrDefault(DuongDanManHinh.HOME)
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        scrollView = view.findViewById(R.id.screenScrollView)
        contentContainer = view.findViewById(R.id.screenContentContainer)
        refreshContent(scrollToTop = true)
    }

    /** Vẽ lại nội dung màn hình hiện tại tại chỗ (giữ nguyên vị trí cuộn khi chọn ghế/tab). */
    fun refreshContent(scrollToTop: Boolean = false) {
        val container = contentContainer ?: return
        scrollView?.setBackgroundColor(BangMauUngDung.Background)
        container.setBackgroundColor(BangMauUngDung.Background)
        container.removeAllViews()
        if (scrollToTop) scrollView?.scrollTo(0, 0)
        (activity as? HostCallback)?.renderRouteInto(route, container)
    }

    companion object {
        private const val ARG_ROUTE_NAME = "arg_route_name"

        fun newInstance(route: DuongDanManHinh): KhungManHinhFragment {
            return KhungManHinhFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_ROUTE_NAME, route.name)
                }
            }
        }
    }
}
