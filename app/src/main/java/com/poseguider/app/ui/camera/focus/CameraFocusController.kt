package com.poseguider.app.ui.camera.focus

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.camera.core.Camera
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.FocusMeteringResult
import androidx.camera.view.PreviewView
import androidx.compose.ui.geometry.Offset
import androidx.core.content.ContextCompat
import com.google.common.util.concurrent.ListenableFuture
import java.util.concurrent.TimeUnit

enum class FocusVisualState {
    IDLE,
    FOCUSING,
    LOCKED,
    FAILED
}

data class FocusUiOverlay(
    val position: Offset,
    val state: FocusVisualState,
    val isManual: Boolean
)

/**
 * Manages CameraX AF/AE FocusMeteringAction lifecycles, hardware capability checks,
 * result callbacks, steady persistent subject AF locking (`disableAutoCancel()`),
 * and automatic restoration of continuous autofocus after manual lock or subject loss.
 */
class CameraFocusController(
    context: Context,
    private val onSubjectFocusFailed: () -> Unit = {},
    private val onStateChanged: (FocusUiOverlay?) -> Unit
) {
    private enum class ActiveLockMode { NONE, SUBJECT, MANUAL }

    private val mainExecutor = ContextCompat.getMainExecutor(context)
    private val mainHandler = Handler(Looper.getMainLooper())
    private var activeFuture: ListenableFuture<FocusMeteringResult>? = null
    private var dismissRunnable: Runnable? = null
    private var continuousRestoreRunnable: Runnable? = null
    private var currentRequestId: Long = 0L
    private var activeLockMode: ActiveLockMode = ActiveLockMode.NONE

    /**
     * Triggers AF/AE metering at [previewLocalPoint] (must be in PreviewView local coordinates).
     * For AI subject AF (`isManual == false`), uses [FocusMeteringAction.Builder.disableAutoCancel]
     * so focus stays locked on the subject indefinitely until the subject moves, leaves frame,
     * or the user taps manually.
     */
    fun triggerFocus(
        camera: Camera?,
        previewView: PreviewView?,
        previewLocalPoint: Offset,
        isManual: Boolean
    ): Boolean {
        val cam = camera ?: return false
        val pv = previewView ?: return false
        if (pv.width <= 0 || pv.height <= 0) return false

        val clampedX = previewLocalPoint.x.coerceIn(1f, (pv.width - 1).toFloat())
        val clampedY = previewLocalPoint.y.coerceIn(1f, (pv.height - 1).toFloat())

        val factory = pv.meteringPointFactory
        val meteringPoint = factory.createPoint(clampedX, clampedY)

        // Use AF-only on follow-up subject tracking updates to avoid exposure brightness pumping,
        // falling back to AF+AE if the device requires paired metering.
        val preferAfOnly = !isManual && activeLockMode == ActiveLockMode.SUBJECT
        val primaryFlags = if (preferAfOnly) {
            FocusMeteringAction.FLAG_AF
        } else {
            FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE
        }

        val action = buildAction(meteringPoint, primaryFlags, isManual).let { primary ->
            if (isSupported(cam, primary)) {
                primary
            } else if (preferAfOnly) {
                val fallback = buildAction(
                    meteringPoint,
                    FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE,
                    isManual
                )
                if (isSupported(cam, fallback)) fallback else return false
            } else {
                return false
            }
        }

        cancelPendingCallbacks()
        val requestId = ++currentRequestId
        val localOffset = Offset(clampedX, clampedY)
        activeLockMode = if (isManual) ActiveLockMode.MANUAL else ActiveLockMode.SUBJECT

        onStateChanged(
            FocusUiOverlay(
                position = localOffset,
                state = FocusVisualState.FOCUSING,
                isManual = isManual
            )
        )

        return try {
            val future = cam.cameraControl.startFocusAndMetering(action)
            activeFuture = future
            future.addListener({
                if (requestId != currentRequestId) return@addListener
                val success = try {
                    future.get().isFocusSuccessful
                } catch (_: Exception) {
                    false
                }
                val finalState = if (success) FocusVisualState.LOCKED else FocusVisualState.FAILED
                if (!success && !isManual) {
                    onSubjectFocusFailed()
                }
                onStateChanged(
                    FocusUiOverlay(
                        position = localOffset,
                        state = finalState,
                        isManual = isManual
                    )
                )
                scheduleReticleDismiss(requestId, if (isManual) 1400L else 850L)
                if (isManual) {
                    scheduleManualModeReset(requestId, MANUAL_LOCK_SECONDS * 1000L)
                }
            }, mainExecutor)
            true
        } catch (_: Exception) {
            activeLockMode = ActiveLockMode.NONE
            onStateChanged(null)
            false
        }
    }

    /**
     * Releases an active AI subject AF lock back to continuous autofocus when the subject
     * leaves the frame or Subject AF is turned off, without interrupting a manual tap lock.
     */
    fun releaseSubjectLock(camera: Camera?) {
        if (activeLockMode != ActiveLockMode.SUBJECT) return
        cancel(camera)
    }

    /**
     * Cancels any in-flight metering and restores continuous AF/AE.
     */
    fun cancel(camera: Camera?) {
        currentRequestId++
        cancelPendingCallbacks()
        activeFuture = null
        activeLockMode = ActiveLockMode.NONE
        try {
            camera?.cameraControl?.cancelFocusAndMetering()
        } catch (_: Exception) {
            // Safe ignore during teardown
        }
        onStateChanged(null)
    }

    private fun buildAction(
        meteringPoint: androidx.camera.core.MeteringPoint,
        flags: Int,
        isManual: Boolean
    ): FocusMeteringAction {
        val builder = FocusMeteringAction.Builder(meteringPoint, flags)
        if (isManual) {
            builder.setAutoCancelDuration(MANUAL_LOCK_SECONDS, TimeUnit.SECONDS)
        } else {
            builder.disableAutoCancel()
        }
        return builder.build()
    }

    private fun isSupported(camera: Camera, action: FocusMeteringAction): Boolean {
        return try {
            camera.cameraInfo.isFocusMeteringSupported(action)
        } catch (_: Exception) {
            false
        }
    }

    private fun scheduleReticleDismiss(requestId: Long, delayMs: Long) {
        val runnable = Runnable {
            if (requestId == currentRequestId) {
                onStateChanged(null)
            }
        }
        dismissRunnable = runnable
        mainHandler.postDelayed(runnable, delayMs)
    }

    private fun scheduleManualModeReset(requestId: Long, delayMs: Long) {
        val runnable = Runnable {
            if (requestId == currentRequestId && activeLockMode == ActiveLockMode.MANUAL) {
                activeLockMode = ActiveLockMode.NONE
            }
        }
        continuousRestoreRunnable = runnable
        mainHandler.postDelayed(runnable, delayMs)
    }

    private fun cancelPendingCallbacks() {
        dismissRunnable?.let { mainHandler.removeCallbacks(it) }
        continuousRestoreRunnable?.let { mainHandler.removeCallbacks(it) }
        dismissRunnable = null
        continuousRestoreRunnable = null
    }

    companion object {
        private const val MANUAL_LOCK_SECONDS = 5L
    }
}
