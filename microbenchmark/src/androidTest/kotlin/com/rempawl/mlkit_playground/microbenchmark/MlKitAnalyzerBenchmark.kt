package com.rempawl.mlkit_playground.microbenchmark

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.benchmark.junit4.BenchmarkRule
import androidx.benchmark.junit4.measureRepeated
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.objects.ObjectDetector
import com.google.mlkit.vision.text.TextRecognizer
import com.rempawl.image.processing.di.MLKitProvider
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MlKitAnalyzerBenchmark {

    @get:Rule
    val benchmarkRule = BenchmarkRule()

    private lateinit var textRecognizer: TextRecognizer
    private lateinit var objectDetector: ObjectDetector
    private lateinit var inputImage: InputImage

    @Before
    fun setUp() {
        textRecognizer = MLKitProvider.provideTextRecognizer()
        objectDetector = MLKitProvider.provideObjectDetector()

        val bitmap = Bitmap.createBitmap(640, 480, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint().apply {
            color = Color.BLACK
            textSize = 32f
        }
        canvas.drawColor(Color.WHITE)
        canvas.drawText("MLKit Microbenchmark Test", 50f, 100f, paint)
        inputImage = InputImage.fromBitmap(bitmap, 0)

        // Run warm-up processing before starting benchmark measurement
        try {
            Tasks.await(textRecognizer.process(inputImage))
        } catch (_: Exception) {
            // Ignore potential initialization exceptions during warm-up in test setup
        }
        try {
            Tasks.await(objectDetector.process(inputImage))
        } catch (_: Exception) {
            // Ignore potential initialization exceptions during warm-up in test setup
        }
    }

    @After
    fun tearDown() {
        textRecognizer.close()
        objectDetector.close()
    }

    @Test
    fun benchmarkTextRecognition() {
        benchmarkRule.measureRepeated {
            val result = Tasks.await(textRecognizer.process(inputImage))
            check(result != null) { "Text recognition result must not be null" }
        }
    }

    @Test
    fun benchmarkObjectDetection() {
        benchmarkRule.measureRepeated {
            val result = Tasks.await(objectDetector.process(inputImage))
            check(result != null) { "Object detection result must not be null" }
        }
    }
}
