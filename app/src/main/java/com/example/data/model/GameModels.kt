package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.EraAlienForceAccent
import com.example.ui.theme.EraClassicAccent
import com.example.ui.theme.EraOmniverseAccent
import com.example.ui.theme.EraUltimateAccent
import com.example.ui.theme.RarityCommon
import com.example.ui.theme.RarityEpic
import com.example.ui.theme.RarityOmnitrix
import com.example.ui.theme.RarityRare

enum class SeriesEra(
    val displayName: String,
    val shortName: String,
    val yearSpan: String,
    val accentColor: Color,
    val unlockCost: Int,
    val unlockHint: String
) {
    CLASSIC("Classic Series", "Classic", "OS", EraClassicAccent, 0, "Unlocked at start"),
    ALIEN_FORCE("Alien Force", "Alien Force", "AF", EraAlienForceAccent, 450, "Clear Classic Boss or 450 Cores"),
    ULTIMATE_ALIEN("Ultimate Alien", "Ultimate", "UA", EraUltimateAccent, 850, "Clear Alien Force Boss or 850 Cores"),
    OMNIVERSE("Omniverse", "Omniverse", "OV", EraOmniverseAccent, 1300, "Clear Ultimate Boss or 1,300 Cores")
}

enum class AlienRole(val label: String) {
    BRAWLER("Brawler"),
    BLASTER("Blaster"),
    SPEEDSTER("Speedster"),
    TANK("Tank"),
    MYSTIC("Mystic"),
    TECH("Tech")
}

enum class ModelArchetype {
    HUMANOID,
    FOUR_ARMS,
    BRUTE,
    SPEEDSTER,
    QUADRUPED,
    WINGED,
    CRYSTAL,
    FLAME,
    SPECTER,
    SLIME,
    MECHANICAL,
    CLOCKWORK,
    PLANETARY,
    SMALL_TECH,
    AQUATIC,
    INSECTOID
}

enum class SpecialEffectType {
    FIREBALL,
    CRYSTAL_VOLLEY,
    LIGHTNING_DASH,
    SONIC_BLAST,
    ICE_NOVA,
    ENERGY_BEAM,
    GRAVITY_PULL,
    SHOCKWAVE_SLAM,
    SHADOW_SURGE,
    ACID_SPLASH,
    TIME_FREEZE,
    COSMIC_JUDGMENT,
    BLOCK_CAGE,
    ATOMIC_PULSE
}

data class AlienColorProfile(
    val primaryHex: Long,
    val secondaryHex: Long,
    val accentHex: Long,
    val eyeHex: Long,
    val energyHex: Long,
    val bodyScale: Float = 1.0f,
    val widthScale: Float = 1.0f,
    val headScale: Float = 1.0f,
    val hasHorns: Boolean = false,
    val hasTail: Boolean = false,
    val hasWings: Boolean = false,
    val hasCrystals: Boolean = false,
    val hasFlameCrown: Boolean = false,
    val hasShellOrArmor: Boolean = false,
    val hasHoverRing: Boolean = false,
    val extraArms: Boolean = false,
    val floatHeight: Float = 0f
)

data class VoiceProfile(
    val characterName: String,
    val pitch: Float,
    val rate: Float,
    val transformQuote: String,
    val specialQuote: String,
    val victoryQuote: String,
    val museumQuote: String
)

data class AbilityDef(
    val id: String,
    val slot: Int, // 0=Strike, 1=Special, 2=Ultimate, 3=Passive
    val name: String,
    val description: String,
    val unlockCost: Int,
    val maxLevel: Int = 5
)

data class AlienDefinition(
    val id: String,
    val name: String,
    val species: String,
    val homeworld: String,
    val era: SeriesEra,
    val role: AlienRole,
    val archetype: ModelArchetype,
    val specialType: SpecialEffectType,
    val colors: AlienColorProfile,
    val voice: VoiceProfile,
    val strength: Int,   // 1..100
    val speed: Int,      // 1..100
    val energy: Int,     // 1..100
    val defense: Int,    // 1..100
    val intellect: Int,  // 1..100
    val baseHp: Int,
    val baseDamage: Int,
    val moveSpeed: Float,
    val unlockCost: Int,
    val lore: String,
    val weaknesses: String,
    val abilities: List<AbilityDef>
) {
    val powerRating: Int
        get() = ((strength + speed + energy + defense + intellect) / 5f).toInt()
}

