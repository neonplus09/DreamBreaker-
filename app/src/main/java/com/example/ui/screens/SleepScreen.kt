package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AmbientSoundType
import com.example.data.DreamBreakerContent
import com.example.data.FocusExercise
import com.example.data.formatDurationMMSS
import com.example.data.formatMinutesToTime
import com.example.ui.DreamBreakerUiState
import com.example.ui.components.LocalArtImage
import com.example.ui.components.SectionHeader
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LoraSerifFamily

@Composable
fun SleepScreen(
    uiState: DreamBreakerUiState,
    onToggleSleepSilence: (Boolean) -> Unit,
    onToggleSound: (AmbientSoundType) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onTimerSelect: (Int) -> Unit,
    onStopSound: () -> Unit,
    onOpenRoutine: (FocusExercise) -> Unit,
    modifier: Modifier = Modifier
) {
    val sleepAudio = uiState.sleepAudio
    val sleepColor = MaterialTheme.colorScheme.tertiary

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Uyku Modu",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Uykudan önce zihinsel yoğunluğu azaltan sakin sesler ve rutinler.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Atmospheric Sleep Banner + Active Silence Toggle
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    border = BorderStroke(1.dp, sleepColor.copy(alpha = 0.28f))
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        LocalArtImage(
                            resId = R.drawable.img_sleep_night_1798210295056,
                            contentDescription = "Sakin gece gökyüzü ve hilal manzarası",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(206.dp)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(206.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0x330D1120), Color(0xBB0D1120), Color(0xEE0D1120))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0x88292B5C)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bedtime,
                                        contentDescription = null,
                                        tint = sleepColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Gece Sessizliği: ${formatMinutesToTime(uiState.prefs.sleepStartMinute)} – ${formatMinutesToTime(uiState.prefs.sleepEndMinute)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFEDF2F4)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(44.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Rahatsız Etme (Uyku)",
                                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = LoraSerifFamily),
                                        color = Color(0xFFEDF2F4)
                                    )
                                    Text(
                                        text = if (uiState.prefs.sleepSilenceActive)
                                            "Tüm otomatik hatırlatmalar susturuldu."
                                        else
                                            "Açtığında uyku süresince bildirim gelmez.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFCBD5DD)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Switch(
                                    checked = uiState.prefs.sleepSilenceActive,
                                    onCheckedChange = onToggleSleepSilence,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = MaterialTheme.colorScheme.onTertiary,
                                        checkedTrackColor = sleepColor
                                    ),
                                    modifier = Modifier.testTag("sleep_silence_switch")
                                )
                            }
                        }
                    }
                }
            }

            // Active Sound Control Strip (when playing)
            if (sleepAudio.isPlaying) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)),
                        border = BorderStroke(1.dp, sleepColor.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = sleepAudio.activeSound?.title.orEmpty(),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                    Text(
                                        text = "Otomatik kapanma: ${formatDurationMMSS(sleepAudio.remainingSeconds)}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                                        color = sleepColor
                                    )
                                }
                                TextButton(
                                    onClick = onStopSound,
                                    modifier = Modifier.testTag("sleep_stop_audio_button")
                                ) {
                                    Text("Durdur", color = MaterialTheme.colorScheme.onTertiaryContainer)
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VolumeUp,
                                    contentDescription = "Ses düzeyi",
                                    tint = sleepColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Slider(
                                    value = sleepAudio.volume,
                                    onValueChange = onVolumeChange,
                                    modifier = Modifier.weight(1f),
                                    colors = SliderDefaults.colors(
                                        thumbColor = sleepColor,
                                        activeTrackColor = sleepColor
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Sleep Timer Chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(
                        title = "Kapanma Zamanlayıcısı",
                        subtitle = "Son 20 saniyede ses yumuşakça azalır"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(15, 30, 45, 60).forEach { minutes ->
                            val selected = sleepAudio.timerMinutes == minutes
                            FilterChip(
                                selected = selected,
                                onClick = { onTimerSelect(minutes) },
                                label = { Text("$minutes dk") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sleep_timer_$minutes"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            )
                        }
                    }
                }
            }

            // Offline Synthesized Ambient Sounds
            item {
                SectionHeader(
                    title = "Rahatlatıcı Ortam Sesleri",
                    subtitle = "Tamamen çevrimdışı, cihazında anlık üretilir"
                )
            }

            items(AmbientSoundType.entries, key = { it.name }) { sound ->
                val isPlaying = sleepAudio.activeSound == sound
                val icon = when (sound) {
                    AmbientSoundType.RAIN -> Icons.Rounded.WaterDrop
                    AmbientSoundType.OCEAN -> Icons.Rounded.Waves
                    AmbientSoundType.BROWN_NOISE -> Icons.Rounded.GraphicEq
                    AmbientSoundType.WIND -> Icons.Rounded.Air
                    AmbientSoundType.SINGING_BOWL -> Icons.Rounded.MusicNote
                }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleSound(sound) }
                        .testTag("sleep_sound_${sound.name.lowercase()}"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isPlaying)
                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
                        else MaterialTheme.colorScheme.surfaceContainer
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (isPlaying) sleepColor else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isPlaying) sleepColor
                                    else MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isPlaying) MaterialTheme.colorScheme.onTertiary else sleepColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = sound.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = sound.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isPlaying) sleepColor.copy(alpha = 0.25f)
                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Duraklat" else "Oynat",
                                tint = if (isPlaying) sleepColor else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Guided Sleep Wind-Down Routines
            item {
                SectionHeader(
                    title = "Rehberli Gevşeme Rutinleri",
                    subtitle = "Yatmadan önce düşünceleri yumuşatmak için"
                )
            }

            items(DreamBreakerContent.sleepRoutines, key = { it.id }) { routine ->
                CompactExerciseCard(
                    exercise = routine,
                    onClick = { onOpenRoutine(routine) }
                )
            }
        }
    }
}
