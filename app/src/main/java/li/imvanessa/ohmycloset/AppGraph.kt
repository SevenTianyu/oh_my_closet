package li.imvanessa.ohmycloset

import android.content.Context
import androidx.room.Room
import li.imvanessa.ohmycloset.data.ClosetDatabase
import li.imvanessa.ohmycloset.data.ClosetRepository
import li.imvanessa.ohmycloset.data.RoomClosetRepository
import li.imvanessa.ohmycloset.storage.FileGarmentImageStorage

object AppGraph {
    @Volatile private var repository: ClosetRepository? = null

    fun closetRepository(context: Context): ClosetRepository =
        repository ?: synchronized(this) {
            repository ?: buildRepository(context.applicationContext).also { repository = it }
        }

    private fun buildRepository(context: Context): ClosetRepository {
        val database = Room.databaseBuilder(
            context,
            ClosetDatabase::class.java,
            "oh_my_closet.db"
        ).build()

        return RoomClosetRepository(
            dao = database.closetDao(),
            imageStorage = FileGarmentImageStorage(context)
        )
    }
}