enum class ArenaBiome(
    val displayName: String,
    val fogR: Float, val fogG: Float, val fogB: Float,
    val skyTopR: Float, val skyTopG: Float, val skyTopB: Float,
    val accentHex: Long,
    val textureKind: Int // 0=canyon, 1=metal, 2=city, 3=cosmic, 4=clockwork
) {
    REDWOOD_CANYON("Redwood Canyon", 0.24f, 0.11f, 0.08f, 0.42f, 0.18f, 0.10f, 0xFFFF7A33, 0),
    PLUMBER_CITADEL("Plumber Citadel", 0.06f, 0.12f, 0.12f, 0.09f, 0.20f, 0.22f, 0xFF2EF56A, 1),
    BELLWOOD_NEON("Bellwood Neon", 0.05f, 0.08f, 0.16f, 0.08f, 0.11f, 0.28f, 0xFF00E5C3, 2),
    HIGHBREED_SPIRE("Highbreed Spire", 0.07f, 0.10f, 0.14f, 0.14f, 0.20f, 0.26f, 0xFF66E3FF, 1),
    GALACTIC_FOUNDRY("Galactic Foundry", 0.14f, 0.06f, 0.05f, 0.26f, 0.09f, 0.06f, 0xFFFF6D2E, 0),
    PERPLEXAHEDRON("Perplexahedron", 0.06f, 0.04f, 0.15f, 0.12f, 0.07f, 0.28f, 0xFFA855F7, 3),
    UNDERTOWN_PLAZA("Undertown Plaza", 0.04f, 0.12f, 0.11f, 0.06f, 0.20f, 0.18f, 0xFFA3E635, 4),
    CHRONOSAPIEN_CORE("Dawn of Time", 0.10f, 0.08f, 0.04f, 0.20f, 0.15f, 0.06f, 0xFFFFD633, 4)
}

enum class EnemyArchetype {
    BIO_DRONE,
    KRAAHO_MERC,
    DNALIEN,
    FOREVER_KNIGHT,
    BOUNTY_HUNTER,
    INCURSEAN_SOLDIER,
    PREDATOR_HOUND,
    BOSS_VILGAX,
    BOSS_HIGHBREED,
    BOSS_AGGREGOR,
    BOSS_MALTRUANT
}

data class VillainDefinition(
    val id: String,
    val name: String,
    val title: String,
    val era: SeriesEra,
    val baseArchetype: EnemyArchetype,
    val primaryHex: Long,
    val secondaryHex: Long,
    val accentHex: Long,
    val eyeHex: Long,
    val energyHex: Long,
    val scale: Float = 1.6f,
    val widthScale: Float = 1.25f,
    val hasHorns: Boolean = false,
    val hasWings: Boolean = false,
    val hasTail: Boolean = false,
    val hasCrystals: Boolean = false,
    val hasFlameCrown: Boolean = false,
    val hasHoverRing: Boolean = false,
    val voicePitch: Float = 0.55f,
    val voiceRate: Float = 0.88f,
    val introLine: String,
    val defeatLine: String
)

data class AllyDefinition(
    val id: String,
    val name: String,
    val roleLabel: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val accentHex: Long,
    val eyeHex: Long,
    val energyHex: Long,
    val bodyScale: Float = 1.0f,
    val widthScale: Float = 1.0f,
    val hasGiantGauntlets: Boolean = false,
    val hasHoverRing: Boolean = false,
    val hasWings: Boolean = false,
    val voicePitch: Float = 1.0f,
    val voiceRate: Float = 1.08f,
    val introLine: String,
    val battleLine: String,
    val damage: Int = 14,
    val moveSpeed: Float = 5.4f
)

data class DialogueLine(
    val speaker: String,
    val text: String,
    val pitch: Float = 1.0f,
    val rate: Float = 1.05f
)

