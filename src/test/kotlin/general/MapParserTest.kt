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
                  "id": 0,
                  "coordinates": { "x": 0, "y": 0 },
                  "category": "FIELD",
                  "farm": 0,
                  "capacity": 10000,
                  "possiblePlants": ["POTATO", "WHEAT"],
                  "airflow": false
                  
                },
                {
                  "id": 4,
                  "coordinates": { "x": 1, "y": 1 },
                  "category": "FARMSTEAD",
                  "farm": 0,
                  "shed": true,
                  "airflow": false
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
        val path = Paths.get("src/systemtest/resources/example/mapParserTests/mapOf_17_Tiles.json")
        val jsonString = Files.readString(path)

        val simulationData = SimulationData()
        val parser = MapParser(simulationData)

        val result = parser.parse(jsonString)

        assertTrue(result, "MapParser should parse a valid map successfully")
    }

    @Test
    fun `parses 17 tile map of ROAD and some VILAAGE and FOREST`() {
        val path = Paths.get("src/systemtest/resources/example/mapParserTests/mapOf_17_Tiles_all_ROAD.json")
        val jsonString = Files.readString(path)

        val simulationData = SimulationData()
        val parser = MapParser(simulationData)

        val result = parser.parse(jsonString)

        assertTrue(result, "MapParser should parse a valid map successfully")
    }

    @Test
    fun `parses 17 tile map of ROAD and some Village`() {
        val path = Paths.get("src/systemtest/resources/example/mapParserTests/mapOf_17_Tiles_all_ROAD.json")
        val jsonString = Files.readString(path)

        val simulationData = SimulationData()
        val parser = MapParser(simulationData)

        val result = parser.parse(jsonString)

        assertTrue(result, "MapParser should parse a valid map successfully")
    }

    @Test
    fun `parses 17 tile map of Village adjoin Forest Invalid`() {
        val path = Paths.get("src/systemtest/resources/example/mapParserTests/VILLAGE_adjoin_FOREST.json")
        val jsonString = Files.readString(path)

        val simulationData = SimulationData()
        val parser = MapParser(simulationData)

        val result = parser.parse(jsonString)

        assertFalse(result, "MapParser should not parse cause Village adjoin Forest Invalid")
    }

    @Test
    fun `parses a map of 3 tiles and have airflow ture `() {
        val path = Paths.get("src/systemtest/resources/example/mapParserTests/map_Of_3Tiles_airflow_true.json")
        val jsonString = Files.readString(path)

        val simulationData = SimulationData()
        val parser = MapParser(simulationData)

        val result = parser.parse(jsonString)

        assertTrue(result, "MapParser should parse cause airflow true and direction 0")
    }

    @Test
    fun `checking wrong cases `() {
        val path = Paths.get("src/systemtest/resources/example/mapParserTests/17tiles_checking_wrong_cases.json")
        val jsonString = Files.readString(path)

        val simulationData = SimulationData()
        val parser = MapParser(simulationData)

        val result = parser.parse(jsonString)

        assertFalse(result, "test_wrong cases")
        // two tiles have same id tested and even coordinates for FARMSTEAD and MEADOW
        // negative coordinates (-1,-1)
        // negative values for capacity and farm and id
        // testing field with a Plantation Plant ALMOND
    }
}
