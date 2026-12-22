package com.poseguider.app.data.repository

import android.content.Context
import com.poseguider.app.data.local.AssetPoseDataSource
import com.poseguider.app.data.local.PoseGuideDao
import com.poseguider.app.data.local.PoseGuideEntity
import com.poseguider.app.data.local.PoseTypeConverters
import com.poseguider.app.data.poses.PoseCatalog
import com.poseguider.app.domain.model.PoseGuide
import com.poseguider.app.domain.repository.PoseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PoseRepositoryImpl(
    private val context: Context,
    private val dao: PoseGuideDao,
    private val assetDataSource: AssetPoseDataSource = AssetPoseDataSource(context),
    private val converters: PoseTypeConverters = PoseTypeConverters()
) : PoseRepository {

    override fun getPoseGuidesByCategory(category: String): Flow<List<PoseGuide>> {
        val bundledPoses = assetDataSource.loadBundledPoses(category)
        return dao.getGuidesByCategory(category).map { entities ->
            val customPoses = entities.map { entity ->
                entity.toDomain().copy(
                    landmarks = converters.toLandmarkList(entity.landmarksJson)
                )
            }
            // Bundled poses appear first, followed by custom saved poses
            bundledPoses + customPoses
        }
    }

    override fun getAllPoseGuides(): Flow<List<PoseGuide>> {
        val allBundled = listOf("solo", "couples", "cafe", "outdoor").flatMap { cat ->
            assetDataSource.loadBundledPoses(cat)
        }
        return dao.getAllGuides().map { entities ->
            val customPoses = entities.map { entity ->
                entity.toDomain().copy(
                    landmarks = converters.toLandmarkList(entity.landmarksJson)
                )
            }
            allBundled + customPoses
        }
    }

    override suspend fun getPoseGuideById(id: String): PoseGuide? {
        val entity = dao.getGuideById(id)
        if (entity != null) {
            return entity.toDomain().copy(
                landmarks = converters.toLandmarkList(entity.landmarksJson)
            )
        }
        // Check bundled assets
        val allBundled = listOf("solo", "couples", "cafe", "outdoor").flatMap { cat ->
            assetDataSource.loadBundledPoses(cat)
        }
        val bundled = allBundled.find { it.id == id }
        if (bundled != null) return bundled
        return PoseCatalog.findPoseById(id)
    }

    override suspend fun saveCustomPoseGuide(guide: PoseGuide) {
        val landmarksJson = converters.fromLandmarkList(guide.landmarks)
        val entity = PoseGuideEntity.fromDomain(guide, landmarksJson)
        dao.insertGuide(entity)
    }

    override suspend fun deleteCustomPoseGuide(id: String) {
        dao.deleteGuideById(id)
    }
}
