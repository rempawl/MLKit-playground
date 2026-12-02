package com.rempawl.mlkit_playground.microbenchmark

import android.graphics.Bitmap
import androidx.benchmark.junit4.BenchmarkRule
import androidx.benchmark.junit4.measureRepeated
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.mlkit.vision.common.InputImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ImagePreparationBenchmark {

    @get:Rule
    val benchmarkRule = BenchmarkRule()

    // Pre-allocate benchmark data outside measureRepeated block
    private val testBitmap: Bitmap = Bitmap.createBitmap(640, 480, Bitmap.Config.ARGB_8888)
    private val nv21ByteArray: ByteArray = ByteArray(640 * 480 * 3 / 2)

    @Test
    fun benchmarkInputImageFromBitmap() {
        benchmarkRule.measureRepeated {
            val inputImage = InputImage.fromBitmap(testBitmap, 0)
            check(inputImage.width == 640) { "Input image width mismatch" }
        }
    }

    @Test
    fun benchmarkInputImageFromByteArray() {
        benchmarkRule.measureRepeated {
            val inputImage = InputImage.fromByteArray(
                nv21ByteArray,
                640,
                480,
                0,
                InputImage.IMAGE_FORMAT_NV21
            )
            check(inputImage.width == 640) { "Input image width mismatch" }
        }
    }

    @Test
    fun benchmarkBitmapScaling() {
        benchmarkRule.measureRepeated {
            val scaledBitmap = Bitmap.createScaledBitmap(testBitmap, 320, 240, true)
            check(scaledBitmap.width == 320) { "Scaled bitmap width mismatch" }
        }
    }
}
