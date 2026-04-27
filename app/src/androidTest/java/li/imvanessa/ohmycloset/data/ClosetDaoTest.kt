package li.imvanessa.ohmycloset.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ClosetDaoTest {
    private lateinit var database: ClosetDatabase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, ClosetDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertsUpdatesAndDeletesGarments() = runBlocking {
        val dao = database.closetDao()
        val id = dao.insertGarment(entity(category = "Top", favorite = false))

        assertEquals(1, dao.observeGarments().first().size)

        dao.updateFavorite(id, true, updatedAt = 20L)
        assertEquals(true, dao.observeGarments().first().first().isFavorite)

        dao.deleteGarments(listOf(id))
        assertEquals(emptyList<GarmentEntity>(), dao.observeGarments().first())
    }

    @Test
    fun deleteOutfitsContainingDeletesOnlyDelimitedGarmentMemberships() = runBlocking {
        val dao = database.closetDao()
        dao.insertOutfit(outfit(garmentIds = "1"))
        dao.insertOutfit(outfit(garmentIds = "1|2"))
        dao.insertOutfit(outfit(garmentIds = "2|1|3"))
        dao.insertOutfit(outfit(garmentIds = "2|1"))
        dao.insertOutfit(outfit(garmentIds = "10"))
        dao.insertOutfit(outfit(garmentIds = "10|2"))
        dao.insertOutfit(outfit(garmentIds = "2|10|3"))
        dao.insertOutfit(outfit(garmentIds = "2|10"))

        dao.deleteOutfitsContaining(garmentId = 1L)

        assertEquals(
            listOf("10", "10|2", "2|10|3", "2|10"),
            dao.getOutfits().map { it.garmentIds }
        )
    }

    @Test
    fun deleteWearLogsContainingDeletesOnlyDelimitedGarmentMemberships() = runBlocking {
        val dao = database.closetDao()
        dao.insertWearLog(wearLog(garmentIds = "1"))
        dao.insertWearLog(wearLog(garmentIds = "1|2"))
        dao.insertWearLog(wearLog(garmentIds = "2|1|3"))
        dao.insertWearLog(wearLog(garmentIds = "2|1"))
        dao.insertWearLog(wearLog(garmentIds = "10"))
        dao.insertWearLog(wearLog(garmentIds = "10|2"))
        dao.insertWearLog(wearLog(garmentIds = "2|10|3"))
        dao.insertWearLog(wearLog(garmentIds = "2|10"))

        dao.deleteWearLogsContaining(garmentId = 1L)

        assertEquals(
            listOf("10", "10|2", "2|10|3", "2|10"),
            dao.getWearLogs().map { it.garmentIds }
        )
    }

    @Test
    fun deleteGarmentRecordsDeletesRelatedRowsAndReturnsDeletedGarments() = runBlocking {
        val dao = database.closetDao()
        val firstId = dao.insertGarment(
            entity(category = "Top", favorite = false, imagePath = "/tmp/first.png")
        )
        val secondId = dao.insertGarment(
            entity(category = "Bottom", favorite = false, imagePath = "/tmp/second.png")
        )
        dao.insertOutfit(outfit(garmentIds = "$firstId|$secondId"))
        dao.insertOutfit(outfit(garmentIds = "$secondId"))
        dao.insertWearLog(wearLog(garmentIds = "$firstId"))
        dao.insertWearLog(wearLog(garmentIds = "$secondId"))

        val deleted = dao.deleteGarmentRecords(listOf(firstId))

        assertEquals(listOf("/tmp/first.png"), deleted.map { it.imagePath })
        assertEquals(listOf(secondId), dao.observeGarments().first().map { it.id })
        assertEquals(listOf("$secondId"), dao.getOutfits().map { it.garmentIds })
        assertEquals(listOf("$secondId"), dao.getWearLogs().map { it.garmentIds })
    }

    private fun entity(
        category: String,
        favorite: Boolean,
        imagePath: String = "/tmp/sample.png"
    ) = GarmentEntity(
        imagePath = imagePath,
        category = category,
        colors = "White",
        seasons = "Spring",
        formality = "Medium",
        styles = "",
        scenes = "",
        material = null,
        customTags = "",
        isFavorite = favorite,
        note = null,
        createdAt = 10L,
        updatedAt = 10L
    )

    private fun outfit(garmentIds: String) = OutfitEntity(
        garmentIds = garmentIds,
        recommendationSnapshot = "{}",
        isFavorite = false,
        createdAt = 10L,
        lastWornAt = null,
        wearCount = 0
    )

    private fun wearLog(garmentIds: String) = WearLogEntity(
        outfitId = 1L,
        garmentIds = garmentIds,
        wornAt = 10L,
        weatherSnapshot = null,
        scene = null,
        note = null
    )
}
