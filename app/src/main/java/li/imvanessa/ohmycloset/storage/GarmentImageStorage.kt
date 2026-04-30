package li.imvanessa.ohmycloset.storage

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class CameraImageTarget(
    val uri: Uri,
    val path: String
)

interface GarmentImageStorage {
    fun saveBitmap(bitmap: Bitmap): String
    fun createCameraImageTarget(): CameraImageTarget =
        error("当前图片存储不支持拍照写入")
    suspend fun copyFromGallery(uri: Uri): String =
        error("当前图片存储不支持相册导入")
    fun delete(path: String)
}

class FileGarmentImageStorage(
    context: Context
) : GarmentImageStorage {
    private val appContext = context.applicationContext
    private val directory = File(appContext.filesDir, "garments").apply { mkdirs() }
    private val canonicalDirectory = directory.canonicalFile

    override fun saveBitmap(bitmap: Bitmap): String {
        val file = File(directory, "${UUID.randomUUID()}.png")
        FileOutputStream(file).use { output ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
        }
        return file.absolutePath
    }

    override fun createCameraImageTarget(): CameraImageTarget {
        val file = File(directory, "${UUID.randomUUID()}.jpg")
        file.createNewFile()
        return CameraImageTarget(
            uri = FileProvider.getUriForFile(
                appContext,
                "${appContext.packageName}.fileprovider",
                file
            ),
            path = file.absolutePath
        )
    }

    override suspend fun copyFromGallery(uri: Uri): String =
        withContext(Dispatchers.IO) {
            val file = File(directory, "${UUID.randomUUID()}.jpg")
            try {
                appContext.contentResolver.openInputStream(uri).use { input ->
                    requireNotNull(input) { "无法读取选择的照片" }
                    FileOutputStream(file).use { output ->
                        input.copyTo(output)
                    }
                }
                file.absolutePath
            } catch (error: Throwable) {
                file.delete()
                throw error
            }
        }

    override fun delete(path: String) {
        val file = runCatching { File(path).canonicalFile }.getOrNull() ?: return
        if (file.isFile && file.toPath().startsWith(canonicalDirectory.toPath())) {
            file.delete()
        }
    }
}
