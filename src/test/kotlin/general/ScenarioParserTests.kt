package general

import de.unisaarland.cs.se.selab.enums.ActionType
import de.unisaarland.cs.se.selab.enums.Shape
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.environment.incident.Incident
import de.unisaarland.cs.se.selab.parser.ScenarioParser
import de.unisaarland.cs.se.selab.parser.SimulationData
import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.Tile
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ScenarioParserTests {
    val data = SimulationData()
    val fieldTile = Tile(
        id = 1,
        coordinates = Coordinates(2, 2),
        category = TileCategory.FIELD,
        missedActions = mutableListOf<ActionType>(),
        incidentsApplied = mutableListOf<Incident>(),
        shape = Shape.OCTAGONAL,
    )
    val plantationTile = Tile(
        id = 2,
        coordinates = Coordinates(4, 2),
        category = TileCategory.PLANTATION,
        missedActions = mutableListOf<ActionType>(),
        incidentsApplied = mutableListOf<Incident>(),
        shape = Shape.OCTAGONAL,
    )
    val villageTile = Tile(
        id = 3,
        coordinates = Coordinates(-1, -1),
        category = TileCategory.VILLAGE,
        shape = Shape.SQUARE,
    )

    @Test
    fun `parse single cloud on valid tile`() {
        // set up
        data.tilesById[fieldTile.id] = fieldTile
        val parser = ScenarioParser(data)
        // json
        val json = """
            {
              "clouds": [
                { "id": 0, "location": 1, "duration": 5, "amount": 1000 }
              ],
              "incidents": []
            }
        """.trimIndent()

        val parsed = parser.parse(json)

        // Asserts
        assertTrue(parsed, "Parsing valid clouds + empty incidents should succeed")
        assertTrue(data.cloudsById.containsKey(0), "Cloud with id 0 should be present in SimulationData")
        val created = data.cloudsById[0]
        assertEquals(fieldTile, created?.location, "Cloud location should reference the tile we provided")
    }

    @Test
    fun `parse cloud on village tile`() {
        data.tilesById[villageTile.id] = villageTile
        val parser = ScenarioParser(data)
        val json = """
            {
              "clouds": [
                { "id": 0, "location": ${villageTile.id}, "duration": 5, "amount": 1000 }
              ],
              "incidents": []
            }
        """.trimIndent()
        val parsed = parser.parse(json)
        assertTrue(parsed, "Parsing cloud on village tile should pass according to forum")
    }

    @Test
    fun `parse two clouds on different tile`() {
        // set up
        data.tilesById[fieldTile.id] = fieldTile
        data.tilesById[plantationTile.id] = plantationTile

        val parser = ScenarioParser(data)

        val json = """
            {
              "clouds": [
                { "id": 0, "location": ${fieldTile.id}, "duration": 5, "amount": 1000 },
                { "id": 1, "location": ${plantationTile.id}, "duration": 3, "amount": 500 }
              ],
              "incidents": []
            }
        """.trimIndent()

        // Act
        val parsed = parser.parse(json)

        // Assert: parser should detect "2 clouds on one tile" and return true
        assertTrue(parsed, "Parsing should pass when two clouds share the same location")
    }

    @Test
    fun `parse two clouds on same tile`() {
        data.tilesById[fieldTile.id] = fieldTile

        data.tilesById[fieldTile.id] = fieldTile

        val parser = ScenarioParser(data)

        val json = """
            {
              "clouds": [
                { "id": 0, "location": 1, "duration": 5, "amount": 1000 },
                { "id": 1, "location": 1, "duration": 3, "amount": 500 }
              ],
              "incidents": []
            }
        """.trimIndent()

        // Act
        val parsed = parser.parse(json)

        // Assert: parser should detect "2 clouds on one tile" and return false
        assertFalse(parsed, "Parsing should fail when two clouds share the same location")
    }

    @Test
    fun `parse two clouds with same id`() {
        data.tilesById[fieldTile.id] = fieldTile
        data.tilesById[plantationTile.id] = plantationTile

        val parser = ScenarioParser(data)

        val json = """
            {
              "clouds": [
                { "id": 3, "location": ${fieldTile.id}, "duration": 5, "amount": 1000 },
                { "id": 3, "location": ${plantationTile.id}, "duration": 3, "amount": 500 }
              ],
              "incidents": []
            }
        """.trimIndent()

        // Act
        val parsed = parser.parse(json)

        // Assert: parser should detect "2 clouds with same id" and return false
        assertFalse(parsed, "Parsing should fail when two clouds have non-unique ids")
    }

    @Test
    fun `parse cloud on non-existing tile`() {
        data.tilesById[fieldTile.id] = fieldTile
        val parser = ScenarioParser(data)
        val json = """
            {
              "clouds": [
                { "id": 0, "location": 999, "duration": 5, "amount": 1000 }
              ],
              "incidents": []
            }
        """.trimIndent()
        val parsed = parser.parse(json)
        assertFalse(parsed, "Parsing cloud on non-existing tile should fail")
    }

    @Test
    fun `parse cloud with invalid duration`() {
        data.tilesById[fieldTile.id] = fieldTile
        val parser = ScenarioParser(data)
        val json = """
            {
              "clouds": [
                { "id": 0, "location": ${fieldTile.id}, "duration": -5, "amount": 1000 }
              ],
              "incidents": []
            }
        """.trimIndent()
        val parsed = parser.parse(json)
        assertFalse(parsed, "Parsing cloud with invalid duration should fail")
    }

    @Test
    fun `parse cloud with invalid amount`() {
        data.tilesById[fieldTile.id] = fieldTile
        val parser = ScenarioParser(data)
        val json = """
            {
              "clouds": [
                { "id": 0, "location": ${fieldTile.id}, "duration": -1, "amount": 0 }
              ],
              "incidents": []
            }
        """.trimIndent()
        val parsed = parser.parse(json)
        assertFalse(parsed, "Parsing cloud with invalid amount should fail")
    }

    // Incidents
//    private fun quickParse2(json: String, map: String = "testConfig/map_medium"): Boolean {
//        val path = Paths.get("src/systemtest/resources/$map.json") ?: return false
//
//        val mapJson = Files.readString(path)
//
//        val data = SimulationData()
//
//        val mapParser = MapParser(data)
//        assertTrue(mapParser.parse(mapJson))
//
//        val parser = ScenarioParser(data)
//        return parser.parse(json)
//    }

    @Test
    fun `parse duplicate id`() {
        data.tilesById[fieldTile.id] = fieldTile
        data.tilesById[plantationTile.id] = plantationTile

        val parser = ScenarioParser(data)
        val json = """
            {
              "clouds": [],
              "incidents": [
              {"id": 1, "type": "DROUGHT", "tick": 3, "location": 1, "radius": 1},
              {"id": 1, "type": "DROUGHT", "tick": 3, "location": 2, "radius": 1}
              ]
            }
        """.trimIndent()
        val parsed = parser.parse(json)
        assertFalse(parsed, "The parser should return false for a same id.")
    }

    // Drought
    @Test
    fun `parse Valid Drought`() {
        data.tilesById[fieldTile.id] = fieldTile
        val parser = ScenarioParser(data)
        val json = """
            {
    "clouds": [],
    "incidents": [
        {"id": 1, "type": "DROUGHT", "tick": 3, "location": 1, "radius": 1}
    ]
}
        """.trimIndent()
        val parsed = parser.parse(json)
        assertTrue(parsed, "The parser should return true for a valid drought scenario.")
    }

//    @Test
//    fun `tester for Alfonso's thingy`() {
//        data.tilesById[fieldTile.id] = fieldTile
//        val parser = ScenarioParser(data)
//        val json = """
//            {
//    "clouds": [],
//    "incidents": [
//        {
//            "id": 1,
//            "type": "DROUGHT",
//            "tick": 3,
//            "location": 1,
//            "radius": 1
//        },
//        {
//            "id": 2,
//            "type": "CITY_EXPANSION",
//            "tick": 2,
//            "location": 1
//        }
//    ]
// }
//        """.trimIndent()
//        val parsed = parser.parse(json)
//        assertTrue(parsed, "The parser should return true for a valid drought scenario.")
//    }

    @Test
    fun `parse same incident on same tile`() {
        data.tilesById[fieldTile.id] = fieldTile
        data.tilesById[plantationTile.id] = plantationTile

        val parser = ScenarioParser(data)
        val json = """
            {
              "clouds": [],
              "incidents": [
              {"id": 1, "type": "DROUGHT", "tick": 3, "location": ${fieldTile.id}, "radius": 1},
              {"id": 1, "type": "DROUGHT", "tick": 3, "location": ${plantationTile.id}, "radius": 1}
              ]
            }
        """.trimIndent()
        val parsed = parser.parse(json)
        assertFalse(parsed, "The parser should return false for a same id.")
    }

    @Test
    fun `Parse negative argument Drought`() {
        data.tilesById[fieldTile.id] = fieldTile
        val parser = ScenarioParser(data)
        val json = """
            {
              "clouds": [],
              "incidents": [
              {"id": 1, "type": "DROUGHT", "tick": 3, "location": ${fieldTile.id}, "radius": -1}
              ]
            }
        """.trimIndent()
        val parsed = parser.parse(json)
        assertFalse(parsed, "The parser should return false for a invalid argument.")
    }

    @Test
    fun testParseInvalidScenario() {
        data.tilesById[fieldTile.id] = fieldTile
        val parser = ScenarioParser(data)
        val json = """
            {
              "clouds": [],
              "incidents": [
              {"id": 1, "type": "URBAN_EXPANSION", "tick": 3, "location": ${fieldTile.id}, "radius": 1}
              ]
            }
        """.trimIndent()
        val parsed = parser.parse(json)
        assertFalse(parsed, "The parser should return false for an invalid scenario.")
    }
/*
    @Test
    fun testCloudValidationFailure() {
        val cloudJson = """
            {
                "clouds": [{"id": 1, "location": 2, "duration": 5, "amount": 10},
                {"id": 1, "location": 3, "duration": 2, "amount": 15}],
                "incidents": []
            }
        """.trimIndent()
        val parser = ScenarioParser(data)
        assertThrows(
            ParserException::class.java,
            { parser.parse(cloudJson) },
            "Should throw an exception for duplicate cloud IDs."
        )
    }

    @Test
    fun testIncidentValidationFailure() {
        val json = TestingUtils.scenarioJson(
            incidents = listOf(
                IncidentModel(
                    id = 1,
                    type = IncidentType.DROUGHT,
                    tick = 3,
                    location = 999,
                    radius = 1
                )
            )
        )
        val incidentJson = """
            {
                "clouds": [],
                "incidents": [{"id": 1, "type": "DROUGHT", "tick": 3, "location": 999, "radius": 1}]
            }
        """.trimIndent()
        val parser = ScenarioParser(data)
        assertThrows(
            ParserException::class.java,
            { parser.parse(incidentJson) },
            "Should throw an exception for an incident with an invalid location."
        )
    }
    @Test
    fun `parsing test`() {
        val json = """
            {
              "clouds": [],
              "incidents": [
              {"id": 1, "type": "DROUGHT", "tick": 3, "location": 1, "radius": 1}
              ]
            }
        """
        assertTrue(quickParse2(json), "ScenarioParser should  parse clouds with non-unique ids")
    }

 */
}
