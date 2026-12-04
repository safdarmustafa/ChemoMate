package com.chemomate.app.ui.screens.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chemomate.app.ui.components.GradientButton
import com.chemomate.app.ui.theme.*

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        // Step indicators
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            repeat(3) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            if (index <= state.currentStep)
                                Brush.linearGradient(listOf(GradientRoseStart, GradientRoseEnd))
                            else
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.outlineVariant,
                                        MaterialTheme.colorScheme.outlineVariant
                                    )
                                )
                        )
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        AnimatedContent(targetState = state.currentStep, label = "onboarding") { step ->
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                when (step) {
                    0 -> RoleSelectStep(
                        selectedRole = state.role,
                        onRoleSelected = viewModel::updateRole,
                        onNext = viewModel::nextStep
                    )
                    1 -> CancerInfoStep(
                        cancerType = state.cancerType,
                        cancerStage = state.cancerStage,
                        onTypeChanged = viewModel::updateCancerType,
                        onStageChanged = viewModel::updateCancerStage,
                        onNext = viewModel::nextStep,
                        onBack = viewModel::previousStep
                    )
                    2 -> TreatmentPlanStep(
                        hospital = state.hospital,
                        oncologistName = state.oncologistName,
                        treatmentProtocol = state.treatmentProtocol,
                        onHospitalChanged = viewModel::updateHospital,
                        onOncologistChanged = viewModel::updateOncologistName,
                        onProtocolChanged = viewModel::updateTreatmentProtocol,
                        isLoading = state.isLoading,
                        error = state.error,
                        onBack = viewModel::previousStep,
                        onFinish = { viewModel.saveProfile(onComplete) }
                    )
                }
            }
        }
    }
}

@Composable
private fun RoleSelectStep(
    selectedRole: String,
    onRoleSelected: (String) -> Unit,
    onNext: () -> Unit
) {
    Column {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(GradientRoseStart, GradientPlumEnd))),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text("Welcome!", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text(
            "How will you use ChemoMate?",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            onClick = { onRoleSelected("patient") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (selectedRole == "patient") MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface
            ),
            border = if (selectedRole == "patient") CardDefaults.outlinedCardBorder() else null
        ) {
            Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(52.dp).clip(CircleShape)
                        .background(Rose50.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = Rose50, modifier = Modifier.size(28.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("I'm a Patient", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Track my symptoms, treatments & reports", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            onClick = { onRoleSelected("caregiver") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (selectedRole == "caregiver") MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface
            ),
            border = if (selectedRole == "caregiver") CardDefaults.outlinedCardBorder() else null
        ) {
            Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(52.dp).clip(CircleShape)
                        .background(Plum40.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.People, contentDescription = null, tint = Plum40, modifier = Modifier.size(28.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("I'm a Caregiver", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Support my loved one's journey", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        GradientButton(text = "Continue", onClick = onNext, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun CancerInfoStep(
    cancerType: String,
    cancerStage: String,
    onTypeChanged: (String) -> Unit,
    onStageChanged: (String) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    val cancerTypes = listOf("Breast", "Lung", "Colon", "Gallbladder", "Liver", "Stomach", "Blood", "Prostate", "Other")
    val stages = listOf("Stage I", "Stage II", "Stage IIA", "Stage IIB", "Stage III", "Stage IV")

    Column {
        Text("Cancer Information", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text(
            "This helps personalize your experience",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text("Cancer Type", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            cancerTypes.forEach { type ->
                FilterChip(
                    selected = cancerType == type,
                    onClick = { onTypeChanged(type) },
                    label = { Text(type) },
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text("Stage", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            stages.forEach { stage ->
                FilterChip(
                    selected = cancerStage == stage,
                    onClick = { onStageChanged(stage) },
                    label = { Text(stage) },
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.weight(1f).height(54.dp),
                shape = RoundedCornerShape(16.dp)
            ) { Text("Back", fontWeight = FontWeight.SemiBold) }

            GradientButton(
                text = "Continue",
                onClick = onNext,
                modifier = Modifier.weight(1f),
                enabled = cancerType.isNotBlank()
            )
        }
    }
}

@Composable
private fun TreatmentPlanStep(
    hospital: String,
    oncologistName: String,
    treatmentProtocol: String,
    onHospitalChanged: (String) -> Unit,
    onOncologistChanged: (String) -> Unit,
    onProtocolChanged: (String) -> Unit,
    isLoading: Boolean,
    error: String?,
    onBack: () -> Unit,
    onFinish: () -> Unit
) {
    val protocols = listOf("FOLFOX", "Gemcitabine-Cisplatin", "AC-T", "CHOP", "R-CHOP", "Carboplatin", "Other")

    Column {
        Text("Treatment Details", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text(
            "Almost done! Tell us about your treatment",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(28.dp))

        OutlinedTextField(
            value = hospital,
            onValueChange = onHospitalChanged,
            label = { Text("Hospital Name") },
            leadingIcon = { Icon(Icons.Default.LocalHospital, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = oncologistName,
            onValueChange = onOncologistChanged,
            label = { Text("Oncologist Name") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text("Treatment Protocol", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            protocols.forEach { protocol ->
                FilterChip(
                    selected = treatmentProtocol == protocol,
                    onClick = { onProtocolChanged(protocol) },
                    label = { Text(protocol) },
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.weight(1f).height(54.dp),
                shape = RoundedCornerShape(16.dp)
            ) { Text("Back", fontWeight = FontWeight.SemiBold) }

            GradientButton(
                text = "Get Started",
                onClick = onFinish,
                modifier = Modifier.weight(1f),
                enabled = !isLoading,
                isLoading = isLoading,
                gradientColors = listOf(GradientRoseStart, GradientPlumEnd)
            )
        }

        error?.let {
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Text(
                    text = it,
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
