package general

import de.unisaarland.cs.se.selab.parser.MapParser
import de.unisaarland.cs.se.selab.parser.SimulationData
import org.junit.jupiter.api.Test
import java.nio.file.Files
import java.nio.file.Paths
import kotlin.test.assertFalse
import kotlin.test.assertTrue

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

    @Test
    fun `parses 17 tile map correctly`() {
        val path = Paths.get("src/systemtest/resources/example/mapOf_17_Tiles.json")
        val jsonString = Files.readString(path)

        val simulationData = SimulationData()
        val parser = MapParser(simulationData)

        val result = parser.parse(jsonString)

        assertTrue(result, "MapParser should parse a valid map successfully")
    }
}
