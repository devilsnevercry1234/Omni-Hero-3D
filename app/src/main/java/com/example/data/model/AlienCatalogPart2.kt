package com.example.data.model

private fun abilitiesU(
    id: String,
    strike: String,
    strikeDesc: String,
    special: String,
    specialDesc: String,
    ultimate: String,
    ultimateDesc: String,
    passive: String,
    passiveDesc: String,
    baseCost: Int = 160
): List<AbilityDef> = listOf(
    AbilityDef("${id}_0", 0, strike, strikeDesc, baseCost, 5),
    AbilityDef("${id}_1", 1, special, specialDesc, baseCost + 50, 5),
    AbilityDef("${id}_2", 2, ultimate, ultimateDesc, baseCost + 160, 5),
    AbilityDef("${id}_3", 3, passive, passiveDesc, baseCost + 110, 5)
)

val ULTIMATE_ALIENS: List<AlienDefinition> = listOf(
    AlienDefinition(
        id = "rath",
        name = "Rath",
        species = "Appoplexian",
        homeworld = "Appoplexia",
        era = SeriesEra.ULTIMATE_ALIEN,
        role = AlienRole.BRAWLER,
        archetype = ModelArchetype.BRUTE,
        specialType = SpecialEffectType.SHOCKWAVE_SLAM,
        colors = AlienColorProfile(
            primaryHex = 0xFFFF7A1F, secondaryHex = 0xFF1A1412, accentHex = 0xFFFFF5E6,
            eyeHex = 0xFF2EF56A, energyHex = 0xFFFF5500, hasTail = true, hasHorns = true, bodyScale = 1.15f, widthScale = 1.22f
        ),
        voice = VoiceProfile(
            "Rath", 0.54f, 1.14f,
            "Let me tell you something! Rath is here!",
            "Rath power slam!",
            "Nobody beats Rath!",
            "Appoplexians are pure roaring muscle and zero hesitation—let me tell you something, it works!"
        ),
        strength = 94, speed = 76, energy = 44, defense = 88, intellect = 40,
        baseHp = 148, baseDamage = 26, moveSpeed = 6.6f, unlockCost = 280,
        lore = "A fearless, hot-tempered tiger warrior from Appoplexia with retractable knuckle claws and unmatched wrestling bravado.",
        weaknesses = "His explosive temper often overrides cautious battle tactics.",
        abilities = abilitiesU("rath", "Knuckle Claw", "Wild lunging claw barrage", "Sirius Drop", "Suplex shockwave shattering ground", "Fury Roar", "Enraged whirlwind slicing all nearby", "Unstoppable Pride", "More damage when below half HP")
    ),
    AlienDefinition(
        id = "lodestar",
        name = "Lodestar",
        species = "Biosovortian",
        homeworld = "Attrac",
        era = SeriesEra.ULTIMATE_ALIEN,
        role = AlienRole.MYSTIC,
        archetype = ModelArchetype.MECHANICAL,
        specialType = SpecialEffectType.GRAVITY_PULL,
        colors = AlienColorProfile(
            primaryHex = 0xFF2B2D33, secondaryHex = 0xFF15161A, accentHex = 0xFFE5C100,
            eyeHex = 0xFF2EF56A, energyHex = 0xFFFFE047, hasHoverRing = true, hasHorns = true, bodyScale = 1.06f
        ),
        voice = VoiceProfile(
            "Lodestar", 0.78f, 0.94f,
            "Lodestar! Things are getting attractive!",
            "Magnetic pull!",
            "Totally polarized!",
            "My floating metallic head hovers between magnetic shoulders while controlling all ferrous matter."
        ),
        strength = 72, speed = 64, energy = 90, defense = 86, intellect = 76,
        baseHp = 132, baseDamage = 20, moveSpeed = 6.0f, unlockCost = 280,
        lore = "A golden-plated master of electromagnetism whose claws drag robotic foes together and deflect projectiles straight back.",
        weaknesses = "Non-metallic organic foes bypass his direct magnetic grip.",
        abilities = abilitiesU("lodestar", "Flux Claw", "Magnetic repulsion claw combos", "Polarity Pull", "Drags enemies into a crushing vortex", "Mag-Storm", "Pulses golden magnetic shockwaves", "Metal Rebuild", "Regenerates when deflecting damage")
    ),
    AlienDefinition(
        id = "waterhazard",
        name = "Water Hazard",
        species = "Orishan",
        homeworld = "Kiusana",
        era = SeriesEra.ULTIMATE_ALIEN,
        role = AlienRole.TANK,
        archetype = ModelArchetype.AQUATIC,
        specialType = SpecialEffectType.ICE_NOVA,
        colors = AlienColorProfile(
            primaryHex = 0xFFC42733, secondaryHex = 0xFF471117, accentHex = 0xFFD9E6EE,
            eyeHex = 0xFF2EF56A, energyHex = 0xFF33CFFF, hasShellOrArmor = true, bodyScale = 1.08f
        ),
        voice = VoiceProfile(
            "Water Hazard", 0.76f, 1.00f,
            "Water Hazard! Make a splash!",
            "Hydro cannon!",
            "Washed out!",
            "Protected by an Orishan armored exoskeleton, I synthesize endless pressurized water from thin air."
        ),
        strength = 76, speed = 66, energy = 86, defense = 92, intellect = 74,
        baseHp = 142, baseDamage = 21, moveSpeed = 6.1f, unlockCost = 280,
        lore = "One of the five Andromeda aliens unlocked in the Ultimate era. Water Hazard wields nearly impenetrable crimson carapace plating and blistering hydro jets.",
        weaknesses = "Heavy cold snaps can freeze his pressurized hand vents.",
        abilities = abilitiesU("waterhazard", "Hydro Whip", "High-pressure water lash combo", "Geyser Jet", "Blasts knockback water streams", "Riptide Surge", "Whirling armored tidal dome", "Shell Plating", "High armor reduction & fire immunity")
    ),
    AlienDefinition(
        id = "ampfibian",
        name = "AmpFibian",
        species = "Amperi",
        homeworld = "Tesslos",
        era = SeriesEra.ULTIMATE_ALIEN,
        role = AlienRole.MYSTIC,
        archetype = ModelArchetype.SPECTER,
        specialType = SpecialEffectType.LIGHTNING_DASH,
        colors = AlienColorProfile(
            primaryHex = 0xFF248EFF, secondaryHex = 0xFF0E2959, accentHex = 0xFFB8EAFF,
            eyeHex = 0xFF2EF56A, energyHex = 0xFF5CE1FF, hasTail = true, hasHoverRing = true, floatHeight = 0.65f
        ),
        voice = VoiceProfile(
            "AmpFibian", 1.12f, 1.10f,
            "AmpFibian! Ride the current!",
            "Volt surge!",
            "Shocking defeat!",
            "I drift like a glowing jellyfish of pure bio-electricity, slipping through walls as raw current."
        ),
        strength = 60, speed = 86, energy = 94, defense = 66, intellect = 82,
        baseHp = 112, baseDamage = 20, moveSpeed = 7.6f, unlockCost = 280,
        lore = "A luminous Amperi medusa from Tesslos capable of turning into lightning to travel instantaneously across battlefields and drain enemy shields.",
        weaknesses = "Insulated rubber or dry ceramic dampens his electrical flow.",
        abilities = abilitiesU("ampfibian", "Arc Lash", "Electrified tentacle whip strikes", "Volt Phase", "Blinks through foes leaving lightning", "Tesla Cascade", "Massive storm field of chain arcs", "Bio-Dynamo", "Regenerates energy rapidly")
    ),
    AlienDefinition(
        id = "armodrillo",
        name = "Armodrillo",
        species = "Talpaedan",
        homeworld = "Terraexcava",
        era = SeriesEra.ULTIMATE_ALIEN,
        role = AlienRole.TANK,
        archetype = ModelArchetype.MECHANICAL,
        specialType = SpecialEffectType.SHOCKWAVE_SLAM,
        colors = AlienColorProfile(
            primaryHex = 0xFFE6B800, secondaryHex = 0xFF332D19, accentHex = 0xFF8C8C8C,
            eyeHex = 0xFF2EF56A, energyHex = 0xFFFFD633, hasShellOrArmor = true, bodyScale = 1.18f, widthScale = 1.24f
        ),
        voice = VoiceProfile(
            "Armodrillo", 0.56f, 0.90f,
            "Armodrillo! Time to break ground!",
            "Jackhammer quake!",
            "Consider that foundation shattered!",
            "My piston-driven gauntlets deliver seismic vibrations strong enough to topple fortresses."
        ),
        strength = 94, speed = 54, energy = 56, defense = 96, intellect = 64,
        baseHp = 158, baseDamage = 25, moveSpeed = 5.4f, unlockCost = 300,
        lore = "A mechanical golden bruiser from Terraexcava whose hydraulic arms turn into piledrivers and excavation drills.",
        weaknesses = "Heavy vibration disruption can stall his internal pistons.",
        abilities = abilitiesU("armodrillo", "Piston Jab", "Heavy hydraulic punch chain", "Fissure Slam", "Splits the floor with a quake wave", "Core Drill", "Spinning golden earth-shatter charge", "Fortress Plate", "Heavy damage soak & stun resist")
    ),
    AlienDefinition(
        id = "terraspin",
        name = "Terraspin",
        species = "Geochelone Aerio",
        homeworld = "Aldabra",
        era = SeriesEra.ULTIMATE_ALIEN,
        role = AlienRole.TANK,
        archetype = ModelArchetype.WINGED,
        specialType = SpecialEffectType.SONIC_BLAST,
        colors = AlienColorProfile(
            primaryHex = 0xFF5D8F55, secondaryHex = 0xFF2E291F, accentHex = 0xFF9AD18E,
            eyeHex = 0xFF2EF56A, energyHex = 0xFF8CFF9D, hasShellOrArmor = true, widthScale = 1.25f, floatHeight = 0.2f
        ),
        voice = VoiceProfile(
            "Terraspin", 0.86f, 0.95f,
            "Terraspin! Catch this breeze!",
            "Gale force spin!",
            "Blew them away!",
            "Retracting into my sturdy shell lets my flippers spin like turbine blades, summoning fierce cyclones."
        ),
        strength = 72, speed = 72, energy = 82, defense = 90, intellect = 74,
        baseHp = 140, baseDamage = 19, moveSpeed = 6.2f, unlockCost = 280,
        lore = "A peaceful yet formidable turtle-like guardian from Aldabra whose natural immunity to magic and tornado generation keep swarms at bay.",
        weaknesses = "Heavy anchors or jammed shell vents slow his turbine spin.",
        abilities = abilitiesU("terraspin", "Flipper Gust", "Spinning shell edge slaps", "Cyclone Breath", "Knocks back enemies with wind walls", "Hurricane Shell", "Sustained spinning tornado onslaught", "Mana Shield", "Resists energy & mystic attacks")
    ),
    AlienDefinition(
        id = "nrg",
        name = "NRG",
        species = "Prypiatosian-B",
        homeworld = "Prypiatos",
        era = SeriesEra.ULTIMATE_ALIEN,
        role = AlienRole.BLASTER,
        archetype = ModelArchetype.MECHANICAL,
        specialType = SpecialEffectType.ATOMIC_PULSE,
        colors = AlienColorProfile(
            primaryHex = 0xFF3A444D, secondaryHex = 0xFF14171A, accentHex = 0xFFFF5E2E,
            eyeHex = 0xFFFFB300, energyHex = 0xFFFF6D2E, hasShellOrArmor = true, hasFlameCrown = true, bodyScale = 1.15f
        ),
        voice = VoiceProfile(
            "NRG", 0.60f, 0.92f,
            "NRG is G-O-O-D to go!",
            "Radiation beam!",
            "Too hot for containment!",
            "Inside this steel suit burns a living nuclear core capable of melting armor on contact."
        ),
        strength = 84, speed = 58, energy = 96, defense = 94, intellect = 70,
        baseHp = 148, baseDamage = 24, moveSpeed = 5.6f, unlockCost = 320,
        lore = "Encased in heavy radiation containment plating, NRG unleashes searing lava fissures and molten beams while absorbing raw energy blasts.",
        weaknesses = "His heavy suit reduces sprinting speed compared to speedsters.",
        abilities = abilitiesU("nrg", "Furnace Punch", "Superheated containment strikes", "Fallout Beam", "White-hot visor radiation ray", "Meltdown", "Massive fiery atomic wave blast", "Lead Suit", "Absorbs energy attacks to gain meter")
    ),
    AlienDefinition(
        id = "clockwork",
        name = "Clockwork",
        species = "Chronosapien",
        homeworld = "Unknown",
        era = SeriesEra.ULTIMATE_ALIEN,
        role = AlienRole.MYSTIC,
        archetype = ModelArchetype.CLOCKWORK,
        specialType = SpecialEffectType.TIME_FREEZE,
        colors = AlienColorProfile(
            primaryHex = 0xFFD4A22A, secondaryHex = 0xFF2B2412, accentHex = 0xFF2EF56A,
            eyeHex = 0xFF2EF56A, energyHex = 0xFF2EF56A, hasHoverRing = true, hasShellOrArmor = true, bodyScale = 1.08f, widthScale = 1.16f
        ),
        voice = VoiceProfile(
            "Clockwork", 0.72f, 0.88f,
            "Clockwork! Time is on my side!",
            "Temporal ray!",
            "Right on schedule!",
            "Every gear inside my bronze chassis measures the timeline itself, allowing me to slow or rewind threats."
        ),
        strength = 68, speed = 50, energy = 95, defense = 84, intellect = 88,
        baseHp = 136, baseDamage = 22, moveSpeed = 5.3f, unlockCost = 360,
        lore = "A living golden timepiece whose emerald time rays freeze fast bosses in their tracks and unravel villainous ambushes.",
        weaknesses = "Physical agility is modest while winding heavy temporal beams.",
        abilities = abilitiesU("clockwork", "Chime Strike", "Heavy gilded pendulum blows", "Time Ray", "Slows enemies to a crawl", "Chrono Freeze", "Stops all foes while dealing tick damage", "Temporal Loop", "Reduces all ability cooldowns")
    ),
    AlienDefinition(
        id = "fasttrack",
        name = "Fasttrack",
        species = "Citrakayah",
        homeworld = "Chalybeas",
        era = SeriesEra.ULTIMATE_ALIEN,
        role = AlienRole.SPEEDSTER,
        archetype = ModelArchetype.SPEEDSTER,
        specialType = SpecialEffectType.LIGHTNING_DASH,
        colors = AlienColorProfile(
            primaryHex = 0xFF1F4C9E, secondaryHex = 0xFF10131A, accentHex = 0xFF42A5FF,
            eyeHex = 0xFF2EF56A, energyHex = 0xFF33CFFF, hasHorns = true, bodyScale = 1.0f
        ),
        voice = VoiceProfile(
            "Fasttrack", 1.10f, 1.24f,
            "Fasttrack! Outrunning the clock!",
            "Blur strike!",
            "Beat the finish line!",
            "A feline powerhouse combining XLR8-level pursuit speed with enhanced martial strength."
        ),
        strength = 74, speed = 94, energy = 64, defense = 66, intellect = 72,
        baseHp = 114, baseDamage = 21, moveSpeed = 8.4f, unlockCost = 260,
        lore = "Agile, sturdy, and lightning fast, Fasttrack leaps seamlessly across combat arenas to deliver devastating flying kicks.",
        weaknesses = "Stopping momentum quickly takes extra footing.",
        abilities = abilitiesU("fasttrack", "Turbo Kick", "Rapid acrobat flurry combo", "Streak Dash", "Cuts straight across enemy packs", "Mach Barrage", "Strikes every nearby foe in a blur", "Momentum", "Attack speed climbs with combo count")
    ),
    AlienDefinition(
        id = "juryrigg",
        name = "Jury Rigg",
        species = "Planchaküle",
        homeworld = "Aul-Turrhen",
        era = SeriesEra.ULTIMATE_ALIEN,
        role = AlienRole.TECH,
        archetype = ModelArchetype.SMALL_TECH,
        specialType = SpecialEffectType.FIREBALL,
        colors = AlienColorProfile(
            primaryHex = 0xFFD93B3B, secondaryHex = 0xFF4A1818, accentHex = 0xFFFFD166,
            eyeHex = 0xFFFFFF99, energyHex = 0xFFFF8C42, hasHorns = true, hasTail = true, bodyScale = 0.72f, headScale = 1.22f
        ),
        voice = VoiceProfile(
            "Jury Rigg", 1.48f, 1.32f,
            "FIX! FIX! BREAK! Jury Rigg time!",
            "Turbo gadget!",
            "Best scrap heap ever!",
            "I tear machines apart in seconds and slap together wildly overpowered contraptions just for fun!"
        ),
        strength = 56, speed = 88, energy = 74, defense = 50, intellect = 94,
        baseHp = 98, baseDamage = 19, moveSpeed = 7.7f, unlockCost = 260,
        lore = "An exuberant red gremlin mechanic who dismantles enemy armor and hurls erratic plasma gadgets built on the fly.",
        weaknesses = "Impulsive tinkering occasionally overloads his own gear.",
        abilities = abilitiesU("juryrigg", "Wrench Whack", "Chaotic hyper-speed gadget slaps", "Scrap Bomb", "Tosses bouncing volatile plasma balls", "Omega Contraption", "Rapid turret-style radial volley", "Salvage Master", "Extra coins dropped from drones")
    )
)

