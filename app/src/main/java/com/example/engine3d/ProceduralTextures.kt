package com.example.engine3d

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.opengl.GLES20
import android.opengl.GLUtils
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Generates crisp procedural 2D surface textures uploaded to OpenGL ES with mipmaps
 * so every 3D environment and alien armor surface has modern micro-detail.
 */
class ProceduralTextures {
    var canyonTex: Int = 0
    var metalGridTex: Int = 0
    var neonCityTex: Int = 0
    var cosmicTex: Int = 0
    var clockworkTex: Int = 0
    var alienArmorTex: Int = 0

    fun initAll() {
        canyonTex = uploadBitmap(makeCanyonBitmap())
        metalGridTex = uploadBitmap(makeMetalGridBitmap())
        neonCityTex = uploadBitmap(makeNeonCityBitmap())
        cosmicTex = uploadBitmap(makeCosmicBitmap())
        clockworkTex = uploadBitmap(makeClockworkBitmap())
        alienArmorTex = uploadBitmap(makeAlienArmorBitmap())
    }

    fun floorTextureForKind(kind: Int): Int = when (kind) {
        0 -> canyonTex
        1 -> metalGridTex
        2 -> neonCityTex
        3 -> cosmicTex
        4 -> clockworkTex
        else -> metalGridTex
    }

