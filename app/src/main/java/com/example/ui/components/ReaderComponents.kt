package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Brightness4
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserPreferences
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ReadingThemeMode
import kotlin.math.roundToInt

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun KeepScreenOnEffect(enabled: Boolean) {
    val context = LocalContext.current
    DisposableEffect(enabled, context) {
        val window = context.findActivity()?.window
        if (enabled) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
}

@Composable
fun AyahNumberBadge(
    number: Int,
    modifier: Modifier = Modifier,
    isHighlighted: Boolean = false
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val goldColor = MaterialTheme.colorScheme.secondary
    val fillColor = if (isHighlighted) primaryColor else MaterialTheme.colorScheme.primaryContainer
    val borderColor = if (isHighlighted) goldColor else primaryColor.copy(alpha = 0.45f)
    val textColor = if (isHighlighted) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(40.dp)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val side = size.minDimension * 0.64f
            val topLeft = Offset((size.width - side) / 2f, (size.height - side) / 2f)
            drawRect(
                color = fillColor,
                topLeft = topLeft,
                size = androidx.compose.ui.geometry.Size(side, side)
            )
            drawRect(
                color = borderColor,
                topLeft = topLeft,
                size = androidx.compose.ui.geometry.Size(side, side),
                style = Stroke(width = 1.5.dp.toPx())
            )
            rotate(degrees = 45f) {
                drawRect(
                    color = fillColor.copy(alpha = 0.9f),
                    topLeft = topLeft,
                    size = androidx.compose.ui.geometry.Size(side, side)
                )
                drawRect(
                    color = borderColor,
                    topLeft = topLeft,
                    size = androidx.compose.ui.geometry.Size(side, side),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
        }
        Text(
            text = number.toString(),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        )
    }
}

@Composable
fun ArabicTextBlock(
    arabic: String,
    fontSizeSp: Float,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Right
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
            text = arabic,
            style = TextStyle(
                fontFamily = AmiriFontFamily,
                fontSize = fontSizeSp.sp,
                lineHeight = (fontSizeSp * 1.85f).sp,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = textAlign
            ),
            modifier = modifier.fillMaxWidth()
        )
    }
}

@Composable
fun BismillahCard(
    arabic: String,
    latin: String,
    translation: String,
    arabicFontSizeSp: Float,
    showLatin: Boolean,
    showTranslation: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Text(
                text = "SURAH YĀ SĪN • MAKKIYAH • 83 AYAT",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.2.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(12.dp))
            ArabicTextBlock(
                arabic = arabic,
                fontSizeSp = (arabicFontSizeSp + 2f).coerceAtMost(42f),
                textAlign = TextAlign.Center
            )
            if (showLatin) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = latin,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
            }
            if (showTranslation) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = translation,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReadingSettingsSheet(
    preferences: UserPreferences,
    onDismiss: () -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onShowLatinChange: (Boolean) -> Unit,
    onShowTranslationChange: (Boolean) -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit,
    onThemeModeChange: (ReadingThemeMode) -> Unit,
    onToggleFocusMode: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isArabicFocus = !preferences.showLatin && !preferences.showTranslation

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Pengaturan Tampilan Baca",
                    style = MaterialTheme.typography.titleLarge
                )
                FilterChip(
                    selected = isArabicFocus,
                    onClick = onToggleFocusMode,
                    label = { Text("Fokus Arab") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.testTag("toggle_arabic_focus_chip")
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Live Arabic Preview Card
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ArabicTextBlock(
                        arabic = "يٰسٓ ۚ وَالْقُرْاٰنِ الْحَكِيْمِ",
                        fontSizeSp = preferences.arabicFontSizeSp,
                        textAlign = TextAlign.Center
                    )
                    if (preferences.showLatin) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Yā Sīn. Wal-qur'ānil-ḥakīm.",
                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (preferences.showTranslation) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Ya Sin. Demi Al-Qur'an yang penuh hikmah.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Font size slider
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Outlined.FormatSize,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Ukuran Teks Arab",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${preferences.arabicFontSizeSp.roundToInt()} pt",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Slider(
                value = preferences.arabicFontSizeSp,
                onValueChange = onFontSizeChange,
                valueRange = 20f..42f,
                steps = 10,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.testTag("arabic_font_slider")
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Theme mode chips
            Text(
                text = "Nuansa Kertas & Tema",
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ReadingThemeMode.entries.forEach { mode ->
                    val swatchColor = when (mode) {
                        ReadingThemeMode.SYSTEM -> MaterialTheme.colorScheme.surfaceVariant
                        ReadingThemeMode.PAPER -> Color(0xFFFAF7F0)
                        ReadingThemeMode.SEPIA -> Color(0xFFF2E8D0)
                        ReadingThemeMode.NIGHT -> Color(0xFF0D1612)
                    }
                    val selected = preferences.themeMode == mode
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onThemeModeChange(mode) }
                            .testTag("theme_mode_${mode.name.lowercase()}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(8.dp))

            // Toggles
            SettingsSwitchRow(
                icon = Icons.Outlined.Translate,
                title = "Tampilkan Teks Latin",
                subtitle = "Panduan pelafalan huruf Arab",
                checked = preferences.showLatin,
                onCheckedChange = onShowLatinChange,
                testTag = "switch_show_latin"
            )
            SettingsSwitchRow(
                icon = Icons.Outlined.Visibility,
                title = "Tampilkan Terjemahan",
                subtitle = "Arti bacaan dalam Bahasa Indonesia",
                checked = preferences.showTranslation,
                onCheckedChange = onShowTranslationChange,
                testTag = "switch_show_translation"
            )
            SettingsSwitchRow(
                icon = Icons.Outlined.LightMode,
                title = "Layar Tetap Menyala",
                subtitle = "Mencegah layar mati saat membaca",
                checked = preferences.keepScreenOn,
                onCheckedChange = onKeepScreenOnChange,
                testTag = "switch_keep_screen_on"
            )

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
