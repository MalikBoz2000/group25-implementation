package general

import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.Shape
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.parser.FarmParser
import de.unisaarland.cs.se.selab.parser.SimulationData
import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.Tile
import org.junit.jupiter.api.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FarmParserTest {

    private val validFarmJson = """
    {
        "farms": [
            {
                "id": 1,
                "name": "FarmOne",
                "farmsteads": [2],
                "fields": [1],
                "plantations": [],
                "machines": [
                    {
                        "id": 1,
                        "name": "TractorA",
                        "actions": ["SOWING"],
                        "plants": ["WHEAT"],
                        "duration": 5,
                        "location": 2
                    }
                ],
                "sowingPlans": []
            }
        ]
    }
    """.trimIndent()

    private val invalidFarmJson = """
    {
        "farms": [
            {
                "id": -1,
                "name": "FarmTwo",
                "farmsteads": [],
                "fields": [],
                "plantations": [],
                "machines": [],
                "sowingPlans": []
            }
        ]
    }
    """.trimIndent()

    @Test
    fun `parses valid farm correctly`() {
        // --- Test Setup ---
        val simulationData = SimulationData()

        // Create a mock FIELD tile with all required properties.
        val mockFieldTile = Tile(
            id = 1,
            coordinates = Coordinates(0, 2),
            category = TileCategory.FIELD,
            soilMoisture = 1000,
            maxSoilMoisture = 1500,
            sunlight = 0,
            farmId = 1, // Must match the farm being parsed
            missedActions = mutableListOf(),
            incidentsApplied = mutableListOf(),
            airflowDirection = null,
            plant = null, // No plant initially
            possiblePlants = setOf(PlantType.WHEAT, PlantType.PUMPKIN),
            shed = false,
            shape = Shape.OCTAGONAL
        )

        // Create a mock FARMSTEAD tile with a shed.
        val mockFarmsteadTile = Tile(
            id = 2,
            coordinates = Coordinates(1, 1),
            category = TileCategory.FARMSTEAD,
            soilMoisture = 0, // Farmsteads don't have moisture
            maxSoilMoisture = 0,
            sunlight = 0,
            farmId = 1, // Must match the farm being parsed
            missedActions = mutableListOf(),
            incidentsApplied = mutableListOf(),
            airflowDirection = null,
            plant = null,
            possiblePlants = emptySet(), // No plants on a farmstead
            shed = true, // The machine is located here, so a shed must be present
            shape = Shape.SQUARE
        )

        // Pre-populate SimulationData with the tiles the parser will look for.
        simulationData.tilesById[1] = mockFieldTile
        simulationData.tilesById[2] = mockFarmsteadTile

        // --- Execution ---
        val parser = FarmParser(simulationData)
        val result = parser.parse(validFarmJson)

        // --- Assertion ---
        assertTrue(result, "FarmParser should parse a valid farm successfully with prerequisite data")
    }

    @Test
    fun `fails to parse invalid farm`() {
        val simulationData = SimulationData()
        val parser = FarmParser(simulationData)
        val result = parser.parse(invalidFarmJson)
        assertFalse(result, "FarmParser should fail on invalid farm input (e.g., negative ID)")
    }
}
