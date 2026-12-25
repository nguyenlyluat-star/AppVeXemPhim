package com.cineticket.app.model

/** Dữ liệu thống kê doanh thu và tổng quan hệ thống dành cho màn hình Admin. */
data class DoanhThuTheoPhim(
    val movieTitle: String,
    val bookingCount: Int,
    val revenue: Int
)

data class ThongKeQuanTri(
    val totalUsers: Int,
    val totalMovies: Int,
    val totalActiveBookings: Int,
    val totalRevenue: Int,
    val revenueByMovie: List<DoanhThuTheoPhim>
)
