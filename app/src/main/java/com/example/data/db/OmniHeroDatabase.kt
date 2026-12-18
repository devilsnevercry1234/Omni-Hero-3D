package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PlayerProgressEntity::class,
        PlaylistEntity::class,
        AbilityLevelEntity::class,
        AlienKillEntity::class,
        MissionProgressEntity::class,
        AchievementClaimEntity::class,
        StatCounterEntity::class,
        UsedAlienEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class OmniHeroDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao

    companion object {
        @Volatile
        private var INSTANCE: OmniHeroDatabase? = null

        fun getInstance(context: Context): OmniHeroDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    OmniHeroDatabase::class.java,
                    "omni_hero_3d.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { INSTANCE = it }
            }
    }
}
