package general

import de.unisaarland.cs.se.selab.parser.FarmParser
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
    fun `empty possible plant`() {
        val simulationData = SimulationData()
        val parser = FarmParser(simulationData)
        val result = parser.parse(validFarmJson)
        assertTrue(result, "FarmParser should parse a valid map successfully")
    }
}
