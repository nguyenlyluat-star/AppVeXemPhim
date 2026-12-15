package com.cineticket.app.dieuhuong

/**
 * Bộ điều phối điều hướng màn hình và ngăn xếp quay lại (BackStack),
 * cung cấp hướng chuyển trang (`isForward`) để phát đúng hiệu ứng Animation của Fragment.
 */
class BoDieuHuongManHinh(
    initialRoute: DuongDanManHinh,
    private val onRouteChanged: (isForward: Boolean) -> Unit
) {
    private val backStack = ArrayDeque<DuongDanManHinh>()

    var currentRoute: DuongDanManHinh = initialRoute
        private set

    fun navigate(target: DuongDanManHinh) {
        if (currentRoute != target) {
            backStack.addLast(currentRoute)
            currentRoute = target
        }
        onRouteChanged(true)
    }

    fun navigateAndClearHistory(target: DuongDanManHinh) {
        backStack.clear()
        currentRoute = target
        onRouteChanged(true)
    }

    fun goBack(isSignedIn: Boolean): Boolean {
        if (currentRoute == DuongDanManHinh.HOME || currentRoute == DuongDanManHinh.SPLASH) {
            return false
        }
        val previous = backStack.removeLastOrNull()
        if (previous != null) {
            currentRoute = previous
            onRouteChanged(false)
            return true
        }
        currentRoute = if (isSignedIn) DuongDanManHinh.HOME else DuongDanManHinh.SPLASH
        onRouteChanged(false)
        return true
    }
}
