package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_progress")
data class PlayerProgressEntity(
    @PrimaryKey val id: Int = 1,
    val coins: Int = 500,
    val xp: Int = 0,
    val activePlaylistId: Int = 1,
    val unlockedPlaylistCount: Int = 2,
    val soundEnabled: Boolean = true,
    val voiceEnabled: Boolean = true,
    val globalEnergyLevel: Int = 1,
    val globalRechargeLevel: Int = 1,
    val globalShockwaveLevel: Int = 1,
    val archiveMaskBase64: String = "",
    val touchScale: Float = 1.0f
)

@Entity(tableName = "playlist_slots")
data class PlaylistEntity(
    @PrimaryKey val playlistId: Int,
    val name: String,
    val alienIdsCsv: String
)

@Entity(tableName = "ability_levels")
data class AbilityLevelEntity(
    @PrimaryKey val compositeKey: String, // "${alienId}_${slot}"
    val level: Int
)

@Entity(tableName = "alien_kills")
data class AlienKillEntity(
    @PrimaryKey val alienId: String,
    val kills: Int
)

@Entity(tableName = "mission_progress")
data class MissionProgressEntity(
    @PrimaryKey val missionId: String,
    val stars: Int
)

@Entity(tableName = "achievement_claims")
data class AchievementClaimEntity(
    @PrimaryKey val achievementId: String,
    val claimedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "stat_counters")
data class StatCounterEntity(
    @PrimaryKey val statKey: String,
    val value: Int
)

@Entity(tableName = "used_aliens")
data class UsedAlienEntity(
    @PrimaryKey val alienId: String
)
