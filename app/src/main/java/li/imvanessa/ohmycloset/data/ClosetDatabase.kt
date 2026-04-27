package li.imvanessa.ohmycloset.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [GarmentEntity::class, OutfitEntity::class, WearLogEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ClosetDatabase : RoomDatabase() {
    abstract fun closetDao(): ClosetDao
}
