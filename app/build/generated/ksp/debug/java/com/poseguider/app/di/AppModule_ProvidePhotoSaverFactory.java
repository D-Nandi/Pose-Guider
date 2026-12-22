package com.poseguider.app.di;

import android.content.Context;
import com.poseguider.app.data.repository.PhotoSaver;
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
public final class AppModule_ProvidePhotoSaverFactory implements Factory<PhotoSaver> {
  private final Provider<Context> contextProvider;

  public AppModule_ProvidePhotoSaverFactory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public PhotoSaver get() {
    return providePhotoSaver(contextProvider.get());
  }

  public static AppModule_ProvidePhotoSaverFactory create(Provider<Context> contextProvider) {
    return new AppModule_ProvidePhotoSaverFactory(contextProvider);
  }

  public static PhotoSaver providePhotoSaver(Context context) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.providePhotoSaver(context));
  }
}