    private fun uploadBitmap(bmp: Bitmap): Int {
        val ids = IntArray(1)
        GLES20.glGenTextures(1, ids, 0)
        val id = ids[0]
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, id)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR_MIPMAP_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_REPEAT)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_REPEAT)
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0)
        GLES20.glGenerateMipmap(GLES20.GL_TEXTURE_2D)
        bmp.recycle()
        return id
    }

    private fun makeCanyonBitmap(): Bitmap {
        val s = 256
        val bmp = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = LinearGradient(0f, 0f, s.toFloat(), s.toFloat(), Color.rgb(122, 58, 38), Color.rgb(86, 38, 28), Shader.TileMode.MIRROR)
        c.drawRect(0f, 0f, s.toFloat(), s.toFloat(), p)
        p.shader = null
        val rng = Random(42)
        // Sedimentary rock bands
        for (i in 0 until 24) {
            val y = i * 11f
            p.color = Color.argb(38, 175, 92, 56)
            p.strokeWidth = 3f + rng.nextFloat() * 4f
            c.drawLine(0f, y, s.toFloat(), y + (rng.nextFloat() - 0.5f) * 16f, p)
        }
        // Subtle mineral speckles
        for (i in 0 until 450) {
            p.color = if (i % 3 == 0) Color.argb(40, 255, 160, 100) else Color.argb(45, 40, 18, 14)
            c.drawCircle(rng.nextFloat() * s, rng.nextFloat() * s, 1f + rng.nextFloat() * 2.8f, p)
        }
        // Tactical cracks
        p.style = Paint.Style.STROKE
        p.color = Color.argb(90, 48, 20, 14)
        p.strokeWidth = 2f
        for (i in 0 until 12) {
            val x0 = rng.nextFloat() * s
            val y0 = rng.nextFloat() * s
            c.drawLine(x0, y0, x0 + (rng.nextFloat() - 0.5f) * 60f, y0 + (rng.nextFloat() - 0.5f) * 60f, p)
        }
        return bmp
    }

    private fun makeMetalGridBitmap(): Bitmap {
        val s = 256
        val bmp = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        c.drawColor(Color.rgb(28, 39, 36))
        // Panel bevels
        p.style = Paint.Style.STROKE
        p.color = Color.rgb(58, 84, 76)
        p.strokeWidth = 4f
        for (i in 0..4) {
            val off = i * 64f
            c.drawLine(off, 0f, off, s.toFloat(), p)
            c.drawLine(0f, off, s.toFloat(), off, p)
        }
        // Glowing emerald tech seams
        p.color = Color.argb(120, 46, 245, 106)
        p.strokeWidth = 1.8f
        c.drawRect(8f, 8f, s - 8f, s - 8f, p)
        c.drawLine(128f, 0f, 128f, 256f, p)
        c.drawLine(0f, 128f, 256f, 128f, p)
        // Corner rivets
        p.style = Paint.Style.FILL
        p.color = Color.rgb(112, 145, 134)
        for (gx in 0 until 4) {
            for (gy in 0 until 4) {
                val x = gx * 64f + 10f
                val y = gy * 64f + 10f
                c.drawCircle(x, y, 3f, p)
                c.drawCircle(x + 44f, y + 44f, 3f, p)
            }
        }
        return bmp
    }

    private fun makeNeonCityBitmap(): Bitmap {
        val s = 256
        val bmp = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        c.drawColor(Color.rgb(20, 26, 40))
        val rng = Random(99)
        // Wet asphalt sheen
        for (i in 0 until 320) {
            p.color = Color.argb(26, 70, 115, 160)
            c.drawCircle(rng.nextFloat() * s, rng.nextFloat() * s, 2f + rng.nextFloat() * 8f, p)
        }
        // Teal neon crosswalk / road grid lines
        p.style = Paint.Style.STROKE
        p.color = Color.argb(145, 0, 229, 195)
        p.strokeWidth = 3f
        c.drawLine(0f, 64f, 256f, 64f, p)
        c.drawLine(0f, 192f, 256f, 192f, p)
        p.color = Color.argb(105, 46, 245, 106)
        p.strokeWidth = 2f
        c.drawLine(128f, 0f, 128f, 256f, p)
        // Side panel hash
        p.color = Color.argb(55, 180, 230, 255)
        for (i in 0 until 8) {
            c.drawLine(i * 32f + 8f, 120f, i * 32f + 22f, 136f, p)
        }
        return bmp
    }

    private fun makeCosmicBitmap(): Bitmap {
        val s = 256
        val bmp = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = RadialGradient(128f, 128f, 180f, Color.rgb(46, 24, 92), Color.rgb(15, 10, 34), Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, s.toFloat(), s.toFloat(), p)
        p.shader = null
        val rng = Random(77)
        // Stars
        for (i in 0 until 180) {
            p.color = Color.argb(120 + rng.nextInt(135), 220, 200, 255)
            c.drawCircle(rng.nextFloat() * s, rng.nextFloat() * s, 0.8f + rng.nextFloat() * 1.8f, p)
        }
        // Geometric cube lines
        p.style = Paint.Style.STROKE
        p.color = Color.argb(130, 168, 85, 247)
        p.strokeWidth = 2.5f
        c.drawRect(12f, 12f, 244f, 244f, p)
        c.drawCircle(128f, 128f, 88f, p)
        c.drawLine(128f, 0f, 128f, 256f, p)
        c.drawLine(0f, 128f, 256f, 128f, p)
        return bmp
    }

    private fun makeClockworkBitmap(): Bitmap {
        val s = 256
        val bmp = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        c.drawColor(Color.rgb(24, 34, 30))
        // Interlocking brass & lime rings
        p.style = Paint.Style.STROKE
        p.color = Color.rgb(166, 134, 52)
        p.strokeWidth = 5f
        c.drawCircle(128f, 128f, 96f, p)
        c.drawCircle(128f, 128f, 54f, p)
        p.color = Color.argb(130, 163, 230, 53)
        p.strokeWidth = 2f
        c.drawCircle(128f, 128f, 75f, p)
        // Gear teeth
        p.color = Color.rgb(198, 160, 62)
        p.strokeWidth = 6f
        for (i in 0 until 12) {
            val a = i * (Math.PI * 2 / 12)
            val x1 = (128 + cos(a) * 84).toFloat()
            val y1 = (128 + sin(a) * 84).toFloat()
            val x2 = (128 + cos(a) * 112).toFloat()
            val y2 = (128 + sin(a) * 112).toFloat()
            c.drawLine(x1, y1, x2, y2, p)
        }
        p.color = Color.argb(90, 46, 245, 106)
        p.strokeWidth = 2f
        c.drawRect(4f, 4f, 252f, 252f, p)
        return bmp
    }

    private fun makeAlienArmorBitmap(): Bitmap {
        val s = 128
        val bmp = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        // Bright neutral base so vertex/uniform tint preserves exact alien colors while adding depth
        c.drawColor(Color.rgb(228, 232, 230))
        p.style = Paint.Style.STROKE
        p.color = Color.argb(48, 20, 30, 26)
        p.strokeWidth = 2f
        val step = 24f
        for (y in 0..6) {
            for (x in 0..6) {
                val cx = x * step + if (y % 2 == 0) 0f else step * 0.5f
                val cy = y * step
                c.drawCircle(cx, cy, 12f, p)
            }
        }
        p.style = Paint.Style.FILL
        val rng = Random(12)
        for (i in 0 until 90) {
            p.color = Color.argb(26, 255, 255, 255)
            c.drawCircle(rng.nextFloat() * s, rng.nextFloat() * s, 1f + rng.nextFloat() * 3f, p)
        }
        return bmp
    }
}
