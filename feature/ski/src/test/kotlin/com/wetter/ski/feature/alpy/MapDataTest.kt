package com.wetter.ski.feature.alpy

import com.wetter.ski.feature.planner.data.MockPlannerRepository
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** The Lifts tab's "show on 3D map" finds a lift by name in the bundled map data. */
class MapDataTest {
    private val repo = MockPlannerRepository()

    @Test
    fun `mocked lift names exist in the bundled 3D map data`() {
        val features = Json.parseToJsonElement(
            File("src/main/assets/map/data/zillertal.geojson").readText()
        ).jsonObject["features"]!!.jsonArray
        val liftNames = features.map { it.jsonObject["properties"]!!.jsonObject }
            .filter { it["kind"]?.jsonPrimitive?.content == "lift" }
            .mapNotNull { it["name"]?.jsonPrimitive?.content }.toSet()
        repo.resorts().filter { it.mapArea == "zillertal" }.flatMap { it.lifts }.forEach { lift ->
            assertTrue("${lift.name} missing from zillertal.geojson", lift.name in liftNames)
        }
    }
}
