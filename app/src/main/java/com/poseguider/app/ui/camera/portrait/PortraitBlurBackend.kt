package com.poseguider.app.ui.camera.portrait

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.SurfaceTexture
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.EGLSurface
import android.opengl.GLES20
import android.view.TextureView
import android.widget.ImageView
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.roundToInt

/**
 * Abstraction for Portrait Mode same-frame background-blur compositing backends.
 * Both the primary GPU (OpenGL ES 2.0) backend and CPU fallback composite the sharp subject
 * and blurred background from the exact same analyzed camera frame to eliminate lag/ghosting.
 */
interface PortraitBlurRenderer {
    fun submitFrame(
        frameBitmap: Bitmap,
        maskAlphaBytes: ByteArray,
        maskWidth: Int,
        maskHeight: Int,
        blurIntensity: Float,
        colorMatrixValues: FloatArray?
    )

    fun updateVisualParams(blurIntensity: Float, colorMatrixValues: FloatArray?)
    fun clearSubject()
    fun release()
}

/**
 * Utility math for matching PreviewView ScaleType.FILL_CENTER aspect cropping in GL UV space.
 */
internal object PortraitUvMath {
    fun computeFillCenterUvScale(
        frameWidth: Int,
        frameHeight: Int,
        viewWidth: Int,
        viewHeight: Int
    ): Pair<Float, Float> {
        if (frameWidth <= 0 || frameHeight <= 0 || viewWidth <= 0 || viewHeight <= 0) {
            return 1f to 1f
        }
        val frameAspect = frameWidth.toFloat() / frameHeight.toFloat()
        val viewAspect = viewWidth.toFloat() / viewHeight.toFloat()
        return if (frameAspect > viewAspect) {
            // Frame is wider than view: crop horizontally
            (viewAspect / frameAspect) to 1f
        } else {
            // Frame is taller than view: crop vertically
            1f to (frameAspect / viewAspect)
        }
    }

    /**
     * Converts Android 4x5 row-major ColorMatrix values into column-major 3x3 + normalized offset.
     */
    fun toGlColorMatrix(
        values: FloatArray?,
        outMat3: FloatArray,
        outOffset3: FloatArray
    ): Boolean {
        if (values == null || values.size < 15) return false
        // Column 0
        outMat3[0] = values[0]
        outMat3[1] = values[5]
        outMat3[2] = values[10]
        // Column 1
        outMat3[3] = values[1]
        outMat3[4] = values[6]
        outMat3[5] = values[11]
        // Column 2
        outMat3[6] = values[2]
        outMat3[7] = values[7]
        outMat3[8] = values[12]

        outOffset3[0] = values[4] / 255f
        outOffset3[1] = values[9] / 255f
        outOffset3[2] = values[14] / 255f
        return true
    }
}

/**
 * Primary GPU Portrait Compositor using TextureView + EGL14 + OpenGL ES 2.0.
 *
 * Compatible with Android 8.0 (API 26) through Android 15 (API 35).
 * Because it uses TextureView instead of SurfaceView, Compose SilhouetteOverlay,
 * focus reticle, rounded aspect-ratio clipping, and glass HUD controls layer cleanly above it.
 */
