package com.example.practice_3_1.ui.ocr

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Holds the UI state for the text-recognition screen.
 *
 * No injected dependencies — obtained via the default [androidx.lifecycle.ViewModelProvider]
 * factory (no-arg constructor).
 */
class TextRecognizerViewModel : ViewModel() {

    private val _recognizedText = MutableStateFlow("")
    val recognizedText: StateFlow<String> = _recognizedText.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(true)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    /** Called by [CameraAnalyzer] on every successful text detection. */
    fun onTextDetected(text: String) {
        _recognizedText.value = text
    }

    /** Clears the currently displayed text. */
    fun clearText() {
        _recognizedText.value = ""
    }

    /** Toggles live analysis on / off without tearing down the camera. */
    fun toggleAnalysis() {
        _isAnalyzing.value = !_isAnalyzing.value
    }
}
