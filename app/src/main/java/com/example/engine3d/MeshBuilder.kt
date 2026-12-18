package com.example.engine3d

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class GlMesh(vertices: FloatArray) {
    // Interleaved layout: px, py, pz, nx, ny, nz, u, v (8 floats per vertex)
    val vertexCount: Int = vertices.size / 8
    private val buffer: FloatBuffer = ByteBuffer
        .allocateDirect(vertices.size * 4)
        .order(ByteOrder.nativeOrder())
        .asFloatBuffer()
        .apply {
            put(vertices)
            position(0)
        }

    fun bindAndDraw(shader: OmniShader) {
        val stride = 8 * 4
        buffer.position(0)
        GLES20.glEnableVertexAttribArray(shader.aPositionLoc)
        GLES20.glVertexAttribPointer(shader.aPositionLoc, 3, GLES20.GL_FLOAT, false, stride, buffer)

        buffer.position(3)
        GLES20.glEnableVertexAttribArray(shader.aNormalLoc)
        GLES20.glVertexAttribPointer(shader.aNormalLoc, 3, GLES20.GL_FLOAT, false, stride, buffer)

        buffer.position(6)
        GLES20.glEnableVertexAttribArray(shader.aTexCoordLoc)
        GLES20.glVertexAttribPointer(shader.aTexCoordLoc, 2, GLES20.GL_FLOAT, false, stride, buffer)

        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, vertexCount)
    }
}

class MeshLibrary {
    lateinit var box: GlMesh
    lateinit var sphere: GlMesh
    lateinit var cylinder: GlMesh
    lateinit var cone: GlMesh
    lateinit var ring: GlMesh
    lateinit var groundQuad: GlMesh
    lateinit var disc: GlMesh

    fun initAll() {
        box = MeshBuilder.createBox()
        sphere = MeshBuilder.createSphere(12, 16)
        cylinder = MeshBuilder.createCylinder(12)
        cone = MeshBuilder.createCone(10)
        ring = MeshBuilder.createTorus(22, 8, 1.0f, 0.12f)
        groundQuad = MeshBuilder.createGroundQuad()
        disc = MeshBuilder.createDisc(20)
    }
}

object MeshBuilder {
    private fun MutableList<Float>.v(px: Float, py: Float, pz: Float, nx: Float, ny: Float, nz: Float, u: Float, v: Float) {
        add(px); add(py); add(pz); add(nx); add(ny); add(nz); add(u); add(v)
    }

    fun createGroundQuad(): GlMesh {
        val d = ArrayList<Float>(6 * 8)
        // Two triangles lying on XZ plane facing +Y
        d.v(-1f, 0f, -1f, 0f, 1f, 0f, 0f, 0f)
        d.v(-1f, 0f, 1f, 0f, 1f, 0f, 0f, 1f)
        d.v(1f, 0f, 1f, 0f, 1f, 0f, 1f, 1f)
        d.v(-1f, 0f, -1f, 0f, 1f, 0f, 0f, 0f)
        d.v(1f, 0f, 1f, 0f, 1f, 0f, 1f, 1f)
        d.v(1f, 0f, -1f, 0f, 1f, 0f, 1f, 0f)
        return GlMesh(d.toFloatArray())
    }

    fun createDisc(segments: Int): GlMesh {
        val d = ArrayList<Float>(segments * 3 * 8)
        for (i in 0 until segments) {
            val a0 = (i.toDouble() / segments) * 2.0 * PI
            val a1 = ((i + 1).toDouble() / segments) * 2.0 * PI
            val x0 = cos(a0).toFloat(); val z0 = sin(a0).toFloat()
            val x1 = cos(a1).toFloat(); val z1 = sin(a1).toFloat()
            d.v(0f, 0f, 0f, 0f, 1f, 0f, 0.5f, 0.5f)
            d.v(x1, 0f, z1, 0f, 1f, 0f, 0.5f + x1 * 0.5f, 0.5f + z1 * 0.5f)
            d.v(x0, 0f, z0, 0f, 1f, 0f, 0.5f + x0 * 0.5f, 0.5f + z0 * 0.5f)
        }
        return GlMesh(d.toFloatArray())
    }