class GlTexturePortraitView(
    context: Context,
    private val onFirstFrameRendered: () -> Unit = {},
    private val onBackendFailed: () -> Unit = {}
) : TextureView(context), TextureView.SurfaceTextureListener, PortraitBlurRenderer {

    private val frameLock = Object()
    private var pendingRgbaBuf: ByteBuffer? = null
    private var activeRgbaBuf: ByteBuffer? = null
    private var pendingMaskBuf: ByteBuffer? = null
    private var activeMaskBuf: ByteBuffer? = null

    private var frameW = 0
    private var frameH = 0
    private var maskW = 0
    private var maskH = 0
    private var blurIntensity = 0.6f
    private var colorMatrixValues: FloatArray? = null
    private var hasNewFrame = false
    private var hasNewParams = false
    private var hasValidData = false
    private var firstFrameNotified = false

    private var renderThread: GlRenderThread? = null

    init {
        isOpaque = true
        surfaceTextureListener = this
    }

    override fun submitFrame(
        frameBitmap: Bitmap,
        maskAlphaBytes: ByteArray,
        maskWidth: Int,
        maskHeight: Int,
        blurIntensity: Float,
        colorMatrixValues: FloatArray?
    ) {
        val w = frameBitmap.width
        val h = frameBitmap.height
        if (w <= 0 || h <= 0 || maskWidth <= 0 || maskHeight <= 0) return
        val rgbaBytes = w * h * 4
        val maskBytes = maskWidth * maskHeight
        if (maskAlphaBytes.size < maskBytes) return

        synchronized(frameLock) {
            var rgba = pendingRgbaBuf
            if (rgba == null || rgba.capacity() < rgbaBytes) {
                rgba = ByteBuffer.allocateDirect(rgbaBytes).order(ByteOrder.nativeOrder())
                pendingRgbaBuf = rgba
            }
            rgba.clear()
            frameBitmap.copyPixelsToBuffer(rgba)
            rgba.rewind()

            var mask = pendingMaskBuf
            if (mask == null || mask.capacity() < maskBytes) {
                mask = ByteBuffer.allocateDirect(maskBytes).order(ByteOrder.nativeOrder())
                pendingMaskBuf = mask
            }
            mask.clear()
            mask.put(maskAlphaBytes, 0, maskBytes)
            mask.rewind()

            frameW = w
            frameH = h
            maskW = maskWidth
            maskH = maskHeight
            this.blurIntensity = blurIntensity.coerceIn(0f, 1f)
            this.colorMatrixValues = colorMatrixValues?.copyOf()
            hasValidData = true
            hasNewFrame = true
            frameLock.notifyAll()
        }
    }

    override fun updateVisualParams(blurIntensity: Float, colorMatrixValues: FloatArray?) {
        synchronized(frameLock) {
            this.blurIntensity = blurIntensity.coerceIn(0f, 1f)
            this.colorMatrixValues = colorMatrixValues?.copyOf()
            if (hasValidData) {
                hasNewParams = true
                frameLock.notifyAll()
            }
        }
    }

    override fun clearSubject() {
        synchronized(frameLock) {
            hasValidData = false
            hasNewFrame = false
            hasNewParams = false
            firstFrameNotified = false
        }
    }

    override fun release() {
        stopRenderThread()
        synchronized(frameLock) {
            pendingRgbaBuf = null
            activeRgbaBuf = null
            pendingMaskBuf = null
            activeMaskBuf = null
            hasValidData = false
        }
    }

    override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
        stopRenderThread()
        renderThread = GlRenderThread(surface, width, height).also { it.start() }
    }

    override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {
        renderThread?.updateViewportSize(width, height)
    }

    override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
        stopRenderThread()
        return true
    }

    override fun onSurfaceTextureUpdated(surface: SurfaceTexture) = Unit

    @Synchronized
    private fun stopRenderThread() {
        val thread = renderThread ?: return
        thread.requestStop()
        try {
            thread.join(1000L)
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
        }
        renderThread = null
    }

    private inner class GlRenderThread(
        private val surfaceTexture: SurfaceTexture,
        @Volatile private var viewWidth: Int,
        @Volatile private var viewHeight: Int
    ) : Thread("PortraitGlRenderer") {

        @Volatile
        private var stopRequested = false
        @Volatile
        private var sizeChanged = true

        private var eglDisplay: EGLDisplay = EGL14.EGL_NO_DISPLAY
        private var eglContext: EGLContext = EGL14.EGL_NO_CONTEXT
        private var eglSurface: EGLSurface = EGL14.EGL_NO_SURFACE

        private var blurProgram = 0
        private var compositeProgram = 0
        private var texFrame = 0
        private var texMask = 0
        private var texBlurA = 0
        private var texBlurB = 0
        private var fboA = 0
        private var fboB = 0

        private var uploadedFrameW = 0
        private var uploadedFrameH = 0
        private var uploadedMaskW = 0
        private var uploadedMaskH = 0
        private var fboW = 0
        private var fboH = 0

        private val quadPosBuf: FloatBuffer = ByteBuffer
            .allocateDirect(QUAD_POS.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply { put(QUAD_POS); position(0) }

        private val fboTexBuf: FloatBuffer = ByteBuffer
            .allocateDirect(FBO_TEX_COORDS.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply { put(FBO_TEX_COORDS); position(0) }

        private val screenTexBuf: FloatBuffer = ByteBuffer
            .allocateDirect(SCREEN_TEX_COORDS.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply { put(SCREEN_TEX_COORDS); position(0) }

        private val colorMat3 = FloatArray(9)
        private val colorOff3 = FloatArray(3)

        fun updateViewportSize(w: Int, h: Int) {
            viewWidth = w
            viewHeight = h
            sizeChanged = true
            synchronized(frameLock) {
                hasNewParams = true
                frameLock.notifyAll()
            }
        }

        fun requestStop() {
            stopRequested = true
            synchronized(frameLock) {
                frameLock.notifyAll()
            }
        }

        override fun run() {
            if (!initEgl() || !initGlResources()) {
                cleanupGl()
                cleanupEgl()
                post { onBackendFailed() }
                return
            }

            try {
                while (!stopRequested) {
                    var doUpload = false
                    var fw = 0
                    var fh = 0
                    var mw = 0
                    var mh = 0
                    var blur = 0f
                    var cMatrix: FloatArray? = null

                    synchronized(frameLock) {
                        while (!stopRequested && (!hasValidData || (!hasNewFrame && !hasNewParams))) {
                            frameLock.wait(250L)
                        }
                        if (stopRequested) return

                        if (hasNewFrame) {
                            val tmpRgba = activeRgbaBuf
                            activeRgbaBuf = pendingRgbaBuf
                            pendingRgbaBuf = tmpRgba

                            val tmpMask = activeMaskBuf
                            activeMaskBuf = pendingMaskBuf
                            pendingMaskBuf = tmpMask

                            hasNewFrame = false
                            doUpload = true
                        }
                        hasNewParams = false
                        fw = frameW
                        fh = frameH
                        mw = maskW
                        mh = maskH
                        blur = blurIntensity
                        cMatrix = colorMatrixValues
                    }

                    val rgbaBuf = activeRgbaBuf ?: continue
                    val maskBuf = activeMaskBuf ?: continue
                    if (fw <= 0 || fh <= 0 || mw <= 0 || mh <= 0) continue

                    if (doUpload) {
                        uploadTextures(rgbaBuf, fw, fh, maskBuf, mw, mh)
                    }

                    renderPortraitFrame(fw, fh, blur, cMatrix)
                    EGL14.eglSwapBuffers(eglDisplay, eglSurface)

                    if (!firstFrameNotified) {
                        firstFrameNotified = true
                        post { onFirstFrameRendered() }
                    }
                }
            } catch (_: Throwable) {
                post { onBackendFailed() }
            } finally {
                cleanupGl()
                cleanupEgl()
            }
        }

        private fun initEgl(): Boolean {
            eglDisplay = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
            if (eglDisplay == EGL14.EGL_NO_DISPLAY) return false

            val version = IntArray(2)
            if (!EGL14.eglInitialize(eglDisplay, version, 0, version, 1)) return false

            val attribList = intArrayOf(
                EGL14.EGL_RED_SIZE, 8,
                EGL14.EGL_GREEN_SIZE, 8,
                EGL14.EGL_BLUE_SIZE, 8,
                EGL14.EGL_ALPHA_SIZE, 8,
                EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
                EGL14.EGL_NONE
            )
            val configs = arrayOfNulls<EGLConfig>(1)
            val numConfigs = IntArray(1)
            if (!EGL14.eglChooseConfig(eglDisplay, attribList, 0, configs, 0, 1, numConfigs, 0) ||
                numConfigs[0] <= 0
            ) {
                return false
            }
            val config = configs[0] ?: return false

            val ctxAttribs = intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE)
            eglContext = EGL14.eglCreateContext(eglDisplay, config, EGL14.EGL_NO_CONTEXT, ctxAttribs, 0)
            if (eglContext == EGL14.EGL_NO_CONTEXT) return false

            val surfAttribs = intArrayOf(EGL14.EGL_NONE)
            eglSurface = EGL14.eglCreateWindowSurface(eglDisplay, config, surfaceTexture, surfAttribs, 0)
            if (eglSurface == EGL14.EGL_NO_SURFACE) return false

            return EGL14.eglMakeCurrent(eglDisplay, eglSurface, eglSurface, eglContext)
        }

        private fun initGlResources(): Boolean {
            blurProgram = buildProgram(VERTEX_SHADER, KAWASE_BLUR_FRAGMENT_SHADER)
            compositeProgram = buildProgram(VERTEX_SHADER, COMPOSITE_FRAGMENT_SHADER)
            if (blurProgram == 0 || compositeProgram == 0) return false

            val textures = IntArray(4)
            GLES20.glGenTextures(4, textures, 0)
            texFrame = textures[0]
            texMask = textures[1]
            texBlurA = textures[2]
            texBlurB = textures[3]

            textures.forEach { tex ->
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, tex)
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
            }

            val fbos = IntArray(2)
            GLES20.glGenFramebuffers(2, fbos, 0)
            fboA = fbos[0]
            fboB = fbos[1]
            return texFrame != 0 && fboA != 0 && fboB != 0
        }

        private fun uploadTextures(
            rgbaBuf: ByteBuffer,
            fw: Int,
            fh: Int,
            maskBuf: ByteBuffer,
            mw: Int,
            mh: Int
        ) {
            rgbaBuf.rewind()
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texFrame)
            GLES20.glPixelStorei(GLES20.GL_UNPACK_ALIGNMENT, 4)
            if (uploadedFrameW != fw || uploadedFrameH != fh) {
                GLES20.glTexImage2D(
                    GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGBA,
                    fw, fh, 0, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, rgbaBuf
                )
                uploadedFrameW = fw
                uploadedFrameH = fh
                allocateBlurFbos(fw, fh)
            } else {
                GLES20.glTexSubImage2D(
                    GLES20.GL_TEXTURE_2D, 0, 0, 0,
                    fw, fh, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, rgbaBuf
                )
            }

            maskBuf.rewind()
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texMask)
            GLES20.glPixelStorei(GLES20.GL_UNPACK_ALIGNMENT, 1)
            if (uploadedMaskW != mw || uploadedMaskH != mh) {
                GLES20.glTexImage2D(
                    GLES20.GL_TEXTURE_2D, 0, GLES20.GL_LUMINANCE,
                    mw, mh, 0, GLES20.GL_LUMINANCE, GLES20.GL_UNSIGNED_BYTE, maskBuf
                )
                uploadedMaskW = mw
                uploadedMaskH = mh
            } else {
                GLES20.glTexSubImage2D(
                    GLES20.GL_TEXTURE_2D, 0, 0, 0,
                    mw, mh, GLES20.GL_LUMINANCE, GLES20.GL_UNSIGNED_BYTE, maskBuf
                )
            }
        }

        private fun allocateBlurFbos(fw: Int, fh: Int) {
            val targetW = (fw / 4).coerceAtLeast(64)
            val targetH = (fh / 4).coerceAtLeast(64)
            if (targetW == fboW && targetH == fboH) return
            fboW = targetW
            fboH = targetH

            attachTextureToFbo(fboA, texBlurA, fboW, fboH)
            attachTextureToFbo(fboB, texBlurB, fboW, fboH)
            GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0)
        }

        private fun attachTextureToFbo(fbo: Int, tex: Int, w: Int, h: Int) {
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, tex)
            GLES20.glTexImage2D(
                GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGBA,
                w, h, 0, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, null
            )
            GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, fbo)
            GLES20.glFramebufferTexture2D(
                GLES20.GL_FRAMEBUFFER, GLES20.GL_COLOR_ATTACHMENT0,
                GLES20.GL_TEXTURE_2D, tex, 0
            )
            if (GLES20.glCheckFramebufferStatus(GLES20.GL_FRAMEBUFFER) != GLES20.GL_FRAMEBUFFER_COMPLETE) {
                throw IllegalStateException("Portrait FBO incomplete")
            }
        }

        private fun renderPortraitFrame(fw: Int, fh: Int, blur: Float, colorValues: FloatArray?) {
            if (fboW <= 0 || fboH <= 0) return

            // 1. Multi-pass 1/4-res Kawase blur ping-pong
            GLES20.glUseProgram(blurProgram)
            GLES20.glViewport(0, 0, fboW, fboH)

            val posLocB = GLES20.glGetAttribLocation(blurProgram, "aPosition")
            val texLocB = GLES20.glGetAttribLocation(blurProgram, "aTexCoord")
            val uvScaleLocB = GLES20.glGetUniformLocation(blurProgram, "uUvScale")
            val offsetLocB = GLES20.glGetUniformLocation(blurProgram, "uTexelOffset")
            val samplerLocB = GLES20.glGetUniformLocation(blurProgram, "uTexture")

            GLES20.glEnableVertexAttribArray(posLocB)
            GLES20.glEnableVertexAttribArray(texLocB)
            quadPosBuf.position(0)
            fboTexBuf.position(0)
            GLES20.glVertexAttribPointer(posLocB, 2, GLES20.GL_FLOAT, false, 0, quadPosBuf)
            GLES20.glVertexAttribPointer(texLocB, 2, GLES20.GL_FLOAT, false, 0, fboTexBuf)
            GLES20.glUniform2f(uvScaleLocB, 1f, 1f)
            GLES20.glUniform1i(samplerLocB, 0)
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0)

            val scale = 0.45f + blur * 1.85f
            val invW = 1f / fboW.toFloat()
            val invH = 1f / fboH.toFloat()

            // Pass 0: Downsample texFrame -> fboA
            GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, fboA)
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texFrame)
            GLES20.glUniform2f(offsetLocB, 0.5f / fw.toFloat(), 0.5f / fh.toFloat())
            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)

            // Passes 1..4: Ping-pong Kawase offsets
            val offsets = floatArrayOf(0.5f, 1.5f, 2.5f, 3.5f)
            var srcTex = texBlurA
            var dstFbo = fboB
            for (k in offsets) {
                GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, dstFbo)
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, srcTex)
                val off = k * scale
                GLES20.glUniform2f(offsetLocB, off * invW, off * invH)
                GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
                if (dstFbo == fboB) {
                    srcTex = texBlurB
                    dstFbo = fboA
                } else {
                    srcTex = texBlurA
                    dstFbo = fboB
                }
            }
            GLES20.glDisableVertexAttribArray(posLocB)
            GLES20.glDisableVertexAttribArray(texLocB)

            // 2. Final Same-Frame Composite + Edge Refinement + Color Filter to screen
            val vw = viewWidth.coerceAtLeast(1)
            val vh = viewHeight.coerceAtLeast(1)
            GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0)
            GLES20.glViewport(0, 0, vw, vh)

            GLES20.glUseProgram(compositeProgram)
            val posLocC = GLES20.glGetAttribLocation(compositeProgram, "aPosition")
            val texLocC = GLES20.glGetAttribLocation(compositeProgram, "aTexCoord")
            val uvScaleLocC = GLES20.glGetUniformLocation(compositeProgram, "uUvScale")
            val frameTexLoc = GLES20.glGetUniformLocation(compositeProgram, "uFrameTex")
            val blurTexLoc = GLES20.glGetUniformLocation(compositeProgram, "uBlurTex")
            val maskTexLoc = GLES20.glGetUniformLocation(compositeProgram, "uMaskTex")
            val frameTexelLoc = GLES20.glGetUniformLocation(compositeProgram, "uFrameTexel")
            val colorMatLoc = GLES20.glGetUniformLocation(compositeProgram, "uColorMat")
            val colorOffLoc = GLES20.glGetUniformLocation(compositeProgram, "uColorOffset")
            val hasFilterLoc = GLES20.glGetUniformLocation(compositeProgram, "uHasColorFilter")

            val (uvSx, uvSy) = PortraitUvMath.computeFillCenterUvScale(fw, fh, vw, vh)

            GLES20.glEnableVertexAttribArray(posLocC)
            GLES20.glEnableVertexAttribArray(texLocC)
            quadPosBuf.position(0)
            screenTexBuf.position(0)
            GLES20.glVertexAttribPointer(posLocC, 2, GLES20.GL_FLOAT, false, 0, quadPosBuf)
            GLES20.glVertexAttribPointer(texLocC, 2, GLES20.GL_FLOAT, false, 0, screenTexBuf)
            GLES20.glUniform2f(uvScaleLocC, uvSx, uvSy)
            GLES20.glUniform2f(frameTexelLoc, 1f / fw.toFloat(), 1f / fh.toFloat())

            GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texFrame)
            GLES20.glUniform1i(frameTexLoc, 0)

            GLES20.glActiveTexture(GLES20.GL_TEXTURE1)
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, srcTex)
            GLES20.glUniform1i(blurTexLoc, 1)

            GLES20.glActiveTexture(GLES20.GL_TEXTURE2)
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texMask)
            GLES20.glUniform1i(maskTexLoc, 2)

            if (PortraitUvMath.toGlColorMatrix(colorValues, colorMat3, colorOff3)) {
                GLES20.glUniformMatrix3fv(colorMatLoc, 1, false, colorMat3, 0)
                GLES20.glUniform3fv(colorOffLoc, 1, colorOff3, 0)
                GLES20.glUniform1f(hasFilterLoc, 1f)
            } else {
                GLES20.glUniform1f(hasFilterLoc, 0f)
            }

            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)

            GLES20.glDisableVertexAttribArray(posLocC)
            GLES20.glDisableVertexAttribArray(texLocC)
        }

        private fun buildProgram(vertexSrc: String, fragmentSrc: String): Int {
            val vs = compileShader(GLES20.GL_VERTEX_SHADER, vertexSrc)
            val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentSrc)
            if (vs == 0 || fs == 0) return 0
            val prog = GLES20.glCreateProgram()
            GLES20.glAttachShader(prog, vs)
            GLES20.glAttachShader(prog, fs)
            GLES20.glLinkProgram(prog)
            val linkStatus = IntArray(1)
            GLES20.glGetProgramiv(prog, GLES20.GL_LINK_STATUS, linkStatus, 0)
            GLES20.glDeleteShader(vs)
            GLES20.glDeleteShader(fs)
            if (linkStatus[0] == 0) {
                GLES20.glDeleteProgram(prog)
                return 0
            }
            return prog
        }

        private fun compileShader(type: Int, src: String): Int {
            val shader = GLES20.glCreateShader(type)
            GLES20.glShaderSource(shader, src)
            GLES20.glCompileShader(shader)
            val status = IntArray(1)
            GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, status, 0)
            if (status[0] == 0) {
                GLES20.glDeleteShader(shader)
                return 0
            }
            return shader
        }

        private fun cleanupGl() {
            if (blurProgram != 0) GLES20.glDeleteProgram(blurProgram)
            if (compositeProgram != 0) GLES20.glDeleteProgram(compositeProgram)
            val texs = intArrayOf(texFrame, texMask, texBlurA, texBlurB).filter { it != 0 }.toIntArray()
            if (texs.isNotEmpty()) GLES20.glDeleteTextures(texs.size, texs, 0)
            val fbos = intArrayOf(fboA, fboB).filter { it != 0 }.toIntArray()
            if (fbos.isNotEmpty()) GLES20.glDeleteFramebuffers(fbos.size, fbos, 0)
            blurProgram = 0
            compositeProgram = 0
            texFrame = 0
            texMask = 0
            texBlurA = 0
            texBlurB = 0
            fboA = 0
            fboB = 0
        }

        private fun cleanupEgl() {
            if (eglDisplay != EGL14.EGL_NO_DISPLAY) {
                EGL14.eglMakeCurrent(
                    eglDisplay,
                    EGL14.EGL_NO_SURFACE,
                    EGL14.EGL_NO_SURFACE,
                    EGL14.EGL_NO_CONTEXT
                )
                if (eglSurface != EGL14.EGL_NO_SURFACE) {
                    EGL14.eglDestroySurface(eglDisplay, eglSurface)
                }
                if (eglContext != EGL14.EGL_NO_CONTEXT) {
                    EGL14.eglDestroyContext(eglDisplay, eglContext)
                }
                EGL14.eglTerminate(eglDisplay)
            }
            eglDisplay = EGL14.EGL_NO_DISPLAY
            eglContext = EGL14.EGL_NO_CONTEXT
            eglSurface = EGL14.EGL_NO_SURFACE
        }
    }

    companion object {
        private val QUAD_POS = floatArrayOf(
            -1f, -1f,
             1f, -1f,
            -1f,  1f,
             1f,  1f
        )

        private val FBO_TEX_COORDS = floatArrayOf(
            0f, 0f,
            1f, 0f,
            0f, 1f,
            1f, 1f
        )

        private val SCREEN_TEX_COORDS = floatArrayOf(
            0f, 1f,
            1f, 1f,
            0f, 0f,
            1f, 0f
        )

        private const val VERTEX_SHADER = """
            attribute vec2 aPosition;
            attribute vec2 aTexCoord;
            uniform vec2 uUvScale;
            varying vec2 vTexCoord;
            void main() {
                gl_Position = vec4(aPosition, 0.0, 1.0);
                vTexCoord = (aTexCoord - 0.5) * uUvScale + 0.5;
            }
        """

        private const val KAWASE_BLUR_FRAGMENT_SHADER = """
            precision mediump float;
            uniform sampler2D uTexture;
            uniform vec2 uTexelOffset;
            varying vec2 vTexCoord;
            void main() {
                vec4 c = texture2D(uTexture, vTexCoord + vec2(-uTexelOffset.x, -uTexelOffset.y));
                c += texture2D(uTexture, vTexCoord + vec2( uTexelOffset.x, -uTexelOffset.y));
                c += texture2D(uTexture, vTexCoord + vec2(-uTexelOffset.x,  uTexelOffset.y));
                c += texture2D(uTexture, vTexCoord + vec2( uTexelOffset.x,  uTexelOffset.y));
                gl_FragColor = c * 0.25;
            }
        """

        private const val COMPOSITE_FRAGMENT_SHADER = """
            precision mediump float;
            uniform sampler2D uFrameTex;
            uniform sampler2D uBlurTex;
            uniform sampler2D uMaskTex;
            uniform vec2 uFrameTexel;
            uniform mat3 uColorMat;
            uniform vec3 uColorOffset;
            uniform float uHasColorFilter;
            varying vec2 vTexCoord;

            float luma(vec3 c) {
                return dot(c, vec3(0.299, 0.587, 0.114));
            }

            float bilateralSample(vec2 offset, float centerLuma) {
                vec2 uv = clamp(vTexCoord + offset, 0.0, 1.0);
                float nl = luma(texture2D(uFrameTex, uv).rgb);
                float nm = texture2D(uMaskTex, uv).r;
                float dl = nl - centerLuma;
                return exp(-dl * dl * 48.0);
            }

            void main() {
                vec3 sharp = texture2D(uFrameTex, vTexCoord).rgb;
                vec3 blurred = texture2D(uBlurTex, vTexCoord).rgb;
                float m0 = texture2D(uMaskTex, vTexCoord).r;

                float alpha;
                if (m0 <= 0.02) {
                    alpha = 0.0;
                } else if (m0 >= 0.98) {
                    alpha = 1.0;
                } else {
                    float l0 = luma(sharp);
                    vec2 d = uFrameTexel * 2.5;
                    vec2 uvL = clamp(vTexCoord + vec2(-d.x, 0.0), 0.0, 1.0);
                    vec2 uvR = clamp(vTexCoord + vec2( d.x, 0.0), 0.0, 1.0);
                    vec2 uvU = clamp(vTexCoord + vec2(0.0, -d.y), 0.0, 1.0);
                    vec2 uvD = clamp(vTexCoord + vec2(0.0,  d.y), 0.0, 1.0);

                    float dlL = luma(texture2D(uFrameTex, uvL).rgb) - l0;
                    float dlR = luma(texture2D(uFrameTex, uvR).rgb) - l0;
                    float dlU = luma(texture2D(uFrameTex, uvU).rgb) - l0;
                    float dlD = luma(texture2D(uFrameTex, uvD).rgb) - l0;

                    float wL = exp(-dlL * dlL * 48.0);
                    float wR = exp(-dlR * dlR * 48.0);
                    float wU = exp(-dlU * dlU * 48.0);
                    float wD = exp(-dlD * dlD * 48.0);

                    float mSum = m0
                        + texture2D(uMaskTex, uvL).r * wL
                        + texture2D(uMaskTex, uvR).r * wR
                        + texture2D(uMaskTex, uvU).r * wU
                        + texture2D(uMaskTex, uvD).r * wD;
                    float wSum = 1.0 + wL + wR + wU + wD;
                    alpha = smoothstep(0.16, 0.80, mSum / wSum);
                }

                vec3 rgb = mix(blurred, sharp, alpha);
                if (uHasColorFilter > 0.5) {
                    rgb = clamp(uColorMat * rgb + uColorOffset, 0.0, 1.0);
                }
                gl_FragColor = vec4(rgb, 1.0);
            }
        """
    }
}

