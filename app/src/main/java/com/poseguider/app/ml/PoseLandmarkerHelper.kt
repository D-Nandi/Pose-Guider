package com.poseguider.app.ml

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Rect
import android.os.SystemClock
import androidx.annotation.OptIn
import androidx.camera.core.ImageProxy
import androidx.camera.view.TransformExperimental
import androidx.camera.view.transform.ImageProxyTransformFactory
import androidx.camera.view.transform.OutputTransform
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.framework.image.ByteBufferExtractor
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.core.Delegate
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarker
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarkerResult
import com.poseguider.app.domain.model.LandmarkPoint
import com.poseguider.app.ui.camera.readExifOrientation
import com.poseguider.app.ui.camera.rotateBitmapByExif
import java.io.ByteArrayOutputStream
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.roundToInt

/**
 * On-device MediaPipe PoseLandmarker manager.
 *
 * Key architectural guarantees:
 * - Uses RunningMode.VIDEO synchronously on the single-threaded CameraX analyzer executor so
 *   landmarks, segmentation masks, and camera frames are 100% same-frame locked (zero pending-frame drift).
 * - Normalizes ImageProxy using CameraX cropRect, rotationDegrees, and front-camera mirroring,
 *   while exposing ImageProxyTransformFactory OutputTransform for CoordinateTransform mapping.
 * - Reuses pre-allocated Bitmaps and FloatArrays to avoid per-frame GC stalls.
 * - Attempts GPU delegate safely with automatic CPU fallback if init or mask output fails.
 * - Applies EXIF orientation normalization and edge-aware Gaussian-approximated bokeh on JPEG capture.
 */
