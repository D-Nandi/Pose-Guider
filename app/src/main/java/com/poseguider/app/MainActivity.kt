package com.poseguider.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.poseguider.app.ui.camera.CameraScreen
import com.poseguider.app.ui.camera.CameraViewModel
import com.poseguider.app.ui.editor.FilterStudioScreen
import com.poseguider.app.ui.library.LibraryScreen
import com.poseguider.app.ui.library.LibraryViewModel
import com.poseguider.app.ui.library.PhotoGuideDetailScreen
import com.poseguider.app.ui.library.PhotoGuidesScreen
import com.poseguider.app.ui.library.PoseSelectionScreen
import com.poseguider.app.ui.onboarding.PreparePoseScreen
import com.poseguider.app.ui.review.QuickCompareSheet
import com.poseguider.app.ui.theme.LuminaScreenTransition
import com.poseguider.app.ui.theme.NeonGreenLock
import com.poseguider.app.ui.theme.PoseGuiderTheme
import com.poseguider.app.ui.theme.LuminaTomato
import com.poseguider.app.ui.theme.TextDarkBurgundy
import com.poseguider.app.ui.theme.TextMutedPlum
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay

sealed interface AppScreen {
    data object Library : AppScreen
    data object PhotoGuides : AppScreen
    data class PhotoGuideDetail(val tipId: String) : AppScreen
    data object FilterStudio : AppScreen
    data class PoseSelection(val category: String = "Masculine Solo Poses") : AppScreen
    data class PreparePose(val imageUri: String) : AppScreen
    data object Camera : AppScreen
    data class QuickCompare(val photoUri: String) : AppScreen
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val cameraViewModel: CameraViewModel by viewModels()
    private val libraryViewModel: LibraryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Library) }
            var lastPoseCategory by remember { mutableStateOf("solo") }
            var showSavedPopup by remember { mutableStateOf(false) }
            var hasCameraPermission by remember {
                mutableStateOf(
                    ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED
                )
            }

            // Auto-dismiss the gallery-saved pop-up notification after 3 seconds
            LaunchedEffect(showSavedPopup) {
                if (showSavedPopup) {
                    delay(3000L)
                    showSavedPopup = false
                }
            }

            // Zero-permission PhotoPicker launcher for custom reference photo import
            val photoPickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia()
            ) { uri ->
                uri?.let {
                    currentScreen = AppScreen.PreparePose(it.toString())
                }
            }

            // Permission launcher for live camera feed
            val cameraPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { isGranted ->
                hasCameraPermission = isGranted
            }

            LaunchedEffect(Unit) {
                if (!hasCameraPermission) {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            }

            val isCameraDarkTheme = currentScreen is AppScreen.Camera ||
                currentScreen is AppScreen.QuickCompare ||
                currentScreen is AppScreen.FilterStudio

            BackHandler(enabled = currentScreen !is AppScreen.Library) {
                currentScreen = when (currentScreen) {
                    is AppScreen.QuickCompare -> AppScreen.Camera
                    is AppScreen.Camera -> AppScreen.PoseSelection(lastPoseCategory)
                    is AppScreen.PoseSelection -> AppScreen.Library
                    is AppScreen.PhotoGuideDetail -> AppScreen.PhotoGuides
                    is AppScreen.PhotoGuides -> AppScreen.Library
                    is AppScreen.FilterStudio -> AppScreen.Library
                    is AppScreen.PreparePose -> AppScreen.Library
                    else -> AppScreen.Library
                }
            }

            PoseGuiderTheme(forceDarkCameraTheme = isCameraDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        LuminaScreenTransition(
                            targetState = currentScreen,
                            isForward = { from, to ->
                                fun depth(s: AppScreen) = when (s) {
                                    is AppScreen.Library -> 0
                                    is AppScreen.PhotoGuides,
                                    is AppScreen.FilterStudio,
                                    is AppScreen.PoseSelection,
                                    is AppScreen.PreparePose -> 1
                                    is AppScreen.PhotoGuideDetail,
                                    is AppScreen.Camera -> 2
                                    is AppScreen.QuickCompare -> 3
                                }
                                depth(to) >= depth(from)
                            },
                            contentKey = { it::class }
                        ) { screen ->
                            when (screen) {
                            is AppScreen.Library -> {
                                LibraryScreen(
                                    viewModel = libraryViewModel,
                                    onCategorySelected = { category ->
                                        lastPoseCategory = category
                                        currentScreen = AppScreen.PoseSelection(category)
                                    },
                                    onPoseSelected = { guide ->
                                        cameraViewModel.setActiveGuide(guide)
                                        currentScreen = AppScreen.Camera
                                    },
                                    onImportPhotoClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(
                                                ActivityResultContracts.PickVisualMedia.ImageOnly
                                            )
                                        )
                                    },
                                    onPhotoGuidesClick = {
                                        currentScreen = AppScreen.PhotoGuides
                                    },
                                    onFilterStudioClick = {
                                        currentScreen = AppScreen.FilterStudio
                                    }
                                )
                            }

                            is AppScreen.FilterStudio -> {
                                FilterStudioScreen(
                                    onNavigateBack = { currentScreen = AppScreen.Library },
                                    onPhotoSaved = {
                                        showSavedPopup = true
                                        Toast.makeText(
                                            this@MainActivity,
                                            getString(R.string.photo_saved_title),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                )
                            }

                            is AppScreen.PhotoGuides -> {
                                PhotoGuidesScreen(
                                    onNavigateBack = { currentScreen = AppScreen.Library },
                                    onExplorePosesClick = {
                                        lastPoseCategory = "solo"
                                        currentScreen = AppScreen.PoseSelection("solo")
                                    },
                                    onTipSelected = { tipId ->
                                        currentScreen = AppScreen.PhotoGuideDetail(tipId)
                                    }
                                )
                            }

                            is AppScreen.PhotoGuideDetail -> {
                                PhotoGuideDetailScreen(
                                    tipId = screen.tipId,
                                    onNavigateBack = { currentScreen = AppScreen.PhotoGuides },
                                    onTryPosesClick = {
                                        lastPoseCategory = "solo"
                                        currentScreen = AppScreen.PoseSelection("solo")
                                    }
                                )
                            }

                            is AppScreen.PoseSelection -> {
                                PoseSelectionScreen(
                                    categoryTitle = screen.category,
                                    onNavigateBack = { currentScreen = AppScreen.Library },
                                    onContinueWithPose = { selectedPose ->
                                        cameraViewModel.setActiveGuide(selectedPose)
                                        currentScreen = AppScreen.Camera
                                    }
                                )
                            }

                            is AppScreen.PreparePose -> {
                                PreparePoseScreen(
                                    referenceImagePath = screen.imageUri,
                                    onNavigateBack = { currentScreen = AppScreen.Library },
                                    onConfirmPose = { customGuide ->
                                        cameraViewModel.setActiveGuide(customGuide)
                                        currentScreen = AppScreen.Camera
                                    },
                                    onRefineSubject = { /* Refine subject scale/contour */ }
                                )
                            }

                            is AppScreen.Camera -> {
                                CameraScreen(
                                    viewModel = cameraViewModel,
                                    onNavigateBack = { currentScreen = AppScreen.PoseSelection(lastPoseCategory) },
                                    onNavigateToLibrary = { currentScreen = AppScreen.PoseSelection(lastPoseCategory) },
                                    onNavigateToCompare = { photoUri ->
                                        currentScreen = AppScreen.QuickCompare(photoUri)
                                    }
                                )
                            }

                            is AppScreen.QuickCompare -> {
                                QuickCompareSheet(
                                    capturedPhotoUri = screen.photoUri,
                                    targetPose = cameraViewModel.uiState.value.activeGuide,
                                    onRetakeClick = { currentScreen = AppScreen.Camera },
                                    onDoneClick = {
                                        showSavedPopup = true
                                        Toast.makeText(
                                            this@MainActivity,
                                            getString(R.string.photo_saved_title),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        currentScreen = AppScreen.Library
                                    }
                                )
                            }
                        }
                        }

                        // Floating Pop-up Notification when photo is saved to Gallery
                        AnimatedVisibility(
                            visible = showSavedPopup,
                            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .statusBarsPadding()
                                .padding(horizontal = 20.dp, vertical = 14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(12.dp, RoundedCornerShape(20.dp), spotColor = Color(0x44FF2D7A))
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color.White)
                                    .border(1.5.dp, LuminaTomato.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                                    .clickable { showSavedPopup = false }
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(NeonGreenLock.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = Color(0xFF00B85C),
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.photo_saved_title),
                                        color = TextDarkBurgundy,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = stringResource(R.string.photo_saved_subtitle),
                                        color = TextMutedPlum,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
