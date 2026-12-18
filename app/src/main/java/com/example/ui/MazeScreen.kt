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
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GameContent
import com.example.model.MazeState
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NesteggGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceVariant
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TacticalCyan
import com.example.ui.theme.VoidBlack
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun MazeScreen(
    maze: MazeState,
    nesteggsFound: Set<Int>,
    archiveUnlocked: Boolean,
    isExpandedWidth: Boolean,
    onMove: (Int, Int) -> Unit,
    onRestartLevel: () -> Unit,
    onSelectLevel: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "maze_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_pulse"
    )

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = if (isExpandedWidth) 880.dp else 560.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Level Selector + HUD
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val levels = listOf(0, 1, 2) + if (archiveUnlocked || nesteggsFound.size >= 3) listOf(3) else emptyList()
                levels.forEach { idx ->
                    val selected = maze.levelIndex == idx
                    val hasEgg = nesteggsFound.contains(idx)
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectLevel(idx) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("maze_level_chip_$idx"),
                        label = {
                            Text(
                                text = if (idx == 3) "★ L4" else "L${idx + 1}" + if (hasEgg) " ★" else "",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (idx == 3) NesteggGold.copy(alpha = 0.22f) else PhosphorGreen.copy(alpha = 0.18f),
                            selectedLabelColor = if (idx == 3) NesteggGold else PhosphorGreen
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Telemetry HUD Strip
            Surface(
                color = SlateSurface,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, TacticalBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                val shownLevel = if (maze.levelIndex < 3) "${maze.levelIndex + 1}/3" else "4/3 SECRET"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "LVL $shownLevel",
                        style = MaterialTheme.typography.labelLarge,
                        color = TacticalCyan
                    )
                    Text(
                        text = "CHIPS ${maze.chipsGot}/${maze.chipsTotal}",
                        style = MaterialTheme.typography.labelLarge,
                        color = PhosphorGreen
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = NesteggGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${nesteggsFound.size}/3",
                            style = MaterialTheme.typography.labelLarge,
                            color = NesteggGold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (isExpandedWidth) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MazeCanvasBoard(
                        maze = maze,
                        pulse = pulse,
                        onMove = onMove,
                        modifier = Modifier.weight(1f)
                    )
                    Column(
                        modifier = Modifier.width(240.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        MazeStatusCard(maze.message)
                        Spacer(modifier = Modifier.height(16.dp))
                        MazeControlsPad(onMove = onMove, onRestartLevel = onRestartLevel)
                    }
                }
            } else {
                MazeCanvasBoard(
                    maze = maze,
                    pulse = pulse,
                    onMove = onMove,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                MazeStatusCard(maze.message)
                Spacer(modifier = Modifier.height(12.dp))
                MazeControlsPad(onMove = onMove, onRestartLevel = onRestartLevel)
            }
        }
    }
}

@Composable
private fun MazeCanvasBoard(
    maze: MazeState,
    pulse: Float,
    onMove: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isSecret = GameContent.MAZE_LEVELS.getOrNull(maze.levelIndex)?.isSecret == true
    var dragAccX by remember { mutableFloatStateOf(0f) }
    var dragAccY by remember { mutableFloatStateOf(0f) }
    val stepThresholdPx = 52f

    Box(
        modifier = modifier
            .widthIn(max = 460.dp)
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(VoidBlack)
            .border(1.5.dp, if (isSecret) NesteggGold else TacticalBorder, RoundedCornerShape(12.dp))
            .semantics {
                contentDescription = "Maze heist grid board. Swipe or use D-pad buttons to move."
            }
            .testTag("maze_canvas")
            .pointerInput(maze.levelIndex) {
                detectDragGestures(
                    onDragStart = {
                        dragAccX = 0f
                        dragAccY = 0f
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        dragAccX += dragAmount.x
                        dragAccY += dragAmount.y
                        if (abs(dragAccX) >= stepThresholdPx || abs(dragAccY) >= stepThresholdPx) {
                            if (abs(dragAccX) > abs(dragAccY)) {
                                onMove(if (dragAccX > 0) 1 else -1, 0)
                            } else {
                                onMove(0, if (dragAccY > 0) 1 else -1)
                            }
                            dragAccX = 0f
                            dragAccY = 0f
                        }
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val grid = maze.grid
            if (grid.isEmpty()) return@Canvas
            val rows = grid.size
            val cols = grid[0].size
            val tw = size.width / cols
            val th = size.height / rows

            drawRect(color = VoidBlack, size = size)

            for (y in 0 until rows) {
                for (x in 0 until cols) {
                    val cell = grid[y][x]
                    val orig = GameContent.MAZE_LEVELS.getOrNull(maze.levelIndex)?.map
                        ?.getOrNull(y)?.getOrNull(x)
                    val shown = if (orig == '*' && cell == '*' && !maze.discoveredNesteggTiles.contains(x to y)) {
                        '#'
                    } else {
                        cell
                    }
                    val px = x * tw
                    val py = y * th

                    if (shown == '#') {
                        drawRect(
                            color = Color(0xFF1C2635),
                            topLeft = Offset(px, py),
                            size = Size(tw, th)
                        )
                        drawRect(
                            color = Color(0xFF0A0E14),
                            topLeft = Offset(px + 0.5f, py + 0.5f),
                            size = Size(tw - 1f, th - 1f),
                            style = Stroke(width = 1f)
                        )
                    } else {
                        drawRect(
                            color = if (isSecret) Color(0xFF0D1A12) else Color(0xFF0A0F16),
                            topLeft = Offset(px, py),
                            size = Size(tw, th)
                        )
                        when (shown) {
                            'o' -> {
                                val r = min(tw, th) * 0.24f
                                drawCircle(
                                    color = PhosphorGreen.copy(alpha = 0.28f),
                                    radius = r * 1.45f,
                                    center = Offset(px + tw / 2f, py + th / 2f)
                                )
                                drawCircle(
                                    color = PhosphorGreen,
                                    radius = r,
                                    center = Offset(px + tw / 2f, py + th / 2f)
                                )
                            }
                            'E' -> {
                                val locked = maze.chipsGot < maze.chipsTotal
                                val portalColor = if (locked) TacticalCyan.copy(alpha = 0.45f) else TacticalCyan
                                drawRect(
                                    color = portalColor,
                                    topLeft = Offset(px + 2f, py + 2f),
                                    size = Size(tw - 4f, th - 4f)
                                )
                                drawRect(
                                    color = Color.White.copy(alpha = if (locked) 0.35f else 0.9f),
                                    topLeft = Offset(px + tw * 0.25f, py + th * 0.25f),
                                    size = Size(tw * 0.5f, th * 0.5f),
                                    style = Stroke(width = 2f)
                                )
                            }
                            '*' -> {
                                val cx = px + tw / 2f
                                val cy = py + th / 2f
                                val outerR = min(tw, th) * 0.42f
                                val innerR = outerR * 0.44f
                                val starPath = Path()
                                for (i in 0 until 10) {
                                    val angle = Math.toRadians((-90 + i * 36).toDouble())
                                    val rad = if (i % 2 == 0) outerR else innerR
                                    val sx = cx + (cos(angle) * rad).toFloat()
                                    val sy = cy + (sin(angle) * rad).toFloat()
                                    if (i == 0) starPath.moveTo(sx, sy) else starPath.lineTo(sx, sy)
                                }
                                starPath.close()
                                drawPath(
                                    path = starPath,
                                    color = NesteggGold.copy(alpha = pulse)
                                )
                            }
                        }
                    }
                }
            }

            // Player agent
            val px = maze.playerX * tw
            val py = maze.playerY * th
            drawRect(
                color = CrimsonAlert,
                topLeft = Offset(px + tw * 0.14f, py + th * 0.14f),
                size = Size(tw * 0.72f, th * 0.72f)
            )
            drawRect(
                color = Color.White,
                topLeft = Offset(px + tw * 0.28f, py + th * 0.28f),
                size = Size(tw * 0.2f, th * 0.2f)
            )
        }

        if (isSecret) {
            Surface(
                color = VoidBlack.copy(alpha = 0.82f),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, NesteggGold),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp)
            ) {
                Text(
                    text = "★ SECRET ARCHIVE CORE ★",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = NesteggGold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun MazeStatusCard(message: String) {
    Surface(
        color = ObsidianBg,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, TacticalBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.labelMedium,
            color = AmberAlert,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("maze_status_message")
        )
    }
}

@Composable
private fun MazeControlsPad(
    onMove: (Int, Int) -> Unit,
    onRestartLevel: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        FilledTonalButton(
            onClick = { onMove(0, -1) },
            modifier = Modifier
                .size(width = 72.dp, height = 52.dp)
                .testTag("dpad_up"),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = SlateSurfaceVariant,
                contentColor = TacticalCyan
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Move Up")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledTonalButton(
                onClick = { onMove(-1, 0) },
                modifier = Modifier
                    .size(width = 72.dp, height = 52.dp)
                    .testTag("dpad_left"),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = SlateSurfaceVariant,
                    contentColor = TacticalCyan
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Move Left")
            }

            FilledTonalButton(
                onClick = { onMove(0, 1) },
                modifier = Modifier
                    .size(width = 72.dp, height = 52.dp)
                    .testTag("dpad_down"),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = SlateSurfaceVariant,
                    contentColor = TacticalCyan
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Move Down")
            }

            FilledTonalButton(
                onClick = { onMove(1, 0) },
                modifier = Modifier
                    .size(width = 72.dp, height = 52.dp)
                    .testTag("dpad_right"),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = SlateSurfaceVariant,
                    contentColor = TacticalCyan
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Move Right")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onRestartLevel,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("maze_restart_button"),
            border = BorderStroke(1.dp, TacticalBorder)
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = stringResource(R.string.restart_level))
        }
    }
}
