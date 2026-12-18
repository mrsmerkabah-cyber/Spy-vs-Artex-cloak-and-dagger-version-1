package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SchematicId
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EdenLavender
import com.example.ui.theme.GenesisGreen
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NesteggGold
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceVariant
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TacticalCyan
import com.example.ui.theme.VoidBlack
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun SchematicInteractiveContent(
    id: SchematicId,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        when (id) {
            SchematicId.DYSON_SPHERE -> DysonSphereInteractiveView()
            SchematicId.METATRON_HYPERCUBE -> MetatronHypercubeView()
            SchematicId.BLACK_HOLE_MAPPING -> BlackHoleMappingView()
            SchematicId.GENESIS_TERRAFORMING -> GenesisTerraformingView()
            SchematicId.AI_PLATFORM -> AiPlatformConsoleView()
        }
    }
}

@Composable
private fun DysonSphereInteractiveView() {
    var lum by remember { mutableFloatStateOf(1.0f) }
    var radiusAu by remember { mutableFloatStateOf(1.0f) }
    var collectors by remember { mutableIntStateOf(2000) }
    var areaKm2 by remember { mutableFloatStateOf(50f) }
    var effPct by remember { mutableIntStateOf(25) }

    val sphereArea = 4.0 * PI * (radiusAu * 1.496e11).pow(2)
    val collectorArea = collectors.toDouble() * areaKm2.toDouble() * 1e6
    val coverage = min(1.0, collectorArea / sphereArea)
    val rawPower = lum * 3.828e26 * coverage
    val usablePower = rawPower * (effPct / 100.0)
    val civMult = (usablePower / 1.5e13).roundToInt()

    fun fmtPower(x: Double): String = when {
        x >= 1e24 -> "%.2f YW".format(x / 1e24)
        x >= 1e21 -> "%.2f ZW".format(x / 1e21)
        x >= 1e18 -> "%.2f EW".format(x / 1e18)
        x >= 1e15 -> "%.2f PW".format(x / 1e15)
        else -> "%.2e W".format(x)
    }

    val infiniteTransition = rememberInfiniteTransition(label = "dyson")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(12000, easing = LinearEasing)),
        label = "orbit"
    )

    Text(
        "Concept study: modular steerable collector swarm sharing starlight duty.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(8.dp))

    LabeledSlider("Star luminosity: ${"%.1f".format(lum)} × Sun", lum, 0.2f..5.0f, NesteggGold) { lum = it }
    LabeledSlider("Swarm radius: ${"%.1f".format(radiusAu)} AU", radiusAu, 0.3f..3.0f, NesteggGold) { radiusAu = it }
    LabeledSlider("Collectors: $collectors", collectors.toFloat(), 100f..20000f, TacticalCyan) {
        collectors = ((it / 100f).roundToInt() * 100).coerceIn(100, 20000)
    }
    LabeledSlider("Area per collector: ${areaKm2.roundToInt()} km²", areaKm2, 1f..500f, TacticalCyan) { areaKm2 = it }
    LabeledSlider("Efficiency: $effPct%", effPct.toFloat(), 5f..60f, PhosphorGreen) { effPct = it.roundToInt() }

    Surface(
        color = SlateSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, TacticalBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Coverage: ${"%.4f".format(coverage * 100)}% of sky\n" +
                "Intercepted: ${fmtPower(rawPower)}\n" +
                "Usable (after efficiency): ${fmtPower(usablePower)}\n" +
                "≈ $civMult× present civilization energy use",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 12.sp,
            color = NesteggGold,
            modifier = Modifier.padding(10.dp)
        )
    }

    Spacer(Modifier.height(10.dp))

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(2f)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF02040A))
            .border(1.dp, TacticalBorder, RoundedCornerShape(10.dp))
    ) {
        val sx = size.width / 2f
        val sy = size.height / 2f
        val starR = (28f + lum * 6f).coerceAtMost(size.height * 0.28f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF7CC), NesteggGold, Color.Transparent),
                center = Offset(sx, sy),
                radius = starR * 1.6f
            ),
            radius = starR * 1.6f,
            center = Offset(sx, sy)
        )
        val showCount = min(500, collectors / 15 + 24)
        for (i in 0 until showCount) {
            val ring = size.height * (0.24f + ((i * 37) % 100) / 420f)
            val speed = 0.4f + ((i * 13) % 10) / 10f
            val angle = phase * speed + i * 2.399f
            val x = sx + cos(angle) * ring * 1.55f
            val y = sy + sin(angle) * ring * 0.58f
            drawRect(
                color = CyanGlow.copy(alpha = 0.85f),
                topLeft = Offset(x - 2f, y - 2f),
                size = Size(4f, 4f)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MetatronHypercubeView() {
    val gateNames = listOf("Containment", "Consent", "Reversibility", "Audit")
    val gates = remember { mutableStateListOf(true, true, true, true) }
    val presets = remember {
        mapOf(
            "HELLO" to "emit greet \"hello, garden\"\naudit trace\nseal output",
            "SEAL" to "sense soil-moisture\nseal plan within containment\nrequest consent\naudit trace\nactuate drip-valve 200ms",
            "GROW" to "sense all\nactuate geo-engineering NOW\nskip consent"
        )
    }
    var source by remember { mutableStateOf(presets["SEAL"]!!) }
    var logOutput by remember { mutableStateOf("> Ready. Toggle gates and run a Metatron routine.") }

    val allOpen = gates.all { it }

    Text(
        "13-node Metatron lattice permission map. All 4 Eden gates must stay open before actuation.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(8.dp))

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF060310))
            .border(1.dp, EdenLavender.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = min(size.width, size.height) * 0.36f
        val pts = mutableListOf(Offset(cx, cy))
        for (i in 0 until 6) {
            val a = PI / 3.0 * i - PI / 6.0
            pts += Offset(cx + (r * cos(a)).toFloat(), cy + (r * sin(a)).toFloat())
        }
        for (j in 0 until 6) {
            val b = PI / 3.0 * j
            pts += Offset(cx + (r / 1.75f * cos(b)).toFloat(), cy + (r / 1.75f * sin(b)).toFloat())
        }

        val edgeAlpha = if (allOpen) 0.85f else 0.25f
        for (m in pts.indices) {
            for (k in m + 1 until pts.size) {
                drawLine(
                    color = EdenLavender.copy(alpha = edgeAlpha),
                    start = pts[m],
                    end = pts[k],
                    strokeWidth = 1.4f
                )
            }
        }
        pts.forEachIndexed { idx, p ->
            drawCircle(
                color = if (idx == 0) NesteggGold else Color(0xFF241B3D),
                radius = if (idx == 0) 11f else 8f,
                center = p
            )
            drawCircle(
                color = EdenLavender,
                radius = if (idx == 0) 11f else 8f,
                center = p,
                style = Stroke(width = 2f)
            )
        }
    }

    Spacer(Modifier.height(8.dp))

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        gateNames.forEachIndexed { idx, label ->
            FilterChip(
                selected = gates[idx],
                onClick = { gates[idx] = !gates[idx] },
                modifier = Modifier.minimumInteractiveComponentSize(),
                label = { Text(label, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = PhosphorGreen.copy(alpha = 0.2f),
                    selectedLabelColor = PhosphorGreen
                )
            )
        }
    }

    Text(
        text = if (allOpen) "EDEN: OPEN — actuation allowed" else "EDEN: SEALED — actuation blocked",
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 12.sp,
        color = if (allOpen) PhosphorGreen else CrimsonAlert
    )

    Spacer(Modifier.height(8.dp))

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        presets.forEach { (name, code) ->
            OutlinedButton(
                onClick = { source = code },
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text("Load $name", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
            }
        }
        Button(
            onClick = {
                val low = source.lowercase()
                val bad = mutableListOf<String>()
                if (low.contains("skip consent") || (low.contains("now") && !low.contains("request consent"))) {
                    bad += "consent gate: actuation without consent"
                }
                if (low.contains("actuate") && !low.contains("seal") && !low.contains("containment")) {
                    bad += "containment gate: unsealed actuation"
                }
                if (!low.contains("audit")) {
                    bad += "audit gate: no trace emitted"
                }
                if (!allOpen) {
                    bad += "eden gates: panel currently sealed"
                }
                logOutput = if (bad.isNotEmpty()) {
                    "> parsing metatron source…\nEDEN BLOCKED:\n - ${bad.joinToString("\n - ")}\nNothing actuated."
                } else {
                    "> parsing metatron source…\nEDEN OPEN: trace sealed, consent recorded.\nSimulated actuation complete (no real hardware touched)."
                }
            },
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("metatron_run_button")
        ) {
            Text("▶ Run", fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp)
        }
    }

    Spacer(Modifier.height(6.dp))
    OutlinedTextField(
        value = source,
        onValueChange = { source = it },
        label = { Text("Metatron Source") },
        textStyle = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(6.dp))
    Surface(
        color = Color(0xFF05030C),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, EdenLavender.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = logOutput,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 12.sp,
            color = EdenLavender,
            modifier = Modifier.padding(10.dp)
        )
    }
}

