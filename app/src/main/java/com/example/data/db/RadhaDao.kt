package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RadhaDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC, id ASC")
    fun observeMessages(): Flow<List<ChatMessageEntity>>

    @Query("SELECT COUNT(*) FROM chat_messages")
    suspend fun getMessageCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity): Long

    @Query("UPDATE chat_messages SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateMessageFavorite(id: Long, isFavorite: Boolean)

    @Query("DELETE FROM chat_messages")
    suspend fun clearAllMessages()

    @Query("SELECT * FROM custom_commands ORDER BY createdAt DESC, id DESC")
    fun observeCommands(): Flow<List<CustomCommandEntity>>

    @Query("SELECT * FROM custom_commands WHERE isEnabled = 1")
    suspend fun getEnabledCommands(): List<CustomCommandEntity>

    @Query("SELECT COUNT(*) FROM custom_commands")
    suspend fun getCommandCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommand(command: CustomCommandEntity): Long

    @Update
    suspend fun updateCommand(command: CustomCommandEntity)

    @Query("UPDATE custom_commands SET isEnabled = :isEnabled WHERE id = :id")
    suspend fun setCommandEnabled(id: Long, isEnabled: Boolean)

    @Query("UPDATE custom_commands SET useCount = useCount + 1 WHERE id = :id")
    suspend fun incrementCommandUse(id: Long)

    @Delete
    suspend fun deleteCommand(command: CustomCommandEntity)
}
