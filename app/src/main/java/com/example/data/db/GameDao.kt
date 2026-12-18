package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM player_progress WHERE id = 1")
    fun observeProgress(): Flow<PlayerProgressEntity?>

    @Query("SELECT * FROM player_progress WHERE id = 1")
    suspend fun getProgress(): PlayerProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(entity: PlayerProgressEntity)

    @Query("SELECT * FROM playlist_slots ORDER BY playlistId ASC")
    fun observePlaylists(): Flow<List<PlaylistEntity>>

    @Query("SELECT * FROM playlist_slots WHERE playlistId = :id")
    suspend fun getPlaylist(id: Int): PlaylistEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlaylist(entity: PlaylistEntity)

    @Query("SELECT * FROM ability_levels")
    fun observeAbilityLevels(): Flow<List<AbilityLevelEntity>>

    @Query("SELECT * FROM ability_levels WHERE compositeKey = :key")
    suspend fun getAbilityLevel(key: String): AbilityLevelEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAbilityLevel(entity: AbilityLevelEntity)

    @Query("SELECT * FROM alien_kills")
    fun observeAlienKills(): Flow<List<AlienKillEntity>>

    @Query("SELECT * FROM alien_kills WHERE alienId = :id")
    suspend fun getAlienKill(id: String): AlienKillEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAlienKill(entity: AlienKillEntity)

    @Query("SELECT * FROM mission_progress")
    fun observeMissionProgress(): Flow<List<MissionProgressEntity>>

    @Query("SELECT * FROM mission_progress WHERE missionId = :id")
    suspend fun getMissionProgress(id: String): MissionProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMissionProgress(entity: MissionProgressEntity)

    @Query("SELECT * FROM achievement_claims")
    fun observeAchievementClaims(): Flow<List<AchievementClaimEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievementClaim(entity: AchievementClaimEntity)

    @Query("SELECT * FROM stat_counters")
    fun observeStats(): Flow<List<StatCounterEntity>>

    @Query("SELECT * FROM stat_counters WHERE statKey = :key")
    suspend fun getStat(key: String): StatCounterEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStat(entity: StatCounterEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUsedAlien(entity: UsedAlienEntity): Long

    @Query("SELECT COUNT(*) FROM used_aliens")
    suspend fun countUsedAliens(): Int
}