    fun createBox(): GlMesh {
        val d = ArrayList<Float>(36 * 8)
        val faces = arrayOf(
            // front +Z
            arrayOf(floatArrayOf(-0.5f,-0.5f,0.5f), floatArrayOf(0.5f,-0.5f,0.5f), floatArrayOf(0.5f,0.5f,0.5f), floatArrayOf(-0.5f,0.5f,0.5f), floatArrayOf(0f,0f,1f)),
            // back -Z
            arrayOf(floatArrayOf(0.5f,-0.5f,-0.5f), floatArrayOf(-0.5f,-0.5f,-0.5f), floatArrayOf(-0.5f,0.5f,-0.5f), floatArrayOf(0.5f,0.5f,-0.5f), floatArrayOf(0f,0f,-1f)),
            // left -X
            arrayOf(floatArrayOf(-0.5f,-0.5f,-0.5f), floatArrayOf(-0.5f,-0.5f,0.5f), floatArrayOf(-0.5f,0.5f,0.5f), floatArrayOf(-0.5f,0.5f,-0.5f), floatArrayOf(-1f,0f,0f)),
            // right +X
            arrayOf(floatArrayOf(0.5f,-0.5f,0.5f), floatArrayOf(0.5f,-0.5f,-0.5f), floatArrayOf(0.5f,0.5f,-0.5f), floatArrayOf(0.5f,0.5f,0.5f), floatArrayOf(1f,0f,0f)),
            // top +Y
            arrayOf(floatArrayOf(-0.5f,0.5f,0.5f), floatArrayOf(0.5f,0.5f,0.5f), floatArrayOf(0.5f,0.5f,-0.5f), floatArrayOf(-0.5f,0.5f,-0.5f), floatArrayOf(0f,1f,0f)),
            // bottom -Y
            arrayOf(floatArrayOf(-0.5f,-0.5f,-0.5f), floatArrayOf(0.5f,-0.5f,-0.5f), floatArrayOf(0.5f,-0.5f,0.5f), floatArrayOf(-0.5f,-0.5f,0.5f), floatArrayOf(0f,-1f,0f))
        )
        for (f in faces) {
            val n = f[4]
            d.v(f[0][0],f[0][1],f[0][2], n[0],n[1],n[2], 0f,1f)
            d.v(f[1][0],f[1][1],f[1][2], n[0],n[1],n[2], 1f,1f)
            d.v(f[2][0],f[2][1],f[2][2], n[0],n[1],n[2], 1f,0f)
            d.v(f[0][0],f[0][1],f[0][2], n[0],n[1],n[2], 0f,1f)
            d.v(f[2][0],f[2][1],f[2][2], n[0],n[1],n[2], 1f,0f)
            d.v(f[3][0],f[3][1],f[3][2], n[0],n[1],n[2], 0f,0f)
        }
        return GlMesh(d.toFloatArray())
    }

    fun createSphere(stacks: Int, slices: Int): GlMesh {
        val d = ArrayList<Float>(stacks * slices * 6 * 8)
        for (i in 0 until stacks) {
            val v0 = i.toFloat() / stacks
            val v1 = (i + 1).toFloat() / stacks
            val phi0 = v0 * PI
            val phi1 = v1 * PI
            for (j in 0 until slices) {
                val u0 = j.toFloat() / slices
                val u1 = (j + 1).toFloat() / slices
                val th0 = u0 * 2.0 * PI
                val th1 = u1 * 2.0 * PI

                val p00 = spherePt(phi0, th0)
                val p10 = spherePt(phi1, th0)
                val p11 = spherePt(phi1, th1)
                val p01 = spherePt(phi0, th1)

                d.v(p00[0]*0.5f,p00[1]*0.5f,p00[2]*0.5f, p00[0],p00[1],p00[2], u0,v0)
                d.v(p10[0]*0.5f,p10[1]*0.5f,p10[2]*0.5f, p10[0],p10[1],p10[2], u0,v1)
                d.v(p11[0]*0.5f,p11[1]*0.5f,p11[2]*0.5f, p11[0],p11[1],p11[2], u1,v1)

                d.v(p00[0]*0.5f,p00[1]*0.5f,p00[2]*0.5f, p00[0],p00[1],p00[2], u0,v0)
                d.v(p11[0]*0.5f,p11[1]*0.5f,p11[2]*0.5f, p11[0],p11[1],p11[2], u1,v1)
                d.v(p01[0]*0.5f,p01[1]*0.5f,p01[2]*0.5f, p01[0],p01[1],p01[2], u1,v0)
            }
        }
        return GlMesh(d.toFloatArray())
    }

    private fun spherePt(phi: Double, th: Double): FloatArray = floatArrayOf(
        (sin(phi) * cos(th)).toFloat(),
        cos(phi).toFloat(),
        (sin(phi) * sin(th)).toFloat()
    )

