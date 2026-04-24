package com.example.practice_3_1.ui.ocr

import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

/**
 * CameraX [ImageAnalysis.Analyzer] that feeds each camera frame to the
 * ML Kit text recognizer and reports non-blank results via [onTextDetected].
 *
 * The recognizer uses the bundled Latin-script model, which covers Cyrillic,
 * Latin, and common digit/punctuation glyphs — no extra download required.
 */
class CameraAnalyzer(
    private val onTextDetected: (String) -> Unit
) : ImageAnalysis.Analyzer {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image ?: run {
            imageProxy.close()
            return
        }

        val inputImage = InputImage.fromMediaImage(
            mediaImage,
            imageProxy.imageInfo.rotationDegrees
        )

        recognizer.process(inputImage)
            .addOnSuccessListener { visionText ->
                val text = visionText.text
                if (text.isNotBlank()) {
                    onTextDetected(text)
                }
            }
            .addOnCompleteListener {
                // Must close the proxy after processing is complete (success or failure)
                imageProxy.close()
            }
    }
}
