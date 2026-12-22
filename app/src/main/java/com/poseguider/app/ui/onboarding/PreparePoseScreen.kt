package com.poseguider.app.ui.onboarding

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import android.os.SystemClock
import java.io.File
import java.io.FileOutputStream
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poseguider.app.R
import com.poseguider.app.domain.model.LandmarkPoint
import com.poseguider.app.domain.model.PoseGuide
import com.poseguider.app.ml.MaskBrushEditor
import com.poseguider.app.ml.PoseLandmarkerHelper
import com.poseguider.app.ui.camera.rotateBitmapByExif
import com.poseguider.app.ui.theme.GoldSparkleIcon
import com.poseguider.app.ui.theme.LuminaFabShadow
import com.poseguider.app.ui.theme.LuminaGlassBorder
import com.poseguider.app.ui.theme.LuminaGlassCard
import com.poseguider.app.ui.theme.LuminaGlassShadow
import com.poseguider.app.ui.theme.LuminaNavy
import com.poseguider.app.ui.theme.LuminaNavyMuted
import com.poseguider.app.ui.theme.LuminaOutlineVariant
import com.poseguider.app.ui.theme.LuminaSurfaceDim
import com.poseguider.app.ui.theme.LuminaSurfaceLow
import com.poseguider.app.ui.theme.LuminaTomato
import com.poseguider.app.ui.theme.LuminaTypography
import com.poseguider.app.ui.theme.LuminaWaveBackground
import com.poseguider.app.ui.theme.NeonGreenLock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class MaskEditTool { NONE, BRUSH, REMOVE }