    fun createCylinder(segments: Int): GlMesh {
        val d = ArrayList<Float>(segments * 12 * 8)
        for (i in 0 until segments) {
            val u0 = i.toFloat() / segments
            val u1 = (i + 1).toFloat() / segments
            val a0 = u0 * 2.0 * PI
            val a1 = u1 * 2.0 * PI
            val x0 = cos(a0).toFloat() * 0.5f; val z0 = sin(a0).toFloat() * 0.5f
            val x1 = cos(a1).toFloat() * 0.5f; val z1 = sin(a1).toFloat() * 0.5f
            val nx0 = cos(a0).toFloat(); val nz0 = sin(a0).toFloat()
            val nx1 = cos(a1).toFloat(); val nz1 = sin(a1).toFloat()
            // side
            d.v(x0, -0.5f, z0, nx0, 0f, nz0, u0, 1f)
            d.v(x1, -0.5f, z1, nx1, 0f, nz1, u1, 1f)
            d.v(x1, 0.5f, z1, nx1, 0f, nz1, u1, 0f)
            d.v(x0, -0.5f, z0, nx0, 0f, nz0, u0, 1f)
            d.v(x1, 0.5f, z1, nx1, 0f, nz1, u1, 0f)
            d.v(x0, 0.5f, z0, nx0, 0f, nz0, u0, 0f)
            // top
            d.v(0f, 0.5f, 0f, 0f, 1f, 0f, 0.5f, 0.5f)
            d.v(x1, 0.5f, z1, 0f, 1f, 0f, 0.5f + x1, 0.5f + z1)
            d.v(x0, 0.5f, z0, 0f, 1f, 0f, 0.5f + x0, 0.5f + z0)
            // bottom
            d.v(0f, -0.5f, 0f, 0f, -1f, 0f, 0.5f, 0.5f)
            d.v(x0, -0.5f, z0, 0f, -1f, 0f, 0.5f + x0, 0.5f + z0)
            d.v(x1, -0.5f, z1, 0f, -1f, 0f, 0.5f + x1, 0.5f + z1)
        }
        return GlMesh(d.toFloatArray())
    }

    fun createCone(segments: Int): GlMesh {
        val d = ArrayList<Float>(segments * 6 * 8)
        for (i in 0 until segments) {
            val u0 = i.toFloat() / segments
            val u1 = (i + 1).toFloat() / segments
            val a0 = u0 * 2.0 * PI
            val a1 = u1 * 2.0 * PI
            val x0 = cos(a0).toFloat() * 0.5f; val z0 = sin(a0).toFloat() * 0.5f
            val x1 = cos(a1).toFloat() * 0.5f; val z1 = sin(a1).toFloat() * 0.5f
            val nx0 = cos(a0).toFloat() * 0.89f; val nz0 = sin(a0).toFloat() * 0.89f
            val nx1 = cos(a1).toFloat() * 0.89f; val nz1 = sin(a1).toFloat() * 0.89f
            d.v(x0, -0.5f, z0, nx0, 0.45f, nz0, u0, 1f)
            d.v(x1, -0.5f, z1, nx1, 0.45f, nz1, u1, 1f)
            d.v(0f, 0.5f, 0f, (nx0+nx1)*0.5f, 0.45f, (nz0+nz1)*0.5f, (u0+u1)*0.5f, 0f)
            d.v(0f, -0.5f, 0f, 0f, -1f, 0f, 0.5f, 0.5f)
            d.v(x0, -0.5f, z0, 0f, -1f, 0f, 0.5f + x0, 0.5f + z0)
            d.v(x1, -0.5f, z1, 0f, -1f, 0f, 0.5f + x1, 0.5f + z1)
        }
        return GlMesh(d.toFloatArray())
    }

    fun createTorus(majorSegs: Int, minorSegs: Int, majorR: Float, minorR: Float): GlMesh {
        val d = ArrayList<Float>(majorSegs * minorSegs * 6 * 8)
        for (i in 0 until majorSegs) {
            val u0 = i.toFloat() / majorSegs
            val u1 = (i + 1).toFloat() / majorSegs
            val th0 = u0 * 2.0 * PI
            val th1 = u1 * 2.0 * PI
            for (j in 0 until minorSegs) {
                val v0 = j.toFloat() / minorSegs
                val v1 = (j + 1).toFloat() / minorSegs
                val ph0 = v0 * 2.0 * PI
                val ph1 = v1 * 2.0 * PI
                val a = torusPt(th0, ph0, majorR, minorR)
                val b = torusPt(th1, ph0, majorR, minorR)
                val c = torusPt(th1, ph1, majorR, minorR)
                val e = torusPt(th0, ph1, majorR, minorR)
                d.v(a[0],a[1],a[2], a[3],a[4],a[5], u0,v0)
                d.v(b[0],b[1],b[2], b[3],b[4],b[5], u1,v0)
                d.v(c[0],c[1],c[2], c[3],c[4],c[5], u1,v1)
                d.v(a[0],a[1],a[2], a[3],a[4],a[5], u0,v0)
                d.v(c[0],c[1],c[2], c[3],c[4],c[5], u1,v1)
                d.v(e[0],e[1],e[2], e[3],e[4],e[5], u0,v1)
            }
        }
        return GlMesh(d.toFloatArray())
    }

    private fun torusPt(th: Double, ph: Double, rMaj: Float, rMin: Float): FloatArray {
        val ct = cos(th).toFloat(); val st = sin(th).toFloat()
        val cp = cos(ph).toFloat(); val sp = sin(ph).toFloat()
        val r = rMaj + rMin * cp
        return floatArrayOf(r * ct, rMin * sp, r * st, cp * ct, sp, cp * st)
    }
}
