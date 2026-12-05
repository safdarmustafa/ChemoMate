package com.chemomate.app.ui.screens.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chemomate.app.ui.components.SectionHeader
import com.chemomate.app.ui.components.StatusChip
import com.chemomate.app.ui.theme.*
import com.chemomate.app.util.DailyTips
import com.chemomate.app.util.IntentUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToSymptomLog: () -> Unit,
    onNavigateToSymptomHistory: () -> Unit,
    onNavigateToTimeline: () -> Unit,
    onNavigateToReportScan: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val dailyTip = remember { DailyTips.getTodaysTip() }
    val greeting = remember {
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Good Morning"
            hour < 17 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Rose50)
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Header with gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Rose50.copy(alpha = 0.1f),
                                Plum40.copy(alpha = 0.03f),
                                MaterialTheme.colorScheme.background
                            )
                        )
                    )
                    .padding(horizontal = 20.dp)
                    .padding(top = 48.dp, bottom = 16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(greeting, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            uiState.profile?.name?.ifBlank { "Warrior" } ?: "Warrior",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp
                        )
                        uiState.profile?.let { profile ->
                            if (profile.cancerType.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    StatusChip(profile.cancerType, Rose50)
                                    if (profile.cancerStage.isNotBlank()) StatusChip(profile.cancerStage, Plum40)
                                }
                            }
                        }
                    }
                    // SOS button
                    FilledIconButton(
                        onClick = { IntentUtils.callEmergency(context) },
                        modifier = Modifier.size(48.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xFFD32F2F), contentColor = Color.White)
                    ) {
                        Icon(Icons.Default.Emergency, contentDescription = "Emergency SOS", modifier = Modifier.size(24.dp))
                    }
                }
            }

            AnimatedVisibility(
                visible = visible,
                enter = slideInVertically(initialOffsetY = { 40 }, animationSpec = tween(400)) + fadeIn(tween(400))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // Daily Tip Card with shadow
                    Card(
                        modifier = Modifier.fillMaxWidth().shadow(12.dp, RoundedCornerShape(22.dp)),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.linearGradient(listOf(GradientRoseStart, GradientPlumEnd)))
                                .padding(20.dp)
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier.size(28.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Lightbulb, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Tip of the Day", color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(dailyTip, color = Color.White, style = MaterialTheme.typography.bodyLarge, lineHeight = 22.sp)
                            }
                        }
                    }

                    // Quick Stats Row
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        val lastMood = uiState.recentSymptoms.firstOrNull()?.mood ?: "---"
                        val moodColor = when (lastMood) { "good" -> MoodGood; "okay" -> MoodOkay; "low" -> MoodLow; "bad" -> MoodBad; else -> MaterialTheme.colorScheme.outline }
                        val nextTreatment = uiState.upcomingTreatments.firstOrNull()

                        StatMiniCard("Mood", lastMood.replaceFirstChar { it.uppercase() }, moodColor, Icons.Default.SentimentSatisfied, Modifier.weight(1f))
                        StatMiniCard(
                            "Next Appt",
                            nextTreatment?.let { SimpleDateFormat("MMM dd", Locale.getDefault()).format(Date(it.date)) } ?: "None",
                            Amber40, Icons.Default.CalendarMonth, Modifier.weight(1f)
                        )
                        StatMiniCard("Symptoms", "${uiState.recentSymptoms.size}", Plum40, Icons.Default.BarChart, Modifier.weight(1f))
                    }

                    // Quick Actions
                    Text("Quick Actions", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)

                    data class QuickAction(val title: String, val icon: ImageVector, val color: Color, val onClick: () -> Unit)
                    val actions = listOf(
                        QuickAction("Log\nSymptoms", Icons.Default.EditNote, Rose50, onNavigateToSymptomLog),
                        QuickAction("Scan\nReport", Icons.Default.DocumentScanner, Plum40, onNavigateToReportScan),
                        QuickAction("Treatment\nTimeline", Icons.Default.CalendarMonth, Amber40, onNavigateToTimeline),
                        QuickAction("Symptom\nHistory", Icons.Default.BarChart, Color(0xFF26A69A), onNavigateToSymptomHistory),
                        QuickAction("Find\nHospital", Icons.Default.LocalHospital, Rose50) { IntentUtils.openHospitalFinder(context) }
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        itemsIndexed(actions) { index, action ->
                            val delay = index * 60
                            var itemVisible by remember { mutableStateOf(false) }
                            LaunchedEffect(Unit) {
                                kotlinx.coroutines.delay(delay.toLong())
                                itemVisible = true
                            }
                            AnimatedVisibility(
                                visible = itemVisible,
                                enter = scaleIn(initialScale = 0.8f, animationSpec = tween(300)) + fadeIn(tween(300))
                            ) {
                                Card(
                                    onClick = action.onClick,
                                    modifier = Modifier.width(100.dp).shadow(4.dp, RoundedCornerShape(18.dp)),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier.size(44.dp).clip(CircleShape).background(action.color.copy(alpha = 0.12f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(action.icon, contentDescription = null, tint = action.color, modifier = Modifier.size(22.dp))
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            action.title,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            textAlign = TextAlign.Center,
                                            lineHeight = 14.sp,
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Upcoming treatments
                    if (uiState.upcomingTreatments.isNotEmpty()) {
                        SectionHeader(title = "Upcoming Treatments", action = "See all", onAction = onNavigateToTimeline)
                        uiState.upcomingTreatments.forEach { event ->
                            Card(
                                modifier = Modifier.fillMaxWidth().shadow(3.dp, RoundedCornerShape(18.dp)),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(
                                            Brush.linearGradient(listOf(Amber40.copy(alpha = 0.15f), Amber40.copy(alpha = 0.05f)))
                                        ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.MedicalServices, contentDescription = null, tint = Amber40, modifier = Modifier.size(24.dp))
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(event.title, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            SimpleDateFormat("EEEE, MMM dd", Locale.getDefault()).format(Date(event.date)),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.outlineVariant)
                                }
                            }
                        }
                    }

                    // Recent symptoms
                    if (uiState.recentSymptoms.isNotEmpty()) {
                        SectionHeader(title = "Recent Symptoms", action = "See all", onAction = onNavigateToSymptomHistory)
                        uiState.recentSymptoms.forEach { symptom ->
                            val moodColor = when (symptom.mood) { "good" -> MoodGood; "okay" -> MoodOkay; "low" -> MoodLow; else -> MoodBad }
                            Card(
                                modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(18.dp)),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(moodColor.copy(alpha = 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("${symptom.painLevel}", fontWeight = FontWeight.Bold, color = moodColor, fontSize = 18.sp)
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Pain ${symptom.painLevel}/10", fontWeight = FontWeight.SemiBold)
                                        Text(
                                            SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault()).format(Date(symptom.timestamp)),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    StatusChip(symptom.mood.replaceFirstChar { it.uppercase() }, moodColor)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun StatMiniCard(label: String, value: String, color: Color, icon: ImageVector, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.shadow(3.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
