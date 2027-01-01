package com.msgs.ndev.app.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class BackupMessage(
    val address: String,
    val body: String,
    val timestampMs: Long,
    val isMe: Boolean,
    val isRead: Boolean,
)

@Serializable
data class BackupPayload(
    val version: Int = 1,
    val exportedAtMs: Long,
    val messages: List<BackupMessage>,
)

object BackupHelper {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    fun exportMessages(messages: List<MessageItem>, exportedAtMs: Long = System.currentTimeMillis()): String {
        val payload = BackupPayload(
            exportedAtMs = exportedAtMs,
            messages = messages.map {
                BackupMessage(
                    address = it.address,
                    body = it.body,
                    timestampMs = it.timestampMs,
                    isMe = it.isMe,
                    isRead = it.isRead,
                )
            },
        )
        return json.encodeToString(payload)
    }

    fun parseBackup(rawJson: String): BackupPayload? =
        runCatching { json.decodeFromString<BackupPayload>(rawJson) }.getOrNull()
}
