package com.example.ui.eye

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.components.ShurikenEyeBadge
import com.example.ui.components.ShurikenEyeStyle
import com.example.ui.components.drawShurikenEye
import com.example.ui.theme.ChakraAmber
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SharinganCrimson
import com.example.ui.theme.SlateElevated
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.face.FaceLandmark
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun EyeStudioScreen(
    modifier: Modifier = Modifier,
    viewModel: EyeStudioViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            viewModel.setMode(EyeStudioMode.PHOTO)
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        uri?.let { viewModel.loadUserPhoto(it) }
    }

    // Continuous smooth rotation for spinning Shuriken eyes
    var rotationDegrees by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(state.spinSpeed, state.isEnchantmentBurstActive) {
        var lastTime = System.nanoTime()
        while (true) {
            androidx.compose.runtime.withFrameNanos { now ->
                val dtSeconds = (now - lastTime) / 1_000_000_000f
                lastTime = now
                val burstFactor = if (state.isEnchantmentBurstActive) 5.5f else 1f
                rotationDegrees = (rotationDegrees + dtSeconds * 95f * state.spinSpeed * burstFactor) % 360f
            }
        }
    }

    // Shockwave animation when user taps "تفعيل السحر"
    val burstProgress = remember { Animatable(0f) }
    LaunchedEffect(state.isEnchantmentBurstActive) {
        if (state.isEnchantmentBurstActive) {
            burstProgress.snapTo(0f)
            burstProgress.animateTo(1f, animationSpec = tween(950, easing = LinearEasing))
        }
    }

    LaunchedEffect(state.actionFeedback) {
        state.actionFeedback?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 640.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Header Hero Banner
                EyeStudioHeaderCard()

                // Mode Switcher: Photo Studio vs Live Camera
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ModeSelectorPill(
                        selected = state.mode == EyeStudioMode.PHOTO,
                        icon = Icons.Default.PhotoLibrary,
                        label = "سحر الصورة",
                        testTag = "mode_photo_button",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.setMode(EyeStudioMode.PHOTO) },
                    )
                    ModeSelectorPill(
                        selected = state.mode == EyeStudioMode.CAMERA,
                        icon = Icons.Default.CameraAlt,
                        label = "كاميرا مباشرة",
                        testTag = "mode_camera_button",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            viewModel.setMode(EyeStudioMode.CAMERA)
                            if (!hasCameraPermission) {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                    )
                }

                // Viewport (Photo Enchantment or Live Camera)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                    border = BorderStroke(1.dp, SharinganCrimson.copy(alpha = 0.4f)),
                ) {
                    if (state.mode == EyeStudioMode.CAMERA) {
                        LiveCameraEyeViewport(
                            hasPermission = hasCameraPermission,
                            state = state,
                            rotationDegrees = rotationDegrees,
                            burstProgress = burstProgress.value,
                            onRequestPermission = {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            },
                            onFlipCamera = { viewModel.toggleCameraFacing() },
                            onEyesDetected = { viewModel.updateLiveCameraEyes(it) },
                            onCaptureBitmap = { viewModel.useCapturedCameraBitmap(it) },
                        )
                    } else {
                        PhotoEyeViewport(
                            state = state,
                            rotationDegrees = rotationDegrees,
                            burstProgress = burstProgress.value,
                            onDragEye = { isLeft, norm -> viewModel.updatePhotoEyePosition(isLeft, norm) },
                        )
                    }
                }

                // Status hint + Quick Source Buttons in Photo Mode
                AnimatedVisibility(visible = state.mode == EyeStudioMode.PHOTO) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        state.detectedStatusMessage?.let { hint ->
                            Text(
                                text = hint,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ChakraAmber,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilledTonalButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pick_photo_button"),
                            ) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.select_photo))
                            }

                            Button(
                                onClick = { viewModel.triggerEnchantmentBurst() },
                                colors = ButtonDefaults.buttonColors(containerColor = SharinganCrimson),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("activate_enchantment_button"),
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("تفعيل السحر!")
                            }
                        }

                        // Built-in Anime Portrait Presets
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            SamplePortrait.entries.forEach { sample ->
                                val isSelected = state.selectedSample == sample
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { viewModel.loadSamplePortrait(sample) },
                                    label = { Text(sample.titleAr) },
                                    leadingIcon = {
                                        Image(
                                            painter = painterResource(sample.drawableRes),
                                            contentDescription = sample.titleAr,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape),
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SharinganCrimson.copy(alpha = 0.25f),
                                        selectedLabelColor = Color.White,
                                    ),
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }

                // Eye Styles Carousel
                Text(
                    text = "اختر شكل عين الشوريكان",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp),
                ) {
                    items(ShurikenEyeStyle.entries, key = { it.id }) { eyeStyle ->
                        val selected = state.selectedStyle == eyeStyle
                        Card(
                            onClick = { viewModel.selectStyle(eyeStyle) },
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected) SharinganCrimson.copy(alpha = 0.18f) else SlateElevated,
                            ),
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) eyeStyle.primaryColor else MaterialTheme.colorScheme.outline,
                            ),
                            modifier = Modifier
                                .width(136.dp)
                                .testTag("eye_style_${eyeStyle.id}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                ShurikenEyeBadge(
                                    style = eyeStyle,
                                    rotationDegrees = rotationDegrees,
                                    modifier = Modifier.size(56.dp),
                                )
                                Text(
                                    text = eyeStyle.titleAr,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                )
                                Text(
                                    text = eyeStyle.subtitleAr,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                )
                            }
                        }
                    }
                }

                // Fine-Tuning Controls Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "تخصيص السحر والدوران",
                            style = MaterialTheme.typography.titleMedium,
                            color = ChakraAmber,
                        )

                        // Active Eyes selector
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ActiveEyesOption.entries.forEach { opt ->
                                FilterChip(
                                    selected = state.activeEyes == opt,
                                    onClick = { viewModel.setActiveEyes(opt) },
                                    label = { Text(opt.labelAr, style = MaterialTheme.typography.labelMedium) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                        LabeledSlider(
                            label = "حجم الشوريكان",
                            value = state.eyeSizeMultiplier,
                            valueRange = 0.5f..2.2f,
                            onValueChange = { viewModel.setEyeSizeMultiplier(it) },
                        )

                        LabeledSlider(
                            label = "سرعة الدوران",
                            value = state.spinSpeed,
                            valueRange = 0f..3.0f,
                            onValueChange = { viewModel.setSpinSpeed(it) },
                        )

                        LabeledSlider(
                            label = "الشفافية والدمج",
                            value = state.opacity,
                            valueRange = 0.35f..1.0f,
                            onValueChange = { viewModel.setOpacity(it) },
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Default.FlashOn, contentDescription = null, tint = SharinganCrimson)
                                Text("هالة التوهج القرمزية", style = MaterialTheme.typography.bodyLarge)
                            }
                            Switch(
                                checked = state.glowEnabled,
                                onCheckedChange = { viewModel.toggleGlow() },
                                modifier = Modifier.testTag("glow_toggle_switch"),
                            )
                        }

                        if (state.mode == EyeStudioMode.PHOTO && state.sourceBitmap != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                OutlinedButton(
                                    onClick = { viewModel.saveEnchantedPhoto(rotationDegrees) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("save_enchanted_button"),
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(stringResource(R.string.save_enchanted_photo))
                                }

                                Button(
                                    onClick = {
                                        viewModel.buildShareIntent(rotationDegrees)?.let { shareIntent ->
                                            context.startActivity(
                                                Intent.createChooser(shareIntent, "مشاركة عين الشوريكان")
                                            )
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ChakraAmber, contentColor = Color.Black),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("share_enchanted_button"),
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(stringResource(R.string.share_enchanted_photo))
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(12.dp),
        )
    }
}

@Composable
private fun EyeStudioHeaderCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(112.dp)
            .clip(MaterialTheme.shapes.large)
            .border(1.dp, SharinganCrimson.copy(alpha = 0.45f), MaterialTheme.shapes.large),
    ) {
        Image(
            painter = painterResource(R.drawable.img_hero_shinobi),
            contentDescription = "شعار أكاديمية الشينوبي",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            ObsidianNight.copy(alpha = 0.90f),
                            ObsidianNight.copy(alpha = 0.45f),
                            ObsidianNight.copy(alpha = 0.85f),
                        )
                    )
                ),
        )
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "سحر عين الشوريكان",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                )
                Text(
                    text = "حوّل عينيك إلى شوريكان دوّارة أو شارينغان متوهجة بالكاميرا أو الصورة",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFDCE1EC),
                )
            }
            Icon(
                imageVector = Icons.Default.Visibility,
                contentDescription = null,
                tint = SharinganCrimson,
                modifier = Modifier.size(34.dp),
            )
        }
    }
}

