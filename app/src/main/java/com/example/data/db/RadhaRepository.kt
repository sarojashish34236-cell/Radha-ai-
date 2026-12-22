package com.example.data.db

import kotlinx.coroutines.flow.Flow

class RadhaRepository(private val dao: RadhaDao) {
    val messages: Flow<List<ChatMessageEntity>> = dao.observeMessages()
    val commands: Flow<List<CustomCommandEntity>> = dao.observeCommands()

    suspend fun ensureSeeded() {
        RadhaDatabase.seedDefaultsIfEmpty(dao)
    }

    suspend fun saveMessage(message: ChatMessageEntity): Long = dao.insertMessage(message)

    suspend fun toggleFavorite(id: Long, currentValue: Boolean) =
        dao.updateMessageFavorite(id, !currentValue)

    suspend fun clearMessages() {
        dao.clearAllMessages()
    }

    suspend fun findMatchingCommand(spokenText: String): CustomCommandEntity? {
        val normalized = spokenText.trim().lowercase()
        if (normalized.isEmpty()) return null
        val enabled = dao.getEnabledCommands()
        return enabled.firstOrNull { cmd ->
            val trigger = cmd.triggerPhrase.trim().lowercase()
            trigger.isNotEmpty() && (normalized == trigger || normalized.contains(trigger))
        }
    }

    suspend fun saveCommand(command: CustomCommandEntity): Long = dao.insertCommand(command)

    suspend fun updateCommand(command: CustomCommandEntity) = dao.updateCommand(command)

    suspend fun setCommandEnabled(id: Long, enabled: Boolean) = dao.setCommandEnabled(id, enabled)

    suspend fun markCommandUsed(id: Long) = dao.incrementCommandUse(id)

    suspend fun deleteCommand(command: CustomCommandEntity) = dao.deleteCommand(command)
}
