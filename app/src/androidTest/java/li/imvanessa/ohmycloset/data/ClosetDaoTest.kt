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

    private fun entity(category: String, favorite: Boolean) = GarmentEntity(
        imagePath = "/tmp/sample.png",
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
}