@Composable
private fun ModeSelectorPill(
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = if (selected) SharinganCrimson else SlateElevated,
        border = BorderStroke(1.dp, if (selected) SharinganCrimson else MaterialTheme.colorScheme.outline),
        modifier = modifier
            .height(48.dp)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = Color.White)
        }
    }
}

@Composable
private fun PhotoEyeViewport(
    state: EyeStudioUiState,
    rotationDegrees: Float,
    burstProgress: Float,
    onDragEye: (isLeft: Boolean, Offset) -> Unit,
) {
    val bitmap = state.sourceBitmap
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(
                if (bitmap != null && bitmap.height > 0) {
                    (bitmap.width.toFloat() / bitmap.height.toFloat()).coerceIn(0.75f, 1.35f)
                } else {
                    1f
                }
            )
            .background(ObsidianNight),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap == null) {
            CircularProgressIndicator(color = SharinganCrimson)
        } else {
            val imageBitmap = remember(bitmap) { bitmap.asImageBitmap() }
            var draggingLeft by remember { mutableStateOf<Boolean?>(null) }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(bitmap, state.leftEyeNorm, state.rightEyeNorm) {
                        detectDragGestures(
                            onDragStart = { startOffset ->
                                val w = size.width.toFloat().coerceAtLeast(1f)
                                val h = size.height.toFloat().coerceAtLeast(1f)
                                val leftPx = Offset(state.leftEyeNorm.x * w, state.leftEyeNorm.y * h)
                                val rightPx = Offset(state.rightEyeNorm.x * w, state.rightEyeNorm.y * h)
                                draggingLeft =
                                    hypot(startOffset.x - leftPx.x, startOffset.y - leftPx.y) <=
                                        hypot(startOffset.x - rightPx.x, startOffset.y - rightPx.y)
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                val w = size.width.toFloat().coerceAtLeast(1f)
                                val h = size.height.toFloat().coerceAtLeast(1f)
                                val norm = Offset(change.position.x / w, change.position.y / h)
                                draggingLeft?.let { isLeft -> onDragEye(isLeft, norm) }
                            },
                            onDragEnd = { draggingLeft = null },
                        )
                    },
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Maintain aspect-fit image placement inside canvas
                    val imgW = imageBitmap.width.toFloat()
                    val imgH = imageBitmap.height.toFloat()
                    val scale = minOf(size.width / imgW, size.height / imgH)
                    val drawW = imgW * scale
                    val drawH = imgH * scale
                    val leftOffset = (size.width - drawW) / 2f
                    val topOffset = (size.height - drawH) / 2f

                    drawImage(
                        image = imageBitmap,
                        dstOffset = IntOffset(leftOffset.roundToInt(), topOffset.roundToInt()),
                        dstSize = IntSize(drawW.roundToInt(), drawH.roundToInt()),
                    )

                    val eyeRadius = minOf(drawW, drawH) * state.baseEyeRadiusRatio * state.eyeSizeMultiplier

                    val leftCenter = Offset(
                        leftOffset + state.leftEyeNorm.x * drawW,
                        topOffset + state.leftEyeNorm.y * drawH,
                    )
                    val rightCenter = Offset(
                        leftOffset + state.rightEyeNorm.x * drawW,
                        topOffset + state.rightEyeNorm.y * drawH,
                    )

                    if (state.activeEyes != ActiveEyesOption.RIGHT_ONLY) {
                        drawShurikenEye(
                            center = leftCenter,
                            radius = eyeRadius,
                            style = state.selectedStyle,
                            rotationDegrees = rotationDegrees,
                            opacity = state.opacity,
                            glowEnabled = state.glowEnabled,
                        )
                    }
                    if (state.activeEyes != ActiveEyesOption.LEFT_ONLY) {
                        drawShurikenEye(
                            center = rightCenter,
                            radius = eyeRadius,
                            style = state.selectedStyle,
                            rotationDegrees = -rotationDegrees,
                            opacity = state.opacity,
                            glowEnabled = state.glowEnabled,
                        )
                    }

                    // Enchantment burst shockwaves
                    if (state.isEnchantmentBurstActive) {
                        val ringRadius = eyeRadius * (1.2f + burstProgress * 5.2f)
                        val ringAlpha = (1f - burstProgress).coerceIn(0f, 1f)
                        listOfNotNull(
                            leftCenter.takeIf { state.activeEyes != ActiveEyesOption.RIGHT_ONLY },
                            rightCenter.takeIf { state.activeEyes != ActiveEyesOption.LEFT_ONLY },
                        ).forEach { eyeCenter ->
                            drawCircle(
                                color = state.selectedStyle.primaryColor.copy(alpha = ringAlpha * 0.85f),
                                radius = ringRadius,
                                center = eyeCenter,
                                style = Stroke(width = 6f * ringAlpha + 1f),
                            )
                        }
                    }
                }
            }
        }

        if (state.isProcessingImage) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianNight.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = SharinganCrimson)
            }
        }
    }
}

