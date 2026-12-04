package com.chemomate.app.ui.screens.report

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chemomate.app.ui.components.GradientButton
import com.chemomate.app.ui.theme.*
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScanScreen(
    onNavigateBack: () -> Unit,
    onReportSaved: (String) -> Unit,
    viewModel: ReportViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let { viewModel.onImageSelected(it, context) }
    }

    val documentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { viewModel.onDocumentSelected(it, context) }
    }

    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            cameraUri?.let { viewModel.onImageSelected(it, context) }
        }
    }

    fun launchCamera() {
        val file = File(context.cacheDir, "report_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        cameraUri = uri
        cameraLauncher.launch(uri)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) launchCamera()
    }

    fun requestCameraAndLaunch() {
        val hasPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPermission) launchCamera()
        else permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (uiState.step == ReportStep.RESULT) "Report Analysis" else "Scan Report",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (uiState.step == ReportStep.RESULT) viewModel.reset() else onNavigateBack()
                    }) {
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
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (uiState.step) {
                ReportStep.SELECT_IMAGE -> SelectImageStep(
                    reportType = uiState.reportType,
                    onReportTypeChange = viewModel::updateReportType,
                    onCameraClick = { requestCameraAndLaunch() },
                    onGalleryClick = {
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onDocumentClick = {
                        documentLauncher.launch(
                            arrayOf("application/pdf", "image/*", "application/msword",
                                "application/vnd.openxmlformats-officedocument.wordprocessingml.document")
                        )
                    }
                )

                ReportStep.ANALYZING -> AnalyzingStep()

                ReportStep.RESULT -> ResultStep(
                    sections = uiState.sections,
                    isProcessing = uiState.isProcessing,
                    onSave = { viewModel.saveReport(onReportSaved) },
                    onScanAnother = { viewModel.reset() }
                )
            }

            uiState.error?.let { error ->
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                ) {
                    Text(
                        text = error,
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = { viewModel.reset() }) {
                    Text("Try Again", fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SelectImageStep(
    reportType: String,
    onReportTypeChange: (String) -> Unit,
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onDocumentClick: () -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Upload your medical report",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            "We'll analyze it and explain the results in simple language",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))

        UploadOptionCard(
            icon = Icons.Default.CameraAlt,
            iconTint = Rose50,
            title = "Take a Photo",
            subtitle = "Capture report with camera",
            onClick = onCameraClick
        )
        Spacer(modifier = Modifier.height(12.dp))
        UploadOptionCard(
            icon = Icons.Default.PhotoLibrary,
            iconTint = Plum40,
            title = "Pick from Gallery",
            subtitle = "Select an existing image",
            onClick = onGalleryClick
        )
        Spacer(modifier = Modifier.height(12.dp))
        UploadOptionCard(
            icon = Icons.Default.Description,
            iconTint = Amber40,
            title = "Upload Document",
            subtitle = "PDF, JPEG, PNG, or Word documents",
            onClick = onDocumentClick
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text("Report Type", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("pathology", "radiology", "blood_work", "other").forEach { type ->
                FilterChip(
                    selected = reportType == type,
                    onClick = { onReportTypeChange(type) },
                    label = { Text(type.replace("_", " ").replaceFirstChar { it.uppercase() }) },
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }
    }
}

@Composable
private fun AnalyzingStep() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 80.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(56.dp),
            strokeWidth = 4.dp,
            color = Rose50,
            trackColor = Rose90
        )
        Spacer(modifier = Modifier.height(28.dp))
        Text(
            "Analyzing your report...",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Our AI is reading and simplifying your\nmedical report. This may take a moment.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ResultStep(
    sections: List<ReportSection>,
    isProcessing: Boolean,
    onSave: () -> Unit,
    onScanAnother: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Spacer(modifier = Modifier.height(8.dp))

        sections.forEachIndexed { index, section ->
            AnimatedVisibility(visible = true, enter = fadeIn()) {
                SectionCard(
                    section = section,
                    sectionIndex = index
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        Spacer(modifier = Modifier.height(8.dp))

        GradientButton(
            text = "Save Report",
            onClick = onSave,
            modifier = Modifier.fillMaxWidth(),
            enabled = !isProcessing,
            isLoading = isProcessing,
            gradientColors = listOf(GradientRoseStart, GradientRoseEnd)
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = onScanAnother,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Scan Another Report", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun SectionCard(section: ReportSection, sectionIndex: Int) {
    val (icon, accentColor, bgColor) = when {
        section.title.contains("Summary", ignoreCase = true) ->
            Triple(Icons.Outlined.Summarize, Rose50, Rose95)
        section.title.contains("Finding", ignoreCase = true) ->
            Triple(Icons.Outlined.Biotech, Plum40, Plum90)
        section.title.contains("Means", ignoreCase = true) ->
            Triple(Icons.Outlined.Lightbulb, Amber40, Amber90)
        section.title.contains("Question", ignoreCase = true) ->
            Triple(Icons.Outlined.QuestionAnswer, AlertInfo, Color(0xFFE3F2FD))
        section.title.contains("Disclaimer", ignoreCase = true) ->
            Triple(Icons.Outlined.Info, MaterialTheme.colorScheme.outline, MaterialTheme.colorScheme.surfaceVariant)
        else ->
            Triple(Icons.Outlined.Article, Rose50, Rose95)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(bgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = accentColor)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    section.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            HorizontalDivider(
                color = bgColor,
                thickness = 1.5.dp
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                section.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 22.sp
            )
        }
    }
}

@Composable
private fun UploadOptionCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(26.dp), tint = iconTint)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
