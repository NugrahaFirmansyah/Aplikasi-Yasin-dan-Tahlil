package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.AudioPlaybackState
import com.example.data.TahlilItem
import com.example.data.TahlilSectionType
import com.example.data.UserPreferences
import com.example.ui.components.ArabicTextBlock
import com.example.ui.components.AyahNumberBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TahlilScreen(
    items: List<TahlilItem>,
    preferences: UserPreferences,
    audioState: AudioPlaybackState,
    inlineCounts: Map<String, Int>,
    scrollToStep: Int?,
    onScrollHandled: () -> Unit,
    onMarkLastReadStep: (Int) -> Unit,
    onPlayTahlilFromStep: (Int) -> Unit,
    onIncrementInlineCount: (itemId: String, maxTarget: Int) -> Unit,
    onResetInlineCount: (itemId: String) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()
    var selectedCategory by rememberSaveable { mutableStateOf<TahlilSectionType?>(null) }

    val filteredItems = remember(items, selectedCategory) {
        if (selectedCategory == null) items else items.filter { it.sectionType == selectedCategory }
    }

    val activePlayingStep = audioState.activeTrack?.tahlilStepNumber

    LaunchedEffect(scrollToStep) {
        if (scrollToStep != null && scrollToStep in 1..items.size) {
            selectedCategory = null
            val targetIdx = items.indexOfFirst { it.stepNumber == scrollToStep }.coerceAtLeast(0)
            listState.animateScrollToItem(targetIdx)
            onScrollHandled()
        }
    }

    LaunchedEffect(activePlayingStep) {
        if (activePlayingStep != null && selectedCategory == null) {
            val targetIdx = items.indexOfFirst { it.stepNumber == activePlayingStep }.coerceAtLeast(0)
            listState.animateScrollToItem(targetIdx)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = "Bacaan Tahlil",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Susunan Lengkap • Langkah ${preferences.lastReadTahlilStep} / ${items.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            actions = {
                val isPlayingTahlil = activePlayingStep != null && audioState.isPlaying
                FilledTonalButton(
                    onClick = { onPlayTahlilFromStep(activePlayingStep ?: preferences.lastReadTahlilStep) },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .testTag("tahlil_play_all_button")
                ) {
                    Icon(
                        imageVector = if (isPlayingTahlil) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isPlayingTahlil) "Jeda" else "Putar",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("tahlil_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = "Pengaturan tampilan baca"
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            )
        )

        // Category Filter Row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("Semua (${items.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.testTag("tahlil_filter_all")
                )
            }
            items(TahlilSectionType.entries) { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = {
                        selectedCategory = if (selectedCategory == category) null else category
                    },
                    label = { Text(category.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.testTag("tahlil_filter_${category.name.lowercase()}")
                )
            }
        }

        LinearProgressIndicator(
            progress = { preferences.lastReadTahlilStep.toFloat() / items.size.coerceAtLeast(1).toFloat() },
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(50))
        )

        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
                    .testTag("tahlil_list")
            ) {
                items(filteredItems, key = { it.id }) { item ->
                    val currentCount = inlineCounts[item.id] ?: 0
                    val isLastRead = item.stepNumber == preferences.lastReadTahlilStep
                    val isPlayingThis = activePlayingStep == item.stepNumber && audioState.isPlaying
                    TahlilItemCard(
                        item = item,
                        arabicFontSizeSp = preferences.arabicFontSizeSp,
                        showLatin = preferences.showLatin,
                        showTranslation = preferences.showTranslation,
                        isLastRead = isLastRead,
                        isPlaying = isPlayingThis,
                        currentCount = currentCount,
                        onPlayPause = { onPlayTahlilFromStep(item.stepNumber) },
                        onMarkLastRead = { onMarkLastReadStep(item.stepNumber) },
                        onIncrementCount = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onIncrementInlineCount(item.id, item.repeatCount)
                        },
                        onResetCount = { onResetInlineCount(item.id) },
                        onShare = {
                            val shareText = buildString {
                                append("${item.stepNumber}. ${item.title}\n\n")
                                append("${item.arabic}\n\n")
                                append("${item.latin}\n\n")
                                append(item.translation)
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Bagikan Bacaan Tahlil"))
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TahlilItemCard(
    item: TahlilItem,
    arabicFontSizeSp: Float,
    showLatin: Boolean,
    showTranslation: Boolean,
    isLastRead: Boolean,
    isPlaying: Boolean,
    currentCount: Int,
    onPlayPause: () -> Unit,
    onMarkLastRead: () -> Unit,
    onIncrementCount: () -> Unit,
    onResetCount: () -> Unit,
    onShare: () -> Unit
) {
    val isCompleted = item.repeatCount > 1 && currentCount >= item.repeatCount

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (isPlaying) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (isPlaying || isLastRead) 1.5.dp else 1.dp,
            color = when {
                isPlaying -> MaterialTheme.colorScheme.secondary
                isLastRead -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.outlineVariant
            }
        ),
        tonalElevation = if (isPlaying || isLastRead) 2.dp else 0.5.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tahlil_card_${item.stepNumber}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    AyahNumberBadge(
                        number = item.stepNumber,
                        isHighlighted = isLastRead || isCompleted || isPlaying
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (item.subtitle.isNotEmpty()) {
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (item.repeatCount > 1) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = "${item.repeatCount}x",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onPlayPause,
                        modifier = Modifier.testTag("tahlil_play_${item.stepNumber}")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.PauseCircle else Icons.Outlined.PlayCircle,
                            contentDescription = if (isPlaying) "Jeda bacaan" else "Putar bacaan",
                            tint = if (isPlaying) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = onMarkLastRead,
                        modifier = Modifier.testTag("tahlil_mark_${item.stepNumber}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = "Tandai posisi baca",
                            tint = if (isLastRead) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.testTag("tahlil_share_${item.stepNumber}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Bagikan bacaan",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            ArabicTextBlock(
                arabic = item.arabic,
                fontSizeSp = arabicFontSizeSp
            )

            if (showLatin) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = item.latin,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (showTranslation) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = item.translation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!item.instruction.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = item.instruction,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (item.repeatCount > 1) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = onIncrementCount,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isCompleted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primaryContainer,
                            contentColor = if (isCompleted) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tahlil_counter_btn_${item.stepNumber}")
                    ) {
                        Icon(
                            imageVector = if (isCompleted) Icons.Outlined.CheckCircle else Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isCompleted) {
                                "Selesai ($currentCount / ${item.repeatCount})"
                            } else {
                                "Hitung Bacaan: $currentCount / ${item.repeatCount}"
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    if (currentCount > 0) {
                        IconButton(
                            onClick = onResetCount,
                            modifier = Modifier.testTag("tahlil_counter_reset_${item.stepNumber}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Reset hitungan"
                            )
                        }
                    }
                }
            }
        }
    }
}
