package com.ethiostem.bridge.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ethiostem.bridge.ui.theme.*

enum class CellType(val labelEn: String, val subtitleLocal: String) {
    PLANT("Plant Cell", "የተክል ሴል • Seellii Biqiltuu"),
    ANIMAL("Animal Cell", "የእንስሳ ሴል • Seellii Beeyladaa")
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
                analogyEn = "Analogy: Command Center / Brain",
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
                analogyEn = "Analogy: Power Station / ATP Generator",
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
                analogyEn = "Analogy: Solar Food Factory",
                isPlantOnly = true,
                color = MintText
            ),
            OrganelleInfo(
                id = "vacuole",
                nameEn = "Vacuole",
                nameAm = "ቫኪዩል (የውሃ ማከማቻ)",
                nameOm = "Vaakyuulii (Kuusa Bishaanii)",
                functionEn = "Stores water, essential nutrients, and maintains cell turgor pressure.",
                functionAm = "ውሃን፣ አልሚ ምግቦችን ያከማቻል፤ የሴሏን የውሃ ጫና እና ቅርጽ ይቆጣጠራል።",
                functionOm = "Bishaan fi soorata kuusa; dhiibbaa bishaan seellii eega.",
                analogyEn = "Analogy: Water Reservoir & Storage",
                color = Color(0xFF0288D1)
            ),
            OrganelleInfo(
                id = "cell_wall",
                nameEn = "Cell Wall",
                nameAm = "የሴል ግድግዳ / ሜምብሬን",
                nameOm = "Dhabata Seellii",
                functionEn = "Provides structural support, shape, and physical protection around the cell.",
                functionAm = "ለተክል ሴል ጠንካራ ቅርጽ፣ ድጋፍ እና ጥበቃ ይሰጣል።",
                functionOm = "Seellii biqiltuutiif caasaa jabaa, deeggarsa fi eegumsa kenna.",
                analogyEn = "Analogy: Protective Outer Wall",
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
                analogyEn = "Analogy: Protein Building Factory",
                color = Color(0xFFD97706)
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

    val pulseTransition = rememberInfiniteTransition(label = "organelle_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "pulse_ring"
    )

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ElevatedPlumCard(cornerRadius = 22.dp, elevation = 3.dp) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Biotech, contentDescription = null, tint = MintText, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Cell Structure Explorer",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = DarkPlumText
                        )
                    }
                    StatusPill(
                        text = currentOrganelle.nameEn,
                        containerColor = currentOrganelle.color.copy(alpha = 0.14f),
                        contentColor = currentOrganelle.color
                    )
                }

                // Clean Pill Switcher (no clipped bilingual label inside button)
                Surface(
                    color = MintSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MintBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        CellType.entries.forEach { cellType ->
                            val selected = selectedCellType == cellType
                            val bg by animateColorAsState(
                                targetValue = if (selected) MintText else Color.Transparent,
                                animationSpec = tween(200),
                                label = "cell_toggle_bg"
                            )
                            Surface(
                                onClick = { selectedCellType = cellType },
                                color = bg,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = cellType.labelEn,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color.White else MintText,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                Text(
                    text = selectedCellType.subtitleLocal,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedPlumGray,
                    fontWeight = FontWeight.Medium
                )

                // Enhanced Cell Canvas Diagram
                Surface(
                    color = Color(0xFFF3FBF7),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MintBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        val w = size.width
                        val h = size.height
                        val center = Offset(w / 2f, h / 2f)

                        if (selectedCellType == CellType.PLANT) {
                            // Cytoplasm fill
                            drawRoundRect(
                                color = Color(0xFFE3F5EC),
                                topLeft = Offset(10f, 10f),
                                size = Size(w - 20f, h - 20f),
                                cornerRadius = CornerRadius(26f, 26f)
                            )
                            // Outer Cell Wall
                            drawRoundRect(
                                color = if (selectedOrganelleId == "cell_wall") Color(0xFF00695C) else MintText.copy(alpha = 0.7f),
                                topLeft = Offset(10f, 10f),
                                size = Size(w - 20f, h - 20f),
                                cornerRadius = CornerRadius(26f, 26f),
                                style = Stroke(width = if (selectedOrganelleId == "cell_wall") 10f else 7f)
                            )
                            // Inner Membrane
                            drawRoundRect(
                                color = Color(0xFF81C784),
                                topLeft = Offset(22f, 22f),
                                size = Size(w - 44f, h - 44f),
                                cornerRadius = CornerRadius(18f, 18f),
                                style = Stroke(width = 3f)
                            )
                            // Large Central Vacuole
                            val vacActive = selectedOrganelleId == "vacuole"
                            drawRoundRect(
                                color = if (vacActive) Color(0xFF0288D1).copy(alpha = 0.85f) else Color(0xFFB3E5FC),
                                topLeft = Offset(w * 0.46f, h * 0.22f),
                                size = Size(w * 0.42f, h * 0.56f),
                                cornerRadius = CornerRadius(22f, 22f)
                            )
                            if (vacActive) {
                                drawRoundRect(
                                    color = Color(0xFF0288D1).copy(alpha = 0.45f),
                                    topLeft = Offset(w * 0.46f - 6f * pulseScale, h * 0.22f - 6f * pulseScale),
                                    size = Size(w * 0.42f + 12f * pulseScale, h * 0.56f + 12f * pulseScale),
                                    cornerRadius = CornerRadius(26f, 26f),
                                    style = Stroke(width = 3f)
                                )
                            }
                        } else {
                            // Animal Cell cytoplasm
                            drawOval(
                                color = Color(0xFFE3F5EC),
                                topLeft = Offset(18f, 12f),
                                size = Size(w - 36f, h - 24f)
                            )
                            drawOval(
                                color = if (selectedOrganelleId == "cell_wall") Color(0xFF00695C) else MintText.copy(alpha = 0.7f),
                                topLeft = Offset(18f, 12f),
                                size = Size(w - 36f, h - 24f),
                                style = Stroke(width = if (selectedOrganelleId == "cell_wall") 9f else 5.5f)
                            )
                            // Small Animal Vacuole
                            val vacActive = selectedOrganelleId == "vacuole"
                            val vCenter = Offset(w * 0.72f, h * 0.34f)
                            drawCircle(
                                color = if (vacActive) Color(0xFF0288D1) else Color(0xFFB3E5FC),
                                radius = 22f,
                                center = vCenter
                            )
                            if (vacActive) {
                                drawCircle(
                                    color = Color(0xFF0288D1).copy(alpha = 0.45f),
                                    radius = 22f * pulseScale + 4f,
                                    center = vCenter,
                                    style = Stroke(width = 3f)
                                )
                            }
                        }

                        // Nucleus + nucleolus + pulsing highlight
                        val nucleusPos = if (selectedCellType == CellType.PLANT) Offset(w * 0.27f, h * 0.44f) else center
                        val nucleusRadius = if (selectedCellType == CellType.PLANT) 38f else 48f
                        val nucActive = selectedOrganelleId == "nucleus"
                        if (nucActive) {
                            drawCircle(
                                color = Color(0xFF7B1FA2).copy(alpha = 0.32f),
                                radius = nucleusRadius * pulseScale + 4f,
                                center = nucleusPos
                            )
                        }
                        drawCircle(
                            color = if (nucActive) Color(0xFF7B1FA2) else Color(0xFFE1BEE7),
                            radius = nucleusRadius,
                            center = nucleusPos
                        )
                        drawCircle(
                            color = Color(0xFF4A148C),
                            radius = nucleusRadius * 0.38f,
                            center = nucleusPos
                        )

                        // Mitochondria with cristae zigzag
                        val mitoActive = selectedOrganelleId == "mitochondria"
                        val mitoPositions = listOf(Offset(w * 0.22f, h * 0.22f), Offset(w * 0.74f, h * 0.76f))
                        mitoPositions.forEach { mp ->
                            if (mitoActive) {
                                drawOval(
                                    color = Color(0xFFE65100).copy(alpha = 0.28f),
                                    topLeft = Offset(mp.x - 28f * pulseScale, mp.y - 16f * pulseScale),
                                    size = Size(56f * pulseScale, 32f * pulseScale)
                                )
                            }
                            drawOval(
                                color = if (mitoActive) Color(0xFFE65100) else Color(0xFFFFCC80),
                                topLeft = Offset(mp.x - 24f, mp.y - 12f),
                                size = Size(48f, 24f)
                            )
                            val cristae = Path().apply {
                                moveTo(mp.x - 16f, mp.y)
                                lineTo(mp.x - 8f, mp.y - 6f)
                                lineTo(mp.x, mp.y + 6f)
                                lineTo(mp.x + 8f, mp.y - 6f)
                                lineTo(mp.x + 16f, mp.y)
                            }
                            drawPath(
                                path = cristae,
                                color = Color.White.copy(alpha = 0.85f),
                                style = Stroke(width = 2.2f, cap = StrokeCap.Round)
                            )
                        }

                        // Chloroplasts (Plant only) with grana lines
                        if (selectedCellType == CellType.PLANT) {
                            val chloroActive = selectedOrganelleId == "chloroplast"
                            val chloroPositions = listOf(Offset(w * 0.2f, h * 0.76f), Offset(w * 0.39f, h * 0.80f))
                            chloroPositions.forEach { cp ->
                                if (chloroActive) {
                                    drawOval(
                                        color = MintText.copy(alpha = 0.3f),
                                        topLeft = Offset(cp.x - 26f * pulseScale, cp.y - 16f * pulseScale),
                                        size = Size(52f * pulseScale, 32f * pulseScale)
                                    )
                                }
                                drawOval(
                                    color = if (chloroActive) MintText else Color(0xFF9CD4BE),
                                    topLeft = Offset(cp.x - 22f, cp.y - 12f),
                                    size = Size(44f, 24f)
                                )
                                drawLine(
                                    color = Color.White.copy(alpha = 0.7f),
                                    start = Offset(cp.x - 10f, cp.y - 5f),
                                    end = Offset(cp.x + 10f, cp.y - 5f),
                                    strokeWidth = 2.2f,
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = Color.White.copy(alpha = 0.7f),
                                    start = Offset(cp.x - 10f, cp.y + 4f),
                                    end = Offset(cp.x + 10f, cp.y + 4f),
                                    strokeWidth = 2.2f,
                                    cap = StrokeCap.Round
                                )
                            }
                        }

                        // Ribosomes
                        val riboActive = selectedOrganelleId == "ribosome"
                        listOf(
                            Offset(w * 0.36f, h * 0.30f), Offset(w * 0.38f, h * 0.62f),
                            Offset(w * 0.64f, h * 0.17f), Offset(w * 0.15f, h * 0.56f),
                            Offset(w * 0.54f, h * 0.84f)
                        ).forEach { pos ->
                            if (riboActive) {
                                drawCircle(
                                    color = Color(0xFFD97706).copy(alpha = 0.35f),
                                    radius = 9f * pulseScale,
                                    center = pos
                                )
                            }
                            drawCircle(
                                color = if (riboActive) Color(0xFFD97706) else Color(0xFF8D6E63),
                                radius = if (riboActive) 6.5f else 4.5f,
                                center = pos
                            )
                        }
                    }
                }

                Text(
                    text = "Tap an organelle to inspect",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MutedPlumGray
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(visibleOrganelles) { organelle ->
                        val selected = organelle.id == selectedOrganelleId
                        FilterChip(
                            selected = selected,
                            onClick = { selectedOrganelleId = organelle.id },
                            label = {
                                Text(
                                    text = organelle.nameEn,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = WarmIvoryBackground,
                                labelColor = DarkPlumText,
                                selectedContainerColor = organelle.color,
                                selectedLabelColor = Color.White
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = SubtleBorder,
                                selectedBorderColor = organelle.color
                            )
                        )
                    }
                }
            }
        }

        // Bilingual Explanation Card
        Surface(
            color = LavenderSelected,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, LavenderBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            AnimatedContent(
                targetState = currentOrganelle,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(150)) },
                label = "organelle_info_swap"
            ) { org ->
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusPill(
                        text = org.analogyEn,
                        containerColor = Color.White.copy(alpha = 0.78f),
                        contentColor = org.color
                    )
                    Text(
                        text = org.functionEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = DarkPlumText,
                        fontWeight = FontWeight.Medium
                    )

                    HorizontalDivider(color = LavenderBorder)

                    Text(
                        text = "አማርኛ፦ ${org.nameAm}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = VioletPrimary
                    )
                    Text(
                        text = org.functionAm,
                        style = MaterialTheme.typography.bodySmall,
                        color = DarkPlumText
                    )

                    HorizontalDivider(color = LavenderBorder)

                    Text(
                        text = "Afaan Oromoo: ${org.nameOm}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = VioletPrimary
                    )
                    Text(
                        text = org.functionOm,
                        style = MaterialTheme.typography.bodySmall,
                        color = DarkPlumText
                    )
                }
            }
        }
    }
}
