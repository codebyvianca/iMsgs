package com.msgs.ndev.app.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class LocalCacheDb(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE messages (
                id TEXT PRIMARY KEY,
                address TEXT NOT NULL,
                normalized_address TEXT NOT NULL,
                body TEXT NOT NULL,
                timestamp_ms INTEGER NOT NULL,
                is_me INTEGER NOT NULL,
                is_read INTEGER NOT NULL,
                thread_id TEXT NOT NULL,
                status INTEGER NOT NULL,
                subscription_id INTEGER
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX idx_messages_norm_ts ON messages(normalized_address, timestamp_ms DESC)")
        db.execSQL(
            """
            CREATE TABLE contacts_cache (
                normalized_address TEXT PRIMARY KEY,
                display_name TEXT,
                photo_uri TEXT,
                updated_ms INTEGER NOT NULL
            )
            """.trimIndent(),
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            // v1 -> v2: preserve cached messages/contacts; provider is source of truth but cache keeps cold start fast.
            runCatching { db.execSQL("ALTER TABLE messages ADD COLUMN subscription_id INTEGER") }
            if (newVersion > 2) {
                db.execSQL("DROP TABLE IF EXISTS messages")
                db.execSQL("DROP TABLE IF EXISTS contacts_cache")
                onCreate(db)
            }
        } else {
            db.execSQL("DROP TABLE IF EXISTS messages")
            db.execSQL("DROP TABLE IF EXISTS contacts_cache")
            onCreate(db)
        }
    }

    fun loadMessages(): List<MessageItem> {
        val out = mutableListOf<MessageItem>()
        runCatching {
            readableDatabase.rawQuery(
                "SELECT id, address, body, timestamp_ms, is_me, is_read, thread_id, status, subscription_id FROM messages ORDER BY timestamp_ms DESC",
                null,
            ).use { c ->
                while (c.moveToNext()) {
                    out += MessageItem(
                        id = c.getString(0),
                        address = c.getString(1),
                        body = c.getString(2),
                        timestampMs = c.getLong(3),
                        isMe = c.getInt(4) == 1,
                        isRead = c.getInt(5) == 1,
                        threadId = c.getString(6),
                        status = c.getInt(7),
                        subscriptionId = if (c.isNull(8)) null else c.getInt(8),
                    )
                }
            }
        }
        return out
    }

    fun replaceMessages(messages: List<MessageItem>) {
        runCatching {
            val db = writableDatabase
            db.beginTransaction()
            try {
                db.delete("messages", null, null)
                val cv = ContentValues()
                for (m in messages) {
                    cv.clear()
                    cv.put("id", m.id)
                    cv.put("address", m.address)
                    cv.put("normalized_address", Parsers.normalizeAddress(m.address))
                    cv.put("body", m.body)
                    cv.put("timestamp_ms", m.timestampMs)
                    cv.put("is_me", if (m.isMe) 1 else 0)
                    cv.put("is_read", if (m.isRead) 1 else 0)
                    cv.put("thread_id", m.threadId)
                    cv.put("status", m.status)
                    if (m.subscriptionId != null) cv.put("subscription_id", m.subscriptionId) else cv.putNull("subscription_id")
                    db.insertWithOnConflict("messages", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
                }
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
        }
    }

    fun loadContactCache(maxAgeMs: Long = CONTACT_TTL_MS): Map<String, Pair<String?, String?>> {
        val out = mutableMapOf<String, Pair<String?, String?>>()
        val cutoff = System.currentTimeMillis() - maxAgeMs
        runCatching {
            readableDatabase.rawQuery(
                "SELECT normalized_address, display_name, photo_uri FROM contacts_cache WHERE updated_ms >= ?",
                arrayOf(cutoff.toString()),
            ).use { c ->
                while (c.moveToNext()) {
                    out[c.getString(0)] = c.getString(1) to c.getString(2)
                }
            }
        }
        return out
    }

    fun upsertContacts(entries: Map<String, Pair<String?, String?>>) {
        if (entries.isEmpty()) return
        val now = System.currentTimeMillis()
        runCatching {
            val db = writableDatabase
            db.beginTransaction()
            try {
                val cv = ContentValues()
                for ((norm, pair) in entries) {
                    cv.clear()
                    cv.put("normalized_address", norm)
                    cv.put("display_name", pair.first)
                    cv.put("photo_uri", pair.second)
                    cv.put("updated_ms", now)
                    db.insertWithOnConflict("contacts_cache", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
                }
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
        }
    }

    companion object {
        private const val DB_NAME = "imsgs_cache.db"
        private const val DB_VERSION = 2
        private const val CONTACT_TTL_MS = 24 * 60 * 60 * 1000L
    }
}
