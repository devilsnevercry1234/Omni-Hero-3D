package com.example.engine3d

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.data.model.AlienDefinition
import com.example.data.model.MuseumBackdrop
import com.example.data.model.MuseumPose
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin

class MuseumGLSurfaceView(context: Context) : GLSurfaceView(context) {
    private val renderer = MuseumRenderer()

    init {
        setEGLContextClientVersion(2)
        setRenderer(renderer)
        renderMode = RENDERMODE_CONTINUOUSLY
    }

    fun updateExhibit(
        alien: AlienDefinition,
        pose: MuseumPose,
        backdrop: MuseumBackdrop,
        autoRotate: Boolean,
        yawDeg: Float,
        zoom: Float
    ) {
        renderer.alien = alien
        renderer.pose = pose
        renderer.backdrop = backdrop
        renderer.autoRotate = autoRotate
        renderer.manualYawDeg = yawDeg
        renderer.zoom = zoom.coerceIn(3.6f, 8.8f)
    }

    private class MuseumRenderer : Renderer {
        @Volatile var alien: AlienDefinition? = null
        @Volatile var pose: MuseumPose = MuseumPose.IDLE
        @Volatile var backdrop: MuseumBackdrop = MuseumBackdrop.OMNITRIX_LAB
        @Volatile var autoRotate: Boolean = true
        @Volatile var manualYawDeg: Float = 0f
        @Volatile var zoom: Float = 5.4f

        private val shader = OmniShader()
        private val meshes = MeshLibrary()
        private val textures = ProceduralTextures()
        private lateinit var draw: DrawHelper
        private lateinit var alienRenderer: AlienModelRenderer

        private val projM = FloatArray(16)
        private val viewM = FloatArray(16)
        private val vpM = FloatArray(16)
        private val pedM = FloatArray(16)
        private var time = 0f
        private var lastNs = System.nanoTime()

        override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
            GLES20.glEnable(GLES20.GL_DEPTH_TEST)
            GLES20.glEnable(GLES20.GL_BLEND)
            GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
            shader.compile()
            meshes.initAll()
            textures.initAll()
            draw = DrawHelper(shader, textures)
            alienRenderer = AlienModelRenderer(meshes, draw)
            lastNs = System.nanoTime()
        }

        override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
            GLES20.glViewport(0, 0, width, height)
            Matrix.perspectiveM(projM, 0, 44f, width.toFloat() / height.coerceAtLeast(1), 0.5f, 60f)
        }

        override fun onDrawFrame(gl: GL10?) {
            val now = System.nanoTime()
            val dt = ((now - lastNs) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastNs = now
            time += dt

            val bg = backdrop
            GLES20.glClearColor(bg.r, bg.g, bg.b, 1f)
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
            GLES20.glUseProgram(shader.programId)

            val yaw = manualYawDeg + if (autoRotate) time * 30f else 0f
            val camX = sin(Math.toRadians(yaw.toDouble())).toFloat() * zoom
            val camZ = cos(Math.toRadians(yaw.toDouble())).toFloat() * zoom
            val camY = 2.1f

            Matrix.setLookAtM(viewM, 0, camX, camY, camZ, 0f, 1.35f, 0f, 0f, 1f, 0f)
            Matrix.multiplyMM(vpM, 0, projM, 0, viewM, 0)

            GLES20.glUniform3f(shader.uLightDirLoc, 0.48f, 0.85f, 0.55f)
            GLES20.glUniform3f(shader.uFogColorLoc, bg.r, bg.g, bg.b)
            GLES20.glUniform1f(shader.uFogDensityLoc, 0.004f)
            GLES20.glUniform3f(shader.uCameraPosLoc, camX, camY, camZ)

            // Textured rotating museum turntable pedestal
            Matrix.setIdentityM(pedM, 0)
            Matrix.translateM(pedM, 0, 0f, -0.18f, 0f)
            Matrix.scaleM(pedM, 0, 3.2f, 0.36f, 3.2f)
            draw.drawPart(meshes.cylinder, vpM, pedM, 0xFF284235, textureId = textures.metalGridTex, texScaleX = 2f, texScaleY = 1f)

            Matrix.setIdentityM(pedM, 0)
            Matrix.translateM(pedM, 0, 0f, 0.04f, 0f)
            Matrix.scaleM(pedM, 0, 1.85f, 0.14f, 1.85f)
            draw.drawPart(meshes.ring, vpM, pedM, alien?.colors?.energyHex ?: 0xFF2EF56A, alpha = 0.85f, emissive = 0.95f)

            val current = alien ?: return
            val atk = if (pose == MuseumPose.STRIKE) ((time * 2f) % 0.5f) + 0.05f else 0f
            val spec = if (pose == MuseumPose.SPECIAL) 0.4f else 0f
            val vict = pose == MuseumPose.VICTORY
            alienRenderer.renderAlien(
                vpM, current,
                0f, 0.02f, 0f, 0f,
                time, if (pose == MuseumPose.STRIKE) 0.8f else 0f,
                atk, spec, 0f, 0f, vict
            )
        }
    }
}
