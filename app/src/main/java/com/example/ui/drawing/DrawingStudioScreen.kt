package com.example.ui.drawing

import android.content.Intent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.CharacterTutorial
import com.example.model.DrawingCatalog
import com.example.model.GuideShape
import com.example.ui.theme.ChakraAmber
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.LeafEmerald
import com.example.ui.theme.LightningCyan
import com.example.ui.theme.ParchmentPaper
import com.example.ui.theme.SharinganCrimson
import com.example.ui.theme.SlateElevated

private val InkPalette = listOf(
    Color(0xFF141824), // Sumi Ink Black
    SharinganCrimson,
    ChakraAmber,
    LightningCyan,
    Color(0xFF16A34A),
    Color(0xFF7C3AED),
)

@Composable
fun DrawingStudioScreen(
    modifier: Modifier = Modifier,
    viewModel: DrawingViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val stepRevealProgress = remember { Animatable(1f) }
    LaunchedEffect(state.demoAnimationTrigger) {
        stepRevealProgress.snapTo(0f)
        stepRevealProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        )
    }

    LaunchedEffect(state.actionFeedback) {
        state.actionFeedback?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    val currentStep = state.selectedCharacter.steps[state.currentStepIndex]
    val isCompleted = state.selectedCharacter.id in state.completedCharacterIds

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
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "مرسم شخصيات الأنمي",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                        )
                        Text(
                            text = "تعلّم رسم شخصيات ناروتو خطوة بخطوة على اللوحة التفاعلية",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = SlateElevated,
                        border = BorderStroke(1.dp, ChakraAmber.copy(alpha = 0.6f)),
                    ) {
                        Text(
                            text = "${state.completedCharacterIds.size}/${DrawingCatalog.allCharacters.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = ChakraAmber,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }

                // Character Selector Carousel
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp),
                ) {
                    items(DrawingCatalog.allCharacters, key = { it.id }) { character ->
                        val selected = state.selectedCharacter.id == character.id
                        val done = character.id in state.completedCharacterIds
                        CharacterTutorialChip(
                            character = character,
                            selected = selected,
                            isCompleted = done,
                            onClick = { viewModel.selectCharacter(character) },
                        )
                    }
                }

                // Step Guide Instruction Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                    border = BorderStroke(1.dp, state.selectedCharacter.accentColor.copy(alpha = 0.55f)),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = currentStep.titleAr,
                                style = MaterialTheme.typography.titleMedium,
                                color = state.selectedCharacter.accentColor,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "خطوة ${state.currentStepIndex + 1} من ${state.selectedCharacter.steps.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                            )
                        }

                        Text(
                            text = currentStep.instructionAr,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White,
                        )

                        // Step Navigation + Demo Playback
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedButton(
                                onClick = { viewModel.previousStep() },
                                enabled = state.currentStepIndex > 0,
                                modifier = Modifier.testTag("prev_step_button"),
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "السابقة", modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("السابقة")
                            }

                            FilledTonalButton(
                                onClick = { viewModel.triggerStepDemo() },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("watch_step_button"),
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("شاهد الخطوة")
                            }

                            Button(
                                onClick = { viewModel.nextStep() },
                                enabled = state.currentStepIndex < state.selectedCharacter.steps.lastIndex,
                                colors = ButtonDefaults.buttonColors(containerColor = state.selectedCharacter.accentColor),
                                modifier = Modifier.testTag("next_step_button"),
                            ) {
                                Text("التالية")
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "التالية", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                // Interactive Sketchbook Drawing Canvas
                val activePoints = remember { mutableStateListOf<Offset>() }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(2.dp, state.selectedCharacter.accentColor.copy(alpha = 0.65f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .background(ParchmentPaper)
                            .clipToBounds()
                            .pointerInput(
                                state.selectedCharacter.id,
                                state.selectedColor,
                                state.brushWidthFactor,
                                state.isEraser,
                            ) {
                                detectDragGestures(
                                    onDragStart = { start ->
                                        activePoints.clear()
                                        val w = size.width.toFloat().coerceAtLeast(1f)
                                        val h = size.height.toFloat().coerceAtLeast(1f)
                                        activePoints.add(
                                            Offset((start.x / w).coerceIn(0f, 1f), (start.y / h).coerceIn(0f, 1f))
                                        )
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        val w = size.width.toFloat().coerceAtLeast(1f)
                                        val h = size.height.toFloat().coerceAtLeast(1f)
                                        activePoints.add(
                                            Offset(
                                                (change.position.x / w).coerceIn(0f, 1f),
                                                (change.position.y / h).coerceIn(0f, 1f),
                                            )
                                        )
                                    },
                                    onDragEnd = {
                                        if (activePoints.isNotEmpty()) {
                                            viewModel.addStroke(
                                                DrawnStroke(
                                                    points = activePoints.toList(),
                                                    color = state.selectedColor,
                                                    widthFactor = state.brushWidthFactor,
                                                    isEraser = state.isEraser,
                                                )
                                            )
                                            activePoints.clear()
                                        }
                                    },
                                    onDragCancel = { activePoints.clear() },
                                )
                            },
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Subtle drafting grid
                            val gridColor = Color(0xFFE6DEC8)
                            for (i in 1..3) {
                                val pos = i / 4f
                                drawLine(
                                    color = gridColor,
                                    start = Offset(size.width * pos, 0f),
                                    end = Offset(size.width * pos, size.height),
                                    strokeWidth = 1.5f,
                                )
                                drawLine(
                                    color = gridColor,
                                    start = Offset(0f, size.height * pos),
                                    end = Offset(size.width, size.height * pos),
                                    strokeWidth = 1.5f,
                                )
                            }

                            // Blueprint construction guides
                            if (state.showGuides) {
                                // Previous steps in faint pencil blue
                                for (stepIdx in 0 until state.currentStepIndex) {
                                    state.selectedCharacter.steps[stepIdx].guides.forEach { guide ->
                                        drawBlueprintGuide(
                                            guide = guide,
                                            color = Color(0xFF64748B).copy(alpha = 0.28f),
                                            strokeWidth = 3f,
                                            dashed = false,
                                            progress = 1f,
                                        )
                                    }
                                }
                                // Current step highlighted & animated
                                currentStep.guides.forEach { guide ->
                                    drawBlueprintGuide(
                                        guide = guide,
                                        color = state.selectedCharacter.accentColor.copy(alpha = state.guideOpacity),
                                        strokeWidth = 5f,
                                        dashed = true,
                                        progress = stepRevealProgress.value,
                                    )
                                }
                            }

                            // Committed user strokes
                            state.strokes.forEach { stroke ->
                                drawUserStroke(stroke)
                            }

                            // Active in-progress stroke
                            if (activePoints.isNotEmpty()) {
                                drawUserStroke(
                                    DrawnStroke(
                                        points = activePoints,
                                        color = state.selectedColor,
                                        widthFactor = state.brushWidthFactor,
                                        isEraser = state.isEraser,
                                    )
                                )
                            }
                        }

                        // Floating quick canvas tools (Undo, Clear, Guide Toggle)
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = CharcoalSurface.copy(alpha = 0.85f),
                            ) {
                                IconButton(
                                    onClick = { viewModel.toggleGuides() },
                                    modifier = Modifier.testTag("toggle_guides_button"),
                                ) {
                                    Icon(
                                        imageVector = if (state.showGuides) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "إظهار أو إخفاء الخطوط الإرشادية",
                                        tint = ChakraAmber,
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = CharcoalSurface.copy(alpha = 0.85f),
                            ) {
                                IconButton(
                                    onClick = { viewModel.undoStroke() },
                                    modifier = Modifier.testTag("undo_stroke_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Undo,
                                        contentDescription = "تراجع",
                                        tint = Color.White,
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = CharcoalSurface.copy(alpha = 0.85f),
                            ) {
                                IconButton(
                                    onClick = { viewModel.clearCanvas() },
                                    modifier = Modifier.testTag("clear_canvas_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "مسح اللوحة",
                                        tint = SharinganCrimson,
                                    )
                                }
                            }
                        }
                    }
                }

                // Brush Palette, Eraser & Thickness Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                InkPalette.forEach { color ->
                                    val selected = !state.isEraser && state.selectedColor == color
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                            .border(
                                                width = if (selected) 3.dp else 1.5.dp,
                                                color = if (selected) Color.White else Color.Gray,
                                                shape = CircleShape,
                                            )
                                            .clickable { viewModel.selectColor(color) },
                                    )
                                }
                            }

                            Surface(
                                onClick = { viewModel.toggleEraser() },
                                shape = MaterialTheme.shapes.small,
                                color = if (state.isEraser) SharinganCrimson else SlateElevated,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.testTag("eraser_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Default.AutoFixHigh, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Text("ممحاة", style = MaterialTheme.typography.labelMedium, color = Color.White)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Default.Brush, contentDescription = null, tint = ChakraAmber, modifier = Modifier.size(18.dp))
                            Text("حجم القلم", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                            Slider(
                                value = state.brushWidthFactor,
                                onValueChange = { viewModel.setBrushWidth(it) },
                                valueRange = 0.003f..0.020f,
                                colors = SliderDefaults.colors(
                                    thumbColor = ChakraAmber,
                                    activeTrackColor = ChakraAmber,
                                ),
                                modifier = Modifier.weight(1f),
                            )
                        }

                        // Complete + Save + Share Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = { viewModel.toggleMarkCompleted() },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("mark_drawing_done_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = if (isCompleted) LeafEmerald else Color.White,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(if (isCompleted) "مكتملة" else "أتقنتها")
                            }

                            OutlinedButton(
                                onClick = { viewModel.saveDrawingToGallery() },
                                modifier = Modifier.testTag("save_drawing_button"),
                            ) {
                                Icon(Icons.Default.Download, contentDescription = "حفظ", modifier = Modifier.size(18.dp))
                            }

                            Button(
                                onClick = {
                                    context.startActivity(
                                        Intent.createChooser(viewModel.buildShareDrawingIntent(), "مشاركة الرسمة")
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ChakraAmber, contentColor = Color.Black),
                                modifier = Modifier.testTag("share_drawing_button"),
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("مشاركة")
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
private fun CharacterTutorialChip(
    character: CharacterTutorial,
    selected: Boolean,
    isCompleted: Boolean,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) character.accentColor.copy(alpha = 0.2f) else SlateElevated,
        ),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) character.accentColor else MaterialTheme.colorScheme.outline,
        ),
        modifier = Modifier
            .width(134.dp)
            .testTag("character_card_${character.id}"),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Mini character silhouette preview
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(ParchmentPaper),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        character.steps.take(5).forEach { step ->
                            step.guides.forEach { guide ->
                                drawBlueprintGuide(
                                    guide = guide,
                                    color = Color(0xFF141824),
                                    strokeWidth = 2.2f,
                                    dashed = false,
                                    progress = 1f,
                                )
                            }
                        }
                    }
                }
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "تم الرسم",
                        tint = LeafEmerald,
                        modifier = Modifier.size(18.dp),
                    )
                } else {
                    Text(
                        text = character.difficultyAr,
                        style = MaterialTheme.typography.labelMedium,
                        color = character.accentColor,
                    )
                }
            }
            Text(
                text = character.nameAr,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            Text(
                text = character.subtitleAr,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

private fun DrawScope.drawBlueprintGuide(
    guide: GuideShape,
    color: Color,
    strokeWidth: Float,
    dashed: Boolean,
    progress: Float,
) {
    val pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f) else null
    val path = Path()
    when (guide) {
        is GuideShape.CircleGuide -> {
            val cx = guide.center.x * size.width
            val cy = guide.center.y * size.height
            val r = guide.radius * size.minDimension
            path.addOval(
                androidx.compose.ui.geometry.Rect(
                    left = cx - r,
                    top = cy - r,
                    right = cx + r,
                    bottom = cy + r,
                )
            )
        }
        is GuideShape.LineGuide -> {
            path.moveTo(guide.start.x * size.width, guide.start.y * size.height)
            path.lineTo(guide.end.x * size.width, guide.end.y * size.height)
        }
        is GuideShape.PolylineGuide -> {
            if (guide.points.isEmpty()) return
            guide.points.forEachIndexed { index, pt ->
                val px = pt.x * size.width
                val py = pt.y * size.height
                if (index == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            if (guide.closed) path.close()
        }
    }

    if (progress >= 0.999f) {
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, pathEffect = pathEffect),
        )
    } else {
        val measure = PathMeasure()
        measure.setPath(path, false)
        val segment = Path()
        measure.getSegment(0f, measure.length * progress.coerceIn(0f, 1f), segment, true)
        drawPath(
            path = segment,
            color = color,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, pathEffect = pathEffect),
        )
    }
}

private fun DrawScope.drawUserStroke(stroke: DrawnStroke) {
    if (stroke.points.isEmpty()) return
    val strokeColor = if (stroke.isEraser) ParchmentPaper else stroke.color
    val widthPx = stroke.widthFactor * size.minDimension
    if (stroke.points.size == 1) {
        val p = stroke.points.first()
        drawCircle(
            color = strokeColor,
            radius = widthPx / 2f,
            center = Offset(p.x * size.width, p.y * size.height),
        )
        return
    }
    val path = Path()
    val first = stroke.points.first()
    path.moveTo(first.x * size.width, first.y * size.height)
    for (i in 1 until stroke.points.size) {
        val prev = stroke.points[i - 1]
        val curr = stroke.points[i]
        val midX = ((prev.x + curr.x) / 2f) * size.width
        val midY = ((prev.y + curr.y) / 2f) * size.height
        path.quadraticTo(prev.x * size.width, prev.y * size.height, midX, midY)
    }
    val last = stroke.points.last()
    path.lineTo(last.x * size.width, last.y * size.height)
    drawPath(
        path = path,
        color = strokeColor,
        style = Stroke(width = widthPx, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
}
