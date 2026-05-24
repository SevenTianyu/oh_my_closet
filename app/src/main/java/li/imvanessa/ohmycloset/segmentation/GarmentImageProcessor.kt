package li.imvanessa.ohmycloset.segmentation

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.max
import kotlin.math.min
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.task.vision.segmenter.ImageSegmenter
import org.tensorflow.lite.task.vision.segmenter.OutputType

enum class ManualCropPreset {
    Full,
    CenterSquare,
    TopHalf,
    BottomHalf
}

class GarmentImageProcessor(context: Context) {
    private val appContext = context.applicationContext
    private val directory = File(context.applicationContext.filesDir, "garments").apply { mkdirs() }

    fun createAutomaticWhiteBackground(sourcePath: String): String {
        val source = decodeSource(sourcePath)
        val modelBounds = findModelForegroundBounds(source)
            ?.takeIf { it.isUsefulFor(source) }
        val bounds = modelBounds
            ?: findForegroundBounds(source)
            ?: Rect(0, 0, source.width, source.height)
        return saveWhiteBackground(source, padded(bounds, source.width, source.height, 8))
    }

    fun createManualCrop(sourcePath: String, preset: ManualCropPreset): String {
        val source = decodeSource(sourcePath)
        val bounds = when (preset) {
            ManualCropPreset.Full -> Rect(0, 0, source.width, source.height)
            ManualCropPreset.CenterSquare -> centerSquare(source.width, source.height)
            ManualCropPreset.TopHalf -> Rect(0, 0, source.width, source.height / 2)
            ManualCropPreset.BottomHalf -> Rect(0, source.height / 2, source.width, source.height)
        }
        return saveWhiteBackground(source, bounds)
    }

    private fun decodeSource(sourcePath: String): Bitmap =
        requireNotNull(BitmapFactory.decodeFile(sourcePath)) { "无法读取图片" }

    private fun findModelForegroundBounds(source: Bitmap): Rect? =
        runCatching {
            val options = ImageSegmenter.ImageSegmenterOptions.builder()
                .setOutputType(OutputType.CONFIDENCE_MASK)
                .build()
            ImageSegmenter.createFromFileAndOptions(appContext, MODEL_ASSET, options).use { segmenter ->
                val segmentation = segmenter.segment(TensorImage.fromBitmap(source)).firstOrNull()
                    ?: return@runCatching null
                val masks = segmentation.masks
                if (masks.size <= 1) return@runCatching null

                var left = source.width
                var top = source.height
                var right = -1
                var bottom = -1

                masks.drop(1).forEach { mask ->
                    val confidence = mask.tensorBuffer.floatArray
                    val maskWidth = mask.width
                    val maskHeight = mask.height
                    confidence.forEachIndexed { index, value ->
                        if (value > MODEL_CONFIDENCE_THRESHOLD) {
                            val maskX = index % maskWidth
                            val maskY = index / maskWidth
                            val sourceX = maskX * source.width / maskWidth
                            val sourceY = maskY * source.height / maskHeight
                            left = min(left, sourceX)
                            top = min(top, sourceY)
                            right = max(right, sourceX + 1)
                            bottom = max(bottom, sourceY + 1)
                        }
                    }
                }

                if (right > left && bottom > top) Rect(left, top, right, bottom) else null
            }
        }.getOrNull()

    private fun findForegroundBounds(bitmap: Bitmap): Rect? {
        var left = bitmap.width
        var top = bitmap.height
        var right = -1
        var bottom = -1
        val background = bitmap.getPixel(0, 0)

        for (x in 0 until bitmap.width) {
            for (y in 0 until bitmap.height) {
                if (bitmap.getPixel(x, y).diff(background) > 40 && bitmap.getPixel(x, y).diff(Color.WHITE) > 24) {
                    left = min(left, x)
                    top = min(top, y)
                    right = max(right, x + 1)
                    bottom = max(bottom, y + 1)
                }
            }
        }

        return if (right > left && bottom > top) Rect(left, top, right, bottom) else null
    }

    private fun saveWhiteBackground(source: Bitmap, crop: Rect): String {
        val output = Bitmap.createBitmap(crop.width(), crop.height(), Bitmap.Config.ARGB_8888)
        output.eraseColor(Color.WHITE)
        Canvas(output).drawBitmap(
            source,
            crop,
            Rect(0, 0, output.width, output.height),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        )
        val file = File(directory, "${UUID.randomUUID()}.png")
        FileOutputStream(file).use { stream ->
            output.compress(Bitmap.CompressFormat.PNG, 100, stream)
        }
        return file.absolutePath
    }

    private fun padded(bounds: Rect, width: Int, height: Int, padding: Int): Rect =
        Rect(
            max(0, bounds.left - padding),
            max(0, bounds.top - padding),
            min(width, bounds.right + padding),
            min(height, bounds.bottom + padding)
        )

    private fun centerSquare(width: Int, height: Int): Rect {
        val size = min(width, height)
        val left = (width - size) / 2
        val top = (height - size) / 2
        return Rect(left, top, left + size, top + size)
    }

    private fun Rect.isUsefulFor(source: Bitmap): Boolean {
        val area = width() * height()
        val sourceArea = source.width * source.height
        return area in (sourceArea / 100)..(sourceArea * 9 / 10)
    }

    private fun Int.diff(other: Int): Int =
        maxOf(
            kotlin.math.abs(Color.red(this) - Color.red(other)),
            kotlin.math.abs(Color.green(this) - Color.green(other)),
            kotlin.math.abs(Color.blue(this) - Color.blue(other))
        )

    private companion object {
        const val MODEL_ASSET = "deeplabv3.tflite"
        const val MODEL_CONFIDENCE_THRESHOLD = 0.35f
    }
}
