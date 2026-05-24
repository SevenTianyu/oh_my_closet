package li.imvanessa.ohmycloset.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import li.imvanessa.ohmycloset.domain.Garment
import li.imvanessa.ohmycloset.domain.GarmentDraft
import li.imvanessa.ohmycloset.domain.GarmentValidator
import li.imvanessa.ohmycloset.domain.RecommendationRequest
import li.imvanessa.ohmycloset.domain.WeatherSnapshot
import li.imvanessa.ohmycloset.storage.GarmentImageStorage

interface ClosetRepository {
    fun observeGarments(): Flow<List<Garment>>
    suspend fun addGarment(draft: GarmentDraft): Long
    suspend fun setFavorite(id: Long, isFavorite: Boolean)
    suspend fun deleteGarments(ids: Set<Long>)
    suspend fun saveOutfit(
        garmentIds: List<Long>,
        request: RecommendationRequest,
        isFavorite: Boolean
    ): Long
    suspend fun setOutfitFavorite(id: Long, isFavorite: Boolean)
    suspend fun recordWorn(
        outfitId: Long,
        garmentIds: List<Long>,
        weather: WeatherSnapshot,
        scene: String?,
        note: String?
    )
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
        val garments = dao.deleteGarmentRecords(ids.toList())
        garments.forEach { garment -> imageStorage.delete(garment.imagePath) }
    }

    override suspend fun saveOutfit(
        garmentIds: List<Long>,
        request: RecommendationRequest,
        isFavorite: Boolean
    ): Long {
        val now = clock()
        return dao.insertOutfit(
            OutfitEntity(
                garmentIds = encodeIds(garmentIds),
                recommendationSnapshot = RecommendationSnapshotCodec.encode(request),
                isFavorite = isFavorite,
                createdAt = now,
                lastWornAt = null,
                wearCount = 0
            )
        )
    }

    override suspend fun setOutfitFavorite(id: Long, isFavorite: Boolean) {
        dao.updateOutfitFavorite(id, isFavorite)
    }

    override suspend fun recordWorn(
        outfitId: Long,
        garmentIds: List<Long>,
        weather: WeatherSnapshot,
        scene: String?,
        note: String?
    ) {
        val now = clock()
        dao.insertWearLog(
            WearLogEntity(
                outfitId = outfitId,
                garmentIds = encodeIds(garmentIds),
                wornAt = now,
                weatherSnapshot = RecommendationSnapshotCodec.encodeWeather(weather),
                scene = scene,
                note = note
            )
        )
        dao.markOutfitWorn(outfitId, now)
    }

    private fun encodeIds(ids: List<Long>): String =
        ids.joinToString("|")
}

object RecommendationSnapshotCodec {
    fun encode(request: RecommendationRequest): String =
        listOf(
            request.weather.text,
            request.weather.temperatureCelsius.toString(),
            request.scene,
            request.style,
            request.formality,
            request.preferFavorites.toString(),
            request.note.orEmpty()
        ).joinToString("|") { it.replace("|", " ") }

    fun encodeWeather(weather: WeatherSnapshot): String =
        listOf(
            weather.text,
            weather.temperatureCelsius.toString(),
            weather.feelsLikeCelsius?.toString().orEmpty(),
            weather.humidity?.toString().orEmpty(),
            weather.windScale.orEmpty(),
            weather.source.name
        ).joinToString("|") { it.replace("|", " ") }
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
