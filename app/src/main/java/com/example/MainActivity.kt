package com.example

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.model.GameMode
import com.example.ui.GameViewModel
import com.example.ui.NesteggDualApp
import com.example.ui.theme.NesteggDualTheme

class MainActivity : ComponentActivity() {

    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NesteggDualTheme {
                NesteggDualApp(viewModel = viewModel)
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        val token = when (keyCode) {
            KeyEvent.KEYCODE_DPAD_UP -> "UP"
            KeyEvent.KEYCODE_DPAD_DOWN -> "DOWN"
            KeyEvent.KEYCODE_DPAD_LEFT -> "LEFT"
            KeyEvent.KEYCODE_DPAD_RIGHT -> "RIGHT"
            KeyEvent.KEYCODE_B -> "B"
            KeyEvent.KEYCODE_A -> "A"
            KeyEvent.KEYCODE_T -> "T"
            else -> null
        }
        if (token != null) {
            viewModel.feedOverrideInput(token)
        }

        val mode = viewModel.uiState.value.mode
        if (mode == GameMode.WARGAMES) {
            when (keyCode) {
                KeyEvent.KEYCODE_S -> { viewModel.warDoScan(); return true }
                KeyEvent.KEYCODE_D -> { viewModel.warDiplomacy(); return true }
                KeyEvent.KEYCODE_H -> { viewModel.warShield(); return true }
                KeyEvent.KEYCODE_X -> { viewModel.warStrike(); return true }
                KeyEvent.KEYCODE_SPACE -> { viewModel.warHold(); return true }
            }
        } else if (mode == GameMode.MAZE) {
            when (keyCode) {
                KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_W -> { viewModel.tryMoveMaze(0, -1); return true }
                KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_S -> { viewModel.tryMoveMaze(0, 1); return true }
                KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_A -> { viewModel.tryMoveMaze(-1, 0); return true }
                KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_D -> { viewModel.tryMoveMaze(1, 0); return true }
            }
        }
        return super.onKeyDown(keyCode, event)
    }
}
