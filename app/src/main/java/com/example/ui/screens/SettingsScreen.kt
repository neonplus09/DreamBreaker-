package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.InterventionMethod
import com.example.data.ReminderScheduleEntity
import com.example.data.ThemeMode
import com.example.data.VibrationPattern
import com.example.data.formatDaysMask
import com.example.data.formatMinutesToTime
import com.example.ui.DreamBreakerUiState
import com.example.ui.components.DayMaskSelector
import com.example.ui.components.SectionHeader
import com.example.ui.components.TimeMinutePickerDialog
import com.example.ui.theme.JetBrainsMonoFamily
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: DreamBreakerUiState,
    onRequestNotificationPermission: () -> Unit,
    onTestReminder: () -> Unit,
    onToggleReminders: (Boolean) -> Unit,
    onSetGlobalInterval: (Int) -> Unit,
    onSetVibrationPattern: (VibrationPattern) -> Unit,
    onSetSoundEnabled: (Boolean) -> Unit,
    onSetVoiceGuidance: (Boolean) -> Unit,
    onSetInterventionDuration: (Int) -> Unit,
    onSetPreferredMethod: (InterventionMethod) -> Unit,
    onSetSleepWindow: (Int, Int) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDailyGoal: (Int) -> Unit,
    onSaveSchedule: (ReminderScheduleEntity) -> Unit,
    onToggleSchedule: (ReminderScheduleEntity, Boolean) -> Unit,
    onDeleteSchedule: (ReminderScheduleEntity) -> Unit,
    onClearAllLogs: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editingSchedule by remember { mutableStateOf<ReminderScheduleEntity?>(null) }
    var showNewScheduleDialog by remember { mutableStateOf(false) }
    var showSleepStartPicker by remember { mutableStateOf(false) }
    var showSleepEndPicker by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Kişiselleştirme",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Hatırlatma programlarını, sesleri ve görünümü kendine göre ayarla.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Notification Permission Banner if denied
            if (!uiState.hasNotificationPermission) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Bildirim izni gerekli",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "Otomatik odak hatırlatmalarının zamanında ulaşabilmesi için bildirimlere izin verebilirsin.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Button(
                                onClick = onRequestNotificationPermission,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("settings_request_permission_button")
                            ) {
                                Text("Bildirimlere İzin Ver")
                            }
                        }
                    }
                }
            }

            // Global Automatic Reminders Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Otomatik Hatırlatmalar",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Seçili programlarda nazik uyarılar gönder",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = uiState.prefs.remindersEnabled,
                                onCheckedChange = onToggleReminders,
                                modifier = Modifier.testTag("settings_reminders_switch")
                            )
                        }

                        // Interval slider
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Varsayılan Aralık",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Text(
                                    text = "${uiState.prefs.globalIntervalMinutes} dk",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = JetBrainsMonoFamily,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }
                            Slider(
                                value = uiState.prefs.globalIntervalMinutes.toFloat(),
                                onValueChange = { onSetGlobalInterval((it / 5f).roundToInt() * 5) },
                                valueRange = 10f..120f
                            )
                        }

                        OutlinedButton(
                            onClick = onTestReminder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_test_reminder_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Şimdi Örnek Hatırlatma Dene")
                        }
                    }
                }
            }

            // Custom Day & Hour Schedules Section
            item {
                SectionHeader(
                    title = "Günlük & Haftalık Programlar",
                    subtitle = "Farklı günler ve saatler için ayrı aralıklar",
                    trailing = {
                        Button(
                            onClick = { showNewScheduleDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("settings_add_schedule_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Ekle")
                        }
                    }
                )
            }

            items(uiState.schedules, key = { it.id }) { schedule ->
                ScheduleCard(
                    schedule = schedule,
                    onClick = { editingSchedule = schedule },
                    onToggle = { onToggleSchedule(schedule, it) },
                    onDelete = { onDeleteSchedule(schedule) }
                )
            }

            // Sound, Vibration & Intervention Preferences
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Müdahale ve Uyarı Stili",
                            style = MaterialTheme.typography.titleMedium
                        )

                        // Vibration pattern
                        Text(
                            text = "Titreşim Deseni",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            VibrationPattern.entries.forEach { pattern ->
                                FilterChip(
                                    selected = uiState.prefs.vibrationPattern == pattern,
                                    onClick = { onSetVibrationPattern(pattern) },
                                    label = { Text(pattern.label) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_vib_${pattern.name.lowercase()}")
                                )
                            }
                        }

                        // Sound & Voice switches
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Yumuşak Bildirim Sesi",
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = uiState.prefs.soundEnabled,
                                onCheckedChange = onSetSoundEnabled,
                                modifier = Modifier.testTag("settings_sound_switch")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Sesli Yönlendirme (TTS)",
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = uiState.prefs.voiceGuidanceEnabled,
                                onCheckedChange = onSetVoiceGuidance,
                                modifier = Modifier.testTag("settings_voice_switch")
                            )
                        }

                        // Intervention duration
                        Text(
                            text = "Varsayılan Müdahale Süresi",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(30, 60, 90, 120).forEach { sec ->
                                FilterChip(
                                    selected = uiState.prefs.interventionDurationSeconds == sec,
                                    onClick = { onSetInterventionDuration(sec) },
                                    label = { Text("$sec sn") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Preferred Method
                        Text(
                            text = "Tercih Edilen Müdahale Yöntemi",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            InterventionMethod.entries.forEach { method ->
                                FilterChip(
                                    selected = uiState.prefs.preferredMethod == method,
                                    onClick = { onSetPreferredMethod(method) },
                                    label = { Text(method.shortTitle) }
                                )
                            }
                        }
                    }
                }
            }

            // Sleep Quiet Hours
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Uyku Sessizlik Saatleri",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Bu saatler arasında hatırlatma bildirimi gönderilmez.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showSleepStartPicker = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Başlangıç: ${formatMinutesToTime(uiState.prefs.sleepStartMinute)}")
                            }
                            OutlinedButton(
                                onClick = { showSleepEndPicker = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Bitiş: ${formatMinutesToTime(uiState.prefs.sleepEndMinute)}")
                            }
                        }
                    }
                }
            }

            // Theme & Daily Goal
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Görünüm ve Hedef",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Tema Seçimi",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = uiState.prefs.themeMode == mode,
                                    onClick = { onSetThemeMode(mode) },
                                    label = { Text(mode.label) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_theme_${mode.name.lowercase()}")
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Günlük Egzersiz Hedefi",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onSetDailyGoal(uiState.prefs.dailyFocusGoal - 1) },
                                    modifier = Modifier.size(48.dp),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text("-")
                                }
                                Text(
                                    text = "${uiState.prefs.dailyFocusGoal}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = JetBrainsMonoFamily
                                    ),
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                )
                                OutlinedButton(
                                    onClick = { onSetDailyGoal(uiState.prefs.dailyFocusGoal + 1) },
                                    modifier = Modifier.size(48.dp),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text("+")
                                }
                            }
                        }
                    }
                }
            }

            // Privacy & Non-Clinical Disclaimer
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Gizlilik ve Önemli Not",
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        Text(
                            text = "Dream Breaker tamamen çevrimdışı çalışır ve hiçbir veriyi dışarı göndermez. Hareket sensörleriyle hayal kurma tespiti yapmaz; herhangi bir psikiyatrik durumu teşhis veya tedavi ettiğini iddia etmez. Kişisel farkındalık ve dikkat yönetimi için geliştirilmiştir.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            onClick = { showClearConfirm = true },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            modifier = Modifier.testTag("settings_clear_logs_button")
                        ) {
                            Text("Tüm Yerel Takip Verilerini Temizle")
                        }
                    }
                }
            }
        }
    }

    if (showNewScheduleDialog) {
        ScheduleEditorDialog(
            initial = ReminderScheduleEntity(
                title = "Yeni Program",
                daysMask = 0b0011111,
                startMinute = 9 * 60,
                endMinute = 17 * 60,
                intervalMinutes = 30,
                interventionMethod = uiState.prefs.preferredMethod.name
            ),
            onDismiss = { showNewScheduleDialog = false },
            onSave = {
                onSaveSchedule(it)
                showNewScheduleDialog = false
            }
        )
    }

    editingSchedule?.let { current ->
        ScheduleEditorDialog(
            initial = current,
            onDismiss = { editingSchedule = null },
            onSave = {
                onSaveSchedule(it)
                editingSchedule = null
            }
        )
    }

    if (showSleepStartPicker) {
        TimeMinutePickerDialog(
            title = "Uyku Sessizliği Başlangıcı",
            initialMinutes = uiState.prefs.sleepStartMinute,
            onDismiss = { showSleepStartPicker = false },
            onConfirm = { newStart ->
                onSetSleepWindow(newStart, uiState.prefs.sleepEndMinute)
                showSleepStartPicker = false
            }
        )
    }

    if (showSleepEndPicker) {
        TimeMinutePickerDialog(
            title = "Uyku Sessizliği Bitişi",
            initialMinutes = uiState.prefs.sleepEndMinute,
            onDismiss = { showSleepEndPicker = false },
            onConfirm = { newEnd ->
                onSetSleepWindow(uiState.prefs.sleepStartMinute, newEnd)
                showSleepEndPicker = false
            }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Verileri temizlemek istiyor musun?") },
            text = { Text("Kaydettiğin tüm egzersiz ve farkındalık geçmişi bu cihazdan kalıcı olarak silinecek.") },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAllLogs()
                        showClearConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Temizle")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Vazgeç")
                }
            }
        )
    }
}

