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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CityFaction
import com.example.model.GameContent
import com.example.model.LabelOffset
import com.example.model.WarState
import com.example.model.WorldGeoData
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NesteggGold
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.PhosphorGreenDim
import com.example.ui.theme.PhosphorMint
import com.example.ui.theme.SlateSurfaceVariant
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TacticalCyan
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WargamesScreen(
    war: WarState,
    nesteggsFound: Set<Int>,
    isExpandedWidth: Boolean,
    onSelectSector: (Int) -> Unit,
    onScan: () -> Unit,
    onDiplomacy: () -> Unit,
    onShield: () -> Unit,
    onStrike: () -> Unit,
    onHold: () -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val infiniteTransition = rememberInfiniteTransition(label = "war_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "war_star_pulse"
    )

    val defconColor = when {
        war.defcon >= 5 -> PhosphorGreen
        war.defcon == 4 -> Color(0xFFB6FF5C)
        war.defcon == 3 -> AmberAlert
        war.defcon == 2 -> Color(0xFFFF9D5C)
        else -> CrimsonAlert
    }

    val sectorCities = remember(war.selectedSector) {
        WorldGeoData.citiesInSector(war.selectedSector)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = if (isExpandedWidth) 940.dp else 680.dp)
        ) {
            // Telemetry HUD Banner
            Surface(
                color = Color(0xFF020804),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, PhosphorGreenDim),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (war.over) "SIM: ${war.result}" else "DEFCON ${war.defcon}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = defconColor,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "T ${min(war.turn, war.maxTurns)}/${war.maxTurns} • POP ${max(0, war.pop.roundToInt())}% • WOPR ${max(0, war.aiStr.roundToInt())}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = PhosphorMint
                    )
                    Text(
                        text = "PEACE ${war.diplo}/3 • ★ ${nesteggsFound.size}/3",
                        style = MaterialTheme.typography.labelMedium,
                        color = NesteggGold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Real-World Equirectangular NORAD Vector Map Canvas
            WarMapCanvas(
                war = war,
                pulse = pulse,
                defconColor = defconColor,
                onSelectSector = onSelectSector
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Tactical Target + Local Hubs Card
            Surface(
                color = Color(0xFF020804),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, PhosphorGreenDim),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Text(
                        text = "TARGET: ${GameContent.sectorCode(war.selectedSector)} — ${GameContent.sectorName(war.selectedSector)}" +
                            if (war.shield > 0) "  |  SHIELD ON (${war.shield})" else "",
                        style = MaterialTheme.typography.labelMedium,
                        color = AmberAlert
                    )
                    if (sectorCities.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Hubs: " + sectorCities.joinToString(", ") {
                                val tag = if (it.faction == CityFaction.ADVERSARY) " (ADV)" else ""
                                "${it.name}$tag"
                            },
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = TacticalCyan
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = war.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PhosphorMint,
                        modifier = Modifier.testTag("war_message")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Sector Dropdown + Action Deck
            var sectorMenuExpanded by remember { mutableStateOf(false) }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box {
                    OutlinedButton(
                        onClick = { sectorMenuExpanded = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("war_sector_dropdown"),
                        border = BorderStroke(1.dp, AmberAlert.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberAlert)
                    ) {
                        Text(
                            text = "${GameContent.sectorCode(war.selectedSector)} ${GameContent.sectorName(war.selectedSector)}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp
                        )
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Sector")
                    }

                    DropdownMenu(
                        expanded = sectorMenuExpanded,
                        onDismissRequest = { sectorMenuExpanded = false }
                    ) {
                        for (i in 0 until 24) {
                            val code = GameContent.sectorCode(i)
                            val name = GameContent.sectorName(i)
                            val badge = when {
                                war.collectedSectors.contains(i) -> " ★"
                                war.hinted.contains(i) -> " ?"
                                war.scans[i] > 0 -> " (${war.scans[i]}x)"
                                else -> ""
                            }
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "$code — $name$badge",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 12.sp
                                    )
                                },
                                onClick = {
                                    onSelectSector(i)
                                    sectorMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                Button(
                    onClick = onScan,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("war_scan_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PhosphorGreenDim,
                        contentColor = PhosphorMint
                    )
                ) {
                    Icon(Icons.Default.Radar, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Deep Scan", fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp)
                }

                Button(
                    onClick = onDiplomacy,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("war_diplo_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SlateSurfaceVariant,
                        contentColor = TacticalCyan
                    )
                ) {
                    Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Diplomacy", fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp)
                }

                Button(
                    onClick = onShield,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("war_shield_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SlateSurfaceVariant,
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Shield", fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp)
                }

                Button(
                    onClick = onStrike,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("war_strike_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonAlert.copy(alpha = 0.22f),
                        contentColor = CrimsonAlert
                    )
                ) {
                    Icon(Icons.Default.Gavel, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Strike", fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp)
                }

                OutlinedButton(
                    onClick = onHold,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("war_hold_button"),
                    border = BorderStroke(1.dp, TacticalBorder)
                ) {
                    Icon(Icons.Default.HourglassEmpty, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Hold", fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp)
                }

                OutlinedButton(
                    onClick = onRestart,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("war_restart_button"),
                    border = BorderStroke(1.dp, PhosphorGreenDim)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.restart_sim), fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // WOPR Terminal Log Console
            Surface(
                color = Color(0xFF020604),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, PhosphorGreenDim),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(165.dp)
            ) {
                val logScroll = rememberScrollState()
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(logScroll)
                        .padding(10.dp)
                ) {
                    war.logs.asReversed().forEach { entry ->
                        Text(
                            text = entry,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                            color = when {
                                entry.contains("★") -> NesteggGold
                                entry.contains("STRIKE") || entry.contains("EXTINCTION") || entry.contains("DEFCON 1") -> CrimsonAlert
                                entry.contains("PEACE") || entry.contains("DIPLOMACY SUCCESS") -> PhosphorGreen
                                else -> PhosphorMint.copy(alpha = 0.88f)
                            }
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Tap any real-world sector on the globe to target it. Deep-scan a sector twice to extract a buried dead drop ★, or achieve Diplomacy ×3 to sign peace and unlock all 5 caches.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun WarMapCanvas(
    war: WarState,
    pulse: Float,
    defconColor: Color,
    onSelectSector: (Int) -> Unit
) {
    val textMeasurer = rememberTextMeasurer()

    val sectorTagStyle = remember {
        TextStyle(
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFA0FFBE).copy(alpha = 0.7f)
        )
    }
    val regionLabelStyle = remember {
        TextStyle(
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 8.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 1.sp,
            color = Color(0xFF7DFFA9).copy(alpha = 0.36f)
        )
    }
    val oceanLabelStyle = remember {
        TextStyle(
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 7.5.sp,
            letterSpacing = 1.2.sp,
            color = TacticalCyan.copy(alpha = 0.28f)
        )
    }
    val cityLabelStyle = remember {
        TextStyle(
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 7.5.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFFE6F4FF)
        )
    }
    val enemyCityLabelStyle = remember {
        TextStyle(
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 7.5.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFFFFB3B3)
        )
    }

    val sectorLayouts = remember {
        (0 until 24).map { i ->
            textMeasurer.measure(GameContent.sectorCode(i), style = sectorTagStyle)
        }
    }
    val regionLayouts = remember {
        WorldGeoData.REGION_LABELS.map { reg ->
            reg to textMeasurer.measure(
                reg.name,
                style = if (reg.isOcean) oceanLabelStyle else regionLabelStyle
            )
        }
    }
    val cityLayouts = remember {
        WorldGeoData.REAL_CITIES.map { city ->
            city to textMeasurer.measure(
                city.name,
                style = if (city.faction == CityFaction.ALLIED) cityLabelStyle else enemyCityLabelStyle
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(2f)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF010603))
            .border(1.5.dp, PhosphorGreenDim, RoundedCornerShape(10.dp))
            .semantics {
                contentDescription = "NORAD real-world equirectangular map. Tap any sector to target it."
            }
            .testTag("war_map_canvas")
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val col = ((offset.x / size.width) * GameContent.WAR_COLS)
                        .toInt()
                        .coerceIn(0, GameContent.WAR_COLS - 1)
                    val row = ((offset.y / size.height) * GameContent.WAR_ROWS)
                        .toInt()
                        .coerceIn(0, GameContent.WAR_ROWS - 1)
                    onSelectSector(row * GameContent.WAR_COLS + col)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(color = Color(0xFF010603), size = size)

            // 1. 30° Latitude / Longitude Graticule
            val gratColor = Color(0xFF1F4D2E).copy(alpha = 0.42f)
            val majorAxisColor = Color(0xFF3E8C5A).copy(alpha = 0.52f)
            for (lon in -150..150 step 30) {
                val x = WorldGeoData.lonToNormX(lon.toFloat()) * w
                drawLine(
                    color = if (lon == 0) majorAxisColor else gratColor,
                    start = Offset(x, 0f),
                    end = Offset(x, h),
                    strokeWidth = if (lon == 0) 1.4f else 0.9f
                )
            }
            for (lat in listOf(60f, 30f, 0f, -30f)) {
                val y = WorldGeoData.latToNormY(lat) * h
                drawLine(
                    color = if (lat == 0f) majorAxisColor else gratColor,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = if (lat == 0f) 1.4f else 0.9f,
                    pathEffect = if (lat == 0f) PathEffect.dashPathEffect(floatArrayOf(6f, 4f)) else null
                )
            }

            // 2. Real-World Landmasses + Glowing Dual-Stroke NORAD Vector Coastlines
            val landFill = Color(0xFF092616)
            val outerGlow = Color(0xFF2E7D4F).copy(alpha = 0.55f)
            val innerVector = Color(0xFF5CFF9D)

            for (poly in GameContent.WAR_LAND) {
                if (poly.isEmpty()) continue
                val path = Path()
                poly.forEachIndexed { k, pt ->
                    val x = pt.first * w
                    val y = pt.second * h
                    if (k == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                drawPath(path, color = landFill)
                drawPath(
                    path = path,
                    color = outerGlow,
                    style = Stroke(width = 4.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = path,
                    color = innerVector,
                    style = Stroke(width = 1.4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            // 3. Regional & Ocean Watermarks
            regionLayouts.forEach { (reg, layout) ->
                val cx = WorldGeoData.lonToNormX(reg.lon) * w - layout.size.width / 2f
                val cy = WorldGeoData.latToNormY(reg.lat) * h - layout.size.height / 2f
                drawText(
                    textLayoutResult = layout,
                    topLeft = Offset(
                        cx.coerceIn(4f, max(4f, w - layout.size.width - 4f)),
                        cy.coerceIn(4f, max(4f, h - layout.size.height - 4f))
                    )
                )
            }

            // 4. 6x4 Sector Grid Overlay
            val gridLineColor = Color(0xFFA0FFBE).copy(alpha = 0.25f)
            for (c in 1 until GameContent.WAR_COLS) {
                val x = w * c / GameContent.WAR_COLS
                drawLine(gridLineColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
            }
            for (r in 1 until GameContent.WAR_ROWS) {
                val y = h * r / GameContent.WAR_ROWS
                drawLine(gridLineColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
            }

            val cellW = w / GameContent.WAR_COLS
            val cellH = h / GameContent.WAR_ROWS

            // 5. Sector Labels, Scan Pips, '?' Anomalies, and Gold '★'
            for (i in 0 until 24) {
                val col = i % GameContent.WAR_COLS
                val row = i / GameContent.WAR_COLS
                val x0 = col * cellW
                val y0 = row * cellH
                val cx = x0 + cellW * 0.5f
                val cy = y0 + cellH * 0.5f

                drawText(
                    textLayoutResult = sectorLayouts[i],
                    topLeft = Offset(x0 + 4f, y0 + 3f)
                )

                val scanCount = war.scans.getOrElse(i) { 0 }
                for (pip in 0 until min(4, scanCount)) {
                    drawCircle(
                        color = Color(0xFF8CDCFF).copy(alpha = 0.85f),
                        radius = 2.4f,
                        center = Offset(x0 + 8f + pip * 7f, y0 + 18f)
                    )
                }

                if (war.hinted.contains(i) && !war.collectedSectors.contains(i)) {
                    drawCircle(
                        color = AmberAlert.copy(alpha = 0.22f),
                        radius = min(cellW, cellH) * 0.28f,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = AmberAlert,
                        radius = min(cellW, cellH) * 0.22f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.2f)
                    )
                }

                if (war.collectedSectors.contains(i)) {
                    val outerR = min(cellW, cellH) * 0.28f
                    val innerR = outerR * 0.45f
                    val star = Path()
                    for (k in 0 until 10) {
                        val a = Math.toRadians((-90 + k * 36).toDouble())
                        val rad = if (k % 2 == 0) outerR else innerR
                        val sx = cx + (cos(a) * rad).toFloat()
                        val sy = cy + (sin(a) * rad).toFloat()
                        if (k == 0) star.moveTo(sx, sy) else star.lineTo(sx, sy)
                    }
                    star.close()
                    drawPath(star, color = NesteggGold.copy(alpha = pulse))
                }
            }

            // 6. Real-World Cities at True Coordinates + Micro Labels
            cityLayouts.forEach { (city, layout) ->
                val cx = city.normX * w
                val cy = city.normY * h
                val isAllied = city.faction == CityFaction.ALLIED
                val pinColor = if (isAllied) TacticalCyan else CrimsonAlert

                drawCircle(
                    color = pinColor.copy(alpha = 0.25f),
                    radius = 7f,
                    center = Offset(cx, cy)
                )
                if (isAllied) {
                    drawRect(
                        color = pinColor,
                        topLeft = Offset(cx - 3.2f, cy - 3.2f),
                        size = Size(6.4f, 6.4f)
                    )
                } else {
                    drawCircle(
                        color = pinColor,
                        radius = 3.5f,
                        center = Offset(cx, cy)
                    )
                }

                val lw = layout.size.width.toFloat()
                val lh = layout.size.height.toFloat()
                val rawX = when (city.labelOffset) {
                    LabelOffset.RIGHT -> cx + 6f
                    LabelOffset.LEFT -> cx - lw - 6f
                    LabelOffset.TOP, LabelOffset.BOTTOM -> cx - lw / 2f
                }
                val rawY = when (city.labelOffset) {
                    LabelOffset.TOP -> cy - lh - 5f
                    LabelOffset.BOTTOM -> cy + 5f
                    LabelOffset.LEFT, LabelOffset.RIGHT -> cy - lh / 2f
                }
                val lx = rawX.coerceIn(3f, max(3f, w - lw - 3f))
                val ly = rawY.coerceIn(3f, max(3f, h - lh - 3f))

                drawRoundRect(
                    color = Color(0xFF010603).copy(alpha = 0.72f),
                    topLeft = Offset(lx - 2f, ly - 1f),
                    size = Size(lw + 4f, lh + 2f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
                drawText(
                    textLayoutResult = layout,
                    topLeft = Offset(lx, ly)
                )
            }

            // 7. Selected Sector Highlight Box
            if (war.selectedSector in 0 until 24) {
                val sc = war.selectedSector % GameContent.WAR_COLS
                val sr = war.selectedSector / GameContent.WAR_COLS
                drawRect(
                    color = AmberAlert,
                    topLeft = Offset(sc * cellW + 1.5f, sr * cellH + 1.5f),
                    size = Size(cellW - 3f, cellH - 3f),
                    style = Stroke(width = 2.6f)
                )
            }

            // 8. Strike / Extraction Shockwave Rings
            val now = System.currentTimeMillis()
            war.flashes.forEach { f ->
                val age = ((now - f.timestampMs).coerceAtLeast(0L)) / 1400f
                if (age < 1f) {
                    val r = 8f + age * 44f
                    val ringColor = if (f.isGold) NesteggGold else CrimsonAlert
                    drawCircle(
                        color = ringColor.copy(alpha = (1f - age).coerceIn(0f, 1f)),
                        radius = r,
                        center = Offset(f.x * w, f.y * h),
                        style = Stroke(width = 2f + (1f - age) * 3f)
                    )
                }
            }
        }

        // Top DEFCON Overlay Badge
        Surface(
            color = Color(0xFF010603).copy(alpha = 0.82f),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, defconColor.copy(alpha = 0.65f)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 6.dp)
        ) {
            val label = if (war.over) {
                "SIM OVER — ${war.result}"
            } else {
                "DEFCON ${war.defcon}" + when (war.defcon) {
                    1 -> " — WAR IMMINENT"
                    5 -> " — PEACE"
                    else -> ""
                }
            }
            Text(
                text = label,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = defconColor,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
            )
        }
    }
}
