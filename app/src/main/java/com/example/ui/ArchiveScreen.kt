package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GameContent
import com.example.model.SchematicCache
import com.example.model.SchematicId
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NesteggGold
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceVariant
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TacticalCyan
import com.example.ui.theme.VoidBlack

@Composable
fun ArchiveScreen(
    nesteggsFound: Set<Int>,
    archiveUnlocked: Boolean,
    activeSchematicId: SchematicId?,
    isExpandedWidth: Boolean,
    onOpenSchematic: (SchematicId?) -> Unit,
    onExportMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var pendingExport by remember { mutableStateOf<SchematicCache?>(null) }

    val saveHtmlLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/html")
    ) { uri ->
        val cache = pendingExport
        pendingExport = null
        if (uri != null && cache != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(cache.htmlContent.toByteArray(Charsets.UTF_8))
                }
                onExportMessage("Saved ${cache.filename} to your device.")
            } catch (e: Exception) {
                onExportMessage("Export failed: ${e.localizedMessage ?: "unknown error"}")
            }
        }
    }

    if (!isExpandedWidth && activeSchematicId != null) {
        BackHandler {
            onOpenSchematic(null)
        }
    }

    val activeCache = GameContent.SCHEMATIC_CACHES.firstOrNull { it.id == activeSchematicId }

    if (!isExpandedWidth && activeCache != null) {
        SchematicDetailPane(
            cache = activeCache,
            showBack = true,
            onBack = { onOpenSchematic(null) },
            onDownload = {
                pendingExport = activeCache
                saveHtmlLauncher.launch(activeCache.filename)
            },
            modifier = modifier
        )
        return
    }

    if (isExpandedWidth) {
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ArchiveListPane(
                nesteggsFound = nesteggsFound,
                archiveUnlocked = archiveUnlocked,
                activeSchematicId = activeSchematicId,
                onOpenSchematic = onOpenSchematic,
                onDownload = { cache ->
                    pendingExport = cache
                    saveHtmlLauncher.launch(cache.filename)
                },
                modifier = Modifier
                    .weight(0.45f)
                    .fillMaxSize()
            )
            Surface(
                color = SlateSurface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, TacticalBorder),
                modifier = Modifier
                    .weight(0.55f)
                    .fillMaxSize()
            ) {
                if (activeCache != null) {
                    SchematicDetailPane(
                        cache = activeCache,
                        showBack = false,
                        onBack = { onOpenSchematic(null) },
                        onDownload = {
                            pendingExport = activeCache
                            saveHtmlLauncher.launch(activeCache.filename)
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = if (archiveUnlocked || nesteggsFound.isNotEmpty()) Icons.Default.LockOpen else Icons.Default.Lock,
                            contentDescription = null,
                            tint = NesteggGold,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Select an unlocked schematic cache to display its interactive module.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    } else {
        ArchiveListPane(
            nesteggsFound = nesteggsFound,
            archiveUnlocked = archiveUnlocked,
            activeSchematicId = activeSchematicId,
            onOpenSchematic = onOpenSchematic,
            onDownload = { cache ->
                pendingExport = cache
                saveHtmlLauncher.launch(cache.filename)
            },
            modifier = modifier.fillMaxSize()
        )
    }
}

@Composable
private fun ArchiveListPane(
    nesteggsFound: Set<Int>,
    archiveUnlocked: Boolean,
    activeSchematicId: SchematicId?,
    onOpenSchematic: (SchematicId?) -> Unit,
    onDownload: (SchematicCache) -> Unit,
    modifier: Modifier = Modifier
) {
    val scroll = rememberScrollState()
    val unlockedCount = GameContent.SCHEMATIC_CACHES.count {
        archiveUnlocked || nesteggsFound.size >= it.requires
    }

    Column(
        modifier = modifier
            .verticalScroll(scroll)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 640.dp)) {
            // Header Banner
            Surface(
                color = SlateSurface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    1.dp,
                    if (archiveUnlocked) NesteggGold else TacticalBorder
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (unlockedCount > 0) Icons.Default.LockOpen else Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (archiveUnlocked) NesteggGold else TacticalCyan
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = when {
                                archiveUnlocked -> "SECRET ARCHIVE UNLOCKED"
                                unlockedCount > 0 -> "ARCHIVE PARTIALLY OPEN ($unlockedCount/5)"
                                else -> "SECRET ARCHIVE SEALED (0/3 ★)"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = if (archiveUnlocked) NesteggGold else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (unlockedCount == 0) {
                            "Find golden ★ nesteggs behind false walls in Maze Heist or extract dead drops in Wargames Sim (or sign Peace ×3) to open these 5 interactive schematic caches."
                        } else {
                            "Unlocked caches can be launched interactively right here or saved to your device as standalone .html files."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            GameContent.SCHEMATIC_CACHES.forEach { cache ->
                val isOpen = archiveUnlocked || nesteggsFound.size >= cache.requires
                val isSelected = activeSchematicId == cache.id
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isOpen) SlateSurface else SlateSurface.copy(alpha = 0.55f)
                    ),
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = when {
                            isSelected -> NesteggGold
                            isOpen -> TacticalBorder
                            else -> TacticalBorder.copy(alpha = 0.45f)
                        }
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .testTag("archive_card_${cache.id.name}")
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = (if (isOpen) "" else "🔒 ") + cache.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isOpen) NesteggGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                color = SlateSurfaceVariant,
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(
                                    text = if (isOpen) "OPEN" else "${cache.requires} ★",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    color = if (isOpen) PhosphorGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(4.dp))

                        Text(
                            text = if (isOpen) {
                                "${cache.description} • ${cache.filename} • ${cache.cacheSource}"
                            } else {
                                "Sealed cache — requires ${cache.requires} nestegg(s). (${cache.cacheSource})"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (isOpen) {
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onOpenSchematic(cache.id) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("display_${cache.id.name}"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = TacticalCyan,
                                        contentColor = VoidBlack
                                    )
                                ) {
                                    Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(stringResource(R.string.open_viewer), fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = { onDownload(cache) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("download_${cache.id.name}"),
                                    border = BorderStroke(1.dp, TacticalBorder)
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(stringResource(R.string.export_html))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SchematicDetailPane(
    cache: SchematicCache,
    showBack: Boolean,
    onBack: () -> Unit,
    onDownload: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scroll = rememberScrollState()
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                if (showBack) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("viewer_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Archive"
                        )
                    }
                }
                Text(
                    text = cache.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = NesteggGold,
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
            OutlinedButton(
                onClick = onDownload,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("viewer_download_button"),
                border = BorderStroke(1.dp, TacticalBorder)
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.export_html))
            }
        }

        Spacer(Modifier.height(10.dp))
        SchematicInteractiveContent(id = cache.id)
    }
}
