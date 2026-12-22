package com.poseguider.app.domain.model

/**
 * Result of comparing live camera pose landmarks against the active PoseGuide.
 *
 * @param score Overall alignment percentage in [0, 100].
 * @param isAligned Whether the debounced score meets or exceeds the alignment threshold (85%).
 * @param matchedJoints List of joint names that matched within tolerance.
 * @param mismatchedJoints List of joint names that deviate outside tolerance.
 */
data class AlignmentResult(
    val score: Int = 0,
    val isAligned: Boolean = false,
    val matchedJoints: List<String> = emptyList(),
    val mismatchedJoints: List<String> = emptyList(),
    val confidence: Float = 1.0f
) {
    companion object {
        const val ALIGNMENT_THRESHOLD_PERCENT = 85
        const val DEBOUNCE_DURATION_MS = 300L
        val Idle = AlignmentResult(score = 0, isAligned = false)
    }
}
