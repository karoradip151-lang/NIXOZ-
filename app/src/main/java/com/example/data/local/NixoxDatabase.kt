package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        ContactEntity::class,
        MessageEntity::class,
        StoryEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class NixoxDatabase : RoomDatabase() {

    abstract fun nixoxDao(): NixoxDao

    companion object {
        @Volatile
        private var INSTANCE: NixoxDatabase? = null

        fun getDatabase(context: Context): NixoxDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NixoxDatabase::class.java,
                    "nixox_chat_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
