package com.cineticket.app.dulieu.csdl

import android.database.sqlite.SQLiteDatabase
import com.cineticket.app.model.ThongTinGhe

/**
 * Định nghĩa toàn bộ cấu trúc 20 bảng và chỉ mục (Index) của cơ sở dữ liệu SQLite CineTicket (v2).
 * Hỗ trợ nâng cấp mượt mà từ phiên bản v1 sang v2 qua `migrateV1ToV2`.
 */
object CauTrucBangSQLite {
    const val DATABASE_NAME = "cineticket_local.db"
    const val DATABASE_VERSION = 2

    object Tables {
        const val USERS = "users"
        const val MOVIES = "movies"
        const val CINEMAS = "cinemas"
        const val SHOWTIMES = "showtimes"
        const val SEATS = "seats"
        const val COMBOS = "combos"
        const val PROMOTIONS = "promotions"
        const val BOOKINGS = "bookings"
        const val BOOKING_SEATS = "booking_seats"
        const val BOOKING_COMBOS = "booking_combos"
        const val TRANSACTIONS = "transactions"
        const val NOTIFICATIONS = "notifications"
        const val DUO_ROOMS = "duo_rooms"
        const val DUO_MEMBERS = "duo_members"
        const val USER_INTERESTS = "user_interests"
        const val MOVIE_FAVORITES = "movie_favorites"
        const val MOVIE_SWIPES = "movie_swipes"
        const val CINE_MATCH_INVITES = "cine_match_invites"
        const val PRIVACY_SETTINGS = "privacy_settings"
        const val MOVIE_REVIEWS = "movie_reviews"
    }

