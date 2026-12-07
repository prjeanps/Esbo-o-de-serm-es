package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ScriptureGold
import com.example.ui.theme.SepiaPrimary
import com.example.util.NarratorPreset
import com.example.util.SermonNarrator

/**
 * Modern, accessible Audio Narrator control card for the sermon preview / pulpit screen.
 * Configured with calm, temperate male voice presets and intuitive playback actions.
 */
@Composable
fun PulpitAudioNarratorCard(
    narrator: SermonNarrator,
    modifier: Modifier = Modifier
) {
    var isSettingsExpanded by remember { mutableStateOf(false) }

    val currentSection = if (narrator.currentSectionIndex in narrator.sections.indices) {
        narrator.sections[narrator.currentSectionIndex]
    } else null

    val totalSections = narrator.sections.size

    // Pulsing wave animation when playing
    val infiniteTransition = rememberInfiniteTransition(label = "pulse_anim")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("pulpit_audio_narrator_card"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (narrator.isPlaying) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            1.5.dp,
            if (narrator.isPlaying) ScriptureGold else MaterialTheme.colorScheme.outlineVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (narrator.isPlaying) 4.dp else 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Top Row: Narrator Identity & Mode Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = if (narrator.isPlaying) ScriptureGold else MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        modifier = Modifier
                            .size(36.dp)
                            .scale(if (narrator.isPlaying) pulseScale else 1f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (narrator.isPlaying) Icons.Default.GraphicEq else Icons.Default.RecordVoiceOver,
                                contentDescription = "Narrador de Áudio",
                                tint = if (narrator.isPlaying) Color(0xFF2C1802) else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Leitura em Áudio",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = ScriptureGold.copy(alpha = 0.25f)
                            ) {
                                Text(
                                    text = "Voz Masculina",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SepiaPrimary,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Text(
                            text = if (narrator.isPlaying) "Narrador em reprodução contínua" else "Cadência temperada e calma para o púlpito",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                }

                // Settings Expander Button
                IconButton(
                    onClick = { isSettingsExpanded = !isSettingsExpanded },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (isSettingsExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.Tune,
                        contentDescription = "Configurar Tom e Voz",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Currently Reading Section Banner
            if (narrator.isPlaying || narrator.isPaused) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    border = BorderStroke(0.5.dp, ScriptureGold.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Headphones,
                                contentDescription = null,
                                tint = ScriptureGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = currentSection?.let { "${it.label}" } ?: "Iniciando leitura...",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (totalSections > 0 && narrator.currentSectionIndex >= 0) {
                            Text(
                                text = "${narrator.currentSectionIndex + 1} de $totalSections",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }

            // Playback Action Controls Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Previous Section Button
                IconButton(
                    onClick = { narrator.previous() },
                    enabled = narrator.currentSectionIndex > 0,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("narrator_prev_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "Seção Anterior",
                        tint = if (narrator.currentSectionIndex > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Primary Play / Pause Button
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    shadowElevation = 4.dp,
                    modifier = Modifier.size(54.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (narrator.isPlaying) {
                                narrator.pause()
                            } else if (narrator.isPaused) {
                                narrator.resume()
                            } else {
                                narrator.play()
                            }
                        },
                        modifier = Modifier
                            .size(54.dp)
                            .testTag("narrator_play_pause_button")
                    ) {
                        Icon(
                            imageVector = if (narrator.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (narrator.isPlaying) "Pausar Leitura" else "Iniciar Leitura Automática",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Stop Button
                IconButton(
                    onClick = { narrator.stop() },
                    enabled = narrator.isPlaying || narrator.isPaused,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("narrator_stop_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = "Parar Leitura",
                        tint = if (narrator.isPlaying || narrator.isPaused) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Next Section Button
                IconButton(
                    onClick = { narrator.next() },
                    enabled = narrator.currentSectionIndex < totalSections - 1,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("narrator_next_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Próxima Seção",
                        tint = if (narrator.currentSectionIndex < totalSections - 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                }
            }

            // Expandable Settings: Presets, Pitch (Timbre) and Speed (Cadência)
            AnimatedVisibility(
                visible = isSettingsExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "TOM E RITMO DO NARRADOR",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = ScriptureGold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Preset chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        NarratorPreset.values().forEach { preset ->
                            val isSelected = narrator.selectedPreset == preset
                            FilterChip(
                                selected = isSelected,
                                onClick = { narrator.applyPreset(preset) },
                                label = {
                                    Text(
                                        text = preset.label,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Cadence / Speed slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Speed, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Velocidade / Cadência:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Text(
                            text = String.format("%.2fx", narrator.speed),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Slider(
                        value = narrator.speed,
                        onValueChange = { narrator.setCustomSpeed(it) },
                        valueRange = 0.70f..1.30f,
                        steps = 5,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary
                        )
                    )

                    // Timbre / Pitch slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(16.dp), tint = ScriptureGold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Timbre da Voz (Grave / Calmo):", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Text(
                            text = when {
                                narrator.pitch <= 0.86f -> "Grave & Solene"
                                narrator.pitch <= 0.95f -> "Ponderado"
                                else -> "Médio / Claro"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ScriptureGold
                        )
                    }

                    Slider(
                        value = narrator.pitch,
                        onValueChange = { narrator.setCustomPitch(it) },
                        valueRange = 0.75f..1.15f,
                        steps = 4,
                        colors = SliderDefaults.colors(
                            thumbColor = ScriptureGold,
                            activeTrackColor = ScriptureGold
                        )
                    )

                    // Voice info tag
                    Text(
                        text = "Voz configurada: ${narrator.detectedVoiceName ?: "Narrador Padrão (pt-BR)"}",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
