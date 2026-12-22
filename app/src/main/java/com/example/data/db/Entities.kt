package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String, // "USER" or "RADHA"
    val text: String,
    val modeId: String,
    val languageId: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false
)

@Entity(tableName = "custom_commands")
data class CustomCommandEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val triggerPhrase: String,
    val responseTemplate: String,
    val modeId: String,
    val actionType: String, // "speak", "ask_ai", "switch_mode"
    val isEnabled: Boolean = true,
    val useCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
