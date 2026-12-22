package com.poseguider.app.di;

import com.poseguider.app.domain.repository.PoseRepository;
import com.poseguider.app.domain.usecase.ExtractPoseFromImageUseCase;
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
public final class AppModule_ProvideExtractPoseFromImageUseCaseFactory implements Factory<ExtractPoseFromImageUseCase> {
  private final Provider<PoseRepository> repositoryProvider;

  public AppModule_ProvideExtractPoseFromImageUseCaseFactory(
      Provider<PoseRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public ExtractPoseFromImageUseCase get() {
    return provideExtractPoseFromImageUseCase(repositoryProvider.get());
  }

  public static AppModule_ProvideExtractPoseFromImageUseCaseFactory create(
      Provider<PoseRepository> repositoryProvider) {
    return new AppModule_ProvideExtractPoseFromImageUseCaseFactory(repositoryProvider);
  }

  public static ExtractPoseFromImageUseCase provideExtractPoseFromImageUseCase(
      PoseRepository repository) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideExtractPoseFromImageUseCase(repository));
  }
}
