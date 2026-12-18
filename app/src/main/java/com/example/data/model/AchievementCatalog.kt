package com.example.data.model

object AchievementCatalog {
    // Exactly 200 trackable achievements across 8 categories
    val ALL: List<AchievementDef> by lazy { buildAll() }

    private fun buildAll(): List<AchievementDef> {
        val list = ArrayList<AchievementDef>(200)

        // 1. COMBAT MASTERY (30)
        val killTiers = listOf(5, 15, 30, 50, 75, 100, 150, 225, 325, 450)
        killTiers.forEachIndexed { i, target ->
            list += AchievementDef(
                "cmb_kill_$i", "Villain Buster ${roman(i + 1)}",
                "Defeat $target villains across any mission.",
                AchievementCategory.COMBAT, rarityFor(i, 10),
                statKey = StatKey.TOTAL_KILLS, target = target, coinReward = 40 + i * 25
            )
        }
        val comboTiers = listOf(5, 8, 12, 16, 20, 25, 35, 50)
        comboTiers.forEachIndexed { i, target ->
            list += AchievementDef(
                "cmb_combo_$i", "Combo Striker ${roman(i + 1)}",
                "Reach a ${target}x hit combo in 3D combat.",
                AchievementCategory.COMBAT, rarityFor(i, 8),
                statKey = StatKey.MAX_COMBO, target = target, coinReward = 45 + i * 25
            )
        }
        val dmgTiers = listOf(250, 750, 1500, 3000, 6000, 12000)
        dmgTiers.forEachIndexed { i, target ->
            list += AchievementDef(
                "cmb_dmg_$i", "Heavy Hitter ${roman(i + 1)}",
                "Deal $target total damage to villains.",
                AchievementCategory.COMBAT, rarityFor(i, 6),
                statKey = StatKey.TOTAL_DAMAGE, target = target, coinReward = 50 + i * 35
            )
        }
        val specTiers = listOf(3, 10, 25, 50, 100, 200)
        specTiers.forEachIndexed { i, target ->
            list += AchievementDef(
                "cmb_spec_$i", "Power Unleasher ${roman(i + 1)}",
                "Trigger $target signature special attacks.",
                AchievementCategory.COMBAT, rarityFor(i, 6),
                statKey = StatKey.SPECIALS_USED, target = target, coinReward = 40 + i * 25
            )
        }

        // 2. STORY CAMPAIGN (24)
        val clearTiers = listOf(1, 5, 10, 20, 35, 60, 90, 120)
        clearTiers.forEachIndexed { i, target ->
            list += AchievementDef(
                "str_clr_$i", "Campaign Hero ${roman(i + 1)}",
                "Complete $target story missions.",
                AchievementCategory.STORY, rarityFor(i, 8),
                statKey = StatKey.STORY_CLEARS, target = target, coinReward = 60 + i * 45
            )
        }
        val bossTiers = listOf(1, 5, 15, 30, 60, 120)
        bossTiers.forEachIndexed { i, target ->
            list += AchievementDef(
                "str_boss_$i", "Boss Crusher ${roman(i + 1)}",
                "Defeat $target epic story bosses.",
                AchievementCategory.STORY, rarityFor(i, 6),
                statKey = StatKey.TOTAL_BOSSES, target = target, coinReward = 90 + i * 55
            )
        }
        val starTiers = listOf(1, 10, 30, 60, 120)
        starTiers.forEachIndexed { i, target ->
            list += AchievementDef(
                "str_star_$i", "Three-Star Legend ${roman(i + 1)}",
                "Earn 3 stars on $target story missions.",
                AchievementCategory.STORY, rarityFor(i, 5),
                statKey = StatKey.THREE_STAR_CLEARS, target = target, coinReward = 80 + i * 65
            )
        }
        val eraTiers = listOf(1, 2, 3, 4)
        val eraNames = listOf("Classic Victor", "Alien Force Victor", "Ultimate Victor", "Omniverse Victor")
        eraTiers.forEachIndexed { i, target ->
            list += AchievementDef(
                "str_era_$i", eraNames[i],
                "Conquer $target full series era finales.",
                AchievementCategory.STORY, if (i == 3) AchievementRarity.OMNITRIX else AchievementRarity.EPIC,
                statKey = StatKey.ERAS_CLEARED, target = target, coinReward = 140 + i * 80
            )
        }
        list += AchievementDef(
            "str_flawless_1", "Untouchable Hero",
            "Win a mission without taking fatal damage.",
            AchievementCategory.STORY, AchievementRarity.RARE,
            statKey = StatKey.NO_DEATH_WINS, target = 1, coinReward = 75
        )

        // 3. TRANSFORMATION & DIAL (30)
        val txTiers = listOf(1, 5, 10, 20, 35, 50, 75, 100, 150, 250)
        txTiers.forEachIndexed { i, target ->
            list += AchievementDef(
                "tx_cnt_$i", "Dial Turner ${roman(i + 1)}",
                "Transform $target times with the Omnitrix.",
                AchievementCategory.TRANSFORM, rarityFor(i, 10),
                statKey = StatKey.TOTAL_TRANSFORMS, target = target, coinReward = 35 + i * 25
            )
        }
        val uniqTiers = listOf(3, 5, 10, 15, 20, 25, 30, 35, 40)
        uniqTiers.forEachIndexed { i, target ->
            list += AchievementDef(
                "tx_uniq_$i", "DNA Sampler ${roman(i + 1)}",
                "Fight using $target different aliens.",
                AchievementCategory.TRANSFORM, rarityFor(i, 9),
                statKey = StatKey.UNIQUE_ALIENS_USED, target = target, coinReward = 50 + i * 30
            )
        }
        val ultTiers = listOf(1, 5, 10, 20, 35, 50)
        ultTiers.forEachIndexed { i, target ->
            list += AchievementDef(
                "tx_ult_$i", "Ultimate Surge ${roman(i + 1)}",
                "Unleash $target Ultimate Nova bursts.",
                AchievementCategory.TRANSFORM, rarityFor(i, 6),
                statKey = StatKey.ULTIMATES_USED, target = target, coinReward = 65 + i * 35
            )
        }
        val dodgeTiers = listOf(5, 15, 30, 60, 100)
        dodgeTiers.forEachIndexed { i, target ->
            list += AchievementDef(
                "tx_ddg_$i", "Quick Reflexes ${roman(i + 1)}",
                "Execute $target evasive dodge rolls.",
                AchievementCategory.TRANSFORM, rarityFor(i, 5),
                statKey = StatKey.DODGES_USED, target = target, coinReward = 35 + i * 20
            )
        }

        // 4. ALIEN MASTERY — 1 for EVERY SINGLE ONE of the 40 core aliens (40)
        AlienCatalog.ALL_ALIENS.forEach { alien ->
            list += AchievementDef(
                "mas_${alien.id}", "${alien.name} Master",
                "Defeat 10 villains transformed as ${alien.name}.",
                AchievementCategory.ALIEN_MASTERY,
                when (alien.era) {
                    SeriesEra.CLASSIC -> AchievementRarity.COMMON
                    SeriesEra.ALIEN_FORCE -> AchievementRarity.RARE
                    SeriesEra.ULTIMATE_ALIEN -> AchievementRarity.EPIC
                    SeriesEra.OMNIVERSE -> AchievementRarity.OMNITRIX
                },
                alienId = alien.id, target = 10, coinReward = 85
            )
        }

        // 5. PLAYLIST ARCHITECT (16)
        val plUnlockTiers = listOf(2, 3, 4, 5, 6)
        plUnlockTiers.forEachIndexed { i, target ->
            list += AchievementDef(
                "pl_unl_$i", "Playlist Collector ${roman(i + 1)}",
                "Unlock $target custom 10-alien playlists.",
                AchievementCategory.PLAYLISTS, rarityFor(i, 5),
                statKey = StatKey.PLAYLISTS_UNLOCKED, target = target, coinReward = 80 + i * 45
            )
        }
        val plEditTiers = listOf(1, 3, 6, 10, 15, 22, 30, 40, 55, 75, 100)
        plEditTiers.forEachIndexed { i, target ->
            list += AchievementDef(
                "pl_edit_$i", "Loadout Engineer ${roman(i + 1)}",
                "Customize alien playlist slots $target times.",
                AchievementCategory.PLAYLISTS, rarityFor(i, 11),
                statKey = StatKey.PLAYLIST_EDITS, target = target, coinReward = 35 + i * 20
            )
        }

        // 6. ABILITY UPGRADES (20)
        val upgTiers = listOf(1, 3, 6, 10, 15, 22, 30, 40, 55, 75, 100, 130)
        upgTiers.forEachIndexed { i, target ->
            list += AchievementDef(
                "upg_buy_$i", "Tech Enhancer ${roman(i + 1)}",
                "Purchase $target alien or Omnitrix upgrades.",
                AchievementCategory.UPGRADES, rarityFor(i, 12),
                statKey = StatKey.UPGRADES_PURCHASED, target = target, coinReward = 50 + i * 25
            )
        }
        val alienUnlTiers = listOf(15, 25, 40, 100, 500, 1000, 5000, 10000)
        alienUnlTiers.forEachIndexed { i, target ->
            list += AchievementDef(
                "upg_ali_$i", "Ben 10,000 Codex ${roman(i + 1)}",
                "Unlock $target aliens in the Omnitrix Archive.",
                AchievementCategory.UPGRADES, rarityFor(i, 8),
                statKey = StatKey.ALIENS_UNLOCKED, target = target, coinReward = 80 + i * 75
            )
        }

        // 7. MUSEUM CURATOR (20)
        val musViewTiers = listOf(1, 5, 10, 15, 20, 28, 35, 40)
        musViewTiers.forEachIndexed { i, target ->
            list += AchievementDef(
                "mus_vw_$i", "Archivist ${roman(i + 1)}",
                "Inspect $target alien exhibits in Museum mode.",
                AchievementCategory.MUSEUM, rarityFor(i, 8),
                statKey = StatKey.MUSEUM_VIEWS, target = target, coinReward = 35 + i * 20
            )
        }
        val voiceTiers = listOf(1, 5, 10, 20, 35, 50, 75)
        voiceTiers.forEachIndexed { i, target ->
            list += AchievementDef(
                "mus_vc_$i", "Voice Historian ${roman(i + 1)}",
                "Play $target character voice lines in battle or museum.",
                AchievementCategory.MUSEUM, rarityFor(i, 7),
                statKey = StatKey.VOICE_LINES_PLAYED, target = target, coinReward = 30 + i * 18
            )
        }
        val rotTiers = listOf(3, 10, 20, 35, 50)
        rotTiers.forEachIndexed { i, target ->
            list += AchievementDef(
                "mus_rt_$i", "3D Inspector ${roman(i + 1)}",
                "Rotate 3D alien holograms $target times in Museum mode.",
                AchievementCategory.MUSEUM, rarityFor(i, 5),
                statKey = StatKey.MODEL_ROTATIONS, target = target, coinReward = 30 + i * 20
            )
        }

        // 8. LEGEND & ENDURANCE (20)
        val coinTiers = listOf(300, 750, 1500, 2500, 4000, 6000, 9000, 13000, 18000, 25000)
        coinTiers.forEachIndexed { i, target ->
            list += AchievementDef(
                "leg_coin_$i", "Core Magnate ${roman(i + 1)}",
                "Earn $target total Omnitrix Cores.",
                AchievementCategory.LEGEND, rarityFor(i, 10),
                statKey = StatKey.COINS_EARNED, target = target, coinReward = 60 + i * 35
            )
        }
        val winTiers = listOf(1, 3, 5, 8, 12, 16, 22, 30, 40, 50)
        winTiers.forEachIndexed { i, target ->
            list += AchievementDef(
                "leg_win_$i", "Galactic Champion ${roman(i + 1)}",
                "Achieve $target victorious missions without defeat.",
                AchievementCategory.LEGEND, rarityFor(i, 10),
                statKey = StatKey.NO_DEATH_WINS, target = target, coinReward = 55 + i * 30
            )
        }

        // Ensure exact count is 200 (current sum: 30 + 24 + 30 + 40 + 16 + 20 + 20 + 20 = 200!)
        return list
    }

    private fun rarityFor(index: Int, total: Int): AchievementRarity {
        val ratio = index.toFloat() / total.coerceAtLeast(1)
        return when {
            ratio >= 0.8f -> AchievementRarity.OMNITRIX
            ratio >= 0.55f -> AchievementRarity.EPIC
            ratio >= 0.28f -> AchievementRarity.RARE
            else -> AchievementRarity.COMMON
        }
    }

    private fun roman(n: Int): String = when (n) {
        1 -> "I"; 2 -> "II"; 3 -> "III"; 4 -> "IV"; 5 -> "V"
        6 -> "VI"; 7 -> "VII"; 8 -> "VIII"; 9 -> "IX"; 10 -> "X"
        11 -> "XI"; 12 -> "XII"; else -> n.toString()
    }
}
