package com.example.data.model

/**
 * 120 full Story Campaign levels across Classic (1-30), Alien Force (31-60),
 * Ultimate Alien (61-90), and Omniverse (91-120).
 * Every single level concludes with a Villain Boss battle from VillainCatalog!
 */
object StoryCatalog {
    private val classicTitles = listOf(
        "Forest Crash Site", "Campfire Ambush", "Red Rock Pass", "Dam Siege", "Subway Escape",
        "Museum Heist", "Desert Highway", "Abandoned Foundry", "Toxic Swamp", "Lighthouse Assault",
        "Pier 17 Skirmish", "Mesa Fortress", "Meteor Crater", "Glacier Cavern", "Mountain Outpost",
        "Plumber Hangar", "Downtown Riot", "Canal Showdown", "Skybridge Chase", "Obsidian Quarry",
        "Canyon Blockade", "Reactor Chamber", "Shipyard Raid", "Volcanic Ridge", "Citadel Gate",
        "Orbital Lift", "Command Deck", "Inner Vault", "Null Void Breach", "Mount Rushmore Final"
    )
    private val afTitles = listOf(
        "Bellwood Outbreak", "Alleyway Contact", "Suburban Ambush", "Highbreed Tunnel", "Pier 41 Raid",
        "Night Mall Siege", "Sewer Hive", "Highway Intercept", "Weather Tower", "Rail Yard Clash",
        "Tech Lab Breach", "Harbor Crane", "Plumber Bunker", "Downtown Spire", "Power Substation",
        "Orbital Relay", "Desert Base", "Shadow Alley", "Steel Bridge", "Canyon Relay",
        "Bio-Dome Assault", "Warp Conduit", "Knight Stronghold", "Prison Block", "Ion Foundry",
        "Airfield Battle", "Citadel Approach", "Gateway Pylons", "Core Sanctum", "Highbreed Gateway"
    )
    private val uaTitles = listOf(
        "Foundry Gauntlet", "Museum Vault", "Spaceport Ambush", "Andromeda Rift", "Plumber Academy",
        "Magma Core", "Oceanic Dome", "Storm Spire", "Underground Ring", "Ice Citadel",
        "Sky Fortress", "Toxic Refinery", "Tech Citadel", "Crystal Cavern", "Canyon Gauntlet",
        "Orbital Dock", "Warp Labyrinth", "Obsidian Gate", "Solar Array", "Forge Bridge",
        "Gravity Well", "Star Engine", "Knight Armory", "Energy Trench", "Cube Corridor",
        "Prism Chamber", "Titan Platform", "Perplexahedron Core", "Inner Sanctum", "Forge of Creation"
    )
    private val ovTitles = listOf(
        "Undertown Ambush", "Market Chase", "Slime Sewer", "Rook's Patrol", "Bellwood Plaza",
        "Cargo Orbital", "Incursean Gate", "Clockwork Alley", "Predator Pit", "Tech Bazaar",
        "Harbor Vault", "Subway Core", "Cyber District", "Neon Rooftop", "Gravity Dock",
        "Anur Outpost", "Ghost Citadel", "Time Corridor", "Gear Foundry", "Brass Tower",
        "Reactor Plaza", "Hunter's Ship", "Vortex Bridge", "Mirror Dimension", "Warp Spire",
        "Omega Vault", "Dawn Citadel", "Chrono Chamber", "Time Paradox", "Annihilarrgh Core"
    )

    val MISSIONS: List<StoryMission> by lazy { build120Missions() }