@Composable
fun PreparePoseScreen(
    referenceImagePath: String?,
    onNavigateBack: () -> Unit,
    onConfirmPose: (PoseGuide) -> Unit,
    onRefineSubject: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val helper = remember { PoseLandmarkerHelper(context) }
    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose { helper.clear() }
    }

    var isOutlineOn by remember { mutableStateOf(true) }
    var isRefining by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var loadedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var extractedOutlineBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var extractedLandmarks by remember { mutableStateOf<List<LandmarkPoint>>(emptyList()) }
    var cachedMask by remember { mutableStateOf<FloatArray?>(null) }
    var maskW by remember { mutableIntStateOf(0) }
    var maskH by remember { mutableIntStateOf(0) }
    var refineStyle by remember { mutableStateOf(PoseLandmarkerHelper.OutlineStyle.BODY_MASK) }
    var refineThreshold by remember { mutableFloatStateOf(0.45f) }
    var refineThickness by remember { mutableIntStateOf(4) }
    var isExtracting by remember { mutableStateOf(true) }

    var activeEditTool by remember { mutableStateOf(MaskEditTool.NONE) }
    var brushRadiusNorm by remember { mutableFloatStateOf(0.06f) }
    var workingMask by remember { mutableStateOf<FloatArray?>(null) }
    var editMaskW by remember { mutableIntStateOf(0) }
    var editMaskH by remember { mutableIntStateOf(0) }
    var isMaskManuallyEdited by remember { mutableStateOf(false) }
    var maskEditVersion by remember { mutableIntStateOf(0) }
    var activeBrushTouch by remember { mutableStateOf<Offset?>(null) }
    var previewBoxSize by remember { mutableStateOf(IntSize.Zero) }
    var exclusionOverlayBitmap by remember { mutableStateOf<Bitmap?>(null) }

    fun rebuildExclusionOverlay(mask: FloatArray?, w: Int, h: Int) {
        if (mask == null || w <= 0 || h <= 0) {
            exclusionOverlayBitmap = null
            return
        }
        val pixels = IntArray(w * h)
        for (i in pixels.indices) {
            pixels[i] = if (mask[i] < 0.45f) 0x780A0E17.toInt() else 0x00000000
        }
        exclusionOverlayBitmap = Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
    }

    LaunchedEffect(referenceImagePath) {
        if (referenceImagePath != null) {
            withContext(Dispatchers.IO) {
                try {
                    val uri = Uri.parse(referenceImagePath)
                    val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        val source = ImageDecoder.createSource(context.contentResolver, uri)
                        ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                            decoder.isMutableRequired = true
                            val maxSide = maxOf(info.size.width, info.size.height)
                            if (maxSide > 960) {
                                val scale = 960f / maxSide
                                decoder.setTargetSize(
                                    (info.size.width * scale).toInt().coerceAtLeast(1),
                                    (info.size.height * scale).toInt().coerceAtLeast(1)
                                )
                            }
                        }
                    } else {
                        val orientation = context.contentResolver.openInputStream(uri)?.use { stream ->
                            ExifInterface(stream).getAttributeInt(
                                ExifInterface.TAG_ORIENTATION,
                                ExifInterface.ORIENTATION_NORMAL
                            )
                        } ?: ExifInterface.ORIENTATION_NORMAL
                        @Suppress("DEPRECATION")
                        val rawBmp = MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                        val oriented = rotateBitmapByExif(rawBmp, orientation)
                        val maxSide = maxOf(oriented.width, oriented.height)
                        if (maxSide > 960) {
                            val scale = 960f / maxSide
                            Bitmap.createScaledBitmap(
                                oriented,
                                (oriented.width * scale).toInt().coerceAtLeast(1),
                                (oriented.height * scale).toInt().coerceAtLeast(1),
                                true
                            )
                        } else {
                            oriented
                        }
                    }

                    val result = helper.detectImageWithOutline(bitmap)
                    val extraction = result.getOrNull()
                    withContext(Dispatchers.Main) {
                        loadedBitmap = bitmap
                        extractedLandmarks = extraction?.landmarks ?: emptyList()
                        cachedMask = extraction?.maskData
                        maskW = extraction?.maskWidth ?: 0
                        maskH = extraction?.maskHeight ?: 0

                        val editScale = minOf(256f / maxOf(bitmap.width, bitmap.height).toFloat(), 1f)
                        val ew = (bitmap.width * editScale).toInt().coerceAtLeast(32)
                        val eh = (bitmap.height * editScale).toInt().coerceAtLeast(32)
                        val editable = MaskBrushEditor.createEditableMask(
                            sourceMask = extraction?.maskData,
                            srcW = extraction?.maskWidth ?: 0,
                            srcH = extraction?.maskHeight ?: 0,
                            targetW = ew,
                            targetH = eh
                        )
                        editMaskW = ew
                        editMaskH = eh
                        workingMask = editable
                        isMaskManuallyEdited = false
                        rebuildExclusionOverlay(editable, ew, eh)

                        refineStyle = if (extraction?.maskData != null) {
                            PoseLandmarkerHelper.OutlineStyle.BODY_MASK
                        } else {
                            PoseLandmarkerHelper.OutlineStyle.EDGE_SKETCH
                        }
                        extractedOutlineBitmap = extraction?.outlineBitmap
                        isExtracting = false
                    }
                } catch (_: Exception) {
                    withContext(Dispatchers.Main) {
                        isExtracting = false
                    }
                }
            }
        }
    }

    // Regenerate outline live when user tweaks Refine Subject controls or edits mask with Brush/Remove
    LaunchedEffect(refineStyle, refineThreshold, refineThickness, loadedBitmap, maskEditVersion) {
        val src = loadedBitmap ?: return@LaunchedEffect
        if (isExtracting) return@LaunchedEffect
        val maskForOutline = if (isMaskManuallyEdited) workingMask else cachedMask
        val mwForOutline = if (isMaskManuallyEdited) editMaskW else maskW
        val mhForOutline = if (isMaskManuallyEdited) editMaskH else maskH
        val editedFlag = isMaskManuallyEdited
        val updated = withContext(Dispatchers.Default) {
            helper.generateRefinedOutline(
                sourceBitmap = src,
                maskData = maskForOutline,
                mw = mwForOutline,
                mh = mhForOutline,
                style = refineStyle,
                threshold = refineThreshold,
                thickness = refineThickness,
                isUserEditedMask = editedFlag
            )
        }
        extractedOutlineBitmap = updated
    }

    LuminaWaveBackground(
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar: Back Button + Title + Outline On/Off Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier
                        .size(44.dp)
                        .shadow(6.dp, CircleShape, spotColor = LuminaGlassShadow)
                        .clip(CircleShape)
                        .background(Color(0xD9FFFFFF))
                        .border(1.dp, LuminaGlassBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = LuminaNavy
                    )
                }

                Text(
                    text = stringResource(R.string.prepare_pose_title),
                    color = LuminaNavy,
                    style = LuminaTypography.titleLarge
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.prepare_outline_toggle),
                        color = LuminaNavy,
                        style = LuminaTypography.labelMedium,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                    Switch(
                        checked = isOutlineOn,
                        onCheckedChange = { isOutlineOn = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = LuminaTomato,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = LuminaSurfaceDim,
                            uncheckedBorderColor = Color.Transparent
                        )
                    )
                }
            }

            // Glass Preview Surface with Extracted White Sticker Outline
            LuminaGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 14.dp),
                cornerRadius = 32.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF192236))
                        .onSizeChanged { previewBoxSize = it }
                        .pointerInput(
                            isRefining,
                            activeEditTool,
                            brushRadiusNorm,
                            previewBoxSize,
                            loadedBitmap
                        ) {
                            val src = loadedBitmap ?: return@pointerInput
                            if (!isRefining || activeEditTool == MaskEditTool.NONE) return@pointerInput
                            val mask = workingMask ?: return@pointerInput
                            val mw = editMaskW
                            val mh = editMaskH
                            if (mw <= 0 || mh <= 0) return@pointerInput

                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val fitRect = MaskBrushEditor.computeFitRect(
                                    containerWidth = previewBoxSize.width.toFloat(),
                                    containerHeight = previewBoxSize.height.toFloat(),
                                    imageWidth = src.width,
                                    imageHeight = src.height
                                )
                                var prevNorm = MaskBrushEditor.containerToImageNorm(
                                    down.position.x,
                                    down.position.y,
                                    fitRect
                                )
                                val isBrush = activeEditTool == MaskEditTool.BRUSH
                                activeBrushTouch = down.position
                                var lastOutlineRefresh = SystemClock.uptimeMillis()

                                if (prevNorm != null) {
                                    MaskBrushEditor.paintStrokeSegment(
                                        mask = mask,
                                        maskW = mw,
                                        maskH = mh,
                                        startNorm = prevNorm,
                                        endNorm = prevNorm,
                                        radiusNorm = brushRadiusNorm,
                                        isBrush = isBrush
                                    )
                                    isMaskManuallyEdited = true
                                    rebuildExclusionOverlay(mask, mw, mh)
                                }

                                while (true) {
                                    val event = awaitPointerEvent()
                                    val activeChange = event.changes.firstOrNull { it.pressed } ?: break
                                    activeChange.consume()
                                    activeBrushTouch = activeChange.position

                                    val currNorm = MaskBrushEditor.containerToImageNorm(
                                        activeChange.position.x,
                                        activeChange.position.y,
                                        fitRect
                                    )
                                    if (currNorm != null) {
                                        val start = prevNorm ?: currNorm
                                        MaskBrushEditor.paintStrokeSegment(
                                            mask = mask,
                                            maskW = mw,
                                            maskH = mh,
                                            startNorm = start,
                                            endNorm = currNorm,
                                            radiusNorm = brushRadiusNorm,
                                            isBrush = isBrush
                                        )
                                        prevNorm = currNorm
                                        isMaskManuallyEdited = true
                                        rebuildExclusionOverlay(mask, mw, mh)

                                        val nowMs = SystemClock.uptimeMillis()
                                        if (nowMs - lastOutlineRefresh > 120L) {
                                            lastOutlineRefresh = nowMs
                                            maskEditVersion++
                                        }
                                    }
                                }

                                activeBrushTouch = null
                                maskEditVersion++
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (isExtracting) {
                        CircularProgressIndicator(color = LuminaTomato)
                    } else if (loadedBitmap != null) {
                        Image(
                            bitmap = loadedBitmap!!.asImageBitmap(),
                            contentDescription = "Reference",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Dim excluded areas while user is actively using Brush or Remove
                        if (isRefining && activeEditTool != MaskEditTool.NONE && exclusionOverlayBitmap != null) {
                            Image(
                                bitmap = exclusionOverlayBitmap!!.asImageBitmap(),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // Extracted Subject White Sticker Outline
                        if (isOutlineOn && extractedOutlineBitmap != null) {
                            Image(
                                bitmap = extractedOutlineBitmap!!.asImageBitmap(),
                                contentDescription = "Extracted Subject Outline",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // Live Brush / Remove Cursor Ring under finger
                        if (isRefining && activeEditTool != MaskEditTool.NONE && activeBrushTouch != null) {
                            val src = loadedBitmap!!
                            val touch = activeBrushTouch!!
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val fitRect = MaskBrushEditor.computeFitRect(
                                    containerWidth = size.width,
                                    containerHeight = size.height,
                                    imageWidth = src.width,
                                    imageHeight = src.height
                                )
                                val cursorRadiusPx = brushRadiusNorm * minOf(fitRect.width, fitRect.height)
                                val ringColor = if (activeEditTool == MaskEditTool.BRUSH) {
                                    NeonGreenLock
                                } else {
                                    LuminaTomato
                                }
                                drawCircle(
                                    color = ringColor.copy(alpha = 0.22f),
                                    radius = cursorRadiusPx,
                                    center = touch
                                )
                                drawCircle(
                                    color = ringColor,
                                    radius = cursorRadiusPx,
                                    center = touch,
                                    style = Stroke(width = 3f)
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "Could not decode photo",
                            color = Color.White,
                            style = LuminaTypography.bodyMedium
                        )
                    }
                }
            }

            // Guidance, Refine Subject Controls & Action Buttons
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (isRefining) {
                    LuminaGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 24.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Manual Mask Selection Tools: Brush & Remove
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val brushSelected = activeEditTool == MaskEditTool.BRUSH
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(CircleShape)
                                        .background(if (brushSelected) LuminaTomato else LuminaSurfaceLow)
                                        .border(
                                            width = 1.dp,
                                            color = if (brushSelected) LuminaTomato else LuminaGlassBorder,
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            activeEditTool = if (brushSelected) MaskEditTool.NONE else MaskEditTool.BRUSH
                                        }
                                        .padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Brush,
                                        contentDescription = "Brush",
                                        tint = if (brushSelected) Color.White else LuminaNavy,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Brush",
                                        color = if (brushSelected) Color.White else LuminaNavy,
                                        style = LuminaTypography.labelMedium,
                                        fontSize = 12.sp
                                    )
                                }

                                val removeSelected = activeEditTool == MaskEditTool.REMOVE
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(CircleShape)
                                        .background(if (removeSelected) LuminaTomato else LuminaSurfaceLow)
                                        .border(
                                            width = 1.dp,
                                            color = if (removeSelected) LuminaTomato else LuminaGlassBorder,
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            activeEditTool = if (removeSelected) MaskEditTool.NONE else MaskEditTool.REMOVE
                                        }
                                        .padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CleaningServices,
                                        contentDescription = "Remove",
                                        tint = if (removeSelected) Color.White else LuminaNavy,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Remove",
                                        color = if (removeSelected) Color.White else LuminaNavy,
                                        style = LuminaTypography.labelMedium,
                                        fontSize = 12.sp
                                    )
                                }

                                if (isMaskManuallyEdited) {
                                    IconButton(
                                        onClick = {
                                            val ew = editMaskW
                                            val eh = editMaskH
                                            if (ew > 0 && eh > 0) {
                                                val restored = MaskBrushEditor.createEditableMask(
                                                    sourceMask = cachedMask,
                                                    srcW = maskW,
                                                    srcH = maskH,
                                                    targetW = ew,
                                                    targetH = eh
                                                )
                                                workingMask = restored
                                                isMaskManuallyEdited = false
                                                rebuildExclusionOverlay(restored, ew, eh)
                                                maskEditVersion++
                                            }
                                        },
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(LuminaSurfaceLow)
                                            .border(1.dp, LuminaGlassBorder, CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.RestartAlt,
                                            contentDescription = "Reset Mask",
                                            tint = LuminaNavy,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                            }

                            if (activeEditTool != MaskEditTool.NONE) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Size",
                                        color = LuminaNavy,
                                        style = LuminaTypography.labelMedium
                                    )
                                    Slider(
                                        value = brushRadiusNorm,
                                        onValueChange = { brushRadiusNorm = it },
                                        valueRange = 0.025f..0.16f,
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 8.dp)
                                            .height(28.dp),
                                        colors = SliderDefaults.colors(
                                            thumbColor = LuminaTomato,
                                            activeTrackColor = LuminaTomato,
                                            inactiveTrackColor = LuminaOutlineVariant
                                        )
                                    )
                                }
                                Text(
                                    text = if (activeEditTool == MaskEditTool.BRUSH) {
                                        "Drag on the photo to keep areas for the outline"
                                    } else {
                                        "Drag on the photo to remove unwanted outline areas"
                                    },
                                    color = LuminaNavyMuted,
                                    style = LuminaTypography.bodySmall,
                                    fontSize = 11.sp
                                )
                            }

                            // Style selector chips
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val options = buildList {
                                    if (cachedMask != null) {
                                        add(PoseLandmarkerHelper.OutlineStyle.BODY_MASK to "Body")
                                        add(PoseLandmarkerHelper.OutlineStyle.COMBINED to "Body + Detail")
                                    }
                                    add(PoseLandmarkerHelper.OutlineStyle.EDGE_SKETCH to "Full Sketch")
                                }
                                options.forEach { (styleOpt, label) ->
                                    val selected = refineStyle == styleOpt
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(CircleShape)
                                            .background(if (selected) LuminaNavy else LuminaSurfaceLow)
                                            .border(
                                                width = 1.dp,
                                                color = if (selected) LuminaNavy else LuminaGlassBorder,
                                                shape = CircleShape
                                            )
                                            .clickable { refineStyle = styleOpt }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            color = if (selected) Color.White else LuminaNavy,
                                            style = LuminaTypography.labelMedium,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }

                            // Sensitivity / Detail Slider
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Detail",
                                    color = LuminaNavy,
                                    style = LuminaTypography.labelMedium
                                )
                                Slider(
                                    value = refineThreshold,
                                    onValueChange = { refineThreshold = it },
                                    valueRange = 0.15f..0.75f,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 8.dp)
                                        .height(28.dp),
                                    colors = SliderDefaults.colors(
                                        thumbColor = LuminaTomato,
                                        activeTrackColor = LuminaTomato,
                                        inactiveTrackColor = LuminaOutlineVariant
                                    )
                                )
                            }

                            // Thickness Slider (shown when body mask is active)
                            if (refineStyle != PoseLandmarkerHelper.OutlineStyle.EDGE_SKETCH && cachedMask != null) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Stroke",
                                        color = LuminaNavy,
                                        style = LuminaTypography.labelMedium
                                    )
                                    Slider(
                                        value = refineThickness.toFloat(),
                                        onValueChange = { refineThickness = it.toInt() },
                                        valueRange = 2f..8f,
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 8.dp)
                                            .height(28.dp),
                                        colors = SliderDefaults.colors(
                                            thumbColor = LuminaTomato,
                                            activeTrackColor = LuminaTomato,
                                            inactiveTrackColor = LuminaOutlineVariant
                                        )
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                } else {
                    LuminaGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 22.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                GoldSparkleIcon(size = 15.dp)
                                Text(
                                    text = if (cachedMask != null) {
                                        stringResource(R.string.prepare_subject_found)
                                    } else {
                                        "Contour outline extracted!"
                                    },
                                    color = LuminaNavy,
                                    style = LuminaTypography.titleMedium
                                )
                                GoldSparkleIcon(size = 15.dp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.prepare_subject_hint),
                                color = LuminaNavyMuted,
                                style = LuminaTypography.bodySmall
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Bottom Buttons: "Fine-Tune" & "Use This Guide"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            isRefining = !isRefining
                            if (!isRefining) {
                                activeEditTool = MaskEditTool.NONE
                            }
                            onRefineSubject()
                        },
                        shape = RoundedCornerShape(26.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isRefining) LuminaTomato.copy(alpha = 0.12f) else Color(0xCCFFFFFF),
                            contentColor = if (isRefining) LuminaTomato else LuminaNavy
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            width = 1.25.dp,
                            color = if (isRefining) LuminaTomato else LuminaNavy.copy(alpha = 0.35f)
                        )
                    ) {
                        Text(
                            text = if (isRefining) "Done Refining" else stringResource(R.string.btn_refine_subject),
                            style = LuminaTypography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        enabled = !isExtracting && !isSaving && loadedBitmap != null,
                        onClick = {
                            val srcBmp = loadedBitmap ?: return@Button
                            isSaving = true
                            coroutineScope.launch {
                                val (savedOutlinePath, savedCutoutPath) = withContext(Dispatchers.IO) {
                                    val now = System.currentTimeMillis()
                                    var outlinePath = ""
                                    var cutoutPath: String? = null

                                    extractedOutlineBitmap?.let { outlineBmp ->
                                        try {
                                            val dir = File(context.filesDir, "custom_outlines")
                                            if (!dir.exists()) dir.mkdirs()
                                            val outFile = File(dir, "outline_$now.png")
                                            FileOutputStream(outFile).use { fos ->
                                                outlineBmp.compress(Bitmap.CompressFormat.PNG, 100, fos)
                                            }
                                            outlinePath = outFile.absolutePath
                                        } catch (_: Exception) {}
                                    }

                                    try {
                                        val maskForCutout = if (isMaskManuallyEdited) workingMask else cachedMask
                                        val mwForCutout = if (isMaskManuallyEdited) editMaskW else maskW
                                        val mhForCutout = if (isMaskManuallyEdited) editMaskH else maskH
                                        val cutoutBmp = helper.generateSubjectPortraitCutout(
                                            sourceBitmap = srcBmp,
                                            maskData = maskForCutout,
                                            mw = mwForCutout,
                                            mh = mhForCutout,
                                            isUserEditedMask = isMaskManuallyEdited
                                        )
                                        val cutoutDir = File(context.filesDir, "custom_cutouts")
                                        if (!cutoutDir.exists()) cutoutDir.mkdirs()
                                        val cutoutFile = File(cutoutDir, "cutout_$now.png")
                                        FileOutputStream(cutoutFile).use { fos ->
                                            cutoutBmp.compress(Bitmap.CompressFormat.PNG, 100, fos)
                                        }
                                        cutoutBmp.recycle()
                                        cutoutPath = cutoutFile.absolutePath
                                    } catch (_: Exception) {
                                        cutoutPath = referenceImagePath
                                    }

                                    outlinePath to cutoutPath
                                }

                                val customGuide = PoseGuide(
                                    id = "custom_${System.currentTimeMillis()}",
                                    title = "Custom Reference",
                                    category = "custom",
                                    framingHint = "✨ match your custom pose outline",
                                    landmarks = extractedLandmarks,
                                    vectorSvgPath = savedOutlinePath,
                                    referenceImagePath = savedCutoutPath,
                                    isCustom = true
                                )
                                isSaving = false
                                onConfirmPose(customGuide)
                            }
                        },
                        shape = RoundedCornerShape(26.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .shadow(10.dp, RoundedCornerShape(26.dp), spotColor = LuminaFabShadow),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LuminaTomato,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.btn_skip_looks_good),
                            style = LuminaTypography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
