package com.example.data.model

/**
 * Special TV-Special Crossover Missions where multiple alternate Bens,
 * Generator Rex, and Zak Saturday fight alongside you as real 3D AI allies!
 */
object CrossoverCatalog {
    val ALLY_REX = AllyDefinition(
        id = "generator_rex",
        name = "Generator Rex",
        roleLabel = "Nanite Brawler",
        primaryHex = 0xFFFF6D2E,
        secondaryHex = 0xFF1E3A5F,
        accentHex = 0xFF33CFFF,
        eyeHex = 0xFF66E3FF,
        energyHex = 0xFF33CFFF,
        bodyScale = 1.04f,
        widthScale = 1.08f,
        hasGiantGauntlets = true,
        hasHoverRing = true,
        voicePitch = 0.96f,
        voiceRate = 1.12f,
        introLine = "Smack Hands online! Let's show Alpha what a real crossover looks like!",
        battleLine = "Time to build some backup!",
        damage = 18,
        moveSpeed = 5.6f
    )

    val ALLY_BEN_23 = AllyDefinition(
        id = "ben_23",
        name = "Ben 23",
        roleLabel = "Hero Time Alt",
        primaryHex = 0xFF2979FF,
        secondaryHex = 0xFF14213D,
        accentHex = 0xFFFFD600,
        eyeHex = 0xFF00E5C3,
        energyHex = 0xFF00E5C3,
        bodyScale = 0.94f,
        widthScale = 0.98f,
        hasHoverRing = true,
        voicePitch = 1.24f,
        voiceRate = 1.16f,
        introLine = "Ben 23 reporting in! Wait—my Hero Watch looks way cooler!",
        battleLine = "Boom! Take that, bad guy!",
        damage = 15,
        moveSpeed = 6.2f
    )

    val ALLY_GWEN_10 = AllyDefinition(
        id = "gwen_10",
        name = "Gwen 10",
        roleLabel = "Anodite Alt",
        primaryHex = 0xFFD946EF,
        secondaryHex = 0xFF241436,
        accentHex = 0xFF2EF56A,
        eyeHex = 0xFFE879F9,
        energyHex = 0xFFE879F9,
        bodyScale = 0.96f,
        widthScale = 0.92f,
        hasWings = true,
        voicePitch = 1.32f,
        voiceRate = 1.08f,
        introLine = "Relax, Ben—I've got the magic AND the watch covered!",
        battleLine = "Mana burst incoming!",
        damage = 16,
        moveSpeed = 5.9f
    )

    val ALLY_BEN_10K = AllyDefinition(
        id = "ben_10000",
        name = "Ben 10,000",
        roleLabel = "Biomnitrix Prime",
        primaryHex = 0xFFEAF2F0,
        secondaryHex = 0xFF101816,
        accentHex = 0xFF2EF56A,
        eyeHex = 0xFF2EF56A,
        energyHex = 0xFF8CFF2E,
        bodyScale = 1.22f,
        widthScale = 1.24f,
        hasGiantGauntlets = true,
        hasHoverRing = true,
        voicePitch = 0.68f,
        voiceRate = 0.94f,
        introLine = "Need a hand, younger me? Dual Biomnitrix engaged!",
        battleLine = "Ten thousand forms, one strike!",
        damage = 24,
        moveSpeed = 5.5f
    )

    val ALLY_ZAK = AllyDefinition(
        id = "zak_saturday",
        name = "Zak Saturday",
        roleLabel = "Cryptid Hero",
        primaryHex = 0xFF1F2B4D,
        secondaryHex = 0xFF111521,
        accentHex = 0xFFFF7A18,
        eyeHex = 0xFFFFB300,
        energyHex = 0xFFFF7A18,
        bodyScale = 0.98f,
        widthScale = 1.0f,
        hasGiantGauntlets = true,
        voicePitch = 1.04f,
        voiceRate = 1.12f,
        introLine = "The Claw is charged—let's protect every world!",
        battleLine = "Saturday strike!",
        damage = 16,
        moveSpeed = 6.0f
    )

