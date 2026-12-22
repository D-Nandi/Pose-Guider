package com.poseguider.app.di;

import com.poseguider.app.data.local.AppDatabase;
import com.poseguider.app.data.local.PoseGuideDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata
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
public final class AppModule_ProvidePoseGuideDaoFactory implements Factory<PoseGuideDao> {
  private final Provider<AppDatabase> databaseProvider;

  public AppModule_ProvidePoseGuideDaoFactory(Provider<AppDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public PoseGuideDao get() {
    return providePoseGuideDao(databaseProvider.get());
  }

  public static AppModule_ProvidePoseGuideDaoFactory create(
      Provider<AppDatabase> databaseProvider) {
    return new AppModule_ProvidePoseGuideDaoFactory(databaseProvider);
  }

  public static PoseGuideDao providePoseGuideDao(AppDatabase database) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.providePoseGuideDao(database));
  }
}
