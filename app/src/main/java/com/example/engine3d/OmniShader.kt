package com.example.engine3d

import android.opengl.GLES20

/**
 * Modern OpenGL ES 2.0 shader supporting:
 * - Procedural 2D texture mapping with tiling scale
 * - Dual key + cool rim lighting with Blinn-Phong specular highlight
 * - Emissive glow multiplier for Omnitrix cores, lasers, fire, and holo-rings
 * - Atmospheric exponential distance fog matching each biome
 */
class OmniShader {
    var programId: Int = 0
        private set

    var uMvpMatrixLoc: Int = 0
    var uModelMatrixLoc: Int = 0
    var uColorLoc: Int = 0
    var uEmissiveLoc: Int = 0
    var uLightDirLoc: Int = 0
    var uFogColorLoc: Int = 0
    var uFogDensityLoc: Int = 0
    var uCameraPosLoc: Int = 0
    var uUseTextureLoc: Int = 0
    var uTexScaleLoc: Int = 0
    var uTextureLoc: Int = 0

    var aPositionLoc: Int = 0
    var aNormalLoc: Int = 0
    var aTexCoordLoc: Int = 0

    private val vertexShaderCode = """
        uniform mat4 uMVPMatrix;
        uniform mat4 uModelMatrix;
        uniform vec2 uTexScale;
        attribute vec3 aPosition;
        attribute vec3 aNormal;
        attribute vec2 aTexCoord;
        varying vec3 vWorldNormal;
        varying vec3 vWorldPos;
        varying vec2 vTexCoord;
        void main() {
            vec4 worldPos = uModelMatrix * vec4(aPosition, 1.0);
            vWorldPos = worldPos.xyz;
            vWorldNormal = normalize(mat3(uModelMatrix) * aNormal);
            vTexCoord = aTexCoord * uTexScale;
            gl_Position = uMVPMatrix * vec4(aPosition, 1.0);
        }
    """.trimIndent()

    private val fragmentShaderCode = """
        precision mediump float;
        uniform vec4 uColor;
        uniform float uEmissive;
        uniform vec3 uLightDir;
        uniform vec3 uFogColor;
        uniform float uFogDensity;
        uniform vec3 uCameraPos;
        uniform float uUseTexture;
        uniform sampler2D uTexture;
        varying vec3 vWorldNormal;
        varying vec3 vWorldPos;
        varying vec2 vTexCoord;
        void main() {
            vec3 n = normalize(vWorldNormal);
            vec3 l = normalize(uLightDir);
            vec3 v = normalize(uCameraPos - vWorldPos);
            vec3 h = normalize(l + v);

            float diff = max(dot(n, l), 0.0);
            float rim = pow(1.0 - max(dot(n, v), 0.0), 2.8);
            float spec = pow(max(dot(n, h), 0.0), 28.0) * 0.42;
            float hemi = 0.5 + 0.5 * n.y;

            vec4 tex = uUseTexture > 0.5 ? texture2D(uTexture, vTexCoord) : vec4(1.0);
            vec3 base = uColor.rgb * tex.rgb;

            vec3 lit = base * (0.28 + 0.20 * hemi + 0.72 * diff)
                     + vec3(0.45, 0.95, 0.75) * rim * 0.34
                     + vec3(1.0) * spec;

            vec3 finalRgb = mix(lit, base * 1.35, clamp(uEmissive, 0.0, 1.0));
            float dist = length(uCameraPos - vWorldPos);
            float fog = 1.0 - exp(-uFogDensity * dist * dist);
            finalRgb = mix(finalRgb, uFogColor, clamp(fog, 0.0, 0.92));

            gl_FragColor = vec4(finalRgb, uColor.a);
        }
    """.trimIndent()

    fun compile() {
        val vs = loadShader(GLES20.GL_VERTEX_SHADER, vertexShaderCode)
        val fs = loadShader(GLES20.GL_FRAGMENT_SHADER, fragmentShaderCode)
        programId = GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, vs)
            GLES20.glAttachShader(it, fs)
            GLES20.glLinkProgram(it)
        }
        uMvpMatrixLoc = GLES20.glGetUniformLocation(programId, "uMVPMatrix")
        uModelMatrixLoc = GLES20.glGetUniformLocation(programId, "uModelMatrix")
        uColorLoc = GLES20.glGetUniformLocation(programId, "uColor")
        uEmissiveLoc = GLES20.glGetUniformLocation(programId, "uEmissive")
        uLightDirLoc = GLES20.glGetUniformLocation(programId, "uLightDir")
        uFogColorLoc = GLES20.glGetUniformLocation(programId, "uFogColor")
        uFogDensityLoc = GLES20.glGetUniformLocation(programId, "uFogDensity")
        uCameraPosLoc = GLES20.glGetUniformLocation(programId, "uCameraPos")
        uUseTextureLoc = GLES20.glGetUniformLocation(programId, "uUseTexture")
        uTexScaleLoc = GLES20.glGetUniformLocation(programId, "uTexScale")
        uTextureLoc = GLES20.glGetUniformLocation(programId, "uTexture")

        aPositionLoc = GLES20.glGetAttribLocation(programId, "aPosition")
        aNormalLoc = GLES20.glGetAttribLocation(programId, "aNormal")
        aTexCoordLoc = GLES20.glGetAttribLocation(programId, "aTexCoord")
    }

    private fun loadShader(type: Int, code: String): Int =
        GLES20.glCreateShader(type).also {
            GLES20.glShaderSource(it, code)
            GLES20.glCompileShader(it)
        }
}
