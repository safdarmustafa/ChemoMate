package com.chemomate.app.ui.screens.symptom

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chemomate.app.ui.components.GradientButton
import com.chemomate.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SymptomLogScreen(
    onNavigateBack: () -> Unit,
    viewModel: SymptomViewModel = hiltViewModel()
) {
    val state by viewModel.logState.collectAsStateWithLifecycle()

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) onNavigateBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Log Symptoms", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Pain level with visual indicator
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Pain Level", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.weight(1f))
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        state.painLevel >= 7 -> MoodBad.copy(alpha = 0.15f)
                                        state.painLevel >= 4 -> MoodLow.copy(alpha = 0.15f)
                                        else -> MoodGood.copy(alpha = 0.15f)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "${state.painLevel}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = when {
                                    state.painLevel >= 7 -> MoodBad
                                    state.painLevel >= 4 -> MoodLow
                                    else -> MoodGood
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Slider(
                        value = state.painLevel.toFloat(),
                        onValueChange = { viewModel.updatePainLevel(it.toInt()) },
                        valueRange = 0f..10f,
                        steps = 9,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("No pain", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Worst pain", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Symptoms chips
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    ChipRow("Nausea", state.nausea, listOf("None", "Mild", "Moderate", "Severe"), viewModel::updateNausea)
                    ChipRow("Fatigue", state.fatigue, listOf("None", "Mild", "Moderate", "Severe"), viewModel::updateFatigue)
                    ChipRow("Appetite", state.appetite, listOf("None", "Low", "Normal", "Good"), viewModel::updateAppetite)
                    ChipRow("Sleep", state.sleep, listOf("< 4h", "4-6h", "6-8h", "8h+"), viewModel::updateSleep)
                }
            }

            // Mood
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("How's your mood?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        MoodOption("Good", MoodGood, state.mood == "good") { viewModel.updateMood("good") }
                        MoodOption("Okay", MoodOkay, state.mood == "okay") { viewModel.updateMood("okay") }
                        MoodOption("Low", MoodLow, state.mood == "low") { viewModel.updateMood("low") }
                        MoodOption("Bad", MoodBad, state.mood == "bad") { viewModel.updateMood("bad") }
                    }
                }
            }

            // Notes
            OutlinedTextField(
                value = state.notes,
                onValueChange = viewModel::updateNotes,
                label = { Text("Notes (optional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                shape = RoundedCornerShape(14.dp)
            )

            GradientButton(
                text = "Save Symptoms",
                onClick = viewModel::saveSymptom,
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isLoading,
                isLoading = state.isLoading,
                gradientColors = listOf(GradientRoseStart, GradientRoseEnd)
            )

            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ChipRow(label: String, selected: Int, options: List<String>, onSelected: (Int) -> Unit) {
    Column {
        Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            options.forEachIndexed { index, option ->
                FilterChip(
                    selected = selected == index,
                    onClick = { onSelected(index) },
                    label = { Text(option, fontSize = 12.sp) },
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }
    }
}

@Composable
private fun MoodOption(label: String, color: androidx.compose.ui.graphics.Color, isSelected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = { Text(label) },
        shape = RoundedCornerShape(12.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = color.copy(alpha = 0.15f),
            selectedLabelColor = color
        )
    )
}