    fun createAllTables(db: SQLiteDatabase) {
        // 1. Nhóm Tài khoản & Phim / Rạp / Suất chiếu / Ghế
        db.execSQL(
            """CREATE TABLE ${Tables.USERS} (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                full_name TEXT NOT NULL,
                email TEXT NOT NULL COLLATE NOCASE UNIQUE,
                phone TEXT,
                password_hash TEXT NOT NULL,
                role TEXT NOT NULL DEFAULT 'USER',
                created_at INTEGER NOT NULL
            )"""
        )
        db.execSQL(
            """CREATE TABLE ${Tables.MOVIES} (
                id TEXT PRIMARY KEY,
                title TEXT NOT NULL UNIQUE,
                genre TEXT NOT NULL,
                duration_minutes INTEGER NOT NULL,
                age_rating TEXT NOT NULL,
                rating REAL NOT NULL DEFAULT 0,
                poster_key TEXT NOT NULL,
                description TEXT NOT NULL,
                status TEXT NOT NULL DEFAULT 'NOW_SHOWING'
            )"""
        )
        db.execSQL(
            """CREATE TABLE ${Tables.CINEMAS} (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL UNIQUE,
                address TEXT NOT NULL
            )"""
        )
        db.execSQL(
            """CREATE TABLE ${Tables.SHOWTIMES} (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                movie_id TEXT NOT NULL,
                cinema_id TEXT NOT NULL,
                room_name TEXT NOT NULL,
                show_date TEXT NOT NULL,
                start_time TEXT NOT NULL,
                format TEXT NOT NULL,
                ticket_price INTEGER NOT NULL,
                FOREIGN KEY(movie_id) REFERENCES ${Tables.MOVIES}(id) ON DELETE CASCADE,
                FOREIGN KEY(cinema_id) REFERENCES ${Tables.CINEMAS}(id),
                UNIQUE(movie_id, cinema_id, show_date, start_time)
            )"""
        )
        db.execSQL(
            """CREATE TABLE ${Tables.SEATS} (
                showtime_id INTEGER NOT NULL,
                seat_code TEXT NOT NULL,
                seat_type TEXT NOT NULL,
                status TEXT NOT NULL DEFAULT 'AVAILABLE',
                price INTEGER NOT NULL,
                PRIMARY KEY(showtime_id, seat_code),
                FOREIGN KEY(showtime_id) REFERENCES ${Tables.SHOWTIMES}(id) ON DELETE CASCADE
            )"""
        )
        db.execSQL("CREATE INDEX idx_showtimes_movie_date ON ${Tables.SHOWTIMES}(movie_id, show_date)")
        db.execSQL("CREATE INDEX idx_seats_status ON ${Tables.SEATS}(showtime_id, status)")

        // 2. Nhóm Combo, Khuyến mãi, Đơn đặt vé & Giao dịch
        db.execSQL(
            """CREATE TABLE ${Tables.COMBOS} (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL UNIQUE,
                description TEXT NOT NULL,
                price INTEGER NOT NULL,
                active INTEGER NOT NULL DEFAULT 1
            )"""
        )
        db.execSQL(
            """CREATE TABLE ${Tables.PROMOTIONS} (
                code TEXT PRIMARY KEY COLLATE NOCASE,
                title TEXT NOT NULL,
                discount_amount INTEGER NOT NULL,
                min_order INTEGER NOT NULL DEFAULT 0,
                expiry_date TEXT NOT NULL,
                active INTEGER NOT NULL DEFAULT 1
            )"""
        )
        db.execSQL(
            """CREATE TABLE ${Tables.BOOKINGS} (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                booking_code TEXT NOT NULL UNIQUE,
                user_id INTEGER NOT NULL,
                showtime_id INTEGER NOT NULL,
                status TEXT NOT NULL,
                subtotal INTEGER NOT NULL,
                discount_amount INTEGER NOT NULL DEFAULT 0,
                promo_code TEXT,
                total_amount INTEGER NOT NULL,
                payment_method TEXT NOT NULL,
                is_duo INTEGER NOT NULL DEFAULT 0,
                checked_in INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL,
                FOREIGN KEY(user_id) REFERENCES ${Tables.USERS}(id),
                FOREIGN KEY(showtime_id) REFERENCES ${Tables.SHOWTIMES}(id),
                FOREIGN KEY(promo_code) REFERENCES ${Tables.PROMOTIONS}(code)
            )"""
        )
        db.execSQL(
            """CREATE TABLE ${Tables.BOOKING_SEATS} (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                booking_id INTEGER NOT NULL,
                seat_code TEXT NOT NULL,
                ticket_price INTEGER NOT NULL,
                FOREIGN KEY(booking_id) REFERENCES ${Tables.BOOKINGS}(id) ON DELETE CASCADE,
                UNIQUE(booking_id, seat_code)
            )"""
        )
        db.execSQL(
            """CREATE TABLE ${Tables.BOOKING_COMBOS} (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                booking_id INTEGER NOT NULL,
                combo_id INTEGER NOT NULL,
                quantity INTEGER NOT NULL,
                unit_price INTEGER NOT NULL,
                FOREIGN KEY(booking_id) REFERENCES ${Tables.BOOKINGS}(id) ON DELETE CASCADE,
                FOREIGN KEY(combo_id) REFERENCES ${Tables.COMBOS}(id)
            )"""
        )
        db.execSQL(
            """CREATE TABLE ${Tables.TRANSACTIONS} (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                booking_id INTEGER NOT NULL UNIQUE,
                amount INTEGER NOT NULL,
                payment_method TEXT NOT NULL,
                status TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                FOREIGN KEY(booking_id) REFERENCES ${Tables.BOOKINGS}(id) ON DELETE CASCADE
            )"""
        )
        db.execSQL(
            """CREATE TABLE ${Tables.NOTIFICATIONS} (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                title TEXT NOT NULL,
                message TEXT NOT NULL,
                category TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                is_read INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY(user_id) REFERENCES ${Tables.USERS}(id) ON DELETE CASCADE
            )"""
        )

        // 3. Nhóm Tính năng xã hội: CineConnect, CineDuo & CineMatch
        db.execSQL(
            """CREATE TABLE ${Tables.DUO_ROOMS} (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                room_code TEXT NOT NULL UNIQUE,
                owner_id INTEGER NOT NULL,
                status TEXT NOT NULL DEFAULT 'WAITING',
                created_at INTEGER NOT NULL,
                FOREIGN KEY(owner_id) REFERENCES ${Tables.USERS}(id)
            )"""
        )
        db.execSQL(
            """CREATE TABLE ${Tables.DUO_MEMBERS} (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                room_id INTEGER NOT NULL,
                user_id INTEGER,
                display_name TEXT NOT NULL,
                role TEXT NOT NULL,
                status TEXT NOT NULL,
                FOREIGN KEY(room_id) REFERENCES ${Tables.DUO_ROOMS}(id) ON DELETE CASCADE,
                FOREIGN KEY(user_id) REFERENCES ${Tables.USERS}(id),
                UNIQUE(room_id, display_name)
            )"""
        )
        db.execSQL(
            """CREATE TABLE ${Tables.USER_INTERESTS} (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                genre TEXT NOT NULL,
                FOREIGN KEY(user_id) REFERENCES ${Tables.USERS}(id) ON DELETE CASCADE,
                UNIQUE(user_id, genre)
            )"""
        )
        db.execSQL(
            """CREATE TABLE ${Tables.MOVIE_FAVORITES} (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                movie_id TEXT NOT NULL,
                FOREIGN KEY(user_id) REFERENCES ${Tables.USERS}(id) ON DELETE CASCADE,
                FOREIGN KEY(movie_id) REFERENCES ${Tables.MOVIES}(id) ON DELETE CASCADE,
                UNIQUE(user_id, movie_id)
            )"""
        )
        db.execSQL(
            """CREATE TABLE ${Tables.MOVIE_SWIPES} (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                movie_id TEXT NOT NULL,
                liked INTEGER NOT NULL,
                created_at INTEGER NOT NULL,
                FOREIGN KEY(user_id) REFERENCES ${Tables.USERS}(id) ON DELETE CASCADE,
                FOREIGN KEY(movie_id) REFERENCES ${Tables.MOVIES}(id) ON DELETE CASCADE
            )"""
        )
        db.execSQL(
            """CREATE TABLE ${Tables.CINE_MATCH_INVITES} (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                owner_user_id INTEGER NOT NULL,
                profile_name TEXT NOT NULL,
                compatibility INTEGER NOT NULL,
                direction TEXT NOT NULL,
                status TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                FOREIGN KEY(owner_user_id) REFERENCES ${Tables.USERS}(id) ON DELETE CASCADE
            )"""
        )
        db.execSQL(
            """CREATE TABLE ${Tables.PRIVACY_SETTINGS} (
                user_id INTEGER PRIMARY KEY,
                discovery_enabled INTEGER NOT NULL DEFAULT 0,
                public_profile INTEGER NOT NULL DEFAULT 1,
                age_safe INTEGER NOT NULL DEFAULT 1,
                updated_at INTEGER NOT NULL,
                FOREIGN KEY(user_id) REFERENCES ${Tables.USERS}(id) ON DELETE CASCADE
            )"""
        )

        // 4. Bảng Đánh giá & Bình luận phim (v2)
        createReviewsTable(db)
    }

    fun createReviewsTable(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE IF NOT EXISTS ${Tables.MOVIE_REVIEWS} (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                movie_id TEXT NOT NULL,
                user_id INTEGER NOT NULL,
                author_name TEXT NOT NULL,
                rating INTEGER NOT NULL,
                comment TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                FOREIGN KEY(movie_id) REFERENCES ${Tables.MOVIES}(id) ON DELETE CASCADE,
                FOREIGN KEY(user_id) REFERENCES ${Tables.USERS}(id) ON DELETE CASCADE
            )"""
        )
    }

    /** Migration an toàn từ v1 -> v2 mà không xóa dữ liệu người dùng hiện có. */
    fun migrateV1ToV2(db: SQLiteDatabase) {
        try {
            db.execSQL("ALTER TABLE ${Tables.USERS} ADD COLUMN role TEXT NOT NULL DEFAULT 'USER'")
        } catch (_: Exception) {
            // Cột đã tồn tại
        }
        createReviewsTable(db)
        db.execSQL("UPDATE ${Tables.SEATS} SET price = price + ${ThongTinGhe.VIP_SURCHARGE} WHERE seat_type = 'VIP'")
        DuLieuMauKhoiTao.seedAdminAndReviews(db, System.currentTimeMillis())
    }
}
