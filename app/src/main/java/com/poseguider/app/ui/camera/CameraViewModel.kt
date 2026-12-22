package com.poseguider.app.ui.camera

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poseguider.app.domain.model.AlignmentResult
import com.poseguider.app.domain.model.LandmarkPoint
import com.poseguider.app.domain.model.PoseGuide
import com.poseguider.app.domain.repository.PoseRepository
import com.poseguider.app.domain.usecase.CalculatePoseMatchUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class OverlayMode { PHOTO, OUTLINE, BOTH }
enum class ShootingMode { PHOTO, PORTRAIT }
enum class OutlineColorOption(val displayName: String, val colorValue: Long) {
    TOMATO("Tomato", 0xFFE74732L),
    WHITE("White", 0xFFFFFFFFL),
    YELLOW("Yellow", 0xFFFFD600L),
    CYAN("Cyan", 0xFF00E5FFL),
    PINK("Pink", 0xFFFF337FL),
    BLUE("Blue", 0xFF3D7BFFL),
    BLACK("Black", 0xFF141414L)
}
enum class CameraAspectRatio(val ratioString: String) {
    RATIO_1_1("1:1"),
    RATIO_4_5("4:5"),
    RATIO_9_16("9:16")
}

data class CameraUiState(
    val activeGuide: PoseGuide? = null,
    val shootingMode: ShootingMode = ShootingMode.PHOTO,
    val portraitBlurIntensity: Float = 0.60f,
    val overlayMode: OverlayMode = OverlayMode.OUTLINE,
    val outlineColor: OutlineColorOption = OutlineColorOption.TOMATO,
    val opacity: Float = 0.50f,
    val isOverlayVisible: Boolean = true,
    val alignmentResult: AlignmentResult = AlignmentResult.Idle,
    val aspectRatio: CameraAspectRatio = CameraAspectRatio.RATIO_9_16,
    val timerSeconds: Int = 0, // 0 (off), 3, 5, 10
    val seriesBurstCount: Int = 1, // 1, 3, 5 shots
    val isCountingDown: Boolean = false,
    val remainingCountdown: Int = 0,
    val zoomFactor: Float = 1.0f,
    val minZoomRatio: Float = 1.0f,
    val maxZoomRatio: Float = 5.0f,
    val hasOpticalTelephoto: Boolean = false,
    val opticalTelephotoMinZoom: Float = 2.0f,
    val isFrontCamera: Boolean = false,
    val isTorchOn: Boolean = false,
    val isGridVisible: Boolean = true,
    val outlineOffsetX: Float = 0f,
    val outlineOffsetY: Float = 0f,
    val outlineScale: Float = 1.0f,
    val activeFilter: CameraFilter = CameraFilter.ORIGINAL,
    val isSubjectFocusEnabled: Boolean = true,
    val lastCapturedPhotoUri: String? = null
)