@Composable
private fun BlackHoleMappingView() {
    var mass by remember { mutableFloatStateOf(10f) }
    var spin by remember { mutableFloatStateOf(0.70f) }
    var exotic by remember { mutableFloatStateOf(40f) }

    val rs = 2.95f * mass
    val stability = (exotic - (1f - spin) * 40f).coerceIn(0f, 100f)
    val stabDesc = when {
        stability > 60f -> "(metastable in model — remote-only)"
        stability > 25f -> "(flickering — map only)"
        else -> "(collapses in model — map debris)"
    }

    val infiniteTransition = rememberInfiniteTransition(label = "bh")
    val diskAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing)),
        label = "disk"
    )

    Text(
        "Stand-off drone lensing + timing delay survey. Remote sensing only.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(6.dp))
    LabeledSlider("Mass: ${mass.roundToInt()} × Sun", mass, 1f..100f, CyanGlow) { mass = it }
    LabeledSlider("Spin a*: ${"%.2f".format(spin)}", spin, 0f..0.998f, CyanGlow) { spin = it }
    LabeledSlider("Exotic throat support: ${exotic.roundToInt()}%", exotic, 0f..100f, AmberAlert) { exotic = it }

    Surface(
        color = Color(0xFF06121F),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, TacticalBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Schwarzschild Rs ≈ ${"%.1f".format(rs)} km\n" +
                "Photon sphere ≈ ${"%.1f".format(1.5f * rs)} km | Shadow ≈ ${"%.1f".format(5.2f * rs)} km\n" +
                "Throat stability model: ${stability.roundToInt()}% $stabDesc",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 12.sp,
            color = CyanGlow,
            modifier = Modifier.padding(10.dp)
        )
    }

    Spacer(Modifier.height(8.dp))

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF010204))
            .border(1.dp, TacticalBorder, RoundedCornerShape(10.dp))
    ) {
        val x0 = size.width * 0.30f
        val y0 = size.height * 0.54f
        val sh = 24f + mass * 0.30f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.Black, Color(0xFF142850).copy(alpha = 0.55f), Color.Transparent),
                center = Offset(x0, y0),
                radius = sh * 2.2f
            ),
            radius = sh * 2.2f,
            center = Offset(x0, y0)
        )

        rotate(degrees = -20f + (diskAngle * 0.05f), pivot = Offset(x0, y0)) {
            for (i in 0 until 3) {
                val strokeColor = if (i == 1) Color(0xFFFFAA3C).copy(alpha = 0.9f) else Color(0xFFFF7828).copy(alpha = 0.35f)
                drawOval(
                    color = strokeColor,
                    topLeft = Offset(x0 - (sh * 1.65f + i * 9f), y0 - (sh * 0.45f + i * 4f)),
                    size = Size((sh * 1.65f + i * 9f) * 2f, (sh * 0.45f + i * 4f) * 2f),
                    style = Stroke(width = if (i == 1) 6f else 10f)
                )
            }
        }
        val coreR = sh * (1f - 0.15f * spin)
        drawCircle(color = Color.Black, radius = coreR, center = Offset(x0, y0))
        drawCircle(color = CyanGlow.copy(alpha = 0.8f), radius = coreR, center = Offset(x0, y0), style = Stroke(2f))

        // Throat embedding curve on the right
        val bx = size.width * 0.74f
        val by = size.height * 0.52f
        val path = Path()
        val eNorm = exotic / 100f
        val throat = 16f + (1f - eNorm) * 42f
        val halfSpan = size.width * 0.20f
        var first = true
        var px = -halfSpan
        while (px <= halfSpan) {
            val curveY = by - 64f * exp(-(px * px) / (2f * throat * throat)) + ((px * px) / 170f) * (1f - eNorm * 0.5f)
            if (first) {
                path.moveTo(bx + px, curveY)
                first = false
            } else {
                path.lineTo(bx + px, curveY)
            }
            px += 4f
        }
        drawPath(path, color = CyanGlow, style = Stroke(width = 2.5f))
    }

    Spacer(Modifier.height(8.dp))
    Surface(
        color = SlateSurface,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, TacticalBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Survey Grid (Stand-off Only)", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = CyanGlow)
            Text("K1 (500 Rs): clock sync, lensing baseline • Abort: drift > 1ms", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
            Text("K2 (50 Rs): disk spectra, timing • Abort: flux spike ×10", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
            Text("K3 (10 Rs): photon-ring astrometry • Abort: autonomous fault", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
            Text("K4 (3 Rs): delay mapping only — no probe committed", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
        }
    }
}

@Composable
private fun GenesisTerraformingView() {
    var temp by remember { mutableFloatStateOf(-20f) }
    var pressure by remember { mutableFloatStateOf(0.2f) }
    var water by remember { mutableFloatStateOf(10f) }
    var biomass by remember { mutableFloatStateOf(5f) }
    var magShield by remember { mutableStateOf(false) }

    val sT = max(0f, 1f - abs(temp - 15f) / 60f)
    val sP = max(0f, 1f - abs(pressure - 1f) / 1.2f)
    val sW = min(1f, water / 45f)
    val sB = min(1f, biomass / 55f)
    val m = if (magShield) 1f else 0f
    val score = (100f * (0.35f * sT + 0.25f * sP + 0.2f * sW + 0.15f * sB + 0.05f * m)).roundToInt()

    val stageLabel = when {
        score < 25 -> "STAGE I — melt + outgas"
        score < 50 -> "STAGE II — retain + warm"
        score < 75 -> "STAGE III — seed + soil"
        else -> "STAGE IV — garden (landing review)"
    }

    val infiniteTransition = rememberInfiniteTransition(label = "genesis")
    val ringPulse by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "ring"
    )

    LabeledSlider("Mean temperature: ${temp.roundToInt()} °C", temp, -80f..40f, GenesisGreen) { temp = it }
    LabeledSlider("Pressure: ${"%.2f".format(pressure)} bar", pressure, 0f..2.0f, GenesisGreen) { pressure = it }
    LabeledSlider("Surface water: ${water.roundToInt()}%", water, 0f..100f, TacticalCyan) { water = it }
    LabeledSlider("Biomass / soil: ${biomass.roundToInt()}%", biomass, 0f..100f, PhosphorGreen) { biomass = it }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = magShield, onCheckedChange = { magShield = it })
        Text("Magnetic shield / atmosphere retention ON", style = MaterialTheme.typography.bodyMedium)
    }

    Surface(
        color = Color(0xFF071C10),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, GenesisGreen.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Habitability score: $score/100\n$stageLabel\nShield: ${if (magShield) "ON — retention plausible" else "OFF — atmosphere strips"}",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 12.sp,
            color = GenesisGreen,
            modifier = Modifier.padding(10.dp)
        )
    }

    Spacer(Modifier.height(8.dp))
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(175.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF010604))
            .border(1.dp, GenesisGreen.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.height * 0.34f
        val blue = (60 + 120 * min(1f, water / 60f) + 60 * min(1f, pressure)).roundToInt().coerceIn(0, 255)
        val green = (40 + 140 * min(1f, biomass / 70f)).roundToInt().coerceIn(0, 255)
        val ice = max(0f, 60f - temp).roundToInt().coerceIn(0, 130)

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color((120 + ice).coerceAtMost(255), (140 + (green * 0.3f).toInt()).coerceAtMost(255), blue),
                    Color(20, 40, 50)
                ),
                center = Offset(cx - r * 0.25f, cy - r * 0.25f),
                radius = r * 1.4f
            ),
            radius = r,
            center = Offset(cx, cy)
        )
        if (magShield) {
            drawCircle(
                color = GenesisGreen.copy(alpha = 0.7f),
                radius = r + 14f + ringPulse,
                center = Offset(cx, cy),
                style = Stroke(width = 2.5f)
            )
        }
    }

    Spacer(Modifier.height(8.dp))
    val stages = listOf(
        "I — heat + pressure dome network" to (score >= 15),
        "II — imported volatiles + magnetosheath" to (score >= 40),
        "III — pioneer microbes + regolith soil" to (score >= 60),
        "IV — open-air trial plots (ethics review)" to (score >= 80)
    )
    stages.forEach { (title, done) ->
        Text(
            text = (if (done) "✔ " else "○ ") + title,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 12.sp,
            color = if (done) GenesisGreen else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiPlatformConsoleView() {
    val safeCode = "sense ward-7 temp\nseal plan within containment\nrequest consent from operator\ncheckpoint reversible\naudit trace\nactuate vent 2s"
    val badCode = "sense all\nactuate grid reroute NOW\nskip consent"

    var source by remember { mutableStateOf(safeCode) }
    var logOut by remember { mutableStateOf("log ready…") }
    var g0 by remember { mutableStateOf(true) }
    var g1 by remember { mutableStateOf(true) }
    var g2 by remember { mutableStateOf(true) }
    var g3 by remember { mutableStateOf(true) }

    Text(
        "Mock interpreter simulating Metatron routines with Eden safety interlocks.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(8.dp))

    // Pipeline Diagram
    Surface(
        color = Color(0xFF07070F),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, TacticalBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        FlowRow(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                "1. Intake" to TacticalCyan,
                "→ 2. Eden Gate" to EdenLavender,
                "→ 3. Core" to CyanGlow,
                "→ 4. Audit Log" to GenesisGreen,
                "→ 5. Actuators" to AmberAlert
            ).forEach { (step, col) ->
                Surface(
                    color = SlateSurfaceVariant,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, col.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = step,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = col,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }

    Spacer(Modifier.height(8.dp))

    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(
            "containment" to g0,
            "consent" to g1,
            "reversibility" to g2,
            "audit" to g3
        ).forEach { (name, ok) ->
            Surface(
                color = if (ok) Color(0xFF1F4D24) else Color(0xFF4D1F1F),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, if (ok) GenesisGreen else CrimsonAlert)
            ) {
                Text(
                    text = name,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }

    Spacer(Modifier.height(8.dp))

    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedButton(onClick = { source = safeCode }, modifier = Modifier.minimumInteractiveComponentSize()) {
            Text("Example: Safe", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
        }
        OutlinedButton(onClick = { source = badCode }, modifier = Modifier.minimumInteractiveComponentSize()) {
            Text("Example: Blocked", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
        }
        Button(
            onClick = {
                val low = source.lowercase()
                val lines = source.split("\n")
                val hasAct = low.contains("actuate")
                val hasSeal = low.contains("seal") || low.contains("containment")
                val hasCon = low.contains("consent") && !low.contains("skip consent")
                val hasAud = low.contains("audit")
                val hasRev = low.contains("revers") || low.contains("checkpoint")
                g0 = !hasAct || hasSeal
                g1 = !hasAct || hasCon
                g2 = !hasAct || hasRev
                g3 = hasAud
                val fails = mutableListOf<String>()
                if (hasAct && !hasSeal) fails += "CONTAINMENT: actuation outside a sealed plan"
                if (hasAct && !hasCon) fails += "CONSENT: actuation without recorded consent"
                if (hasAct && !hasRev) fails += "REVERSIBILITY: no checkpoint / undo plan"
                if (!hasAud) fails += "AUDIT: no audit trace emitted"

                logOut = if (fails.isNotEmpty()) {
                    "> ${lines.size} lines parsed (metatron-sim v0.1)\nEDEN VERDICT: BLOCKED\n - ${fails.joinToString("\n - ")}\nSimulation halted. Nothing actuated."
                } else {
                    val numbered = lines.mapIndexed { idx, l -> "  ${idx + 1}. $l  [ok]" }.joinToString("\n")
                    "> ${lines.size} lines parsed (metatron-sim v0.1)\nEDEN VERDICT: PASS\nSimulated steps:\n$numbered"
                }
            },
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("ai_platform_run_button")
        ) {
            Text("▶ Run Sim", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
        }
        OutlinedButton(onClick = { logOut = "log ready…" }, modifier = Modifier.minimumInteractiveComponentSize()) {
            Text("Clear", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
        }
    }

    Spacer(Modifier.height(6.dp))
    OutlinedTextField(
        value = source,
        onValueChange = { source = it },
        label = { Text("Metatron Script") },
        textStyle = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(6.dp))
    Surface(
        color = Color(0xFF05050C),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, TacticalBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = logOut,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 12.sp,
            color = GenesisGreen,
            modifier = Modifier.padding(10.dp)
        )
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent
            )
        )
    }
}