data class StoryMission(
    val id: String,
    val chapter: Int,
    val stageInEra: Int,
    val era: SeriesEra,
    val biome: ArenaBiome,
    val title: String,
    val location: String,
    val synopsis: String,
    val isBossLevel: Boolean = true,
    val bossId: String,
    val bossName: String,
    val bossArchetype: EnemyArchetype,
    val waveCount: Int,
    val enemyPool: List<EnemyArchetype>,
    val difficultyScale: Float,
    val coinReward: Int,
    val xpReward: Int,
    val firstClearUnlockAlienId: String? = null,
    val firstClearUnlockPlaylistSlot: Int? = null,
    val introDialogue: List<DialogueLine>,
    val victoryDialogue: DialogueLine,
    val isCrossover: Boolean = false,
    val crossoverTag: String? = null,
    val allies: List<AllyDefinition> = emptyList()
)

enum class AchievementCategory(val label: String) {
    COMBAT("Combat"),
    STORY("Story"),
    TRANSFORM("Transform"),
    ALIEN_MASTERY("Aliens"),
    PLAYLISTS("Playlists"),
    UPGRADES("Upgrades"),
    MUSEUM("Museum"),
    LEGEND("Legend")
}

enum class AchievementRarity(val label: String, val color: Color) {
    COMMON("Common", RarityCommon),
    RARE("Rare", RarityRare),
    EPIC("Epic", RarityEpic),
    OMNITRIX("Omnitrix", RarityOmnitrix)
}

enum class StatKey {
    TOTAL_KILLS,
    TOTAL_BOSSES,
    TOTAL_DAMAGE,
    TOTAL_TRANSFORMS,
    UNIQUE_ALIENS_USED,
    STORY_CLEARS,
    THREE_STAR_CLEARS,
    MAX_COMBO,
    SPECIALS_USED,
    ULTIMATES_USED,
    DODGES_USED,
    PLAYLISTS_UNLOCKED,
    PLAYLIST_EDITS,
    UPGRADES_PURCHASED,
    ALIENS_UNLOCKED,
    MUSEUM_VIEWS,
    VOICE_LINES_PLAYED,
    COINS_EARNED,
    ZERO_DAMAGE_WINS,
    NO_DEATH_WINS,
    ERAS_CLEARED,
    MODEL_ROTATIONS
}

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val category: AchievementCategory,
    val rarity: AchievementRarity,
    val statKey: StatKey? = null,
    val alienId: String? = null,
    val target: Int,
    val coinReward: Int
)

