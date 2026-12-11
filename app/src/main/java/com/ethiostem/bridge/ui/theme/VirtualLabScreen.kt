package com.ethiostem.bridge.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

sealed class LabNavState {
    object LabHub : LabNavState()
    data class LabDetail(val labId: String, val title: String) : LabNavState()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VirtualLabScreen(modifier: Modifier = Modifier) {
    var navState by remember { mutableStateOf<LabNavState>(LabNavState.LabHub) }

    // Android system back button support
    BackHandler(enabled = navState !is LabNavState.LabHub) {
        navState = LabNavState.LabHub
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (navState !is LabNavState.LabHub) {
                            IconButton(onClick = { navState = LabNavState.LabHub }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Labs")
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Default.Science,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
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
                            fontWeight = FontWeight.Bold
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
                    // LEVEL 1: VIRTUAL LAB CATEGORIES HUB PAGE
                    is LabNavState.LabHub -> {
                        LabCategoryHubPage(
                            onSelectLab = { labId, title ->
                                navState = LabNavState.LabDetail(labId, title)
                            }
                        )
                    }

                    // LEVEL 2: SPECIFIC INTERACTIVE LAB PAGE
                    is LabNavState.LabDetail -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            when (state.labId) {
                                "physics_ohm" -> PhysicsCircuitLabCard(modifier = Modifier.padding(bottom = 24.dp))
                                "chemistry_ph" -> ChemistryPhLabCard(modifier = Modifier.padding(bottom = 24.dp))
                                else -> BiologyCellExplorerLabCard(modifier = Modifier.padding(bottom = 24.dp))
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
    val labs = listOf(
        Triple("physics_ohm", "⚡ Physics: Ohm's Law Circuit", "Interactive circuit simulator with electron flow, voltage & resistance controls."),
        Triple("chemistry_ph", "🧪 Chemistry: Acid-Base pH Scale", "Real-time pH scale (0–14) beaker indicator with acid/base classification."),
        Triple("biology_cell", "🧬 Biology: Cell Organelles Explorer", "Interactive plant & animal cell organelles with bilingual functions.")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Interactive 2D Science Simulations",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Select a lab category below to perform experiments offline without physical equipment.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                )
            }
        }

        Text(
            text = "Select a Virtual Lab to Experiment:",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        labs.forEach { (labId, title, description) ->
            ElevatedCard(
                onClick = { onSelectLab(labId, title) },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Open Lab",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
