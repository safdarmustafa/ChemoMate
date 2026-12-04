package com.chemomate.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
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

    if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                MaterialTheme.colorScheme.background
                            )
                        )
                    )
                    .padding(horizontal = 20.dp)
                    .padding(top = 48.dp, bottom = 12.dp)
            ) {
                Column {
                    Text(greeting, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        uiState.profile?.name?.ifBlank { "Warrior" } ?: "Warrior",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )
                    uiState.profile?.let { profile ->
                        if (profile.cancerType.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatusChip(profile.cancerType, Rose50)
                                if (profile.cancerStage.isNotBlank()) StatusChip(profile.cancerStage, Plum40)
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Emergency SOS Card
                Card(
                    onClick = { IntentUtils.callEmergency(context) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(Color(0xFFD32F2F), Color(0xFFB71C1C))))
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Emergency, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Emergency SOS", color = Color.White, fontWeight = FontWeight.Bold)
                                Text("Tap to call emergency", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
                            }
                            Icon(Icons.Default.Call, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                // Daily Tip Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(GradientRoseStart, GradientPlumEnd)))
                            .padding(18.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Lightbulb, contentDescription = null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Tip of the Day", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(dailyTip, color = Color.White, style = MaterialTheme.typography.bodyMedium, lineHeight = 20.sp)
                        }
                    }
                }

                // Quick Actions
                Text("Quick Actions", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleSmall)

                data class QuickAction(val title: String, val icon: ImageVector, val color: Color, val onClick: () -> Unit)
                val actions = listOf(
                    QuickAction("Log Symptoms", Icons.Default.EditNote, Rose50, onNavigateToSymptomLog),
                    QuickAction("Scan Report", Icons.Default.DocumentScanner, Plum40, onNavigateToReportScan),
                    QuickAction("Timeline", Icons.Default.CalendarMonth, Amber40, onNavigateToTimeline),
                    QuickAction("History", Icons.Default.BarChart, Color(0xFF26A69A), onNavigateToSymptomHistory),
                    QuickAction("Find Hospital", Icons.Default.LocalHospital, Rose50) { IntentUtils.openHospitalFinder(context) }
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(actions) { action ->
                        Card(
                            onClick = action.onClick,
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp).width(80.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier.size(40.dp).clip(CircleShape).background(action.color.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(action.icon, contentDescription = null, tint = action.color, modifier = Modifier.size(20.dp))
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(action.title, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium, lineHeight = 14.sp)
                            }
                        }
                    }
                }

                // Upcoming treatments
                if (uiState.upcomingTreatments.isNotEmpty()) {
                    SectionHeader(title = "Upcoming", action = "See all", onAction = onNavigateToTimeline)
                    uiState.upcomingTreatments.forEach { event ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(44.dp).clip(CircleShape).background(Amber40.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.MedicalServices, contentDescription = null, tint = Amber40, modifier = Modifier.size(22.dp))
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(event.title, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(event.date)),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Recent symptoms
                if (uiState.recentSymptoms.isNotEmpty()) {
                    SectionHeader(title = "Recent Symptoms", action = "See all", onAction = onNavigateToSymptomHistory)
                    uiState.recentSymptoms.forEach { symptom ->
                        val moodColor = when (symptom.mood) {
                            "good" -> MoodGood; "okay" -> MoodOkay; "low" -> MoodLow; else -> MoodBad
                        }
                        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(44.dp).clip(CircleShape).background(moodColor.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${symptom.painLevel}", fontWeight = FontWeight.Bold, color = moodColor, fontSize = 16.sp)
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
