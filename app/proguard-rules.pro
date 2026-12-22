# MediaPipe Tasks Vision Keep Rules
-keep class com.google.mediapipe.tasks.vision.** { *; }
-keep class com.google.mediapipe.tasks.core.** { *; }
-keep class com.google.mediapipe.tasks.components.** { *; }
-keep class com.google.mediapipe.framework.** { *; }
-keep class com.google.protobuf.** { *; }
-dontwarn com.google.mediapipe.**

# Room Keep Rules
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# CameraX Rules
-keep class androidx.camera.core.** { *; }
-keep class androidx.camera.camera2.** { *; }
-keep class androidx.camera.lifecycle.** { *; }
-keep class androidx.camera.view.** { *; }
-dontwarn androidx.camera.**

# PoseGuider Domain Data Models (Prevent R8 field obfuscation for JSON serialization)
-keepclassmembers class com.poseguider.app.domain.model.** { *; }
-keepclassmembers class com.poseguider.app.data.local.** { *; }

# Compile-time AutoValue processor references bundled inside MediaPipe/Guava dependencies
-dontwarn javax.annotation.processing.**
-dontwarn javax.lang.model.**
