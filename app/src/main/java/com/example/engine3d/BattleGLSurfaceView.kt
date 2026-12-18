package com.example.engine3d

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class BattleGLSurfaceView(
    context: Context,
    private val controller: BattleSceneController
) : GLSurfaceView(context) {
    init {
        setEGLContextClientVersion(2)
        setRenderer(BattleRenderer(controller))
        renderMode = RENDERMODE_CONTINUOUSLY
    }

    private class BattleRenderer(private val ctrl: BattleSceneController) : Renderer {
        private val shader = OmniShader()
        private val meshes = MeshLibrary()
        private val textures = ProceduralTextures()
        private lateinit var draw: DrawHelper
        private lateinit var aliens: AlienModelRenderer
        private lateinit var arena: ArenaEnvironmentRenderer

        private val projM = FloatArray(16)
        private val viewM = FloatArray(16)
        private val vpM = FloatArray(16)
        private var lastNs = System.nanoTime()

        override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
            GLES20.glEnable(GLES20.GL_DEPTH_TEST)
            GLES20.glEnable(GLES20.GL_BLEND)
            GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
            shader.compile()
            meshes.initAll()
            textures.initAll()
            draw = DrawHelper(shader, textures)
            aliens = AlienModelRenderer(meshes, draw)
            arena = ArenaEnvironmentRenderer(meshes, textures, draw)
            lastNs = System.nanoTime()
        }

        override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
            GLES20.glViewport(0, 0, width, height)
            val aspect = width.toFloat() / height.coerceAtLeast(1)
            Matrix.perspectiveM(projM, 0, 52f, aspect, 0.5f, 120f)
        }

        override fun onDrawFrame(gl: GL10?) {
            val now = System.nanoTime()
            val dt = ((now - lastNs) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastNs = now
            ctrl.step(dt)

            val b = ctrl.biome
            GLES20.glClearColor(b.skyTopR, b.skyTopG, b.skyTopB, 1f)
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
            GLES20.glUseProgram(shader.programId)

            val pitchRad = Math.toRadians(ctrl.cameraPitch.toDouble())
            val yawRad = Math.toRadians(ctrl.cameraYawOffset.toDouble())
            val sx = if (ctrl.shakeTimer > 0f) (Random.nextFloat() - 0.5f) * ctrl.shakeIntensity else 0f
            val sy = if (ctrl.shakeTimer > 0f) (Random.nextFloat() - 0.5f) * ctrl.shakeIntensity else 0f

            val camX = ctrl.playerX + (sin(yawRad) * cos(pitchRad) * ctrl.cameraDist).toFloat() + sx
            val camY = (sin(pitchRad) * ctrl.cameraDist).toFloat() + 1.6f + sy
            val camZ = ctrl.playerZ + (cos(yawRad) * cos(pitchRad) * ctrl.cameraDist).toFloat()

            Matrix.setLookAtM(viewM, 0, camX, camY, camZ, ctrl.playerX, 1.3f, ctrl.playerZ, 0f, 1f, 0f)
            Matrix.multiplyMM(vpM, 0, projM, 0, viewM, 0)

            GLES20.glUniform3f(shader.uLightDirLoc, 0.45f, 0.85f, 0.42f)
            GLES20.glUniform3f(shader.uFogColorLoc, b.fogR, b.fogG, b.fogB)
            GLES20.glUniform1f(shader.uFogDensityLoc, 0.0013f)
            GLES20.glUniform3f(shader.uCameraPosLoc, camX, camY, camZ)

            arena.renderArena(vpM, b, ctrl.time, ctrl.arenaRadius)

            // Hero Shadow + 3D Articulated Alien Model
            arena.renderShadow(vpM, ctrl.playerX, ctrl.playerZ, 1.05f * ctrl.currentAlien.colors.bodyScale)
            val moving = kotlin.math.hypot(ctrl.moveInputX, ctrl.moveInputY)
            aliens.renderAlien(
                vpM, ctrl.currentAlien,
                ctrl.playerX, ctrl.playerY, ctrl.playerZ, ctrl.playerYaw,
                ctrl.time, moving, ctrl.attackTimer, ctrl.specialTimer,
                ctrl.hurtTimer, ctrl.transformFlash
            )

            // Crossover 3D AI Allies (Generator Rex, Ben 23, Gwen 10, Ben 10,000, Zak Saturday)
            for (ally in ctrl.allies.toList()) {
                arena.renderShadow(vpM, ally.x, ally.z, 0.98f * ally.def.bodyScale)
                aliens.renderAlly(vpM, ally.def, ally.x, 0f, ally.z, ally.yawDeg, ctrl.time, ally.moveAnim, ally.attackTimer)
            }

            // Enemies & Villain Boss
            for (e in ctrl.enemies.toList()) {
                val shadowR = if (e.isBoss) 1.85f else 0.9f
                arena.renderShadow(vpM, e.x, e.z, shadowR)
                if (e.villain != null) {
                    aliens.renderVillain(vpM, e.villain, e.x, 0f, e.z, e.yawDeg, ctrl.time, 0.65f, e.attackTimer, e.hurtTimer)
                } else {
                    aliens.renderMinion(vpM, e.archetype, e.x, 0f, e.z, e.yawDeg, ctrl.time, 0.7f, e.hurtTimer)
                }
            }

            // Projectiles
            for (p in ctrl.projectiles.toList()) {
                arena.renderProjectile(vpM, p.x, p.y, p.z, p.radius, p.colorHex)
            }

            // Shockwaves & Particles
            for (s in ctrl.shockwaves.toList()) {
                arena.renderShockwave(vpM, s.x, 0.16f, s.z, s.radius, s.colorHex, s.life / s.maxLife)
            }
            for (pt in ctrl.particles.toList()) {
                arena.renderParticle(vpM, pt.x, pt.y, pt.z, pt.size, pt.colorHex, pt.life / pt.maxLife)
            }
        }
    }
}
