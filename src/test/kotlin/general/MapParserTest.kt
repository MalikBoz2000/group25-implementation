package general

import de.unisaarland.cs.se.selab.parser.MapParser
import de.unisaarland.cs.se.selab.parser.SimulationData
import org.junit.jupiter.api.Test
import java.nio.file.Files
import java.nio.file.Paths
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MapParserTest {

    private fun quickParse(json: String): Boolean {
        val simulationData = SimulationData()
        val parser = MapParser(simulationData)
        return parser.parse(json)
    }

    @Test
    fun `parses valid map correctly`() {
        val json = """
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
        assertTrue(quickParse(json), "MapParser should parse a valid map successfully")
    }

    @Test
    fun `fails to parse invalid map`() {
        val json = """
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
        assertFalse(quickParse(json), "MapParser should fail on invalid map")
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

    @Test
    fun `50 tiles `() {
        val path = Paths.get("src/systemtest/resources/example/mapParserTests/map_of_50_tiles.json")
        val jsonString = Files.readString(path)

        val simulationData = SimulationData()
        val parser = MapParser(simulationData)

        val result = parser.parse(jsonString)

        assertTrue(result, "test_wrong cases")
    }

    @Test
    fun `parses invalid plant`() {
        val json = """
        {
           "tiles": [
                {
                  "id": 0,
                  "coordinates": { "x": 0, "y": 0 },
                  "category": "FIELD",
                  "farm": 0,
                  "capacity": 10000,
                  "possiblePlants": ["POTATO", "APPLE"],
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
        assertFalse(quickParse(json), "MapParser should parse a valid map successfully")
    }

    @Test
    fun `empty possible plant`() {
        val json = """
        {
           "tiles": [
                {
                  "id": 0,
                  "coordinates": { "x": 0, "y": 2 },
                  "category": "FIELD",
                  "farm": 0,
                  "capacity": 10000,
                  "possiblePlants": [],
                  "airflow": false
                  
                },
                {
                  "id": 4,
                  "coordinates": { "x": 1, "y": 1 },
                  "category": "FARMSTEAD",
                  "farm": 0,
                  "shed": true,
                  "airflow": false
                },
                { "id": 6,
                    "coordinates": { "x": 1, "y": 3 },
                    "category": "VILLAGE"
                },    
            ]       
        }
        """.trimIndent()

        assertTrue(quickParse(json), "MapParser should parse a valid map successfully")
    }

    @Test
    fun `airflow true but no direction`() {
        val json = """
        {
           "tiles": [
                {
                  "id": 0,
                  "coordinates": { "x": 0, "y": 0 },
                  "category": "FIELD",
                  "farm": 0,
                  "capacity": 10000,
                  "possiblePlants": ["POTATO", "APPLE"],
                  "airflow": true
                  
                },
                {
                  "id": 4,
                  "coordinates": { "x": 1, "y": 1 },
                  "category": "FARMSTEAD",
                  "farm": 0,
                  "shed": true,
                  "airflow": true
                }
            ]
        }
        """.trimIndent()
        assertFalse(quickParse(json), "MapParser should parse a valid map successfully")
    }

    @Test
    fun `wrong coordinates`() {
        val json = """
        {
           "tiles": [
                {
                  "id": 0,
                  "coordinates": { "x": 1, "y": 1 },
                  "category": "FIELD",
                  "farm": 0,
                  "capacity": 10000,
                  "possiblePlants": [],
                  "airflow": false
                  
                },
                {
                  "id": 4,
                  "coordinates": { "x": 1, "y": 1 },
                  "category": "FARMSTEAD",
                  "farm": 0,
                  "shed": true,
                  "airflow": false
                },
                 {  "id": 6,
                    "coordinates": { "x": 1, "y": 3 },
                    "category": "VILLAGE"
                }, 
            ]
        }
        """.trimIndent()
        assertFalse(quickParse(json), "MapParser should parse a valid map successfully")
    }

    @Test
    fun `empty map`() {
        val json = """
        {
           "tiles": [
                
          
            ]
        }
        """.trimIndent()

        assertFalse(quickParse(json), "MapParser should parse a valid map successfully")
    }

    @Test
    fun `airflow in village`() {
        val json = """
        {
           "tiles": [
                {
                  "id": 4,
                  "coordinates": { "x": 1, "y": 1 },
                  
                  "category": "VILLAGE",
                  
                },
          
            ]
        }
        """.trimIndent()
        assertTrue(quickParse(json), "MapParser should parse a valid map successfully")
    }

    @Test
    fun `shed not there `() {
        val json = """
        {
           "tiles": [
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
        assertTrue(quickParse(json), "MapParser should parse a valid map successfully")
    }

    @Test
    fun `meadow has farm`() { // should be fixd
        val json = """
        {
           "tiles": [
             {
              "id": 7,
              "coordinates": { "x": 3, "y": 3 },
              "farm": 0,
              "category": "MEADOW",
              "airflow": false,
              }
                
            ]
        }
        """.trimIndent()
        assertFalse(quickParse(json), "MapParser should parse a valid map successfully")
    }

    @Test
    fun `id has String`() {
        val json = """
        {
           "tiles": [
             {
              "id": "7",
              "coordinates": { "x": 3  , "y": 3 },
              "category": "MEADOW",
              "airflow": false,
              }
                
            ]
        }
        """.trimIndent()
        assertFalse(quickParse(json), "MapParser should parse a valid map successfully")
    }

    @Test
    fun `road has farm`() { // should be fixed
        val json = """
        {
           "tiles": [
              {
                  "id": 4,
                  "coordinates": { "x": 1, "y": 1 },
                  "farm": 0,
                  "category": "ROAD",
                  "airflow": false,
               },
                
            ]
        }
        """.trimIndent()
        assertFalse(quickParse(json), "MapParser should parse a valid map successfully")
    }

    @Test
    fun `forest has farm and shed `() { // should be fixed for shed and farm
        val json = """
        {
           "tiles": [
              {
                  "id": 4,
                  "coordinates": { "x": 1, "y": 1 },
                  "farm": 0,
                  "shed": false,
                  "category": "FOREST",
                  "airflow": false,
               },
                
            ]
        }
        """.trimIndent()
        assertFalse(quickParse(json), "MapParser should parse a valid map successfully")
    }

    @Test
    fun `big map `() {
        val path = Paths.get("src/systemtest/resources/testConfig/map_big.json")
        val jsonString = Files.readString(path)

        val simulationData = SimulationData()
        val parser = MapParser(simulationData)

        val result = parser.parse(jsonString)

        assertTrue(result, "it should succeed")
    }

    @Test
    fun `medium map `() {
        val path = Paths.get("src/systemtest/resources/testConfig/map_medium.json")
        val jsonString = Files.readString(path)

        val simulationData = SimulationData()
        val parser = MapParser(simulationData)

        val result = parser.parse(jsonString)

        assertTrue(result, "it should succeed")
    }

    @Test
    fun `small map `() {
        val path = Paths.get("src/systemtest/resources/testConfig/map_small.json")
        val jsonString = Files.readString(path)

        val simulationData = SimulationData()
        val parser = MapParser(simulationData)

        val result = parser.parse(jsonString)

        assertTrue(result, "it should succeed")
    }

    @Test
    fun `Dont grow on square FIELD Plant (road )`() {
        val json = """
        {
           "tiles": [
              {
                  "id": 4,
                  "coordinates": { "x": 1, "y": 1 },
                  "category": "ROAD",
                  "possiblePlants": ["POTATO"],
                  "airflow": false,
                 
               },
                
            ]
        }
        """.trimIndent()

        assertFalse(quickParse(json), "MapParser should not parse a invalid map successfully")
    }

    @Test
    fun `Dont grow on square PLANTAION Plant (road )`() {
        val json = """
        {
           "tiles": [
              {
                  "id": 4,
                  "coordinates": { "x": 1, "y": 1 },
                  "category": "ROAD",
                  "plant": "ALMOND",
                  "airflow": false,
                 
               },
                
            ]
        }
        """.trimIndent()
        assertFalse(quickParse(json), "MapParser should not parse a invalid map successfully")
    }

    @Test
    fun `Dont grow on square PLANTAION Plant (Village)`() {
        val json = """
        {
           "tiles": [
              {
                  "id": 4,
                  "coordinates": { "x": 1, "y": 1 },
                  "category": "VILLAGE",
                  "plants": "APPLE",
                 
               },
                
            ]
        }
        """.trimIndent()

        assertFalse(quickParse(json), "MapParser should not parse a invalid map successfully")
    }

    @Test
    fun `Dont grow on square FIELD Plant (Village)`() {
        val json = """
        {
           "tiles": [
              {
                  "id": 4,
                  "coordinates": { "x": 1, "y": 1 },
                  "category": "VILLAGE",
                  "possiblePlants": ["POTATO"],
                 
               },
                
            ]
        }
        """.trimIndent()
        assertFalse(quickParse(json), "MapParser should not parse a invalid map successfully")
    }

    @Test
    fun `Dont grow on square PLANTATION Plant (Forest)`() {
        val json = """
        {
           "tiles": [
              {
                  "id": 4,
                  "coordinates": { "x": 1, "y": 1 },
                  "category": "FOREST",
                  "plants": "APPLE",
                  "airflow": false,
                 
                 
               },
                
            ]
        }
        """.trimIndent()
        assertFalse(quickParse(json), "MapParser should not parse a invalid map successfully")
    }

    @Test
    fun `Dont grow on square FIELD Plant (Forest)`() {
        val json = """
        {
           "tiles": [
              {
                  "id": 4,
                  "coordinates": { "x": 1, "y": 1 },
                  "category": "FOREST",
                  "possiblePlants": ["POTATO"],
                  "airflow": false,
                  
                 
               },
                
            ]
        }
        """.trimIndent()
        assertFalse(quickParse(json), "MapParser should not parse a invalid map successfully")
    }

    @Test
    fun `Dont grow on square FIELD Plant (Farmstead)`() {
        val json = """
        {
           "tiles": [
              {
                  "id": 4,
                  "coordinates": { "x": 1, "y": 1 },
                  "category": "FARMSTEAD",
                  "farm": 0,
                  "possiblePlants":  ["POTATO"],
                  "shed": true,
                  "airflow": false
                },
                
            ]
        }
        """.trimIndent()
        assertFalse(quickParse(json), "MapParser should not parse a invalid map successfully")
    }

    @Test
    fun `Dont grow on square PLANTATION Plant (Farmstead)`() {
        val json = """
        {
           "tiles": [
                {
                  "id": 4,
                  "coordinates": { "x": 1, "y": 1 },
                  "category": "FARMSTEAD",
                  "farm": 0,
                   "plants": "APPLE",
                  "shed": true,
                  "airflow": false
                },
                 
            ]
        }
        """.trimIndent()
        assertFalse(quickParse(json), "MapParser should not parse a invalid map successfully")
    }

    @Test
    fun `Dont grow on square PLANTATION Plant (Meadow)`() {
        val json = """
        {
           "tiles": [
               {
                  "id": 13,
                  "coordinates": {
                    "x": 7,
                    "y": 3
                  },
                  "category": "MEADOW",
                   "plants": "APPLE",
                  "airflow": true,
                  "direction": "315"
               },
                 
            ]
        }
        """.trimIndent()
        assertFalse(quickParse(json), "MapParser should not parse a invalid map successfully")
    }

    @Test
    fun `Dont grow on square Field Plant (Meadow)`() {
        val json = """
        {
           "tiles": [
               {
                  "id": 13,
                  "coordinates": {
                    "x": 7,
                    "y": 3
                  },
                  "category": "MEADOW",
                  "possiblePlants":  ["POTATO"],
                  "airflow": true,
                  "direction": "315"
               },
                 
            ]
        }
        """.trimIndent()
        assertFalse(quickParse(json), "MapParser should not parse a invalid map successfully")
    }
}
