package li.imvanessa.ohmycloset.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import li.imvanessa.ohmycloset.domain.Garment
import li.imvanessa.ohmycloset.domain.GarmentDraft
import li.imvanessa.ohmycloset.domain.GarmentValidator
import li.imvanessa.ohmycloset.storage.GarmentImageStorage

interface ClosetRepository {
    fun observeGarments(): Flow<List<Garment>>
    suspend fun addGarment(draft: GarmentDraft): Long
    suspend fun setFavorite(id: Long, isFavorite: Boolean)
    suspend fun deleteGarments(ids: Set<Long>)
}

class RoomClosetRepository(
    private val dao: ClosetDao,
    private val imageStorage: GarmentImageStorage,
    private val clock: () -> Long = { System.currentTimeMillis() }
) : ClosetRepository {
    override fun observeGarments(): Flow<List<Garment>> =
        dao.observeGarments().map { entities -> entities.map { it.toDomain() } }

    override suspend fun addGarment(draft: GarmentDraft): Long {
        val errors = GarmentValidator.validate(draft)
        require(errors.isEmpty()) { errors.joinToString { it.message } }
        val now = clock()
        return dao.insertGarment(draft.toEntity(now))
    }

    override suspend fun setFavorite(id: Long, isFavorite: Boolean) {
        dao.updateFavorite(id, isFavorite, clock())
    }

    override suspend fun deleteGarments(ids: Set<Long>) {
        val garments = dao.getGarmentsByIds(ids.toList())
        garments.forEach { garment ->
            imageStorage.delete(garment.imagePath)
            dao.deleteOutfitsContaining(garment.id)
            dao.deleteWearLogsContaining(garment.id)
        }
        dao.deleteGarments(ids.toList())
    }
}

private fun GarmentDraft.toEntity(now: Long): GarmentEntity =
    GarmentEntity(
        imagePath = imagePath,
        category = category,
        colors = TagCodec.encode(colors),
        seasons = TagCodec.encode(seasons),
        formality = formality,
        styles = TagCodec.encode(styles),
        scenes = TagCodec.encode(scenes),
        material = material,
        customTags = TagCodec.encode(customTags),
        isFavorite = isFavorite,
        note = note,
        createdAt = now,
        updatedAt = now
    )

private fun GarmentEntity.toDomain(): Garment =
    Garment(
        id = id,
        imagePath = imagePath,
        category = category,
        colors = TagCodec.decode(colors),
        seasons = TagCodec.decode(seasons),
        formality = formality,
        styles = TagCodec.decode(styles),
        scenes = TagCodec.decode(scenes),
        material = material,
        customTags = TagCodec.decode(customTags),
        isFavorite = isFavorite,
        note = note,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
