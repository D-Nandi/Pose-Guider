package com.poseguider.app.di

import android.content.Context
import androidx.room.Room
import com.poseguider.app.data.local.AppDatabase
import com.poseguider.app.data.local.AssetPoseDataSource
import com.poseguider.app.data.local.PoseGuideDao
import com.poseguider.app.data.repository.PhotoSaver
import com.poseguider.app.data.repository.PoseRepositoryImpl
import com.poseguider.app.domain.repository.PoseRepository
import com.poseguider.app.domain.usecase.CalculatePoseMatchUseCase
import com.poseguider.app.domain.usecase.ExtractPoseFromImageUseCase
import com.poseguider.app.ui.camera.PoseHaptics
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    @Singleton
    fun providePoseGuideDao(database: AppDatabase): PoseGuideDao {
        return database.poseGuideDao()
    }

    @Provides
    @Singleton
    fun provideAssetPoseDataSource(@ApplicationContext context: Context): AssetPoseDataSource {
        return AssetPoseDataSource(context)
    }

    @Provides
    @Singleton
    fun providePoseRepository(
        @ApplicationContext context: Context,
        dao: PoseGuideDao,
        assetDataSource: AssetPoseDataSource
    ): PoseRepository {
        return PoseRepositoryImpl(context, dao, assetDataSource)
    }

    @Provides
    @Singleton
    fun providePhotoSaver(@ApplicationContext context: Context): PhotoSaver {
        return PhotoSaver(context)
    }

    @Provides
    @Singleton
    fun providePoseHaptics(@ApplicationContext context: Context): PoseHaptics {
        return PoseHaptics(context)
    }

    @Provides
    @Singleton
    fun provideCalculatePoseMatchUseCase(): CalculatePoseMatchUseCase {
        return CalculatePoseMatchUseCase()
    }

    @Provides
    @Singleton
    fun provideExtractPoseFromImageUseCase(repository: PoseRepository): ExtractPoseFromImageUseCase {
        return ExtractPoseFromImageUseCase(repository)
    }
}
