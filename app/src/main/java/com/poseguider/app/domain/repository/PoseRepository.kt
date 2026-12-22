package com.poseguider.app.domain.repository

import com.poseguider.app.domain.model.PoseGuide
import kotlinx.coroutines.flow.Flow

interface PoseRepository {
    fun getPoseGuidesByCategory(category: String): Flow<List<PoseGuide>>
    fun getAllPoseGuides(): Flow<List<PoseGuide>>
    suspend fun getPoseGuideById(id: String): PoseGuide?
    suspend fun saveCustomPoseGuide(guide: PoseGuide)
    suspend fun deleteCustomPoseGuide(id: String)
}
