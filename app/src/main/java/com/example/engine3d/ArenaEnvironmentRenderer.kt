package com.example.engine3d

import android.opengl.Matrix
import com.example.data.model.ArenaBiome
import kotlin.math.cos
import kotlin.math.sin

class ArenaEnvironmentRenderer(
    private val meshes: MeshLibrary,
    private val textures: ProceduralTextures,
    private val draw: DrawHelper
) {
    private val m = FloatArray(16)

    fun renderArena(vpMatrix: FloatArray, biome: ArenaBiome, time: Float, arenaRadius: Float) {
        val floorTex = textures.floorTextureForKind(biome.textureKind)

        // Textured modern 3D arena floor
        Matrix.setIdentityM(m, 0)
        Matrix.scaleM(m, 0, arenaRadius + 14f, 1f, arenaRadius + 14f)
        draw.drawPart(
            meshes.groundQuad, vpMatrix, m,
            colorHex = 0xFFFFFFFF,
            emissive = 0.08f,
            textureId = floorTex,
            texScaleX = 11f, texScaleY = 11f
        )

        // Glowing central Omnitrix arena ring
        Matrix.setIdentityM(m, 0)
        Matrix.translateM(m, 0, 0f, 0.05f, 0f)
        Matrix.scaleM(m, 0, 4.2f, 0.08f, 4.2f)
        draw.drawPart(meshes.ring, vpMatrix, m, biome.accentHex, alpha = 0.72f, emissive = 0.9f)

        // Outer energy boundary ring
        Matrix.setIdentityM(m, 0)
        Matrix.translateM(m, 0, 0f, 0.14f, 0f)
        Matrix.scaleM(m, 0, arenaRadius, 0.28f, arenaRadius)
        draw.drawPart(meshes.ring, vpMatrix, m, biome.accentHex, alpha = 0.55f, emissive = 0.85f)

        // 10 perimeter 3D architecture landmarks (monoliths, spires, mesas, clockwork pillars)
        val pillarCount = 10
        for (i in 0 until pillarCount) {
            val angle = i * (Math.PI * 2.0 / pillarCount)
            val px = (cos(angle) * (arenaRadius + 2.2f)).toFloat()
            val pz = (sin(angle) * (arenaRadius + 2.2f)).toFloat()
            val h = 5.5f + (i % 3) * 2.8f

            Matrix.setIdentityM(m, 0)
            Matrix.translateM(m, 0, px, h * 0.5f, pz)
            Matrix.rotateM(m, 0, Math.toDegrees(angle).toFloat(), 0f, 1f, 0f)
            Matrix.scaleM(m, 0, 1.8f, h, 1.8f)
            val pillarColor = when (biome.textureKind) {
                0 -> 0xFFB0583A
                1 -> 0xFF3E5952
                2 -> 0xFF283454
                3 -> 0xFF422878
                else -> 0xFF6B5828
            }
            draw.drawPart(meshes.box, vpMatrix, m, pillarColor, textureId = floorTex, texScaleX = 1.5f, texScaleY = 3f)

            // Glowing beacon cap atop each pillar
            Matrix.setIdentityM(m, 0)
            Matrix.translateM(m, 0, px, h + 0.55f, pz)
            Matrix.scaleM(m, 0, 0.72f, 0.72f, 0.72f)
            draw.drawPart(meshes.sphere, vpMatrix, m, biome.accentHex, emissive = 0.96f)
        }

        // Giant rotating sky halo rings for futuristic modern depth
        Matrix.setIdentityM(m, 0)
        Matrix.translateM(m, 0, 0f, 9.5f, 0f)
        Matrix.rotateM(m, 0, time * 10f, 0f, 1f, 0f)
        Matrix.rotateM(m, 0, 14f, 1f, 0f, 0f)
        Matrix.scaleM(m, 0, arenaRadius + 5f, 0.45f, arenaRadius + 5f)
        draw.drawPart(meshes.ring, vpMatrix, m, biome.accentHex, alpha = 0.38f, emissive = 0.85f)

        if (biome.textureKind == 4) {
            // Monumental rotating Chronosapien / Undertown backdrop gear
            Matrix.setIdentityM(m, 0)
            Matrix.translateM(m, 0, 0f, 7.5f, -(arenaRadius + 5.5f))
            Matrix.rotateM(m, 0, 90f, 1f, 0f, 0f)
            Matrix.rotateM(m, 0, time * 18f, 0f, 1f, 0f)
            Matrix.scaleM(m, 0, 8.5f, 1.2f, 8.5f)
            draw.drawPart(meshes.ring, vpMatrix, m, 0xFFFFD633, alpha = 0.82f, emissive = 0.42f)
        }
    }

    fun renderShadow(vpMatrix: FloatArray, x: Float, z: Float, radius: Float) {
        Matrix.setIdentityM(m, 0)
        Matrix.translateM(m, 0, x, 0.03f, z)
        Matrix.scaleM(m, 0, radius, 1f, radius)
        draw.drawPart(meshes.disc, vpMatrix, m, 0xFF000000, alpha = 0.42f, emissive = 0f)
    }

    fun renderProjectile(vpMatrix: FloatArray, x: Float, y: Float, z: Float, radius: Float, colorHex: Long) {
        Matrix.setIdentityM(m, 0)
        Matrix.translateM(m, 0, x, y, z)
        Matrix.scaleM(m, 0, radius * 2f, radius * 2f, radius * 2f)
        draw.drawPart(meshes.sphere, vpMatrix, m, colorHex, emissive = 1.0f)
    }

    fun renderShockwave(vpMatrix: FloatArray, x: Float, y: Float, z: Float, radius: Float, colorHex: Long, alpha: Float) {
        Matrix.setIdentityM(m, 0)
        Matrix.translateM(m, 0, x, y, z)
        Matrix.scaleM(m, 0, radius, 0.25f, radius)
        draw.drawPart(meshes.ring, vpMatrix, m, colorHex, alpha = alpha.coerceIn(0f, 1f), emissive = 1.0f)
    }

    fun renderParticle(vpMatrix: FloatArray, x: Float, y: Float, z: Float, size: Float, colorHex: Long, alpha: Float) {
        Matrix.setIdentityM(m, 0)
        Matrix.translateM(m, 0, x, y, z)
        Matrix.scaleM(m, 0, size, size, size)
        draw.drawPart(meshes.box, vpMatrix, m, colorHex, alpha = alpha.coerceIn(0f, 1f), emissive = 0.95f)
    }
}
