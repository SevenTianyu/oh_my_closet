package li.imvanessa.ohmycloset.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import li.imvanessa.ohmycloset.domain.RecommendationRequest
import li.imvanessa.ohmycloset.domain.WeatherSnapshot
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

    @Test
    fun saveOutfitPersistsDelimitedGarmentIdsAndRecommendationSnapshot() = runTest {
        val events = mutableListOf<String>()
        val dao = RecordingClosetDao(events = events, garments = emptyList())
        val repository = RoomClosetRepository(
            dao = dao,
            imageStorage = RecordingImageStorage(events),
            clock = { 1234L }
        )

        val outfitId = repository.saveOutfit(
            garmentIds = listOf(3L, 1L, 2L),
            request = recommendationRequest(),
            isFavorite = true
        )

        assertEquals(42L, outfitId)
        assertEquals("insertOutfit:3|1|2:true:1234", events.single())
        assertEquals("晴", dao.insertedOutfit!!.recommendationSnapshot.substringBefore("|"))
        assertEquals("通勤", dao.insertedOutfit!!.recommendationSnapshot.split("|")[2])
    }

    @Test
    fun recordWornInsertsWearLogAndUpdatesOutfitUsage() = runTest {
        val events = mutableListOf<String>()
        val dao = RecordingClosetDao(events = events, garments = emptyList())
        val repository = RoomClosetRepository(
            dao = dao,
            imageStorage = RecordingImageStorage(events),
            clock = { 5678L }
        )

        repository.recordWorn(
            outfitId = 7L,
            garmentIds = listOf(1L, 2L, 3L),
            weather = WeatherSnapshot.manual(text = "小雨", temperatureCelsius = 17),
            scene = "通勤",
            note = "今天穿过"
        )

        assertEquals(
            listOf(
                "insertWearLog:7:1|2|3:5678:通勤",
                "markOutfitWorn:7:5678"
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
            42L.also {
                insertedOutfit = entity
                events += "insertOutfit:${entity.garmentIds}:${entity.isFavorite}:${entity.createdAt}"
            }

        override suspend fun insertWearLog(entity: WearLogEntity): Long =
            73L.also {
                events += "insertWearLog:${entity.outfitId}:${entity.garmentIds}:${entity.wornAt}:${entity.scene}"
            }

        override suspend fun getOutfits(): List<OutfitEntity> =
            error("Not used")

        override suspend fun getWearLogs(): List<WearLogEntity> =
            error("Not used")

        override suspend fun updateFavorite(id: Long, isFavorite: Boolean, updatedAt: Long) {
            error("Not used")
        }

        override suspend fun updateOutfitFavorite(id: Long, isFavorite: Boolean) {
            events += "updateOutfitFavorite:$id:$isFavorite"
        }

        override suspend fun markOutfitWorn(id: Long, lastWornAt: Long) {
            events += "markOutfitWorn:$id:$lastWornAt"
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

        var insertedOutfit: OutfitEntity? = null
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
        category = "上衣",
        colors = "白色",
        seasons = "春季",
        formality = "日常",
        styles = "",
        scenes = "",
        material = null,
        customTags = "",
        isFavorite = false,
        note = null,
        createdAt = 10L,
        updatedAt = 10L
    )

    private fun recommendationRequest(): RecommendationRequest =
        RecommendationRequest(
            weather = WeatherSnapshot.manual(text = "晴", temperatureCelsius = 23),
            scene = "通勤",
            style = "简洁",
            formality = "日常",
            preferFavorites = true,
            note = "清爽一点"
        )
}
