package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.RetroSoundPlayer
import com.example.data.NesteggPreferences
import com.example.model.GameContent
import com.example.model.GameMode
import com.example.model.MazeState
import com.example.model.SchematicId
import com.example.model.WarFlash
import com.example.model.WarState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

data class MainUiState(
    val mode: GameMode = GameMode.MAZE,
    val maze: MazeState = MazeState(),
    val war: WarState = WarState(),
    val nesteggsFound: Set<Int> = emptySet(),
    val archiveUnlocked: Boolean = false,
    val soundEnabled: Boolean = true,
    val activeSchematicId: SchematicId? = null,
    val showHelpDialog: Boolean = false,
    val bannerNotification: String? = null
) {
    val unlockedCacheCount: Int
        get() = GameContent.SCHEMATIC_CACHES.count {
            archiveUnlocked || nesteggsFound.size >= it.requires
        }
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = NesteggPreferences(application.applicationContext)
    private val sound = RetroSoundPlayer()

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var konamiIndex = 0
    private val konamiSequence = listOf("UP", "UP", "DOWN", "DOWN", "LEFT", "RIGHT", "LEFT", "RIGHT", "B", "A")
    private var tPressCount = 0

    init {
        parseMazeLevel(0)
        startNewWarGame(playBeep = false)
        viewModelScope.launch {
            prefs.progressFlow.collect { saved ->
                sound.enabled = saved.soundEnabled
                _uiState.update { state ->
                    state.copy(
                        nesteggsFound = saved.nesteggsFound,
                        archiveUnlocked = saved.archiveUnlocked,
                        soundEnabled = saved.soundEnabled
                    )
                }
            }
        }
    }

    fun setMode(mode: GameMode) {
        _uiState.update { it.copy(mode = mode, activeSchematicId = null) }
    }

    fun setHelpDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showHelpDialog = visible) }
    }

    fun toggleSound() {
        val next = !_uiState.value.soundEnabled
        sound.enabled = next
        _uiState.update { it.copy(soundEnabled = next) }
        viewModelScope.launch {
            prefs.setSoundEnabled(next)
        }
        if (next) sound.beep(520, 90)
    }

    fun clearBannerNotification() {
        _uiState.update { it.copy(bannerNotification = null) }
    }

    fun showNotification(msg: String) {
        _uiState.update { it.copy(bannerNotification = msg) }
    }

    fun openSchematic(id: SchematicId?) {
        _uiState.update { it.copy(activeSchematicId = id) }
    }

    fun resetProgress() {
        viewModelScope.launch {
            prefs.resetProgress()
        }
        konamiIndex = 0
        tPressCount = 0
        _uiState.update {
            it.copy(
                nesteggsFound = emptySet(),
                archiveUnlocked = false,
                activeSchematicId = null,
                bannerNotification = "Progress reset — all 3 nesteggs and 5 caches re-sealed."
            )
        }
        parseMazeLevel(0)
        startNewWarGame(playBeep = false)
    }

    // ==================== SECRET OVERRIDE (Konami / T x3) ====================

    fun feedOverrideInput(token: String) {
        if (token == "T") {
            tPressCount++
            if (tPressCount >= 3) {
                tPressCount = 0
                unlockArchiveAll("Test shortcut (T ×3) accepted!")
                return
            }
        } else {
            tPressCount = 0
        }

        if (token == konamiSequence[konamiIndex]) {
            konamiIndex++
            if (konamiIndex == konamiSequence.size) {
                konamiIndex = 0
                unlockArchiveAll("Konami code accepted!")
            }
        } else {
            konamiIndex = if (token == konamiSequence[0]) 1 else 0
        }
    }

    fun unlockArchiveAll(reason: String) {
        val allEggs = setOf(0, 1, 2)
        val newWar = _uiState.value.war.let { w ->
            w.copy(
                logs = (w.logs + "★ $reason — full archive unlocked.").takeLast(220),
                collectedSectors = if (w.drops.size == 3) w.drops else setOf(0, 1, 2)
            )
        }
        _uiState.update {
            it.copy(
                nesteggsFound = allEggs,
                archiveUnlocked = true,
                war = newWar,
                showHelpDialog = false,
                bannerNotification = "🔓 $reason All 5 caches + Level 4 unlocked!"
            )
        }
        sound.playNesteggChime()
        viewModelScope.launch {
            prefs.saveProgress(allEggs, true)
        }
        if (_uiState.value.mode == GameMode.MAZE) {
            parseMazeLevel(3)
        }
    }

    // ==================== MAZE HEIST LOGIC ====================

    fun selectMazeLevel(index: Int) {
        if (index in GameContent.MAZE_LEVELS.indices) {
            if (index == 3 && !_uiState.value.archiveUnlocked && _uiState.value.nesteggsFound.size < 3) {
                showNotification("Secret Level 4 requires all 3 nesteggs.")
                return
            }
            parseMazeLevel(index)
        }
    }

    fun restartMazeLevel() {
        parseMazeLevel(_uiState.value.maze.levelIndex)
    }

    private fun parseMazeLevel(idx: Int) {
        val level = GameContent.MAZE_LEVELS[idx]
        val width = level.map.maxOf { it.length }
        val padded = level.map.map { row ->
            (row + "#".repeat(width - row.length)).toMutableList()
        }
        var px = 1
        var py = 1
        var chipsTotal = 0
        for (y in padded.indices) {
            for (x in padded[y].indices) {
                when (padded[y][x]) {
                    'P' -> {
                        px = x
                        py = y
                        padded[y][x] = '.'
                    }
                    'o' -> chipsTotal++
                }
            }
        }
        val msg = level.name + if (level.isSecret) {
            " — you found the secret core!"
        } else {
            " — collect all chips, then exit. Bump walls to find ★."
        }
        _uiState.update { state ->
            val unlocked = state.archiveUnlocked || level.isSecret
            state.copy(
                maze = MazeState(
                    levelIndex = idx,
                    grid = padded.map { it.toList() },
                    playerX = px,
                    playerY = py,
                    chipsTotal = chipsTotal,
                    chipsGot = 0,
                    discoveredNesteggTiles = emptySet(),
                    message = msg,
                    levelCompleted = false
                ),
                archiveUnlocked = unlocked
            )
        }
    }

    fun tryMoveMaze(dx: Int, dy: Int) {
        val state = _uiState.value
        val maze = state.maze
        if (maze.levelCompleted || maze.grid.isEmpty()) return

        val nx = maze.playerX + dx
        val ny = maze.playerY + dy
        val tile = if (ny in maze.grid.indices && nx in maze.grid[ny].indices) {
            maze.grid[ny][nx]
        } else {
            '#'
        }

        val origChar = GameContent.MAZE_LEVELS[maze.levelIndex].map
            .getOrNull(ny)
            ?.getOrNull(nx)

        // Undiscovered '*' is hidden as '#'
        val effectiveTile = if (tile == '*' && !maze.discoveredNesteggTiles.contains(nx to ny)) {
            '#'
        } else {
            tile
        }

        when (effectiveTile) {
            '#' -> {
                if (origChar == '*' && !maze.discoveredNesteggTiles.contains(nx to ny)) {
                    val discovered = maze.discoveredNesteggTiles + (nx to ny)
                    sound.beep(660, 110)
                    _uiState.update {
                        it.copy(
                            maze = maze.copy(
                                discoveredNesteggTiles = discovered,
                                message = "★ Click! A false wall shimmers... walk into it again to grab the nestegg."
                            )
                        )
                    }
                } else {
                    sound.beep(150, 45)
                }
            }

            '*' -> {
                val mutableGrid = maze.grid.map { it.toMutableList() }
                mutableGrid[ny][nx] = '.'
                val newEggs = state.nesteggsFound + maze.levelIndex
                val gotName = GameContent.LEVEL_CACHE_NAMES[maze.levelIndex] ?: "cache ${newEggs.size}"
                val nowUnlocked = state.archiveUnlocked || newEggs.size >= 3
                val msg = if (newEggs.size >= 3) {
                    "★ All 3 nesteggs collected! $gotName opened — full Archive unlocked!"
                } else {
                    "★ Nestegg ${newEggs.size}/3 secured — $gotName opened! ${3 - newEggs.size} more hidden."
                }
                sound.playNesteggChime()
                _uiState.update {
                    it.copy(
                        maze = maze.copy(
                            grid = mutableGrid.map { row -> row.toList() },
                            playerX = nx,
                            playerY = ny,
                            message = msg
                        ),
                        nesteggsFound = newEggs,
                        archiveUnlocked = nowUnlocked,
                        bannerNotification = "★ $gotName unlocked in Archive!"
                    )
                }
                viewModelScope.launch {
                    prefs.saveProgress(newEggs, nowUnlocked)
                }
            }

            'o' -> {
                val mutableGrid = maze.grid.map { it.toMutableList() }
                mutableGrid[ny][nx] = '.'
                val newGot = maze.chipsGot + 1
                sound.beep(740, 75)
                val msg = if (newGot >= maze.chipsTotal) {
                    "All chips collected! Reach the blue Exit (E)."
                } else {
                    "Chip $newGot/${maze.chipsTotal} secured."
                }
                _uiState.update {
                    it.copy(
                        maze = maze.copy(
                            grid = mutableGrid.map { row -> row.toList() },
                            playerX = nx,
                            playerY = ny,
                            chipsGot = newGot,
                            message = msg
                        )
                    )
                }
            }

            'E' -> {
                if (maze.chipsGot < maze.chipsTotal) {
                    sound.beep(200, 90)
                    _uiState.update {
                        it.copy(
                            maze = maze.copy(
                                message = "Exit locked — need ${maze.chipsTotal - maze.chipsGot} more chip(s)."
                            )
                        )
                    }
                    return
                }
                sound.beep(880, 140)
                when {
                    maze.levelIndex < 2 -> {
                        val nextIdx = maze.levelIndex + 1
                        _uiState.update {
                            it.copy(
                                maze = maze.copy(
                                    playerX = nx,
                                    playerY = ny,
                                    levelCompleted = true,
                                    message = "Level clear! Advancing to ${GameContent.MAZE_LEVELS[nextIdx].name}..."
                                )
                            )
                        }
                        viewModelScope.launch {
                            delay(650)
                            parseMazeLevel(nextIdx)
                        }
                    }

                    maze.levelIndex == 2 -> {
                        if (state.nesteggsFound.size >= 3 || state.archiveUnlocked) {
                            _uiState.update {
                                it.copy(
                                    maze = maze.copy(
                                        playerX = nx,
                                        playerY = ny,
                                        levelCompleted = true,
                                        message = "Vault breached! Entering ★ SECRET ARCHIVE ★..."
                                    )
                                )
                            }
                            viewModelScope.launch {
                                delay(650)
                                parseMazeLevel(3)
                            }
                        } else {
                            _uiState.update {
                                it.copy(
                                    maze = maze.copy(
                                        playerX = nx,
                                        playerY = ny,
                                        message = "Vault clear, but archive is sealed (${state.nesteggsFound.size}/3 nesteggs). Replay levels & bump dead-end walls for ★."
                                    )
                                )
                            }
                        }
                    }

                    else -> {
                        _uiState.update {
                            it.copy(
                                maze = maze.copy(
                                    playerX = nx,
                                    playerY = ny,
                                    message = "You reached the archive core! Open the Archive tab to inspect & save schematics."
                                ),
                                archiveUnlocked = true
                            )
                        }
                    }
                }
            }

            else -> {
                _uiState.update {
                    it.copy(
                        maze = maze.copy(
                            playerX = nx,
                            playerY = ny
                        )
                    )
                }
            }
        }
    }

    // ==================== WARGAMES SIM LOGIC ====================

    fun startNewWarGame(playBeep: Boolean = true) {
        val drops = (0 until 24).shuffled().take(3).toSet()
        val initialLogs = listOf(
            "WOPR // GLOBAL THERMONUCLEAR WAR SIMULATION v2.1",
            "YOU ARE NORAD. WOPR IS ADVERSARY. ${GameContent.WAR_MAX_TURNS} TURNS. SURVIVE.",
            "HIDDEN: 3 dead drops buried in the grid. DEEP-SCAN a sector 2x to extract.",
            "PEACE PATH: 3 successful DIPLOMACY moves = treaty = full unlock.",
            "LESSON: the only winning move is not to play — but intel still counts."
        )
        _uiState.update {
            it.copy(
                war = WarState(
                    turn = 1,
                    defcon = 3,
                    pop = 100f,
                    shield = 0,
                    diplo = 0,
                    aiStr = 60f,
                    over = false,
                    result = "",
                    scans = List(24) { 0 },
                    drops = drops,
                    hinted = emptySet(),
                    collectedSectors = emptySet(),
                    flashes = emptyList(),
                    intel = 0,
                    selectedSector = 1,
                    logs = initialLogs,
                    message = "Turn 1 — tap any sector & deep-scan to hunt dead drops. Diplomacy eases DEFCON."
                )
            )
        }
        if (playBeep) sound.beep(330, 140)
    }

    fun selectWarSector(sectorIndex: Int) {
        if (sectorIndex !in 0 until 24) return
        _uiState.update { state ->
            state.copy(war = state.war.copy(selectedSector = sectorIndex))
        }
    }

    fun warDoScan() {
        val w = _uiState.value.war
        if (!requireWarActive(w)) return
        val idx = w.selectedSector
        val newScans = w.scans.toMutableList()
        newScans[idx] = newScans[idx] + 1
        val scanCount = newScans[idx]
        val newIntel = w.intel + 1
        val sectorName = GameContent.sectorName(idx)
        val logs = w.logs.toMutableList()
        var hinted = w.hinted
        var collected = w.collectedSectors
        var flashes = w.flashes
        val msg: String

        if (w.drops.contains(idx) && !collected.contains(idx)) {
            if (scanCount == 1) {
                hinted = hinted + idx
                logs += "[TURN ${w.turn}] SCAN $sectorName: …anomaly detected. Buried cache here. SCAN AGAIN to extract."
                msg = "❓ Anomaly in $sectorName — scan this sector again to extract the ★."
                sound.beep(520, 120)
            } else {
                collected = collected + idx
                logs += "[TURN ${w.turn}] ★ DEAD DROP EXTRACTED in $sectorName (${collected.size}/3)."
                val (fx, fy) = sectorXY(idx)
                flashes = flashes + WarFlash(fx, fy, System.currentTimeMillis(), isGold = true)
                msg = grantNextWarNestegg(logs, "Dead-drop extraction in $sectorName.")
            }
        } else if (collected.contains(idx)) {
            logs += "[TURN ${w.turn}] SCAN $sectorName: already extracted. Nothing new."
            msg = "$sectorName already extracted. Pick another sector."
        } else {
            if (Random.nextFloat() < 0.12f) {
                logs += "[TURN ${w.turn}] SCAN $sectorName: ghost signal (decoy). No drop. +$newIntel intel."
            } else {
                logs += "[TURN ${w.turn}] SCAN $sectorName: clear. No drop here (${scanCount}x scanned)."
            }
            msg = "Scanned $sectorName (${scanCount}x). " +
                if (scanCount == 1) "Scan once more to rule it out." else "Likely empty — try elsewhere."
        }

        val updated = w.copy(
            scans = newScans,
            intel = newIntel,
            hinted = hinted,
            collectedSectors = collected,
            flashes = flashes,
            logs = logs.takeLast(220),
            message = msg
        )
        runWarAiTurn(updated, "scan $sectorName")
    }

    fun warDiplomacy() {
        val w = _uiState.value.war
        if (!requireWarActive(w)) return
        val p = when {
            w.defcon >= 5 -> 0.90f
            w.defcon == 4 -> 0.70f
            w.defcon == 3 -> 0.55f
            w.defcon == 2 -> 0.40f
            else -> 0.30f
        }
        val logs = w.logs.toMutableList()
        var diplo = w.diplo
        var defcon = w.defcon
        val msg: String

        if (Random.nextFloat() < p) {
            diplo++
            if (defcon < 5) defcon++
            logs += "[TURN ${w.turn}] 🕊 DIPLOMACY SUCCESS ($diplo/3) → DEFCON $defcon."
            msg = "🕊 Diplomacy $diplo/3 — DEFCON $defcon. " +
                if (3 - diplo > 0) "${3 - diplo} more for peace." else "Treaty imminent!"
            sound.beep(660, 120)
        } else {
            logs += "[TURN ${w.turn}] DIPLOMACY REBUFFED. WOPR distrusts the channel."
            msg = "Diplomacy rebuffed — WOPR distrusts the channel. Try scanning or holding first."
            if (Random.nextFloat() < 0.5f && defcon > 1) {
                defcon--
                logs += "Fallout → DEFCON $defcon."
            }
            sound.beep(180, 140)
        }

        val updated = w.copy(
            diplo = diplo,
            defcon = defcon,
            logs = logs.takeLast(220),
            message = msg
        )
        runWarAiTurn(updated, "diplomacy")
    }

    fun warShield() {
        val w = _uiState.value.war
        if (!requireWarActive(w)) return
        val logs = (w.logs + "[TURN ${w.turn}] 🛡 SHIELD UP for 2 WOPR moves.").takeLast(220)
        sound.beep(440, 100)
        val updated = w.copy(
            shield = 2,
            logs = logs,
            message = "🛡 Shield up — next 2 strikes reduced by 75%."
        )
        runWarAiTurn(updated, "shield")
    }

    fun warStrike() {
        val w = _uiState.value.war
        if (!requireWarActive(w)) return
        val dmg = 14 + Random.nextInt(11)
        var aiStr = w.aiStr - dmg
        var pop = w.pop - 3f
        val defcon = if (w.defcon > 1) w.defcon - 1 else w.defcon
        val tgt = GameContent.WAR_AI_CITIES.random()
        val flashes = w.flashes + WarFlash(tgt.first, tgt.second, System.currentTimeMillis(), isGold = true)
        val logs = w.logs.toMutableList()
        logs += "[TURN ${w.turn}] ⚔ COUNTERSTRIKE hits WOPR -$dmg% (WOPR ${max(0, aiStr.roundToInt())}%). Collateral -3% pop. → DEFCON $defcon."
        var msg = "⚔ Strike dealt $dmg% to WOPR (now ${max(0, aiStr.roundToInt())}%) — DEFCON fell to $defcon."
        sound.beep(90, 220)

        if (Random.nextFloat() < 0.35f) {
            val ret = 6f + Random.nextFloat() * 8f
            val real = if (w.shield > 0) ret * 0.25f else ret
            pop -= real * 0.55f
            logs += "WOPR RETALIATES immediately: -${"%.1f".format(real)} pop damage."
        }

        val updated = w.copy(
            aiStr = aiStr,
            pop = pop,
            defcon = defcon,
            flashes = flashes,
            logs = logs.takeLast(220),
            message = msg
        )
        if (checkWarEnd(updated)) return
        runWarAiTurn(updated, "counterstrike")
    }

    fun warHold() {
        val w = _uiState.value.war
        if (!requireWarActive(w)) return
        val logs = w.logs.toMutableList()
        var defcon = w.defcon
        val msg: String
        if (Random.nextFloat() < 0.38f && defcon < 5) {
            defcon++
            logs += "[TURN ${w.turn}] ⏳ You hold. Hotline hums. → DEFCON $defcon."
            msg = "⏳ Hold — tension eases to DEFCON $defcon."
        } else {
            logs += "[TURN ${w.turn}] ⏳ You hold position. WOPR watches."
            msg = "⏳ Holding... WOPR watches. Scan or negotiate."
        }
        val updated = w.copy(
            defcon = defcon,
            logs = logs.takeLast(220),
            message = msg
        )
        runWarAiTurn(updated, "hold")
    }

    private fun requireWarActive(w: WarState): Boolean {
        if (w.over) {
            _uiState.update {
                it.copy(
                    war = w.copy(message = "Sim over (${w.result}) — tap Restart Sim to play again. Drops kept.")
                )
            }
            return false
        }
        return true
    }

    private fun grantNextWarNestegg(logs: MutableList<String>, reason: String): String {
        val state = _uiState.value
        val grant = (0..2).firstOrNull { !state.nesteggsFound.contains(it) } ?: return "All 3 nesteggs already unlocked."
        val newEggs = state.nesteggsFound + grant
        val cacheName = GameContent.LEVEL_CACHE_NAMES[grant] ?: "cache $grant"
        val nowUnlocked = state.archiveUnlocked || newEggs.size >= 3
        sound.playNesteggChime()
        logs += "★ DEAD DROP EXTRACTED (${newEggs.size}/3): $cacheName"
        _uiState.update {
            it.copy(
                nesteggsFound = newEggs,
                archiveUnlocked = nowUnlocked,
                bannerNotification = "★ $cacheName unlocked in Archive!"
            )
        }
        viewModelScope.launch {
            prefs.saveProgress(newEggs, nowUnlocked)
        }
        return if (newEggs.size >= 3) {
            "★ All 3 dead drops / nesteggs secured! $cacheName opened — full Archive unlocked! ($reason)"
        } else {
            "★ DEAD DROP ${newEggs.size}/3 secured — $cacheName opened! ${3 - newEggs.size} more hidden."
        }
    }

    private fun runWarAiTurn(current: WarState, playerAction: String) {
        if (checkWarEnd(current)) return

        val turn = current.turn + 1
        val shield = if (current.shield > 0) current.shield - 1 else 0
        var defcon = current.defcon
        var pop = current.pop
        val logs = current.logs.toMutableList()
        var flashes = current.flashes.filter { System.currentTimeMillis() - it.timestampMs < 1400L }

        val aggro = (5 - defcon) * 0.16f + (current.aiStr / 100f) * 0.22f + (turn.toFloat() / current.maxTurns) * 0.12f
        val roll = Random.nextFloat()
        var attacked = false
        var dmg = 0f

        when {
            defcon == 1 -> {
                when {
                    roll < 0.58f -> { attacked = true; dmg = 12f + Random.nextFloat() * 14f }
                    roll < 0.80f -> { attacked = true; dmg = 7f + Random.nextFloat() * 8f }
                    else -> logs += "[TURN $turn] WOPR holds at DEFCON 1... for now."
                }
            }
            roll < 0.24f + aggro * 0.32f -> {
                attacked = true
                dmg = (6f + Random.nextFloat() * 10f) * (if (defcon <= 2) 1.4f else 1f)
            }
            roll < 0.52f -> {
                if (defcon > 1 && Random.nextFloat() < 0.7f) {
                    defcon--
                    logs += "[TURN $turn] ⚠ WOPR escalates → DEFCON $defcon. ($playerAction provoked it.)"
                    sound.beep(220, 160)
                } else {
                    logs += "[TURN $turn] WOPR probes defenses. No strike. ($playerAction)"
                }
            }
            roll < 0.68f -> {
                logs += "[TURN $turn] WOPR runs silent drills. Eerie quiet. ($playerAction)"
                if (Random.nextFloat() < 0.30f && defcon < 5) {
                    defcon++
                    logs += "Tension eases → DEFCON $defcon."
                }
            }
            else -> {
                logs += "[TURN $turn] WOPR quiet. Diplomatic window open. ($playerAction)"
                if (Random.nextFloat() < 0.25f && defcon < 5) {
                    defcon++
                    logs += "Tension eases → DEFCON $defcon."
                }
            }
        }

        if (attacked) {
            if (current.shield > 0) dmg *= 0.25f
            dmg = (dmg * 10f).roundToInt() / 10f
            pop -= dmg * 0.55f
            val city = GameContent.WAR_PLAYER_CITIES.random()
            val fx = (city.first + (Random.nextFloat() - 0.5f) * 0.03f).coerceIn(0.05f, 0.95f)
            val fy = (city.second + (Random.nextFloat() - 0.5f) * 0.03f).coerceIn(0.05f, 0.95f)
            flashes = flashes + WarFlash(fx, fy, System.currentTimeMillis(), isGold = false)
            logs += "[TURN $turn] 💥 WOPR STRIKE -${"%.1f".format(dmg)} pop damage" +
                (if (current.shield > 0) " (shield absorbed most)" else "") +
                " → pop ${max(0, pop.roundToInt())}%"
            sound.beep(140, 240)
            if (defcon > 1 && Random.nextFloat() < 0.35f) {
                defcon--
                logs += "Escalation → DEFCON $defcon."
            }
        }

        val nextState = current.copy(
            turn = turn,
            shield = shield,
            defcon = defcon,
            pop = pop,
            flashes = flashes,
            logs = logs.takeLast(220)
        )
        if (!checkWarEnd(nextState)) {
            _uiState.update { it.copy(war = nextState) }
        }
    }

    private fun checkWarEnd(w: WarState): Boolean {
        val state = _uiState.value
        val logs = w.logs.toMutableList()

        if (w.pop <= 0f) {
            logs += "[TURN ${w.turn}] ☠ POPULATION ZERO. Simulation ends."
            logs += "WOPR: 'THE ONLY WINNING MOVE IS NOT TO PLAY.' Caches kept."
            sound.beep(110, 420)
            _uiState.update {
                it.copy(
                    war = w.copy(
                        pop = 0f,
                        over = true,
                        result = "EXTINCTION",
                        logs = logs.takeLast(220),
                        message = "☠ EXTINCTION — WOPR: the only winning move is not to play. Drops kept (${state.nesteggsFound.size}/3)."
                    )
                )
            }
            return true
        }

        if (w.diplo >= 3) {
            val allEggs = setOf(0, 1, 2)
            logs += "[TURN ${w.turn}] 🕊 PEACE TREATY SIGNED. WOPR stands down. Full archive unlocked."
            sound.playPeaceChime()
            _uiState.update {
                it.copy(
                    war = w.copy(
                        over = true,
                        result = "PEACE",
                        logs = logs.takeLast(220),
                        message = "🕊 Peace treaty signed! WOPR stands down — full Archive unlocked."
                    ),
                    nesteggsFound = allEggs,
                    archiveUnlocked = true,
                    bannerNotification = "🕊 Peace treaty! Full 5-cache Archive unlocked!"
                )
            }
            viewModelScope.launch { prefs.saveProgress(allEggs, true) }
            return true
        }

        if (w.aiStr <= 0f) {
            val allEggs = setOf(0, 1, 2)
            logs += "[TURN ${w.turn}] ⚔ WOPR CORE DISABLED. Full archive seized (costly victory)."
            sound.playNesteggChime()
            _uiState.update {
                it.copy(
                    war = w.copy(
                        aiStr = 0f,
                        over = true,
                        result = "WOPR DISABLED",
                        logs = logs.takeLast(220),
                        message = "⚔ WOPR disabled by counterstrikes — full Archive seized."
                    ),
                    nesteggsFound = allEggs,
                    archiveUnlocked = true,
                    bannerNotification = "⚔ WOPR disabled! Full 5-cache Archive unlocked!"
                )
            }
            viewModelScope.launch { prefs.saveProgress(allEggs, true) }
            return true
        }

        if (w.turn > w.maxTurns) {
            logs += "[TURN ${w.maxTurns}] ⏳ YOU SURVIVED THE SIM. Stalemate. Drops kept (${state.nesteggsFound.size}/3)."
            _uiState.update {
                it.copy(
                    war = w.copy(
                        over = true,
                        result = "SURVIVED",
                        logs = logs.takeLast(220),
                        message = "⏳ Survived ${w.maxTurns} turns — stalemate. Drops kept (${state.nesteggsFound.size}/3)."
                    )
                )
            }
            return true
        }
        return false
    }

    private fun sectorXY(i: Int): Pair<Float, Float> {
        val c = i % GameContent.WAR_COLS
        val r = i / GameContent.WAR_COLS
        return ((c + 0.5f) / GameContent.WAR_COLS) to ((r + 0.5f) / GameContent.WAR_ROWS)
    }
}
