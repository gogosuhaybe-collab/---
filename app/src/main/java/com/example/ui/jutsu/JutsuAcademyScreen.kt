package com.example.ui.jutsu

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.HandSeal
import com.example.model.JutsuCatalog
import com.example.model.JutsuElement
import com.example.model.JutsuMove
import com.example.ui.theme.ChakraAmber
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.LeafEmerald
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SharinganCrimson
import com.example.ui.theme.SlateElevated

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JutsuAcademyScreen(
    modifier: Modifier = Modifier,
    viewModel: JutsuViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val totalCount = JutsuCatalog.allMoves.size
    val masteredCount = state.masteredJutsuIds.size

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Column(
                modifier = Modifier.widthIn(max = 640.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Academy Header & Progress Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                    border = BorderStroke(1.dp, ChakraAmber.copy(alpha = 0.45f)),
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        ChakraAmber.copy(alpha = 0.14f),
                                        Color.Transparent,
                                    )
                                )
                            )
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "أكاديمية حركات وأختام ناروتو",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White,
                                )
                                Text(
                                    text = "تعلّم الأختام الاثني عشر وتدرّب على إتقان كل تقنية",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = ChakraAmber.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, ChakraAmber),
                            ) {
                                Text(
                                    text = "$masteredCount / $totalCount",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ChakraAmber,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { if (totalCount > 0) masteredCount.toFloat() / totalCount else 0f },
                            color = ChakraAmber,
                            trackColor = SlateElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(6.dp)),
                        )
                    }
                }

                // 12 Hand Seals Interactive Strip
                Text(
                    text = "الأختام الاثنا عشر الأساسية (اضغط للتعلّم)",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(HandSeal.entries, key = { it.id }) { seal ->
                        val isSelected = state.selectedSealPreview == seal
                        Surface(
                            onClick = { viewModel.previewSeal(seal) },
                            shape = MaterialTheme.shapes.medium,
                            color = if (isSelected) seal.accentColor.copy(alpha = 0.2f) else SlateElevated,
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) seal.accentColor else MaterialTheme.colorScheme.outline,
                            ),
                            modifier = Modifier
                                .width(84.dp)
                                .testTag("seal_card_${seal.id}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                HandSealEmblem(
                                    seal = seal,
                                    modifier = Modifier.size(48.dp),
                                    isHighlighted = isSelected,
                                )
                                Text(
                                    text = seal.nameAr,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }

                // Selected Seal Finger Instruction Box
                state.selectedSealPreview?.let { seal ->
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = SlateElevated,
                        border = BorderStroke(1.dp, seal.accentColor.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            HandSealEmblem(
                                seal = seal,
                                modifier = Modifier.size(54.dp),
                                kanjiSize = 22.sp,
                                isHighlighted = true,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ختم ${seal.nameAr} — ${seal.nameJp}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = seal.accentColor,
                                )
                                Text(
                                    text = seal.fingerGuideAr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }

                // Search & Element Filters
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    placeholder = { Text("ابحث عن حركة مثل: راسينغان، تشيدوري، ناروتو...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("jutsu_search_field"),
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(JutsuElement.entries, key = { it.name }) { element ->
                        val selected = state.selectedElement == element
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.selectElement(element) },
                            label = { Text(element.titleAr) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = element.color.copy(alpha = 0.25f),
                                selectedLabelColor = Color.White,
                            ),
                            modifier = Modifier.testTag("filter_${element.name}"),
                        )
                    }
                }
            }
        }

        if (state.filteredMoves.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        tint = ChakraAmber,
                        modifier = Modifier.size(44.dp),
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "لم نجد تقنية مطابقة لبحثك",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                }
            }
        } else {
            items(state.filteredMoves, key = { it.id }) { move ->
                JutsuMoveCard(
                    move = move,
                    isMastered = move.id in state.masteredJutsuIds,
                    onClick = { viewModel.openJutsu(move) },
                    modifier = Modifier.widthIn(max = 640.dp),
                )
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    // Detailed Jutsu & Interactive Seal Practice Modal Sheet
    state.activeJutsu?.let { jutsu ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { viewModel.closeJutsu() },
            sheetState = sheetState,
            containerColor = CharcoalSurface,
        ) {
            JutsuPracticeSheetContent(
                jutsu = jutsu,
                state = state,
                onTapSeal = { viewModel.onPracticeSealTapped(it) },
                onResetPractice = { viewModel.resetPractice() },
                onClose = { viewModel.closeJutsu() },
            )
        }
    }
}

