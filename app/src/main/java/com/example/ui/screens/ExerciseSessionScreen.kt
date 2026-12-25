package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.HapticHelper
import com.example.audio.VoiceGuideEngine
import com.example.data.BreathPhase
import com.example.data.FocusExercise
import com.example.data.formatDurationMMSS
import com.example.ui.components.LocalArtImage
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LoraSerifFamily
import kotlinx.coroutines.delay

@Composable
fun ExerciseSessionScreen(
    exercise: FocusExercise,
    initialVoiceEnabled: Boolean,
    voiceEngine: VoiceGuideEngine,
    onComplete: (durationSeconds: Int, rating: Int?) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val accentColor = if (exercise.isSleepRoutine) {
        MaterialTheme.colorScheme.tertiary
    } else {
        MaterialTheme.colorScheme.primary
    }

    var stepIndex by remember(exercise.id) { mutableIntStateOf(0) }
    var stepSecondsLeft by remember(exercise.id) { mutableIntStateOf(exercise.steps.first().durationSeconds) }
    var elapsedTotal by remember(exercise.id) { mutableIntStateOf(0) }
    var isPaused by remember(exercise.id) { mutableStateOf(false) }
    var isFinished by remember(exercise.id) { mutableStateOf(false) }
    var voiceEnabled by remember(exercise.id) { mutableStateOf(initialVoiceEnabled) }
    var selectedRating by remember(exercise.id) { mutableIntStateOf(4) }

    val currentStep = exercise.steps.getOrNull(stepIndex) ?: exercise.steps.last()

    BackHandler {
        voiceEngine.stop()
        onClose()
    }

    DisposableEffect(Unit) {
        onDispose {
            voiceEngine.stop()
        }
    }

    // Voice & gentle haptic cue on step change
    LaunchedEffect(stepIndex, isFinished, voiceEnabled) {
        if (!isFinished) {
            HapticHelper.gentlePulse(context, 45L, 70)
            if (voiceEnabled) {
                voiceEngine.speak("${currentStep.title}. ${currentStep.instruction}")
            }
        }
    }

    // Countdown loop
    LaunchedEffect(stepIndex, isPaused, isFinished) {
        if (isPaused || isFinished) return@LaunchedEffect
        while (stepSecondsLeft > 0) {
            delay(1000L)
            stepSecondsLeft--
            elapsedTotal++
        }
        if (stepIndex < exercise.steps.lastIndex) {
            stepIndex++
            stepSecondsLeft = exercise.steps[stepIndex].durationSeconds
        } else {
            isFinished = true
            voiceEngine.stop()
            HapticHelper.gentlePulse(context, 120L, 100)
        }
    }

    val breathTarget = when (currentStep.breathPhase) {
        BreathPhase.INHALE -> 1.0f
        BreathPhase.HOLD -> 1.0f
        BreathPhase.EXHALE -> 0.56f
        BreathPhase.REST -> 0.56f
        null -> {
            val stepFrac = 1f - (stepSecondsLeft.toFloat() / currentStep.durationSeconds.coerceAtLeast(1))
            0.72f + 0.16f * kotlin.math.sin(stepFrac * Math.PI).toFloat()
        }
    }
    val animDuration = if (currentStep.breathPhase != null) {
        (currentStep.durationSeconds * 900).coerceIn(600, 4500)
    } else 900

    val orbScale by animateFloatAsState(
        targetValue = if (isFinished) 0.85f else breathTarget,
        animationSpec = tween(durationMillis = animDuration, easing = FastOutSlowInEasing),
        label = "breath_orb_scale"
    )

    val overallProgress = if (isFinished) 1f else {
        (elapsedTotal.toFloat() / exercise.totalSeconds.coerceAtLeast(1)).coerceIn(0f, 1f)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LocalArtImage(
            resId = if (exercise.isSleepRoutine) R.drawable.img_sleep_night_1798210295056
            else R.drawable.img_focus_ripple_1798210295286,
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.28f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.background.copy(alpha = 0.72f),
                            MaterialTheme.colorScheme.background.copy(alpha = 0.88f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = {
                        voiceEngine.stop()
                        onClose()
                    },
                    modifier = Modifier.testTag("session_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Egzersizden çık",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(
                        text = exercise.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (isFinished) "Tamamlandı" else "Adım ${stepIndex + 1} / ${exercise.steps.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = {
                        voiceEnabled = !voiceEnabled
                        if (!voiceEnabled) voiceEngine.stop()
                    },
                    modifier = Modifier.testTag("session_voice_toggle")
                ) {
                    Icon(
                        imageVector = if (voiceEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                        contentDescription = if (voiceEnabled) "Sesli yönlendirmeyi kapat" else "Sesli yönlendirmeyi aç",
                        tint = if (voiceEnabled) accentColor else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { overallProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(50)),
                color = accentColor,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )

            Spacer(modifier = Modifier.weight(1f))

            if (!isFinished) {
                // Animated Breathing / Focus Canvas Ring
                Box(
                    modifier = Modifier.size(240.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    val stepProgress = 1f - (stepSecondsLeft.toFloat() / currentStep.durationSeconds.coerceAtLeast(1))

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val maxRadius = size.minDimension / 2f - 12.dp.toPx()

                        // Outer progress arc
                        drawArc(
                            color = trackColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(center.x - maxRadius, center.y - maxRadius),
                            size = Size(maxRadius * 2, maxRadius * 2),
                            style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = accentColor,
                            startAngle = -90f,
                            sweepAngle = 360f * stepProgress.coerceIn(0f, 1f),
                            useCenter = false,
                            topLeft = Offset(center.x - maxRadius, center.y - maxRadius),
                            size = Size(maxRadius * 2, maxRadius * 2),
                            style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                        )

                        // Soft breathing halo
                        val haloR = maxRadius * 0.85f * orbScale
                        drawCircle(
                            color = accentColor.copy(alpha = 0.14f),
                            radius = haloR,
                            center = center
                        )
                        drawCircle(
                            color = accentColor.copy(alpha = 0.28f),
                            radius = haloR * 0.78f,
                            center = center
                        )
                        drawCircle(
                            color = accentColor.copy(alpha = 0.18f),
                            radius = haloR * 0.78f,
                            center = center,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = formatDurationMMSS(stepSecondsLeft),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        currentStep.breathPhase?.let { phase ->
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = phase.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = accentColor
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(34.dp))

                Text(
                    text = currentStep.title,
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = currentStep.instruction,
                    style = MaterialTheme.typography.bodyLarge.copy(fontFamily = LoraSerifFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Spacer(modifier = Modifier.weight(1f))

                // Controls row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 18.dp)
                ) {
                    FilledTonalIconButton(
                        onClick = {
                            if (stepIndex < exercise.steps.lastIndex) {
                                stepIndex++
                                stepSecondsLeft = exercise.steps[stepIndex].durationSeconds
                            } else {
                                isFinished = true
                                voiceEngine.stop()
                            }
                        },
                        modifier = Modifier
                            .size(56.dp)
                            .testTag("session_next_step_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Sonraki adım"
                        )
                    }

                    Button(
                        onClick = { isPaused = !isPaused },
                        modifier = Modifier
                            .size(72.dp)
                            .testTag("session_pause_resume_button"),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accentColor,
                            contentColor = if (exercise.isSleepRoutine) MaterialTheme.colorScheme.onTertiary
                            else MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                            contentDescription = if (isPaused) "Devam et" else "Duraklat",
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            isFinished = true
                            voiceEngine.stop()
                        },
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("session_finish_early_button"),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text("Bitir")
                    }
                }
            } else {
                // Completion & Effectiveness Rating View
                Surface(
                    shape = CircleShape,
                    color = accentColor.copy(alpha = 0.16f),
                    modifier = Modifier.size(84.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Egzersiz tamamlandı",
                            tint = accentColor,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(22.dp))
                Text(
                    text = "Ana nazikçe döndün.",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Bu yöntemin senin için ne kadar yardımcı olduğunu puanlarsan, takip ekranında sana en uygun teknikleri öne çıkarabiliriz.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(26.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..5).forEach { star ->
                        IconButton(
                            onClick = { selectedRating = star },
                            modifier = Modifier.testTag("session_star_$star")
                        ) {
                            Icon(
                                imageVector = if (star <= selectedRating) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                contentDescription = "$star yıldız",
                                tint = if (star <= selectedRating) MaterialTheme.colorScheme.secondary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = when (selectedRating) {
                        1 -> "Bu sefer pek yardımcı olmadı"
                        2 -> "Biraz iyi geldi"
                        3 -> "Orta düzeyde faydalı"
                        4 -> "Oldukça işe yaradı"
                        else -> "Çok iyi geldi, ana net döndüm"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = {
                        onComplete(elapsedTotal.coerceAtLeast(10), selectedRating)
                        onClose()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("session_save_complete_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = if (exercise.isSleepRoutine) MaterialTheme.colorScheme.onTertiary
                        else MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Kaydet ve Kapat")
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}
