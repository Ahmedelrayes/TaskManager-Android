package com.taskmanager.pro.system

import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.GLES20

data class GlHardwareInfo(
    val renderer: String,
    val vendor: String,
    val version: String,
    val extensionsCount: Int
)

object GpuInfoReader {
    @Volatile
    private var cached: GlHardwareInfo? = null

    fun read(): GlHardwareInfo {
        cached?.let { return it }
        val info = runCatching { queryEglInfo() }.getOrElse {
            GlHardwareInfo(
                renderer = "Integrated GPU",
                vendor = "Unknown",
                version = "OpenGL ES",
                extensionsCount = 0
            )
        }
        cached = info
        return info
    }

    private fun queryEglInfo(): GlHardwareInfo {
        val display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
        if (display == EGL14.EGL_NO_DISPLAY) {
            return GlHardwareInfo("Integrated GPU", "Unknown", "OpenGL ES", 0)
        }
        val version = IntArray(2)
        if (!EGL14.eglInitialize(display, version, 0, version, 1)) {
            return GlHardwareInfo("Integrated GPU", "Unknown", "OpenGL ES", 0)
        }

        val configAttrs = intArrayOf(
            EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
            EGL14.EGL_SURFACE_TYPE, EGL14.EGL_PBUFFER_BIT,
            EGL14.EGL_RED_SIZE, 8,
            EGL14.EGL_GREEN_SIZE, 8,
            EGL14.EGL_BLUE_SIZE, 8,
            EGL14.EGL_NONE
        )
        val configs = arrayOfNulls<EGLConfig>(1)
        val numConfigs = IntArray(1)
        EGL14.eglChooseConfig(display, configAttrs, 0, configs, 0, 1, numConfigs, 0)
        val config = configs[0] ?: return GlHardwareInfo("Integrated GPU", "Unknown", "OpenGL ES", 0)

        val surfaceAttrs = intArrayOf(
            EGL14.EGL_WIDTH, 1,
            EGL14.EGL_HEIGHT, 1,
            EGL14.EGL_NONE
        )
        val surface = EGL14.eglCreatePbufferSurface(display, config, surfaceAttrs, 0)
        val contextAttrs = intArrayOf(
            EGL14.EGL_CONTEXT_CLIENT_VERSION, 2,
            EGL14.EGL_NONE
        )
        val context = EGL14.eglCreateContext(display, config, EGL14.EGL_NO_CONTEXT, contextAttrs, 0)

        var renderer = "Integrated GPU"
        var vendor = "Unknown"
        var glVersion = "OpenGL ES"
        var extCount = 0

        try {
            if (EGL14.eglMakeCurrent(display, surface, surface, context)) {
                renderer = GLES20.glGetString(GLES20.GL_RENDERER)?.takeIf { it.isNotBlank() } ?: renderer
                vendor = GLES20.glGetString(GLES20.GL_VENDOR)?.takeIf { it.isNotBlank() } ?: vendor
                glVersion = GLES20.glGetString(GLES20.GL_VERSION)?.takeIf { it.isNotBlank() } ?: glVersion
                val ext = GLES20.glGetString(GLES20.GL_EXTENSIONS).orEmpty()
                extCount = ext.split(" ").count { it.isNotBlank() }
            }
        } finally {
            EGL14.eglMakeCurrent(display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
            EGL14.eglDestroySurface(display, surface)
            EGL14.eglDestroyContext(display, context)
            EGL14.eglTerminate(display)
        }

        return GlHardwareInfo(
            renderer = renderer,
            vendor = vendor,
            version = glVersion,
            extensionsCount = extCount
        )
    }
}
