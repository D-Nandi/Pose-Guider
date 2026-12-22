package com.poseguider.app.ui.camera;

import com.poseguider.app.domain.repository.PoseRepository;
import com.poseguider.app.domain.usecase.CalculatePoseMatchUseCase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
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
public final class CameraViewModel_Factory implements Factory<CameraViewModel> {
  private final Provider<CalculatePoseMatchUseCase> calculatePoseMatchUseCaseProvider;

  private final Provider<PoseRepository> repositoryProvider;

  public CameraViewModel_Factory(
      Provider<CalculatePoseMatchUseCase> calculatePoseMatchUseCaseProvider,
      Provider<PoseRepository> repositoryProvider) {
    this.calculatePoseMatchUseCaseProvider = calculatePoseMatchUseCaseProvider;
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public CameraViewModel get() {
    return newInstance(calculatePoseMatchUseCaseProvider.get(), repositoryProvider.get());
  }

  public static CameraViewModel_Factory create(
      Provider<CalculatePoseMatchUseCase> calculatePoseMatchUseCaseProvider,
      Provider<PoseRepository> repositoryProvider) {
    return new CameraViewModel_Factory(calculatePoseMatchUseCaseProvider, repositoryProvider);
  }

  public static CameraViewModel newInstance(CalculatePoseMatchUseCase calculatePoseMatchUseCase,
      PoseRepository repository) {
    return new CameraViewModel(calculatePoseMatchUseCase, repository);
  }
}
