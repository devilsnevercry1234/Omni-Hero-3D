package com.example.data.model

import kotlin.math.abs

/**
 * Deterministic 10,000-alien Ben 10,000 Omnitrix Archive.
 * - #1..#40: Hand-crafted signature aliens across Classic, Alien Force, Ultimate Alien & Omniverse.
 * - #41..#72: Additional iconic canon Ben 10 transformations (Cannonbolt, Way Big, Wildvine, etc.).
 * - #73..#10,000: Unique procedural Omni-Kix, Ultimate, Biomnitrix & Galactic DNA specimens.
 *
 * Uses O(1) lazy generation so all 10,000 aliens consume minimal memory while supporting
 * 3D rendering, Museum lore, playlists, upgrades, and voice synthesis.
 */
object OmniArchive10000 {
    const val TOTAL_ALIENS = 10_000

    private val extraCanonNames = listOf(
        Triple("Cannonbolt", "Arburian Pelarota", SeriesEra.CLASSIC),
        Triple("Wildvine", "Florauna", SeriesEra.CLASSIC),
        Triple("Blitzwolfer", "Loboan", SeriesEra.CLASSIC),
        Triple("Snare-oh", "Thep Khufan", SeriesEra.CLASSIC),
        Triple("Frankenstrike", "Transylian", SeriesEra.CLASSIC),
        Triple("Upchuck", "Gourmand", SeriesEra.CLASSIC),
        Triple("Ditto", "Splixson", SeriesEra.CLASSIC),
        Triple("Eye Guy", "Opticoid", SeriesEra.CLASSIC),
        Triple("Way Big", "To'kustar", SeriesEra.CLASSIC),
        Triple("Arctiguana", "Polar Manzardill", SeriesEra.CLASSIC),
        Triple("Spitter", "Sphoeroid", SeriesEra.CLASSIC),
        Triple("Buzzshock", "Nosedeenian", SeriesEra.CLASSIC),
        Triple("Nanomech", "Nanochip Hybrid", SeriesEra.ALIEN_FORCE),
        Triple("Chamalien", "Merlinisapien", SeriesEra.ULTIMATE_ALIEN),
        Triple("Eatle", "Oryctini", SeriesEra.ULTIMATE_ALIEN),
        Triple("Pesky Dust", "Nemuina", SeriesEra.OMNIVERSE),
        Triple("Molestache", "Unknown", SeriesEra.OMNIVERSE),
        Triple("Walkatrout", "Ickthyperambuloid", SeriesEra.OMNIVERSE),
        Triple("The Worst", "Atrocian", SeriesEra.OMNIVERSE),
        Triple("Toepick", "Unknown", SeriesEra.OMNIVERSE),
        Triple("Astrodactyl", "Unknown", SeriesEra.OMNIVERSE),
        Triple("Bullfrag", "Incursean", SeriesEra.OMNIVERSE),
        Triple("Ultimate Humungousaur", "Evolved Vaxasaurian", SeriesEra.ULTIMATE_ALIEN),
        Triple("Ultimate Swampfire", "Evolved Methanosian", SeriesEra.ULTIMATE_ALIEN),
        Triple("Ultimate Echo Echo", "Evolved Sonorosian", SeriesEra.ULTIMATE_ALIEN),
        Triple("Ultimate Big Chill", "Evolved Necrofriggian", SeriesEra.ULTIMATE_ALIEN),
        Triple("Ultimate Spidermonkey", "Evolved Arachnichimp", SeriesEra.ULTIMATE_ALIEN),
        Triple("Ultimate Cannonbolt", "Evolved Pelarota", SeriesEra.ULTIMATE_ALIEN),
        Triple("Ultimate Way Big", "Evolved To'kustar", SeriesEra.ULTIMATE_ALIEN),
        Triple("Atomic-X", "Biomnitrix Fusion", SeriesEra.OMNIVERSE),
        Triple("Fourmungousaur", "Biomnitrix Fusion", SeriesEra.OMNIVERSE),
        Triple("Crashocker", "Biomnitrix Fusion", SeriesEra.OMNIVERSE)
    )

    private val prefixes = listOf(
        "Omni", "Hyper", "Nova", "Apex", "Solar", "Cryo", "Volt", "Pyro", "Aero", "Terra",
        "Chrono", "Astral", "Vortex", "Prisma", "Quasar", "Aero", "Mecha", "Giga", "Specter", "Pulse",
        "Titan", "Flux", "Nexus", "Obsidian", "Plasma", "Echo", "Aegis", "Cyber", "Blaze", "Frost",
        "Magna", "Vector", "Zero", "Omega", "Cosmic", "Prime", "Rift", "Cobalt", "Ion", "Surge"
    )

    private val roots = listOf(
        "fang", "claw", "wing", "blade", "core", "quake", "spark", "storm", "shell", "jaw",
        "flare", "crest", "spine", "fist", "bolt", "maw", "veil", "drake", "coil", "maw",
        "guard", "strike", "glide", "shatter", "thorn", "prism", "gear", "fang", "hawk", "rex",
        "orb", "wave", "howl", "horn", "scale", "volt", "drift", "flare", "nova", "titan"
    )

