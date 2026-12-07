package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.audio.AudioPlaybackState
import com.example.data.UserPreferences
import com.example.data.YasinAyah
import com.example.ui.components.ArabicTextBlock
import com.example.ui.components.AyahNumberBadge
import com.example.ui.components.BismillahCard
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YasinScreen(
    ayahs: List<YasinAyah>,
    bismillahArabic: String,
    bismillahLatin: String,
    bismillahTranslation: String,
    preferences: UserPreferences,
    audioState: AudioPlaybackState,
    searchQuery: String,
    scrollToAyah: Int?,
    onScrollHandled: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onMarkLastRead: (Int) -> Unit,
    onToggleBookmark: (Int) -> Unit,
    onPlayYasinFromAyah: (Int) -> Unit,
    onDownloadYasinOffline: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDoaYasin: () -> Unit,
    onOpenTahlil: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    var showSearchBar by rememberSaveable { mutableStateOf(false) }
    var showBookmarksOnly by rememberSaveable { mutableStateOf(false) }

    val filteredAyahs = remember(ayahs, searchQuery, showBookmarksOnly, preferences.bookmarkedYasinAyahs) {
        ayahs.filter { ayah ->
            val matchesBookmark = !showBookmarksOnly || preferences.bookmarkedYasinAyahs.contains(ayah.number)
            val q = searchQuery.trim()
            val matchesSearch = q.isEmpty() ||
                ayah.number.toString() == q ||
                ayah.latin.contains(q, ignoreCase = true) ||
                ayah.translation.contains(q, ignoreCase = true)
            matchesBookmark && matchesSearch
        }
    }

    val activePlayingAyah = audioState.activeTrack?.yasinAyahNumber

    LaunchedEffect(scrollToAyah) {
        if (scrollToAyah != null && scrollToAyah in 1..83) {
            showBookmarksOnly = false
            onSearchQueryChange("")
            // Index 0 is BismillahCard, Index 1 is AudioHeaderCard, so ayah N is at index N + 1
            listState.animateScrollToItem(scrollToAyah + 1)
            onScrollHandled()
        }
    }

    LaunchedEffect(activePlayingAyah) {
        if (activePlayingAyah != null && searchQuery.isBlank() && !showBookmarksOnly) {
            listState.animateScrollToItem(activePlayingAyah + 1)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = "Surah Yasin",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Terakhir dibaca: Ayat ${preferences.lastReadYasinAyah} / 83",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            actions = {
                IconButton(
                    onClick = { showSearchBar = !showSearchBar },
                    modifier = Modifier.testTag("yasin_search_toggle")
                ) {
                    Icon(
                        imageVector = if (showSearchBar) Icons.Filled.Close else Icons.Outlined.Search,
                        contentDescription = "Cari atau lompat ke ayat"
                    )
                }
                IconButton(
                    onClick = { showBookmarksOnly = !showBookmarksOnly },
                    modifier = Modifier.testTag("yasin_bookmark_filter")
                ) {
                    Icon(
                        imageVector = if (showBookmarksOnly) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Filter ayat tersimpan",
                        tint = if (showBookmarksOnly) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("yasin_settings_button")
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

        AnimatedVisibility(visible = showSearchBar) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Cari nomor ayat (1-83) atau kata...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "Hapus pencarian")
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("yasin_search_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                val quickJumps = listOf(1, 12, 20, 40, 58, 70, 83)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = false,
                            onClick = {
                                showBookmarksOnly = false
                                onSearchQueryChange("")
                                coroutineScope.launch {
                                    listState.animateScrollToItem(preferences.lastReadYasinAyah)
                                }
                            },
                            label = { Text("Ayat Terakhir (${preferences.lastReadYasinAyah})") }
                        )
                    }
                    items(quickJumps) { target ->
                        AssistChip(
                            onClick = {
                                showBookmarksOnly = false
                                onSearchQueryChange("")
                                coroutineScope.launch {
                                    listState.animateScrollToItem(target)
                                }
                            },
                            label = { Text("Ayat $target") }
                        )
                    }
                }
            }
        }

        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
                    .testTag("yasin_ayah_list")
            ) {
                if (searchQuery.isBlank() && !showBookmarksOnly) {
                    item(key = "bismillah_header") {
                        BismillahCard(
                            arabic = bismillahArabic,
                            latin = bismillahLatin,
                            translation = bismillahTranslation,
                            arabicFontSizeSp = preferences.arabicFontSizeSp,
                            showLatin = preferences.showLatin,
                            showTranslation = preferences.showTranslation
                        )
                    }

                    item(key = "yasin_audio_controls") {
                        val isPlayingYasin = activePlayingAyah != null && audioState.isPlaying
                        val targetAyah = activePlayingAyah ?: preferences.lastReadYasinAyah
                        val isDownloading = audioState.downloadProgress != null
                        val allCached = audioState.cachedYasinCount >= 83

                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Button(
                                        onClick = { onPlayYasinFromAyah(targetAyah) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("yasin_play_all_button")
                                    ) {
                                        Icon(
                                            imageVector = if (isPlayingYasin) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isPlayingYasin) {
                                                "Jeda (Ayat $activePlayingAyah)"
                                            } else {
                                                "Putar Murottal"
                                            }
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = onDownloadYasinOffline,
                                        enabled = !isDownloading && !allCached,
                                        modifier = Modifier.testTag("yasin_download_offline_button")
                                    ) {
                                        Icon(
                                            imageVector = if (allCached) Icons.Filled.DownloadDone else Icons.Outlined.Download,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = when {
                                                allCached -> "Siap Offline"
                                                isDownloading -> "${((audioState.downloadProgress ?: 0f) * 100).toInt()}%"
                                                else -> "Simpan Audio"
                                            }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Qari: ${preferences.qariOption.displayName} • ${audioState.cachedYasinCount}/83 ayat tersimpan",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (isDownloading) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    LinearProgressIndicator(
                                        progress = { audioState.downloadProgress ?: 0f },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(50))
                                    )
                                }
                            }
                        }
                    }
                }

                if (filteredAyahs.isEmpty()) {
                    item(key = "empty_state") {
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 24.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(28.dp)
                            ) {
                                Icon(
                                    imageVector = if (showBookmarksOnly) Icons.Outlined.BookmarkBorder else Icons.Outlined.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = if (showBookmarksOnly) "Belum Ada Ayat Tersimpan" else "Ayat Tidak Ditemukan",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (showBookmarksOnly) {
                                        "Ketuk ikon penanda pada ayat mana saja untuk menyimpannya di sini."
                                    } else {
                                        "Coba ketik nomor ayat 1 sampai 83 atau kata kunci terjemahan lain."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(filteredAyahs, key = { it.number }) { ayah ->
                        val isLastRead = ayah.number == preferences.lastReadYasinAyah
                        val isBookmarked = preferences.bookmarkedYasinAyahs.contains(ayah.number)
                        val isPlayingThisAyah = activePlayingAyah == ayah.number && audioState.isPlaying
                        YasinAyahCard(
                            ayah = ayah,
                            arabicFontSizeSp = preferences.arabicFontSizeSp,
                            showLatin = preferences.showLatin,
                            showTranslation = preferences.showTranslation,
                            isLastRead = isLastRead,
                            isPlaying = isPlayingThisAyah,
                            isBookmarked = isBookmarked,
                            onPlayPause = { onPlayYasinFromAyah(ayah.number) },
                            onMarkLastRead = { onMarkLastRead(ayah.number) },
                            onToggleBookmark = { onToggleBookmark(ayah.number) },
                            onShare = {
                                val shareText = buildString {
                                    append("Surah Yasin Ayat ${ayah.number}\n\n")
                                    append("${ayah.arabic}\n\n")
                                    append("${ayah.latin}\n\n")
                                    append("\"${ayah.translation}\"")
                                }
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                }
                                context.startActivity(Intent.createChooser(intent, "Bagikan Ayat"))
                            }
                        )
                    }
                }

                if (searchQuery.isBlank() && !showBookmarksOnly) {
                    item(key = "yasin_closing") {
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, bottom = 16.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(20.dp)
                            ) {
                                ArabicTextBlock(
                                    arabic = "صَدَقَ اللّٰهُ الْعَظِيْمُ",
                                    fontSizeSp = preferences.arabicFontSizeSp,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Shadaqallāhul-'Aẓīm — Maha Benar Allah dengan segala firman-Nya.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Button(
                                        onClick = onOpenDoaYasin,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("yasin_open_doa_button")
                                    ) {
                                        Text("Doa Yasin")
                                    }
                                    OutlinedButton(
                                        onClick = onOpenTahlil,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("yasin_open_tahlil_button")
                                    ) {
                                        Text("Lanjut Tahlil")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun YasinAyahCard(
    ayah: YasinAyah,
    arabicFontSizeSp: Float,
    showLatin: Boolean,
    showTranslation: Boolean,
    isLastRead: Boolean,
    isPlaying: Boolean,
    isBookmarked: Boolean,
    onPlayPause: () -> Unit,
    onMarkLastRead: () -> Unit,
    onToggleBookmark: () -> Unit,
    onShare: () -> Unit
) {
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
            .testTag("yasin_ayah_card_${ayah.number}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AyahNumberBadge(
                        number = ayah.number,
                        isHighlighted = isLastRead || isPlaying
                    )
                    if (isPlaying) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = "Diputar",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    } else if (isLastRead) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "Terakhir Baca",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onPlayPause,
                        modifier = Modifier.testTag("play_ayah_${ayah.number}")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.PauseCircle else Icons.Outlined.PlayCircle,
                            contentDescription = if (isPlaying) "Jeda ayat ${ayah.number}" else "Putar ayat ${ayah.number}",
                            tint = if (isPlaying) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = onMarkLastRead,
                        modifier = Modifier.testTag("mark_last_read_${ayah.number}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = "Tandai terakhir dibaca",
                            tint = if (isLastRead) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("bookmark_ayah_${ayah.number}")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Simpan ayat",
                            tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.testTag("share_ayah_${ayah.number}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Bagikan ayat",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            ArabicTextBlock(
                arabic = ayah.arabic,
                fontSizeSp = arabicFontSizeSp
            )

            if (showLatin) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = ayah.latin,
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
                    text = ayah.translation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
