package com.example.engine3d

import com.example.data.model.AlienDefinition
import com.example.data.model.AllyDefinition
import com.example.data.model.ArenaBiome
import com.example.data.model.EnemyArchetype
import com.example.data.model.OmniArchive10000
import com.example.data.model.StoryMission
import com.example.data.model.VillainCatalog
import com.example.data.model.VillainDefinition
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

data class FloatingDamageUi(
    val id: Long,
    val text: String,
    val screenX: Float, // 0..1 normalized
    val screenY: Float, // 0..1 normalized
    val isCrit: Boolean,
    val isHeal: Boolean,
    val life: Float
)

data class BattleHudSnapshot(
    val playerHp: Int = 120,
    val playerMaxHp: Int = 120,
    val energy: Float = 100f,
    val maxEnergy: Float = 100f,
    val ultimateCharge: Float = 35f,
    val combo: Int = 0,
    val score: Int = 0,
    val currentWave: Int = 1,
    val totalWaves: Int = 2,
    val bossActive: Boolean = false,
    val bossName: String = "",
    val bossHp: Int = 0,
    val bossMaxHp: Int = 1,
    val activeAlien: AlienDefinition = OmniArchive10000.getByIndex(1),
    val specialCooldownRatio: Float = 0f,
    val dodgeCooldownRatio: Float = 0f,
    val paused: Boolean = false,
    val finished: Boolean = false,
    val victory: Boolean = false,
    val killsThisRun: Int = 0,
    val maxComboThisRun: Int = 0,
    val damageTakenThisRun: Int = 0,
    val allyNames: List<String> = emptyList(),
    val damages: List<FloatingDamageUi> = emptyList()
)

class BattleAlly(
    val def: AllyDefinition,
    var x: Float,
    var z: Float,
    var yawDeg: Float = 180f,
    var attackCd: Float = 0.9f,
    var specialCd: Float = 3.2f,
    var attackTimer: Float = 0f,
    var moveAnim: Float = 0f
)

class BattleEnemy(
    val id: Long,
    val archetype: EnemyArchetype,
    val villain: VillainDefinition?,
    var x: Float,
    var z: Float,
    var hp: Int,
    val maxHp: Int,
    val damage: Int,
    val moveSpeed: Float,
    var yawDeg: Float = 0f,
    var attackCd: Float = 1.2f,
    var hurtTimer: Float = 0f,
    var attackTimer: Float = 0f,
    var frozenTimer: Float = 0f,
    var specialCd: Float = 3.6f
) {
    val isBoss: Boolean get() = villain != null
}

class Projectile(
    var x: Float, var y: Float, var z: Float,
    var vx: Float, var vy: Float, var vz: Float,
    val radius: Float,
    val colorHex: Long,
    val fromPlayer: Boolean,
    val damage: Int,
    var life: Float = 2.4f
)

class Shockwave(
    val x: Float, val z: Float,
    var radius: Float,
    val maxRadius: Float,
    val colorHex: Long,
    var life: Float = 0.55f,
    val maxLife: Float = 0.55f
)

class Particle(
    var x: Float, var y: Float, var z: Float,
    var vx: Float, var vy: Float, var vz: Float,
    val size: Float,
    val colorHex: Long,
    var life: Float,
    val maxLife: Float
)

interface BattleCallbacks {
    fun onAlienTransform(alien: AlienDefinition)
    fun onKill(alienId: String, isBoss: Boolean, damageDealt: Int)
    fun onCombo(combo: Int)
    fun onStrikeSound(combo: Int)
    fun onSpecialUsed(alien: AlienDefinition)
    fun onUltimateUsed(alien: AlienDefinition)
    fun onDodgeUsed()
    fun onBossSpawned(villain: VillainDefinition)
    fun onMissionEnded(victory: Boolean, stars: Int, score: Int, kills: Int, maxCombo: Int)
}

/**
 * Pure 60 FPS 3D battle simulation engine decoupled from Android GL thread details.
 */
