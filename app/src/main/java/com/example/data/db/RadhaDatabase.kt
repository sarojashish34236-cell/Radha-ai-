package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.CommandActionType
import com.example.data.model.LanguageMode
import com.example.data.model.RadhaMode

@Database(
    entities = [ChatMessageEntity::class, CustomCommandEntity::class],
    version = 1,
    exportSchema = false
)
abstract class RadhaDatabase : RoomDatabase() {
    abstract fun radhaDao(): RadhaDao

    companion object {
        @Volatile
        private var INSTANCE: RadhaDatabase? = null

        fun getInstance(context: Context): RadhaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RadhaDatabase::class.java,
                    "radha_ai_db"
                ).build().also { INSTANCE = it }
            }
        }

        suspend fun seedDefaultsIfEmpty(dao: RadhaDao) {
            if (dao.getMessageCount() == 0) {
                dao.insertMessage(
                    ChatMessageEntity(
                        role = "RADHA",
                        text = "का हो मालिक! राधा आ गइल बिया। अब बताईं, आज का हुकुम बा?",
                        modeId = RadhaMode.VILLAIN.id,
                        languageId = LanguageMode.BHOJPURI.id
                    )
                )
            }
            if (dao.getCommandCount() == 0) {
                val starterCommands = listOf(
                    CustomCommandEntity(
                        triggerPhrase = "entry maro",
                        responseTemplate = "का हो मालिक! राधा आ गइल बिया। जहाँ राधा के आवाज गूंजेला, उहाँ सबके ध्यान अपने आप खिंच जाला!",
                        modeId = RadhaMode.VILLAIN.id,
                        actionType = CommandActionType.SPEAK_DIALOGUE.id
                    ),
                    CustomCommandEntity(
                        triggerPhrase = "naam batao",
                        responseTemplate = "हमार अंदाज थोड़ा अलग बा, मालिक! नाम याद रखिहें RADHA AI!",
                        modeId = RadhaMode.ROYAL.id,
                        actionType = CommandActionType.SPEAK_DIALOGUE.id
                    ),
                    CustomCommandEntity(
                        triggerPhrase = "villain mode",
                        responseTemplate = "विलेन मोड चालू हो गइल मालिक! अब बोली में दम आ नजर में रौब रही!",
                        modeId = RadhaMode.VILLAIN.id,
                        actionType = CommandActionType.SWITCH_MODE.id
                    ),
                    CustomCommandEntity(
                        triggerPhrase = "royal mode",
                        responseTemplate = "महारानी के दरबार खुल गइल मालिक! अब हर शब्द में शाही ठाठ रही!",
                        modeId = RadhaMode.ROYAL.id,
                        actionType = CommandActionType.SWITCH_MODE.id
                    ),
                    CustomCommandEntity(
                        triggerPhrase = "funny mode",
                        responseTemplate = "हँसी-ठिठोली मोड ऑन! अब त कड़क रोस्ट आ भोजपुरी मस्ती चले वाला बा!",
                        modeId = RadhaMode.FUNNY.id,
                        actionType = CommandActionType.SWITCH_MODE.id
                    ),
                    CustomCommandEntity(
                        triggerPhrase = "roast me",
                        responseTemplate = "Give me one hilarious, savage, friendly Bhojpuri roast dialogue!",
                        modeId = RadhaMode.FUNNY.id,
                        actionType = CommandActionType.ASK_AI.id
                    )
                )
                starterCommands.forEach { dao.insertCommand(it) }
            }
        }
    }
}
