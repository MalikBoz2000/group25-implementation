package general

import de.unisaarland.cs.se.selab.parser.FarmParser
import de.unisaarland.cs.se.selab.parser.MapParser
import de.unisaarland.cs.se.selab.parser.SimulationData
import org.junit.jupiter.api.Test
import kotlin.test.assertTrue

class FarmParserTest {
    private val validFarmJson = """
        {
          "farms": [
            {
              "id": 0,
              "name": "Very Cool Farm",
              "farmsteads": [0],
              "fields": [2],
              "plantations": [1],
              "machines": [
                {
                  "id": 0,
                  "name": "Tractor",
                  "actions": ["SOWING", "IRRIGATING"],
                  "plants": ["PUMPKIN", "WHEAT"],
                  "duration": 4,
                  "location": 0
                }
              ],
              "sowingPlans": [
              ]
            }
          ]
        }
    """.trimIndent()

    @Test
    fun `valid farm test`() {
        val simulationData = SimulationData()

        // Parse the map first so tiles exist
        val mapJson = """{
      "tiles": [
        { "id": 0, "coordinates": {"x": 1, "y": 1}, "category": "FARMSTEAD", "farm": 0, "shed": true, "airflow": false },
        { "id": 1, "coordinates": {"x": 2, "y": 0}, "category": "PLANTATION", "farm": 0, "capacity": 9000, "plant": "APPLE", "airflow": false },
        { "id": 2, "coordinates": {"x": 0, "y": 0}, "category": "FIELD", "farm": 0, "capacity": 10000, "possiblePlants": ["WHEAT"], "airflow": false }
      ]
    }"""

        val mapParser = MapParser(simulationData)
        assertTrue(mapParser.parse(mapJson))

        // Now parse farms
        val farmParser = FarmParser(simulationData)
        val result = farmParser.parse(validFarmJson)

        assertTrue(result, "FarmParser should parse a valid farm successfully")
    }

//    private val validFarmJson2 = """
//        {
//          "farms": [
//            {
//              "id": 0,
//              "name": "Very Cool Farm",
//              "farmsteads": [0],
//              "fields": [2],
//              "plantations": [],
//              "machines": [
//                {
//                  "id": 0,
//                  "name": "Tractor",
//                  "actions": ["SOWING", "IRRIGATING"],
//                  "plants": ["PUMPKIN", "WHEAT"],
//                  "duration": 4,
//                  "location": 0
//                }
//              ],
//              "sowingPlans": []
//            },
//            {
//              "id": 1,
//              "name": "Cool Farm",
//              "farmsteads": [3],
//              "fields": [],
//              "plantations": [1],
//              "machines": [
//                {
//                  "id": 1,
//                  "name": "Actor",
//                  "actions": ["SOWING", "IRRIGATING"],
//                  "plants": ["PUMPKIN", "WHEAT"],
//                  "duration": 4,
//                  "location": 3
//                }
//              ],
//              "sowingPlans": []
//            }
//          ]
//        }
//    """.trimIndent()
//
//    @Test
//    fun `valid farm2 test`() {
//        val simulationData = SimulationData()
//
//        // Parse the map first so tiles exist
//        val mapJson = """{
//              "tiles": [
//                {
//                  "id": 0,
//                  "coordinates": { "x": 1, "y": 1 },
//                  "category": "FARMSTEAD",
//                  "farm": 0,
//                  "shed": true,
//                  "airflow": false
//                },
//                {
//                  "id": 1,
//                  "coordinates": { "x": 2, "y": 0 },
//                  "category": "PLANTATION",
//                  "farm": 1,
//                  "capacity": 9000,
//                  "plant": "APPLE",
//                  "airflow": false
//                },
//                {
//                  "id": 2,
//                  "coordinates": { "x": 0, "y": 0 },
//                  "category": "FIELD",
//                  "farm": 0,
//                  "capacity": 10000,
//                  "possiblePlants": ["WHEAT","PUMPKIN"],
//                  "airflow": false
//                },
//                {
//                  "id": 3,
//                  "coordinates": { "x": 3, "y": 1 },
//                  "category": "FARMSTEAD",
//                  "farm": 1,
//                  "shed": true,
//                  "airflow": false
//                }
//              ]
//            }"""
//
//        val mapParser = MapParser(simulationData)
//        assertTrue(mapParser.parse(mapJson))
//
//        // Now parse farms
//        val farmParser = FarmParser(simulationData)
//        val result = farmParser.parse(validFarmJson2)
//
//        assertTrue(result, "FarmParser should parse a valid farm successfully")
//    }
}
