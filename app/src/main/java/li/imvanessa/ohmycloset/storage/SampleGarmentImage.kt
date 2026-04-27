package li.imvanessa.ohmycloset.storage

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path

object SampleGarmentImage {
    fun create(): Bitmap {
        val bitmap = Bitmap.createBitmap(512, 512, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        val shirt = Path().apply {
            moveTo(150f, 130f)
            lineTo(215f, 95f)
            lineTo(256f, 140f)
            lineTo(297f, 95f)
            lineTo(362f, 130f)
            lineTo(410f, 220f)
            lineTo(344f, 250f)
            lineTo(344f, 405f)
            lineTo(168f, 405f)
            lineTo(168f, 250f)
            lineTo(102f, 220f)
            close()
        }

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(238, 241, 245)
            style = Paint.Style.FILL
        }
        canvas.drawPath(shirt, paint)

        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(80, 86, 96)
            style = Paint.Style.STROKE
            strokeWidth = 8f
        }
        canvas.drawPath(shirt, stroke)

        return bitmap
    }
}
