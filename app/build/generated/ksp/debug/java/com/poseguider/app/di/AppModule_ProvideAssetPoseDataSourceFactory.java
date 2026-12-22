package com.poseguider.app.di;

import android.content.Context;
import com.poseguider.app.data.local.AssetPoseDataSource;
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
public final class AppModule_ProvideAssetPoseDataSourceFactory implements Factory<AssetPoseDataSource> {
  private final Provider<Context> contextProvider;

  public AppModule_ProvideAssetPoseDataSourceFactory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public AssetPoseDataSource get() {
    return provideAssetPoseDataSource(contextProvider.get());
  }

  public static AppModule_ProvideAssetPoseDataSourceFactory create(
      Provider<Context> contextProvider) {
    return new AppModule_ProvideAssetPoseDataSourceFactory(contextProvider);
  }

  public static AssetPoseDataSource provideAssetPoseDataSource(Context context) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideAssetPoseDataSource(context));
  }
}
