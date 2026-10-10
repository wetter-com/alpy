package com.wetter.ski.feature.planner.data

/**
 * Single entry point for planner data. [MockPlannerRepository] serves hard-coded data until the
 * planner API is available; screens only depend on this interface.
 */
interface PlannerRepository {
    fun liveResortCount(): Int
    fun resorts(): List<Resort>
    fun resort(id: String): Resort?
    fun eveningBrief(resortId: String): EveningBrief
    fun morningUpdate(resortId: String): MorningUpdate
    fun insights(resortId: String): Insights
    fun nearbySnow(): List<NearbySnow>

    /** Expected new snow until a trip [daysOut] days away, as a range ("8 – 14 cm"). */
    fun snowBeforeTrip(resortId: String, daysOut: Long): String
}

/**
 * Planner data: the hard-coded resorts plus the ski areas picked through the wetter.com search
 * ([pickedResorts], from the stored settings).
 */
class MockPlannerRepository(
    private val pickedResorts: () -> Collection<PickedSkiArea> = { emptyList() }
) : PlannerRepository {
    override fun liveResortCount() = MockSkiData.LIVE_RESORT_COUNT
    override fun resorts() = MockSkiData.resorts
    override fun resort(id: String) =
        MockSkiData.resorts.firstOrNull { it.id == id } ?: pickedResorts().firstOrNull { it.id == id }?.toResort()
    override fun eveningBrief(resortId: String) = MockSkiData.eveningBrief(
        resort(resortId) ?: MockSkiData.resorts.first()
    )
    override fun morningUpdate(resortId: String) = MockSkiData.morningUpdate(
        resort(resortId) ?: MockSkiData.resorts.first()
    )
    override fun insights(resortId: String) = MockSkiData.insights(resort(resortId) ?: MockSkiData.resorts.first())
    override fun nearbySnow() = MockSkiData.resorts.filter { it.isLive }.sortedByDescending { it.newSnowCm }.take(
        NEARBY_SNOW_RESORTS
    )
        .map { NearbySnow(it.id, it.newSnowCm, it.weather, it.driveMinutes) }

    override fun snowBeforeTrip(resortId: String, daysOut: Long) = MockSkiData.snowBeforeTrip(daysOut)
}

private const val NEARBY_SNOW_RESORTS = 4