    val ALL_CROSSOVER_MISSIONS: List<StoryMission> = listOf(
        StoryMission(
            id = "xo_heroes_united",
            chapter = 121, stageInEra = 1, era = SeriesEra.ULTIMATE_ALIEN,
            biome = ArenaBiome.BELLWOOD_NEON,
            title = "Heroes United: Nanite Rift",
            location = "Cross-Dimension Manhattan",
            synopsis = "A dimensional breach pulls Ben into Rex's world! Fight side-by-side with Generator Rex to defeat Alpha Nanite!",
            isBossLevel = true, bossId = "alpha_nanite", bossName = "Alpha Nanite",
            bossArchetype = EnemyArchetype.BOSS_VILGAX,
            waveCount = 2,
            enemyPool = listOf(EnemyArchetype.BIO_DRONE, EnemyArchetype.BOUNTY_HUNTER),
            difficultyScale = 1.85f, coinReward = 520, xpReward = 420,
            firstClearUnlockAlienId = "atomic_x",
            introDialogue = listOf(
                DialogueLine("Generator Rex", ALLY_REX.introLine, ALLY_REX.voicePitch, ALLY_REX.voiceRate),
                DialogueLine("Alpha Nanite", "Your Omnitrix nanites belong to me!", 0.42f, 0.78f)
            ),
            victoryDialogue = DialogueLine("Generator Rex", "Not bad, Tennyson! Guess our worlds make a pretty unstoppable team!", ALLY_REX.voicePitch, ALLY_REX.voiceRate),
            isCrossover = true,
            crossoverTag = "HEROES UNITED • +REX",
            allies = listOf(ALLY_REX)
        ),
        StoryMission(
            id = "xo_multi_ben",
            chapter = 122, stageInEra = 2, era = SeriesEra.OMNIVERSE,
            biome = ArenaBiome.PERPLEXAHEDRON,
            title = "And Then There Were Bens",
            location = "Multiverse Crossroads",
            synopsis = "Team up with Ben 23 and Gwen 10 across timelines to stop Mad Ben's invasion!",
            isBossLevel = true, bossId = "mad_ben", bossName = "Mad Ben",
            bossArchetype = EnemyArchetype.BOSS_AGGREGOR,
            waveCount = 2,
            enemyPool = listOf(EnemyArchetype.INCURSEAN_SOLDIER, EnemyArchetype.KRAAHO_MERC),
            difficultyScale = 2.0f, coinReward = 580, xpReward = 460,
            firstClearUnlockAlienId = "fourmungousaur",
            introDialogue = listOf(
                DialogueLine("Ben 23", ALLY_BEN_23.introLine, ALLY_BEN_23.voicePitch, ALLY_BEN_23.voiceRate),
                DialogueLine("Gwen 10", ALLY_GWEN_10.introLine, ALLY_GWEN_10.voicePitch, ALLY_GWEN_10.voiceRate)
            ),
            victoryDialogue = DialogueLine("Ben 23", "Three Bens are way better than one Mad Ben! High five!", ALLY_BEN_23.voicePitch, ALLY_BEN_23.voiceRate),
            isCrossover = true,
            crossoverTag = "MULTI-BEN • +2 ALLIES",
            allies = listOf(ALLY_BEN_23, ALLY_GWEN_10)
        ),
        StoryMission(
            id = "xo_ben_10k",
            chapter = 123, stageInEra = 3, era = SeriesEra.OMNIVERSE,
            biome = ArenaBiome.CHRONOSAPIEN_CORE,
            title = "Ben 10,000: Timeline War",
            location = "Future Bellwood Spire",
            synopsis = "Ben 10,000 jumps back in time with dual Biomnitrix gauntlets to stop Eon from erasing every hero!",
            isBossLevel = true, bossId = "eon", bossName = "Eon",
            bossArchetype = EnemyArchetype.BOSS_MALTRUANT,
            waveCount = 2,
            enemyPool = listOf(EnemyArchetype.PREDATOR_HOUND, EnemyArchetype.FOREVER_KNIGHT),
            difficultyScale = 2.25f, coinReward = 650, xpReward = 520,
            firstClearUnlockAlienId = "ultimate_way_big",
            introDialogue = listOf(
                DialogueLine("Ben 10,000", ALLY_BEN_10K.introLine, ALLY_BEN_10K.voicePitch, ALLY_BEN_10K.voiceRate),
                DialogueLine("Eon", "All Ben Tennysons must vanish!", 0.56f, 0.90f)
            ),
            victoryDialogue = DialogueLine("Ben 10,000", "The timeline is safe. Keep training—you're going to unlock all ten thousand!", ALLY_BEN_10K.voicePitch, ALLY_BEN_10K.voiceRate),
            isCrossover = true,
            crossoverTag = "FUTURE BEN • +10K",
            allies = listOf(ALLY_BEN_10K)
        ),
        StoryMission(
            id = "xo_cryptid_rift",
            chapter = 124, stageInEra = 4, era = SeriesEra.CLASSIC,
            biome = ArenaBiome.REDWOOD_CANYON,
            title = "Cryptid & Nanite Alliance",
            location = "Redwood Anomaly",
            synopsis = "Zak Saturday and Generator Rex arrive to repel the Diagon Herald threatening Earth's cryptids!",
            isBossLevel = true, bossId = "diagon_herald", bossName = "Diagon Herald",
            bossArchetype = EnemyArchetype.BOSS_HIGHBREED,
            waveCount = 2,
            enemyPool = listOf(EnemyArchetype.DNALIEN, EnemyArchetype.KRAAHO_MERC),
            difficultyScale = 2.15f, coinReward = 620, xpReward = 500,
            firstClearUnlockAlienId = "ultimate_humungousaur",
            introDialogue = listOf(
                DialogueLine("Zak Saturday", ALLY_ZAK.introLine, ALLY_ZAK.voicePitch, ALLY_ZAK.voiceRate),
                DialogueLine("Generator Rex", "Cryptids, aliens, nanites—all in one day!", ALLY_REX.voicePitch, ALLY_REX.voiceRate)
            ),
            victoryDialogue = DialogueLine("Zak Saturday", "Now that is what I call a crossover victory!", ALLY_ZAK.voicePitch, ALLY_ZAK.voiceRate),
            isCrossover = true,
            crossoverTag = "REX + ZAK • +2 ALLIES",
            allies = listOf(ALLY_REX, ALLY_ZAK)
        ),
        StoryMission(
            id = "xo_all_bens_finale",
            chapter = 125, stageInEra = 5, era = SeriesEra.OMNIVERSE,
            biome = ArenaBiome.HIGHBREED_SPIRE,
            title = "No Watch Hero: Final Stand",
            location = "Zero-Time Convergence",
            synopsis = "Full 3-Ben alternate squad unites! Fight beside Ben 23, Gwen 10, and Ben 10,000 against Maltruant!",
            isBossLevel = true, bossId = "maltruant", bossName = "Maltruant",
            bossArchetype = EnemyArchetype.BOSS_MALTRUANT,
            waveCount = 3,
            enemyPool = listOf(EnemyArchetype.INCURSEAN_SOLDIER, EnemyArchetype.PREDATOR_HOUND),
            difficultyScale = 2.55f, coinReward = 820, xpReward = 680,
            firstClearUnlockAlienId = "crashocker",
            introDialogue = listOf(
                DialogueLine("Ben 10,000", "Every timeline, every hero—assemble!", ALLY_BEN_10K.voicePitch, ALLY_BEN_10K.voiceRate),
                DialogueLine("Ben 23", "This is going to be SO epic!", ALLY_BEN_23.voicePitch, ALLY_BEN_23.voiceRate)
            ),
            victoryDialogue = DialogueLine("Gwen 10", "We saved every universe across time!", ALLY_GWEN_10.voicePitch, ALLY_GWEN_10.voiceRate),
            isCrossover = true,
            crossoverTag = "3-BEN SQUAD • EPIC",
            allies = listOf(ALLY_BEN_23, ALLY_GWEN_10, ALLY_BEN_10K)
        ),
        StoryMission(
            id = "xo_heroes_united_2",
            chapter = 126, stageInEra = 6, era = SeriesEra.ULTIMATE_ALIEN,
            biome = ArenaBiome.GALACTIC_FOUNDRY,
            title = "Heroes United II: Omega",
            location = "Omega Forge",
            synopsis = "The ultimate TV-special finale! Generator Rex, Ben 10,000, and Gwen 10 charge together against Ultimate Aggregor!",
            isBossLevel = true, bossId = "aggregor", bossName = "Ultimate Aggregor",
            bossArchetype = EnemyArchetype.BOSS_AGGREGOR,
            waveCount = 3,
            enemyPool = listOf(EnemyArchetype.BOUNTY_HUNTER, EnemyArchetype.DNALIEN),
            difficultyScale = 2.75f, coinReward = 960, xpReward = 780,
            firstClearUnlockAlienId = "alienx",
            introDialogue = listOf(
                DialogueLine("Generator Rex", "All systems charged—let's finish Aggregor together!", ALLY_REX.voicePitch, ALLY_REX.voiceRate),
                DialogueLine("Ultimate Aggregor", "Four heroes?! Still no match for my absorbed power!", 0.46f, 0.86f)
            ),
            victoryDialogue = DialogueLine("Generator Rex", "Call me anytime you need a nanite assist, Ben!", ALLY_REX.voicePitch, ALLY_REX.voiceRate),
            isCrossover = true,
            crossoverTag = "ULTIMATE CROSSOVER",
            allies = listOf(ALLY_REX, ALLY_BEN_10K, ALLY_GWEN_10)
        )
    )
}
