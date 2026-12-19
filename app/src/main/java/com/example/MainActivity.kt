package com.example

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.StudioScreen
import com.example.ui.theme.PageProTheme
import com.example.ui.viewmodel.StudioViewModel

class MainActivity : ComponentActivity() {

    private val studioViewModel: StudioViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            PageProTheme {
                StudioScreen(viewModel = studioViewModel)
            }
        }
    }

    /**
     * Hardware keyboard shortcuts for Laptop / Tablet Mode (Modules 8, 9, 11):
     *  - Ctrl+Z / Ctrl+Y / Ctrl+Shift+Z -> Undo / Redo
     *  - Ctrl+Space -> Cycle 3-Mode Hindi Typing
     *  - Arrow keys -> 0.5 mm precision nudge (Shift+Arrow -> 2.0 mm nudge)
     *  - Delete / Forward Delete -> Delete selected unlocked layers
     */
    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        val isCtrl = event.isCtrlPressed
        val isShift = event.isShiftPressed
        if (isCtrl) {
            when (keyCode) {
                KeyEvent.KEYCODE_Z -> {
                    if (isShift) studioViewModel.redo() else studioViewModel.undo()
                    return true
                }
                KeyEvent.KEYCODE_Y -> {
                    studioViewModel.redo()
                    return true
                }
                KeyEvent.KEYCODE_SPACE -> {
                    studioViewModel.cycleHindiMode()
                    return true
                }
            }
        }
        val stepMm = if (isShift) 2.0f else 0.5f
        when (keyCode) {
            KeyEvent.KEYCODE_DPAD_LEFT -> {
                studioViewModel.nudgeSelected(-stepMm, 0f)
                return true
            }
            KeyEvent.KEYCODE_DPAD_RIGHT -> {
                studioViewModel.nudgeSelected(stepMm, 0f)
                return true
            }
            KeyEvent.KEYCODE_DPAD_UP -> {
                studioViewModel.nudgeSelected(0f, -stepMm)
                return true
            }
            KeyEvent.KEYCODE_DPAD_DOWN -> {
                studioViewModel.nudgeSelected(0f, stepMm)
                return true
            }
            KeyEvent.KEYCODE_FORWARD_DEL -> {
                studioViewModel.deleteSelected()
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }
}
