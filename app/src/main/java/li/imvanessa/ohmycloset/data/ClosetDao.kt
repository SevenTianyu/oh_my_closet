package li.imvanessa.ohmycloset.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class ClosetDao {
    @Query("SELECT * FROM garments ORDER BY createdAt DESC")
    abstract fun observeGarments(): Flow<List<GarmentEntity>>

    @Query("SELECT * FROM garments WHERE id IN (:ids)")
    abstract suspend fun getGarmentsByIds(ids: List<Long>): List<GarmentEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    abstract suspend fun insertGarment(entity: GarmentEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    abstract suspend fun insertOutfit(entity: OutfitEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    abstract suspend fun insertWearLog(entity: WearLogEntity): Long

    @Query("SELECT * FROM outfits ORDER BY id ASC")
    abstract suspend fun getOutfits(): List<OutfitEntity>

    @Query("SELECT * FROM wear_logs ORDER BY id ASC")
    abstract suspend fun getWearLogs(): List<WearLogEntity>

    @Query("UPDATE garments SET isFavorite = :isFavorite, updatedAt = :updatedAt WHERE id = :id")
    abstract suspend fun updateFavorite(id: Long, isFavorite: Boolean, updatedAt: Long)

    @Query("UPDATE outfits SET isFavorite = :isFavorite WHERE id = :id")
    abstract suspend fun updateOutfitFavorite(id: Long, isFavorite: Boolean)

    @Query("UPDATE outfits SET lastWornAt = :lastWornAt, wearCount = wearCount + 1 WHERE id = :id")
    abstract suspend fun markOutfitWorn(id: Long, lastWornAt: Long)

    @Query("DELETE FROM garments WHERE id IN (:ids)")
    abstract suspend fun deleteGarments(ids: List<Long>)

    @Transaction
    open suspend fun deleteGarmentRecords(ids: List<Long>): List<GarmentEntity> {
        val garments = getGarmentsByIds(ids)
        garments.forEach { garment ->
            deleteOutfitsContaining(garment.id)
            deleteWearLogsContaining(garment.id)
        }
        deleteGarments(ids)
        return garments
    }

    @Query(
        """
        DELETE FROM outfits
        WHERE garmentIds = CAST(:garmentId AS TEXT)
            OR garmentIds LIKE CAST(:garmentId AS TEXT) || '|%'
            OR garmentIds LIKE '%|' || CAST(:garmentId AS TEXT) || '|%'
            OR garmentIds LIKE '%|' || CAST(:garmentId AS TEXT)
        """
    )
    abstract suspend fun deleteOutfitsContaining(garmentId: Long)

    @Query(
        """
        DELETE FROM wear_logs
        WHERE garmentIds = CAST(:garmentId AS TEXT)
            OR garmentIds LIKE CAST(:garmentId AS TEXT) || '|%'
            OR garmentIds LIKE '%|' || CAST(:garmentId AS TEXT) || '|%'
            OR garmentIds LIKE '%|' || CAST(:garmentId AS TEXT)
        """
    )
    abstract suspend fun deleteWearLogsContaining(garmentId: Long)
}
