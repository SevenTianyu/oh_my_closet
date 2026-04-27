package li.imvanessa.ohmycloset.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import li.imvanessa.ohmycloset.storage.GarmentImageStorage
import org.junit.Assert.assertEquals
import org.junit.Test

class RoomClosetRepositoryTest {
    @Test
    fun deleteGarmentsCleansDatabaseBeforeDeletingImages() = runTest {
        val events = mutableListOf<String>()
        val imagePath = "/private/garments/7.png"
        val dao = RecordingClosetDao(
            events = events,
            garments = listOf(garment(id = 7L, imagePath = imagePath))
        )
        val repository = RoomClosetRepository(
            dao = dao,
            imageStorage = RecordingImageStorage(events)
        )

        repository.deleteGarments(setOf(7L))

        assertEquals(
            listOf(
                "getGarmentsByIds:7",
                "deleteOutfitsContaining:7",
                "deleteWearLogsContaining:7",
                "deleteGarments:7",
                "deleteImage:$imagePath"
            ),
            events
        )
    }

    private class RecordingClosetDao(
        private val events: MutableList<String>,
        garments: List<GarmentEntity>
    ) : ClosetDao() {
        private val garmentFlow = MutableStateFlow(garments)

        override fun observeGarments(): Flow<List<GarmentEntity>> = garmentFlow

        override suspend fun getGarmentsByIds(ids: List<Long>): List<GarmentEntity> {
            events += "getGarmentsByIds:${ids.joinToString(",")}"
            return garmentFlow.value.filter { it.id in ids }
        }

        override suspend fun insertGarment(entity: GarmentEntity): Long =
            error("Not used")

        override suspend fun insertOutfit(entity: OutfitEntity): Long =
            error("Not used")

        override suspend fun insertWearLog(entity: WearLogEntity): Long =
            error("Not used")

        override suspend fun getOutfits(): List<OutfitEntity> =
            error("Not used")

        override suspend fun getWearLogs(): List<WearLogEntity> =
            error("Not used")

        override suspend fun updateFavorite(id: Long, isFavorite: Boolean, updatedAt: Long) {
            error("Not used")
        }

        override suspend fun deleteGarments(ids: List<Long>) {
            events += "deleteGarments:${ids.joinToString(",")}"
            garmentFlow.value = garmentFlow.value.filterNot { it.id in ids }
        }

        override suspend fun deleteOutfitsContaining(garmentId: Long) {
            events += "deleteOutfitsContaining:$garmentId"
        }

        override suspend fun deleteWearLogsContaining(garmentId: Long) {
            events += "deleteWearLogsContaining:$garmentId"
        }
    }

    private class RecordingImageStorage(
        private val events: MutableList<String>
    ) : GarmentImageStorage {
        override fun saveBitmap(bitmap: android.graphics.Bitmap): String =
            error("Not used")

        override fun delete(path: String) {
            events += "deleteImage:$path"
        }
    }

    private fun garment(id: Long, imagePath: String) = GarmentEntity(
        id = id,
        imagePath = imagePath,
        category = "Top",
        colors = "White",
        seasons = "Spring",
        formality = "Medium",
        styles = "",
        scenes = "",
        material = null,
        customTags = "",
        isFavorite = false,
        note = null,
        createdAt = 10L,
        updatedAt = 10L
    )
}
