package com.ethiostem.bridge.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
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
import com.ethiostem.bridge.ui.theme.*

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
                isPlantOnly = true,
                color = MintText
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
                analogyEn = "🏰 Protective Outer Wall",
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

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 1. Plant vs Animal Selector Card
        Surface(
            color = MintSurface,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MintText.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Biology Lab: Cell Structure Explorer",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MintText
                )

                // Segmented Button (Plant vs Animal)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    CellType.entries.forEachIndexed { index, cellType ->
                        SegmentedButton(
                            selected = selectedCellType == cellType,
                            onClick = { selectedCellType = cellType },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = 2),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = MintText,
                                activeContentColor = Color.White,
                                inactiveContainerColor = StandardCardWhite,
                                inactiveContentColor = MintText
                            )
                        ) {
                            Text(cellType.labelEn, maxLines = 1, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                // Interactive Cell Canvas Diagram
                Surface(
                    color = StandardCardWhite,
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

                            // Outer Wall/Membrane
                            if (selectedCellType == CellType.PLANT) {
                                drawRoundRect(
                                    color = MintText,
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
                                // Vacuole
                                drawRoundRect(
                                    color = if (selectedOrganelleId == "vacuole") Color(0xFF0288D1) else Color(0xFFB3E5FC),
                                    topLeft = Offset(w * 0.45f, h * 0.22f),
                                    size = Size(w * 0.42f, h * 0.55f),
                                    cornerRadius = CornerRadius(20f, 20f)
                                )
                            } else {
                                drawOval(
                                    color = MintText,
                                    topLeft = Offset(15f, 15f),
                                    size = Size(w - 30f, h - 30f),
                                    style = Stroke(width = 6f)
                                )
                            }

                            // Nucleus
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

                            // Mitochondria
                            val mito1 = Offset(w * 0.22f, h * 0.22f)
                            val mito2 = Offset(w * 0.75f, h * 0.78f)
                            val mitoColor = if (selectedOrganelleId == "mitochondria") Color(0xFFE65100) else Color(0xFFFFCC80)
                            drawOval(color = mitoColor, topLeft = Offset(mito1.x - 22f, mito1.y - 12f), size = Size(44f, 24f))
                            drawOval(color = mitoColor, topLeft = Offset(mito2.x - 22f, mito2.y - 12f), size = Size(44f, 24f))

                            // Chloroplasts (Plant Only)
                            if (selectedCellType == CellType.PLANT) {
                                val chloro1 = Offset(w * 0.2f, h * 0.75f)
                                val chloro2 = Offset(w * 0.42f, h * 0.82f)
                                val chloroColor = if (selectedOrganelleId == "chloroplast") MintText else Color(0xAAB2DFDB)
                                drawOval(color = chloroColor, topLeft = Offset(chloro1.x - 20f, chloro1.y - 12f), size = Size(40f, 24f))
                                drawOval(color = chloroColor, topLeft = Offset(chloro2.x - 20f, chloro2.y - 12f), size = Size(40f, 24f))
                            }

                            // Ribosome Dots
                            val riboColor = if (selectedOrganelleId == "ribosome") Color(0xFFF57F17) else Color(0xFF8D6E63)
                            listOf(
                                Offset(w * 0.35f, h * 0.32f), Offset(w * 0.38f, h * 0.62f),
                                Offset(w * 0.65f, h * 0.18f), Offset(w * 0.15f, h * 0.55f)
                            ).forEach { pos ->
                                drawCircle(color = riboColor, radius = 6f, center = pos)
                            }
                        }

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

                // Organelle Chips Bar
                Text(
                    text = "Tap an Organelle to Inspect:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MintText
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(visibleOrganelles) { organelle ->
                        FilterChip(
                            selected = organelle.id == selectedOrganelleId,
                            onClick = { selectedOrganelleId = organelle.id },
                            label = { Text(organelle.nameEn) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = StandardCardWhite,
                                labelColor = DarkPlumText,
                                selectedContainerColor = MintText,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }
        }

        // 2. Organelle Explanation Card
        Surface(
            color = LavenderSelected,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = currentOrganelle.analogyEn,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = VioletPrimary
                )
                Text(
                    text = currentOrganelle.functionEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = DarkPlumText
                )

                HorizontalDivider(color = SubtleBorder, modifier = Modifier.padding(vertical = 4.dp))

                Text(
                    text = "አማርኛ፦ ${currentOrganelle.nameAm}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = VioletPrimary
                )
                Text(
                    text = currentOrganelle.functionAm,
                    style = MaterialTheme.typography.bodySmall,
                    color = DarkPlumText
                )

                HorizontalDivider(color = SubtleBorder, modifier = Modifier.padding(vertical = 4.dp))

                Text(
                    text = "Afaan Oromoo፦ ${currentOrganelle.nameOm}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = VioletPrimary
                )
                Text(
                    text = currentOrganelle.functionOm,
                    style = MaterialTheme.typography.bodySmall,
                    color = DarkPlumText
                )
            }
        }
    }
}
