package li.imvanessa.ohmycloset.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "garments")
data class GarmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val imagePath: String,
    val category: String,
    val colors: String,
    val seasons: String,
    val formality: String,
    val styles: String,
    val scenes: String,
    val material: String?,
    val customTags: String,
    val isFavorite: Boolean,
    val note: String?,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "outfits")
data class OutfitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val garmentIds: String,
    val recommendationSnapshot: String,
    val isFavorite: Boolean,
    val createdAt: Long,
    val lastWornAt: Long?,
    val wearCount: Int
)

@Entity(tableName = "wear_logs")
data class WearLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val outfitId: Long,
    val garmentIds: String,
    val wornAt: Long,
    val weatherSnapshot: String?,
    val scene: String?,
    val note: String?
)
