package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PlayerProfileEntity::class,
        LevelProgressEntity::class,
        AchievementEntity::class,
        ShopItemEntity::class,
        DailyChallengeRecordEntity::class,
        ScoreRecordEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class BrainBattleDatabase : RoomDatabase() {
    abstract fun dao(): BrainBattleDao

    companion object {
        @Volatile
        private var INSTANCE: BrainBattleDatabase? = null

        fun getInstance(context: Context): BrainBattleDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BrainBattleDatabase::class.java,
                    "brain_battle_db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
