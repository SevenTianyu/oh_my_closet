package li.imvanessa.ohmycloset.storage

import android.graphics.Bitmap
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GarmentImageStorageTest {
    @Test
    fun savesAndDeletesPng() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val storage = FileGarmentImageStorage(context)
        val bitmap = Bitmap.createBitmap(12, 12, Bitmap.Config.ARGB_8888)

        val path = storage.saveBitmap(bitmap)
        assertTrue(java.io.File(path).exists())

        storage.delete(path)
        assertFalse(java.io.File(path).exists())
    }

    @Test
    fun deleteIgnoresPathsOutsideGarmentDirectory() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val storage = FileGarmentImageStorage(context)
        val outside = java.io.File(context.filesDir, "outside.txt").apply {
            writeText("keep")
        }

        storage.delete(outside.absolutePath)

        assertTrue(outside.exists())
        outside.delete()
    }
}