@Composable
private fun JutsuMoveCard(
    move: JutsuMove,
    isMastered: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
        border = BorderStroke(
            width = 1.dp,
            color = if (isMastered) LeafEmerald.copy(alpha = 0.7f) else move.element.color.copy(alpha = 0.45f),
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("jutsu_card_${move.id}"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = move.element.color.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, move.element.color),
                    ) {
                        Text(
                            text = "رتبة ${move.rank}",
                            style = MaterialTheme.typography.labelMedium,
                            color = move.element.color,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Text(
                        text = move.nameAr,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                    )
                }

                if (isMastered) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "متقنة",
                        tint = LeafEmerald,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            Text(
                text = "${move.userAr} • ${move.element.titleAr}",
                style = MaterialTheme.typography.labelLarge,
                color = ChakraAmber,
            )

            Text(
                text = move.descriptionAr,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            // Seal Sequence Preview
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "الأختام:",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                )
                move.seals.forEach { seal ->
                    HandSealEmblem(
                        seal = seal,
                        modifier = Modifier.size(30.dp),
                        kanjiSize = 13.sp,
                    )
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = "تدرب الآن ←",
                    style = MaterialTheme.typography.labelLarge,
                    color = move.element.color,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun JutsuPracticeSheetContent(
    jutsu: JutsuMove,
    state: JutsuUiState,
    onTapSeal: (HandSeal) -> Unit,
    onResetPractice: () -> Unit,
    onClose: () -> Unit,
) {
    val releasePulse = remember { Animatable(0f) }
    LaunchedEffect(state.practiceCompleted) {
        if (state.practiceCompleted) {
            releasePulse.snapTo(0f)
            releasePulse.animateTo(1f, animationSpec = tween(900, easing = FastOutSlowInEasing))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = jutsu.nameAr,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                )
                Text(
                    text = "${jutsu.nameJp} • ${jutsu.userAr}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = jutsu.element.color,
                )
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "إغلاق", tint = Color.White)
            }
        }

        // Step-by-Step Execution Guide
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = SlateElevated),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "خطوات تنفيذ الحركة",
                    style = MaterialTheme.typography.titleMedium,
                    color = ChakraAmber,
                )
                jutsu.stepsAr.forEachIndexed { index, step ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "${index + 1}.",
                            style = MaterialTheme.typography.titleMedium,
                            color = jutsu.element.color,
                        )
                        Text(
                            text = step,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White,
                        )
                    }
                }
            }
        }

        // Interactive Seal Combo Trainer
        Text(
            text = "مدرب الأختام التفاعلي",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
        )

        // Target Sequence Progress Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            jutsu.seals.forEachIndexed { index, seal ->
                val done = index < state.practiceStepIndex
                val isCurrent = index == state.practiceStepIndex && !state.practiceCompleted
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    HandSealEmblem(
                        seal = seal,
                        modifier = Modifier.size(44.dp),
                        kanjiSize = 18.sp,
                        isHighlighted = isCurrent || done,
                    )
                    Text(
                        text = seal.nameAr,
                        style = MaterialTheme.typography.labelMedium,
                        color = when {
                            done -> LeafEmerald
                            isCurrent -> ChakraAmber
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
        }

        AnimatedVisibility(visible = state.practiceCompleted) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(MaterialTheme.shapes.large)
                    .background(ObsidianNight),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val r = size.minDimension * (0.25f + releasePulse.value * 0.5f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                jutsu.element.color.copy(alpha = 0.75f),
                                jutsu.element.color.copy(alpha = 0.15f),
                                Color.Transparent,
                            ),
                            center = center,
                            radius = r * 1.4f,
                        ),
                        radius = r * 1.4f,
                        center = center,
                    )
                    drawCircle(
                        color = jutsu.element.color,
                        radius = r,
                        center = center,
                        style = Stroke(width = 5f),
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Stars,
                        contentDescription = null,
                        tint = ChakraAmber,
                        modifier = Modifier.size(34.dp),
                    )
                    Text(
                        text = "تم إطلاق ${jutsu.nameAr} بنجاح!",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "أخطاء: ${state.practiceMistakeCount} — تمت إضافتها لإنجازاتك",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LeafEmerald,
                    )
                }
            }
        }

        if (!state.practiceCompleted) {
            val expectedSeal = jutsu.seals.getOrNull(state.practiceStepIndex)
            Text(
                text = if (state.lastMistakeSeal != null) {
                    "ليس هذا الختم! المطلوب الآن: ${expectedSeal?.nameAr ?: ""}"
                } else {
                    "اضغط على الختم التالي بالترتيب: ${expectedSeal?.nameAr ?: ""}"
                },
                style = MaterialTheme.typography.bodyLarge,
                color = if (state.lastMistakeSeal != null) SharinganCrimson else ChakraAmber,
            )

            // 12 Seal Tap Grid
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HandSeal.entries.forEach { seal ->
                    Surface(
                        onClick = { onTapSeal(seal) },
                        shape = MaterialTheme.shapes.medium,
                        color = SlateElevated,
                        border = BorderStroke(1.dp, seal.accentColor.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .width(74.dp)
                            .testTag("practice_seal_${seal.id}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            HandSealEmblem(
                                seal = seal,
                                modifier = Modifier.size(40.dp),
                                kanjiSize = 17.sp,
                            )
                            Text(
                                text = seal.nameAr,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        } else {
            Button(
                onClick = onResetPractice,
                colors = ButtonDefaults.buttonColors(containerColor = jutsu.element.color),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("retry_practice_button"),
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("إعادة التدريب")
            }
        }

        Spacer(Modifier.height(20.dp))
    }
}