    private val suffixes = listOf(
        "", " X", " Prime", " Mk-II", " Zero", " Omega", " Kix", " Alpha", " Neo", " 10K"
    )

    private val homeworlds = listOf(
        "Pyros", "Petropia", "Kinet", "Khoros", "Galvan Prime", "Methanos", "Terradino", "Kylmyys",
        "Sonorosia", "Tesslos", "Polyominus", "Keplorr", "Vulpin", "Lepidopterra", "Piscciss",
        "Anur Phaetos", "Aldabra", "Chalybeas", "Prypiatos", "Encephalonus IV", "Sector-9 Nebula",
        "Forge Rim", "Null Void Outpost", "Andromeda Core", "Bellwood Orbital"
    )

    private val palettePairs = listOf(
        Triple(0xFF2EF56A, 0xFF102418, 0xFF8CFF2E),
        Triple(0xFF00E5C3, 0xFF0E2024, 0xFF33CFFF),
        Triple(0xFFFF6D2E, 0xFF2B140C, 0xFFFFD633),
        Triple(0xFFA855F7, 0xFF1B102E, 0xFFE879F9),
        Triple(0xFFE53935, 0xFF241014, 0xFFFF8A80),
        Triple(0xFF2979FF, 0xFF0E182B, 0xFF80D8FF),
        Triple(0xFFFFD600, 0xFF26200A, 0xFF2EF56A),
        Triple(0xFF7CB342, 0xFF16210E, 0xFFDCE775),
        Triple(0xFF90A4AE, 0xFF1A2226, 0xFF2EF56A),
        Triple(0xFFEC407A, 0xFF29101C, 0xFFFFB300)
    )

    private val idToIndexMap: Map<String, Int> by lazy {
        val m = HashMap<String, Int>(128)
        AlienCatalog.ALL_ALIENS.forEachIndexed { idx, a -> m[a.id] = idx + 1 }
        extraCanonNames.forEachIndexed { idx, t -> m[canonId(t.first)] = 41 + idx }
        m
    }

    private fun canonId(name: String): String =
        name.lowercase().replace("[^a-z0-9]+".toRegex(), "_").trim('_')

    fun indexForAlienId(id: String): Int {
        idToIndexMap[id]?.let { return it }
        if (id.startsWith("dna_")) {
            return id.removePrefix("dna_").toIntOrNull()?.coerceIn(1, TOTAL_ALIENS) ?: 1
        }
        return 1
    }

    fun alienIdForIndex(index1Based: Int): String {
        val i = index1Based.coerceIn(1, TOTAL_ALIENS)
        if (i <= 40) return AlienCatalog.ALL_ALIENS[i - 1].id
        if (i <= 40 + extraCanonNames.size) return canonId(extraCanonNames[i - 41].first)
        return "dna_$i"
    }

    fun getByIndex(index1Based: Int): AlienDefinition {
        val i = index1Based.coerceIn(1, TOTAL_ALIENS)
        if (i <= 40) return AlienCatalog.ALL_ALIENS[i - 1]
        return buildProceduralAlien(i)
    }

    fun getById(id: String): AlienDefinition {
        val idx = indexForAlienId(id)
        return getByIndex(idx)
    }

    fun search(query: String, eraFilter: SeriesEra?, unlockedOnly: Boolean, isUnlocked: (Int) -> Boolean, limit: Int = 80, offset: Int = 0): List<Int> {
        val q = query.trim().lowercase()
        val result = ArrayList<Int>(limit)
        var skipped = 0

        // Direct ID lookup (e.g. "#10000" or "420")
        val numeric = q.removePrefix("#").toIntOrNull()
        if (numeric != null && numeric in 1..TOTAL_ALIENS) {
            return listOf(numeric)
        }

        for (i in 1..TOTAL_ALIENS) {
            if (unlockedOnly && !isUnlocked(i)) continue
            if (eraFilter != null && eraForIndex(i) != eraFilter) continue
            if (q.isNotEmpty()) {
                val quickName = nameForIndex(i).lowercase()
                if (!quickName.contains(q) && !"#${i}".contains(q)) continue
            }
            if (skipped < offset) {
                skipped++
                continue
            }
            result += i
            if (result.size >= limit) break
        }
        return result
    }

    fun eraForIndex(i: Int): SeriesEra = when {
        i <= 40 -> AlienCatalog.ALL_ALIENS[i - 1].era
        i <= 40 + extraCanonNames.size -> extraCanonNames[i - 41].third
        else -> SeriesEra.entries[(i * 7 + 3) % SeriesEra.entries.size]
    }

    fun nameForIndex(i: Int): String {
        if (i <= 40) return AlienCatalog.ALL_ALIENS[i - 1].name
        if (i <= 40 + extraCanonNames.size) return extraCanonNames[i - 41].first
        val p = prefixes[(i * 13) % prefixes.size]
        val r = roots[(i * 29 + i / 40) % roots.size]
        val s = suffixes[(i / 11 + i * 3) % suffixes.size]
        val tag = if (i > 4000 && s.isEmpty()) " #${i}" else s
        return "$p$r$tag"
    }

