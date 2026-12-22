package com.poseguider.app.di;

import com.poseguider.app.domain.usecase.CalculatePoseMatchUseCase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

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
public final class AppModule_ProvideCalculatePoseMatchUseCaseFactory implements Factory<CalculatePoseMatchUseCase> {
  @Override
  public CalculatePoseMatchUseCase get() {
    return provideCalculatePoseMatchUseCase();
  }

  public static AppModule_ProvideCalculatePoseMatchUseCaseFactory create() {
    return InstanceHolder.INSTANCE;
  }

  public static CalculatePoseMatchUseCase provideCalculatePoseMatchUseCase() {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideCalculatePoseMatchUseCase());
  }

  private static final class InstanceHolder {
    private static final AppModule_ProvideCalculatePoseMatchUseCaseFactory INSTANCE = new AppModule_ProvideCalculatePoseMatchUseCaseFactory();
  }
}
