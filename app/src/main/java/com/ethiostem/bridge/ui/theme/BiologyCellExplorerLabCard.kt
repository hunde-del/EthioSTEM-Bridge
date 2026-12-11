package com.ethiostem.bridge.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class CellType(val labelEn: String, val labelAm: String, val labelOm: String) {
    PLANT("Plant Cell (ተክል ሴል)", "የተክል ሴል", "Seellii Biqiltuu"),
    ANIMAL("Animal Cell (እንስሳ ሴል)", "የእንስሳ ሴል", "Seellii Beeyladaa")
}

data class OrganelleInfo(
    val id: String,
    val nameEn: String,
    val nameAm: String,
    val nameOm: String,
    val functionEn: String,
    val functionAm: String,
    val functionOm: String,
    val analogyEn: String,
    val analogyAm: String,
    val analogyOm: String,
    val isPlantOnly: Boolean = false,
    val color: Color
)

@Composable
fun BiologyCellExplorerLabCard(modifier: Modifier = Modifier) {
    var selectedCellType by remember { mutableStateOf(CellType.PLANT) }

    val organelles = remember {
        listOf(
            OrganelleInfo(
                id = "nucleus",
                nameEn = "Nucleus",
                nameAm = "ኒውክለስ",
                nameOm = "Niyukliyaas",
                functionEn = "Control center of the cell containing genetic DNA material.",
                functionAm = "የሴሏ መቆጣጠሪያ ማዕከል፤ የዘረመል መረጃን (DNA) ይይዛል።",
                functionOm = "Giddu-galeessa to'annoo seellii kan odeeffannoo dhalootaa (DNA) qabatu.",
                analogyEn = "🧠 Brain / Command Center of the Cell",
                analogyAm = "🧠 የሴሏ ዋና አእምሮ / መቆጣጠሪያ ማዕከል",
                analogyOm = "🧠 Sammuu / Giddu-galeessa To'annoo Seellii",
                color = Color(0xFF7B1FA2)
            ),
            OrganelleInfo(
                id = "mitochondria",
                nameEn = "Mitochondria",
                nameAm = "ሚቶኮንድሪያ",
                nameOm = "Maayitokondiriyaa",
                functionEn = "Powerhouse of the cell. Generates ATP energy through cellular respiration.",
                functionAm = "የሴሏ የኃይል ማመንጫ፤ በሴሉላር ሬስፒሬሽን ATP ኃይል ያመነጫል።",
                functionOm = "Madda humna seellii. Hafuura seelliitiin anniisaa ATP oomisha.",
                analogyEn = "⚡ Power Station / Energy Generator",
                analogyAm = "⚡ የሴሏ የኤሌክትሪክ/ኃይል ማመንጫ ጣቢያ",
                analogyOm = "⚡ Madda Humnaa / Jeneraotara Seellii",
                color = Color(0xFFE65100)
            ),
            OrganelleInfo(
                id = "chloroplast",
                nameEn = "Chloroplast",
                nameAm = "ክሎሮፕላስት",
                nameOm = "Kloroopilaastii",
                functionEn = "Converts sunlight, water, and CO₂ into glucose sugar via photosynthesis.",
                functionAm = "የፀሐይ ብርሃንን፣ ውሃን እና CO₂ን ፎቶሲንቴሲስ በመጠቀም ወደ ግሉኮስ ስኳር ይለውጣል።",
                functionOm = "Ifa aduu, bishaan fi CO₂ gara sukkaara gilukoosiitti suukessaa (photosynthesis) tiin jijjiira.",
                analogyEn = "☀️ Solar Panel / Solar Food Factory",
                analogyAm = "☀️ የፀሐይ ብርሃን ሶላር ፓነል / የምግብ ፋብሪካ",
                analogyOm = "☀️ Paanela Aduu / Naannoo Oomisha Soorataa",
                isPlantOnly = true,
                color = Color(0xFF2E7D32)
            ),
            OrganelleInfo(
                id = "vacuole",
                nameEn = "Large Central Vacuole",
                nameAm = "ቫኪዩል (የውሃ ማከማቻ)",
                nameOm = "Vaakyuulii (Kuusa Bishaanii)",
                functionEn = "Stores water, essential nutrients, and maintains cell turgor pressure.",
                functionAm = "ውሃን፣ አልሚ ምግቦችን ያከማቻል፤ የሴሏን የውሃ ጫና እና ቅርጽ ይቆጣጠራል።",
                functionOm = "Bishaan fi soorata kuusa; dhiibbaa bishaan seellii eega.",
                analogyEn = "💧 Water Reservoir & Storage Tank",
                analogyAm = "💧 የውሃ እና የምግብ ማከማቻ ቴንከር",
                analogyOm = "💧 Kuusaa Bishaan fi Soorataa",
                color = Color(0xFF0288D1)
            ),
            OrganelleInfo(
                id = "cell_wall",
                nameEn = "Cell Wall / Membrane",
                nameAm = "የሴል ግድግዳ / ሜምብሬን",
                nameOm = "Dhabata Seellii",
                functionEn = "Provides rigid structural support, shape, and physical protection.",
                functionAm = "ለተክል ሴል ጠንካራ ቅርጽ፣ ድጋፍ እና ጥበቃ ይሰጣል።",
                functionOm = "Seellii biqiltuutiif caasaa jabaa, deeggarsa fi eegumsa kenna.",
                analogyEn = "🏰 Protective Outer Fortress Wall",
                analogyAm = "🏰 የሴሏ ውጫዊ መከላከያ ግንብ",
                analogyOm = "🏰 Dhadhaaba Eegumsa Outer Boundary",
                color = Color(0xFF00695C)
            ),
            OrganelleInfo(
                id = "ribosome",
                nameEn = "Ribosomes",
                nameAm = "ራይቦሶም",
                nameOm = "Rayboosomii",
                functionEn = "Synthesizes proteins required for cell growth, repair, and enzymatic action.",
                functionAm = "ለሴል እድገት እና ጥገና የሚያስፈልጉ ፕሮቲኖችን ይገነባል።",
                functionOm = "Purootiinii guddina fi suphaa seelliitiif barbaachisu oomisha.",
                analogyEn = "🏗️ Protein Building Factory",
                analogyAm = "🏗️ የፕሮቲን መገንቢያ ፋብሪካ",
                analogyOm = "🏗️ Oomishtuu Purootiinii",
                color = Color(0xFFF57F17)
            )
        )
    }

    val visibleOrganelles = remember(selectedCellType) {
        if (selectedCellType == CellType.ANIMAL) {
            organelles.filter { !it.isPlantOnly }
        } else {
            organelles
        }
    }

    var selectedOrganelleId by remember(selectedCellType) {
        mutableStateOf(visibleOrganelles.first().id)
    }

    val currentOrganelle = visibleOrganelles.find { it.id == selectedOrganelleId }
        ?: visibleOrganelles.first()

    ElevatedCard(
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Biology Lab: Interactive Cell Explorer",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            // Cell Type Selector Switch (Plant vs Animal)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                CellType.entries.forEachIndexed { index, cellType ->
                    SegmentedButton(
                        selected = selectedCellType == cellType,
                        onClick = { selectedCellType = cellType },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = 2)
                    ) {
                        Text(cellType.labelEn, maxLines = 1, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Interactive Cell Canvas Diagram
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    val activeColor by animateColorAsState(
                        targetValue = currentOrganelle.color,
                        animationSpec = tween(400),
                        label = "organelleColor"
                    )

                    Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        val w = size.width
                        val h = size.height
                        val center = Offset(w / 2f, h / 2f)

                        // 1. Draw Outer Cell Wall/Membrane
                        if (selectedCellType == CellType.PLANT) {
                            // Hexagonal/Rectangular Rigid Plant Cell Wall
                            drawRoundRect(
                                color = Color(0xFF2E7D32),
                                topLeft = Offset(10f, 10f),
                                size = Size(w - 20f, h - 20f),
                                cornerRadius = CornerRadius(24f, 24f),
                                style = Stroke(width = 8f)
                            )
                            drawRoundRect(
                                color = Color(0xFF81C784),
                                topLeft = Offset(20f, 20f),
                                size = Size(w - 40f, h - 40f),
                                cornerRadius = CornerRadius(18f, 18f),
                                style = Stroke(width = 3f)
                            )
                            // Vacuole (Big central bubble for plant cell)
                            drawRoundRect(
                                color = if (selectedOrganelleId == "vacuole") Color(0xFF0288D1) else Color(0xFFB3E5FC),
                                topLeft = Offset(w * 0.45f, h * 0.22f),
                                size = Size(w * 0.42f, h * 0.55f),
                                cornerRadius = CornerRadius(20f, 20f)
                            )
                        } else {
                            // Circular/Oval Flexible Animal Cell Membrane
                            drawOval(
                                color = Color(0xFF00695C),
                                topLeft = Offset(15f, 15f),
                                size = Size(w - 30f, h - 30f),
                                style = Stroke(width = 6f)
                            )
                        }

                        // 2. Draw Nucleus
                        val nucleusPos = if (selectedCellType == CellType.PLANT) Offset(w * 0.28f, h * 0.45f) else center
                        val nucleusRadius = if (selectedCellType == CellType.PLANT) 38f else 48f
                        drawCircle(
                            color = if (selectedOrganelleId == "nucleus") Color(0xFF7B1FA2) else Color(0xFFE1BEE7),
                            radius = nucleusRadius,
                            center = nucleusPos
                        )
                        drawCircle(
                            color = Color(0xFF4A148C),
                            radius = nucleusRadius * 0.4f,
                            center = nucleusPos
                        )

                        // 3. Draw Mitochondria (Energy Pods)
                        val mito1 = Offset(w * 0.22f, h * 0.22f)
                        val mito2 = Offset(w * 0.75f, h * 0.78f)
                        val mitoColor = if (selectedOrganelleId == "mitochondria") Color(0xFFE65100) else Color(0xFFFFCC80)
                        drawOval(color = mitoColor, topLeft = Offset(mito1.x - 22f, mito1.y - 12f), size = Size(44f, 24f))
                        drawOval(color = mitoColor, topLeft = Offset(mito2.x - 22f, mito2.y - 12f), size = Size(44f, 24f))

                        // 4. Draw Chloroplasts (Plant Only Green Pods)
                        if (selectedCellType == CellType.PLANT) {
                            val chloro1 = Offset(w * 0.2f, h * 0.75f)
                            val chloro2 = Offset(w * 0.42f, h * 0.82f)
                            val chloroColor = if (selectedOrganelleId == "chloroplast") Color(0xFF2E7D32) else Color(0xAAB2DFDB)
                            drawOval(color = chloroColor, topLeft = Offset(chloro1.x - 20f, chloro1.y - 12f), size = Size(40f, 24f))
                            drawOval(color = chloroColor, topLeft = Offset(chloro2.x - 20f, chloro2.y - 12f), size = Size(40f, 24f))
                        }

                        // 5. Draw Ribosome Dots
                        val riboColor = if (selectedOrganelleId == "ribosome") Color(0xFFF57F17) else Color(0xFF8D6E63)
                        listOf(
                            Offset(w * 0.35f, h * 0.32f), Offset(w * 0.38f, h * 0.62f),
                            Offset(w * 0.65f, h * 0.18f), Offset(w * 0.15f, h * 0.55f)
                        ).forEach { pos ->
                            drawCircle(color = riboColor, radius = 6f, center = pos)
                        }
                    }

                    // Floating Tag displaying active selection
                    Surface(
                        color = activeColor,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = currentOrganelle.nameEn,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Organelle Chips Bar (Tap to select organelle)
            Text(
                text = "Tap an Organelle to Explore:",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(visibleOrganelles) { organelle ->
                    FilterChip(
                        selected = organelle.id == selectedOrganelleId,
                        onClick = { selectedOrganelleId = organelle.id },
                        label = { Text(organelle.nameEn) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = organelle.color.copy(alpha = 0.25f),
                            selectedLabelColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            }

            // Bilingual Details & Function Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = currentOrganelle.analogyEn,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = currentOrganelle.functionEn,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    Text(
                        text = "አማርኛ፦ ${currentOrganelle.nameAm}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = currentOrganelle.functionAm,
                        style = MaterialTheme.typography.bodySmall
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    Text(
                        text = "Afaan Oromoo: ${currentOrganelle.nameOm}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = currentOrganelle.functionOm,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