val OMNIVERSE_ALIENS: List<AlienDefinition> = listOf(
    AlienDefinition(
        id = "feedback",
        name = "Feedback",
        species = "Conductoid",
        homeworld = "Teslavorr",
        era = SeriesEra.OMNIVERSE,
        role = AlienRole.BLASTER,
        archetype = ModelArchetype.HUMANOID,
        specialType = SpecialEffectType.ENERGY_BEAM,
        colors = AlienColorProfile(
            primaryHex = 0xFF141816, secondaryHex = 0xFF0A0D0C, accentHex = 0xFF2EF56A,
            eyeHex = 0xFF2EF56A, energyHex = 0xFF8CFF2E, hasHorns = true, hasTail = true, bodyScale = 1.04f
        ),
        voice = VoiceProfile(
            "Feedback", 1.04f, 1.12f,
            "Feedback! Feel that voltage!",
            "Energy redirect!",
            "Totally plugged in!",
            "My Conductoid antennae siphon pure plasma—even a universe-ending blast gets handed right back."
        ),
        strength = 78, speed = 86, energy = 98, defense = 78, intellect = 76,
        baseHp = 126, baseDamage = 24, moveSpeed = 7.4f, unlockCost = 360,
        lore = "Ben's iconic Omniverse favorite. Feedback absorbs raw beams, charges his finger plugs to maximum intensity, and redirects unstoppable green lightning.",
        weaknesses = "Completely drained arenas limit his absorption surge.",
        abilities = abilitiesU("feedback", "Plug Spark", "Snappy electric martial arts", "Siphon Beam", "Piercing neon energy blast", "Big Bang Redirect", "Absorbs and detonates cosmic power", "Capacitor", "Gains energy faster on hit", 200)
    ),
    AlienDefinition(
        id = "bloxx",
        name = "Bloxx",
        species = "Segmentasapien",
        homeworld = "Polyominus",
        era = SeriesEra.OMNIVERSE,
        role = AlienRole.TANK,
        archetype = ModelArchetype.BRUTE,
        specialType = SpecialEffectType.BLOCK_CAGE,
        colors = AlienColorProfile(
            primaryHex = 0xFFE53935, secondaryHex = 0xFF1E88E5, accentHex = 0xFFFFD600,
            eyeHex = 0xFF2EF56A, energyHex = 0xFFFFD600, hasShellOrArmor = true, bodyScale = 1.14f, widthScale = 1.2f
        ),
        voice = VoiceProfile(
            "Bloxx", 0.72f, 1.00f,
            "Bloxx! Let's build some trouble!",
            "Block cannon!",
            "Stack 'em up!",
            "My modular interlocking body shifts instantly into hammers, shields, cages, and brick cannons."
        ),
        strength = 86, speed = 58, energy = 68, defense = 92, intellect = 68,
        baseHp = 148, baseDamage = 23, moveSpeed = 5.6f, unlockCost = 340,
        lore = "A living toy-brick gorilla from Polyominus who snaps together fortifications and launches rapid block missiles.",
        weaknesses = "Extreme acid or corrosive heat weakens interlocking seams.",
        abilities = abilitiesU("bloxx", "Brick Hammer", "Expanding block fist slams", "Segment Volley", "Fires hard primary-colored blocks", "Fortress Dome", "Crushes foes under falling cube wall", "Snap Rebuild", "Restores armor shields on combo", 190)
    ),
    AlienDefinition(
        id = "gravattack",
        name = "Gravattack",
        species = "Galilean",
        homeworld = "Keplorr",
        era = SeriesEra.OMNIVERSE,
        role = AlienRole.MYSTIC,
        archetype = ModelArchetype.PLANETARY,
        specialType = SpecialEffectType.GRAVITY_PULL,
        colors = AlienColorProfile(
            primaryHex = 0xFF8C4A32, secondaryHex = 0xFF3B1E14, accentHex = 0xFF2EF56A,
            eyeHex = 0xFF2EF56A, energyHex = 0xFFA3E635, hasHoverRing = true, hasShellOrArmor = true, bodyScale = 1.24f, widthScale = 1.3f
        ),
        voice = VoiceProfile(
            "Gravattack", 0.52f, 0.86f,
            "Gravattack! Prepare to orbit!",
            "Gravity crush!",
            "That's heavy.",
            "I am a living miniature planet whose molten core bends gravitational wells to hurl entire armies."
        ),
        strength = 92, speed = 46, energy = 94, defense = 96, intellect = 82,
        baseHp = 166, baseDamage = 26, moveSpeed = 4.9f, unlockCost = 420,
        lore = "A towering Galilean planetoid able to fold into a ringed orb and pull every enemy in the arena into crushing gravitational singularity.",
        weaknesses = "Over-compressing his field risks creating unstable micro-black holes.",
        abilities = abilitiesU("gravattack", "Meteor Fist", "Heavy rock punches with pull", "Orbit Well", "Draws enemies inward & slams them", "Singularity", "Summons a crushing black hole nova", "Dense Core", "Massive HP & knockback immunity", 220)
    ),
    AlienDefinition(
        id = "crashhopper",
        name = "Crashhopper",
        species = "Orthopterran",
        homeworld = "Unknown",
        era = SeriesEra.OMNIVERSE,
        role = AlienRole.SPEEDSTER,
        archetype = ModelArchetype.INSECTOID,
        specialType = SpecialEffectType.SHOCKWAVE_SLAM,
        colors = AlienColorProfile(
            primaryHex = 0xFF7CB342, secondaryHex = 0xFF1F2B12, accentHex = 0xFFDCE775,
            eyeHex = 0xFF2EF56A, energyHex = 0xFFA3E635, hasHorns = true, bodyScale = 1.0f
        ),
        voice = VoiceProfile(
            "Crashhopper", 1.16f, 1.22f,
            "Crashhopper! Incoming!",
            "Meteor leap!",
            "Boing! That's a wrap!",
            "My spring-loaded legs launch me across skylines like a living battering ram."
        ),
        strength = 78, speed = 90, energy = 48, defense = 74, intellect = 60,
        baseHp = 118, baseDamage = 22, moveSpeed = 7.9f, unlockCost = 320,
        lore = "With an armored battering skull and piston legs, Crashhopper turns kinetic leaps into booming impact craters.",
        weaknesses = "Sticky surfaces interfere with his launch traction.",
        abilities = abilitiesU("crashhopper", "Ram Kick", "Spring-loaded high kicks", "Sky Leap", "Launches and craters into enemy clusters", "Crater Bounce", "Triple bouncing shockwave slam", "Recoil Legs", "Longer dodge leap distance", 180)
    ),
    AlienDefinition(
        id = "ballweevil",
        name = "Ball Weevil",
        species = "Insectoid",
        homeworld = "Atrocius 0",
        era = SeriesEra.OMNIVERSE,
        role = AlienRole.BLASTER,
        archetype = ModelArchetype.SMALL_TECH,
        specialType = SpecialEffectType.ACID_SPLASH,
        colors = AlienColorProfile(
            primaryHex = 0xFFFFD600, secondaryHex = 0xFF211C0A, accentHex = 0xFF8CFF2E,
            eyeHex = 0xFF2EF56A, energyHex = 0xFFA3E635, hasHorns = true, bodyScale = 0.68f, headScale = 1.2f
        ),
        voice = VoiceProfile(
            "Ball Weevil", 1.46f, 1.24f,
            "Ball Weevil! Time to roll!",
            "Plasma sphere!",
            "Boom goes the plasma!",
            "My sticky glowing plasma balls grow larger as they roll, absorbing debris before detonating!"
        ),
        strength = 48, speed = 84, energy = 86, defense = 52, intellect = 74,
        baseHp = 100, baseDamage = 20, moveSpeed = 7.5f, unlockCost = 300,
        lore = "Tiny, cheerful, and wildly explosive—Ball Weevil turns scrap and plasma into giant detonating spheres.",
        weaknesses = "Can be knocked around by giant shockwaves if caught unguarded.",
        abilities = abilitiesU("ballweevil", "Plasma Pop", "Quick explosive sticky shots", "Rolling Bomb", "Sends growing volatile orbs outward", "Mega Detonate", "Chain explosion across the arena", "Tiny Target", "Natural evasion boost", 180)
    ),
    AlienDefinition(
        id = "kickinhawk",
        name = "Kickin Hawk",
        species = "Unknown",
        homeworld = "Unknown",
        era = SeriesEra.OMNIVERSE,
        role = AlienRole.BRAWLER,
        archetype = ModelArchetype.HUMANOID,
        specialType = SpecialEffectType.LIGHTNING_DASH,
        colors = AlienColorProfile(
            primaryHex = 0xFFC26D3A, secondaryHex = 0xFF241B14, accentHex = 0xFFF2E6D0,
            eyeHex = 0xFF2EF56A, energyHex = 0xFFFFB300, hasHorns = true, bodyScale = 1.08f
        ),
        voice = VoiceProfile(
            "Kickin Hawk", 0.88f, 1.12f,
            "Kickin Hawk! Step into the ring!",
            "Spinning talon!",
            "Undefeated champion!",
            "Hands down the sharpest melee martial artist in the Omnitrix—every talon strike hits like thunder."
        ),
        strength = 88, speed = 86, energy = 42, defense = 78, intellect = 68,
        baseHp = 134, baseDamage = 25, moveSpeed = 7.2f, unlockCost = 340,
        lore = "An athletic avian fighter boasting razor forearm blades, relentless roundhouse kicks, and unstoppable close-quarters mastery.",
        weaknesses = "Relies on closing distance against aerial snipers.",
        abilities = abilitiesU("kickinhawk", "Talon Combo", "Lightning-fast 4-hit kick flurry", "Cyclone Kick", "Spinning high-crit lunging slash", "Apex Striker", "Dashes through foes with rapid combos", "Champion Flow", "Higher combo damage scaling", 190)
    ),
    AlienDefinition(
        id = "shocksquatch",
        name = "Shocksquatch",
        species = "Gimlinopithecus",
        homeworld = "Pattersonea",
        era = SeriesEra.OMNIVERSE,
        role = AlienRole.BRAWLER,
        archetype = ModelArchetype.BRUTE,
        specialType = SpecialEffectType.LIGHTNING_DASH,
        colors = AlienColorProfile(
            primaryHex = 0xFFE6C229, secondaryHex = 0xFF1F2429, accentHex = 0xFF33CFFF,
            eyeHex = 0xFF2EF56A, energyHex = 0xFF66E3FF, hasShellOrArmor = true, bodyScale = 1.2f, widthScale = 1.24f
        ),
        voice = VoiceProfile(
            "Shocksquatch", 0.62f, 0.98f,
            "Shocksquatch! Feel the spark, eh!",
            "High voltage slam!",
            "Shocked to see me win?",
            "A yeti-like powerhouse whose golden fur crackles with millions of volts ready for heavy thunder punches."
        ),
        strength = 90, speed = 64, energy = 88, defense = 88, intellect = 64,
        baseHp = 148, baseDamage = 24, moveSpeed = 6.0f, unlockCost = 350,
        lore = "Straight from snowy Pattersonea, Shocksquatch pairs brute yeti strength with surging blue lightning arcs.",
        weaknesses = "Insulated foes blunt his secondary static shock.",
        abilities = abilitiesU("shocksquatch", "Thunder Fist", "Electric gorilla smash combos", "Surge Slam", "Sends blue lightning arcs outward", "Storm Titan", "Supercharged storm dome around hero", "Static Fur", "Shocks melee attackers back", 190)
    ),
    AlienDefinition(
        id = "atomix",
        name = "Atomix",
        species = "Unknown",
        homeworld = "Unknown",
        era = SeriesEra.OMNIVERSE,
        role = AlienRole.BLASTER,
        archetype = ModelArchetype.MECHANICAL,
        specialType = SpecialEffectType.ATOMIC_PULSE,
        colors = AlienColorProfile(
            primaryHex = 0xFFEAF2F0, secondaryHex = 0xFF1A2420, accentHex = 0xFF2EF56A,
            eyeHex = 0xFF2EF56A, energyHex = 0xFF5CFF84, hasHoverRing = true, hasShellOrArmor = true, bodyScale = 1.18f, widthScale = 1.16f
        ),
        voice = VoiceProfile(
            "Atomix", 0.66f, 0.94f,
            "Atomix! Stand back for nuclear justice!",
            "Nuclear winner!",
            "Haa-mee-na! Victory!",
            "One of the strongest transformations ever discovered—my body generates miniature suns of clean nuclear fire."
        ),
        strength = 96, speed = 78, energy = 100, defense = 94, intellect = 76,
        baseHp = 158, baseDamage = 29, moveSpeed = 6.4f, unlockCost = 520,
        lore = "Second only to Alien X in raw destructive force. Atomix wields glowing green atomic gauntlets capable of forging hovering mini-stars.",
        weaknesses = "Extreme exertion consumes substantial core energy.",
        abilities = abilitiesU("atomix", "Fission Hook", "Explosive glowing plasma strikes", "Nuclear Winner", "Launches radiant atomic orb barrage", "Fusion Star", "Summons a blinding green mini-sun", "Reactor Core", "Amplifies special & ultimate damage", 230)
    ),
    AlienDefinition(
        id = "whampire",
        name = "Whampire",
        species = "Vladat",
        homeworld = "Anur Vladias",
        era = SeriesEra.OMNIVERSE,
        role = AlienRole.MYSTIC,
        archetype = ModelArchetype.WINGED,
        specialType = SpecialEffectType.SHADOW_SURGE,
        colors = AlienColorProfile(
            primaryHex = 0xFF1C241E, secondaryHex = 0xFF0E1210, accentHex = 0xFF2EF56A,
            eyeHex = 0xFF2EF56A, energyHex = 0xFFA3E635, hasWings = true, hasHorns = true, floatHeight = 0.45f
        ),
        voice = VoiceProfile(
            "Whampire", 0.68f, 0.98f,
            "Whampire! Night belongs to us!",
            "Corruptura wave!",
            "I never miss a bite!",
            "A noble yet eerie Vladat who drains enemy vitality and glides silently on emerald-lined bat wings."
        ),
        strength = 80, speed = 88, energy = 86, defense = 72, intellect = 76,
        baseHp = 124, baseDamage = 22, moveSpeed = 7.7f, unlockCost = 360,
        lore = "Swooping out of the Anur System, Whampire siphons stamina from enemy squads and unleashes sonic shrieks to scatter bosses.",
        weaknesses = "Bright daylight slowly erodes his nocturnal vigor.",
        abilities = abilitiesU("whampire", "Night Slash", "Rapid draining shadow strikes", "Sonic Screech", "Stuns nearby foes with dark wave", "Corruptura Nova", "Steals HP from every foe hit", "Life Siphon", "Heals a percentage of damage dealt", 200)
    ),
    AlienDefinition(
        id = "gutrot",
        name = "Gutrot",
        species = "Unknown",
        homeworld = "Unknown",
        era = SeriesEra.OMNIVERSE,
        role = AlienRole.TECH,
        archetype = ModelArchetype.BRUTE,
        specialType = SpecialEffectType.ACID_SPLASH,
        colors = AlienColorProfile(
            primaryHex = 0xFF7B3FA0, secondaryHex = 0xFF1E1A24, accentHex = 0xFF2EF56A,
            eyeHex = 0xFF2EF56A, energyHex = 0xFF9BE62E, hasShellOrArmor = true, bodyScale = 1.08f, widthScale = 1.18f
        ),
        voice = VoiceProfile(
            "Gutrot", 0.74f, 0.96f,
            "Gutrot! Let's cook up a formula!",
            "Chemical cloud!",
            "Science wins again!",
            "A walking chemistry lab capable of synthesizing any gas in the periodic table right inside my torso."
        ),
        strength = 68, speed = 62, energy = 90, defense = 84, intellect = 94,
        baseHp = 136, baseDamage = 20, moveSpeed = 5.9f, unlockCost = 340,
        lore = "Armed with encyclopedic chemical intuition and sealed gas vents, Gutrot blankets entire battlefields in debilitating purple-emerald vapors.",
        weaknesses = "High winds disperse his chemical clouds quickly.",
        abilities = abilitiesU("gutrot", "Vent Slam", "Heavy pressurized canister punches", "Vapor Cloud", "Deals steady toxic damage over time", "Periodic Surge", "Massive multi-gas expanding dome", "Immunity", "Immune to poison & slows", 190)
    )
)
