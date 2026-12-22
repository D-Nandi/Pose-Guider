package com.poseguider.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PoseGuideDao {

    @Query("SELECT * FROM pose_guides WHERE category = :category ORDER BY createdAt DESC")
    fun getGuidesByCategory(category: String): Flow<List<PoseGuideEntity>>

    @Query("SELECT * FROM pose_guides ORDER BY createdAt DESC")
    fun getAllGuides(): Flow<List<PoseGuideEntity>>

    @Query("SELECT * FROM pose_guides WHERE id = :id LIMIT 1")
    suspend fun getGuideById(id: String): PoseGuideEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGuide(entity: PoseGuideEntity)

    @Query("DELETE FROM pose_guides WHERE id = :id")
    suspend fun deleteGuideById(id: String)
}
