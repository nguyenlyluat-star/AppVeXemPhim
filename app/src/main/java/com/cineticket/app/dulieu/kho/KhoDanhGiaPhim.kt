package com.cineticket.app.dulieu.kho

import android.content.ContentValues
import com.cineticket.app.dulieu.csdl.CoSoDuLieuCineTicket
import com.cineticket.app.dulieu.csdl.CauTrucBangSQLite.Tables
import com.cineticket.app.model.DanhGiaPhim
import kotlin.math.round

/** Repository quản lý đánh giá & bình luận phim (bảng `movie_reviews`) và tự động cập nhật điểm phim. */
class KhoDanhGiaPhim(private val dbHelper: CoSoDuLieuCineTicket) {

    fun getReviewsForMovie(movieId: String): List<DanhGiaPhim> = dbHelper.readableDatabase.rawQuery(
        """SELECT id, movie_id, user_id, author_name, rating, comment, created_at
           FROM ${Tables.MOVIE_REVIEWS}
           WHERE movie_id = ?
           ORDER BY created_at DESC""",
        arrayOf(movieId)
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) {
                add(
                    DanhGiaPhim(
                        id = cursor.getLong(0),
                        movieId = cursor.getString(1),
                        userId = cursor.getLong(2),
                        authorName = cursor.getString(3),
                        rating = cursor.getInt(4),
                        comment = cursor.getString(5),
                        createdAt = cursor.getLong(6)
                    )
                )
            }
        }
    }

    /** Thêm bình luận mới và tự động tính lại điểm thang 10 của phim trong cùng 1 Transaction. */
    fun addReview(movieId: String, userId: Long, authorName: String, stars: Int, comment: String) {
        val clampedStars = stars.coerceIn(1, 5)
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            db.insertOrThrow(
                Tables.MOVIE_REVIEWS,
                null,
                ContentValues().apply {
                    put("movie_id", movieId)
                    put("user_id", userId)
                    put("author_name", authorName)
                    put("rating", clampedStars)
                    put("comment", comment.trim())
                    put("created_at", System.currentTimeMillis())
                }
            )
            // Quy đổi trung bình sao (1..5) sang thang điểm 10 (làm tròn 1 chữ số thập phân)
            val avgStars = db.rawQuery(
                "SELECT AVG(rating) FROM ${Tables.MOVIE_REVIEWS} WHERE movie_id = ?",
                arrayOf(movieId)
            ).use { cursor -> if (cursor.moveToFirst()) cursor.getDouble(0) else 4.0 }

            val ratingOutOf10 = round(avgStars * 2.0 * 10.0) / 10.0
            db.update(
                Tables.MOVIES,
                ContentValues().apply { put("rating", ratingOutOf10) },
                "id = ?",
                arrayOf(movieId)
            )
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }
}
