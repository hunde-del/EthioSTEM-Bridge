package com.ethiostem.bridge.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale

@Composable
fun ChemistryPhLabCard(modifier: Modifier = Modifier) {
    var phValue by remember { mutableFloatStateOf(7.0f) }

    val solutionColor by animateColorAsState(
        targetValue = when {
            phValue < 3.0f -> Color(0xFFE53935) // Strong Acid (Red)
            phValue < 6.5f -> Color(0xFFFFB300) // Weak Acid (Amber)
            phValue <= 7.5f -> Color(0xFF43A047) // Neutral (Green)
            phValue <= 11.0f -> Color(0xFF1E88E5) // Weak Base (Blue)
            else -> Color(0xFF8E24AA) // Strong Base (Purple)
        },
        label = "phColor"
    )

    val (classificationEn, classificationAm, classificationOm) = when {
        phValue < 6.5f -> Triple(
            "Acidic Solution (High H⁺ ions) — e.g., Lemon Juice, HCl",
            "አሲዳማ ውህድ (ከፍተኛ H⁺ አዮኖች) — ለምሳሌ፡ የሎሚ ጭማቂ፣ HCl",
            "Bulbulamii Asidii (Ayoonii H⁺ olaanaa) — fkn: Cuunfaa Loomii, HCl"
        )
        phValue <= 7.5f -> Triple(
            "Neutral Solution (Balanced H⁺ & OH⁻) — e.g., Pure Water",
            "ገለልተኛ ውህድ (የተመጣጠነ H⁺ እና OH⁻) — ለምሳሌ፡ ንጹህ ውሃ",
            "Bulbulamii Walaba/Neutral (H⁺ fi OH⁻ walqixa) — fkn: Bishaan Qulqulluu"
        )
        else -> Triple(
            "Basic / Alkaline Solution (High OH⁻ ions) — e.g., Soap, NaOH",
            "ቤዛዊ ውህድ (ከፍተኛ OH⁻ አዮኖች) — ለምሳሌ፡ ሳሙና፣ NaOH",
            "Bulbulamii Beezii/Alkaalaayinii (Ayoonii OH⁻ olaanaa) — fkn: Saamunaa, NaOH"
        )
    }

    ElevatedCard(
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Chemistry Lab: Acid-Base pH Indicator",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            // Live Beaker Indicator Box
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .background(solutionColor, RoundedCornerShape(14.dp))
            ) {
                Text(
                    text = String.format(Locale.US, "pH %.1f", phValue),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }

            // pH Slider
            Slider(
                value = phValue,
                onValueChange = { phValue = it },
                valueRange = 0f..14f
            )

            // Quick Preset Buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(onClick = { phValue = 2.0f }, modifier = Modifier.weight(1f)) {
                    Text("Acid (2.0)")
                }
                OutlinedButton(onClick = { phValue = 7.0f }, modifier = Modifier.weight(1f)) {
                    Text("Water (7.0)")
                }
                OutlinedButton(onClick = { phValue = 12.0f }, modifier = Modifier.weight(1f)) {
                    Text("Base (12.0)")
                }
            }

            HorizontalDivider()
            Text(text = classificationEn, style = MaterialTheme.typography.bodyMedium)
            Text(text = "አማርኛ: $classificationAm", style = MaterialTheme.typography.bodySmall)
            Text(text = "Afaan Oromoo: $classificationOm", style = MaterialTheme.typography.bodySmall)
        }
    }
}
