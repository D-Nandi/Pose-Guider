package com.poseguider.app.ui.camera

import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.RenderEffect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Rational
import android.view.Surface
import android.view.View
import android.view.ViewGroup
import androidx.camera.camera2.interop.Camera2CameraInfo
import androidx.camera.camera2.interop.ExperimentalCamera2Interop
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.UseCaseGroup
import androidx.camera.core.ViewPort
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.camera.view.TransformExperimental
import androidx.camera.view.transform.CoordinateTransform
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.GridOff
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.poseguider.app.R
import com.poseguider.app.data.repository.PhotoSaver
import com.poseguider.app.ml.PoseLandmarkerHelper
import com.poseguider.app.ml.SubjectFocusTracker
import com.poseguider.app.ui.camera.components.CountdownOverlay
import com.poseguider.app.ui.camera.components.SilhouetteOverlay
import com.poseguider.app.ui.camera.focus.CameraFocusController
import com.poseguider.app.ui.camera.focus.FocusUiOverlay
import com.poseguider.app.ui.camera.focus.FocusVisualState
import com.poseguider.app.ui.camera.portrait.FallbackPortraitView
import com.poseguider.app.ui.camera.portrait.GlTexturePortraitView
import com.poseguider.app.ui.camera.portrait.PortraitBlurRenderer
import com.poseguider.app.ui.camera.portrait.PortraitUvMath
import com.poseguider.app.ui.theme.CameraSurfaceGlass
import com.poseguider.app.ui.theme.CameraSurfacePanel
import com.poseguider.app.ui.theme.LuminaTomato
import com.poseguider.app.ui.theme.NeonGreenLock
import com.poseguider.app.ui.theme.ObsidianCameraBg
import com.poseguider.app.ui.theme.glassyDarkPanel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.Executors
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CameraScreen(
    viewModel: CameraViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToCompare: (String) -> Unit,
    onNavigateToLibrary: () -> Unit = onNavigateBack,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()

    val poseHaptics = remember { PoseHaptics(context) }
    val photoSaver = remember { PhotoSaver(context) }
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val subjectFocusTracker = remember { SubjectFocusTracker() }

    var cameraControlInstance by remember { mutableStateOf<Camera?>(null) }
    var previewViewInstance by remember { mutableStateOf<PreviewView?>(null) }
    var previewCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var gestureCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var pvLayoutSize by remember { mutableStateOf(IntSize.Zero) }
    var portraitRenderer by remember { mutableStateOf<PortraitBlurRenderer?>(null) }
    var useFallbackBackend by remember { mutableStateOf(false) }

    var showZoomDial by remember { mutableStateOf(false) }
    var showFilterStrip by remember { mutableStateOf(false) }
    var showToolsPanel by remember { mutableStateOf(false) }
    var hasPortraitSubject by remember { mutableStateOf(false) }
    var isPortraitFrameReady by remember { mutableStateOf(false) }
    var lastPortraitActiveMs by remember { mutableStateOf(0L) }
    var focusOverlay by remember { mutableStateOf<FocusUiOverlay?>(null) }

    val focusController = remember {
        CameraFocusController(
            context = context,
            onSubjectFocusFailed = { subjectFocusTracker.invalidateLastTrigger() },
            onStateChanged = { overlay -> focusOverlay = overlay }
        )
    }

    val latestShootingMode by rememberUpdatedState(uiState.shootingMode)
    val latestBlurIntensity by rememberUpdatedState(uiState.portraitBlurIntensity)
    val latestFilter by rememberUpdatedState(uiState.activeFilter)
    val latestIsFrontCamera by rememberUpdatedState(uiState.isFrontCamera)
    val latestSubjectFocusEnabled by rememberUpdatedState(uiState.isSubjectFocusEnabled)
    val latestOverlayVisible by rememberUpdatedState(uiState.isOverlayVisible)

    val poseLandmarkerHelper = remember {
        PoseLandmarkerHelper(
            context = context,
            landmarkerListener = object : PoseLandmarkerHelper.LandmarkerListener {
                override fun onResults(resultBundle: PoseLandmarkerHelper.ResultBundle) {
                    viewModel.onNewLiveLandmarks(resultBundle.landmarks)
                    val nowMs = SystemClock.elapsedRealtime()

                    val frameBmp = resultBundle.frameBitmap
                    val maskBytes = resultBundle.refinedMaskAlpha
                    val renderer = portraitRenderer
                    val portraitModeEnabled = latestShootingMode == ShootingMode.PORTRAIT &&
                        latestBlurIntensity > 0.02f
                    val portraitActive = portraitModeEnabled &&
                        frameBmp != null &&
                        maskBytes != null &&
                        resultBundle.maskWidth > 0 &&
                        resultBundle.maskHeight > 0 &&
                        renderer != null

                    if (portraitActive) {
                        lastPortraitActiveMs = nowMs
                        renderer!!.submitFrame(
                            frameBitmap = frameBmp!!,
                            maskAlphaBytes = maskBytes!!,
                            maskWidth = resultBundle.maskWidth,
                            maskHeight = resultBundle.maskHeight,
                            blurIntensity = latestBlurIntensity,
                            colorMatrixValues = latestFilter.matrixValues
                        )
                        if (!hasPortraitSubject) {
                            mainHandler.post { hasPortraitSubject = true }
                        }
                    } else if (!portraitModeEnabled) {
                        lastPortraitActiveMs = 0L
                        if (hasPortraitSubject || isPortraitFrameReady) {
                            renderer?.clearSubject()
                            mainHandler.post {
                                hasPortraitSubject = false
                                isPortraitFrameReady = false
                            }
                        }
                    } else if ((hasPortraitSubject || isPortraitFrameReady) &&
                        lastPortraitActiveMs > 0L &&
                        (nowMs - lastPortraitActiveMs) > 650L
                    ) {
                        lastPortraitActiveMs = 0L
                        renderer?.clearSubject()
                        mainHandler.post {
                            hasPortraitSubject = false
                            isPortraitFrameReady = false
                        }
                    }

                    // AI-assisted steady subject focus (face center / upper-body / portrait mask fallback)
                    if (latestSubjectFocusEnabled) {
                        val maskFallback = if (resultBundle.landmarks.isEmpty() &&
                            maskBytes != null &&
                            resultBundle.maskWidth > 0 &&
                            resultBundle.maskHeight > 0
                        ) {
                            SubjectFocusTracker.extractMaskFocusTarget(
                                maskAlphaBytes = maskBytes,
                                width = resultBundle.maskWidth,
                                height = resultBundle.maskHeight
                            )
                        } else {
                            null
                        }

                        val normTarget = subjectFocusTracker.evaluateFocusTrigger(
                            landmarks = resultBundle.landmarks,
                            nowMs = nowMs,
                            fallbackTarget = maskFallback
                        )
                        if (normTarget != null) {
                            mainHandler.post {
                                val pv = previewViewInstance ?: return@post
                                val cam = cameraControlInstance ?: return@post
                                if (pv.width <= 0 || pv.height <= 0) return@post

                                val srcTx = resultBundle.imageProxyOutputTransform
                                val dstTx = try { pv.outputTransform } catch (_: Exception) { null }
                                val previewPoint = if (srcTx != null && dstTx != null &&
                                    resultBundle.cropUprightWidth > 0 && resultBundle.cropUprightHeight > 0
                                ) {
                                    val srcW = resultBundle.cropUprightWidth.toFloat()
                                    val srcH = resultBundle.cropUprightHeight.toFloat()
                                    val ux = if (latestIsFrontCamera) (1f - normTarget.x) * srcW else normTarget.x * srcW
                                    val uy = normTarget.y * srcH
                                    val pt = PointF(ux, uy)
                                    CoordinateTransform(srcTx, dstTx).mapPoint(pt)
                                    Offset(pt.x, pt.y)
                                } else {
                                    val (uvSx, uvSy) = PortraitUvMath.computeFillCenterUvScale(
                                        frameWidth = resultBundle.inputImageWidth,
                                        frameHeight = resultBundle.inputImageHeight,
                                        viewWidth = pv.width,
                                        viewHeight = pv.height
                                    )
                                    val mappedX = ((normTarget.x - 0.5f) / uvSx + 0.5f).coerceIn(0.02f, 0.98f)
                                    val mappedY = ((normTarget.y - 0.5f) / uvSy + 0.5f).coerceIn(0.02f, 0.98f)
                                    Offset(
                                        x = mappedX * pv.width.toFloat(),
                                        y = mappedY * pv.height.toFloat()
                                    )
                                }
                                focusController.triggerFocus(
                                    camera = cam,
                                    previewView = pv,
                                    previewLocalPoint = previewPoint,
                                    isManual = false
                                )
                            }
                        } else if (subjectFocusTracker.shouldReleaseSubjectLock(nowMs)) {
                            mainHandler.post {
                                focusController.releaseSubjectLock(cameraControlInstance)
                            }
                        }
                    }
                }

                override fun onError(error: String, errorCode: Int) {
                    // Non-fatal ML warnings
                }
            }
        )
    }

    // Release active subject AF lock immediately if user turns Subject AF off
    LaunchedEffect(uiState.isSubjectFocusEnabled) {
        if (!uiState.isSubjectFocusEnabled) {
            subjectFocusTracker.reset()
            focusController.releaseSubjectLock(cameraControlInstance)
        }
    }

    // Configure segmentation off the main thread so switching PHOTO <-> PORTRAIT never janks UI
    LaunchedEffect(uiState.shootingMode) {
        val isPortrait = uiState.shootingMode == ShootingMode.PORTRAIT
        if (!isPortrait) {
            lastPortraitActiveMs = 0L
            portraitRenderer?.clearSubject()
            hasPortraitSubject = false
            isPortraitFrameReady = false
        }
        withContext(Dispatchers.Default) {
            poseLandmarkerHelper.setSegmentationEnabled(isPortrait)
        }
    }

    LaunchedEffect(uiState.portraitBlurIntensity, uiState.activeFilter) {
        portraitRenderer?.updateVisualParams(
            blurIntensity = uiState.portraitBlurIntensity,
            colorMatrixValues = uiState.activeFilter.matrixValues
        )
        if (uiState.portraitBlurIntensity <= 0.02f) {
            lastPortraitActiveMs = 0L
            portraitRenderer?.clearSubject()
            hasPortraitSubject = false
            isPortraitFrameReady = false
        }
    }

    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }

    // Function to re-bind CameraX with shared ViewPort + UseCaseGroup
    fun bindCamera() {
        val pv = previewViewInstance ?: return
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            focusController.cancel(cameraControlInstance)
            subjectFocusTracker.reset()
            poseLandmarkerHelper.resetTemporalState()
            lastPortraitActiveMs = 0L
            portraitRenderer?.clearSubject()
            hasPortraitSubject = false
            isPortraitFrameReady = false

            val preview = Preview.Builder().build().also {
                it.surfaceProvider = pv.surfaceProvider
            }

            val imageAnalysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                .build()
                .also { analysis ->
                    analysis.setAnalyzer(cameraExecutor) { imageProxy ->
                        poseLandmarkerHelper.detectVideoFrame(
                            imageProxy = imageProxy,
                            isFrontCamera = latestIsFrontCamera
                        )
                    }
                }

            val cameraSelector = if (uiState.isFrontCamera) {
                CameraSelector.DEFAULT_FRONT_CAMERA
            } else {
                CameraSelector.DEFAULT_BACK_CAMERA
            }

            val fallbackRational = when (uiState.aspectRatio) {
                CameraAspectRatio.RATIO_1_1 -> Rational(1, 1)
                CameraAspectRatio.RATIO_4_5 -> Rational(4, 5)
                CameraAspectRatio.RATIO_9_16 -> Rational(9, 16)
            }
            val displayRotation = pv.display?.rotation ?: Surface.ROTATION_0
            val viewPort = pv.viewPort ?: ViewPort.Builder(fallbackRational, displayRotation)
                .setScaleType(ViewPort.FILL_CENTER)
                .build()

            val useCaseGroup = UseCaseGroup.Builder()
                .setViewPort(viewPort)
                .addUseCase(preview)
                .addUseCase(imageCapture)
                .addUseCase(imageAnalysis)
                .build()

            try {
                cameraProvider.unbindAll()
                val cam = cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    useCaseGroup
                )
                cameraControlInstance = cam

                // Inspect logical multi-camera capability for optical telephoto vs digital zoom
                val hasMultiCam = try {
                    val cam2Info = Camera2CameraInfo.from(cam.cameraInfo)
                    val caps = cam2Info.getCameraCharacteristic(
                        android.hardware.camera2.CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES
                    )
                    !uiState.isFrontCamera && caps?.contains(
                        android.hardware.camera2.CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_LOGICAL_MULTI_CAMERA
                    ) == true
                } catch (_: Exception) {
                    false
                }

                // Observe zoom limits
                cam.cameraInfo.zoomState.observe(lifecycleOwner) { zoomState ->
                    zoomState?.let {
                        viewModel.updateZoomLimits(
                            minRatio = it.minZoomRatio,
                            maxRatio = it.maxZoomRatio,
                            hasOpticalTelephoto = hasMultiCam && it.maxZoomRatio >= 2.0f,
                            opticalTelephotoMinZoom = 2.0f
                        )
                    }
                }
            } catch (_: Exception) {
                // Safe ignore if camera unavailable
            }
        }, ContextCompat.getMainExecutor(context))
    }

    // Rebind CameraX with updated ViewPort when lens, aspect ratio, rotation, or PreviewView size changes
    LaunchedEffect(uiState.isFrontCamera, uiState.aspectRatio, previewViewInstance, pvLayoutSize) {
        val pv = previewViewInstance ?: return@LaunchedEffect
        if (pvLayoutSize.width > 0 && pvLayoutSize.height > 0 && pv.width > 0 && pv.height > 0) {
            bindCamera()
        } else {
            val listener = object : View.OnLayoutChangeListener {
                override fun onLayoutChange(
                    v: View?,
                    left: Int,
                    top: Int,
                    right: Int,
                    bottom: Int,
                    oldLeft: Int,
                    oldTop: Int,
                    oldRight: Int,
                    oldBottom: Int
                ) {
                    if ((right - left) > 0 && (bottom - top) > 0) {
                        pv.removeOnLayoutChangeListener(this)
                        pvLayoutSize = IntSize(right - left, bottom - top)
                    }
                }
            }
            pv.addOnLayoutChangeListener(listener)
        }
    }

    // Reset transient focus/portrait state when lifecycle pauses
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                focusController.cancel(cameraControlInstance)
                subjectFocusTracker.reset()
                poseLandmarkerHelper.resetTemporalState()
                lastPortraitActiveMs = 0L
                portraitRenderer?.clearSubject()
                hasPortraitSubject = false
                isPortraitFrameReady = false
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Reactively update zoom on the camera hardware
    LaunchedEffect(uiState.zoomFactor, cameraControlInstance) {
        cameraControlInstance?.cameraControl?.setZoomRatio(uiState.zoomFactor)
    }

    // Reactively update torch/flash on the camera hardware
    LaunchedEffect(uiState.isTorchOn, cameraControlInstance) {
        cameraControlInstance?.cameraControl?.enableTorch(uiState.isTorchOn)
    }

    // Trigger haptic double-pulse when alignment is locked
    LaunchedEffect(uiState.alignmentResult.isAligned) {
        if (uiState.alignmentResult.isAligned) {
            poseHaptics.onPoseAlignmentLock()
        }
    }

    // Apply selected color filter to PreviewView (used in Photo mode and when Portrait subject is absent)
    LaunchedEffect(uiState.activeFilter, previewViewInstance) {
        val pv = previewViewInstance ?: return@LaunchedEffect
        val colorMatrix = uiState.activeFilter.toColorMatrix()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val colorEffect = colorMatrix?.let {
                RenderEffect.createColorFilterEffect(ColorMatrixColorFilter(it))
            }
            pv.setRenderEffect(colorEffect)
        } else {
            if (colorMatrix != null) {
                val paint = Paint().apply {
                    colorFilter = ColorMatrixColorFilter(colorMatrix)
                }
                pv.setLayerType(View.LAYER_TYPE_HARDWARE, paint)
            } else {
                pv.setLayerType(View.LAYER_TYPE_NONE, null)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            focusController.cancel(cameraControlInstance)
            portraitRenderer?.release()
            cameraExecutor.shutdown()
            poseLandmarkerHelper.clear()
        }
    }

    fun executeCapture() {
        poseHaptics.onShutterClick()
        imageCapture.takePicture(
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    coroutineScope.launch {
                        val rawBytes = try {
                            val buffer = image.planes[0].buffer
                            ByteArray(buffer.remaining()).also { buffer.get(it) }
                        } finally {
                            image.close()
                        }

                        val finalBytes = withContext(Dispatchers.Default) {
                            if (uiState.shootingMode == ShootingMode.PORTRAIT && uiState.portraitBlurIntensity > 0.02f) {
                                poseLandmarkerHelper.applyPortraitBlurToJpeg(
                                    jpegBytes = rawBytes,
                                    intensity = uiState.portraitBlurIntensity,
                                    colorMatrixValues = uiState.activeFilter.matrixValues
                                )
                            } else {
                                applyFilterToCapturedJpeg(rawBytes, uiState.activeFilter)
                            }
                        }

                        val savedUri = photoSaver.savePhoto(finalBytes)
                        savedUri?.let {
                            viewModel.onPhotoCaptured(it.toString())
                            onNavigateToCompare(it.toString())
                        }
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    // Ignore capture error
                }
            }
        )
    }

    val aspectModifier = when (uiState.aspectRatio) {
        CameraAspectRatio.RATIO_9_16 -> Modifier.fillMaxSize()
        CameraAspectRatio.RATIO_4_5 -> Modifier.fillMaxWidth().aspectRatio(4f / 5f)
        CameraAspectRatio.RATIO_1_1 -> Modifier.fillMaxWidth().aspectRatio(1f)
    }

    // Local high-frequency transform states for zero-recomposition 120fps drag & pinch-zoom
    var liveOffsetX by remember { mutableFloatStateOf(uiState.outlineOffsetX) }
    var liveOffsetY by remember { mutableFloatStateOf(uiState.outlineOffsetY) }
    var liveScale by remember { mutableFloatStateOf(uiState.outlineScale) }

    LaunchedEffect(uiState.outlineOffsetX, uiState.outlineOffsetY, uiState.outlineScale) {
        liveOffsetX = uiState.outlineOffsetX
        liveOffsetY = uiState.outlineOffsetY
        liveScale = uiState.outlineScale
    }

    val isOutlineModified = liveOffsetX != 0f ||
        liveOffsetY != 0f ||
        kotlin.math.abs(liveScale - 1.0f) > 0.02f ||
        kotlin.math.abs(uiState.opacity - 0.50f) > 0.02f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianCameraBg)
    ) {
        // 1. Live CameraX Preview + Same-Frame Portrait Compositor + Movable/Zoomable Silhouette Overlay
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = aspectModifier
                    .clip(RoundedCornerShape(if (uiState.aspectRatio == CameraAspectRatio.RATIO_9_16) 0.dp else 16.dp))
                    .onGloballyPositioned { gestureCoords = it }
                    .pointerInput(cameraControlInstance, previewViewInstance) {
                        val touchSlop = viewConfiguration.touchSlop
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val downTime = SystemClock.uptimeMillis()
                            var totalPan = Offset.Zero
                            var wasMultiTouch = false
                            var movedBeyondSlop = false

                            while (true) {
                                val event = awaitPointerEvent()
                                val pressedCount = event.changes.count { it.pressed }
                                if (pressedCount == 0) break

                                if (pressedCount > 1) {
                                    wasMultiTouch = true
                                }
                                val pan = event.calculatePan()
                                val zoom = event.calculateZoom()
                                totalPan += pan
                                if (totalPan.getDistance() > touchSlop || abs(zoom - 1f) > 0.01f) {
                                    movedBeyondSlop = true
                                }

                                if ((wasMultiTouch || movedBeyondSlop) && latestOverlayVisible) {
                                    liveScale = (liveScale * zoom).coerceIn(0.4f, 2.5f)
                                    liveOffsetX += pan.x
                                    liveOffsetY += pan.y
                                    event.changes.forEach { change ->
                                        if (change.positionChanged()) change.consume()
                                    }
                                }
                            }

                            val elapsed = SystemClock.uptimeMillis() - downTime
                            if (!wasMultiTouch && !movedBeyondSlop && elapsed < 350L) {
                                val pv = previewViewInstance
                                val cam = cameraControlInstance
                                if (pv != null && cam != null) {
                                    val localInPreview = if (gestureCoords != null && previewCoords != null) {
                                        previewCoords!!.localPositionOf(gestureCoords!!, down.position)
                                    } else {
                                        down.position
                                    }
                                    subjectFocusTracker.notifyManualFocus(SystemClock.elapsedRealtime())
                                    val triggered = focusController.triggerFocus(
                                        camera = cam,
                                        previewView = pv,
                                        previewLocalPoint = localInPreview,
                                        isManual = true
                                    )
                                    if (triggered) {
                                        poseHaptics.onSliderTick()
                                    }
                                }
                            }
                        }
                    }
            ) {
                AndroidView(
                    factory = { ctx ->
                        PreviewView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                            previewViewInstance = this
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .onGloballyPositioned {
                            previewCoords = it
                            if (it.size != pvLayoutSize) {
                                pvLayoutSize = it.size
                            }
                        }
                )

                // Same-Frame Portrait Compositor (GLES 2.0 on API 26-35 with CPU fallback)
                val showPortraitLayer = uiState.shootingMode == ShootingMode.PORTRAIT &&
                    uiState.portraitBlurIntensity > 0.02f &&
                    hasPortraitSubject &&
                    isPortraitFrameReady

                if (!useFallbackBackend) {
                    AndroidView(
                        factory = { ctx ->
                            GlTexturePortraitView(
                                context = ctx,
                                onFirstFrameRendered = { isPortraitFrameReady = true },
                                onBackendFailed = {
                                    portraitRenderer?.release()
                                    portraitRenderer = null
                                    isPortraitFrameReady = false
                                    useFallbackBackend = true
                                }
                            ).apply {
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                                portraitRenderer = this
                            }
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(if (showPortraitLayer) 1f else 0f)
                    )
                } else {
                    AndroidView(
                        factory = { ctx ->
                            FallbackPortraitView(
                                context = ctx,
                                onFirstFrameRendered = { isPortraitFrameReady = true }
                            ).apply {
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                                portraitRenderer = this
                            }
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(if (showPortraitLayer) 1f else 0f)
                    )
                }

                if (uiState.isOverlayVisible) {
                    SilhouetteOverlay(
                        guide = uiState.activeGuide,
                        alignmentResult = uiState.alignmentResult,
                        overlayMode = uiState.overlayMode,
                        outlineColor = Color(uiState.outlineColor.colorValue),
                        opacity = uiState.opacity,
                        isFrontCamera = uiState.isFrontCamera,
                        isGridVisible = uiState.isGridVisible,
                        outlineOffsetX = { liveOffsetX },
                        outlineOffsetY = { liveOffsetY },
                        outlineScale = { liveScale },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Focus Reticle Ring reflecting live AF/AE state (Manual & Subject-Aware)
                focusOverlay?.let { overlay ->
                    val ringSizeDp = if (overlay.isManual) 68.dp else 56.dp
                    val ringColor = when (overlay.state) {
                        FocusVisualState.LOCKED -> NeonGreenLock
                        FocusVisualState.FAILED -> Color.White.copy(alpha = 0.55f)
                        else -> if (overlay.isManual) LuminaTomato else Color(0xFFFFD166)
                    }
                    val halfPx = with(androidx.compose.ui.platform.LocalDensity.current) {
                        (ringSizeDp / 2).toPx()
                    }
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (overlay.position.x - halfPx).roundToInt(),
                                    y = (overlay.position.y - halfPx).roundToInt()
                                )
                            }
                            .size(ringSizeDp)
                            .border(2.dp, ringColor, CircleShape)
                            .padding(6.dp)
                            .border(1.dp, Color.White.copy(alpha = 0.75f), CircleShape)
                    )
                }
            }
        }

        // 2. Countdown Overlay
        CountdownOverlay(
            remainingSeconds = uiState.remainingCountdown,
            isVisible = uiState.isCountingDown
        )

        // 3. Clean, Uncluttered Camera Controls
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Section: Clean Essential Navigation & Controls + Expandable Tools Panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Back Button
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .size(40.dp)
                            .background(CameraSurfaceGlass, shape = CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }

                    // Aspect Ratio Selector Pill (9:16 -> 4:5 -> 1:1)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(CameraSurfaceGlass)
                            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(18.dp))
                            .clickable {
                                poseHaptics.onSliderTick()
                                viewModel.cycleAspectRatio()
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = uiState.aspectRatio.ratioString,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Essential Right Controls: Flash, Flip, Settings/Tools
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!uiState.isFrontCamera) {
                            IconButton(
                                onClick = {
                                    poseHaptics.onSliderTick()
                                    viewModel.toggleTorch()
                                },
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(
                                        if (uiState.isTorchOn) LuminaTomato else CameraSurfaceGlass,
                                        CircleShape
                                    )
                            ) {
                                Icon(
                                    imageVector = if (uiState.isTorchOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                                    contentDescription = "Flash",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                poseHaptics.onSliderTick()
                                viewModel.toggleCameraLens()
                            },
                            modifier = Modifier
                                .size(38.dp)
                                .background(CameraSurfaceGlass, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Cameraswitch,
                                contentDescription = "Flip Camera",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                poseHaptics.onSliderTick()
                                showToolsPanel = !showToolsPanel
                            },
                            modifier = Modifier
                                .size(38.dp)
                                .background(
                                    if (showToolsPanel) LuminaTomato else CameraSurfaceGlass,
                                    CircleShape
                                )
                                .border(1.dp, Color(0x33FFFFFF), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Camera Controls",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Expandable Secondary Controls Panel (Pose Guidance + Composition & Lighting)
                AnimatedVisibility(
                    visible = showToolsPanel,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassyDarkPanel(cornerRadius = 22.dp)
                            .pointerInput(Unit) { detectTapGestures { /* Consume HUD backdrop taps */ } }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Group 1: Pose Guidance
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "POSE GUIDANCE",
                                color = Color(0xAAFFFFFF),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Overlay Visibility Toggle
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(if (uiState.isOverlayVisible) LuminaTomato else CameraSurfaceGlass)
                                        .clickable {
                                            poseHaptics.onSliderTick()
                                            viewModel.toggleOverlayVisibility()
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (uiState.isOverlayVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "Toggle Outline",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                // Photo / Outline / Both Mode Pills
                                OverlayMode.entries.forEach { mode ->
                                    val isModeSelected = uiState.overlayMode == mode
                                    val label = when (mode) {
                                        OverlayMode.PHOTO -> "Photo"
                                        OverlayMode.OUTLINE -> "Outline"
                                        OverlayMode.BOTH -> "Both"
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(if (isModeSelected) LuminaTomato else CameraSurfaceGlass)
                                            .clickable {
                                                poseHaptics.onSliderTick()
                                                viewModel.setOverlayMode(mode)
                                            }
                                            .padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = if (isModeSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }

                        // Outline Opacity & Reset
                        if (uiState.isOverlayVisible) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Opacity",
                                    color = Color(0xCCFFFFFF),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${(uiState.opacity * 100).toInt()}%",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(34.dp)
                                )
                                Slider(
                                    value = uiState.opacity,
                                    onValueChange = { viewModel.setOpacity(it) },
                                    valueRange = 0.20f..0.80f,
                                    modifier = Modifier.weight(1f).height(28.dp),
                                    colors = SliderDefaults.colors(
                                        thumbColor = LuminaTomato,
                                        activeTrackColor = LuminaTomato,
                                        inactiveTrackColor = Color(0x55FFFFFF)
                                    )
                                )
                                if (isOutlineModified) {
                                    IconButton(
                                        onClick = {
                                            poseHaptics.onSliderTick()
                                            liveOffsetX = 0f
                                            liveOffsetY = 0f
                                            liveScale = 1.0f
                                            viewModel.resetOutlineTransform()
                                            viewModel.setOpacity(0.50f)
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.RestartAlt,
                                            contentDescription = "Reset Outline",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            // Outline Basic Color Swatches
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Color",
                                    color = Color(0xCCFFFFFF),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlineColorOption.entries.forEach { colorOption ->
                                        val isColorSelected = uiState.outlineColor == colorOption
                                        val swatchColor = Color(colorOption.colorValue)
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(swatchColor)
                                                .border(
                                                    width = if (isColorSelected) 2.5.dp else 1.dp,
                                                    color = if (isColorSelected) Color.White else Color(0x66FFFFFF),
                                                    shape = CircleShape
                                                )
                                                .then(
                                                    if (isColorSelected) {
                                                        Modifier
                                                            .padding(2.5.dp)
                                                            .border(1.5.dp, Color(0xAA000000), CircleShape)
                                                    } else {
                                                        Modifier
                                                    }
                                                )
                                                .semantics {
                                                    contentDescription = "Outline color ${colorOption.displayName}"
                                                }
                                                .clickable {
                                                    poseHaptics.onSliderTick()
                                                    viewModel.setOutlineColor(colorOption)
                                                }
                                        )
                                    }
                                }
                            }
                        }

                        // Group 2: Composition & Lighting (Grid, Timer, Filters)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "TOOLS",
                                color = Color(0xAAFFFFFF),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )

                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Subject AF Toggle
                                Row(
                                    modifier = Modifier
                                        .height(32.dp)
                                        .clip(CircleShape)
                                        .background(if (uiState.isSubjectFocusEnabled) LuminaTomato else CameraSurfaceGlass)
                                        .clickable {
                                            poseHaptics.onSliderTick()
                                            viewModel.toggleSubjectFocus()
                                        }
                                        .padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CenterFocusStrong,
                                        contentDescription = "Subject AF",
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text("Subject AF", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }

                                // Grid Toggle
                                Row(
                                    modifier = Modifier
                                        .height(32.dp)
                                        .clip(CircleShape)
                                        .background(if (uiState.isGridVisible) LuminaTomato else CameraSurfaceGlass)
                                        .clickable {
                                            poseHaptics.onSliderTick()
                                            viewModel.toggleGrid()
                                        }
                                        .padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (uiState.isGridVisible) Icons.Default.GridOn else Icons.Default.GridOff,
                                        contentDescription = "Toggle Grid",
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text("Grid", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }

                                // Timer Cycle
                                Row(
                                    modifier = Modifier
                                        .height(32.dp)
                                        .clip(CircleShape)
                                        .background(if (uiState.timerSeconds > 0) LuminaTomato else CameraSurfaceGlass)
                                        .clickable {
                                            poseHaptics.onSliderTick()
                                            viewModel.cycleTimer()
                                        }
                                        .padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Timer,
                                        contentDescription = "Timer",
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = if (uiState.timerSeconds > 0) "${uiState.timerSeconds}s" else "Timer",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                // Color Filters Toggle
                                val isFilterActive = uiState.activeFilter != CameraFilter.ORIGINAL
                                Row(
                                    modifier = Modifier
                                        .height(32.dp)
                                        .clip(CircleShape)
                                        .background(if (isFilterActive || showFilterStrip) LuminaTomato else CameraSurfaceGlass)
                                        .clickable {
                                            poseHaptics.onSliderTick()
                                            showFilterStrip = !showFilterStrip
                                            if (showFilterStrip) showZoomDial = false
                                        }
                                        .padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = "Color Filters",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (isFilterActive) uiState.activeFilter.displayName else "Filters",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Section: Framing Hint + Hardware Zoom + Clean Shutter Panel
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Framing Hint Pill
                Box(
                    modifier = Modifier
                        .padding(horizontal = 24.dp, vertical = 4.dp)
                        .glassyDarkPanel(cornerRadius = 20.dp)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (uiState.shootingMode == ShootingMode.PORTRAIT && !hasPortraitSubject) {
                            "Point camera at a person for Portrait blur"
                        } else {
                            uiState.activeGuide?.framingHint ?: stringResource(R.string.guide_hint_feet_frame)
                        },
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Half-Circle Scrolling Zoom Dial Popup (Long-press 1x/2x/3x/5x)
                if (showZoomDial) {
                    HalfCircleZoomDial(
                        currentZoom = uiState.zoomFactor,
                        minZoom = uiState.minZoomRatio,
                        maxZoom = uiState.maxZoomRatio,
                        onZoomChange = { newZoom ->
                            viewModel.setZoomFactor(newZoom)
                        },
                        onTick = { poseHaptics.onSliderTick() },
                        onDismiss = { showZoomDial = false }
                    )
                }

                // Viral Color Filters Strip
                if (showFilterStrip) {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .glassyDarkPanel(cornerRadius = 22.dp)
                            .padding(vertical = 8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(CameraFilter.entries) { filter ->
                            val isSelected = uiState.activeFilter == filter
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        poseHaptics.onSliderTick()
                                        viewModel.setFilter(filter)
                                    }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(filter.swatchStart, filter.swatchEnd)
                                            )
                                        )
                                        .border(
                                            width = if (isSelected) 2.5.dp else 1.dp,
                                            color = if (isSelected) LuminaTomato else Color(0x66FFFFFF),
                                            shape = CircleShape
                                        )
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = filter.displayName,
                                    color = if (isSelected) LuminaTomato else Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                // Portrait Background Blur Intensity Slider (Only shown in PORTRAIT mode)
                AnimatedVisibility(
                    visible = uiState.shootingMode == ShootingMode.PORTRAIT,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .glassyDarkPanel(cornerRadius = 20.dp)
                            .pointerInput(Unit) { detectTapGestures { /* Consume HUD backdrop taps */ } }
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Blur",
                            color = Color(0xCCFFFFFF),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Slider(
                            value = uiState.portraitBlurIntensity,
                            onValueChange = { viewModel.setPortraitBlurIntensity(it) },
                            valueRange = 0f..1f,
                            modifier = Modifier.weight(1f).height(30.dp),
                            colors = SliderDefaults.colors(
                                thumbColor = LuminaTomato,
                                activeTrackColor = LuminaTomato,
                                inactiveTrackColor = Color(0x55FFFFFF)
                            )
                        )
                        Text(
                            text = "${(uiState.portraitBlurIntensity * 100).toInt()}%",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(36.dp)
                        )
                    }
                }

                // Separate Lens / Zoom Selector (Filters + 1x, 2x, 3x)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
                ) {
                    val isFilterActive = uiState.activeFilter != CameraFilter.ORIGINAL
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .clip(CircleShape)
                            .background(if (isFilterActive || showFilterStrip) LuminaTomato else CameraSurfaceGlass)
                            .border(1.dp, Color(0x33FFFFFF), CircleShape)
                            .clickable {
                                poseHaptics.onSliderTick()
                                showFilterStrip = !showFilterStrip
                                if (showFilterStrip) showZoomDial = false
                            }
                            .padding(horizontal = 11.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Color Filters",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isFilterActive) uiState.activeFilter.displayName else "Filters",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    val presets = listOf(1.0f to "1×", 2.0f to "2×", 3.0f to "3×")
                        .filter { (factor, _) -> factor <= uiState.maxZoomRatio + 0.1f }
                    val isCustomFraction = presets.none { (factor, _) ->
                        kotlin.math.abs(uiState.zoomFactor - factor) < 0.08f
                    }

                    presets.forEach { (factor, label) ->
                        val isSelected = !isCustomFraction && kotlin.math.abs(uiState.zoomFactor - factor) < 0.08f
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) LuminaTomato else CameraSurfaceGlass)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) Color.White.copy(alpha = 0.6f) else Color(0x33FFFFFF),
                                    shape = CircleShape
                                )
                                .combinedClickable(
                                    onClick = {
                                        poseHaptics.onSliderTick()
                                        viewModel.setZoomFactor(factor)
                                    },
                                    onLongClick = {
                                        poseHaptics.onSliderTick()
                                        showFilterStrip = false
                                        showZoomDial = true
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (isSelected) Color.White else Color(0xCCFFFFFF),
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }

                    if (isCustomFraction) {
                        val formatted = String.format(java.util.Locale.US, "%.1f×", uiState.zoomFactor)
                        Box(
                            modifier = Modifier
                                .height(36.dp)
                                .clip(CircleShape)
                                .background(LuminaTomato)
                                .combinedClickable(
                                    onClick = { showZoomDial = !showZoomDial },
                                    onLongClick = {
                                        poseHaptics.onSliderTick()
                                        showFilterStrip = false
                                        showZoomDial = true
                                    }
                                )
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = formatted,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (uiState.zoomFactor > 1.05f) {
                        val isOptical = uiState.hasOpticalTelephoto && uiState.zoomFactor >= uiState.opticalTelephotoMinZoom
                        Text(
                            text = if (isOptical) "Lens" else "Digital",
                            color = Color(0xB3FFFFFF),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(CameraSurfaceGlass)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Main Shooting Mode Selector (PHOTO | PORTRAIT)
                Row(
                    modifier = Modifier
                        .padding(vertical = 4.dp)
                        .glassyDarkPanel(cornerRadius = 22.dp)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ShootingMode.entries.forEach { mode ->
                        val isSelected = uiState.shootingMode == mode
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isSelected) LuminaTomato else Color.Transparent)
                                .clickable {
                                    poseHaptics.onSliderTick()
                                    viewModel.setShootingMode(mode)
                                }
                                .padding(horizontal = 18.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = mode.name,
                                color = if (isSelected) Color.White else Color(0xB3FFFFFF),
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                letterSpacing = 0.8.sp
                            )
                        }
                    }
                }

                // Clean Shutter Control Panel (Compare | Shutter | Pose Library)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .glassyDarkPanel(cornerRadius = 28.dp)
                        .pointerInput(Unit) { detectTapGestures { /* Consume HUD backdrop taps */ } }
                        .padding(horizontal = 24.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val hasShot = uiState.lastCapturedPhotoUri != null
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF2C2535))
                                .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(14.dp))
                                .alpha(if (hasShot) 1f else 0.45f)
                                .clickable(enabled = hasShot) {
                                    uiState.lastCapturedPhotoUri?.let { onNavigateToCompare(it) }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Collections,
                                contentDescription = "Compare Last Shot",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(82.dp)
                                .border(2.dp, LuminaTomato.copy(alpha = 0.40f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(68.dp)
                                    .border(3.dp, LuminaTomato, CircleShape)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .clickable {
                                        if (uiState.timerSeconds > 0) {
                                            viewModel.startCountdown(
                                                onTick = { poseHaptics.onCountdownTick() },
                                                onFinished = { executeCapture() }
                                            )
                                        } else {
                                            executeCapture()
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhotoCamera,
                                    contentDescription = "Capture",
                                    tint = LuminaTomato,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(LuminaTomato)
                                .clickable {
                                    poseHaptics.onSliderTick()
                                    onNavigateToLibrary()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.GridView,
                                contentDescription = "Choose Pose",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HalfCircleZoomDial(
    currentZoom: Float,
    minZoom: Float,
    maxZoom: Float,
    onZoomChange: (Float) -> Unit,
    onTick: () -> Unit,
    onDismiss: () -> Unit
) {
    var lastTenth by remember { mutableStateOf((currentZoom * 10f).toInt()) }
    val latestZoom by rememberUpdatedState(currentZoom)

    Box(
        modifier = Modifier
            .width(260.dp)
            .height(130.dp)
            .pointerInput(minZoom, maxZoom) {
                detectHorizontalDragGestures { change, dragAmount ->
                    change.consume()
                    // Dragging left increases zoom, dragging right decreases zoom (natural dial scroll)
                    val sensitivity = (maxZoom - minZoom).coerceAtLeast(1f) / 320f
                    val nextZoom = (latestZoom - dragAmount * sensitivity).coerceIn(minZoom, maxZoom)
                    val tenth = (nextZoom * 10f).toInt()
                    if (tenth != lastTenth) {
                        lastTenth = tenth
                        onTick()
                    }
                    onZoomChange(nextZoom)
                }
            },
        contentAlignment = Alignment.BottomCenter
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.width / 2f - 12f
            val center = Offset(size.width / 2f, size.height)
            val topLeft = Offset(center.x - radius, center.y - radius)
            val arcSize = Size(radius * 2f, radius * 2f)

            // Semicircle glass backdrop
            drawArc(
                color = Color(0xCC16111C),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = topLeft,
                size = arcSize
            )
            drawArc(
                color = LuminaTomato.copy(alpha = 0.40f),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = 2.5f)
            )

            // Scrolling tick marks along the half-circle
            val step = 0.1f
            val degreesPerUnit = 38f
            var z = minZoom
            while (z <= maxZoom + 0.001f) {
                val angleDeg = 270f + (z - currentZoom) * degreesPerUnit
                if (angleDeg in 188f..352f) {
                    val angleRad = Math.toRadians(angleDeg.toDouble())
                    val isMajor = kotlin.math.abs((z * 2f) - kotlin.math.round(z * 2f)) < 0.05f
                    val innerR = if (isMajor) radius - 22f else radius - 13f
                    val outerR = radius - 4f
                    val p1 = Offset(
                        center.x + (innerR * kotlin.math.cos(angleRad)).toFloat(),
                        center.y + (innerR * kotlin.math.sin(angleRad)).toFloat()
                    )
                    val p2 = Offset(
                        center.x + (outerR * kotlin.math.cos(angleRad)).toFloat(),
                        center.y + (outerR * kotlin.math.sin(angleRad)).toFloat()
                    )
                    drawLine(
                        color = if (isMajor) Color.White else Color(0x88FFFFFF),
                        start = p1,
                        end = p2,
                        strokeWidth = if (isMajor) 3f else 1.5f,
                        cap = StrokeCap.Round
                    )
                }
                z += step
            }

            // Fixed top-center pink needle
            drawLine(
                color = LuminaTomato,
                start = Offset(center.x, center.y - radius + 2f),
                end = Offset(center.x, center.y - radius + 30f),
                strokeWidth = 4.5f,
                cap = StrokeCap.Round
            )
        }

        // Center live zoom readout + close button
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = 14.dp)
        ) {
            Text(
                text = String.format(java.util.Locale.US, "%.1fx", currentZoom),
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "slide to dial zoom",
                color = Color(0xAAFFFFFF),
                fontSize = 10.sp
            )
        }

        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 14.dp, bottom = 8.dp)
                .size(26.dp)
                .background(CameraSurfaceGlass, CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close Zoom Dial",
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
