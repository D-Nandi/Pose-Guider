package com.poseguider.app.di;

import android.content.Context;
import com.poseguider.app.data.local.AssetPoseDataSource;
import com.poseguider.app.data.local.PoseGuideDao;
import com.poseguider.app.domain.repository.PoseRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation"
})
public final class AppModule_ProvidePoseRepositoryFactory implements Factory<PoseRepository> {
  private final Provider<Context> contextProvider;

  private final Provider<PoseGuideDao> daoProvider;

  private final Provider<AssetPoseDataSource> assetDataSourceProvider;

  public AppModule_ProvidePoseRepositoryFactory(Provider<Context> contextProvider,
      Provider<PoseGuideDao> daoProvider, Provider<AssetPoseDataSource> assetDataSourceProvider) {
    this.contextProvider = contextProvider;
    this.daoProvider = daoProvider;
    this.assetDataSourceProvider = assetDataSourceProvider;
  }

  @Override
  public PoseRepository get() {
    return providePoseRepository(contextProvider.get(), daoProvider.get(), assetDataSourceProvider.get());
  }

  public static AppModule_ProvidePoseRepositoryFactory create(Provider<Context> contextProvider,
      Provider<PoseGuideDao> daoProvider, Provider<AssetPoseDataSource> assetDataSourceProvider) {
    return new AppModule_ProvidePoseRepositoryFactory(contextProvider, daoProvider, assetDataSourceProvider);
  }

  public static PoseRepository providePoseRepository(Context context, PoseGuideDao dao,
      AssetPoseDataSource assetDataSource) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.providePoseRepository(context, dao, assetDataSource));
  }
}
