package com.example.engine3d

import android.opengl.GLES20
import android.opengl.Matrix
import com.example.data.model.AlienColorProfile
import com.example.data.model.AlienDefinition
import com.example.data.model.EnemyArchetype
import com.example.data.model.VillainDefinition
import kotlin.math.abs
import kotlin.math.sin

class DrawHelper(
    private val shader: OmniShader,
    private val textures: ProceduralTextures
) {
    private val mvp = FloatArray(16)

    fun drawPart(
        mesh: GlMesh,
        vpMatrix: FloatArray,
        modelMatrix: FloatArray,
        colorHex: Long,
        alpha: Float = 1f,
        emissive: Float = 0f,
        textureId: Int = 0,
        texScaleX: Float = 1f,
        texScaleY: Float = 1f
    ) {
        Matrix.multiplyMM(mvp, 0, vpMatrix, 0, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(shader.uMvpMatrixLoc, 1, false, mvp, 0)
        GLES20.glUniformMatrix4fv(shader.uModelMatrixLoc, 1, false, modelMatrix, 0)

        val r = ((colorHex ushr 16) and 0xFF) / 255f
        val g = ((colorHex ushr 8) and 0xFF) / 255f
        val b = (colorHex and 0xFF) / 255f
        GLES20.glUniform4f(shader.uColorLoc, r, g, b, alpha)
        GLES20.glUniform1f(shader.uEmissiveLoc, emissive)
        GLES20.glUniform2f(shader.uTexScaleLoc, texScaleX, texScaleY)

        if (textureId != 0) {
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
            GLES20.glUniform1i(shader.uTextureLoc, 0)
            GLES20.glUniform1f(shader.uUseTextureLoc, 1f)
        } else {
            GLES20.glUniform1f(shader.uUseTextureLoc, 0f)
        }
        mesh.bindAndDraw(shader)
    }

    fun armorTex(): Int = textures.alienArmorTex
}

class AlienModelRenderer(
    private val meshes: MeshLibrary,
    private val draw: DrawHelper
) {
    private val rootM = FloatArray(16)
    private val partM = FloatArray(16)

    fun renderAlien(
        vpMatrix: FloatArray,
        alien: AlienDefinition,
        x: Float, y: Float, z: Float,
        yawDeg: Float,
        time: Float,
        moveSpeed: Float,
        attackTimer: Float,
        specialTimer: Float,
        hurtTimer: Float,
        transformFlash: Float,
        victoryPose: Boolean = false
    ) {
        renderCharacterRig(
            vpMatrix = vpMatrix,
            x = x, y = y, z = z, yawDeg = yawDeg,
            profile = alien.colors,
            showOmnitrix = true,
            time = time,
            moveSpeed = moveSpeed,
            attackTimer = attackTimer,
            specialTimer = specialTimer,
            hurtTimer = hurtTimer,
            flashAmount = transformFlash,
            victoryPose = victoryPose,
            overrideScale = 1f
        )
    }

    fun renderVillain(
        vpMatrix: FloatArray,
        villain: VillainDefinition,
        x: Float, y: Float, z: Float,
        yawDeg: Float,
        time: Float,
        moveSpeed: Float,
        attackTimer: Float,
        hurtTimer: Float
    ) {
        val profile = AlienColorProfile(
            primaryHex = villain.primaryHex,
            secondaryHex = villain.secondaryHex,
            accentHex = villain.accentHex,
            eyeHex = villain.eyeHex,
            energyHex = villain.energyHex,
            bodyScale = villain.scale,
            widthScale = villain.widthScale,
            headScale = 1.05f,
            hasHorns = villain.hasHorns,
            hasTail = villain.hasTail,
            hasWings = villain.hasWings,
            hasCrystals = villain.hasCrystals,
            hasFlameCrown = villain.hasFlameCrown,
            hasShellOrArmor = true,
            hasHoverRing = villain.hasHoverRing,
            extraArms = villain.baseArchetype == EnemyArchetype.BOSS_AGGREGOR,
            floatHeight = if (villain.hasWings) 0.35f else 0f
        )
        renderCharacterRig(
            vpMatrix = vpMatrix,
            x = x, y = y, z = z, yawDeg = yawDeg,
            profile = profile,
            showOmnitrix = false,
            time = time,
            moveSpeed = moveSpeed,
            attackTimer = attackTimer,
            specialTimer = 0f,
            hurtTimer = hurtTimer,
            flashAmount = 0f,
            victoryPose = false,
            overrideScale = 1f
        )
    }

    fun renderAlly(
        vpMatrix: FloatArray,
        ally: com.example.data.model.AllyDefinition,
        x: Float, y: Float, z: Float,
        yawDeg: Float,
        time: Float,
        moveSpeed: Float,
        attackTimer: Float
    ) {
        val profile = AlienColorProfile(
            primaryHex = ally.primaryHex,
            secondaryHex = ally.secondaryHex,
            accentHex = ally.accentHex,
            eyeHex = ally.eyeHex,
            energyHex = ally.energyHex,
            bodyScale = ally.bodyScale,
            widthScale = if (ally.hasGiantGauntlets) ally.widthScale * 1.12f else ally.widthScale,
            headScale = 1.0f,
            hasHorns = false,
            hasTail = false,
            hasWings = ally.hasWings,
            hasCrystals = ally.hasGiantGauntlets,
            hasFlameCrown = false,
            hasShellOrArmor = ally.hasGiantGauntlets,
            hasHoverRing = ally.hasHoverRing,
            extraArms = false,
            floatHeight = if (ally.hasWings) 0.25f else 0f
        )
        renderCharacterRig(
            vpMatrix = vpMatrix,
            x = x, y = y, z = z, yawDeg = yawDeg,
            profile = profile,
            showOmnitrix = ally.id != "generator_rex" && ally.id != "zak_saturday",
            time = time,
            moveSpeed = moveSpeed,
            attackTimer = attackTimer,
            specialTimer = 0f,
            hurtTimer = 0f,
            flashAmount = 0f,
            victoryPose = false,
            overrideScale = 1f
        )
    }

    fun renderMinion(
        vpMatrix: FloatArray,
        archetype: EnemyArchetype,
        x: Float, y: Float, z: Float,
        yawDeg: Float,
        time: Float,
        moveSpeed: Float,
        hurtTimer: Float
    ) {
        val (p, s, a, e) = when (archetype) {
            EnemyArchetype.BIO_DRONE -> listOf(0xFF4F5D63, 0xFF1F262A, 0xFFFF385C, 0xFFFF4D6D)
            EnemyArchetype.KRAAHO_MERC -> listOf(0xFF8C3B2B, 0xFF2B1814, 0xFFFFB300, 0xFFFF7A18)
            EnemyArchetype.DNALIEN -> listOf(0xFF4C7A63, 0xFF1C2922, 0xFFA3E635, 0xFFFFFF66)
            EnemyArchetype.FOREVER_KNIGHT -> listOf(0xFF8E9AA3, 0xFF21262B, 0xFFFF385C, 0xFF00E5C3)
            EnemyArchetype.BOUNTY_HUNTER -> listOf(0xFF5D3A7A, 0xFF1F162B, 0xFF33CFFF, 0xFFFFD633)
            EnemyArchetype.INCURSEAN_SOLDIER -> listOf(0xFF3E7A3E, 0xFF162916, 0xFFA3E635, 0xFFFFD633)
            EnemyArchetype.PREDATOR_HOUND -> listOf(0xFF7A2828, 0xFF211010, 0xFFFF6D2E, 0xFFFF385C)
            else -> listOf(0xFF4F5D63, 0xFF1F262A, 0xFFFF385C, 0xFFFF4D6D)
        }
        val profile = AlienColorProfile(
            primaryHex = p, secondaryHex = s, accentHex = a, eyeHex = e, energyHex = e,
            bodyScale = if (archetype == EnemyArchetype.PREDATOR_HOUND) 0.78f else 0.88f,
            widthScale = if (archetype == EnemyArchetype.FOREVER_KNIGHT) 1.08f else 0.96f,
            hasHorns = archetype == EnemyArchetype.PREDATOR_HOUND || archetype == EnemyArchetype.DNALIEN,
            hasHoverRing = archetype == EnemyArchetype.BIO_DRONE,
            floatHeight = if (archetype == EnemyArchetype.BIO_DRONE) 0.45f else 0f
        )
        renderCharacterRig(
            vpMatrix = vpMatrix,
            x = x, y = y, z = z, yawDeg = yawDeg,
            profile = profile,
            showOmnitrix = false,
            time = time,
            moveSpeed = moveSpeed,
            attackTimer = 0f,
            specialTimer = 0f,
            hurtTimer = hurtTimer,
            flashAmount = 0f,
            victoryPose = false,
            overrideScale = 1f
        )
    }

    private fun renderCharacterRig(
        vpMatrix: FloatArray,
        x: Float, y: Float, z: Float,
        yawDeg: Float,
        profile: AlienColorProfile,
        showOmnitrix: Boolean,
        time: Float,
        moveSpeed: Float,
        attackTimer: Float,
        specialTimer: Float,
        hurtTimer: Float,
        flashAmount: Float,
        victoryPose: Boolean,
        overrideScale: Float
    ) {
        val sc = profile.bodyScale * overrideScale
        val w = profile.widthScale
        val walkSwing = sin(time * 10.5f) * (moveSpeed.coerceIn(0f, 1f) * 36f)
        val bob = abs(sin(time * 10.5f)) * (moveSpeed.coerceIn(0f, 1f) * 0.14f) + sin(time * 2.8f) * 0.04f
        val hover = profile.floatHeight * sc
        val attackSwing = if (attackTimer > 0f) sin(attackTimer * 22f) * 65f else 0f
        val specRaise = if (specialTimer > 0f) -78f else 0f
        val hitEmissive = if (hurtTimer > 0f) 0.85f else if (flashAmount > 0.2f) 0.9f else 0f
        val primary = if (hurtTimer > 0f) 0xFFFFFFFF else if (flashAmount > 0.35f) 0xFF2EF56A else profile.primaryHex
        val secondary = if (hurtTimer > 0f) 0xFFFFB0B0 else profile.secondaryHex
        val armorTex = draw.armorTex()

        Matrix.setIdentityM(rootM, 0)
        Matrix.translateM(rootM, 0, x, y + bob + hover, z)
        Matrix.rotateM(rootM, 0, yawDeg, 0f, 1f, 0f)
        if (attackTimer > 0f) Matrix.rotateM(rootM, 0, 14f, 1f, 0f, 0f)
        if (hurtTimer > 0f) Matrix.rotateM(rootM, 0, -14f, 1f, 0f, 0f)
        if (flashAmount > 0f) {
            Matrix.rotateM(rootM, 0, flashAmount * 540f, 0f, 1f, 0f)
        }
        Matrix.scaleM(rootM, 0, sc, sc, sc)

        // TORSO
        Matrix.setIdentityM(partM, 0)
        Matrix.multiplyMM(partM, 0, rootM, 0, translateScale(0f, 1.38f, 0f, 0.78f * w, 0.88f, 0.46f), 0)
        draw.drawPart(meshes.box, vpMatrix, partM, primary, emissive = hitEmissive, textureId = armorTex, texScaleX = 2f, texScaleY = 2f)

        // Chest Armor Plate / Accent V
        Matrix.setIdentityM(partM, 0)
        Matrix.multiplyMM(partM, 0, rootM, 0, translateScale(0f, 1.48f, 0.22f, 0.62f * w, 0.46f, 0.14f), 0)
        draw.drawPart(meshes.box, vpMatrix, partM, secondary, emissive = hitEmissive * 0.5f, textureId = armorTex)

        // Glowing Omnitrix Dial Badge on Hero Chest
        if (showOmnitrix) {
            Matrix.setIdentityM(partM, 0)
            Matrix.multiplyMM(partM, 0, rootM, 0, translateScale(0f, 1.48f, 0.31f, 0.24f, 0.24f, 0.08f), 0)
            draw.drawPart(meshes.cylinder, vpMatrix, partM, 0xFF0A140D)
            Matrix.setIdentityM(partM, 0)
            Matrix.multiplyMM(partM, 0, rootM, 0, translateScale(0f, 1.48f, 0.34f, 0.16f, 0.16f, 0.06f), 0)
            draw.drawPart(meshes.sphere, vpMatrix, partM, 0xFF2EF56A, emissive = 0.95f)
        } else {
            // Villain Energy Core
            Matrix.setIdentityM(partM, 0)
            Matrix.multiplyMM(partM, 0, rootM, 0, translateScale(0f, 1.48f, 0.31f, 0.20f, 0.20f, 0.10f), 0)
            draw.drawPart(meshes.sphere, vpMatrix, partM, profile.energyHex, emissive = 0.9f)
        }

        // Waist / Pelvis
        Matrix.setIdentityM(partM, 0)
        Matrix.multiplyMM(partM, 0, rootM, 0, translateScale(0f, 0.88f, 0f, 0.62f * w, 0.28f, 0.40f), 0)
        draw.drawPart(meshes.box, vpMatrix, partM, secondary, emissive = hitEmissive * 0.4f, textureId = armorTex)

        // HEAD
        val hs = profile.headScale
        Matrix.setIdentityM(partM, 0)
        Matrix.multiplyMM(partM, 0, rootM, 0, translateScale(0f, 2.06f + (hs - 1f) * 0.2f, 0.02f, 0.56f * hs, 0.56f * hs, 0.52f * hs), 0)
        draw.drawPart(meshes.sphere, vpMatrix, partM, primary, emissive = hitEmissive, textureId = armorTex, texScaleX = 2f, texScaleY = 2f)

        // Glowing Eyes / Visor
        Matrix.setIdentityM(partM, 0)
        Matrix.multiplyMM(partM, 0, rootM, 0, translateScale(-0.12f * hs, 2.10f + (hs - 1f) * 0.2f, 0.24f * hs, 0.13f * hs, 0.09f * hs, 0.08f), 0)
        draw.drawPart(meshes.box, vpMatrix, partM, profile.eyeHex, emissive = 1.0f)
        Matrix.setIdentityM(partM, 0)
        Matrix.multiplyMM(partM, 0, rootM, 0, translateScale(0.12f * hs, 2.10f + (hs - 1f) * 0.2f, 0.24f * hs, 0.13f * hs, 0.09f * hs, 0.08f), 0)
        draw.drawPart(meshes.box, vpMatrix, partM, profile.eyeHex, emissive = 1.0f)

        // Horns / Crest
        if (profile.hasHorns) {
            drawConeOffset(vpMatrix, -0.22f * hs, 2.38f, 0f, 0.12f, 0.36f, 0.12f, -22f, profile.accentHex)
            drawConeOffset(vpMatrix, 0.22f * hs, 2.38f, 0f, 0.12f, 0.36f, 0.12f, 22f, profile.accentHex)
        }

        // Flame Crown / Energy Halo
        if (profile.hasFlameCrown) {
            val flicker = 0.24f + abs(sin(time * 16f)) * 0.16f
            drawConeOffset(vpMatrix, 0f, 2.48f, -0.02f, 0.34f, 0.42f + flicker, 0.34f, 0f, profile.energyHex, 0.95f)
            drawConeOffset(vpMatrix, -0.14f, 2.38f, -0.04f, 0.18f, 0.30f, 0.18f, -15f, 0xFFFFD633, 0.95f)
            drawConeOffset(vpMatrix, 0.14f, 2.38f, -0.04f, 0.18f, 0.30f, 0.18f, 15f, 0xFFFFD633, 0.95f)
        }

        // Crystal Shoulder Spikes
        if (profile.hasCrystals) {
            drawConeOffset(vpMatrix, -0.58f * w, 1.88f, 0f, 0.24f, 0.56f, 0.24f, -35f, profile.accentHex, 0.45f)
            drawConeOffset(vpMatrix, 0.58f * w, 1.88f, 0f, 0.24f, 0.56f, 0.24f, 35f, profile.accentHex, 0.45f)
        }

        // ARMS (with Attack / Special / Victory Poses)
        val leftArmPitch = when {
            victoryPose -> -135f
            specialTimer > 0f -> specRaise
            attackTimer > 0f -> -attackSwing
            else -> walkSwing
        }
        val rightArmPitch = when {
            victoryPose -> -45f
            specialTimer > 0f -> specRaise
            attackTimer > 0f -> attackSwing - 45f
            else -> -walkSwing
        }
        drawLimb(vpMatrix, -0.56f * w, 1.66f, 0f, 0.24f * w, 0.72f, 0.24f, leftArmPitch, 0f, primary, secondary, armorTex, hitEmissive)
        drawLimb(vpMatrix, 0.56f * w, 1.66f, 0f, 0.24f * w, 0.72f, 0.24f, rightArmPitch, 0f, primary, secondary, armorTex, hitEmissive)

        // EXTRA ARMS (Four Arms / Spidermonkey / Aggregor!)
        if (profile.extraArms) {
            drawLimb(vpMatrix, -0.64f * w, 1.24f, 0.04f, 0.21f * w, 0.62f, 0.21f, -walkSwing * 0.8f - 20f, -18f, primary, profile.accentHex, armorTex, hitEmissive)
            drawLimb(vpMatrix, 0.64f * w, 1.24f, 0.04f, 0.21f * w, 0.62f, 0.21f, walkSwing * 0.8f - 20f, 18f, primary, profile.accentHex, armorTex, hitEmissive)
        }

        // LEGS
        drawLimb(vpMatrix, -0.22f * w, 0.78f, 0f, 0.25f * w, 0.76f, 0.26f, -walkSwing, 0f, secondary, primary, armorTex, hitEmissive)
        drawLimb(vpMatrix, 0.22f * w, 0.78f, 0f, 0.25f * w, 0.76f, 0.26f, walkSwing, 0f, secondary, primary, armorTex, hitEmissive)

        // Tail
        if (profile.hasTail) {
            val sway = sin(time * 6f) * 18f
            val m = FloatArray(16)
            Matrix.setIdentityM(m, 0)
            Matrix.translateM(m, 0, 0f, 0.82f, -0.34f)
            Matrix.rotateM(m, 0, -55f, 1f, 0f, 0f)
            Matrix.rotateM(m, 0, sway, 0f, 0f, 1f)
            Matrix.scaleM(m, 0, 0.16f, 0.88f, 0.16f)
            Matrix.multiplyMM(partM, 0, rootM, 0, m, 0)
            draw.drawPart(meshes.cone, vpMatrix, partM, primary, textureId = armorTex)
        }

        // Wings
        if (profile.hasWings) {
            val flap = sin(time * 11f) * 24f
            drawWing(vpMatrix, -0.34f * w, 1.56f, -0.26f, -1f, flap, profile.accentHex, profile.energyHex)
            drawWing(vpMatrix, 0.34f * w, 1.56f, -0.26f, 1f, -flap, profile.accentHex, profile.energyHex)
        }

        // Hover / Planetary / Clockwork Ring
        if (profile.hasHoverRing) {
            val m = FloatArray(16)
            Matrix.setIdentityM(m, 0)
            Matrix.translateM(m, 0, 0f, 1.32f, 0f)
            Matrix.rotateM(m, 0, time * 85f, 0f, 1f, 0f)
            Matrix.rotateM(m, 0, 22f, 1f, 0f, 0f)
            Matrix.scaleM(m, 0, 1.05f * w, 0.25f, 1.05f * w)
            Matrix.multiplyMM(partM, 0, rootM, 0, m, 0)
            draw.drawPart(meshes.ring, vpMatrix, partM, profile.energyHex, alpha = 0.85f, emissive = 0.92f)
        }

        // Transform DNA Spiral Flash Rings
        if (flashAmount > 0.02f) {
            for (k in 0..1) {
                val m = FloatArray(16)
                Matrix.setIdentityM(m, 0)
                Matrix.translateM(m, 0, 0f, 0.5f + k * 1.1f + (1f - flashAmount) * 0.6f, 0f)
                Matrix.rotateM(m, 0, time * 260f + k * 90f, 0f, 1f, 0f)
                val rs = 0.95f + (1f - flashAmount) * 1.4f
                Matrix.scaleM(m, 0, rs, 0.35f, rs)
                Matrix.multiplyMM(partM, 0, rootM, 0, m, 0)
                draw.drawPart(meshes.ring, vpMatrix, partM, 0xFF2EF56A, alpha = flashAmount.coerceIn(0f, 1f), emissive = 1f)
            }
        }
    }

    private fun drawLimb(
        vpMatrix: FloatArray,
        px: Float, py: Float, pz: Float,
        sx: Float, sy: Float, sz: Float,
        pitchDeg: Float, rollDeg: Float,
        mainColor: Long, fistColor: Long,
        texId: Int, emissive: Float
    ) {
        val m = FloatArray(16)
        Matrix.setIdentityM(m, 0)
        Matrix.translateM(m, 0, px, py, pz)
        Matrix.rotateM(m, 0, pitchDeg, 1f, 0f, 0f)
        Matrix.rotateM(m, 0, rollDeg, 0f, 0f, 1f)
        Matrix.translateM(m, 0, 0f, -sy * 0.44f, 0f)
        Matrix.scaleM(m, 0, sx, sy, sz)
        Matrix.multiplyMM(partM, 0, rootM, 0, m, 0)
        draw.drawPart(meshes.box, vpMatrix, partM, mainColor, emissive = emissive, textureId = texId)

        // End glove/boot
        val f = FloatArray(16)
        Matrix.setIdentityM(f, 0)
        Matrix.translateM(f, 0, px, py, pz)
        Matrix.rotateM(f, 0, pitchDeg, 1f, 0f, 0f)
        Matrix.rotateM(f, 0, rollDeg, 0f, 0f, 1f)
        Matrix.translateM(f, 0, 0f, -sy * 0.88f, 0.03f)
        Matrix.scaleM(f, 0, sx * 1.18f, sy * 0.28f, sz * 1.24f)
        Matrix.multiplyMM(partM, 0, rootM, 0, f, 0)
        draw.drawPart(meshes.box, vpMatrix, partM, fistColor, emissive = emissive * 0.5f, textureId = texId)
    }

    private fun drawWing(vpMatrix: FloatArray, px: Float, py: Float, pz: Float, side: Float, flapDeg: Float, color: Long, glow: Long) {
        val m = FloatArray(16)
        Matrix.setIdentityM(m, 0)
        Matrix.translateM(m, 0, px, py, pz)
        Matrix.rotateM(m, 0, flapDeg, 0f, 1f, 0f)
        Matrix.rotateM(m, 0, side * -18f, 0f, 0f, 1f)
        Matrix.translateM(m, 0, side * 0.55f, 0.1f, 0f)
        Matrix.scaleM(m, 0, 1.12f, 0.68f, 0.08f)
        Matrix.multiplyMM(partM, 0, rootM, 0, m, 0)
        draw.drawPart(meshes.box, vpMatrix, partM, color, emissive = 0.28f, alpha = 0.90f)
        Matrix.scaleM(partM, 0, 0.72f, 0.28f, 1.25f)
        draw.drawPart(meshes.box, vpMatrix, partM, glow, emissive = 0.75f, alpha = 0.8f)
    }

    private fun drawConeOffset(
        vpMatrix: FloatArray,
        tx: Float, ty: Float, tz: Float,
        sx: Float, sy: Float, sz: Float,
        rollDeg: Float, color: Long, emissive: Float = 0.2f
    ) {
        val m = FloatArray(16)
        Matrix.setIdentityM(m, 0)
        Matrix.translateM(m, 0, tx, ty, tz)
        Matrix.rotateM(m, 0, rollDeg, 0f, 0f, 1f)
        Matrix.scaleM(m, 0, sx, sy, sz)
        Matrix.multiplyMM(partM, 0, rootM, 0, m, 0)
        draw.drawPart(meshes.cone, vpMatrix, partM, color, emissive = emissive)
    }

    private fun translateScale(tx: Float, ty: Float, tz: Float, sx: Float, sy: Float, sz: Float): FloatArray {
        val m = FloatArray(16)
        Matrix.setIdentityM(m, 0)
        Matrix.translateM(m, 0, tx, ty, tz)
        Matrix.scaleM(m, 0, sx, sy, sz)
        return m
    }
}
