package com.poseguider.app.ui.editor

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Deblur
import androidx.compose.material.icons.filled.FilterVintage
import androidx.compose.material.icons.filled.Flare
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.InvertColors
import androidx.compose.material.icons.filled.LensBlur
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poseguider.app.data.repository.PhotoSaver
import com.poseguider.app.ui.camera.PoseHaptics
import com.poseguider.app.ui.components.ZoomableImageBox
import com.poseguider.app.ui.theme.CameraSurfaceGlass
import com.poseguider.app.ui.theme.LuminaTomato
import com.poseguider.app.ui.theme.ObsidianCameraBg
import com.poseguider.app.ui.theme.glassyDarkPanel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class StudioTab(val title: String) {
    FILTERS("Filters"),
    ADJUST("Adjust")
}

@Composable
fun FilterStudioScreen(
    initialImageUri: String? = null,
    onNavigateBack: () -> Unit,
    onPhotoSaved: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val poseHaptics = remember { PoseHaptics(context) }
    val photoSaver = remember { PhotoSaver(context) }

    var selectedUri by remember(initialImageUri) { mutableStateOf(initialImageUri) }
    var hasAutoLaunchedPicker by remember { mutableStateOf(initialImageUri != null) }

    var sourcePreviewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var editedPreviewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var filterThumbnails by remember { mutableStateOf<Map<StudioFilter, Bitmap>>(emptyMap()) }
    var isLoadingPhoto by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    var editState by remember { mutableStateOf(PhotoEditState()) }
    var activeTab by remember { mutableStateOf(StudioTab.FILTERS) }
    var activeCategory by remember { mutableStateOf(FilterCategory.ALL) }
    var activeTool by remember { mutableStateOf(AdjustmentTool.AMBIENCE) }
    var isComparingOriginal by remember { mutableStateOf(false) }

    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedUri = uri.toString()
            editState = PhotoEditState()
        }
    }

    LaunchedEffect(Unit) {
        if (!hasAutoLaunchedPicker && selectedUri == null) {
            hasAutoLaunchedPicker = true
            pickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
    }

    // Load preview bitmap + generate live filter thumbnails whenever a photo is selected
    LaunchedEffect(selectedUri) {
        val uriStr = selectedUri ?: return@LaunchedEffect
        isLoadingPhoto = true
        val parsedUri = Uri.parse(uriStr)

        val loadedPreview = withContext(Dispatchers.IO) {
            PhotoEnhancerProcessor.loadOrientedBitmap(context, parsedUri, maxDim = 960)
        }

        val oldSource = sourcePreviewBitmap
        val oldThumbs = filterThumbnails
        sourcePreviewBitmap = loadedPreview
        editedPreviewBitmap = loadedPreview
        filterThumbnails = emptyMap()
        isLoadingPhoto = false

        if (oldSource != null && oldSource !== loadedPreview) {
            oldSource.recycle()
        }
        oldThumbs.values.forEach { it.recycle() }

        if (loadedPreview != null) {
            val generatedThumbs = withContext(Dispatchers.Default) {
                val thumbScale = 88f / maxOf(loadedPreview.width, loadedPreview.height).toFloat()
                val tw = (loadedPreview.width * thumbScale).roundToInt().coerceAtLeast(24)
                val th = (loadedPreview.height * thumbScale).roundToInt().coerceAtLeast(24)
                val tinyBase = Bitmap.createScaledBitmap(loadedPreview, tw, th, true)

                val map = LinkedHashMap<StudioFilter, Bitmap>(StudioFilter.entries.size)
                for (filter in StudioFilter.entries) {
                    map[filter] = PhotoEnhancerProcessor.applyEdits(
                        tinyBase,
                        PhotoEditState(filter = filter, filterIntensity = 1.0f)
                    )
                }
                tinyBase.recycle()
                map
            }
            filterThumbnails = generatedThumbs
        }
    }

    // Re-render live preview cleanly on latest editState (canceling stale drags)
    LaunchedEffect(sourcePreviewBitmap, editState) {
        val src = sourcePreviewBitmap ?: return@LaunchedEffect
        if (!editState.hasAnyChanges) {
            editedPreviewBitmap = src
            return@LaunchedEffect
        }
        delay(16L)
        val rendered = withContext(Dispatchers.Default) {
            PhotoEnhancerProcessor.applyEdits(src, editState)
        }
        editedPreviewBitmap = rendered
    }

    DisposableEffect(Unit) {
        onDispose {
            filterThumbnails.values.forEach { it.recycle() }
            sourcePreviewBitmap?.recycle()
        }
    }

    fun saveHighResPhoto() {
        val uriStr = selectedUri ?: return
        if (isSaving) return
        isSaving = true
        poseHaptics.onShutterClick()
        coroutineScope.launch {
            val savedUri = withContext(Dispatchers.Default) {
                val parsedUri = Uri.parse(uriStr)
                val fullRes = PhotoEnhancerProcessor.loadOrientedBitmap(
                    context = context,
                    uri = parsedUri,
                    maxDim = 2560
                ) ?: return@withContext null
                val edited = PhotoEnhancerProcessor.applyEdits(fullRes, editState)
                if (edited !== fullRes) fullRes.recycle()
                val jpegBytes = PhotoEnhancerProcessor.encodeToJpegBytes(edited, quality = 95)
                edited.recycle()
                photoSaver.savePhoto(jpegBytes)
            }
            isSaving = false
            savedUri?.let { onPhotoSaved(it.toString()) }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianCameraBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Top Studio Toolbar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .size(40.dp)
                            .background(CameraSurfaceGlass, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }

                    Column {
                        Text(
                            text = "Filter Studio",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (selectedUri == null) "Pick a photo to enhance" else "Pinch to zoom • Hold to compare",
                            color = Color(0x99FFFFFF),
                            fontSize = 11.sp
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = {
                            poseHaptics.onSliderTick()
                            pickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .size(38.dp)
                            .background(CameraSurfaceGlass, CircleShape)
                            .border(1.dp, Color(0x33FFFFFF), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = "Choose Photo",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    if (sourcePreviewBitmap != null && editState.hasAnyChanges) {
                        IconButton(
                            onClick = {
                                poseHaptics.onSliderTick()
                                isComparingOriginal = !isComparingOriginal
                            },
                            modifier = Modifier
                                .size(38.dp)
                                .background(
                                    if (isComparingOriginal) LuminaTomato else CameraSurfaceGlass,
                                    CircleShape
                                )
                                .border(1.dp, Color(0x33FFFFFF), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Compare,
                                contentDescription = "Compare Original",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    if (sourcePreviewBitmap != null) {
                        Box(
                            modifier = Modifier
                                .height(38.dp)
                                .clip(CircleShape)
                                .background(if (isSaving) CameraSurfaceGlass else LuminaTomato)
                                .clickable(enabled = !isSaving) { saveHighResPhoto() }
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Save",
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Main Interactive Photo Viewport
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF16111C))
                    .border(1.dp, Color(0x26FFFFFF), RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                val displayBitmap = if (isComparingOriginal) {
                    sourcePreviewBitmap
                } else {
                    editedPreviewBitmap ?: sourcePreviewBitmap
                }

                when {
                    isLoadingPhoto -> {
                        CircularProgressIndicator(color = LuminaTomato)
                    }
                    displayBitmap != null -> {
                        ZoomableImageBox(
                            bitmap = displayBitmap,
                            contentDescription = "Edited photo preview",
                            resetKey = selectedUri,
                            enableHoldGesture = editState.hasAnyChanges,
                            onHoldStart = { isComparingOriginal = true },
                            onHoldEnd = { isComparingOriginal = false },
                            modifier = Modifier.fillMaxSize()
                        )

                        androidx.compose.animation.AnimatedVisibility(
                            visible = isComparingOriginal,
                            enter = fadeIn(),
                            exit = fadeOut(),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .glassyDarkPanel(cornerRadius = 16.dp)
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "ORIGINAL",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                )
                            }
                        }
                    }
                    else -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(LuminaTomato.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoFixHigh,
                                    contentDescription = null,
                                    tint = LuminaTomato,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Text(
                                text = "Test Trending Filters & Pro Edits",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Pick any photo from your gallery to preview HD clarity, social media looks, ambience, and color adjustments.",
                                color = Color(0x99FFFFFF),
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(LuminaTomato)
                                    .clickable {
                                        poseHaptics.onSliderTick()
                                        pickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                    .padding(horizontal = 22.dp, vertical = 11.dp)
                            ) {
                                Text(
                                    text = "Choose Photo",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // 3. Bottom Studio Controls (Auto Enhance + Filters / Adjust Tabs)
            if (sourcePreviewBitmap != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .glassyDarkPanel(cornerRadius = 26.dp)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Quick Action Row: Auto Enhance | Filters / Adjust Switcher | Reset
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // One-tap HD Auto Enhance
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (editState.autoEnhance) LuminaTomato else CameraSurfaceGlass
                                )
                                .border(1.dp, Color(0x33FFFFFF), CircleShape)
                                .clickable {
                                    poseHaptics.onSliderTick()
                                    editState = editState.copy(autoEnhance = !editState.autoEnhance)
                                }
                                .padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoFixHigh,
                                contentDescription = "Auto Enhance",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Enhance",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Tab Switcher: Filters | Adjust
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0x55000000))
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            StudioTab.entries.forEach { tab ->
                                val isTabSelected = activeTab == tab
                                Row(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (isTabSelected) LuminaTomato else Color.Transparent)
                                        .clickable {
                                            poseHaptics.onSliderTick()
                                            activeTab = tab
                                        }
                                        .padding(horizontal = 12.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (tab == StudioTab.FILTERS) {
                                            Icons.Default.AutoAwesome
                                        } else {
                                            Icons.Default.Tune
                                        },
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = tab.title,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = if (isTabSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }

                        // Reset All Edits
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(
                                    if (editState.hasAnyChanges) CameraSurfaceGlass else Color.Transparent
                                )
                                .clickable(enabled = editState.hasAnyChanges) {
                                    poseHaptics.onSliderTick()
                                    editState = PhotoEditState()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (editState.hasAnyChanges) {
                                Icon(
                                    imageVector = Icons.Default.RestartAlt,
                                    contentDescription = "Reset All",
                                    tint = Color.White,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }

                    if (activeTab == StudioTab.FILTERS) {
                        // Category Pills
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterCategory.entries.forEach { category ->
                                val selected = activeCategory == category
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(
                                            if (selected) LuminaTomato else Color.Transparent
                                        )
                                        .border(
                                            1.dp,
                                            if (selected) LuminaTomato else Color(0x28FFFFFF),
                                            CircleShape
                                        )
                                        .clickable {
                                            poseHaptics.onSliderTick()
                                            activeCategory = category
                                        }
                                        .padding(horizontal = 11.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = category.label,
                                        color = if (selected) Color.White else Color(0xBBFFFFFF),
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }

                        // Filter Intensity Slider (visible when a preset filter is active)
                        AnimatedVisibility(visible = editState.filter != StudioFilter.ORIGINAL) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Intensity",
                                    color = Color(0xCCFFFFFF),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Slider(
                                    value = editState.filterIntensity,
                                    onValueChange = {
                                        editState = editState.copy(filterIntensity = it.coerceIn(0f, 1f))
                                    },
                                    valueRange = 0f..1f,
                                    modifier = Modifier.weight(1f).height(28.dp),
                                    colors = SliderDefaults.colors(
                                        thumbColor = LuminaTomato,
                                        activeTrackColor = LuminaTomato,
                                        inactiveTrackColor = Color(0x55FFFFFF)
                                    )
                                )
                                Text(
                                    text = "${(editState.filterIntensity * 100).roundToInt()}%",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(36.dp)
                                )
                            }
                        }

                        // Live Thumbnail Strip
                        val visibleFilters = remember(activeCategory) {
                            if (activeCategory == FilterCategory.ALL) {
                                StudioFilter.entries
                            } else {
                                listOf(StudioFilter.ORIGINAL) +
                                    StudioFilter.entries.filter { it.category == activeCategory }
                            }
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(horizontal = 2.dp)
                        ) {
                            items(visibleFilters, key = { it.name }) { filter ->
                                val isSelected = editState.filter == filter
                                val thumbBmp = filterThumbnails[filter]
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .width(66.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            poseHaptics.onSliderTick()
                                            editState = editState.copy(
                                                filter = filter,
                                                filterIntensity = if (filter == StudioFilter.ORIGINAL) {
                                                    1f
                                                } else if (editState.filter == filter) {
                                                    editState.filterIntensity
                                                } else {
                                                    1f
                                                }
                                            )
                                        }
                                        .padding(vertical = 2.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(58.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(filter.swatchStart, filter.swatchEnd)
                                                )
                                            )
                                            .border(
                                                width = if (isSelected) 2.5.dp else 1.dp,
                                                color = if (isSelected) LuminaTomato else Color(0x44FFFFFF),
                                                shape = RoundedCornerShape(14.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (thumbBmp != null) {
                                            Image(
                                                bitmap = thumbBmp.asImageBitmap(),
                                                contentDescription = filter.displayName,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = filter.displayName,
                                        color = if (isSelected) LuminaTomato else Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    } else {
                        // ADJUST TAB: Precision Slider + Basic Tool Selector
                        val currentVal = activeTool.getValue(editState.adjustments)
                        val displayInt = (currentVal * 100f).roundToInt()
                        val displayText = if (displayInt > 0 && activeTool.min < 0f) "+$displayInt" else "$displayInt"

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = activeTool.label,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(74.dp)
                            )
                            Slider(
                                value = currentVal,
                                onValueChange = { newVal ->
                                    editState = editState.copy(
                                        adjustments = activeTool.updateValue(editState.adjustments, newVal)
                                    )
                                },
                                valueRange = activeTool.min..activeTool.max,
                                modifier = Modifier.weight(1f).height(28.dp),
                                colors = SliderDefaults.colors(
                                    thumbColor = LuminaTomato,
                                    activeTrackColor = LuminaTomato,
                                    inactiveTrackColor = Color(0x55FFFFFF)
                                )
                            )
                            Text(
                                text = displayText,
                                color = if (abs(currentVal) > 0.01f) LuminaTomato else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(36.dp)
                            )
                            if (abs(currentVal) > 0.01f) {
                                IconButton(
                                    onClick = {
                                        poseHaptics.onSliderTick()
                                        editState = editState.copy(
                                            adjustments = activeTool.updateValue(editState.adjustments, 0f)
                                        )
                                    },
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.RestartAlt,
                                        contentDescription = "Reset ${activeTool.label}",
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(horizontal = 2.dp)
                        ) {
                            items(AdjustmentTool.entries, key = { it.name }) { tool ->
                                val isToolSelected = activeTool == tool
                                val isToolModified = abs(tool.getValue(editState.adjustments)) > 0.01f
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (isToolSelected) LuminaTomato.copy(alpha = 0.22f) else CameraSurfaceGlass
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (isToolSelected) LuminaTomato else Color(0x28FFFFFF),
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .clickable {
                                            poseHaptics.onSliderTick()
                                            activeTool = tool
                                        }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Box {
                                        Icon(
                                            imageVector = toolIcon(tool),
                                            contentDescription = tool.label,
                                            tint = if (isToolSelected) LuminaTomato else Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        if (isToolModified) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(LuminaTomato)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = tool.label,
                                        color = if (isToolSelected) LuminaTomato else Color(0xDDFFFFFF),
                                        fontSize = 10.sp,
                                        fontWeight = if (isToolSelected) FontWeight.Bold else FontWeight.Medium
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

private fun toolIcon(tool: AdjustmentTool): ImageVector = when (tool) {
    AdjustmentTool.AMBIENCE -> Icons.Default.AutoAwesome
    AdjustmentTool.BRIGHTNESS -> Icons.Default.Brightness6
    AdjustmentTool.CONTRAST -> Icons.Default.Contrast
    AdjustmentTool.SATURATION -> Icons.Default.Palette
    AdjustmentTool.CLARITY -> Icons.Default.Deblur
    AdjustmentTool.WARMTH -> Icons.Default.Thermostat
    AdjustmentTool.TINT -> Icons.Default.InvertColors
    AdjustmentTool.HIGHLIGHTS -> Icons.Default.WbSunny
    AdjustmentTool.SHADOWS -> Icons.Default.Flare
    AdjustmentTool.VIGNETTE -> Icons.Default.LensBlur
    AdjustmentTool.FADE -> Icons.Default.FilterVintage
    AdjustmentTool.GRAIN -> Icons.Default.Grain
}
