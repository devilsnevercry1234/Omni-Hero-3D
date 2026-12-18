package com.example.data.model

private fun abilities(
    id: String,
    strike: String,
    strikeDesc: String,
    special: String,
    specialDesc: String,
    ultimate: String,
    ultimateDesc: String,
    passive: String,
    passiveDesc: String,
    baseCost: Int = 120
): List<AbilityDef> = listOf(
    AbilityDef("${id}_0", 0, strike, strikeDesc, baseCost, 5),
    AbilityDef("${id}_1", 1, special, specialDesc, baseCost + 40, 5),
    AbilityDef("${id}_2", 2, ultimate, ultimateDesc, baseCost + 140, 5),
    AbilityDef("${id}_3", 3, passive, passiveDesc, baseCost + 90, 5)
)

val CLASSIC_ALIENS: List<AlienDefinition> = listOf(
    AlienDefinition(
        id = "heatblast",
        name = "Heatblast",
        species = "Pyronite",
        homeworld = "Pyros",
        era = SeriesEra.CLASSIC,
        role = AlienRole.BLASTER,
        archetype = ModelArchetype.FLAME,
        specialType = SpecialEffectType.FIREBALL,
        colors = AlienColorProfile(
            primaryHex = 0xFFCC3311, secondaryHex = 0xFF2B1410, accentHex = 0xFFFFB800,
            eyeHex = 0xFFFFF280, energyHex = 0xFFFF7A18, hasFlameCrown = true, bodyScale = 1.02f
        ),
        voice = VoiceProfile(
            "Heatblast", 0.92f, 1.05f,
            "Heatblast! Time to turn up the heat!",
            "Solar flare coming through!",
            "Too hot to handle!",
            "I generate intense plasma heat from my volcanic core. Stay back if you don't want to get toasted."
        ),
        strength = 72, speed = 74, energy = 94, defense = 68, intellect = 64,
        baseHp = 115, baseDamage = 20, moveSpeed = 6.2f, unlockCost = 0,
        lore = "Born on the star-like world of Pyros, Pyronites are living magma encased in cooled volcanic rock. Heatblast was Ben's very first transformation and can ignite firestorms, ride flame jets, and launch concentrated plasma spheres.",
        weaknesses = "Extreme water immersion or ice extinguishes his thermal output.",
        abilities = abilities("heatblast", "Magma Punch", "Fiery 3-hit volcanic strike", "Pyro Fireball", "Hurls blazing plasma orbs", "Supernova Burst", "Ignites a scorching radial firestorm", "Thermal Aura", "Bonus energy regen & burn resistance", 100)
    ),
    AlienDefinition(
        id = "wildmutt",
        name = "Wildmutt",
        species = "Vulpimancer",
        homeworld = "Vulpin",
        era = SeriesEra.CLASSIC,
        role = AlienRole.BRAWLER,
        archetype = ModelArchetype.QUADRUPED,
        specialType = SpecialEffectType.SHOCKWAVE_SLAM,
        colors = AlienColorProfile(
            primaryHex = 0xFFE67E22, secondaryHex = 0xFF8C3B0C, accentHex = 0xFFFFC166,
            eyeHex = 0xFF202020, energyHex = 0xFFFF9F43, bodyScale = 0.92f, widthScale = 1.25f, hasTail = true
        ),
        voice = VoiceProfile(
            "Wildmutt", 0.65f, 1.2f,
            "Grrrr! Wildmutt tracks every target!",
            "Feral pounce!",
            "Alpha predator victory!",
            "Vulpimancers have no eyes, yet our neck gills map the entire arena in sharp sensory bursts."
        ),
        strength = 80, speed = 88, energy = 40, defense = 72, intellect = 52,
        baseHp = 122, baseDamage = 21, moveSpeed = 7.4f, unlockCost = 0,
        lore = "A blind yet astonishingly perceptive beast from the toxic wilds of Vulpin. Wildmutt relies on ultrasonic gill-radar and razor-sharp instincts to pounce through ambushes before villains even react.",
        weaknesses = "Heavy sonic disruption overwhelms his directional gill sensors.",
        abilities = abilities("wildmutt", "Claw Rend", "Ferocious quadrupedal slash chain", "Quill Pounce", "Leaping shockwave takedown", "Primal Rampage", "Unstoppable beast fury combo", "Gill Radar", "Increased crit chance & dodge speed", 100)
    ),
    AlienDefinition(
        id = "diamondhead",
        name = "Diamondhead",
        species = "Petrosapien",
        homeworld = "Petropia",
        era = SeriesEra.CLASSIC,
        role = AlienRole.TANK,
        archetype = ModelArchetype.CRYSTAL,
        specialType = SpecialEffectType.CRYSTAL_VOLLEY,
        colors = AlienColorProfile(
            primaryHex = 0xFF2FE8C7, secondaryHex = 0xFF0D1412, accentHex = 0xFFA3FFF0,
            eyeHex = 0xFF2EF56A, energyHex = 0xFF00F0D2, hasCrystals = true, hasShellOrArmor = true, bodyScale = 1.12f, widthScale = 1.12f
        ),
        voice = VoiceProfile(
            "Diamondhead", 0.78f, 0.96f,
            "Diamondhead! Shatterproof and ready!",
            "Crystal barrage!",
            "Unbreakable!",
            "My silicon-based crystal body reflects energy beams and grows razor shards on command."
        ),
        strength = 84, speed = 64, energy = 82, defense = 96, intellect = 72,
        baseHp = 148, baseDamage = 22, moveSpeed = 5.8f, unlockCost = 0,
        lore = "Forged from ultra-dense organic diamond, Petrosapiens stand among the sturdiest warriors in the galaxy. Diamondhead shapes crystalline blades, barriers, and projectile storms directly from his limbs.",
        weaknesses = "Harmonic sonic vibrations can fracture his crystalline lattice.",
        abilities = abilities("diamondhead", "Crystal Blade", "Arm-blade cleave with high poise", "Shard Volley", "Fires piercing emerald diamond spikes", "Petropia Spire", "Erupts giant crystal pillars around foes", "Prism Armor", "Reduces incoming damage sharply", 100)
    ),
    AlienDefinition(
        id = "xlr8",
        name = "XLR8",
        species = "Kineceleran",
        homeworld = "Kinet",
        era = SeriesEra.CLASSIC,
        role = AlienRole.SPEEDSTER,
        archetype = ModelArchetype.SPEEDSTER,
        specialType = SpecialEffectType.LIGHTNING_DASH,
        colors = AlienColorProfile(
            primaryHex = 0xFF1E90FF, secondaryHex = 0xFF101824, accentHex = 0xFF39D2FF,
            eyeHex = 0xFF2EF56A, energyHex = 0xFF00D4FF, hasTail = true, hasHorns = true, bodyScale = 1.0f, widthScale = 0.86f
        ),
        voice = VoiceProfile(
            "XLR8", 1.18f, 1.32f,
            "XLR8! Blink and you'll miss me!",
            "Hyper dash strike!",
            "Record time! Too easy!",
            "Friction balls under my feet accelerate me past five hundred miles per hour in a heartbeat."
        ),
        strength = 62, speed = 100, energy = 68, defense = 55, intellect = 78,
        baseHp = 102, baseDamage = 18, moveSpeed = 8.9f, unlockCost = 0,
        lore = "Hailing from the hyper-storm planet Kinet, Kinecelerans experience life at blinding velocity. With retractable visor plating and ball-bearing feet, XLR8 turns entire battlefields into vortexes.",
        weaknesses = "Low-friction ice or magnetic snares disrupt his momentum.",
        abilities = abilities("xlr8", "Velocity Jab", "Rapid multi-hit lightning punches", "Sonic Rush", "High-speed piercing dash through lines", "Cyclone Vortex", "Spins a tornado dragging nearby foes", "Kinetic Flow", "Extended dodge frames & faster cooldowns", 100)
    ),
    AlienDefinition(
        id = "greymatter",
        name = "Grey Matter",
        species = "Galvan",
        homeworld = "Galvan Prime",
        era = SeriesEra.CLASSIC,
        role = AlienRole.TECH,
        archetype = ModelArchetype.SMALL_TECH,
        specialType = SpecialEffectType.ENERGY_BEAM,
        colors = AlienColorProfile(
            primaryHex = 0xFF9BA8A3, secondaryHex = 0xFF1B2420, accentHex = 0xFF2EF56A,
            eyeHex = 0xFF8CFF2E, energyHex = 0xFF2EF56A, bodyScale = 0.62f, headScale = 1.45f
        ),
        voice = VoiceProfile(
            "Grey Matter", 1.55f, 1.25f,
            "Grey Matter! Brains beat brawn!",
            "Precision overload!",
            "Calculated victory!",
            "Never underestimate a Galvan. Our neural density outperforms entire planetary supercomputers."
        ),
        strength = 28, speed = 82, energy = 74, defense = 42, intellect = 100,
        baseHp = 90, baseDamage = 15, moveSpeed = 7.2f, unlockCost = 0,
        lore = "From the technological pinnacle of Galvan Prime comes Grey Matter, tiny in stature yet towering in intellect. He weaponizes smart-drones, pinpoint micro-lasers, and brilliant tactical counters.",
        weaknesses = "Direct heavy blows threaten his tiny frame if caught standing still.",
        abilities = abilities("greymatter", "Pulse Zap", "Smart tactical shock jab", "Galvan Laser", "High-crit precision beam burst", "Omni-Overclock", "Boosts crit damage and drains shields", "Genius Protocol", "Bonus coin & XP gain on clears", 100)
    ),
    AlienDefinition(
        id = "fourarms",
        name = "Four Arms",
        species = "Tetramand",
        homeworld = "Khoros",
        era = SeriesEra.CLASSIC,
        role = AlienRole.BRAWLER,
        archetype = ModelArchetype.FOUR_ARMS,
        specialType = SpecialEffectType.SHOCKWAVE_SLAM,
        colors = AlienColorProfile(
            primaryHex = 0xFFD92B3A, secondaryHex = 0xFF181C1A, accentHex = 0xFFF5F5F5,
            eyeHex = 0xFF8CFF2E, energyHex = 0xFFFF4D6D, bodyScale = 1.22f, widthScale = 1.28f, extraArms = true
        ),
        voice = VoiceProfile(
            "Four Arms", 0.58f, 0.90f,
            "Four Arms! Double the fists, quadruple the pain!",
            "Sonic thunderclap!",
            "That's how a Tetramand gets it done!",
            "With four armored arms and dense Khoros muscle, a single clap creates a city-shaking shockwave."
        ),
        strength = 98, speed = 58, energy = 52, defense = 90, intellect = 56,
        baseHp = 155, baseDamage = 26, moveSpeed = 5.4f, unlockCost = 0,
        lore = "A twelve-foot crimson powerhouse from the warrior desert world of Khoros. Four Arms overwhelms villains with unstoppable grapples, thunderous four-hand slams, and colossal leaps.",
        weaknesses = "Slower turning speed against agile aerial targets.",
        abilities = abilities("fourarms", "Quad Smash", "Heavy four-armed sweeping combo", "Thunderclap", "Wide radial kinetic shockwave", "Meteor Slam", "Soars up and crushes the arena floor", "Titan Hide", "Huge max HP & stagger immunity", 100)
    ),
    AlienDefinition(
        id = "stinkfly",
        name = "Stinkfly",
        species = "Lepidopterran",
        homeworld = "Lepidopterra",
        era = SeriesEra.CLASSIC,
        role = AlienRole.BLASTER,
        archetype = ModelArchetype.INSECTOID,
        specialType = SpecialEffectType.ACID_SPLASH,
        colors = AlienColorProfile(
            primaryHex = 0xFF7FA63C, secondaryHex = 0xFF1B2418, accentHex = 0xFFDDF59A,
            eyeHex = 0xFFFF7A18, energyHex = 0xFF9BE62E, hasWings = true, hasTail = true, floatHeight = 0.55f
        ),
        voice = VoiceProfile(
            "Stinkfly", 1.22f, 1.15f,
            "Stinkfly! Coming in hot from above!",
            "Slime barrage!",
            "Smells like victory!",
            "My aerial wings carry me over traps while my eyestalks launch sticky, armor-melting slime."
        ),
        strength = 58, speed = 84, energy = 76, defense = 58, intellect = 62,
        baseHp = 108, baseDamage = 17, moveSpeed = 7.1f, unlockCost = 0,
        lore = "An acrobatic insectoid flyer from the swampy canopy of Lepidopterra. Stinkfly hovers safely above melee strikes and coats adversaries in pressurized bio-adhesive slime.",
        weaknesses = "Heavy water soaks his translucent wings and grounds flight.",
        abilities = abilities("stinkfly", "Stinger Whip", "Rapid tail-blade strikes", "Bio-Slime Glob", "Corrosive goo volley that slows foes", "Swamp Tempest", "Aerial ring of acid bursts", "Hover Evade", "Faster recovery & glide dodge", 100)
    ),
    AlienDefinition(
        id = "ripjaws",
        name = "Ripjaws",
        species = "Piscciss Volann",
        homeworld = "Piscciss",
        era = SeriesEra.CLASSIC,
        role = AlienRole.BRAWLER,
        archetype = ModelArchetype.AQUATIC,
        specialType = SpecialEffectType.ICE_NOVA,
        colors = AlienColorProfile(
            primaryHex = 0xFF6B8E7B, secondaryHex = 0xFF1E2926, accentHex = 0xFFD9F2E6,
            eyeHex = 0xFF8CFF2E, energyHex = 0xFF2EF5C6, hasTail = true, hasHorns = true, bodyScale = 1.05f
        ),
        voice = VoiceProfile(
            "Ripjaws", 0.72f, 1.02f,
            "Ripjaws! Time to bite back!",
            "Abyssal crunch!",
            "Straight from the deep!",
            "These steel-shearing jaws can chew through submarine hulls without breaking a tooth."
        ),
        strength = 86, speed = 72, energy = 48, defense = 74, intellect = 58,
        baseHp = 128, baseDamage = 24, moveSpeed = 6.5f, unlockCost = 0,
        lore = "Native to the crushing abyssal waters of Piscciss, Ripjaws wields unbreakable metallic jaws, razor claws, and a bioluminescent lure that disorients foes in darkness.",
        weaknesses = "Dry desert heat drains his stamina faster than ocean arenas.",
        abilities = abilities("ripjaws", "Steel Bite", "High-impact rending slash", "Tidal Wave", "Sweeping pressurized water shock", "Maelstrom Jaws", "Spinning abyssal bite storm", "Deep Resilience", "Bonus HP pickup healing", 100)
    ),
    AlienDefinition(
        id = "upgrade",
        name = "Upgrade",
        species = "Galvanic Mechamorph",
        homeworld = "Galvan B",
        era = SeriesEra.CLASSIC,
        role = AlienRole.TECH,
        archetype = ModelArchetype.SLIME,
        specialType = SpecialEffectType.ENERGY_BEAM,
        colors = AlienColorProfile(
            primaryHex = 0xFF121816, secondaryHex = 0xFF0A0D0C, accentHex = 0xFF2EF56A,
            eyeHex = 0xFF2EF56A, energyHex = 0xFF2EF56A, hasHoverRing = true, bodyScale = 1.02f
        ),
        voice = VoiceProfile(
            "Upgrade", 1.08f, 1.12f,
            "Upgrade! Systems synchronized!",
            "Optic plasma beam!",
            "Optimal efficiency achieved!",
            "My liquid-metal nanites merge with any technology to overclock weapons beyond factory limits."
        ),
        strength = 68, speed = 76, energy = 90, defense = 74, intellect = 92,
        baseHp = 118, baseDamage = 19, moveSpeed = 6.6f, unlockCost = 0,
        lore = "A living matrix of Galvan nanites forged on the moon Galvan B. Upgrade reshapes himself seamlessly around tech, firing potent green optic beams while shrugging off physical impacts.",
        weaknesses = "Strong electromagnetic pulses briefly scramble his nanite cohesion.",
        abilities = abilities("upgrade", "Nanite Whip", "Morphing liquid-metal strike", "Optic Beam", "Piercing emerald laser burst", "System Hijack", "Electromagnetic wave damaging all bots", "Auto-Repair", "Gradually regenerates HP in combat", 100)
    ),
    AlienDefinition(
        id = "ghostfreak",
        name = "Ghostfreak",
        species = "Ectonurite",
        homeworld = "Anur Phaetos",
        era = SeriesEra.CLASSIC,
        role = AlienRole.MYSTIC,
        archetype = ModelArchetype.SPECTER,
        specialType = SpecialEffectType.SHADOW_SURGE,
        colors = AlienColorProfile(
            primaryHex = 0xFFC5CCD1, secondaryHex = 0xFF23202E, accentHex = 0xFFA855F7,
            eyeHex = 0xFFFF385C, energyHex = 0xFFC084FC, hasTail = true, floatHeight = 0.6f
        ),
        voice = VoiceProfile(
            "Ghostfreak", 0.56f, 0.85f,
            "Ghostfreak... you can't stop what you can't touch.",
            "Spectral terror!",
            "Shadows always prevail...",
            "Ectonurite consciousness lives within every strand of DNA, phasing through armor and light alike."
        ),
        strength = 70, speed = 80, energy = 88, defense = 66, intellect = 82,
        baseHp = 112, baseDamage = 21, moveSpeed = 6.9f, unlockCost = 0,
        lore = "Shrouded in swirling ectoplasmic mist from Anur Phaetos, Ghostfreak slips between physical planes, unleashing ghostly tendrils and chilling psychic dread.",
        weaknesses = "Intense pure sunlight weakens his outer protective shroud.",
        abilities = abilities("ghostfreak", "Phantom Claw", "Intangible shadow swipe", "Shadow Surge", "Dark wave that fears and damages", "Anur Eclipse", "Massive ghostly tentacle storm", "Phase Shift", "Chance to completely phase through hits", 100)
    )
)

