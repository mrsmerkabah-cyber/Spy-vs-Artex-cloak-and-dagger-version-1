package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.GameMode
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NesteggGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceVariant
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TacticalCyan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NesteggDualApp(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.bannerNotification) {
        val msg = uiState.bannerNotification
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBannerNotification()
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isExpandedWidth = maxWidth >= 720.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = ObsidianBg,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = SlateSurface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Explore,
                                contentDescription = null,
                                tint = NesteggGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "${uiState.unlockedCacheCount}/5 caches open",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    color = if (uiState.archiveUnlocked) NesteggGold else TacticalCyan
                                )
                            }
                        }
                    },
                    actions = {
                        Surface(
                            color = SlateSurfaceVariant,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, NesteggGold.copy(alpha = 0.6f)),
                            modifier = Modifier.padding(end = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Nesteggs found",
                                    tint = NesteggGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${uiState.nesteggsFound.size}/3",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NesteggGold
                                )
                            }
                        }

                        IconButton(
                            onClick = { viewModel.toggleSound() },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("sound_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (uiState.soundEnabled) {
                                    Icons.AutoMirrored.Filled.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Filled.VolumeOff
                                },
                                contentDescription = stringResource(
                                    if (uiState.soundEnabled) R.string.sound_toggle_on else R.string.sound_toggle_off
                                ),
                                tint = if (uiState.soundEnabled) PhosphorGreen else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        IconButton(
                            onClick = { viewModel.setHelpDialogVisible(true) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("help_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                                contentDescription = stringResource(R.string.how_to_play)
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (!isExpandedWidth) {
                    NavigationBar(
                        containerColor = SlateSurface,
                        tonalElevation = 4.dp
                    ) {
                        NavigationBarItem(
                            selected = uiState.mode == GameMode.MAZE,
                            onClick = { viewModel.setMode(GameMode.MAZE) },
                            icon = { Icon(Icons.Default.GridView, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_maze)) },
                            modifier = Modifier.testTag("nav_maze"),
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PhosphorGreen,
                                selectedTextColor = PhosphorGreen,
                                indicatorColor = PhosphorGreen.copy(alpha = 0.16f)
                            )
                        )
                        NavigationBarItem(
                            selected = uiState.mode == GameMode.WARGAMES,
                            onClick = { viewModel.setMode(GameMode.WARGAMES) },
                            icon = { Icon(Icons.Default.Public, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_wargames)) },
                            modifier = Modifier.testTag("nav_wargames"),
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CrimsonAlert,
                                selectedTextColor = CrimsonAlert,
                                indicatorColor = CrimsonAlert.copy(alpha = 0.16f)
                            )
                        )
                        NavigationBarItem(
                            selected = uiState.mode == GameMode.ARCHIVE,
                            onClick = { viewModel.setMode(GameMode.ARCHIVE) },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (uiState.unlockedCacheCount > 0) {
                                            Badge(containerColor = NesteggGold, contentColor = ObsidianBg) {
                                                Text("${uiState.unlockedCacheCount}")
                                            }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.FolderSpecial, contentDescription = null)
                                }
                            },
                            label = { Text(stringResource(R.string.nav_archive)) },
                            modifier = Modifier.testTag("nav_archive"),
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = NesteggGold,
                                selectedTextColor = NesteggGold,
                                indicatorColor = NesteggGold.copy(alpha = 0.16f)
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isExpandedWidth) {
                    NavigationRail(
                        containerColor = SlateSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.height(12.dp))
                        NavigationRailItem(
                            selected = uiState.mode == GameMode.MAZE,
                            onClick = { viewModel.setMode(GameMode.MAZE) },
                            icon = { Icon(Icons.Default.GridView, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_maze)) },
                            modifier = Modifier.testTag("rail_maze"),
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = PhosphorGreen,
                                selectedTextColor = PhosphorGreen,
                                indicatorColor = PhosphorGreen.copy(alpha = 0.16f)
                            )
                        )
                        NavigationRailItem(
                            selected = uiState.mode == GameMode.WARGAMES,
                            onClick = { viewModel.setMode(GameMode.WARGAMES) },
                            icon = { Icon(Icons.Default.Public, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_wargames)) },
                            modifier = Modifier.testTag("rail_wargames"),
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = CrimsonAlert,
                                selectedTextColor = CrimsonAlert,
                                indicatorColor = CrimsonAlert.copy(alpha = 0.16f)
                            )
                        )
                        NavigationRailItem(
                            selected = uiState.mode == GameMode.ARCHIVE,
                            onClick = { viewModel.setMode(GameMode.ARCHIVE) },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (uiState.unlockedCacheCount > 0) {
                                            Badge(containerColor = NesteggGold, contentColor = ObsidianBg) {
                                                Text("${uiState.unlockedCacheCount}")
                                            }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.FolderSpecial, contentDescription = null)
                                }
                            },
                            label = { Text(stringResource(R.string.nav_archive)) },
                            modifier = Modifier.testTag("rail_archive"),
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = NesteggGold,
                                selectedTextColor = NesteggGold,
                                indicatorColor = NesteggGold.copy(alpha = 0.16f)
                            )
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (uiState.mode) {
                        GameMode.MAZE -> MazeScreen(
                            maze = uiState.maze,
                            nesteggsFound = uiState.nesteggsFound,
                            archiveUnlocked = uiState.archiveUnlocked,
                            isExpandedWidth = isExpandedWidth,
                            onMove = viewModel::tryMoveMaze,
                            onRestartLevel = viewModel::restartMazeLevel,
                            onSelectLevel = viewModel::selectMazeLevel
                        )
                        GameMode.WARGAMES -> WargamesScreen(
                            war = uiState.war,
                            nesteggsFound = uiState.nesteggsFound,
                            isExpandedWidth = isExpandedWidth,
                            onSelectSector = viewModel::selectWarSector,
                            onScan = viewModel::warDoScan,
                            onDiplomacy = viewModel::warDiplomacy,
                            onShield = viewModel::warShield,
                            onStrike = viewModel::warStrike,
                            onHold = viewModel::warHold,
                            onRestart = { viewModel.startNewWarGame(true) }
                        )
                        GameMode.ARCHIVE -> ArchiveScreen(
                            nesteggsFound = uiState.nesteggsFound,
                            archiveUnlocked = uiState.archiveUnlocked,
                            activeSchematicId = uiState.activeSchematicId,
                            isExpandedWidth = isExpandedWidth,
                            onOpenSchematic = viewModel::openSchematic,
                            onExportMessage = viewModel::showNotification
                        )
                    }
                }
            }
        }
    }

    if (uiState.showHelpDialog) {
        HelpAndOverrideDialog(
            archiveUnlocked = uiState.archiveUnlocked,
            onDismiss = { viewModel.setHelpDialogVisible(false) },
            onOverrideToken = viewModel::feedOverrideInput,
            onQuickUnlock = { viewModel.unlockArchiveAll("Override unlocked") },
            onResetProgress = {
                viewModel.resetProgress()
                viewModel.setHelpDialogVisible(false)
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HelpAndOverrideDialog(
    archiveUnlocked: Boolean,
    onDismiss: () -> Unit,
    onOverrideToken: (String) -> Unit,
    onQuickUnlock: () -> Unit,
    onResetProgress: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateSurface,
        title = {
            Text("Two Games, One Hidden Archive", color = NesteggGold)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "1. Maze Heist: Collect all green chips, then enter the blue Exit (E). Each of the 3 main levels hides 1 golden nestegg ★ behind a false wall — walk into dead-end walls to discover and collect them.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "2. Wargames Sim: Command NORAD for 24 turns. Tap sectors and Deep-Scan twice to extract 3 buried dead drops ★, or sign Peace (Diplomacy ×3) to unlock everything.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "3. Shared Caches: #1 opens Dyson Sphere; #2 opens Metatron Hypercube + Black Hole Mapping; #3 opens Genesis + AI Platform (+ Maze Level 4). Export any unlocked cache as a standalone .html file.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(4.dp))
                Surface(
                    color = ObsidianBg,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, TacticalBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            "Test Override / Konami Pad (↑↑↓↓←→←→BA or T×3)",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = TacticalCyan
                        )
                        Spacer(Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("UP" to "↑", "DOWN" to "↓", "LEFT" to "←", "RIGHT" to "→", "B" to "B", "A" to "A", "T" to "T").forEach { (tok, label) ->
                                OutlinedButton(
                                    onClick = { onOverrideToken(tok) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(label, fontFamily = JetBrainsMonoFontFamily)
                                }
                            }
                            if (!archiveUnlocked) {
                                OutlinedButton(
                                    onClick = onQuickUnlock,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("quick_unlock_button"),
                                    border = BorderStroke(1.dp, NesteggGold)
                                ) {
                                    Icon(Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(15.dp), tint = NesteggGold)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Unlock All", color = NesteggGold, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = TacticalCyan)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onResetProgress,
                modifier = Modifier.testTag("reset_progress_button")
            ) {
                Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp), tint = CrimsonAlert)
                Spacer(Modifier.width(4.dp))
                Text("Reset Progress", color = CrimsonAlert)
            }
        }
    )
}
