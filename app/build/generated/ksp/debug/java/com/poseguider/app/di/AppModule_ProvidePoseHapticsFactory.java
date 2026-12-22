package com.poseguider.app.di;

import android.content.Context;
import com.poseguider.app.ui.camera.PoseHaptics;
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
public final class AppModule_ProvidePoseHapticsFactory implements Factory<PoseHaptics> {
  private final Provider<Context> contextProvider;

  public AppModule_ProvidePoseHapticsFactory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public PoseHaptics get() {
    return providePoseHaptics(contextProvider.get());
  }

  public static AppModule_ProvidePoseHapticsFactory create(Provider<Context> contextProvider) {
    return new AppModule_ProvidePoseHapticsFactory(contextProvider);
  }

  public static PoseHaptics providePoseHaptics(Context context) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.providePoseHaptics(context));
  }
}