    private fun buildProceduralAlien(i: Int): AlienDefinition {
        val seed = abs(i * 2654435761L).toInt()
        val isExtraCanon = i <= 40 + extraCanonNames.size
        val name = nameForIndex(i)
        val era = eraForIndex(i)
        val species = if (isExtraCanon) extraCanonNames[i - 41].second else "${prefixes[(seed ushr 3) % prefixes.size]}ian"
        val home = homeworlds[(seed ushr 5) % homeworlds.size]
        val role = AlienRole.entries[(seed ushr 2) % AlienRole.entries.size]
        val archetype = ModelArchetype.entries[(seed ushr 4) % ModelArchetype.entries.size]
        val special = SpecialEffectType.entries[(seed ushr 6) % SpecialEffectType.entries.size]
        val pal = palettePairs[(seed ushr 7) % palettePairs.size]
        val base = AlienCatalog.ALL_ALIENS[i % AlienCatalog.ALL_ALIENS.size]

        val powerBoost = (i / 1500).coerceAtMost(14)
        val str = (52 + ((seed ushr 1) % 44) + powerBoost).coerceIn(35, 100)
        val spd = (48 + ((seed ushr 3) % 48) + powerBoost).coerceIn(35, 100)
        val eng = (50 + ((seed ushr 5) % 46) + powerBoost).coerceIn(35, 100)
        val def = (50 + ((seed ushr 7) % 46) + powerBoost).coerceIn(35, 100)
        val intel = (45 + ((seed ushr 9) % 50) + powerBoost).coerceIn(35, 100)
        val id = alienIdForIndex(i)

        return AlienDefinition(
            id = id,
            name = name,
            species = species,
            homeworld = home,
            era = era,
            role = role,
            archetype = archetype,
            specialType = special,
            colors = AlienColorProfile(
                primaryHex = pal.first,
                secondaryHex = pal.second,
                accentHex = pal.third,
                eyeHex = 0xFF2EF56A,
                energyHex = pal.third,
                bodyScale = 0.85f + ((seed % 42) / 100f),
                widthScale = 0.88f + (((seed ushr 2) % 40) / 100f),
                headScale = 0.90f + (((seed ushr 4) % 34) / 100f),
                hasHorns = (seed and 1) != 0,
                hasTail = (seed and 2) != 0,
                hasWings = (seed and 4) != 0 && role != AlienRole.TANK,
                hasCrystals = (seed and 8) != 0,
                hasFlameCrown = (seed and 16) != 0,
                hasShellOrArmor = (seed and 32) != 0 || role == AlienRole.TANK,
                hasHoverRing = (seed and 64) != 0 || role == AlienRole.MYSTIC,
                extraArms = (seed % 9 == 0),
                floatHeight = if (archetype == ModelArchetype.WINGED || archetype == ModelArchetype.SPECTER) 0.45f else 0f
            ),
            voice = VoiceProfile(
                characterName = name,
                pitch = 0.55f + ((seed % 85) / 100f),
                rate = 0.90f + (((seed ushr 3) % 38) / 100f),
                transformQuote = "$name! Omnitrix specimen #$i online!",
                specialQuote = "${special.name.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }} unleashed!",
                victoryQuote = "$name claims victory for $home!",
                museumQuote = "Archive entry $i: $name of $home, specialized as a ${role.label.lowercase()} transformation."
            ),
            strength = str, speed = spd, energy = eng, defense = def, intellect = intel,
            baseHp = 105 + def / 2 + (powerBoost * 2),
            baseDamage = 17 + (str + eng) / 18 + (powerBoost / 3),
            moveSpeed = 5.4f + (spd / 32f),
            unlockCost = if (isExtraCanon) 180 + (i % 6) * 40 else 90 + (i % 5) * 25,
            lore = if (isExtraCanon) {
                "An iconic Omnitrix transformation cataloged as specimen #$i. Originating from $home, $name excels as a ${role.label.lowercase()} powerhouse with ${special.name.replace('_', ' ').lowercase()} attacks."
            } else {
                "Cataloged inside Ben 10,000's expanded Biomnitrix DNA Archive as specimen #$i. Evolved on $home, this $species warrior channels ${base.role.label.lowercase()} instincts alongside ${special.name.replace('_', ' ').lowercase()} combat bursts."
            },
            weaknesses = base.weaknesses,
            abilities = listOf(
                AbilityDef("${id}_0", 0, "${prefixes[(seed ushr 2) % prefixes.size]} Strike", "Fast 3-hit ${role.label.lowercase()} combo", 100, 5),
                AbilityDef("${id}_1", 1, special.name.replace('_', ' ').lowercase().split(' ').joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }, "Signature ranged/area energy attack", 140, 5),
                AbilityDef("${id}_2", 2, "Omni Nova #$i", "Massive shockwave overdrive burst", 240, 5),
                AbilityDef("${id}_3", 3, "$species Trait", "Boosts HP, armor & energy flow", 190, 5)
            )
        )
    }
}
