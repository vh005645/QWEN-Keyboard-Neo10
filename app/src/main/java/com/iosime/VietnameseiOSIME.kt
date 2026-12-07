package com.iqoo.iosime

import android.inputmethodservice.InputMethodService
import android.os.Build
import android.view.View
import android.view.WindowInsets
import android.view.inputmethod.EditorInfo
import androidx.core.view.WindowCompat
import com.iqoo.iosime.ui.KeyboardCanvasView

class VietnameseiOSIME : InputMethodService() {
    private lateinit var keyboardView: KeyboardCanvasView

    override fun onCreateInputView(): View {
        keyboardView = KeyboardCanvasView(this).apply {
            inputConnection = currentInputConnection
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            window.window?.let { win ->
                WindowCompat.setDecorFitsSystemWindows(win, false)
                win.insetsController?.hide(WindowInsets.Type.statusBars())
            }
        }
        return keyboardView
    }

    override fun onStartInputView(editorInfo: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(editorInfo, restarting)
        keyboardView.inputConnection = currentInputConnection
        
        val currentText = currentInputConnection?.getTextBeforeCursor(10, 0)?.toString() ?: ""
        keyboardView.updateContext(currentText)
    }
}