@Composable
private fun ScheduleCard(
    schedule: ReminderScheduleEntity,
    onClick: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("schedule_card_${schedule.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                tint = if (schedule.isEnabled) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = schedule.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${formatDaysMask(schedule.daysMask)} • ${formatMinutesToTime(schedule.startMinute)}–${formatMinutesToTime(schedule.endMinute)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Her ${schedule.intervalMinutes} dk • ${InterventionMethod.fromKey(schedule.interventionMethod).shortTitle}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Switch(
                checked = schedule.isEnabled,
                onCheckedChange = onToggle
            )
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Programı sil",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScheduleEditorDialog(
    initial: ReminderScheduleEntity,
    onDismiss: () -> Unit,
    onSave: (ReminderScheduleEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial.title) }
    var daysMask by remember { mutableIntStateOf(initial.daysMask) }
    var startMin by remember { mutableIntStateOf(initial.startMinute) }
    var endMin by remember { mutableIntStateOf(initial.endMinute) }
    var intervalMin by remember { mutableIntStateOf(initial.intervalMinutes) }
    var method by remember { mutableStateOf(InterventionMethod.fromKey(initial.interventionMethod)) }
    var sound by remember { mutableStateOf(initial.soundEnabled) }
    var vibrate by remember { mutableStateOf(initial.vibrationEnabled) }
    var pickingStart by remember { mutableStateOf(false) }
    var pickingEnd by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial.id == 0L) "Yeni Program" else "Programı Düzenle",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 32) title = it },
                    label = { Text("Program adı") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Günler", style = MaterialTheme.typography.labelMedium)
                DayMaskSelector(mask = daysMask, onMaskChange = { daysMask = it })
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { pickingStart = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(formatMinutesToTime(startMin))
                    }
                    OutlinedButton(
                        onClick = { pickingEnd = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(formatMinutesToTime(endMin))
                    }
                }
                Column {
                    Text(
                        text = "Sıklık: Her $intervalMin dakikada",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Slider(
                        value = intervalMin.toFloat(),
                        onValueChange = { intervalMin = ((it / 5f).roundToInt() * 5).coerceIn(10, 120) },
                        valueRange = 10f..120f
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    InterventionMethod.entries.forEach { m ->
                        FilterChip(
                            selected = method == m,
                            onClick = { method = m },
                            label = { Text(m.shortTitle, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Sesli Uyarı", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = sound, onCheckedChange = { sound = it })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Titreşim", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = vibrate, onCheckedChange = { vibrate = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            title = title.trim().ifEmpty { "Odak Programı" },
                            daysMask = daysMask,
                            startMinute = startMin,
                            endMinute = endMin,
                            intervalMinutes = intervalMin,
                            interventionMethod = method.name,
                            soundEnabled = sound,
                            vibrationEnabled = vibrate
                        )
                    )
                }
            ) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal")
            }
        }
    )

    if (pickingStart) {
        TimeMinutePickerDialog(
            title = "Başlangıç Saati",
            initialMinutes = startMin,
            onDismiss = { pickingStart = false },
            onConfirm = {
                startMin = it
                pickingStart = false
            }
        )
    }
    if (pickingEnd) {
        TimeMinutePickerDialog(
            title = "Bitiş Saati",
            initialMinutes = endMin,
            onDismiss = { pickingEnd = false },
            onConfirm = {
                endMin = it
                pickingEnd = false
            }
        )
    }
}
