package general

import de.unisaarland.cs.se.selab.parser.MapParser
import de.unisaarland.cs.se.selab.parser.SimulationData
import org.junit.jupiter.api.Nested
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
    fun `soil moisture map `() {
        val path = Paths.get("src/systemtest/resources/soilMoistureValidation/soilMoistureMap.json")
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
        val path = Paths.get("src/systemtest/resources/mapValidation/17tiles_checking_wrong_cases.json")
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

        assertFalse(quickParse(json), "MapParser should not parse a empty map successfully")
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

    @Nested
    inner class FarmFocusedTests {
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

        @Test
        fun `Village next to Forest should fail`() {
            val json = """
        {
           "tiles": [
               {
                  "id": 0,
                  "coordinates": {"x": 0, "y": 0},
                  "category": "VILLAGE"
               },
               {
                  "id": 1,
                  "coordinates": {"x": 2, "y": 0},
                  "category": "FOREST",
                  "airflow": false
               }
           ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "MapParser should not allow Village next to Forest")
        }

        @Test
        fun `Village next to Forest should fail odd and even coordinates `() {
            val json = """
        {
           "tiles": [
               {
                  "id": 0,
                  "coordinates": {"x": 0, "y": 0},
                  "category": "VILLAGE"
               },
               {
                  "id": 1,
                  "coordinates": {"x": -1, "y": 1},
                  "category": "FOREST",
                  "airflow": false
               }
           ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "MapParser should not allow Village next to Forest")
        }

        @Test
        fun `Village next to Forest should fail odd and even coordinates2 `() {
            val json = """
        {
           "tiles": [
               {
                  "id": 0,
                  "coordinates": {"x": 0, "y": 0},
                  "category": "FOREST",
                  "airflow": false
               },
               {
                  "id": 1,
                  "coordinates": {"x": -1, "y": 1},
                  "category": "VILLAGE",
                  
               }
           ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "MapParser should not allow Village next to Forest")
        }

        @Test
        fun `WeDontSpeakNegative should accept negative coordinates`() {
            val json = """
        {
          "tiles": [
            {
              "id": 0,
              "coordinates": { "x": -1, "y": -1 },
              "category": "FARMSTEAD",
              "farm": 0,
              "shed": false,
              
              "airflow": false
            }
          ]
        }
            """.trimIndent()
            assertTrue(quickParse(json), "MapParser should accept negative coordinates")
        }

        @Test
        fun `WeDontSpeakNegative should fail on negative tile id`() {
            val json = """
        {
          "tiles": [
            {
              "id": -55,
              "coordinates": { "x": 0, "y": 0 },
              "category": "FIELD",
              "farm": 0,
              "capacity": 5000,
              "possiblePlants": ["WHEAT"],
              "airflow": false
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "MapParser should not allow negative tile id")
        }

        @Test
        fun `WeDontSpeakNegative should fail on negative farm id`() {
            val json = """
        {
          "tiles": [
            {
              "id": 0,
              "coordinates": { "x": 0, "y": 0 },
              "category": "FIELD",
              "farm": 1,
              "capacity": -5000,
              "possiblePlants": ["WHEAT"],
              "airflow": false
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "MapParser should not allow negative farm id")
        }

        @Test
        fun `WeDontSpeakNegative should fail on negative capacity`() {
            val json = """
        {
          "tiles": [
            {
              "id": 0,
              "coordinates": { "x": 0, "y": 0 },
              "category": "PLANTATION",
              "farm": 0,
              "capacity": -100,
              "possiblePlants": ["WHEAT"],
              "airflow": false
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "MapParser should not allow negative capacity")
        }

        @Test
        fun `WeDontSpeakNegative - negative id on FIELD`() {
            val json = """
        {
          "tiles": [
            {
              "id": -1,
              "coordinates": { "x": 0, "y": 0 },
              "category": "FIELD",
              "farm": 0,
              "capacity": 5000,
              "possiblePlants": ["WHEAT"],
              "airflow": false
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "MapParser should not allow negative tile id for FIELD")
        }

        @Test
        fun `WeDontSpeakNegative - negative id on PLANTATION`() {
            val json = """
        {
          "tiles": [
            {
              "id": -2,
              "coordinates": { "x": 2, "y": 0 },
              "category": "PLANTATION",
              "farm": 0,
              "capacity": 6000,
              "plant": "APPLE",
              "airflow": false
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "MapParser should not allow negative tile id for PLANTATION")
        }

        @Test
        fun `WeDontSpeakNegative - negative id on FARMSTEAD`() {
            val json = """
        {
          "tiles": [
            {
              "id": -3,
              "coordinates": { "x": 1, "y": 1 },
              "category": "FARMSTEAD",
              "farm": 0,
              "shed": true,
              "airflow": false
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "MapParser should not allow negative tile id for FARMSTEAD")
        }

        @Test
        fun `WeDontSpeakNegative - negative id on MEADOW`() {
            val json = """
        {
          "tiles": [
            {
              "id": -4,
              "coordinates": { "x": 3, "y": 3 },
              "category": "MEADOW",
              "airflow": false
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "MapParser should not allow negative tile id for MEADOW")
        }

        @Test
        fun `WeDontSpeakNegative - negative id on VILLAGE`() {
            val json = """
        {
          "tiles": [
            {
              "id": -5,
              "coordinates": { "x": 1, "y": 3 },
              "category": "VILLAGE"
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "MapParser should not allow negative tile id for VILLAGE")
        }

        @Test
        fun `WeDontSpeakNegative - negative id on ROAD`() {
            val json = """
        {
          "tiles": [
            {
              "id": -6,
              "coordinates": { "x": 7, "y": 3 },
              "category": "ROAD",
              "airflow": false
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "MapParser should not allow negative tile id for ROAD")
        }

        @Test
        fun `WeDontSpeakNegative - negative id on FOREST`() {
            val json = """
        {
          "tiles": [
            {
              "id": -7,
              "coordinates": { "x": 3, "y": 3 },
              "category": "FOREST",
              "airflow": false
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "MapParser should not allow negative tile id for FOREST")
        }

        @Test
        fun `meadow with capacity should fail`() {
            val json = """{
                "tiles": [
                  { "id": 1, "coordinates": {"x": 3,"y":3}, "category": "MEADOW", "capacity": 1000, "airflow": false }
                ]
               }"""
            assertFalse(quickParse(json))
        }

        @Test
        fun `airflow false but direction exists should fail`() {
            val json = """{
                "tiles": [
                  { "id": 1, "coordinates": {"x": 0,"y":0}, "category": "FIELD", "farm": 0,
                    "capacity": 1000, "possiblePlants":["WHEAT"], "airflow": false, "direction": "90" }
                ]
            }"""
            assertFalse(quickParse(json))
        }

        @Test
        fun `meadow with shed should fail`() {
            val json = """{
                "tiles": [
                  { "id": 1, "coordinates": {"x": 3,"y":3}, 
                  "category": "MEADOW", "shed": true, "airflow": false }
                ]
            }"""
            assertFalse(quickParse(json))
        }

        @Test
        fun `plantation with invalid plant type`() {
            val json = """{
            "tiles": [
              { "id": 1, "coordinates": {"x": 0,"y":0}, "category": "PLANTATION", "farm": 0,
                "capacity": 1000, "plant": "POTATO", "airflow": false }
                ]
            }"""
            assertFalse(quickParse(json))
        }

        @Test
        fun `field with zero capacity should fail`() {
            val json = """{
        "tiles": [
          { "id": 0, "coordinates": {"x":0,"y":0}, "category":"FIELD",
            "farm":0, "capacity":0, "possiblePlants":["WHEAT"], "airflow":false }
        ]
    }"""
            assertFalse(quickParse(json))
        }

        @Test
        fun `plantation missing plant property should fail`() {
            val json = """{
            "tiles": [
              { "id": 1, "coordinates": {"x":0,"y":0}, "category":"PLANTATION",
                "farm":0, "capacity":5000, "airflow":false }
                    ]
        }"""
            assertFalse(quickParse(json))
        }

        @Test
        fun `even odd coordinates should fail`() {
            val json = """{
                "tiles": [
                  { "id": 2, "coordinates": {"x":2,"y":1}, "category":"FIELD",
                    "farm":0, "capacity":5000, "possiblePlants":["WHEAT"], "airflow":false }
                ]
            }"""
            assertFalse(quickParse(json))
        }

        @Test
        fun `field with zero capacity should fail `() {
            val json = """{
                "tiles": [
                  { "id": 0, "coordinates": {"x":0,"y":0}, "category":"FIELD",
                    "farm":0, "capacity":0, "possiblePlants":["WHEAT"], "airflow":false }
                ]
            }"""
            assertFalse(quickParse(json))
        }

        @Test
        fun `airflow true but direction not valid for tile parity`() {
            val json = """{
              "tiles": [
                { "id": 0, "coordinates":{"x":1,"y":1}, "category":"FARMSTEAD",
                  "farm":0, "shed":true,
                  "airflow": true, "direction": "0" }
              ]
            }"""
            assertFalse(quickParse(json), "Should fail because FARMSTEAD (odd,odd) allows only diagonal directions")
        }

        @Test
        fun `airflow true but direction is invalid degree`() {
            val json = """{
              "tiles": [
                { "id": 0, "coordinates":{"x":0,"y":0}, "category":"FIELD",
                  "farm":0, "capacity":1000, "possiblePlants":["WHEAT"],
                  "airflow": true, "direction": "999" }
              ]
            }"""
            assertFalse(quickParse(json), "Should fail because 999 is not a valid direction")
        }

        @Test
        fun `field missing farm id should fail`() {
            val json = """{
              "tiles": [
                { "id": 0, "coordinates":{"x":0,"y":0}, 
                  "category":"FIELD", "capacity":5000,
                  "possiblePlants":["WHEAT"], "airflow":false }
              ]
            }"""
            assertFalse(quickParse(json), "FIELD must always belong to a farm")
        }

        @Test
        fun `village with airflow property should fail`() {
            val json = """{
              "tiles": [
                { "id": 0, "coordinates":{"x":1,"y":1}, "category":"VILLAGE", "airflow": true, "direction":"90" }
              ]
            }"""
            assertFalse(quickParse(json), "Village must not have airflow")
        }

        @Nested
        inner class Inside {
            @Test
            fun `field with invalid possible plant should fail`() {
                val json = """{
                  "tiles": [
                    { "id": 1, "coordinates":{"x":0,"y":0}, 
                      "category":"FIELD", 
                      "farm":0, 
                      "capacity":5000, 
                      "possiblePlants":["APPLE"], 
                      "airflow":false }
                  ]
                }"""
                assertFalse(quickParse(json), "FIELD should not accept invalid possiblePlants")
            }

            @Test
            fun `farmstead missing shed property should fail`() {
                val json = """{
                  "tiles": [
                    { "id": 2, "coordinates":{"x":1,"y":1}, 
                      "category":"FARMSTEAD", 
                      "farm":0, 
                      "airflow":false }
                  ]
                }"""
                assertFalse(quickParse(json), "FARMSTEAD must explicitly define shed property")
            }

            @Test
            fun `farmstead without farm should fail`() {
                val json = """{
                  "tiles": [
                    { "id": 1, "coordinates": {"x":1,"y":1},
                      "category": "FARMSTEAD",
                      "shed": true,
                      "airflow": false
                    }
                  ]
                }"""
                assertFalse(quickParse(json), "FARMSTEAD without farm must be invalid")
            }

            @Test
            fun `field without farm should fail`() {
                val json = """{
                  "tiles": [
                    { "id": 2, "coordinates": {"x":0,"y":0},
                      "category": "FIELD",
                      "capacity": 5000,
                      "possiblePlants": ["WHEAT"],
                      "airflow": false
                    }
                  ]
                }"""
                assertFalse(quickParse(json), "FIELD without farm must be invalid")
            }

            @Test
            fun `plantation without farm should fail`() {
                val json = """{
                  "tiles": [
                    { "id": 3, "coordinates": {"x":0,"y":0},
                      "category": "PLANTATION",
                      "capacity": 5000,
                      "plant": "APPLE",
                      "airflow": false
                    }
                  ]
                }"""
                assertFalse(quickParse(json), "PLANTATION without farm must be invalid")
            }

            @Test
            fun `plantation without airflow `() {
                val json = """{
                  "tiles": [
                    { "id": 3, "coordinates": {"x":0,"y":0},
                      "category": "PLANTATION",
                      "capacity": 5000,
                      "farm":0,
                      "plant": "APPLE",
                      
                    }
                  ]
                }"""
                assertFalse(quickParse(json), "PLANTATION without farm must be invalid")
            }

            @Test
            fun `farmstead without airflow should fail`() {
                val json = """{
                  "tiles": [
                    { "id": 1, "coordinates": {"x":1,"y":1},
                      "category": "FARMSTEAD",
                      "farm":0,
                      "shed": true,
                      
                    }
                  ]
                }"""
                assertFalse(quickParse(json), "FARMSTEAD without farm must be invalid")
            }
        }
    }
}