/**
 * Safe CPU same-frame fallback compositor for devices whose GPU/EGL driver rejects FBO/GLES2 setup.
 * Operates at a capped preview scale (max 480px) to keep frame times responsive while still guaranteeing
 * zero foreground/background desynchronization.
 */
class FallbackPortraitView(
    context: Context,
    private val onFirstFrameRendered: () -> Unit = {}
) : ImageView(context), PortraitBlurRenderer {

    private val outBitmaps = arrayOfNulls<Bitmap>(2)
    private var outBitmapIndex = 0
    private var reusableSmallBitmap: Bitmap? = null
    private var lastFrameBitmap: Bitmap? = null
    private var lastMaskBytes: ByteArray? = null
    private var lastMw = 0
    private var lastMh = 0
    private var lastBlur = 0.6f
    private var lastColorValues: FloatArray? = null
    private var firstNotified = false

    init {
        scaleType = ScaleType.CENTER_CROP
    }

    override fun submitFrame(
        frameBitmap: Bitmap,
        maskAlphaBytes: ByteArray,
        maskWidth: Int,
        maskHeight: Int,
        blurIntensity: Float,
        colorMatrixValues: FloatArray?
    ) {
        val maxDim = 480
        val scale = minOf(maxDim.toFloat() / maxOf(frameBitmap.width, frameBitmap.height), 1f)
        val outW = (frameBitmap.width * scale).roundToInt().coerceAtLeast(32)
        val outH = (frameBitmap.height * scale).roundToInt().coerceAtLeast(32)

        val scaledSrc = ensureBitmap(lastFrameBitmap, outW, outH).also { lastFrameBitmap = it }
        Canvas(scaledSrc).drawBitmap(
            frameBitmap,
            null,
            android.graphics.Rect(0, 0, outW, outH),
            Paint(Paint.FILTER_BITMAP_FLAG)
        )

        val maskCopy = maskAlphaBytes.copyOf(maskWidth * maskHeight)
        lastMaskBytes = maskCopy
        lastMw = maskWidth
        lastMh = maskHeight
        lastBlur = blurIntensity.coerceIn(0f, 1f)
        lastColorValues = colorMatrixValues?.copyOf()

        compositeAndPost(scaledSrc, maskCopy, maskWidth, maskHeight, lastBlur, lastColorValues)
    }

    override fun updateVisualParams(blurIntensity: Float, colorMatrixValues: FloatArray?) {
        lastBlur = blurIntensity.coerceIn(0f, 1f)
        lastColorValues = colorMatrixValues?.copyOf()
        val src = lastFrameBitmap ?: return
        val mask = lastMaskBytes ?: return
        compositeAndPost(src, mask, lastMw, lastMh, lastBlur, lastColorValues)
    }

    override fun clearSubject() {
        firstNotified = false
        post { setImageBitmap(null) }
    }

    override fun release() {
        post { setImageBitmap(null) }
        outBitmaps[0]?.recycle()
        outBitmaps[0] = null
        outBitmaps[1]?.recycle()
        outBitmaps[1] = null
        reusableSmallBitmap?.recycle()
        reusableSmallBitmap = null
        lastFrameBitmap?.recycle()
        lastFrameBitmap = null
        lastMaskBytes = null
    }

    private fun compositeAndPost(
        src: Bitmap,
        mask: ByteArray,
        mw: Int,
        mh: Int,
        blur: Float,
        colorValues: FloatArray?
    ) {
        val w = src.width
        val h = src.height
        val bw = (w / 4).coerceAtLeast(16)
        val bh = (h / 4).coerceAtLeast(16)
        val small = ensureBitmap(reusableSmallBitmap, bw, bh).also { reusableSmallBitmap = it }
        Canvas(small).drawBitmap(src, null, android.graphics.Rect(0, 0, bw, bh), Paint(Paint.FILTER_BITMAP_FLAG))

        val radius = (2 + blur * 8f).roundToInt().coerceIn(2, 10)
        val blurredSmall = boxBlurInPlace(small, radius)
        val blurred = Bitmap.createScaledBitmap(blurredSmall, w, h, true)

        val fg = IntArray(w * h)
        val bg = IntArray(w * h)
        src.getPixels(fg, 0, w, 0, 0, w, h)
        blurred.getPixels(bg, 0, w, 0, 0, w, h)
        blurred.recycle()

        for (y in 0 until h) {
            val fy = (y.toFloat() / (h - 1).coerceAtLeast(1)) * (mh - 1)
            val y0 = fy.toInt().coerceIn(0, mh - 1)
            val y1 = (y0 + 1).coerceIn(0, mh - 1)
            val wy = fy - y0
            val rowOff = y * w
            for (x in 0 until w) {
                val fx = (x.toFloat() / (w - 1).coerceAtLeast(1)) * (mw - 1)
                val x0 = fx.toInt().coerceIn(0, mw - 1)
                val x1 = (x0 + 1).coerceIn(0, mw - 1)
                val wx = fx - x0

                val a00 = mask[y0 * mw + x0].toInt() and 0xFF
                val a10 = mask[y0 * mw + x1].toInt() and 0xFF
                val a01 = mask[y1 * mw + x0].toInt() and 0xFF
                val a11 = mask[y1 * mw + x1].toInt() and 0xFF
                val a0 = a00 + (a10 - a00) * wx
                val a1 = a01 + (a11 - a01) * wx
                val alpha = ((a0 + (a1 - a0) * wy) / 255f).coerceIn(0f, 1f)

                if (alpha >= 0.99f) continue
                if (alpha <= 0.01f) {
                    fg[rowOff + x] = bg[rowOff + x]
                } else {
                    val f = fg[rowOff + x]
                    val b = bg[rowOff + x]
                    val r = (Color.red(f) * alpha + Color.red(b) * (1f - alpha)).toInt()
                    val g = (Color.green(f) * alpha + Color.green(b) * (1f - alpha)).toInt()
                    val bl = (Color.blue(f) * alpha + Color.blue(b) * (1f - alpha)).toInt()
                    fg[rowOff + x] = Color.rgb(r, g, bl)
                }
            }
        }

        outBitmapIndex = 1 - outBitmapIndex
        val outBmp = ensureBitmap(outBitmaps[outBitmapIndex], w, h).also { outBitmaps[outBitmapIndex] = it }
        outBmp.setPixels(fg, 0, w, 0, 0, w, h)
        if (colorValues != null) {
            val filtered = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                colorFilter = ColorMatrixColorFilter(ColorMatrix(colorValues))
            }
            Canvas(filtered).drawBitmap(outBmp, 0f, 0f, paint)
            Canvas(outBmp).drawBitmap(filtered, 0f, 0f, null)
            filtered.recycle()
        }

        post {
            setImageBitmap(outBmp)
            if (!firstNotified) {
                firstNotified = true
                onFirstFrameRendered()
            }
        }
    }

    private fun ensureBitmap(existing: Bitmap?, w: Int, h: Int): Bitmap {
        if (existing != null && !existing.isRecycled && existing.width == w && existing.height == h && existing.isMutable) {
            return existing
        }
        existing?.recycle()
        return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    }

    private fun boxBlurInPlace(bmp: Bitmap, radius: Int): Bitmap {
        val w = bmp.width
        val h = bmp.height
        val src = IntArray(w * h)
        val tmp = IntArray(w * h)
        val dst = IntArray(w * h)
        bmp.getPixels(src, 0, w, 0, 0, w, h)
        val div = radius * 2 + 1
        for (y in 0 until h) {
            val row = y * w
            var rS = 0; var gS = 0; var bS = 0
            for (i in -radius..radius) {
                val p = src[row + i.coerceIn(0, w - 1)]
                rS += Color.red(p); gS += Color.green(p); bS += Color.blue(p)
            }
            for (x in 0 until w) {
                tmp[row + x] = Color.rgb(rS / div, gS / div, bS / div)
                val a = src[row + (x + radius + 1).coerceIn(0, w - 1)]
                val r = src[row + (x - radius).coerceIn(0, w - 1)]
                rS += Color.red(a) - Color.red(r)
                gS += Color.green(a) - Color.green(r)
                bS += Color.blue(a) - Color.blue(r)
            }
        }
        for (x in 0 until w) {
            var rS = 0; var gS = 0; var bS = 0
            for (i in -radius..radius) {
                val p = tmp[i.coerceIn(0, h - 1) * w + x]
                rS += Color.red(p); gS += Color.green(p); bS += Color.blue(p)
            }
            for (y in 0 until h) {
                dst[y * w + x] = Color.rgb(rS / div, gS / div, bS / div)
                val a = tmp[(y + radius + 1).coerceIn(0, h - 1) * w + x]
                val r = tmp[(y - radius).coerceIn(0, h - 1) * w + x]
                rS += Color.red(a) - Color.red(r)
                gS += Color.green(a) - Color.green(r)
                bS += Color.blue(a) - Color.blue(r)
            }
        }
        bmp.setPixels(dst, 0, w, 0, 0, w, h)
        return bmp
    }
}