@Composable
private fun LiveCameraEyeViewport(
    hasPermission: Boolean,
    state: EyeStudioUiState,
    rotationDegrees: Float,
    burstProgress: Float,
    onRequestPermission: () -> Unit,
    onFlipCamera: () -> Unit,
    onEyesDetected: (LiveEyePoint?) -> Unit,
    onCaptureBitmap: (android.graphics.Bitmap) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    if (!hasPermission) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = Icons.Default.CameraAlt,
                contentDescription = null,
                tint = SharinganCrimson,
                modifier = Modifier.size(48.dp),
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.camera_permission_title),
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.camera_permission_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onRequestPermission,
                colors = ButtonDefaults.buttonColors(containerColor = SharinganCrimson),
                modifier = Modifier.testTag("grant_camera_button"),
            ) {
                Text(stringResource(R.string.grant_camera_permission))
            }
        }
        return
    }

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    val faceDetector = remember {
        val options = FaceDetectorOptions.Builder()
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .build()
        FaceDetection.getClient(options)
    }

    val cameraController = remember {
        LifecycleCameraController(context).apply {
            cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
        }
    }

    LaunchedEffect(state.isFrontCamera) {
        cameraController.cameraSelector = if (state.isFrontCamera) {
            CameraSelector.DEFAULT_FRONT_CAMERA
        } else {
            CameraSelector.DEFAULT_BACK_CAMERA
        }
    }

    DisposableEffect(lifecycleOwner) {
        val executor = ContextCompat.getMainExecutor(context)
        cameraController.setImageAnalysisAnalyzer(
            executor,
            MlKitAnalyzer(
                listOf(faceDetector),
                CameraController.COORDINATE_SYSTEM_VIEW_REFERENCED,
                executor,
            ) { result ->
                val faces = result.getValue(faceDetector)
                val face = faces?.firstOrNull()
                if (face != null) {
                    val lEye = face.getLandmark(FaceLandmark.LEFT_EYE)?.position
                    val rEye = face.getLandmark(FaceLandmark.RIGHT_EYE)?.position
                    val radius = (face.boundingBox.width() * 0.085f).coerceIn(14f, 80f)
                    onEyesDetected(
                        LiveEyePoint(
                            leftEye = lEye?.let { Offset(it.x, it.y) },
                            rightEye = rEye?.let { Offset(it.x, it.y) },
                            radiusPx = radius,
                        )
                    )
                } else {
                    onEyesDetected(null)
                }
            },
        )
        cameraController.bindToLifecycle(lifecycleOwner)
        previewView.controller = cameraController
        onDispose {
            cameraController.unbind()
            faceDetector.close()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(380.dp)
            .background(ObsidianNight),
    ) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize(),
        )

        // Real-time animated Shuriken eyes overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            val eyes = state.liveCameraEyes
            if (eyes != null) {
                val radius = eyes.radiusPx * state.eyeSizeMultiplier
                if (state.activeEyes != ActiveEyesOption.RIGHT_ONLY && eyes.leftEye != null) {
                    drawShurikenEye(
                        center = eyes.leftEye,
                        radius = radius,
                        style = state.selectedStyle,
                        rotationDegrees = rotationDegrees,
                        opacity = state.opacity,
                        glowEnabled = state.glowEnabled,
                    )
                }
                if (state.activeEyes != ActiveEyesOption.LEFT_ONLY && eyes.rightEye != null) {
                    drawShurikenEye(
                        center = eyes.rightEye,
                        radius = radius,
                        style = state.selectedStyle,
                        rotationDegrees = -rotationDegrees,
                        opacity = state.opacity,
                        glowEnabled = state.glowEnabled,
                    )
                }
            }
            if (state.isEnchantmentBurstActive && eyes != null) {
                val r = eyes.radiusPx * (1.2f + burstProgress * 5f)
                val a = (1f - burstProgress).coerceIn(0f, 1f)
                listOfNotNull(eyes.leftEye, eyes.rightEye).forEach { pos ->
                    drawCircle(
                        color = state.selectedStyle.primaryColor.copy(alpha = a),
                        radius = r,
                        center = pos,
                        style = Stroke(width = 5f),
                    )
                }
            }
        }

        // Top-right camera switch & status pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = ObsidianNight.copy(alpha = 0.72f),
                shape = RoundedCornerShape(20.dp),
            ) {
                Text(
                    text = if (state.liveCameraEyes != null) "تم رصد عينيك!" else "وجّه الكاميرا نحو وجهك",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (state.liveCameraEyes != null) ChakraAmber else Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }

            IconButton(
                onClick = onFlipCamera,
                modifier = Modifier
                    .background(ObsidianNight.copy(alpha = 0.72f), CircleShape)
                    .testTag("flip_camera_button"),
            ) {
                Icon(Icons.Default.Cameraswitch, contentDescription = "تبديل الكاميرا", tint = Color.White)
            }
        }

        // Capture button at bottom center
        Button(
            onClick = {
                previewView.bitmap?.let { captured ->
                    onCaptureBitmap(captured)
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = SharinganCrimson),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(14.dp)
                .testTag("capture_camera_button"),
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("التقاط وسحر الصورة")
        }
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium, color = Color.White)
            Text(
                text = "${(value * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = ChakraAmber,
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = SharinganCrimson,
                activeTrackColor = SharinganCrimson,
                inactiveTrackColor = SlateElevated,
            ),
        )
    }
}
