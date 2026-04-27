package li.imvanessa.ohmycloset.storage

import android.content.Context
import android.graphics.Bitmap
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

interface GarmentImageStorage {
    fun saveBitmap(bitmap: Bitmap): String
    fun delete(path: String)
}

class FileGarmentImageStorage(
    context: Context
) : GarmentImageStorage {
    private val directory = File(context.filesDir, "garments").apply { mkdirs() }

    override fun saveBitmap(bitmap: Bitmap): String {
        val file = File(directory, "${UUID.randomUUID()}.png")
        FileOutputStream(file).use { output ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
        }
        return file.absolutePath
    }

    override fun delete(path: String) {
        File(path).delete()
    }
}
