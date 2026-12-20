package com.jarvisx.app.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class ChatMsg(val role: String, val text: String)

class ChatDb(ctx: Context) : SQLiteOpenHelper(ctx, "jarvis.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE messages(id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "role TEXT NOT NULL, text TEXT NOT NULL, ts INTEGER NOT NULL)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}

    fun add(role: String, text: String) {
        val cv = ContentValues().apply {
            put("role", role); put("text", text); put("ts", System.currentTimeMillis())
        }
        writableDatabase.insert("messages", null, cv)
    }

    fun all(limit: Int = 200): List<ChatMsg> {
        val out = ArrayList<ChatMsg>()
        readableDatabase.rawQuery(
            "SELECT role, text FROM (SELECT * FROM messages ORDER BY id DESC LIMIT ?) ORDER BY id ASC",
            arrayOf(limit.toString())
        ).use { c ->
            while (c.moveToNext()) out.add(ChatMsg(c.getString(0), c.getString(1)))
        }
        return out
    }

    fun clear() {
        writableDatabase.delete("messages", null, null)
    }
}
