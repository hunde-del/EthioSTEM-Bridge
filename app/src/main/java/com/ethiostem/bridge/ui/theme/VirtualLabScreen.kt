package com.ethiostem.bridge.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ethiostem.bridge.ui.theme.*

sealed class LabNavState(val depth: Int) {
    object LabHub : LabNavState(0)
    data class LabDetail(val labId: String, val title: String) : LabNavState(1)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VirtualLabScreen(modifier: Modifier = Modifier) {
    var navState by remember { mutableStateOf<LabNavState>(LabNavState.LabHub) }

    BackHandler(enabled = navState !is LabNavState.LabHub) {
        navState = LabNavState.LabHub
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = WarmIvoryBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = WarmIvoryBackground),
                navigationIcon = {
                    if (navState !is LabNavState.LabHub) {
                        IconButton(onClick = { navState = LabNavState.LabHub }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to Labs",
                                tint = DarkPlumText
                            )
                        }
                    }
                },
                title = {
                    val titleText = when (val state = navState) {
                        is LabNavState.LabHub -> "Virtual Labs"
                        is LabNavState.LabDetail -> state.title
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (navState is LabNavState.LabHub) {
                            IconBadge(
                                icon = Icons.Rounded.Science,
                                tint = MintText,
                                backgroundColor = MintSurface,
                                size = 34.dp,
                                iconSize = 18.dp,
                                cornerRadius = 10.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Text(
                            text = titleText,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkPlumText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = navState,
                transitionSpec = {
                    val forward = targetState.depth >= initialState.depth
                    val enter = slideInHorizontally(tween(260)) { if (forward) it / 4 else -it / 4 } + fadeIn(tween(220))
                    val exit = slideOutHorizontally(tween(220)) { if (forward) -it / 5 else it / 5 } + fadeOut(tween(160))
                    enter togetherWith exit
                },
                label = "lab_page_transition"
            ) { state ->
                when (state) {
                    is LabNavState.LabHub -> LabCategoryHubPage(
                        onSelectLab = { labId, title ->
                            navState = LabNavState.LabDetail(labId, title)
                        }
                    )

                    is LabNavState.LabDetail -> Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp)
                    ) {
                        Spacer(modifier = Modifier.height(6.dp))
                        when (state.labId) {
                            "physics_ohm" -> PhysicsCircuitLabCard(modifier = Modifier.padding(bottom = 28.dp))
                            "physics_motion" -> MotionKinematicsLabCard(modifier = Modifier.padding(bottom = 28.dp))
                            "physics_vector" -> VectorResolutionLabCard(modifier = Modifier.padding(bottom = 28.dp))
                            "chemistry_ph" -> ChemistryPhLabCard(modifier = Modifier.padding(bottom = 28.dp))
                            "math_quadratic" -> QuadraticGrapherLabCard(modifier = Modifier.padding(bottom = 28.dp))
                            else -> BiologyCellExplorerLabCard(modifier = Modifier.padding(bottom = 28.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LabCategoryHubPage(
    onSelectLab: (labId: String, title: String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(modifier = Modifier.height(4.dp))

        HeroGradientCard(cornerRadius = 22.dp, contentPadding = PaddingValues(20.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusPill(
                    text = "OFFLINE SIMULATIONS",
                    containerColor = CoralHighlight.copy(alpha = 0.2f),
                    contentColor = CoralHighlight
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Hands-on science in your pocket",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    text = "Adjust variables, observe live reactions, and read explanations in English, አማርኛ, and Afaan Oromo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.84f)
                )
            }
        }

        SectionHeader(title = "Choose an Experiment")

        LabHubCard(
            subject = "PHYSICS",
            title = "Ohm's Law Circuit",
            description = "Build intuition for V = I × R with live electron flow, resistor load, and bulb brightness.",
            icon = Icons.Rounded.Bolt,
            surface = LavenderSelected,
            border = LavenderBorder,
            accent = VioletPrimary,
            badgeText = "Interactive schematic",
            onClick = { onSelectLab("physics_ohm", "Ohm's Law Lab") }
        )

        LabHubCard(
            subject = "PHYSICS",
            title = "Motion & Free Fall Lab",
            description = "Simulate displacement, final velocity, and Earth's gravity with adjustable kinematics variables.",
            icon = Icons.Rounded.DirectionsRun,
            surface = LavenderSelected,
            border = LavenderBorder,
            accent = VioletPrimary,
            badgeText = "v = u + at",
            onClick = { onSelectLab("physics_motion", "Motion & Free Fall Lab") }
        )

        LabHubCard(
            subject = "PHYSICS",
            title = "Vector Resolution & Resultant",
            description = "Resolve vectors A⃗ and B⃗ into components and calculate net resultant magnitude and angle.",
            icon = Icons.Rounded.Navigation,
            surface = LavenderSelected,
            border = LavenderBorder,
            accent = VioletPrimary,
            badgeText = "R⃗ = A⃗ + B⃗",
            onClick = { onSelectLab("physics_vector", "Vector Resolution Lab") }
        )

        LabHubCard(
            subject = "CHEMISTRY",
            title = "Acid–Base pH Scale",
            description = "Test common solutions on a 0–14 indicator beaker with bubbling reactions and ion balance.",
            icon = Icons.Rounded.Science,
            surface = PeachSurface,
            border = PeachBorder,
            accent = PeachText,
            badgeText = "0–14 pH indicator",
            onClick = { onSelectLab("chemistry_ph", "pH Scale Lab") }
        )

        LabHubCard(
            subject = "MATHEMATICS",
            title = "Quadratic Parabola Grapher",
            description = "Plot f(x) = ax² + bx + c curves live with vertex coordinates, discriminant, and real roots.",
            icon = Icons.Rounded.Functions,
            surface = PeachSurface,
            border = PeachBorder,
            accent = PeachText,
            badgeText = "Parabola & Vertex",
            onClick = { onSelectLab("math_quadratic", "Quadratic Grapher Lab") }
        )

        LabHubCard(
            subject = "BIOLOGY",
            title = "Cell Organelles Explorer",
            description = "Switch between plant and animal cells and inspect every organelle with everyday analogies.",
            icon = Icons.Rounded.Biotech,
            surface = MintSurface,
            border = MintBorder,
            accent = MintText,
            badgeText = "Plant & animal",
            onClick = { onSelectLab("biology_cell", "Cell Explorer") }
        )

        Spacer(modifier = Modifier.height(18.dp))
    }
}

@Composable
private fun LabHubCard(
    subject: String,
    title: String,
    description: String,
    icon: ImageVector,
    surface: Color,
    border: Color,
    accent: Color,
    badgeText: String,
    onClick: () -> Unit
) {
    InteractiveCard(
        onClick = onClick,
        containerColor = surface,
        borderColor = border,
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.weight(1f)
            ) {
                IconBadge(
                    icon = icon,
                    tint = accent,
                    backgroundColor = Color.White,
                    size = 50.dp,
                    iconSize = 26.dp,
                    cornerRadius = 15.dp
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    StatusPill(
                        text = "$subject • ${badgeText.uppercase()}",
                        containerColor = Color.White.copy(alpha = 0.72f),
                        contentColor = accent
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = DarkPlumText
                    )
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = DarkPlumText.copy(alpha = 0.8f)
                    )
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Open lab",
                tint = accent
            )
        }
    }
}
