package li.imvanessa.ohmycloset.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ClosetDao {
    @Query("SELECT * FROM garments ORDER BY createdAt DESC")
    fun observeGarments(): Flow<List<GarmentEntity>>

    @Query("SELECT * FROM garments WHERE id IN (:ids)")
    suspend fun getGarmentsByIds(ids: List<Long>): List<GarmentEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertGarment(entity: GarmentEntity): Long

    @Query("UPDATE garments SET isFavorite = :isFavorite, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateFavorite(id: Long, isFavorite: Boolean, updatedAt: Long)

    @Query("DELETE FROM garments WHERE id IN (:ids)")
    suspend fun deleteGarments(ids: List<Long>)

    @Query("DELETE FROM outfits WHERE garmentIds LIKE '%' || :encodedId || '%'")
    suspend fun deleteOutfitsContaining(encodedId: String)

    @Query("DELETE FROM wear_logs WHERE garmentIds LIKE '%' || :encodedId || '%'")
    suspend fun deleteWearLogsContaining(encodedId: String)
}