data class PlayerSnapshot(
    val coins: Int = 500,
    val xp: Int = 0,
    val activePlaylistId: Int = 1,
    val unlockedPlaylistCount: Int = 2,
    val soundEnabled: Boolean = true,
    val voiceEnabled: Boolean = true,
    val globalEnergyLevel: Int = 1,
    val globalRechargeLevel: Int = 1,
    val globalShockwaveLevel: Int = 1,
    val unlockedAlienIds: Set<String> = emptySet(),
    val unlockedArchiveMask: ByteArray = ByteArray(1250), // 10,000 bits = 1,250 bytes!
    val unlockedArchiveCount: Int = 10,
    val alienAbilityLevels: Map<String, Int> = emptyMap(),
    val alienKillCounts: Map<String, Int> = emptyMap(),
    val missionStars: Map<String, Int> = emptyMap(),
    val claimedAchievementIds: Set<String> = emptySet(),
    val stats: Map<StatKey, Int> = emptyMap(),
    val touchScale: Float = 1.0f
) {
    val omnitrixRank: Int get() = (xp / 250) + 1
    val rankProgress: Float get() = (xp % 250) / 250f
    val rankTitle: String
        get() = when {
            omnitrixRank >= 40 -> "Ben 10,000 Supreme"
            omnitrixRank >= 28 -> "Master of the Omnitrix"
            omnitrixRank >= 18 -> "Galactic Guardian"
            omnitrixRank >= 10 -> "Plumber Elite"
            omnitrixRank >= 5 -> "Alien Force Leader"
            omnitrixRank >= 2 -> "Rising Hero"
            else -> "Rookie Wielder"
        }

    fun isArchiveIndexUnlocked(index1Based: Int): Boolean {
        if (index1Based in 1..10) return true
        val zero = index1Based - 1
        if (zero !in 0 until 10_000) return false
        val byteIdx = zero ushr 3
        val bitIdx = zero and 7
        return ((unlockedArchiveMask.getOrNull(byteIdx)?.toInt() ?: 0) and (1 shl bitIdx)) != 0
    }

    fun abilityLevel(alienId: String, slot: Int): Int {
        if (slot == 0) return (alienAbilityLevels["${alienId}_0"] ?: 1).coerceAtLeast(1)
        if (slot == 1) return (alienAbilityLevels["${alienId}_1"] ?: 1).coerceAtLeast(1)
        return alienAbilityLevels["${alienId}_$slot"] ?: 0
    }

    fun achievementProgress(def: AchievementDef): Int {
        if (def.alienId != null) {
            return (alienKillCounts[def.alienId] ?: 0).coerceAtMost(def.target)
        }
        val key = def.statKey ?: return 0
        val raw = when (key) {
            StatKey.ALIENS_UNLOCKED -> unlockedArchiveCount.coerceAtLeast(unlockedAlienIds.size)
            StatKey.STORY_CLEARS -> missionStars.count { it.value > 0 }
            StatKey.THREE_STAR_CLEARS -> missionStars.count { it.value >= 3 }
            StatKey.PLAYLISTS_UNLOCKED -> unlockedPlaylistCount
            StatKey.ERAS_CLEARED -> {
                listOf("os_30", "af_30", "ua_30", "ov_30").count { (missionStars[it] ?: 0) > 0 }
            }
            else -> stats[key] ?: 0
        }
        return raw.coerceAtMost(def.target)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PlayerSnapshot) return false
        return coins == other.coins &&
            xp == other.xp &&
            activePlaylistId == other.activePlaylistId &&
            unlockedPlaylistCount == other.unlockedPlaylistCount &&
            soundEnabled == other.soundEnabled &&
            voiceEnabled == other.voiceEnabled &&
            globalEnergyLevel == other.globalEnergyLevel &&
            globalRechargeLevel == other.globalRechargeLevel &&
            globalShockwaveLevel == other.globalShockwaveLevel &&
            unlockedAlienIds == other.unlockedAlienIds &&
            unlockedArchiveCount == other.unlockedArchiveCount &&
            unlockedArchiveMask.contentEquals(other.unlockedArchiveMask) &&
            alienAbilityLevels == other.alienAbilityLevels &&
            alienKillCounts == other.alienKillCounts &&
            missionStars == other.missionStars &&
            claimedAchievementIds == other.claimedAchievementIds &&
            stats == other.stats &&
            touchScale == other.touchScale
    }

    override fun hashCode(): Int {
        var r = coins
        r = 31 * r + xp
        r = 31 * r + unlockedArchiveCount
        r = 31 * r + missionStars.hashCode()
        r = 31 * r + claimedAchievementIds.hashCode()
        return r
    }
}

data class PlaylistModel(
    val id: Int,
    val name: String,
    val isUnlocked: Boolean,
    val unlockCost: Int,
    val alienIds: List<String> // Always 10 entries when unlocked
)

enum class AppScreen {
    HOME,
    STORY,
    PLAYLISTS,
    MUSEUM,
    ACHIEVEMENTS,
    UPGRADES,
    BATTLE
}

enum class MuseumPose(val label: String) {
    IDLE("Idle"),
    STRIKE("Strike"),
    SPECIAL("Special"),
    VICTORY("Hero Pose")
}

enum class MuseumBackdrop(val label: String, val r: Float, val g: Float, val b: Float) {
    OMNITRIX_LAB("Omni Lab", 0.03f, 0.08f, 0.06f),
    COSMIC_NEBULA("Nebula", 0.04f, 0.03f, 0.11f),
    CANYON_DUSK("Canyon", 0.14f, 0.06f, 0.04f)
}
