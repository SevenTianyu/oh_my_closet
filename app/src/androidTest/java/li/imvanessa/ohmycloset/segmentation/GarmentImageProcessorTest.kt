package li.imvanessa.ohmycloset.segmentation

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.io.FileOutputStream

class GarmentImageProcessorTest {
    @Test
    fun automaticWhiteBackgroundTrimsPlainPhotoForeground() {
        val source = createSourceImage { bitmap ->
            for (x in 30 until 90) {
                for (y in 40 until 110) {
                    bitmap.setPixel(x, y, Color.rgb(200, 30, 40))
                }
            }
        }
        val processor = GarmentImageProcessor(ApplicationProvider.getApplicationContext())

        val outputPath = processor.createAutomaticWhiteBackground(source.absolutePath)

        val output = Bitmap.createBitmap(BitmapFactory.decodeFile(outputPath))
        assertEquals(Color.WHITE, output.getPixel(0, 0))
        assertTrue(output.width < 120)
        assertTrue(output.height < 140)
        assertTrue(output.hasColoredPixel())
    }

    @Test
    fun manualCropCreatesWhiteBackgroundFromSelectedPreset() {
        val source = createSourceImage { bitmap ->
            for (x in 10 until 110) {
                for (y in 70 until 130) {
                    bitmap.setPixel(x, y, Color.rgb(20, 80, 200))
                }
            }
        }
        val processor = GarmentImageProcessor(ApplicationProvider.getApplicationContext())

        val outputPath = processor.createManualCrop(source.absolutePath, ManualCropPreset.BottomHalf)

        val output = BitmapFactory.decodeFile(outputPath)
        assertEquals(Color.WHITE, output.getPixel(0, 0))
        assertTrue(output.hasColoredPixel())
    }

    private fun createSourceImage(draw: (Bitmap) -> Unit): File {
        val bitmap = Bitmap.createBitmap(120, 140, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.WHITE)
        draw(bitmap)
        val file = File.createTempFile("garment-source", ".png")
        FileOutputStream(file).use { output ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
        }
        return file
    }

    private fun Bitmap.hasColoredPixel(): Boolean {
        for (x in 0 until width) {
            for (y in 0 until height) {
                if (getPixel(x, y) != Color.WHITE) return true
            }
        }
        return false
    }
}