@HiltViewModel
class CameraViewModel @Inject constructor(
    private val calculatePoseMatchUseCase: CalculatePoseMatchUseCase,
    private val repository: PoseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    private var countdownJob: Job? = null

    init {
        // Default to the aesthetic cafe pose from Image 4
        val defaultPose = com.poseguider.app.ui.camera.components.ArtisticPoseContours.BUNDLED_POSES.first()
        setActiveGuide(defaultPose)
    }

    fun setActiveGuide(guide: PoseGuide) {
        _uiState.update {
            it.copy(
                activeGuide = guide,
                outlineOffsetX = 0f,
                outlineOffsetY = 0f,
                outlineScale = 1.0f
            )
        }
        calculatePoseMatchUseCase.resetSmoothing()
    }

    fun setShootingMode(mode: ShootingMode) {
        _uiState.update { it.copy(shootingMode = mode) }
    }

    fun setPortraitBlurIntensity(intensity: Float) {
        _uiState.update { it.copy(portraitBlurIntensity = intensity.coerceIn(0f, 1f)) }
    }

    fun setOverlayMode(mode: OverlayMode) {
        _uiState.update { it.copy(overlayMode = mode) }
    }

    fun setOutlineColor(color: OutlineColorOption) {
        _uiState.update { it.copy(outlineColor = color) }
    }

    fun setOpacity(value: Float) {
        _uiState.update { it.copy(opacity = value.coerceIn(0.20f, 0.80f)) }
    }

    fun toggleOverlayVisibility() {
        _uiState.update { it.copy(isOverlayVisible = !it.isOverlayVisible) }
    }

    fun toggleCameraLens() {
        _uiState.update { it.copy(isFrontCamera = !it.isFrontCamera, zoomFactor = 1.0f, isTorchOn = false) }
    }

    fun toggleGrid() {
        _uiState.update { it.copy(isGridVisible = !it.isGridVisible) }
    }

    fun toggleTorch() {
        _uiState.update { it.copy(isTorchOn = !it.isTorchOn) }
    }

    fun cycleTimer() {
        val nextTimer = when (_uiState.value.timerSeconds) {
            0 -> 3
            3 -> 5
            5 -> 10
            else -> 0
        }
        _uiState.update { it.copy(timerSeconds = nextTimer) }
    }

    fun cycleAspectRatio() {
        val nextRatio = when (_uiState.value.aspectRatio) {
            CameraAspectRatio.RATIO_9_16 -> CameraAspectRatio.RATIO_4_5
            CameraAspectRatio.RATIO_4_5 -> CameraAspectRatio.RATIO_1_1
            CameraAspectRatio.RATIO_1_1 -> CameraAspectRatio.RATIO_9_16
        }
        _uiState.update { it.copy(aspectRatio = nextRatio) }
    }

    fun setZoomFactor(factor: Float) {
        val clamped = factor.coerceIn(_uiState.value.minZoomRatio, _uiState.value.maxZoomRatio)
        _uiState.update { it.copy(zoomFactor = clamped) }
    }

    fun updateZoomLimits(
        minRatio: Float,
        maxRatio: Float,
        hasOpticalTelephoto: Boolean = _uiState.value.hasOpticalTelephoto,
        opticalTelephotoMinZoom: Float = _uiState.value.opticalTelephotoMinZoom
    ) {
        _uiState.update {
            it.copy(
                minZoomRatio = minRatio,
                maxZoomRatio = maxRatio,
                hasOpticalTelephoto = hasOpticalTelephoto,
                opticalTelephotoMinZoom = opticalTelephotoMinZoom
            )
        }
    }

    fun updateOutlineTransform(panX: Float, panY: Float, zoomChange: Float) {
        _uiState.update { state ->
            val newScale = (state.outlineScale * zoomChange).coerceIn(0.4f, 2.5f)
            state.copy(
                outlineOffsetX = state.outlineOffsetX + panX,
                outlineOffsetY = state.outlineOffsetY + panY,
                outlineScale = newScale
            )
        }
    }

    fun resetOutlineTransform() {
        _uiState.update {
            it.copy(
                outlineOffsetX = 0f,
                outlineOffsetY = 0f,
                outlineScale = 1.0f
            )
        }
    }

    fun startCountdown(onTick: () -> Unit, onFinished: () -> Unit) {
        val seconds = _uiState.value.timerSeconds
        if (seconds <= 0) {
            onFinished()
            return
        }

        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            _uiState.update { it.copy(isCountingDown = true, remainingCountdown = seconds) }
            for (remaining in seconds downTo 1) {
                _uiState.update { it.copy(remainingCountdown = remaining) }
                onTick()
                delay(1000L)
            }
            _uiState.update { it.copy(isCountingDown = false, remainingCountdown = 0) }
            onFinished()
        }
    }

    fun cancelCountdown() {
        countdownJob?.cancel()
        _uiState.update { it.copy(isCountingDown = false, remainingCountdown = 0) }
    }

    fun onNewLiveLandmarks(landmarks: List<LandmarkPoint>) {
        val guide = _uiState.value.activeGuide ?: return
        viewModelScope.launch {
            val result = calculatePoseMatchUseCase(landmarks, guide)
            _uiState.update { it.copy(alignmentResult = result) }
        }
    }

    fun onPhotoCaptured(savedUri: String) {
        _uiState.update { it.copy(lastCapturedPhotoUri = savedUri) }
    }

    fun setFilter(filter: CameraFilter) {
        _uiState.update { it.copy(activeFilter = filter) }
    }

    fun toggleSubjectFocus() {
        _uiState.update { it.copy(isSubjectFocusEnabled = !it.isSubjectFocusEnabled) }
    }

    override fun onCleared() {
        super.onCleared()
        countdownJob?.cancel()
        calculatePoseMatchUseCase.resetSmoothing()
    }

    private fun createDefaultStandingPose(): PoseGuide {
        return PoseGuide(
            id = "default_standing",
            title = "Casual Standing Model",
            category = "solo",
            framingHint = "✨ keep the feet close to the bottom frame",
            aspectRatio = "9:16",
            landmarks = listOf(
                LandmarkPoint(0, "NOSE", 0.50f, 0.18f),
                LandmarkPoint(11, "LEFT_SHOULDER", 0.58f, 0.28f),
                LandmarkPoint(12, "RIGHT_SHOULDER", 0.42f, 0.28f),
                LandmarkPoint(13, "LEFT_ELBOW", 0.63f, 0.42f),
                LandmarkPoint(14, "RIGHT_ELBOW", 0.37f, 0.42f),
                LandmarkPoint(15, "LEFT_WRIST", 0.59f, 0.55f),
                LandmarkPoint(16, "RIGHT_WRIST", 0.41f, 0.55f),
                LandmarkPoint(23, "LEFT_HIP", 0.55f, 0.52f),
                LandmarkPoint(24, "RIGHT_HIP", 0.45f, 0.52f),
                LandmarkPoint(25, "LEFT_KNEE", 0.56f, 0.72f),
                LandmarkPoint(26, "RIGHT_KNEE", 0.44f, 0.72f),
                LandmarkPoint(27, "LEFT_ANKLE", 0.57f, 0.92f),
                LandmarkPoint(28, "RIGHT_ANKLE", 0.43f, 0.92f)
            )
        )
    }
}
