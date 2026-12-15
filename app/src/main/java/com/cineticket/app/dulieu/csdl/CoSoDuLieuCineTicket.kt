package com.cineticket.app.dulieu.csdl

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Lớp quản lý kết nối SQLite cục bộ cho ứng dụng CineTicket.
 * Hỗ trợ nâng cấp lược đồ an toàn từ v1 -> v2 qua `DatabaseSchema.migrateV1ToV2`.
 */
class CoSoDuLieuCineTicket(context: Context) :
    SQLiteOpenHelper(context, CauTrucBangSQLite.DATABASE_NAME, null, CauTrucBangSQLite.DATABASE_VERSION) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        CauTrucBangSQLite.createAllTables(db)
        DuLieuMauKhoiTao.seed(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            CauTrucBangSQLite.migrateV1ToV2(db)
        }
    }
}