val ALIEN_FORCE_ALIENS: List<AlienDefinition> = listOf(
    AlienDefinition(
        id = "swampfire",
        name = "Swampfire",
        species = "Methanosian",
        homeworld = "Methanos",
        era = SeriesEra.ALIEN_FORCE,
        role = AlienRole.BLASTER,
        archetype = ModelArchetype.FLAME,
        specialType = SpecialEffectType.FIREBALL,
        colors = AlienColorProfile(
            primaryHex = 0xFF2E8B57, secondaryHex = 0xFF291C12, accentHex = 0xFFFF6D2E,
            eyeHex = 0xFFFFD426, energyHex = 0xFFFF6D2E, hasFlameCrown = true, bodyScale = 1.06f
        ),
        voice = VoiceProfile(
            "Swampfire", 0.84f, 0.98f,
            "Swampfire! Let's light up the night!",
            "Methane inferno!",
            "Roots run deep!",
            "I blend regenerating plant matter with explosive methane flames for relentless offense and healing."
        ),
        strength = 82, speed = 68, energy = 88, defense = 82, intellect = 70,
        baseHp = 132, baseDamage = 22, moveSpeed = 6.1f, unlockCost = 180,
        lore = "The signature powerhouse of Ben's Alien Force era. Swampfire regenerates instantly from heavy damage while blasting roaring streams of ignitable swamp gas.",
        weaknesses = "Cryogenic blasts slow his cellular plant regeneration.",
        abilities = abilities("swampfire", "Vine Slam", "Heavy root-whip punch chain", "Methane Blast", "Explosive green-orange fire volley", "Blossomed Inferno", "Giant burning vine shockwave", "Regeneration", "Strong continuous HP recovery", 140)
    ),
    AlienDefinition(
        id = "echoecho",
        name = "Echo Echo",
        species = "Sonorosian",
        homeworld = "Sonorosia",
        era = SeriesEra.ALIEN_FORCE,
        role = AlienRole.TECH,
        archetype = ModelArchetype.SMALL_TECH,
        specialType = SpecialEffectType.SONIC_BLAST,
        colors = AlienColorProfile(
            primaryHex = 0xFFE6EDF0, secondaryHex = 0xFF1F2B2E, accentHex = 0xFF00E5C3,
            eyeHex = 0xFF2EF56A, energyHex = 0xFF00E5C3, bodyScale = 0.78f, headScale = 1.18f
        ),
        voice = VoiceProfile(
            "Echo Echo", 1.38f, 1.18f,
            "Echo Echo! Ready to make some noise!",
            "Wall of sound!",
            "Loud and clear!",
            "Living sound waves inside a silicone shell allow me to duplicate and overwhelm enemies acoustically."
        ),
        strength = 54, speed = 78, energy = 92, defense = 58, intellect = 80,
        baseHp = 104, baseDamage = 19, moveSpeed = 6.9f, unlockCost = 180,
        lore = "A compact amplifier of living acoustics from Sonorosia. Echo Echo multiplies tactical pressure with shattering sonic rings that stun heavy bosses.",
        weaknesses = "Vacuum chambers prevent sound wave propagation.",
        abilities = abilities("echoecho", "Sonic Pulse", "Fast acoustic knockback punches", "Feedback Scream", "Cone of shattering sound rings", "Wall of Sound", "Deafening 360-degree resonance nova", "Harmonic Split", "Boosts special damage & cooldowns", 140)
    ),
    AlienDefinition(
        id = "humungousaur",
        name = "Humungousaur",
        species = "Vaxasaurian",
        homeworld = "Terradino",
        era = SeriesEra.ALIEN_FORCE,
        role = AlienRole.TANK,
        archetype = ModelArchetype.BRUTE,
        specialType = SpecialEffectType.SHOCKWAVE_SLAM,
        colors = AlienColorProfile(
            primaryHex = 0xFF9E6B40, secondaryHex = 0xFF4D3421, accentHex = 0xFFD9B38C,
            eyeHex = 0xFF2EF56A, energyHex = 0xFFFFB300, hasTail = true, hasShellOrArmor = true, bodyScale = 1.28f, widthScale = 1.32f
        ),
        voice = VoiceProfile(
            "Humungousaur", 0.50f, 0.88f,
            "Humungousaur! Let's shake the ground!",
            "Earthquake smash!",
            "Nobody messes with the big guy!",
            "From Terradino, I can scale up to sixty feet tall and toss armored warships like pebbles."
        ),
        strength = 100, speed = 48, energy = 45, defense = 96, intellect = 58,
        baseHp = 175, baseDamage = 28, moveSpeed = 5.0f, unlockCost = 200,
        lore = "The towering Vaxasaurian bruiser whose sheer density turns every punch into a seismic tremor. Humungousaur grows tougher the longer the battle rages.",
        weaknesses = "Electric shocks penetrate his thick armored hide.",
        abilities = abilities("humungousaur", "Dino Cleave", "Colossal fist & tail smash", "Ground Pound", "Cracks the arena with seismic force", "Titan Growth", "Grows giant for massive AoE shockwaves", "Vaxasaur Hide", "Enormous HP & defense boost", 150)
    ),
    AlienDefinition(
        id = "jetray",
        name = "Jetray",
        species = "Aerophibian",
        homeworld = "Aeropela",
        era = SeriesEra.ALIEN_FORCE,
        role = AlienRole.SPEEDSTER,
        archetype = ModelArchetype.WINGED,
        specialType = SpecialEffectType.ENERGY_BEAM,
        colors = AlienColorProfile(
            primaryHex = 0xFFD92638, secondaryHex = 0xFF1A1416, accentHex = 0xFFFFD426,
            eyeHex = 0xFF2EF56A, energyHex = 0xFF2EF56A, hasWings = true, hasTail = true, floatHeight = 0.65f
        ),
        voice = VoiceProfile(
            "Jetray", 1.05f, 1.22f,
            "Jetray! Breaking the sound barrier!",
            "Neuroshock blast!",
            "Warp speed win!",
            "Faster than light in hyperspace, I bombard villains with rapid neuroshock beams from eyes and tail."
        ),
        strength = 62, speed = 99, energy = 88, defense = 58, intellect = 72,
        baseHp = 108, baseDamage = 20, moveSpeed = 8.6f, unlockCost = 200,
        lore = "A crimson manta-ray speedster built to soar across galaxies and dive into ocean trenches equally well, firing blinding green neuroshock rays.",
        weaknesses = "Tight enclosed spaces hinder his supersonic turning radius.",
        abilities = abilities("jetray", "Wing Slash", "Aerial crimson dive strike", "Neuroshock", "Rapid twin laser bolts", "Hyperspace Raid", "Light-speed beam carpet sweep", "Supersonic", "Blazing speed & dodge cooldown cut", 150)
    ),
    AlienDefinition(
        id = "bigchill",
        name = "Big Chill",
        species = "Necrofriggian",
        homeworld = "Kylmyys",
        era = SeriesEra.ALIEN_FORCE,
        role = AlienRole.MYSTIC,
        archetype = ModelArchetype.WINGED,
        specialType = SpecialEffectType.ICE_NOVA,
        colors = AlienColorProfile(
            primaryHex = 0xFF3A7CA5, secondaryHex = 0xFF10202E, accentHex = 0xFF9BE7FF,
            eyeHex = 0xFF2EF56A, energyHex = 0xFF66E3FF, hasWings = true, hasHorns = true, floatHeight = 0.55f
        ),
        voice = VoiceProfile(
            "Big Chill", 0.68f, 0.90f,
            "Big Chill... feel the frost.",
            "Absolute zero!",
            "Stay frosty.",
            "I phase through solid walls and drop surrounding temperatures below freezing in seconds."
        ),
        strength = 66, speed = 78, energy = 90, defense = 72, intellect = 76,
        baseHp = 120, baseDamage = 21, moveSpeed = 6.9f, unlockCost = 220,
        lore = "A ghostly moth-like entity from the frozen world of Kylmyys. Big Chill drifts seamlessly over hazards and encases enemies inside sparkling glaciers.",
        weaknesses = "Hypersonic electricity disrupts his intangible frost cloak.",
        abilities = abilities("bigchill", "Frost Swipe", "Icy claw attack that chills targets", "Cryo Breath", "Freezing cone slowing entire waves", "Blizzard Nova", "Phases out then shatters the arena in ice", "Intangible Cloak", "Enhanced evasion & cryo resistance", 150)
    ),
    AlienDefinition(
        id = "chromastone",
        name = "Chromastone",
        species = "Crystalsapien",
        homeworld = "Petropia",
        era = SeriesEra.ALIEN_FORCE,
        role = AlienRole.TANK,
        archetype = ModelArchetype.CRYSTAL,
        specialType = SpecialEffectType.ENERGY_BEAM,
        colors = AlienColorProfile(
            primaryHex = 0xFF392B58, secondaryHex = 0xFF181424, accentHex = 0xFFFF3EA5,
            eyeHex = 0xFF2EF56A, energyHex = 0xFFFF4FD8, hasCrystals = true, hasHorns = true, bodyScale = 1.08f
        ),
        voice = VoiceProfile(
            "Chromastone", 0.80f, 0.96f,
            "Chromastone! Let's refract some justice!",
            "Ultraviolet beam!",
            "Shining bright!",
            "A unique guardian crystal body lets me absorb incoming energy and redirect it as prismatic lasers."
        ),
        strength = 80, speed = 70, energy = 96, defense = 90, intellect = 76,
        baseHp = 140, baseDamage = 23, moveSpeed = 6.2f, unlockCost = 240,
        lore = "The lone Crystalsapien savior of Petropia. Chromastone drinks in plasma fire, lightning, and mana only to fire them back as dazzling ultraviolet torrents.",
        weaknesses = "Overloaded power absorption can temporarily stun his core.",
        abilities = abilities("chromastone", "Prism Punch", "Radiant crystal heavy strike", "Spectrum Ray", "High-velocity rainbow beam blast", "Super Prism", "Absorbs energy & unleashes radiant pulse", "Energy Conduit", "Restores energy whenever struck", 160)
    ),
    AlienDefinition(
        id = "brainstorm",
        name = "Brainstorm",
        species = "Cerebrocrustacean",
        homeworld = "Encephalonus IV",
        era = SeriesEra.ALIEN_FORCE,
        role = AlienRole.TECH,
        archetype = ModelArchetype.INSECTOID,
        specialType = SpecialEffectType.LIGHTNING_DASH,
        colors = AlienColorProfile(
            primaryHex = 0xFFC97B36, secondaryHex = 0xFF4F2B0D, accentHex = 0xFFFFE066,
            eyeHex = 0xFF2EF56A, energyHex = 0xFF5CE1FF, hasShellOrArmor = true, extraArms = true, headScale = 1.32f
        ),
        voice = VoiceProfile(
            "Brainstorm", 0.90f, 1.08f,
            "Brainstorm! Prepare for superior intellect!",
            "Electrokinetic discharge!",
            "I use the term 'victory' quite precisely!",
            "My armored carapace conceals a hyper-evolved brain radiating one nonillion volts of precision lightning."
        ),
        strength = 60, speed = 68, energy = 92, defense = 80, intellect = 99,
        baseHp = 118, baseDamage = 21, moveSpeed = 6.1f, unlockCost = 220,
        lore = "An aristocratic crustacean mastermind who treats combat as a grand chess match, projecting crackling shields and telekinetic arcs directly from his open cranial plates.",
        weaknesses = "Water short-circuits his unshielded cranial discharges.",
        abilities = abilities("brainstorm", "Pincer Shock", "Charged claw double-strike", "Arc Lightning", "Chain bolt bouncing between enemies", "Neural Storm", "Calls down precision storm strikes", "Force Shell", "Electrified damage reflection shield", 150)
    ),
    AlienDefinition(
        id = "spidermonkey",
        name = "Spidermonkey",
        species = "Arachnichimp",
        homeworld = "Aranhaschimmia",
        era = SeriesEra.ALIEN_FORCE,
        role = AlienRole.SPEEDSTER,
        archetype = ModelArchetype.FOUR_ARMS,
        specialType = SpecialEffectType.ACID_SPLASH,
        colors = AlienColorProfile(
            primaryHex = 0xFF2855B8, secondaryHex = 0xFF101F47, accentHex = 0xFF7CA7FF,
            eyeHex = 0xFF2EF56A, energyHex = 0xFF8CD3FF, hasTail = true, extraArms = true, bodyScale = 0.88f
        ),
        voice = VoiceProfile(
            "Spidermonkey", 1.24f, 1.20f,
            "Spidermonkey! Time to swing into action!",
            "Web snare!",
            "All wrapped up!",
            "Six agile limbs and steel-strong webbing keep me swinging circles around heavy villains."
        ),
        strength = 64, speed = 94, energy = 58, defense = 60, intellect = 74,
        baseHp = 108, baseDamage = 19, moveSpeed = 8.1f, unlockCost = 200,
        lore = "A playful four-armed simian acrobat whose unbreakable web cables immobilize entire squads in mid-air before rapid-fire kick combos finish the job.",
        weaknesses = "Sharp blades or intense fire burn through his webbing.",
        abilities = abilities("spidermonkey", "Acrobat Flurry", "Four-arm spinning kick combo", "Web Shot", "Immobilizes and slows foes in silk", "Arachnid Cage", "Traps the wave in explosive web rings", "Spring Reflex", "Higher jump & lower dodge cost", 140)
    ),
    AlienDefinition(
        id = "goop",
        name = "Goop",
        species = "Polymorph",
        homeworld = "Viscosia",
        era = SeriesEra.ALIEN_FORCE,
        role = AlienRole.TANK,
        archetype = ModelArchetype.SLIME,
        specialType = SpecialEffectType.ACID_SPLASH,
        colors = AlienColorProfile(
            primaryHex = 0xFF42F563, secondaryHex = 0xFF105921, accentHex = 0xFFB9FFC4,
            eyeHex = 0xFF14381E, energyHex = 0xFF42F563, hasHoverRing = true, floatHeight = 0.25f
        ),
        voice = VoiceProfile(
            "Goop", 1.32f, 1.16f,
            "Goop! Slippery when angry!",
            "Acid wave!",
            "Can't punch a puddle!",
            "A miniature anti-gravity projector lets my living gelatinous body bounce off impacts effortlessly."
        ),
        strength = 60, speed = 78, energy = 80, defense = 84, intellect = 68,
        baseHp = 124, baseDamage = 18, moveSpeed = 6.9f, unlockCost = 220,
        lore = "Controlled by an orbiting anti-gravity disc, Goop flows smoothly around armor seams and alters his pH at will to dissolve reinforced enemy drones.",
        weaknesses = "Targeted disruptions to his hovering projector momentarily immobilize him.",
        abilities = abilities("goop", "Elastic Whip", "Stretching slime combo sweep", "Acid Splash", "Melting emerald puddles across floor", "Viscosia Tsunami", "Massive bouncing acidic vortex", "Fluid Form", "Reduces melee damage taken", 150)
    ),
    AlienDefinition(
        id = "alienx",
        name = "Alien X",
        species = "Celestialsapien",
        homeworld = "Forge of Creation",
        era = SeriesEra.ALIEN_FORCE,
        role = AlienRole.MYSTIC,
        archetype = ModelArchetype.HUMANOID,
        specialType = SpecialEffectType.COSMIC_JUDGMENT,
        colors = AlienColorProfile(
            primaryHex = 0xFF0A0A14, secondaryHex = 0xFF1C1430, accentHex = 0xFFFFFFFF,
            eyeHex = 0xFF2EF56A, energyHex = 0xFFA855F7, hasHorns = true, hasHoverRing = true, bodyScale = 1.14f, floatHeight = 0.2f
        ),
        voice = VoiceProfile(
            "Alien X", 0.62f, 0.80f,
            "Alien X. Motion carried: victory.",
            "Reality bends.",
            "The cosmos is restored.",
            "Born outside the universe in the Forge of Creation, Celestialsapiens rewrite space, time, and matter by consensus."
        ),
        strength = 100, speed = 96, energy = 100, defense = 100, intellect = 100,
        baseHp = 165, baseDamage = 30, moveSpeed = 7.4f, unlockCost = 650,
        lore = "A living pocket of starlight and cosmic infinity. Alien X stands at the absolute apex of the Omnitrix catalog—an omnipotent entity capable of reversing destruction itself.",
        weaknesses = "Requires harmony between its decisive personalities to unleash full force.",
        abilities = abilities("alienx", "Starlight Strike", "Warp-space reality shattering blows", "Gravity Tear", "Rips open a collapsing nebula rift", "Cosmic Judgment", "Rewrites the battlefield with pure starlight", "Omnipotence", "Huge bonus to all combat stats", 260)
    )
)
