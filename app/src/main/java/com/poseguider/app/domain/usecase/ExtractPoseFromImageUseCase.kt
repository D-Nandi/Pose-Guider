package com.poseguider.app.domain.usecase

import com.poseguider.app.domain.model.PoseGuide
import com.poseguider.app.domain.repository.PoseRepository

/**
 * UseCase to coordinate the extraction and persistence of custom poses from gallery images.
 */
class ExtractPoseFromImageUseCase(
    private val repository: PoseRepository
) {
    suspend operator fun invoke(guide: PoseGuide): Result<Unit> {
        return try {
            repository.saveCustomPoseGuide(guide)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
