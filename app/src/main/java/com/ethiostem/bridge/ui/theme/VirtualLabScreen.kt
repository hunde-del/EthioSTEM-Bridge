package com.ethiostem.bridge.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VirtualLabScreen(modifier: Modifier = Modifier) {
    var selectedLabIndex by remember { mutableIntStateOf(0) }
    val labTitles = listOf("Physics (Ohm's Law)", "Chemistry (pH Lab)")

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Science,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Virtual STEM Labs",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                labTitles.forEachIndexed { index, label ->
                    SegmentedButton(
                        selected = selectedLabIndex == index,
                        onClick = { selectedLabIndex = index },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = labTitles.size)
                    ) {
                        Text(label, maxLines = 1)
                    }
                }
            }

            if (selectedLabIndex == 0) {
                PhysicsCircuitLabCard(modifier = Modifier.padding(bottom = 24.dp))
            } else {
                ChemistryPhLabCard(modifier = Modifier.padding(bottom = 24.dp))
            }
        }
    }
}
