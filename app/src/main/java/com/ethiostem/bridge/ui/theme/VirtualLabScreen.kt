package com.ethiostem.bridge.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ethiostem.bridge.ui.theme.*

sealed class LabNavState {
    object LabHub : LabNavState()
    data class LabDetail(val labId: String, val title: String) : LabNavState()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VirtualLabScreen(modifier: Modifier = Modifier) {
    var navState by remember { mutableStateOf<LabNavState>(LabNavState.LabHub) }

    // System back button handling
    BackHandler(enabled = navState !is LabNavState.LabHub) {
        navState = LabNavState.LabHub
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = WarmIvoryBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = WarmIvoryBackground),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (navState !is LabNavState.LabHub) {
                            IconButton(onClick = { navState = LabNavState.LabHub }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Labs", tint = DarkPlumText)
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Default.Science,
                                contentDescription = null,
                                tint = VioletPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }

                        val titleText = when (val state = navState) {
                            is LabNavState.LabHub -> "Virtual STEM Labs"
                            is LabNavState.LabDetail -> state.title
                        }
                        Text(
                            text = titleText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = DarkPlumText
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            AnimatedContent(
                targetState = navState,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "lab_page_transition"
            ) { state ->
                when (state) {
                    // LEVEL 1: LAB CATEGORIES HUB PAGE
                    is LabNavState.LabHub -> {
                        LabCategoryHubPage(
                            onSelectLab = { labId, title ->
                                navState = LabNavState.LabDetail(labId, title)
                            }
                        )
                    }

                    // LEVEL 2: SPECIFIC INTERACTIVE LAB SIMULATION
                    is LabNavState.LabDetail -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Spacer(modifier = Modifier.height(12.dp))
                            when (state.labId) {
                                "physics_ohm" -> PhysicsCircuitLabCard(modifier = Modifier.padding(bottom = 32.dp))
                                "chemistry_ph" -> ChemistryPhLabCard(modifier = Modifier.padding(bottom = 32.dp))
                                else -> BiologyCellExplorerLabCard(modifier = Modifier.padding(bottom = 32.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

// ================= LEVEL 1: LAB CATEGORY HUB PAGE =================
@Composable
private fun LabCategoryHubPage(
    onSelectLab: (String, String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Deep-plum intro panel
        Card(
            colors = CardDefaults.cardColors(containerColor = DeepPlumHero),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Surface(
                    color = CoralHighlight.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "INTERACTIVE SIMULATIONS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = CoralHighlight,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Virtual Science Labs",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Perform physics, chemistry, and biology experiments offline with real-time mathematical calculations.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        Text(
            text = "Select an Experiment:",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = DarkPlumText
        )

        // 1. Physics Tinted Card (Ohm's Law)
        Surface(
            onClick = { onSelectLab("physics_ohm", "Ohm's Law Circuit Lab") },
            color = LavenderSelected,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, VioletPrimary.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
        ) {
            Row(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Text(text = "⚡", style = MaterialTheme.typography.headlineMedium)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Ohm's Law",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = DarkPlumText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Circuit schematic, calculated current, voltage & resistance sliders.",
                            style = MaterialTheme.typography.bodySmall,
                            color = VioletPrimary
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Open Lab",
                    tint = VioletPrimary
                )
            }
        }

        // 2. Chemistry Tinted Card (Acid-Base pH Scale)
        Surface(
            onClick = { onSelectLab("chemistry_ph", "Acid-Base pH Scale Lab") },
            color = PeachSurface,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, PeachText.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
        ) {
            Row(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Text(text = "🧪", style = MaterialTheme.typography.headlineMedium)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Acid–base pH",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PeachText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "0–14 pH scale, liquid sample beaker, slider & sample presets.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PeachText
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Open Lab",
                    tint = PeachText
                )
            }
        }

        // 3. Biology Tinted Card (Cell Explorer)
        Surface(
            onClick = { onSelectLab("biology_cell", "Cell Organelles Explorer") },
            color = MintSurface,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MintText.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
        ) {
            Row(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Text(text = "🧬", style = MaterialTheme.typography.headlineMedium)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Cell explorer",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MintText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Animal & plant cell selector, interactive organelle diagram & explanations.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MintText
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Open Lab",
                    tint = MintText
                )
            }
        }
    }
}