class PoseLandmarkerHelper(
    private val context: Context,
    var currentDelegate: Int = DELEGATE_GPU,
    var minPoseDetectionConfidence: Float = DEFAULT_POSE_DETECTION_CONFIDENCE,
    var minPoseTrackingConfidence: Float = DEFAULT_POSE_TRACKING_CONFIDENCE,
    var minPosePresenceConfidence: Float = DEFAULT_POSE_PRESENCE_CONFIDENCE,
    private val landmarkerListener: LandmarkerListener? = null
) {
    interface LandmarkerListener {
        fun onResults(resultBundle: ResultBundle)
        fun onError(error: String, errorCode: Int = 0)
    }

    data class ResultBundle(
        val landmarks: List<LandmarkPoint>,
        val inferenceTimeMs: Long,
        val inputImageHeight: Int,
        val inputImageWidth: Int,
        val frameBitmap: Bitmap? = null,
        val refinedMaskAlpha: ByteArray? = null,
        val maskWidth: Int = 0,
        val maskHeight: Int = 0,
        val imageProxyOutputTransform: OutputTransform? = null,
        val cropUprightWidth: Int = 0,
        val cropUprightHeight: Int = 0
    )

    private var videoLandmarker: PoseLandmarker? = null
    private var videoLandmarkerDelegate: Int = DELEGATE_CPU
    private var imageLandmarker: PoseLandmarker? = null

    private val videoLock = Any()
    private val imageLock = Any()

    @Volatile
    var isSegmentationEnabled: Boolean = false
        private set

    @Volatile
    private var activeConfigGeneration: Long = 0L

    @Volatile
    private var segmentationSupportsGpu: Boolean = true

    private var lastFrameTimeMs: Long = 0L
    private var gpuEmptyMaskStreak: Int = 0
    private var emptyMaskStreak: Int = 0
    private var slowFrameStreak: Int = 0
    private var adaptiveMaxDim: Int = HIGH_RES_MAX_DIM

    // Reusable buffers on the analyzer thread (zero allocation after warmup)
    private var reusableSrcBitmap: Bitmap? = null
    private var reusableUprightBitmap: Bitmap? = null
    private var reusableMaskFloats: FloatArray? = null
    private val transformPaint = Paint(Paint.FILTER_BITMAP_FLAG)
    private val liveMaskRefiner = PortraitMaskRefiner()
    private val staticMaskRefiner = PortraitMaskRefiner()

    @OptIn(TransformExperimental::class)
    private val imageProxyTransformFactory = ImageProxyTransformFactory().apply {
        isUsingCropRect = true
        isUsingRotationDegrees = true
    }

    /**
     * Enables or disables segmentation mask output for Portrait Mode.
     * Safe to call from any thread; off-main-thread execution is preferred.
     */
    fun setSegmentationEnabled(enabled: Boolean) {
        synchronized(videoLock) {
            if (isSegmentationEnabled == enabled && videoLandmarker != null) return
            isSegmentationEnabled = enabled
            activeConfigGeneration++
            gpuEmptyMaskStreak = 0
            emptyMaskStreak = 0
            liveMaskRefiner.resetTemporalState()
            initVideoLandmarkerLocked()
        }
    }

    /**
     * Resets temporal mask smoothing (call on camera flip, aspect ratio change, or resume).
     */
    fun resetTemporalState() {
        emptyMaskStreak = 0
        liveMaskRefiner.resetTemporalState()
    }

    fun prepareVideoLandmarker() {
        synchronized(videoLock) {
            if (videoLandmarker == null) {
                initVideoLandmarkerLocked()
            }
        }
    }

    private fun initVideoLandmarkerLocked() {
        val wantGpu = currentDelegate == DELEGATE_GPU &&
            (!isSegmentationEnabled || segmentationSupportsGpu)
        val targetDelegate = if (wantGpu) DELEGATE_GPU else DELEGATE_CPU

        if (createVideoLandmarkerLocked(targetDelegate)) {
            return
        }

        // Fallback to CPU if GPU initialization failed
        if (targetDelegate == DELEGATE_GPU) {
            if (isSegmentationEnabled) {
                segmentationSupportsGpu = false
            } else {
                currentDelegate = DELEGATE_CPU
            }
            if (createVideoLandmarkerLocked(DELEGATE_CPU)) {
                return
            }
        }
        landmarkerListener?.onError("MediaPipe Pose initialization failed")
    }

    private fun createVideoLandmarkerLocked(delegateInt: Int): Boolean {
        return try {
            val baseOptions = BaseOptions.builder()
                .setModelAssetPath(MODEL_POSE_LANDMARKER_LITE)
                .setDelegate(if (delegateInt == DELEGATE_GPU) Delegate.GPU else Delegate.CPU)
                .build()

            val detConf = if (isSegmentationEnabled) 0.30f else minPoseDetectionConfidence
            val trackConf = if (isSegmentationEnabled) 0.30f else minPoseTrackingConfidence
            val presConf = if (isSegmentationEnabled) 0.30f else minPosePresenceConfidence

            val options = PoseLandmarker.PoseLandmarkerOptions.builder()
                .setBaseOptions(baseOptions)
                .setMinPoseDetectionConfidence(detConf)
                .setMinTrackingConfidence(trackConf)
                .setMinPosePresenceConfidence(presConf)
                .setOutputSegmentationMasks(isSegmentationEnabled)
                .setRunningMode(RunningMode.VIDEO)
                .build()

            videoLandmarker?.close()
            videoLandmarker = PoseLandmarker.createFromOptions(context, options)
            videoLandmarkerDelegate = delegateInt
            true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Processes a CameraX ImageProxy synchronously on the analyzer executor in RunningMode.VIDEO.
     * Guarantees prompt ImageProxy closure in a finally block and exact frame-to-mask synchronization.
     */
    @OptIn(TransformExperimental::class)
    fun detectVideoFrame(imageProxy: ImageProxy, isFrontCamera: Boolean) {
        val uprightBitmap: Bitmap
        val sourceTransform: OutputTransform?
        val segEnabledSnapshot: Boolean
        val configGenSnapshot: Long
        val cropUprightW: Int
        val cropUprightH: Int

        try {
            sourceTransform = try {
                imageProxyTransformFactory.getOutputTransform(imageProxy)
            } catch (_: Exception) {
                null
            }

            val rotationDegrees = imageProxy.imageInfo.rotationDegrees
            val cropRect = Rect(imageProxy.cropRect).apply {
                intersect(0, 0, imageProxy.width, imageProxy.height)
            }
            if (cropRect.width() <= 0 || cropRect.height() <= 0) {
                return
            }

            cropUprightW = if (rotationDegrees == 90 || rotationDegrees == 270) cropRect.height() else cropRect.width()
            cropUprightH = if (rotationDegrees == 90 || rotationDegrees == 270) cropRect.width() else cropRect.height()

            segEnabledSnapshot = isSegmentationEnabled
            configGenSnapshot = activeConfigGeneration

            val maxDim = if (segEnabledSnapshot) adaptiveMaxDim else POSE_ONLY_MAX_DIM
            uprightBitmap = extractCroppedUprightBitmap(
                imageProxy = imageProxy,
                cropRect = cropRect,
                rotationDegrees = rotationDegrees,
                isFrontCamera = isFrontCamera,
                maxDim = maxDim
            ) ?: return
        } catch (_: Exception) {
            return
        } finally {
            try {
                imageProxy.close()
            } catch (_: Exception) {
                // Safe ignore
            }
        }

        // Run MediaPipe inference off-camera-buffer (ImageProxy already closed above)
        val tStart = SystemClock.elapsedRealtime()
        var result: PoseLandmarkerResult? = null
        var activeDelegateUsed = DELEGATE_CPU
        synchronized(videoLock) {
            // Discard frame if mode toggled during extraction
            if (configGenSnapshot != activeConfigGeneration) return
            if (videoLandmarker == null) {
                initVideoLandmarkerLocked()
            }
            val landmarker = videoLandmarker ?: return
            activeDelegateUsed = videoLandmarkerDelegate

            val now = SystemClock.uptimeMillis()
            val frameTime = if (now <= lastFrameTimeMs) lastFrameTimeMs + 1L else now
            lastFrameTimeMs = frameTime

            val mpImage = BitmapImageBuilder(uprightBitmap).build()
            result = try {
                landmarker.detectForVideo(mpImage, frameTime)
            } catch (_: Exception) {
                // If GPU delegate fails mid-stream, fall back cleanly to CPU
                if (activeDelegateUsed == DELEGATE_GPU) {
                    if (isSegmentationEnabled) segmentationSupportsGpu = false
                    else currentDelegate = DELEGATE_CPU
                    initVideoLandmarkerLocked()
                }
                null
            }
        }

        val inferenceTimeMs = SystemClock.elapsedRealtime() - tStart
        updateAdaptiveResolution(inferenceTimeMs, segEnabledSnapshot)

        val mpResult = result ?: return
        val landmarks = mapLandmarkResult(mpResult)

        var refinedAlpha: ByteArray? = null
        var mw = 0
        var mh = 0

        if (segEnabledSnapshot && isSegmentationEnabled) {
            val masksOpt = mpResult.segmentationMasks()
            if (masksOpt.isPresent && masksOpt.get().isNotEmpty()) {
                gpuEmptyMaskStreak = 0
                emptyMaskStreak = 0
                val maskImage = masksOpt.get()[0]
                mw = maskImage.width
                mh = maskImage.height
                val total = mw * mh
                val floatBuf = if (reusableMaskFloats?.size == total) {
                    reusableMaskFloats!!
                } else {
                    FloatArray(total).also { reusableMaskFloats = it }
                }
                val buf = ByteBufferExtractor.extract(maskImage).asFloatBuffer()
                buf.rewind()
                buf.get(floatBuf, 0, total)

                val refined = liveMaskRefiner.refineLiveMask(
                    rawMask = floatBuf,
                    width = mw,
                    height = mh,
                    hasPoseLandmarks = landmarks.isNotEmpty()
                )
                if (refined != null) {
                    refinedAlpha = refined.alphaBytes
                }
            } else {
                emptyMaskStreak++
                if (emptyMaskStreak >= 4) {
                    liveMaskRefiner.resetTemporalState()
                }
                if (landmarks.isNotEmpty() && activeDelegateUsed == DELEGATE_GPU) {
                    gpuEmptyMaskStreak++
                    if (gpuEmptyMaskStreak >= 3) {
                        synchronized(videoLock) {
                            segmentationSupportsGpu = false
                            initVideoLandmarkerLocked()
                        }
                    }
                }
            }
        }

        landmarkerListener?.onResults(
            ResultBundle(
                landmarks = landmarks,
                inferenceTimeMs = inferenceTimeMs,
                inputImageHeight = uprightBitmap.height,
                inputImageWidth = uprightBitmap.width,
                frameBitmap = if (refinedAlpha != null) uprightBitmap else null,
                refinedMaskAlpha = refinedAlpha,
                maskWidth = mw,
                maskHeight = mh,
                imageProxyOutputTransform = sourceTransform,
                cropUprightWidth = cropUprightW,
                cropUprightHeight = cropUprightH
            )
        )
    }

    private fun updateAdaptiveResolution(inferenceMs: Long, segEnabled: Boolean) {
        if (!segEnabled) return
        if (inferenceMs > 65L) {
            slowFrameStreak++
            if (slowFrameStreak >= 5 && adaptiveMaxDim > LOW_RES_MAX_DIM) {
                adaptiveMaxDim = LOW_RES_MAX_DIM
                slowFrameStreak = 0
            }
        } else if (inferenceMs < 28L) {
            slowFrameStreak = 0
        }
    }

    private fun extractCroppedUprightBitmap(
        imageProxy: ImageProxy,
        cropRect: Rect,
        rotationDegrees: Int,
        isFrontCamera: Boolean,
        maxDim: Int
    ): Bitmap? {
        val srcBitmap: Bitmap
        var tempSrcToRecycle: Bitmap? = null

        val isRgbaTight = imageProxy.format == PixelFormat.RGBA_8888 &&
            imageProxy.planes.isNotEmpty() &&
            imageProxy.planes[0].pixelStride == 4 &&
            imageProxy.planes[0].rowStride == imageProxy.width * 4

        if (isRgbaTight) {
            val reusable = reusableSrcBitmap
            srcBitmap = if (reusable != null && !reusable.isRecycled &&
                reusable.width == imageProxy.width && reusable.height == imageProxy.height
            ) {
                reusable
            } else {
                reusable?.recycle()
                Bitmap.createBitmap(imageProxy.width, imageProxy.height, Bitmap.Config.ARGB_8888)
                    .also { reusableSrcBitmap = it }
            }
            val buffer = imageProxy.planes[0].buffer
            buffer.rewind()
            srcBitmap.copyPixelsFromBuffer(buffer)
        } else {
            srcBitmap = imageProxy.toBitmap()
            tempSrcToRecycle = srcBitmap
        }

        val cropW = cropRect.width()
        val cropH = cropRect.height()
        val uprightW = if (rotationDegrees == 90 || rotationDegrees == 270) cropH else cropW
        val uprightH = if (rotationDegrees == 90 || rotationDegrees == 270) cropW else cropH

        val scale = minOf(maxDim.toFloat() / maxOf(uprightW, uprightH).toFloat(), 1f)
        val outW = (uprightW * scale).roundToInt().coerceAtLeast(16)
        val outH = (uprightH * scale).roundToInt().coerceAtLeast(16)

        val outBitmap = reusableUprightBitmap.let { existing ->
            if (existing != null && !existing.isRecycled &&
                existing.width == outW && existing.height == outH && existing.isMutable
            ) {
                existing
            } else {
                existing?.recycle()
                Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
                    .also { reusableUprightBitmap = it }
            }
        }

        val matrix = Matrix().apply {
            postTranslate(-cropRect.exactCenterX(), -cropRect.exactCenterY())
            postRotate(rotationDegrees.toFloat())
            if (isFrontCamera) {
                postScale(-1f, 1f)
            }
            postScale(scale, scale)
            postTranslate(outW * 0.5f, outH * 0.5f)
        }

        Canvas(outBitmap).drawBitmap(srcBitmap, matrix, transformPaint)
        tempSrcToRecycle?.recycle()
        return outBitmap
    }

    enum class OutlineStyle { BODY_MASK, EDGE_SKETCH, COMBINED }

    data class ImageExtractionResult(
        val landmarks: List<LandmarkPoint>,
        val outlineBitmap: Bitmap?,
        val maskData: FloatArray? = null,
        val maskWidth: Int = 0,
        val maskHeight: Int = 0,
        val sourceWidth: Int = 0,
        val sourceHeight: Int = 0
    )

    private fun getOrCreateImageLandmarkerLocked(): PoseLandmarker {
        imageLandmarker?.let { return it }
        val baseOptions = BaseOptions.builder()
            .setModelAssetPath(MODEL_POSE_LANDMARKER_LITE)
            .setDelegate(Delegate.CPU)
            .build()

        val options = PoseLandmarker.PoseLandmarkerOptions.builder()
            .setBaseOptions(baseOptions)
            .setMinPoseDetectionConfidence(0.25f)
            .setMinPosePresenceConfidence(0.25f)
            .setOutputSegmentationMasks(true)
            .setRunningMode(RunningMode.IMAGE)
            .build()

        return PoseLandmarker.createFromOptions(context, options).also {
            imageLandmarker = it
        }
    }

    /**
     * Extracts landmarks synchronously from a static gallery bitmap (IMAGE mode).
     */
    fun detectImage(bitmap: Bitmap): Result<List<LandmarkPoint>> {
        return detectImageWithOutline(bitmap).map { it.landmarks }
    }

    /**
     * Extracts 33 pose landmarks, segmentation mask data, and an initial outline bitmap.
     * Falls back to Sobel edge contour extraction if segmentation returns empty so every image works.
     */
    fun detectImageWithOutline(bitmap: Bitmap): Result<ImageExtractionResult> {
        return try {
            val safeBitmap = if (bitmap.config != Bitmap.Config.ARGB_8888) {
                bitmap.copy(Bitmap.Config.ARGB_8888, false)
            } else {
                bitmap
            }

            val result = synchronized(imageLock) {
                val landmarker = getOrCreateImageLandmarkerLocked()
                val mpImage = BitmapImageBuilder(safeBitmap).build()
                landmarker.detect(mpImage)
            }

            val landmarks = mapLandmarkResult(result)
            val masksOpt = result.segmentationMasks()
            var rawMask: FloatArray? = null
            var mw = 0
            var mh = 0
            if (masksOpt.isPresent && masksOpt.get().isNotEmpty()) {
                val maskImage = masksOpt.get()[0]
                mw = maskImage.width
                mh = maskImage.height
                val buf = ByteBufferExtractor.extract(maskImage).asFloatBuffer()
                rawMask = FloatArray(mw * mh)
                buf.get(rawMask)
            }

            val outlineBitmap = generateRefinedOutline(
                sourceBitmap = safeBitmap,
                maskData = rawMask,
                mw = mw,
                mh = mh,
                style = if (rawMask != null) OutlineStyle.BODY_MASK else OutlineStyle.EDGE_SKETCH,
                threshold = 0.45f,
                thickness = 4
            )

            if (safeBitmap !== bitmap) safeBitmap.recycle()

            Result.success(
                ImageExtractionResult(
                    landmarks = landmarks,
                    outlineBitmap = outlineBitmap,
                    maskData = rawMask,
                    maskWidth = mw,
                    maskHeight = mh,
                    sourceWidth = bitmap.width,
                    sourceHeight = bitmap.height
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Generates or refines an outline bitmap from the cached mask and/or source bitmap.
     * Supports BODY_MASK (MediaPipe segmentation), EDGE_SKETCH (Sobel), and COMBINED.
     */
    fun generateRefinedOutline(
        sourceBitmap: Bitmap,
        maskData: FloatArray?,
        mw: Int,
        mh: Int,
        style: OutlineStyle,
        threshold: Float = 0.45f,
        thickness: Int = 4,
        isUserEditedMask: Boolean = false
    ): Bitmap {
        val safeBitmap = if (sourceBitmap.config != Bitmap.Config.ARGB_8888) {
            sourceBitmap.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            sourceBitmap
        }
        val maxDim = 960
        val scale = minOf(maxDim.toFloat() / maxOf(safeBitmap.width, safeBitmap.height), 1f)
        val outW = (safeBitmap.width * scale).toInt().coerceAtLeast(1)
        val outH = (safeBitmap.height * scale).toInt().coerceAtLeast(1)

        val scaledSrc = if (outW != safeBitmap.width || outH != safeBitmap.height) {
            Bitmap.createScaledBitmap(safeBitmap, outW, outH, true)
        } else {
            safeBitmap
        }

        val effectiveStyle = if (maskData == null && style == OutlineStyle.BODY_MASK) {
            OutlineStyle.EDGE_SKETCH
        } else {
            style
        }

        val guidedMask = if (maskData != null && mw > 0 && mh > 0 &&
            (effectiveStyle != OutlineStyle.EDGE_SKETCH || isUserEditedMask)
        ) {
            refineMaskWithImageGuidance(
                scaledSrc = scaledSrc,
                rawMask = maskData,
                mw = mw,
                mh = mh,
                outW = outW,
                outH = outH,
                skipAutoRejection = isUserEditedMask
            )
        } else {
            null
        }

        val maskAlpha = if (guidedMask != null && effectiveStyle != OutlineStyle.EDGE_SKETCH) {
            computeGuidedSegmentationContour(guidedMask, outW, outH, threshold, thickness)
        } else {
            null
        }

        val edgeAlpha = if (effectiveStyle == OutlineStyle.EDGE_SKETCH || effectiveStyle == OutlineStyle.COMBINED) {
            computeSobelContour(
                bmp = scaledSrc,
                threshold = threshold,
                guidedMask = guidedMask,
                maskW = outW,
                maskH = outH,
                restrictToMask = effectiveStyle == OutlineStyle.COMBINED || isUserEditedMask
            )
        } else {
            null
        }

        if (scaledSrc !== safeBitmap) scaledSrc.recycle()
        if (safeBitmap !== sourceBitmap) safeBitmap.recycle()

        val pixels = IntArray(outW * outH)
        for (i in pixels.indices) {
            val a1 = maskAlpha?.get(i) ?: 0
            val a2 = edgeAlpha?.get(i) ?: 0
            val alpha = maxOf(a1, a2).coerceIn(0, 255)
            pixels[i] = Color.argb(alpha, 255, 255, 255)
        }
        return Bitmap.createBitmap(pixels, outW, outH, Bitmap.Config.ARGB_8888)
    }

    /**
     * Extracts a transparent-background portrait cutout of the uploaded subject aligned 1:1
     * with [generateRefinedOutline] dimensions so it fits cleanly inside the outline in Both mode.
     */
    fun generateSubjectPortraitCutout(
        sourceBitmap: Bitmap,
        maskData: FloatArray?,
        mw: Int,
        mh: Int,
        isUserEditedMask: Boolean = false
    ): Bitmap {
        val safeBitmap = if (sourceBitmap.config != Bitmap.Config.ARGB_8888) {
            sourceBitmap.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            sourceBitmap
        }
        val maxDim = 960
        val scale = minOf(maxDim.toFloat() / maxOf(safeBitmap.width, safeBitmap.height), 1f)
        val outW = (safeBitmap.width * scale).toInt().coerceAtLeast(1)
        val outH = (safeBitmap.height * scale).toInt().coerceAtLeast(1)

        val scaledSrc = if (outW != safeBitmap.width || outH != safeBitmap.height) {
            Bitmap.createScaledBitmap(safeBitmap, outW, outH, true)
        } else {
            safeBitmap
        }

        val pixels = IntArray(outW * outH)
        scaledSrc.getPixels(pixels, 0, outW, 0, 0, outW, outH)

        if (maskData != null && mw > 0 && mh > 0) {
            val guidedMask = refineMaskWithImageGuidance(
                scaledSrc = scaledSrc,
                rawMask = maskData,
                mw = mw,
                mh = mh,
                outW = outW,
                outH = outH,
                skipAutoRejection = isUserEditedMask
            )
            for (i in pixels.indices) {
                val m = guidedMask[i]
                val t = ((m - 0.24f) / 0.36f).coerceIn(0f, 1f)
                val smooth = t * t * (3f - 2f * t)
                val alpha = (smooth * 255f).roundToInt().coerceIn(0, 255)
                if (alpha == 0) {
                    pixels[i] = 0
                } else {
                    pixels[i] = (alpha shl 24) or (pixels[i] and 0x00FFFFFF)
                }
            }
        }

        if (scaledSrc !== safeBitmap) scaledSrc.recycle()
        if (safeBitmap !== sourceBitmap) safeBitmap.recycle()

        return Bitmap.createBitmap(pixels, outW, outH, Bitmap.Config.ARGB_8888)
    }

    /**
     * Cleans raw segmentation mask and performs luminance-guided joint-bilateral upsampling
     * so subject boundaries snap tightly to hair, shoulders, hands, and clothing contours.
     */
    private fun refineMaskWithImageGuidance(
        scaledSrc: Bitmap,
        rawMask: FloatArray,
        mw: Int,
        mh: Int,
        outW: Int,
        outH: Int,
        skipAutoRejection: Boolean = false
    ): FloatArray {
        val cleanMask = if (skipAutoRejection) {
            rawMask
        } else {
            staticMaskRefiner.refineStaticMask(rawMask, mw, mh, hasPoseLandmarks = true) ?: rawMask
        }

        val total = outW * outH
        val pixels = IntArray(total)
        scaledSrc.getPixels(pixels, 0, outW, 0, 0, outW, outH)
        val lum = FloatArray(total)
        for (i in 0 until total) {
            lum[i] = fastLuma(pixels[i])
        }

        val coarse = FloatArray(total)
        val invW = 1f / (outW - 1).coerceAtLeast(1)
        val invH = 1f / (outH - 1).coerceAtLeast(1)
        for (y in 0 until outH) {
            val ny = y * invH
            val row = y * outW
            for (x in 0 until outW) {
                coarse[row + x] = PortraitMaskRefiner.sampleBilinear(cleanMask, mw, mh, x * invW, ny)
            }
        }

        val guided = FloatArray(total)
        val step = 2
        for (y in 0 until outH) {
            val row = y * outW
            for (x in 0 until outW) {
                val m0 = coarse[row + x]
                if (m0 <= 0.05f || m0 >= 0.92f) {
                    guided[row + x] = m0
                    continue
                }
                val l0 = lum[row + x]
                var mSum = m0
                var wSum = 1f
                for (dy in -1..1) {
                    val ny = (y + dy * step).coerceIn(0, outH - 1)
                    val nRow = ny * outW
                    for (dx in -1..1) {
                        if (dx == 0 && dy == 0) continue
                        val nx = (x + dx * step).coerceIn(0, outW - 1)
                        val nl = lum[nRow + nx]
                        val dl = abs(nl - l0)
                        val spatial = if (dx == 0 || dy == 0) 0.85f else 0.60f
                        val w = spatial * exp((-dl * dl * 55f).toDouble()).toFloat()
                        mSum += coarse[nRow + nx] * w
                        wSum += w
                    }
                }
                guided[row + x] = (mSum / wSum).coerceIn(0f, 1f)
            }
        }
        return guided
    }

    /**
     * Extracts a smooth, circular-kernel anti-aliased outline contour from the image-guided mask.
     */
    private fun computeGuidedSegmentationContour(
        guidedMask: FloatArray,
        outW: Int,
        outH: Int,
        threshold: Float,
        thickness: Int
    ): IntArray {
        val total = outW * outH
        val soft = FloatArray(total)
        val lowBand = (threshold - 0.12f).coerceIn(0.05f, 0.85f)
        val span = 0.24f
        for (i in 0 until total) {
            val t = ((guidedMask[i] - lowBand) / span).coerceIn(0f, 1f)
            soft[i] = t * t * (3f - 2f * t)
        }

        val rOuter = thickness.coerceIn(2, 7)
        val rOuterSq = rOuter * rOuter
        val outerOffsets = ArrayList<IntArray>()
        for (dy in -rOuter..rOuter) {
            for (dx in -rOuter..rOuter) {
                val dSq = dx * dx + dy * dy
                if (dSq in 1..rOuterSq) {
                    val dist = kotlin.math.sqrt(dSq.toFloat())
                    val falloff = ((rOuter + 0.75f - dist) / 1.25f).coerceIn(0.25f, 1f)
                    outerOffsets.add(intArrayOf(dx, dy, (falloff * 1000f).toInt()))
                }
            }
        }

        val out = IntArray(total)
        for (y in 0 until outH) {
            val row = y * outW
            for (x in 0 until outW) {
                val center = soft[row + x]
                var maxV = center
                var minV = center

                for (off in outerOffsets) {
                    val dx = off[0]
                    val dy = off[1]
                    val nx = (x + dx).coerceIn(0, outW - 1)
                    val ny = (y + dy).coerceIn(0, outH - 1)
                    val v = soft[ny * outW + nx]
                    val w = off[2] * 0.001f
                    val weightedMax = v * w
                    if (weightedMax > maxV) maxV = weightedMax
                    if (dx * dx + dy * dy <= 2 && v < minV) {
                        minV = v
                    }
                }

                val edge = ((maxV - minV) * 1.15f).coerceIn(0f, 1f)
                val alpha = (edge * edge * (3f - 2f * edge) * 255f).roundToInt().coerceIn(0, 255)
                out[row + x] = if (alpha < 18) 0 else alpha
            }
        }
        return out
    }

    private fun computeSobelContour(
        bmp: Bitmap,
        threshold: Float,
        guidedMask: FloatArray?,
        maskW: Int,
        maskH: Int,
        restrictToMask: Boolean
    ): IntArray {
        val w = bmp.width
        val h = bmp.height
        val srcPixels = IntArray(w * h)
        bmp.getPixels(srcPixels, 0, w, 0, 0, w, h)

        val lum = FloatArray(w * h)
        for (i in srcPixels.indices) {
            lum[i] = fastLuma(srcPixels[i]) * 255f
        }

        val lowEdge = 40f + threshold * 95f
        val highEdge = lowEdge + 55f
        val out = IntArray(w * h)

        for (y in 1 until h - 1) {
            for (x in 1 until w - 1) {
                if (restrictToMask && guidedMask != null && maskW == w && maskH == h) {
                    if (guidedMask[y * w + x] < 0.52f) continue
                }

                val p00 = lum[(y - 1) * w + (x - 1)]
                val p01 = lum[(y - 1) * w + x]
                val p02 = lum[(y - 1) * w + (x + 1)]
                val p10 = lum[y * w + (x - 1)]
                val p12 = lum[y * w + (x + 1)]
                val p20 = lum[(y + 1) * w + (x - 1)]
                val p21 = lum[(y + 1) * w + x]
                val p22 = lum[(y + 1) * w + (x + 1)]

                val gx = -p00 + p02 - 2f * p10 + 2f * p12 - p20 + p22
                val gy = -p00 - 2f * p01 - p02 + p20 + 2f * p21 + p22
                val mag = kotlin.math.sqrt(gx * gx + gy * gy)

                if (mag > lowEdge) {
                    val norm = ((mag - lowEdge) / (highEdge - lowEdge)).coerceIn(0f, 1f)
                    val scaled = if (restrictToMask) norm * 0.72f else norm
                    out[y * w + x] = (scaled * 255f).toInt().coerceIn(0, 255)
                }
            }
        }
        return out
    }

    /**
     * Applies subject-aware portrait background blur to a captured JPEG in Portrait mode:
     * 1. Reads EXIF orientation and normalizes the decoded image to upright before segmentation.
     * 2. Runs segmentation on a 1024px-capped copy (preserving aspect ratio) to minimize memory/latency.
     * 3. Refines the mask (morphological clean + bilinear upsampling + luminance-guided edge snapping).
     * 4. Computes a 3-pass separable box blur (Gaussian approximation) on a downscaled copy with
     *    resolution-normalized radius.
     * 5. Composites the full-resolution sharp foreground over the blurred background strip-by-strip
     *    (avoiding multi-megabyte duplicate full-frame IntArrays) and optionally applies ColorMatrix filter
     *    in the same single JPEG encode cycle.
     * 6. Leaves original bytes untouched if segmentation fails or no person is present.
     */
    fun applyPortraitBlurToJpeg(
        jpegBytes: ByteArray,
        intensity: Float,
        colorMatrixValues: FloatArray? = null
    ): ByteArray {
        val clampedIntensity = intensity.coerceIn(0f, 1f)
        if (clampedIntensity <= 0.02f) {
            return if (colorMatrixValues != null) {
                applyColorMatrixOnly(jpegBytes, colorMatrixValues)
            } else {
                jpegBytes
            }
        }

        var decoded: Bitmap? = null
        var oriented: Bitmap? = null
        var inferenceBmp: Bitmap? = null
        var smallBg: Bitmap? = null
        var blurredSmall: Bitmap? = null
        var blurredFull: Bitmap? = null

        return try {
            val exifOrientation = readExifOrientation(jpegBytes)
            val opts = BitmapFactory.Options().apply {
                inMutable = true
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            decoded = BitmapFactory.decodeByteArray(jpegBytes, 0, jpegBytes.size, opts)
                ?: return jpegBytes

            val rotated = rotateBitmapByExif(decoded, exifOrientation)
            oriented = if (!rotated.isMutable || rotated.config != Bitmap.Config.ARGB_8888) {
                rotated.copy(Bitmap.Config.ARGB_8888, true).also {
                    if (rotated !== decoded) rotated.recycle()
                }
            } else {
                rotated
            }
            if (oriented !== decoded) {
                decoded.recycle()
                decoded = null
            }

            val w = oriented.width
            val h = oriented.height
            if (w <= 16 || h <= 16) return jpegBytes

            // 1. Segment on an aspect-preserving <= 1024px upright image
            val inferScale = minOf(1024f / maxOf(w, h).toFloat(), 1f)
            inferenceBmp = if (inferScale < 0.99f) {
                Bitmap.createScaledBitmap(
                    oriented,
                    (w * inferScale).roundToInt().coerceAtLeast(16),
                    (h * inferScale).roundToInt().coerceAtLeast(16),
                    true
                )
            } else {
                oriented
            }

            val result = synchronized(imageLock) {
                val landmarker = getOrCreateImageLandmarkerLocked()
                val mpImage = BitmapImageBuilder(inferenceBmp).build()
                landmarker.detect(mpImage)
            }
            val landmarks = mapLandmarkResult(result)
            val masksOpt = result.segmentationMasks()
            if (!masksOpt.isPresent || masksOpt.get().isEmpty()) {
                return if (colorMatrixValues != null) {
                    applyColorMatrixToBitmapAndEncode(oriented, colorMatrixValues)
                } else {
                    jpegBytes
                }
            }

            val maskImage = masksOpt.get()[0]
            val mw = maskImage.width
            val mh = maskImage.height
            val rawMask = FloatArray(mw * mh)
            val buf = ByteBufferExtractor.extract(maskImage).asFloatBuffer()
            buf.rewind()
            buf.get(rawMask)

            val refinedMask = staticMaskRefiner.refineStaticMask(
                rawMask = rawMask,
                width = mw,
                height = mh,
                hasPoseLandmarks = landmarks.isNotEmpty()
            ) ?: return if (colorMatrixValues != null) {
                applyColorMatrixToBitmapAndEncode(oriented, colorMatrixValues)
            } else {
                jpegBytes
            }

            // 2. Downscaled 3-pass box blur (Gaussian approximation) with resolution-proportional radius
            val blurScale = if (maxOf(w, h) > 3200) 0.20f else 0.25f
            val bw = (w * blurScale).roundToInt().coerceAtLeast(24)
            val bh = (h * blurScale).roundToInt().coerceAtLeast(24)
            smallBg = Bitmap.createScaledBitmap(oriented, bw, bh, true)
            val normalizedDimFactor = (maxOf(bw, bh) / 500f).coerceIn(0.6f, 2.0f)
            val blurRadius = ((2.5f + clampedIntensity * 12f) * normalizedDimFactor)
                .roundToInt()
                .coerceIn(2, 22)

            blurredSmall = gaussianApproxBoxBlur(smallBg, blurRadius, passes = 3)
            if (smallBg !== blurredSmall) {
                smallBg.recycle()
                smallBg = null
            }
            blurredFull = Bitmap.createScaledBitmap(blurredSmall, w, h, true)
            blurredSmall.recycle()
            blurredSmall = null

            // 3. Strip-by-strip bilinear + edge-aware composite into `oriented` in-place
            val stripHeight = 128
            val fgStrip = IntArray(w * stripHeight)
            val bgStrip = IntArray(w * stripHeight)
            val invW = 1f / (w - 1).coerceAtLeast(1)
            val invH = 1f / (h - 1).coerceAtLeast(1)
            val maskStepX = 1f / mw.toFloat()
            val maskStepY = 1f / mh.toFloat()

            var yStart = 0
            while (yStart < h) {
                val rows = minOf(stripHeight, h - yStart)
                oriented.getPixels(fgStrip, 0, w, 0, yStart, w, rows)
                blurredFull.getPixels(bgStrip, 0, w, 0, yStart, w, rows)

                for (localY in 0 until rows) {
                    val y = yStart + localY
                    val ny = y * invH
                    val rowOff = localY * w
                    for (x in 0 until w) {
                        val nx = x * invW
                        val m0 = PortraitMaskRefiner.sampleBilinear(refinedMask, mw, mh, nx, ny)
                        if (m0 >= 0.78f) continue

                        val fg = fgStrip[rowOff + x]
                        val bg = bgStrip[rowOff + x]
                        if (m0 <= 0.08f) {
                            fgStrip[rowOff + x] = bg
                            continue
                        }

                        // Edge-aware joint refinement in transition band
                        val refinedConf = if (x in 2 until (w - 2) && localY in 1 until (rows - 1)) {
                            val l0 = fastLuma(fg)
                            val pL = fgStrip[rowOff + x - 2]
                            val pR = fgStrip[rowOff + x + 2]
                            val pU = fgStrip[(localY - 1) * w + x]
                            val pD = fgStrip[(localY + 1) * w + x]

                            val wL = lumaWeight(l0, fastLuma(pL))
                            val wR = lumaWeight(l0, fastLuma(pR))
                            val wU = lumaWeight(l0, fastLuma(pU))
                            val wD = lumaWeight(l0, fastLuma(pD))

                            val mL = PortraitMaskRefiner.sampleBilinear(refinedMask, mw, mh, nx - maskStepX, ny)
                            val mR = PortraitMaskRefiner.sampleBilinear(refinedMask, mw, mh, nx + maskStepX, ny)
                            val mU = PortraitMaskRefiner.sampleBilinear(refinedMask, mw, mh, nx, ny - maskStepY)
                            val mD = PortraitMaskRefiner.sampleBilinear(refinedMask, mw, mh, nx, ny + maskStepY)

                            (m0 + mL * wL + mR * wR + mU * wU + mD * wD) / (1f + wL + wR + wU + wD)
                        } else {
                            m0
                        }

                        val t = ((refinedConf - 0.22f) / 0.42f).coerceIn(0f, 1f)
                        val fgWeight = t * t * (3f - 2f * t)
                        if (fgWeight >= 0.99f) continue
                        if (fgWeight <= 0.01f) {
                            fgStrip[rowOff + x] = bg
                        } else {
                            val invWgt = 1f - fgWeight
                            val r = (Color.red(fg) * fgWeight + Color.red(bg) * invWgt).roundToInt().coerceIn(0, 255)
                            val g = (Color.green(fg) * fgWeight + Color.green(bg) * invWgt).roundToInt().coerceIn(0, 255)
                            val b = (Color.blue(fg) * fgWeight + Color.blue(bg) * invWgt).roundToInt().coerceIn(0, 255)
                            fgStrip[rowOff + x] = Color.rgb(r, g, b)
                        }
                    }
                }
                oriented.setPixels(fgStrip, 0, w, 0, yStart, w, rows)
                yStart += rows
            }

            blurredFull.recycle()
            blurredFull = null

            if (colorMatrixValues != null) {
                applyColorMatrixToBitmapAndEncode(oriented, colorMatrixValues)
            } else {
                val out = ByteArrayOutputStream()
                oriented.compress(Bitmap.CompressFormat.JPEG, 95, out)
                out.toByteArray()
            }
        } catch (_: Exception) {
            jpegBytes
        } finally {
            if (inferenceBmp !== oriented && inferenceBmp !== decoded) {
                inferenceBmp?.recycle()
            }
            smallBg?.recycle()
            blurredSmall?.recycle()
            blurredFull?.recycle()
            oriented?.recycle()
            decoded?.recycle()
        }
    }

    private fun applyColorMatrixOnly(jpegBytes: ByteArray, matrixValues: FloatArray): ByteArray {
        var decoded: Bitmap? = null
        var oriented: Bitmap? = null
        return try {
            val orientation = readExifOrientation(jpegBytes)
            decoded = BitmapFactory.decodeByteArray(jpegBytes, 0, jpegBytes.size) ?: return jpegBytes
            oriented = rotateBitmapByExif(decoded, orientation)
            applyColorMatrixToBitmapAndEncode(oriented, matrixValues)
        } catch (_: Exception) {
            jpegBytes
        } finally {
            if (oriented !== decoded) oriented?.recycle()
            decoded?.recycle()
        }
    }

    private fun applyColorMatrixToBitmapAndEncode(bitmap: Bitmap, matrixValues: FloatArray): ByteArray {
        val outBmp = Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(ColorMatrix(matrixValues))
        }
        Canvas(outBmp).drawBitmap(bitmap, 0f, 0f, paint)
        val out = ByteArrayOutputStream()
        outBmp.compress(Bitmap.CompressFormat.JPEG, 95, out)
        outBmp.recycle()
        return out.toByteArray()
    }

    private fun fastLuma(color: Int): Float {
        val r = (color shr 16) and 0xFF
        val g = (color shr 8) and 0xFF
        val b = color and 0xFF
        return (0.299f * r + 0.587f * g + 0.114f * b) / 255f
    }

    private fun lumaWeight(l0: Float, l1: Float): Float {
        val d = abs(l0 - l1)
        return exp((-d * d * 48f).toDouble()).toFloat()
    }

    private fun gaussianApproxBoxBlur(source: Bitmap, radius: Int, passes: Int): Bitmap {
        val w = source.width
        val h = source.height
        var src = IntArray(w * h)
        val tmp = IntArray(w * h)
        var dst = IntArray(w * h)
        source.getPixels(src, 0, w, 0, 0, w, h)
        val div = radius * 2 + 1

        repeat(passes.coerceIn(1, 3)) {
            // Horizontal pass
            for (y in 0 until h) {
                val row = y * w
                var rSum = 0; var gSum = 0; var bSum = 0
                for (i in -radius..radius) {
                    val p = src[row + i.coerceIn(0, w - 1)]
                    rSum += (p shr 16) and 0xFF
                    gSum += (p shr 8) and 0xFF
                    bSum += p and 0xFF
                }
                for (x in 0 until w) {
                    tmp[row + x] = (0xFF shl 24) or
                        ((rSum / div) shl 16) or
                        ((gSum / div) shl 8) or
                        (bSum / div)
                    val addP = src[row + (x + radius + 1).coerceIn(0, w - 1)]
                    val remP = src[row + (x - radius).coerceIn(0, w - 1)]
                    rSum += ((addP shr 16) and 0xFF) - ((remP shr 16) and 0xFF)
                    gSum += ((addP shr 8) and 0xFF) - ((remP shr 8) and 0xFF)
                    bSum += (addP and 0xFF) - (remP and 0xFF)
                }
            }

            // Vertical pass
            for (x in 0 until w) {
                var rSum = 0; var gSum = 0; var bSum = 0
                for (i in -radius..radius) {
                    val p = tmp[i.coerceIn(0, h - 1) * w + x]
                    rSum += (p shr 16) and 0xFF
                    gSum += (p shr 8) and 0xFF
                    bSum += p and 0xFF
                }
                for (y in 0 until h) {
                    dst[y * w + x] = (0xFF shl 24) or
                        ((rSum / div) shl 16) or
                        ((gSum / div) shl 8) or
                        (bSum / div)
                    val addP = tmp[(y + radius + 1).coerceIn(0, h - 1) * w + x]
                    val remP = tmp[(y - radius).coerceIn(0, h - 1) * w + x]
                    rSum += ((addP shr 16) and 0xFF) - ((remP shr 16) and 0xFF)
                    gSum += ((addP shr 8) and 0xFF) - ((remP shr 8) and 0xFF)
                    bSum += (addP and 0xFF) - (remP and 0xFF)
                }
            }

            val swap = src
            src = dst
            dst = swap
        }

        return Bitmap.createBitmap(src, w, h, Bitmap.Config.ARGB_8888)
    }

    private fun mapLandmarkResult(result: PoseLandmarkerResult): List<LandmarkPoint> {
        val firstPose = result.landmarks().firstOrNull() ?: return emptyList()
        return firstPose.mapIndexed { index, mark ->
            LandmarkPoint(
                index = index,
                name = LANDMARK_NAMES.getOrElse(index) { "LANDMARK_$index" },
                x = mark.x(),
                y = mark.y(),
                z = mark.z(),
                visibility = mark.visibility().orElse(1.0f)
            )
        }
    }

    fun clear() {
        synchronized(videoLock) {
            activeConfigGeneration++
            videoLandmarker?.close()
            videoLandmarker = null
            reusableSrcBitmap?.recycle()
            reusableSrcBitmap = null
            reusableUprightBitmap?.recycle()
            reusableUprightBitmap = null
            reusableMaskFloats = null
            liveMaskRefiner.resetTemporalState()
        }
        synchronized(imageLock) {
            imageLandmarker?.close()
            imageLandmarker = null
        }
    }

    companion object {
        const val DELEGATE_CPU = 0
        const val DELEGATE_GPU = 1
        const val MODEL_POSE_LANDMARKER_LITE = "models/pose_landmarker_lite.task"
        const val DEFAULT_POSE_DETECTION_CONFIDENCE = 0.5f
        const val DEFAULT_POSE_TRACKING_CONFIDENCE = 0.5f
        const val DEFAULT_POSE_PRESENCE_CONFIDENCE = 0.5f

        private const val POSE_ONLY_MAX_DIM = 480
        private const val HIGH_RES_MAX_DIM = 720
        private const val LOW_RES_MAX_DIM = 540

        val LANDMARK_NAMES = listOf(
            "NOSE", "LEFT_EYE_INNER", "LEFT_EYE", "LEFT_EYE_OUTER",
            "RIGHT_EYE_INNER", "RIGHT_EYE", "RIGHT_EYE_OUTER",
            "LEFT_EAR", "RIGHT_EAR", "MOUTH_LEFT", "MOUTH_RIGHT",
            "LEFT_SHOULDER", "RIGHT_SHOULDER", "LEFT_ELBOW", "RIGHT_ELBOW",
            "LEFT_WRIST", "RIGHT_WRIST", "LEFT_PINKY", "RIGHT_PINKY",
            "LEFT_INDEX", "RIGHT_INDEX", "LEFT_THUMB", "RIGHT_THUMB",
            "LEFT_HIP", "RIGHT_HIP", "LEFT_KNEE", "RIGHT_KNEE",
            "LEFT_ANKLE", "RIGHT_ANKLE", "LEFT_HEEL", "RIGHT_HEEL",
            "LEFT_FOOT_INDEX", "RIGHT_FOOT_INDEX"
        )
    }
}
