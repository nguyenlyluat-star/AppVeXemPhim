package com.cineticket.app.dulieu.kho

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import com.cineticket.app.dulieu.csdl.CoSoDuLieuCineTicket
import com.cineticket.app.dulieu.csdl.CauTrucBangSQLite.Tables
import com.cineticket.app.model.LoiMoiKetNoi
import com.cineticket.app.model.CaiDatRiengTu

/**
 * Repository quản lý dữ liệu tính năng cộng đồng CineConnect:
 * phòng xem chung CineDuo, sở thích phim, danh sách yêu thích, lượt vuốt phim,
 * lời mời CineMatch và cài đặt quyền riêng tư.
 */
class KhoCongDongCineConnect(private val dbHelper: CoSoDuLieuCineTicket) {

    fun ensureDuoRoom(ownerUserId: Long, roomCode: String = "DUO-2048"): Long {
        val db = dbHelper.writableDatabase
        val existingId = db.rawQuery(
            "SELECT id FROM ${Tables.DUO_ROOMS} WHERE room_code = ?",
            arrayOf(roomCode)
        ).use { cursor ->
            if (cursor.moveToFirst()) cursor.getLong(0) else -1L
        }
        if (existingId > 0) return existingId

        return db.insertOrThrow(
            Tables.DUO_ROOMS,
            null,
            ContentValues().apply {
                put("room_code", roomCode)
                put("owner_id", ownerUserId)
                put("status", "WAITING")
                put("created_at", System.currentTimeMillis())
            }
        )
    }

    fun joinDuoRoom(roomCode: String, ownerUserId: Long, guestName: String = "Đức Thắng") {
        val db = dbHelper.writableDatabase
        val roomId = ensureDuoRoom(ownerUserId, roomCode)
        db.insertWithOnConflict(
            Tables.DUO_MEMBERS,
            null,
            ContentValues().apply {
                put("room_id", roomId)
                putNull("user_id")
                put("display_name", guestName)
                put("role", "GUEST")
                put("status", "JOINED")
            },
            SQLiteDatabase.CONFLICT_IGNORE
        )
        db.update(
            Tables.DUO_ROOMS,
            ContentValues().apply { put("status", "READY") },
            "id = ?",
            arrayOf(roomId.toString())
        )
    }

    fun getUserInterests(userId: Long): Set<String> = dbHelper.readableDatabase.rawQuery(
        "SELECT genre FROM ${Tables.USER_INTERESTS} WHERE user_id = ? ORDER BY genre",
        arrayOf(userId.toString())
    ).use { cursor ->
        buildSet {
            while (cursor.moveToNext()) add(cursor.getString(0))
        }
    }

    fun saveInterests(userId: Long, genres: Set<String>) {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            db.delete(Tables.USER_INTERESTS, "user_id = ?", arrayOf(userId.toString()))
            genres.forEach { genre ->
                db.insert(
                    Tables.USER_INTERESTS,
                    null,
                    ContentValues().apply {
                        put("user_id", userId)
                        put("genre", genre)
                    }
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun getFavoriteMovieIds(userId: Long): Set<String> = dbHelper.readableDatabase.rawQuery(
        "SELECT movie_id FROM ${Tables.MOVIE_FAVORITES} WHERE user_id = ?",
        arrayOf(userId.toString())
    ).use { cursor ->
        buildSet {
            while (cursor.moveToNext()) add(cursor.getString(0))
        }
    }

    fun saveFavorite(userId: Long, movieId: String, isFavorite: Boolean) {
        if (isFavorite) {
            dbHelper.writableDatabase.insertWithOnConflict(
                Tables.MOVIE_FAVORITES,
                null,
                ContentValues().apply {
                    put("user_id", userId)
                    put("movie_id", movieId)
                },
                SQLiteDatabase.CONFLICT_IGNORE
            )
        } else {
            dbHelper.writableDatabase.delete(
                Tables.MOVIE_FAVORITES,
                "user_id = ? AND movie_id = ?",
                arrayOf(userId.toString(), movieId)
            )
        }
    }

    fun getMovieSwipeCount(userId: Long): Int = dbHelper.readableDatabase.rawQuery(
        "SELECT COUNT(*) FROM ${Tables.MOVIE_SWIPES} WHERE user_id = ?",
        arrayOf(userId.toString())
    ).use { cursor ->
        if (cursor.moveToFirst()) cursor.getInt(0) else 0
    }

    fun saveMovieSwipe(userId: Long, movieId: String, liked: Boolean) {
        dbHelper.writableDatabase.insert(
            Tables.MOVIE_SWIPES,
            null,
            ContentValues().apply {
                put("user_id", userId)
                put("movie_id", movieId)
                put("liked", if (liked) 1 else 0)
                put("created_at", System.currentTimeMillis())
            }
        )
    }

    fun clearMovieSwipes(userId: Long) {
        dbHelper.writableDatabase.delete(
            Tables.MOVIE_SWIPES,
            "user_id = ?",
            arrayOf(userId.toString())
        )
    }

    fun getPrivacySettings(userId: Long): CaiDatRiengTu = dbHelper.readableDatabase.rawQuery(
        "SELECT discovery_enabled, public_profile FROM ${Tables.PRIVACY_SETTINGS} WHERE user_id = ?",
        arrayOf(userId.toString())
    ).use { cursor ->
        if (cursor.moveToFirst()) {
            CaiDatRiengTu(
                discoveryEnabled = cursor.getInt(0) == 1,
                publicProfile = cursor.getInt(1) == 1
            )
        } else {
            CaiDatRiengTu()
        }
    }

    fun savePrivacySettings(userId: Long, discoveryEnabled: Boolean, publicProfile: Boolean) {
        dbHelper.writableDatabase.insertWithOnConflict(
            Tables.PRIVACY_SETTINGS,
            null,
            ContentValues().apply {
                put("user_id", userId)
                put("discovery_enabled", if (discoveryEnabled) 1 else 0)
                put("public_profile", if (publicProfile) 1 else 0)
                put("age_safe", 1)
                put("updated_at", System.currentTimeMillis())
            },
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun getMatchInvites(userId: Long): List<LoiMoiKetNoi> = dbHelper.readableDatabase.rawQuery(
        """SELECT profile_name, compatibility, status
           FROM ${Tables.CINE_MATCH_INVITES}
           WHERE owner_user_id = ?
           ORDER BY created_at DESC""",
        arrayOf(userId.toString())
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) {
                add(LoiMoiKetNoi(cursor.getString(0), cursor.getInt(1), cursor.getString(2)))
            }
        }
    }

    fun updateMatchInvite(userId: Long, profileName: String, accepted: Boolean) {
        dbHelper.writableDatabase.update(
            Tables.CINE_MATCH_INVITES,
            ContentValues().apply {
                put("status", if (accepted) LoiMoiKetNoi.STATUS_ACCEPTED else LoiMoiKetNoi.STATUS_DECLINED)
            },
            "owner_user_id = ? AND profile_name = ?",
            arrayOf(userId.toString(), profileName)
        )
    }
}
