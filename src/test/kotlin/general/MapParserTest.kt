package de.unisaarland.cs.se.selab.parser

import org.junit.jupiter.api.Test
import kotlin.test.assertTrue
import kotlin.test.assertFalse

class MapParserTest {

    private val validMapJson = """
        {
            "tiles": [
                {
                    "id": 1,
                    "coordinates": {"x": 0, "y": 0},
                    "category": "FIELD",
                    "farm": 0,
                    "airflow": false,
                    "plant": "POTATO",
                    "possiblePlants": ["POTATO", "WHEAT"]
                },
                {
                    "id": 2,
                    "coordinates": {"x": 1, "y": 1},
                    "category": "FARMSTEAD",
                    "shed": true
                }
            ]
        }
    """.trimIndent()

    private val invalidMapJson = """
        {
            "tiles": [
                {
                    "id": -1,
                    "coordinates": {"x": 0, "y": 0},
                    "category": "UNKNOWN"
                }
            ]
        }
    """.trimIndent()

    @Test
    fun `parses valid map correctly`() {
        val simulationData = SimulationData()
        val parser = MapParser(simulationData)
        val result = parser.parse(validMapJson)
        assertTrue(result, "MapParser should parse a valid map successfully")
    }

    @Test
    fun `fails to parse invalid map`() {
        val simulationData = SimulationData()
        val parser = MapParser(simulationData)
        val result = parser.parse(invalidMapJson)
        assertFalse(result, "MapParser should fail on invalid map")
    }
}
