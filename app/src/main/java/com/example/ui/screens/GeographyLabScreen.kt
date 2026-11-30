package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.GeographyDiagramModel
import com.example.data.GeographyMapPin
import com.example.data.SuperAppCatalog
import com.example.ui.components.InfoBadge
import com.example.ui.theme.GoldBright
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyLight
import com.example.ui.theme.StudyError
import com.example.ui.theme.StudySuccess
import kotlin.math.roundToInt

@Composable
fun GeographyLabScreen(
    onAskAi: (String) -> Unit,
    onAddToRevision: (title: String, content: String, subject: String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = मानचित्र व एटलस लैब, 1 = आरेख व प्रयोगात्मक लैब

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("geography_lab_screen")
    ) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("मानचित्र व एटलस लैब", fontWeight = FontWeight.SemiBold) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("आरेख व प्रयोगात्मक लैब", fontWeight = FontWeight.SemiBold) }
            )
        }

        if (selectedTab == 0) {
            InteractiveMapAtlasTab(onAskAi = onAskAi, onAddToRevision = onAddToRevision)
        } else {
            InteractiveDiagramsTab(onAskAi = onAskAi, onAddToRevision = onAddToRevision)
        }
    }
}

@Composable
private fun InteractiveMapAtlasTab(
    onAskAi: (String) -> Unit,
    onAddToRevision: (String, String, String) -> Unit
) {
    val layers = listOf(
        "INDIA_PHYSICAL" to "भारत: भौतिक व नदियाँ",
        "INDIA_RESOURCES" to "भारत: मृदा, कृषि व खनिज",
        "WORLD_PHYSICAL" to "विश्व: धाराएँ व जलवायु"
    )
    var selectedLayer by remember { mutableStateOf("INDIA_PHYSICAL") }
    val pins = remember(selectedLayer) {
        SuperAppCatalog.geographyMapPins.filter { it.mapLayer == selectedLayer }
    }
    var selectedPin by remember(selectedLayer) { mutableStateOf(pins.firstOrNull()) }
    var quizMode by remember { mutableStateOf(false) }
    var quizTargetIdx by remember(selectedLayer) { mutableIntStateOf(0) }
    var quizFeedback by remember(selectedLayer) { mutableStateOf<String?>(null) }

    val quizTarget = pins.getOrNull(quizTargetIdx % pins.size.coerceAtLeast(1))

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(layers) { (key, label) ->
                    FilterChip(
                        selected = selectedLayer == key,
                        onClick = {
                            selectedLayer = key
                            quizFeedback = null
                        },
                        label = { Text(label) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !quizMode,
                    onClick = { quizMode = false; quizFeedback = null },
                    label = { Text("अध्ययन मोड (पिन टैप करें)") },
                    leadingIcon = { Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                FilterChip(
                    selected = quizMode,
                    onClick = { quizMode = true; quizFeedback = null },
                    label = { Text("मानचित्र पहचान अभ्यास") },
                    leadingIcon = { Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }
        }

        if (quizMode && quizTarget != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NavyDeep,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "मानचित्र पर पहचानें (Locate on Map):",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldBright
                        )
                        Text(
                            text = "${quizTarget.nameHindi} (${quizTarget.nameEnglish})",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        quizFeedback?.let { fb ->
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(fb, style = MaterialTheme.typography.bodySmall, color = GoldBright)
                        }
                    }
                }
            }
        }

        // Interactive Canvas Map Board with Tap-able Pins
        item {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (selectedLayer == "WORLD_PHYSICAL") Color(0xFF0B2545) else Color(0xFF102E52))
            ) {
                val boardW = constraints.maxWidth.toFloat()
                val boardH = constraints.maxHeight.toFloat()

                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Subtle Lat/Long Graticule Grid
                    for (i in 1..5) {
                        val y = size.height * i / 6f
                        drawLine(Color.White.copy(alpha = 0.12f), Offset(0f, y), Offset(size.width, y), 1f)
                    }
                    for (i in 1..6) {
                        val x = size.width * i / 7f
                        drawLine(Color.White.copy(alpha = 0.12f), Offset(x, 0f), Offset(x, size.height), 1f)
                    }

                    if (selectedLayer == "WORLD_PHYSICAL") {
                        // Simplified continents silhouette for visual spatial orientation
                        val continentColor = Color(0xFF2B5B84)
                        drawOval(continentColor, Offset(size.width * 0.08f, size.height * 0.18f), Size(size.width * 0.22f, size.height * 0.25f))
                        drawOval(continentColor, Offset(size.width * 0.22f, size.height * 0.50f), Size(size.width * 0.14f, size.height * 0.34f))
                        drawOval(continentColor, Offset(size.width * 0.44f, size.height * 0.22f), Size(size.width * 0.16f, size.height * 0.18f))
                        drawOval(continentColor, Offset(size.width * 0.45f, size.height * 0.40f), Size(size.width * 0.17f, size.height * 0.34f))
                        drawOval(continentColor, Offset(size.width * 0.60f, size.height * 0.18f), Size(size.width * 0.28f, size.height * 0.32f))
                        drawOval(continentColor, Offset(size.width * 0.75f, size.height * 0.62f), Size(size.width * 0.15f, size.height * 0.18f))
                        // Equator line
                        drawLine(GoldBright.copy(alpha = 0.45f), Offset(0f, size.height * 0.52f), Offset(size.width, size.height * 0.52f), 2f)
                    } else {
                        // Simplified India schematic polygon
                        val indiaPath = Path().apply {
                            moveTo(size.width * 0.44f, size.height * 0.08f)
                            lineTo(size.width * 0.56f, size.height * 0.14f)
                            lineTo(size.width * 0.78f, size.height * 0.32f)
                            lineTo(size.width * 0.71f, size.height * 0.46f)
                            lineTo(size.width * 0.56f, size.height * 0.60f)
                            lineTo(size.width * 0.42f, size.height * 0.90f)
                            lineTo(size.width * 0.31f, size.height * 0.68f)
                            lineTo(size.width * 0.23f, size.height * 0.46f)
                            lineTo(size.width * 0.28f, size.height * 0.26f)
                            close()
                        }
                        drawPath(indiaPath, color = Color(0xFF1E4C7A))
                        drawPath(indiaPath, color = GoldBright.copy(alpha = 0.7f), style = Stroke(width = 3f))
                        // Tropic of Cancer (23.5°N)
                        drawLine(GoldBright.copy(alpha = 0.4f), Offset(0f, size.height * 0.46f), Offset(size.width, size.height * 0.46f), 2f)
                    }
                }

                // Plotted Interactive Pins
                pins.forEach { pin ->
                    val isSelected = selectedPin?.id == pin.id && !quizMode
                    val px = (boardW * pin.xFraction).roundToInt() - 22
                    val py = (boardH * pin.yFraction).roundToInt() - 22
                    Surface(
                        shape = CircleShape,
                        color = if (isSelected) GoldBright else LiveCrimson,
                        border = BorderStroke(2.dp, Color.White),
                        modifier = Modifier
                            .offset { IntOffset(px, py) }
                            .size(34.dp)
                            .clickable {
                                if (quizMode && quizTarget != null) {
                                    if (pin.id == quizTarget.id) {
                                        quizFeedback = "✓ बिल्कुल सही! ${pin.nameHindi}: ${pin.factsHindi.take(90)}..."
                                        selectedPin = pin
                                        quizTargetIdx++
                                    } else {
                                        quizFeedback = "✗ यह '${pin.nameHindi}' है। कृपया '${quizTarget.nameHindi}' खोजें!"
                                    }
                                } else {
                                    selectedPin = pin
                                }
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = pin.nameHindi,
                                tint = if (isSelected) NavyDeep else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = NavyDeep.copy(alpha = 0.85f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = if (selectedLayer == "WORLD_PHYSICAL") "विषुवत रेखा व प्रमुख महासागरीय पिन" else "कर्क रेखा (23.5°N) व भारत के प्रमुख स्थल",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Selected Location Detail Card
        selectedPin?.let { pin ->
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        InfoBadge(
                            label = pin.category,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "${pin.nameHindi} (${pin.nameEnglish})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = pin.factsHindi,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "परीक्षा उपयोगिता: ${pin.examRelevance}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    onAskAi("भूगोल मानचित्र विषय '${pin.nameHindi} (${pin.nameEnglish})' को UPSC और UGC NET/JRF के लिए विस्तृत हिंदी व्याख्या व 2 अभ्यास MCQ सहित समझाएं।")
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("AI से समझें")
                            }
                            OutlinedButton(
                                onClick = {
                                    onAddToRevision(pin.nameHindi, pin.factsHindi, "भूगोल (Geography)")
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("रिवीजन में जोड़ें")
                            }
                        }
                    }
                }
            }
        }

        // Quick Pin List for Accessibility & Screen Readers
        item {
            Text("सभी स्थान (सीधे चुनें):", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(pins, key = { it.id }) { pin ->
                    FilterChip(
                        selected = selectedPin?.id == pin.id,
                        onClick = { selectedPin = pin; quizMode = false },
                        label = { Text(pin.nameHindi) }
                    )
                }
            }
        }
    }
}

