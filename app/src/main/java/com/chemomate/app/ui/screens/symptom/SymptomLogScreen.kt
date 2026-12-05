package com.chemomate.app.ui.screens.symptom

import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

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
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(initialOffsetY = { 30 }, animationSpec = tween(400)) + fadeIn(tween(400))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(modifier = Modifier.height(4.dp))

                // Pain level
                Card(
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.shadow(4.dp, RoundedCornerShape(22.dp)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Pain Level", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.weight(1f))
                            val painColor = when {
                                state.painLevel >= 7 -> MoodBad
                                state.painLevel >= 4 -> MoodLow
                                else -> MoodGood
                            }
                            Box(
                                modifier = Modifier.size(48.dp).clip(CircleShape).background(painColor.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${state.painLevel}", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = painColor)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Slider(
                            value = state.painLevel.toFloat(),
                            onValueChange = { viewModel.updatePainLevel(it.toInt()) },
                            valueRange = 0f..10f,
                            steps = 9,
                            colors = SliderDefaults.colors(
                                thumbColor = Rose50,
                                activeTrackColor = Rose50,
                                activeTickColor = Color.Transparent,
                                inactiveTickColor = Color.Transparent
                            )
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("No pain", style = MaterialTheme.typography.labelSmall, color = MoodGood)
                            Text("Worst pain", style = MaterialTheme.typography.labelSmall, color = MoodBad)
                        }
                    }
                }

                // Symptoms chips
                Card(
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.shadow(4.dp, RoundedCornerShape(22.dp)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        ChipRow("Nausea", state.nausea, listOf("None", "Mild", "Moderate", "Severe"), Rose50, viewModel::updateNausea)
                        ChipRow("Fatigue", state.fatigue, listOf("None", "Mild", "Moderate", "Severe"), Plum40, viewModel::updateFatigue)
                        ChipRow("Appetite", state.appetite, listOf("None", "Low", "Normal", "Good"), Amber40, viewModel::updateAppetite)
                        ChipRow("Sleep", state.sleep, listOf("< 4h", "4-6h", "6-8h", "8h+"), Color(0xFF26A69A), viewModel::updateSleep)
                    }
                }

                // Mood
                Card(
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.shadow(4.dp, RoundedCornerShape(22.dp)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("How's your mood?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MoodOption("Great", MoodGood, state.mood == "good", Modifier.weight(1f)) { viewModel.updateMood("good") }
                            MoodOption("Okay", MoodOkay, state.mood == "okay", Modifier.weight(1f)) { viewModel.updateMood("okay") }
                            MoodOption("Low", MoodLow, state.mood == "low", Modifier.weight(1f)) { viewModel.updateMood("low") }
                            MoodOption("Tough", MoodBad, state.mood == "bad", Modifier.weight(1f)) { viewModel.updateMood("bad") }
                        }
                    }
                }

                // Notes
                OutlinedTextField(
                    value = state.notes,
                    onValueChange = viewModel::updateNotes,
                    label = { Text("Additional notes (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Rose50, focusedLabelColor = Rose50)
                )

                GradientButton(
                    text = "Save Symptoms",
                    onClick = viewModel::saveSymptom,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isLoading,
                    isLoading = state.isLoading,
                    gradientColors = listOf(GradientRoseStart, GradientPlumEnd)
                )

                state.error?.let {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Text(it, modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodySmall)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ChipRow(label: String, selected: Int, options: List<String>, accentColor: Color, onSelected: (Int) -> Unit) {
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
                    shape = RoundedCornerShape(14.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accentColor.copy(alpha = 0.12f),
                        selectedLabelColor = accentColor
                    )
                )
            }
        }
    }
}

@Composable
private fun MoodOption(label: String, color: Color, isSelected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = { Text(label, fontSize = 13.sp, fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal) },
        shape = RoundedCornerShape(14.dp),
        modifier = modifier,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = color.copy(alpha = 0.15f),
            selectedLabelColor = color
        )
    )
}
