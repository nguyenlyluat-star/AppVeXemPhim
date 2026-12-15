package com.cineticket.app.model

/** Combo bắp nước bán kèm lưu trong bảng `combos`. */
data class ComboBapNuoc(
    val id: Long,
    val name: String,
    val description: String,
    val price: Int
)