@Composable
private fun InteractiveDiagramsTab(
    onAskAi: (String) -> Unit,
    onAddToRevision: (String, String, String) -> Unit
) {
    var selectedDiagram by remember { mutableStateOf(SuperAppCatalog.geographyDiagrams.first()) }
    var showAnswer by remember(selectedDiagram.id) { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SuperAppCatalog.geographyDiagrams, key = { it.id }) { diag ->
                    FilterChip(
                        selected = selectedDiagram.id == diag.id,
                        onClick = { selectedDiagram = diag },
                        label = { Text(diag.titleHindi) }
                    )
                }
            }
        }

        // Vector Schematic Diagram Canvas
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = NavyDeep,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Science, contentDescription = null, tint = GoldBright)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(selectedDiagram.titleHindi, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(selectedDiagram.subtitleEnglish, style = MaterialTheme.typography.bodySmall, color = GoldBright)
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    DiagramSchematicCanvas(diagramId = selectedDiagram.id)
                }
            }
        }

        // Hindi Explanation & Key Concepts
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("सरल हिंदी व्याख्या", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(selectedDiagram.hindiExplanation, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("प्रमुख अवधारणाएँ:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    selectedDiagram.keyConcepts.forEach { concept ->
                        Text("• $concept", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // Practice Question Card
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("प्रयोगात्मक अभ्यास प्रश्न", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Text(selectedDiagram.practiceQuestion, style = MaterialTheme.typography.bodyMedium)
                    if (showAnswer) {
                        Text(
                            text = "उत्तर: ${selectedDiagram.practiceAnswer}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = StudySuccess
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { showAnswer = !showAnswer }, modifier = Modifier.weight(1f)) {
                            Text(if (showAnswer) "उत्तर छिपाएं" else "उत्तर देखें")
                        }
                        OutlinedButton(
                            onClick = {
                                onAskAi("भूगोल आरेख '${selectedDiagram.titleHindi}' को परीक्षा में कैसे बनाएं, मुख्य लेबल और 3 अभ्यास प्रश्न हिंदी में दें।")
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("AI आरेख गाइड")
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            onAddToRevision(selectedDiagram.titleHindi, selectedDiagram.hindiExplanation, "भूगोल (Geography)")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("स्पैस्ड रिवीजन में जोड़ें")
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagramSchematicCanvas(diagramId: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(175.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0A1D36))
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
            when (diagramId) {
                "diag_rock_cycle" -> {
                    val top = Offset(size.width * 0.5f, size.height * 0.22f)
                    val left = Offset(size.width * 0.22f, size.height * 0.78f)
                    val right = Offset(size.width * 0.78f, size.height * 0.78f)
                    drawLine(GoldBright, top, right, 5f, StrokeCap.Round)
                    drawLine(GoldBright, right, left, 5f, StrokeCap.Round)
                    drawLine(GoldBright, left, top, 5f, StrokeCap.Round)
                    drawCircle(Color(0xFFE05A47), 24.dp.toPx(), top)
                    drawCircle(Color(0xFF2B8A6E), 24.dp.toPx(), right)
                    drawCircle(Color(0xFF5B8DEF), 24.dp.toPx(), left)
                }
                "diag_plate_tectonics" -> {
                    // Divergent center ridge + Convergent subduction
                    drawRect(Color(0xFF2B5B84), Offset(0f, size.height * 0.42f), Size(size.width * 0.45f, size.height * 0.22f))
                    drawRect(Color(0xFF3E6C96), Offset(size.width * 0.55f, size.height * 0.42f), Size(size.width * 0.45f, size.height * 0.22f))
                    drawCircle(LiveCrimson, 18.dp.toPx(), Offset(size.width * 0.5f, size.height * 0.64f))
                    drawLine(GoldBright, Offset(size.width * 0.44f, size.height * 0.30f), Offset(size.width * 0.24f, size.height * 0.30f), 5f)
                    drawLine(GoldBright, Offset(size.width * 0.56f, size.height * 0.30f), Offset(size.width * 0.76f, size.height * 0.30f), 5f)
                }
                "diag_atmospheric_cells" -> {
                    // Earth globe + 3 Hadley/Ferrel/Polar circulation arcs
                    val center = Offset(size.width * 0.35f, size.height * 0.5f)
                    val radius = size.height * 0.42f
                    drawCircle(NavyLight, radius, center)
                    drawCircle(GoldBright, radius, center, style = Stroke(3f))
                    drawLine(GoldBright, Offset(center.x - radius, center.y), Offset(center.x + radius, center.y), 2f)
                    drawCircle(Color(0xFF38BDF8), 16.dp.toPx(), Offset(center.x + radius + 34f, center.y - 26f), style = Stroke(4f))
                    drawCircle(GoldBright, 16.dp.toPx(), Offset(center.x + radius + 34f, center.y + 26f), style = Stroke(4f))
                }
                "diag_pop_pyramid" -> {
                    // Expansive vs Constrictive side-by-side bars
                    val barH = size.height / 7f
                    val widthsLeft = listOf(0.06f, 0.12f, 0.18f, 0.24f, 0.32f, 0.40f)
                    widthsLeft.forEachIndexed { idx, w ->
                        val bw = size.width * w
                        drawRect(GoldBright, Offset(size.width * 0.26f - bw / 2f, idx * barH + 6f), Size(bw, barH - 6f))
                    }
                    val widthsRight = listOf(0.24f, 0.30f, 0.34f, 0.28f, 0.20f, 0.14f)
                    widthsRight.forEachIndexed { idx, w ->
                        val bw = size.width * w
                        drawRect(StudySuccess, Offset(size.width * 0.74f - bw / 2f, idx * barH + 6f), Size(bw, barH - 6f))
                    }
                }
                else -> {
                    // Contour / Monsoon / GIS layered visual
                    for (i in 1..4) {
                        drawOval(
                            color = if (i == 4) GoldBright else Color(0xFF38BDF8).copy(alpha = 0.75f),
                            topLeft = Offset(size.width * (0.1f * i), size.height * (0.09f * i)),
                            size = Size(size.width * (1f - 0.2f * i), size.height * (1f - 0.18f * i)),
                            style = Stroke(width = 3.5f)
                        )
                    }
                }
            }
        }
        val legend = when (diagramId) {
            "diag_rock_cycle" -> "लाल: आग्नेय • हरा: अवसादी • नीला: कायांतरित"
            "diag_plate_tectonics" -> "अपसारी मध्य कटक (मैग्मा उत्थान) व प्लेट गति दिशा"
            "diag_atmospheric_cells" -> "विषुवत रेखा, हैडली (0°-30°), फेरल (30°-60°) व ध्रुवीय कोष्ठ"
            "diag_pop_pyramid" -> "बायाँ: विस्तृत आधार (युवा) • दायाँ: संकुचित आधार (वृद्ध)"
            else -> "समोच्च रेखाएँ / संकेंद्रित भौगोलिक स्तर (उच्चावच एवं परतें)"
        }
        Text(
            text = legend,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.9f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 6.dp)
        )
    }
}