class BattleSceneController(
    val mission: StoryMission,
    initialAlien: AlienDefinition,
    val energyBonus: Float,
    val rechargeBonus: Float,
    val shockwaveBonus: Float,
    private val callbacks: BattleCallbacks
) {
    val arenaRadius = 15.5f
    val biome: ArenaBiome = mission.biome
    val villainDef: VillainDefinition = VillainCatalog.getById(mission.bossId)

    @Volatile var currentAlien: AlienDefinition = initialAlien
    @Volatile var playerX = 0f
    @Volatile var playerY = 0f
    @Volatile var playerZ = 6f
    @Volatile var playerYaw = 180f
    @Volatile var playerHp = initialAlien.baseHp
    @Volatile var playerMaxHp = initialAlien.baseHp

    var energy = 100f + energyBonus
    val maxEnergy = 100f + energyBonus
    var ultimateCharge = 40f

    var moveInputX = 0f
    var moveInputY = 0f
    var cameraYawOffset = 0f
    var cameraPitch = 28f
    var cameraDist = 13.5f

    var time = 0f
    var shakeTimer = 0f
    var shakeIntensity = 0f
    var hitstopTimer = 0f
    var attackTimer = 0f
    var attackCd = 0f
    var specialTimer = 0f
    var specialCd = 0f
    var dodgeTimer = 0f
    var dodgeCd = 0f
    var hurtTimer = 0f
    var transformFlash = 0.6f
    var comboStep = 0
    var combo = 0
    var comboTimer = 0f
    var maxComboRun = 0
    var score = 0
    var killsRun = 0
    var damageTakenRun = 0

    var currentWave = 0
    var bossSpawned = false
    var paused = false
    var finished = false
    var victory = false

    val allies = ArrayList<BattleAlly>()
    val enemies = ArrayList<BattleEnemy>()
    val projectiles = ArrayList<Projectile>()
    val shockwaves = ArrayList<Shockwave>()
    val particles = ArrayList<Particle>()

    private data class WorldDmg(val id: Long, val text: String, val x: Float, val y: Float, val z: Float, val crit: Boolean, val heal: Boolean, var life: Float)
    private val worldDamages = ArrayList<WorldDmg>()
    private var nextId = 1L

    @Volatile var hudSnapshot: BattleHudSnapshot = BattleHudSnapshot(activeAlien = initialAlien)

    init {
        mission.allies.forEachIndexed { i, allyDef ->
            val offsetX = (i - (mission.allies.size - 1) / 2f) * 3.0f + if (mission.allies.size == 1) -2.8f else 0f
            allies += BattleAlly(allyDef, offsetX, 7.2f)
        }
        spawnNextWave()
    }

    fun setJoystick(x: Float, y: Float) {
        moveInputX = x.coerceIn(-1f, 1f)
        moveInputY = y.coerceIn(-1f, 1f)
    }

    fun orbitCamera(deltaX: Float, deltaY: Float) {
        cameraYawOffset -= deltaX * 0.28f
        cameraPitch = (cameraPitch + deltaY * 0.16f).coerceIn(16f, 52f)
    }

    fun transformTo(newAlien: AlienDefinition) {
        if (finished) return
        val hpRatio = playerHp.toFloat() / playerMaxHp.coerceAtLeast(1)
        currentAlien = newAlien
        playerMaxHp = (newAlien.baseHp + 20).coerceAtLeast(95)
        playerHp = (playerMaxHp * hpRatio).toInt().coerceIn(20, playerMaxHp)
        transformFlash = 1.0f
        shakeTimer = 0.22f
        shakeIntensity = 0.25f
        val swRadius = 4.6f + shockwaveBonus * 0.6f
        shockwaves += Shockwave(playerX, playerZ, 0.8f, swRadius, 0xFF2EF56A, 0.5f, 0.5f)
        spawnBurst(playerX, 1.3f, playerZ, 0xFF2EF56A, 18)
        // Transformation shockwave pushes nearby enemies back
        enemies.forEach { e ->
            val d = hypot(e.x - playerX, e.z - playerZ)
            if (d < swRadius) {
                damageEnemy(e, (14 + shockwaveBonus * 5).toInt(), false)
            }
        }
        callbacks.onAlienTransform(newAlien)
    }

    fun triggerStrike() {
        if (paused || finished || attackCd > 0f) return
        attackTimer = 0.26f
        attackCd = 0.24f
        comboStep = (comboStep + 1) % 3

        // Auto-aim to nearest enemy for smooth mobile feel
        val target = findNearestEnemy(8.5f)
        if (target != null) {
            playerYaw = Math.toDegrees(atan2((target.x - playerX).toDouble(), (target.z - playerZ).toDouble())).toFloat()
            val d = hypot(target.x - playerX, target.z - playerZ)
            if (d > 2.2f) {
                val nx = (target.x - playerX) / d
                val nz = (target.z - playerZ) / d
                playerX += nx * 1.15f
                playerZ += nz * 1.15f
            }
        }
        clampPlayer()

        val dmg = (currentAlien.baseDamage * (if (comboStep == 2) 1.45f else 1.0f) * (1f + combo * 0.02f)).toInt()
        var hitAny = false
        enemies.toList().forEach { e ->
            val d = hypot(e.x - playerX, e.z - playerZ)
            if (d <= (if (e.isBoss) 4.4f else 3.4f)) {
                damageEnemy(e, dmg, comboStep == 2)
                hitAny = true
            }
        }
        if (hitAny) {
            hitstopTimer = 0.032f
            shakeTimer = 0.10f
            shakeIntensity = if (comboStep == 2) 0.22f else 0.10f
            callbacks.onStrikeSound(combo)
        } else {
            callbacks.onStrikeSound(0)
        }
        spawnBurst(playerX + sinDeg(playerYaw) * 1.4f, 1.3f, playerZ + cosDeg(playerYaw) * 1.4f, currentAlien.colors.energyHex, 6)
    }

    fun triggerSpecial() {
        if (paused || finished || specialCd > 0f || energy < 22f) return
        energy -= 22f
        specialTimer = 0.42f
        specialCd = 1.6f
        shakeTimer = 0.18f
        shakeIntensity = 0.20f

        val target = findNearestEnemy(18f)
        if (target != null) {
            playerYaw = Math.toDegrees(atan2((target.x - playerX).toDouble(), (target.z - playerZ).toDouble())).toFloat()
        }
        val dirX = sinDeg(playerYaw)
        val dirZ = cosDeg(playerYaw)
        val dmg = (currentAlien.baseDamage * 2.1f).toInt()
        val color = currentAlien.colors.energyHex

        // Fire triple spread energy burst + radial pulse for area feel
        for (spread in listOf(-0.22f, 0f, 0.22f)) {
            val rx = dirX * cos(spread) - dirZ * sin(spread)
            val rz = dirX * sin(spread) + dirZ * cos(spread)
            projectiles += Projectile(
                playerX + rx * 1.2f, 1.4f, playerZ + rz * 1.2f,
                rx * 18.5f, 0f, rz * 18.5f,
                0.42f, color, true, dmg, 1.8f
            )
        }
        shockwaves += Shockwave(playerX, playerZ, 0.6f, 5.2f, color, 0.48f, 0.48f)
        enemies.toList().forEach { e ->
            if (hypot(e.x - playerX, e.z - playerZ) < 5.0f) {
                if (currentAlien.name.contains("Clock") || currentAlien.name.contains("Chill")) {
                    e.frozenTimer = 2.6f
                }
                damageEnemy(e, (dmg * 0.75f).toInt(), true)
            }
        }
        spawnBurst(playerX, 1.5f, playerZ, color, 16)
        callbacks.onSpecialUsed(currentAlien)
    }

    fun triggerUltimate() {
        if (paused || finished || ultimateCharge < 100f) return
        ultimateCharge = 0f
        specialTimer = 0.7f
        transformFlash = 0.85f
        shakeTimer = 0.48f
        shakeIntensity = 0.45f
        val color = currentAlien.colors.energyHex
        shockwaves += Shockwave(playerX, playerZ, 1.0f, 13.5f, color, 0.82f, 0.82f)
        shockwaves += Shockwave(playerX, playerZ, 0.6f, 10.5f, 0xFF2EF56A, 0.68f, 0.68f)
        spawnBurst(playerX, 1.8f, playerZ, color, 34)
        val dmg = (currentAlien.baseDamage * 4.4f).toInt()
        enemies.toList().forEach { e ->
            damageEnemy(e, dmg, true)
        }
        // Heal slightly on ultimate surge
        val heal = (playerMaxHp * 0.22f).toInt()
        playerHp = (playerHp + heal).coerceAtMost(playerMaxHp)
        worldDamages += WorldDmg(nextId++, "+$heal", playerX, 2.8f, playerZ, false, true, 0.9f)
        callbacks.onUltimateUsed(currentAlien)
    }

    fun triggerDodge() {
        if (paused || finished || dodgeCd > 0f) return
        dodgeTimer = 0.32f
        dodgeCd = 0.85f
        val moveLen = hypot(moveInputX, moveInputY)
        val dx: Float
        val dz: Float
        if (moveLen > 0.1f) {
            val rad = Math.toRadians(cameraYawOffset.toDouble())
            dx = (moveInputX * cos(rad) - moveInputY * sin(rad)).toFloat()
            dz = (moveInputX * sin(rad) + moveInputY * cos(rad)).toFloat()
        } else {
            dx = sinDeg(playerYaw)
            dz = cosDeg(playerYaw)
        }
        playerX += dx * 4.0f
        playerZ += dz * 4.0f
        clampPlayer()
        spawnBurst(playerX, 1.0f, playerZ, 0xFF00E5C3, 12)
        callbacks.onDodgeUsed()
    }

    fun step(rawDt: Float) {
        val dt = rawDt.coerceIn(0f, 0.05f)
        time += dt
        if (paused || finished) return

        if (hitstopTimer > 0f) {
            hitstopTimer -= dt
            return
        }

        // Cooldowns & Regen
        if (attackTimer > 0f) attackTimer -= dt
        if (attackCd > 0f) attackCd -= dt
        if (specialTimer > 0f) specialTimer -= dt
        if (specialCd > 0f) specialCd -= dt
        if (dodgeTimer > 0f) dodgeTimer -= dt
        if (dodgeCd > 0f) dodgeCd -= dt
        if (hurtTimer > 0f) hurtTimer -= dt
        if (transformFlash > 0f) transformFlash = (transformFlash - dt * 1.4f).coerceAtLeast(0f)
        if (shakeTimer > 0f) shakeTimer -= dt
        if (comboTimer > 0f) {
            comboTimer -= dt
            if (comboTimer <= 0f) combo = 0
        }
        energy = (energy + (11f + rechargeBonus * 2.5f) * dt).coerceAtMost(maxEnergy)

        // Player Movement relative to camera yaw
        val len = hypot(moveInputX, moveInputY)
        if (len > 0.08f) {
            val rad = Math.toRadians(cameraYawOffset.toDouble())
            val wx = (moveInputX * cos(rad) + moveInputY * sin(rad)).toFloat()
            val wz = (-moveInputX * sin(rad) + moveInputY * cos(rad)).toFloat()
            val nLen = hypot(wx, wz).coerceAtLeast(0.001f)
            val spd = currentAlien.moveSpeed * (if (dodgeTimer > 0f) 1.5f else 1f)
            playerX += (wx / nLen) * spd * dt
            playerZ += (wz / nLen) * spd * dt
            playerYaw = Math.toDegrees(atan2((wx / nLen).toDouble(), (wz / nLen).toDouble())).toFloat()
            clampPlayer()
        }

        // Crossover 3D AI Allies (Generator Rex, Ben 23, Gwen 10, Ben 10,000, Zak Saturday!)
        for ((idx, ally) in allies.withIndex()) {
            if (ally.attackTimer > 0f) ally.attackTimer -= dt
            if (ally.attackCd > 0f) ally.attackCd -= dt
            if (ally.specialCd > 0f) ally.specialCd -= dt
            val target = enemies.minByOrNull { hypot(it.x - ally.x, it.z - ally.z) }
            if (target != null) {
                val dx = target.x - ally.x
                val dz = target.z - ally.z
                val d = hypot(dx, dz).coerceAtLeast(0.001f)
                ally.yawDeg = Math.toDegrees(atan2(dx.toDouble(), dz.toDouble())).toFloat()
                val stopD = if (target.isBoss) 3.4f else 2.2f
                if (d > stopD) {
                    ally.x += (dx / d) * ally.def.moveSpeed * dt
                    ally.z += (dz / d) * ally.def.moveSpeed * dt
                    ally.moveAnim = 0.85f
                } else {
                    ally.moveAnim = 0f
                }
                if (d <= stopD + 0.9f && ally.attackCd <= 0f) {
                    ally.attackCd = 1.15f
                    ally.attackTimer = 0.28f
                    damageEnemy(target, ally.def.damage, false)
                    spawnBurst(target.x, 1.4f, target.z, ally.def.energyHex, 6)
                }
                if (ally.specialCd <= 0f) {
                    ally.specialCd = 4.6f
                    ally.attackTimer = 0.36f
                    val dirX = dx / d
                    val dirZ = dz / d
                    projectiles += Projectile(
                        ally.x + dirX * 1.1f, 1.4f, ally.z + dirZ * 1.1f,
                        dirX * 16f, 0f, dirZ * 16f,
                        0.42f, ally.def.energyHex, true, (ally.def.damage * 1.4f).toInt(), 1.8f
                    )
                    shockwaves += Shockwave(ally.x, ally.z, 0.4f, 3.6f, ally.def.energyHex, 0.42f, 0.42f)
                }
            } else {
                // Regroup beside player between waves
                val fx = playerX + (idx - 1) * 2.6f
                val fz = playerZ + 1.8f
                val dx = fx - ally.x
                val dz = fz - ally.z
                val d = hypot(dx, dz)
                if (d > 1.2f) {
                    ally.x += (dx / d) * ally.def.moveSpeed * dt
                    ally.z += (dz / d) * ally.def.moveSpeed * dt
                    ally.yawDeg = Math.toDegrees(atan2(dx.toDouble(), dz.toDouble())).toFloat()
                    ally.moveAnim = 0.75f
                } else {
                    ally.moveAnim = 0f
                }
            }
        }

        // Enemies AI
        for (e in enemies.toList()) {
            if (e.hurtTimer > 0f) e.hurtTimer -= dt
            if (e.attackTimer > 0f) e.attackTimer -= dt
            if (e.frozenTimer > 0f) {
                e.frozenTimer -= dt
                continue
            }
            val dx = playerX - e.x
            val dz = playerZ - e.z
            val d = hypot(dx, dz).coerceAtLeast(0.001f)
            e.yawDeg = Math.toDegrees(atan2(dx.toDouble(), dz.toDouble())).toFloat()

            val stopDist = if (e.isBoss) 3.4f else 2.2f
            if (d > stopDist) {
                e.x += (dx / d) * e.moveSpeed * dt
                e.z += (dz / d) * e.moveSpeed * dt
            }
            e.attackCd -= dt
            if (d <= stopDist + 0.8f && e.attackCd <= 0f) {
                e.attackCd = if (e.isBoss) 1.55f else 1.9f
                e.attackTimer = 0.35f
                hitPlayer(e.damage)
            }
            if (e.isBoss) {
                e.specialCd -= dt
                if (e.specialCd <= 0f) {
                    e.specialCd = if (e.hp < e.maxHp / 2) 2.8f else 4.2f
                    val bossColor = e.villain?.energyHex ?: 0xFFFF385C
                    // Boss fires radial energy volley + telegraphed shockwave
                    shockwaves += Shockwave(e.x, e.z, 0.8f, 6.2f, bossColor, 0.65f, 0.65f)
                    val bolts = if (e.hp < e.maxHp / 2) 5 else 3
                    for (i in 0 until bolts) {
                        val a = atan2(dz.toDouble(), dx.toDouble()) + (i - bolts / 2) * 0.28
                        projectiles += Projectile(
                            e.x, 1.5f, e.z,
                            (cos(a) * 10.5).toFloat(), 0f, (sin(a) * 10.5).toFloat(),
                            0.48f, bossColor, false, e.damage, 2.5f
                        )
                    }
                }
            }
        }

        // Projectiles
        val pIt = projectiles.iterator()
        while (pIt.hasNext()) {
            val p = pIt.next()
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.z += p.vz * dt
            p.life -= dt
            var remove = p.life <= 0f || hypot(p.x, p.z) > arenaRadius + 4f
            if (!remove && p.fromPlayer) {
                for (e in enemies.toList()) {
                    if (hypot(e.x - p.x, e.z - p.z) < (if (e.isBoss) 2.1f else 1.25f) + p.radius) {
                        damageEnemy(e, p.damage, false)
                        spawnBurst(p.x, p.y, p.z, p.colorHex, 7)
                        remove = true
                        break
                    }
                }
            } else if (!remove && !p.fromPlayer) {
                if (hypot(playerX - p.x, playerZ - p.z) < 1.15f + p.radius) {
                    hitPlayer(p.damage)
                    remove = true
                }
            }
            if (remove) pIt.remove()
        }

        // Shockwaves
        val sIt = shockwaves.iterator()
        while (sIt.hasNext()) {
            val s = sIt.next()
            s.life -= dt
            val prog = 1f - (s.life / s.maxLife).coerceIn(0f, 1f)
            s.radius = s.maxRadius * prog
            if (s.life <= 0f) sIt.remove()
        }

        // Particles
        val ptIt = particles.iterator()
        while (ptIt.hasNext()) {
            val pt = ptIt.next()
            pt.x += pt.vx * dt
            pt.y += pt.vy * dt
            pt.z += pt.vz * dt
            pt.vy -= 9.5f * dt
            pt.life -= dt
            if (pt.life <= 0f) ptIt.remove()
        }

        // Floating damage text decay
        val dIt = worldDamages.iterator()
        while (dIt.hasNext()) {
            val dm = dIt.next()
            dm.life -= dt
            if (dm.life <= 0f) dIt.remove()
        }

        // Check wave progression -> guaranteed Boss wave at the end!
        if (enemies.isEmpty() && !finished) {
            if (!bossSpawned && currentWave >= mission.waveCount) {
                spawnBoss()
            } else if (!bossSpawned) {
                spawnNextWave()
            } else {
                // Victory!
                finished = true
                victory = true
                val stars = when {
                    damageTakenRun <= playerMaxHp * 0.25f -> 3
                    damageTakenRun <= playerMaxHp * 0.7f -> 2
                    else -> 1
                }
                callbacks.onMissionEnded(true, stars, score, killsRun, maxComboRun)
            }
        }
        publishHud()
    }

    private fun spawnNextWave() {
        currentWave++
        val count = (3 + currentWave).coerceAtMost(6)
        for (i in 0 until count) {
            val arch = mission.enemyPool[i % mission.enemyPool.size]
            val ang = i * (Math.PI * 2.0 / count) + Random.nextFloat() * 0.3
            val dist = 9.5f + Random.nextFloat() * 3.0f
            val hp = (68 * mission.difficultyScale).toInt()
            enemies += BattleEnemy(
                id = nextId++, archetype = arch, villain = null,
                x = (cos(ang) * dist).toFloat(), z = (sin(ang) * dist).toFloat(),
                hp = hp, maxHp = hp,
                damage = (9 * mission.difficultyScale).toInt().coerceAtLeast(6),
                moveSpeed = 3.2f + (i % 3) * 0.35f
            )
        }
    }

    private fun spawnBoss() {
        bossSpawned = true
        val hp = (360 * mission.difficultyScale).toInt()
        val boss = BattleEnemy(
            id = nextId++,
            archetype = villainDef.baseArchetype,
            villain = villainDef,
            x = 0f, z = -9.5f,
            hp = hp, maxHp = hp,
            damage = (15 * mission.difficultyScale).toInt().coerceAtLeast(10),
            moveSpeed = 3.55f
        )
        enemies += boss
        shockwaves += Shockwave(boss.x, boss.z, 1.0f, 11f, villainDef.energyHex, 0.85f, 0.85f)
        shakeTimer = 0.45f
        shakeIntensity = 0.38f
        callbacks.onBossSpawned(villainDef)
    }

    private fun damageEnemy(e: BattleEnemy, amount: Int, isCrit: Boolean) {
        e.hp -= amount
        e.hurtTimer = 0.16f
        combo++
        comboTimer = 3.2f
        if (combo > maxComboRun) maxComboRun = combo
        callbacks.onCombo(combo)
        ultimateCharge = (ultimateCharge + (if (isCrit) 7.5f else 4.2f)).coerceAtMost(100f)
        score += amount * (1 + combo / 6)
        worldDamages += WorldDmg(nextId++, if (isCrit) "${amount}!" else "$amount", e.x, if (e.isBoss) 3.6f else 2.2f, e.z, isCrit, false, 0.72f)
        spawnBurst(e.x, 1.3f, e.z, currentAlien.colors.energyHex, 5)
        if (e.hp <= 0) {
            enemies.remove(e)
            killsRun++
            score += if (e.isBoss) 500 else 100
            spawnBurst(e.x, 1.5f, e.z, if (e.isBoss) villainDef.energyHex else 0xFFFFB300, if (e.isBoss) 30 else 14)
            shockwaves += Shockwave(e.x, e.z, 0.5f, if (e.isBoss) 8.5f else 3.2f, if (e.isBoss) villainDef.energyHex else 0xFFFF6D2E, 0.55f, 0.55f)
            callbacks.onKill(currentAlien.id, e.isBoss, amount)
        }
    }

    private fun hitPlayer(amount: Int) {
        if (dodgeTimer > 0f || finished) return
        playerHp = (playerHp - amount).coerceAtLeast(0)
        damageTakenRun += amount
        hurtTimer = 0.22f
        shakeTimer = 0.18f
        shakeIntensity = 0.22f
        worldDamages += WorldDmg(nextId++, "-$amount", playerX, 2.6f, playerZ, false, false, 0.7f)
        if (playerHp <= 0) {
            finished = true
            victory = false
            callbacks.onMissionEnded(false, 0, score, killsRun, maxComboRun)
        }
    }

    private fun spawnBurst(x: Float, y: Float, z: Float, colorHex: Long, count: Int) {
        if (particles.size > 120) return
        repeat(count) {
            val a = Random.nextFloat() * Math.PI.toFloat() * 2f
            val spd = 2.5f + Random.nextFloat() * 5.5f
            particles += Particle(
                x, y, z,
                cos(a) * spd, 2.5f + Random.nextFloat() * 4.5f, sin(a) * spd,
                0.18f + Random.nextFloat() * 0.18f,
                colorHex, 0.45f + Random.nextFloat() * 0.28f, 0.7f
            )
        }
    }

    private fun findNearestEnemy(maxDist: Float): BattleEnemy? =
        enemies.minByOrNull { hypot(it.x - playerX, it.z - playerZ) }
            ?.takeIf { hypot(it.x - playerX, it.z - playerZ) <= maxDist }

    private fun clampPlayer() {
        val d = hypot(playerX, playerZ)
        val maxR = arenaRadius - 1.2f
        if (d > maxR) {
            playerX = playerX / d * maxR
            playerZ = playerZ / d * maxR
        }
    }

    private fun publishHud() {
        val boss = enemies.firstOrNull { it.isBoss }
        val projected = worldDamages.takeLast(8).mapIndexed { i, d ->
            val sx = (0.5f + (d.x - playerX) * 0.045f + (i % 3 - 1) * 0.02f).coerceIn(0.12f, 0.88f)
            val sy = (0.34f - (0.72f - d.life) * 0.14f - if (d.crit) 0.04f else 0f).coerceIn(0.14f, 0.65f)
            FloatingDamageUi(d.id, d.text, sx, sy, d.crit, d.heal, d.life)
        }
        hudSnapshot = BattleHudSnapshot(
            playerHp = playerHp,
            playerMaxHp = playerMaxHp,
            energy = energy,
            maxEnergy = maxEnergy,
            ultimateCharge = ultimateCharge,
            combo = combo,
            score = score,
            currentWave = currentWave,
            totalWaves = mission.waveCount,
            bossActive = boss != null,
            bossName = boss?.villain?.name ?: mission.bossName,
            bossHp = boss?.hp ?: 0,
            bossMaxHp = boss?.maxHp ?: 1,
            activeAlien = currentAlien,
            specialCooldownRatio = (specialCd / 1.6f).coerceIn(0f, 1f),
            dodgeCooldownRatio = (dodgeCd / 0.85f).coerceIn(0f, 1f),
            paused = paused,
            finished = finished,
            victory = victory,
            killsThisRun = killsRun,
            maxComboThisRun = maxComboRun,
            damageTakenThisRun = damageTakenRun,
            allyNames = allies.map { it.def.name },
            damages = projected
        )
    }

    private fun sinDeg(deg: Float): Float = sin(Math.toRadians(deg.toDouble())).toFloat()
    private fun cosDeg(deg: Float): Float = cos(Math.toRadians(deg.toDouble())).toFloat()
}