    private fun build120Missions(): List<StoryMission> {
        val list = ArrayList<StoryMission>(120)
        val classicVillains = VillainCatalog.ALL_VILLAINS.filter { it.era == SeriesEra.CLASSIC }
        val afVillains = VillainCatalog.ALL_VILLAINS.filter { it.era == SeriesEra.ALIEN_FORCE }
        val uaVillains = VillainCatalog.ALL_VILLAINS.filter { it.era == SeriesEra.ULTIMATE_ALIEN }
        val ovVillains = VillainCatalog.ALL_VILLAINS.filter { it.era == SeriesEra.OMNIVERSE }

        fun addEra(
            era: SeriesEra,
            prefix: String,
            startChapter: Int,
            titles: List<String>,
            villains: List<VillainDefinition>,
            finalBossId: String,
            biomes: List<ArenaBiome>,
            enemies: List<EnemyArchetype>,
            allyName: String,
            allyPitch: Float
        ) {
            titles.forEachIndexed { idx, title ->
                val stage = idx + 1
                val chapter = startChapter + idx
                val isEraFinale = stage == 30
                val boss = if (isEraFinale) VillainCatalog.getById(finalBossId) else villains[idx % villains.size]
                val biome = biomes[idx % biomes.size]
                val diff = 0.85f + (chapter - 1) * 0.045f
                val unlockAlien = if (chapter <= 30) {
                    OmniArchive10000.alienIdForIndex(10 + chapter)
                } else {
                    OmniArchive10000.alienIdForIndex(40 + ((chapter * 3) % (OmniArchive10000.TOTAL_ALIENS - 40)))
                }
                val playlistUnlock = when (chapter) {
                    15 -> 3
                    40 -> 4
                    70 -> 5
                    100 -> 6
                    else -> null
                }

                list += StoryMission(
                    id = "${prefix}_$stage",
                    chapter = chapter,
                    stageInEra = stage,
                    era = era,
                    biome = biome,
                    title = title,
                    location = biome.displayName,
                    synopsis = "Fight through ${biome.displayName} waves and defeat ${boss.name} (${boss.title})!",
                    isBossLevel = true,
                    bossId = boss.id,
                    bossName = boss.name,
                    bossArchetype = boss.baseArchetype,
                    waveCount = if (isEraFinale) 3 else if (stage % 5 == 0) 2 else 1,
                    enemyPool = enemies,
                    difficultyScale = diff,
                    coinReward = 110 + chapter * 8 + if (isEraFinale) 260 else 0,
                    xpReward = 95 + chapter * 6 + if (isEraFinale) 220 else 0,
                    firstClearUnlockAlienId = unlockAlien,
                    firstClearUnlockPlaylistSlot = playlistUnlock,
                    introDialogue = listOf(
                        DialogueLine(allyName, "Chapter $chapter: ${boss.name} detected in ${biome.displayName}!", allyPitch, 1.05f),
                        DialogueLine(boss.name, boss.introLine, boss.voicePitch, boss.voiceRate)
                    ),
                    victoryDialogue = DialogueLine(boss.name, boss.defeatLine, boss.voicePitch, boss.voiceRate)
                )
            }
        }

        addEra(
            SeriesEra.CLASSIC, "os", 1, classicTitles, classicVillains, "vilgax",
            listOf(ArenaBiome.REDWOOD_CANYON, ArenaBiome.PLUMBER_CITADEL),
            listOf(EnemyArchetype.BIO_DRONE, EnemyArchetype.KRAAHO_MERC),
            "Gwen", 1.28f
        )
        addEra(
            SeriesEra.ALIEN_FORCE, "af", 31, afTitles, afVillains, "highbreed",
            listOf(ArenaBiome.BELLWOOD_NEON, ArenaBiome.HIGHBREED_SPIRE),
            listOf(EnemyArchetype.DNALIEN, EnemyArchetype.FOREVER_KNIGHT),
            "Kevin", 0.78f
        )
        addEra(
            SeriesEra.ULTIMATE_ALIEN, "ua", 61, uaTitles, uaVillains, "aggregor",
            listOf(ArenaBiome.GALACTIC_FOUNDRY, ArenaBiome.PERPLEXAHEDRON),
            listOf(EnemyArchetype.BOUNTY_HUNTER, EnemyArchetype.FOREVER_KNIGHT),
            "Azmuth", 0.85f
        )
        addEra(
            SeriesEra.OMNIVERSE, "ov", 91, ovTitles, ovVillains, "maltruant",
            listOf(ArenaBiome.UNDERTOWN_PLAZA, ArenaBiome.CHRONOSAPIEN_CORE),
            listOf(EnemyArchetype.INCURSEAN_SOLDIER, EnemyArchetype.PREDATOR_HOUND),
            "Rook", 0.90f
        )

        return list
    }

    val CROSSOVERS: List<StoryMission> get() = CrossoverCatalog.ALL_CROSSOVER_MISSIONS

    fun getById(id: String): StoryMission =
        MISSIONS.firstOrNull { it.id == id }
            ?: CROSSOVERS.firstOrNull { it.id == id }
            ?: MISSIONS.first()

    fun getByEra(era: SeriesEra): List<StoryMission> = MISSIONS.filter { it.era == era }
}
