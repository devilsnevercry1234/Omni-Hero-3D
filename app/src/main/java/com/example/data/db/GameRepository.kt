package com.example.data.db

import android.util.Base64
import com.example.data.model.AchievementCatalog
import com.example.data.model.AlienCatalog
import com.example.data.model.OmniArchive10000
import com.example.data.model.PlayerSnapshot
import com.example.data.model.PlaylistModel
import com.example.data.model.SeriesEra
import com.example.data.model.StatKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class GameRepository(private val dao: GameDao) {
    companion object {
        private const val MASK_BYTES = 1250 // 10,000 bits
        val PLAYLIST_UNLOCK_COSTS = listOf(0, 0, 260, 460, 720, 1050)
        private val DEFAULT_PLAYLIST_NAMES = listOf(
            "Classic Core",
            "Custom Mix 1",
            "Alien Force Slot",
            "Ultimate Strike",
            "Omniverse Squad",
            "Ben 10,000 Elite"
        )
    }

    suspend fun ensureSeeded() {
        if (dao.getProgress() == null) {
            val mask = ByteArray(MASK_BYTES)
            for (i in 1..10) setBit(mask, i, true)
            dao.upsertProgress(
                PlayerProgressEntity(
                    id = 1,
                    coins = 600,
                    xp = 0,
                    activePlaylistId = 1,
                    unlockedPlaylistCount = 2,
                    archiveMaskBase64 = encodeMask(mask)
                )
            )
            val classicCsv = AlienCatalog.DEFAULT_CLASSIC_IDS.joinToString(",")
            val customMix = listOf(
                "fourarms", "heatblast", "diamondhead", "xlr8", "ghostfreak",
                "upgrade", "wildmutt", "stinkfly", "ripjaws", "greymatter"
            ).joinToString(",")
            dao.upsertPlaylist(PlaylistEntity(1, DEFAULT_PLAYLIST_NAMES[0], classicCsv))
            dao.upsertPlaylist(PlaylistEntity(2, DEFAULT_PLAYLIST_NAMES[1], customMix))
            for (slot in 3..6) {
                dao.upsertPlaylist(PlaylistEntity(slot, DEFAULT_PLAYLIST_NAMES[slot - 1], classicCsv))
            }
        }
    }

    val snapshotFlow: Flow<PlayerSnapshot> = combine(
        combine(
            dao.observeProgress(),
            dao.observeAbilityLevels(),
            dao.observeAlienKills()
        ) { p, a, k -> Triple(p, a, k) },
        combine(
            dao.observeMissionProgress(),
            dao.observeAchievementClaims(),
            dao.observeStats()
        ) { m, c, s -> Triple(m, c, s) }
    ) { first, second ->
        val progress = first.first ?: PlayerProgressEntity()
        val mask = decodeMask(progress.archiveMaskBase64)
        for (i in 1..10) setBit(mask, i, true)
        val count = countBits(mask)
        val coreUnlocked = AlienCatalog.ALL_ALIENS.filterIndexed { idx, _ ->
            getBit(mask, idx + 1)
        }.map { it.id }.toSet()

        val abilities = first.second.associate { it.compositeKey to it.level }
        val kills = first.third.associate { it.alienId to it.kills }
        val missions = second.first.associate { it.missionId to it.stars }
        val claims = second.second.map { it.achievementId }.toSet()
        val stats = second.third.mapNotNull { row ->
            StatKey.entries.firstOrNull { it.name == row.statKey }?.let { it to row.value }
        }.toMap()

        PlayerSnapshot(
            coins = progress.coins,
            xp = progress.xp,
            activePlaylistId = progress.activePlaylistId,
            unlockedPlaylistCount = progress.unlockedPlaylistCount,
            soundEnabled = progress.soundEnabled,
            voiceEnabled = progress.voiceEnabled,
            globalEnergyLevel = progress.globalEnergyLevel,
            globalRechargeLevel = progress.globalRechargeLevel,
            globalShockwaveLevel = progress.globalShockwaveLevel,
            unlockedAlienIds = coreUnlocked,
            unlockedArchiveMask = mask,
            unlockedArchiveCount = count,
            alienAbilityLevels = abilities,
            alienKillCounts = kills,
            missionStars = missions,
            claimedAchievementIds = claims,
            stats = stats,
            touchScale = progress.touchScale
        )
    }

    val playlistsFlow: Flow<List<PlaylistModel>> = combine(
        dao.observeProgress(),
        dao.observePlaylists()
    ) { progress, rows ->
        val unlockedCount = progress?.unlockedPlaylistCount ?: 2
        val byId = rows.associateBy { it.playlistId }
        (1..6).map { id ->
            val row = byId[id]
            val ids = row?.alienIdsCsv
                ?.split(",")
                ?.filter { it.isNotBlank() }
                ?.take(10)
                ?.let { if (it.size == 10) it else padToTen(it) }
                ?: AlienCatalog.DEFAULT_CLASSIC_IDS
            PlaylistModel(
                id = id,
                name = row?.name ?: DEFAULT_PLAYLIST_NAMES[id - 1],
                isUnlocked = id <= unlockedCount,
                unlockCost = PLAYLIST_UNLOCK_COSTS[id - 1],
                alienIds = ids
            )
        }
    }

    private fun padToTen(items: List<String>): List<String> {
        val list = items.toMutableList()
        var idx = 0
        while (list.size < 10) {
            list += AlienCatalog.DEFAULT_CLASSIC_IDS[idx % AlienCatalog.DEFAULT_CLASSIC_IDS.size]
            idx++
        }
        return list.take(10)
    }

    suspend fun setActivePlaylist(playlistId: Int) {
        val p = dao.getProgress() ?: return
        dao.upsertProgress(p.copy(activePlaylistId = playlistId))
    }

    suspend fun toggleSound() {
        val p = dao.getProgress() ?: return
        dao.upsertProgress(p.copy(soundEnabled = !p.soundEnabled))
    }

    suspend fun toggleVoice() {
        val p = dao.getProgress() ?: return
        dao.upsertProgress(p.copy(voiceEnabled = !p.voiceEnabled))
    }

    suspend fun setTouchScale(scale: Float) {
        val p = dao.getProgress() ?: return
        dao.upsertProgress(p.copy(touchScale = scale.coerceIn(0.8f, 1.35f)))
    }

    suspend fun unlockPlaylist(playlistId: Int): Boolean {
        val p = dao.getProgress() ?: return false
        if (playlistId != p.unlockedPlaylistCount + 1 || playlistId > 6) return false
        val cost = PLAYLIST_UNLOCK_COSTS[playlistId - 1]
        if (p.coins < cost) return false
        dao.upsertProgress(p.copy(coins = p.coins - cost, unlockedPlaylistCount = playlistId))
        return true
    }

    suspend fun renamePlaylist(playlistId: Int, newName: String) {
        val row = dao.getPlaylist(playlistId) ?: return
        val cleaned = newName.trim().take(22).ifEmpty { row.name }
        dao.upsertPlaylist(row.copy(name = cleaned))
        incrementStat(StatKey.PLAYLIST_EDITS, 1)
    }

    suspend fun updatePlaylistSlot(playlistId: Int, slotIndex: Int, alienId: String) {
        if (slotIndex !in 0..9) return
        val row = dao.getPlaylist(playlistId) ?: return
        val list = padToTen(row.alienIdsCsv.split(",").filter { it.isNotBlank() }).toMutableList()
        list[slotIndex] = alienId
        dao.upsertPlaylist(row.copy(alienIdsCsv = list.joinToString(",")))
        incrementStat(StatKey.PLAYLIST_EDITS, 1)
    }

    suspend fun autoFillPlaylistByEra(playlistId: Int, era: SeriesEra) {
        val row = dao.getPlaylist(playlistId) ?: return
        val p = dao.getProgress() ?: return
        val mask = decodeMask(p.archiveMaskBase64)
        val candidates = ArrayList<String>(10)
        for (i in 1..OmniArchive10000.TOTAL_ALIENS) {
            if (getBit(mask, i) && OmniArchive10000.eraForIndex(i) == era) {
                candidates += OmniArchive10000.alienIdForIndex(i)
                if (candidates.size >= 10) break
            }
        }
        val finalIds = padToTen(candidates)
        dao.upsertPlaylist(row.copy(alienIdsCsv = finalIds.joinToString(","), name = "${era.shortName} Squad"))
        incrementStat(StatKey.PLAYLIST_EDITS, 1)
    }

    suspend fun unlockAlienByIndex(index1Based: Int, spendCoins: Boolean): Boolean {
        val p = dao.getProgress() ?: return false
        val mask = decodeMask(p.archiveMaskBase64)
        if (getBit(mask, index1Based)) return true
        val cost = if (spendCoins) OmniArchive10000.getByIndex(index1Based).unlockCost else 0
        if (p.coins < cost) return false
        setBit(mask, index1Based, true)
        dao.upsertProgress(p.copy(coins = p.coins - cost, archiveMaskBase64 = encodeMask(mask)))
        return true
    }

    /**
     * Unlocks a batch of locked aliens (e.g. 10 DNA pods or 100 Ben 10,000 DNA surge!).
     */
    suspend fun unlockBatchArchive(count: Int, totalCost: Int): Int {
        val p = dao.getProgress() ?: return 0
        if (p.coins < totalCost) return 0
        val mask = decodeMask(p.archiveMaskBase64)
        var unlockedNow = 0
        for (i in 1..OmniArchive10000.TOTAL_ALIENS) {
            if (!getBit(mask, i)) {
                setBit(mask, i, true)
                unlockedNow++
                if (unlockedNow >= count) break
            }
        }
        if (unlockedNow > 0) {
            dao.upsertProgress(p.copy(coins = p.coins - totalCost, archiveMaskBase64 = encodeMask(mask)))
        }
        return unlockedNow
    }

    /**
     * Unlocks ALL 10,000 Omnitrix Archive specimens (Master Control unlocked!).
     */
    suspend fun unlockAll10000MasterControl(): Boolean {
        val p = dao.getProgress() ?: return false
        val mask = ByteArray(MASK_BYTES)
        for (i in 1..OmniArchive10000.TOTAL_ALIENS) setBit(mask, i, true)
        dao.upsertProgress(p.copy(archiveMaskBase64 = encodeMask(mask), unlockedPlaylistCount = 6))
        return true
    }

    suspend fun unlockEraCoreAliens(era: SeriesEra): Boolean {
        val p = dao.getProgress() ?: return false
        if (p.coins < era.unlockCost) return false
        val mask = decodeMask(p.archiveMaskBase64)
        val range = when (era) {
            SeriesEra.CLASSIC -> 1..10
            SeriesEra.ALIEN_FORCE -> 11..20
            SeriesEra.ULTIMATE_ALIEN -> 21..30
            SeriesEra.OMNIVERSE -> 31..40
        }
        for (i in range) setBit(mask, i, true)
        dao.upsertProgress(p.copy(coins = p.coins - era.unlockCost, archiveMaskBase64 = encodeMask(mask)))
        return true
    }

    suspend fun upgradeAbility(alienId: String, slot: Int, cost: Int, maxLevel: Int = 5): Boolean {
        val p = dao.getProgress() ?: return false
        val key = "${alienId}_$slot"
        val current = dao.getAbilityLevel(key)?.level ?: if (slot <= 1) 1 else 0
        if (current >= maxLevel || p.coins < cost) return false
        dao.upsertAbilityLevel(AbilityLevelEntity(key, current + 1))
        dao.upsertProgress(p.copy(coins = p.coins - cost))
        incrementStat(StatKey.UPGRADES_PURCHASED, 1)
        return true
    }

    suspend fun upgradeGlobalStat(statIndex: Int): Boolean {
        val p = dao.getProgress() ?: return false
        val (curLevel, updated) = when (statIndex) {
            0 -> p.globalEnergyLevel to { lvl: Int, c: Int -> p.copy(coins = c, globalEnergyLevel = lvl) }
            1 -> p.globalRechargeLevel to { lvl: Int, c: Int -> p.copy(coins = c, globalRechargeLevel = lvl) }
            else -> p.globalShockwaveLevel to { lvl: Int, c: Int -> p.copy(coins = c, globalShockwaveLevel = lvl) }
        }
        val cost = 150 + (curLevel - 1) * 120
        if (curLevel >= 10 || p.coins < cost) return false
        dao.upsertProgress(updated(curLevel + 1, p.coins - cost))
        incrementStat(StatKey.UPGRADES_PURCHASED, 1)
        return true
    }

    suspend fun recordAlienTransform(alienId: String) {
        incrementStat(StatKey.TOTAL_TRANSFORMS, 1)
        val inserted = dao.insertUsedAlien(UsedAlienEntity(alienId))
        if (inserted != -1L) {
            val totalUnique = dao.countUsedAliens()
            dao.upsertStat(StatCounterEntity(StatKey.UNIQUE_ALIENS_USED.name, totalUnique))
        }
    }

    suspend fun recordBattleKill(alienId: String, isBoss: Boolean, damage: Int) {
        incrementStat(StatKey.TOTAL_KILLS, 1)
        if (isBoss) incrementStat(StatKey.TOTAL_BOSSES, 1)
        incrementStat(StatKey.TOTAL_DAMAGE, damage)
        val cur = dao.getAlienKill(alienId)?.kills ?: 0
        dao.upsertAlienKill(AlienKillEntity(alienId, cur + 1))
    }

    suspend fun recordMaxCombo(combo: Int) {
        val cur = dao.getStat(StatKey.MAX_COMBO.name)?.value ?: 0
        if (combo > cur) dao.upsertStat(StatCounterEntity(StatKey.MAX_COMBO.name, combo))
    }

    suspend fun incrementStat(key: StatKey, delta: Int) {
        val cur = dao.getStat(key.name)?.value ?: 0
        dao.upsertStat(StatCounterEntity(key.name, cur + delta))
    }

    suspend fun completeMission(
        missionId: String,
        stars: Int,
        coinsEarned: Int,
        xpEarned: Int,
        unlockAlienId: String?,
        unlockPlaylistSlot: Int?
    ) {
        val prevStars = dao.getMissionProgress(missionId)?.stars ?: 0
        if (stars > prevStars) {
            dao.upsertMissionProgress(MissionProgressEntity(missionId, stars))
        }
        val p = dao.getProgress() ?: return
        val mask = decodeMask(p.archiveMaskBase64)
        if (unlockAlienId != null) {
            setBit(mask, OmniArchive10000.indexForAlienId(unlockAlienId), true)
        }
        // Also unlock 1 random-ish next locked DNA pod on every mission victory!
        for (i in 11..OmniArchive10000.TOTAL_ALIENS) {
            if (!getBit(mask, i)) {
                setBit(mask, i, true)
                break
            }
        }
        val nextPlaylists = if (unlockPlaylistSlot != null && unlockPlaylistSlot > p.unlockedPlaylistCount) {
            unlockPlaylistSlot.coerceAtMost(6)
        } else p.unlockedPlaylistCount

        dao.upsertProgress(
            p.copy(
                coins = p.coins + coinsEarned,
                xp = p.xp + xpEarned,
                unlockedPlaylistCount = nextPlaylists,
                archiveMaskBase64 = encodeMask(mask)
            )
        )
        incrementStat(StatKey.COINS_EARNED, coinsEarned)
        incrementStat(StatKey.NO_DEATH_WINS, 1)
    }

    suspend fun claimAchievement(id: String): Int {
        val def = AchievementCatalog.ALL.firstOrNull { it.id == id } ?: return 0
        val p = dao.getProgress() ?: return 0
        dao.upsertAchievementClaim(AchievementClaimEntity(id))
        dao.upsertProgress(p.copy(coins = p.coins + def.coinReward))
        incrementStat(StatKey.COINS_EARNED, def.coinReward)
        return def.coinReward
    }

    suspend fun claimAllAchievements(snapshot: PlayerSnapshot): Int {
        var total = 0
        val newlyClaimed = AchievementCatalog.ALL.filter { def ->
            def.id !in snapshot.claimedAchievementIds && snapshot.achievementProgress(def) >= def.target
        }
        for (def in newlyClaimed) {
            dao.upsertAchievementClaim(AchievementClaimEntity(def.id))
            total += def.coinReward
        }
        if (total > 0) {
            val p = dao.getProgress() ?: return 0
            dao.upsertProgress(p.copy(coins = p.coins + total))
            incrementStat(StatKey.COINS_EARNED, total)
        }
        return total
    }

    private fun setBit(mask: ByteArray, index1Based: Int, value: Boolean) {
        val zero = index1Based - 1
        if (zero !in 0 until OmniArchive10000.TOTAL_ALIENS) return
        val byteIdx = zero ushr 3
        val bitIdx = zero and 7
        val b = mask[byteIdx].toInt() and 0xFF
        mask[byteIdx] = if (value) (b or (1 shl bitIdx)).toByte() else (b and (1 shl bitIdx).inv()).toByte()
    }

    private fun getBit(mask: ByteArray, index1Based: Int): Boolean {
        val zero = index1Based - 1
        if (zero !in 0 until OmniArchive10000.TOTAL_ALIENS) return false
        return ((mask[zero ushr 3].toInt() and 0xFF) and (1 shl (zero and 7))) != 0
    }

    private fun countBits(mask: ByteArray): Int {
        var count = 0
        for (b in mask) {
            count += Integer.bitCount(b.toInt() and 0xFF)
        }
        return count.coerceAtMost(OmniArchive10000.TOTAL_ALIENS)
    }

    private fun encodeMask(mask: ByteArray): String = Base64.encodeToString(mask, Base64.NO_WRAP)

    private fun decodeMask(encoded: String): ByteArray {
        if (encoded.isBlank()) return ByteArray(MASK_BYTES)
        return try {
            val raw = Base64.decode(encoded, Base64.NO_WRAP)
            if (raw.size == MASK_BYTES) raw else raw.copyOf(MASK_BYTES)
        } catch (_: IllegalArgumentException) {
            ByteArray(MASK_BYTES)
        }
    }
}
