package general

import de.unisaarland.cs.se.selab.parser.FarmParser
import de.unisaarland.cs.se.selab.parser.MapParser
import de.unisaarland.cs.se.selab.parser.SimulationData
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.nio.file.Files
import java.nio.file.Paths
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Tests for the FarmParser class.
 *
 * These tests validate the parsing of farm configurations from JSON strings.
 * Each test checks for specific scenarios, including valid and invalid configurations.
 */
class FarmParserTests {
    private fun quickParse(json: String, map: String = "map_medium"): Boolean {
        val path = Paths.get("src/systemtest/resources/testConfig/$map.json") ?: return false

        val mapJson = Files.readString(path)

        val simulationData = SimulationData()

        val mapParser = MapParser(simulationData)
        assertTrue(mapParser.parse(mapJson))

        val parser = FarmParser(simulationData)
        return parser.parse(json)
    }

    @Nested
    inner class FarmFocusedTests {
        @Test
        fun `valid single farm`() {
            val json = """
            {
              "farms": [
                {
                  "id": 0,
                  "name": "Very Cool Farm",
                  "farmsteads": [6],
                  "fields": [2],
                  "plantations": [5],
                  "machines": [
                    {
                      "id": 0,
                      "name": "Tractor",
                      "actions": ["SOWING", "IRRIGATING"],
                      "plants": ["PUMPKIN", "WHEAT"],
                      "duration": 4,
                      "location": 6
                    }
                  ],
                  "sowingPlans": []
                }
              ]
            }
            """.trimIndent()
            assertTrue(quickParse(json), "FarmParser should parse a single valid farm successfully")
        }

        @Test
        fun `empty farm array`() {
            val json = """
            { "farms": [] }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse with empty farms array")
        }

        @Test
        fun `missing farms array`() {
            val json = "{}"
            assertFalse(quickParse(json), "FarmParser should not parse without farms array")
        }

        @Test
        fun `multiple farms in array`() {
            val json = """
            {
              "farms": [
                {
                  "id": 0,
                  "name": "Very Cool Farm",
                  "farmsteads": [6],
                  "fields": [2],
                  "plantations": [5],
                  "machines": [
                    {
                      "id": 0,
                      "name": "Tractor",
                      "actions": ["SOWING", "IRRIGATING"],
                      "plants": ["PUMPKIN", "WHEAT"],
                      "duration": 4,
                      "location": 6
                    }
                  ],
                  "sowingPlans": []
                },
                {
                  "id": 1,
                  "name": "Even Cooler Farm",
                  "farmsteads": [37],
                  "fields": [26],
                  "plantations": [18],
                  "machines": [
                    {
                      "id": 10,
                      "name": "Tractor Pro",
                      "actions": ["SOWING", "IRRIGATING"],
                      "plants": ["PUMPKIN", "WHEAT"],
                      "duration": 3,
                      "location": 37
                    }
                  ],
                  "sowingPlans": []
                }
              ]
            }
            """.trimIndent()
            assertTrue(quickParse(json), "FarmParser should parse multiple farms successfully")
        }

        @Test
        fun `missing name single farm`() {
            val json = """
            {
              "farms": [
                {
                  "id": 0,
                  "farmsteads": [6],
                  "fields": [2],
                  "plantations": [5],
                  "machines": [
                    {
                      "id": 0,
                      "name": "Tractor",
                      "actions": ["SOWING", "IRRIGATING"],
                      "plants": ["PUMPKIN", "WHEAT"],
                      "duration": 4,
                      "location": 6
                    }
                  ],
                  "sowingPlans": []
                }
              ]
            }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse a farm without name")
        }

        @Test
        fun `incorrect data type farm id`() {
            val json = """
            {
              "farms": [
                {
                  "id": "one",
                  "farmsteads": [6],
                  "fields": [2],
                  "plantations": [5],
                  "machines": [
                    {
                      "id": 0,
                      "name": "Tractor",
                      "actions": ["SOWING", "IRRIGATING"],
                      "plants": ["PUMPKIN", "WHEAT"],
                      "duration": 4,
                      "location": 6
                    }
                  ],
                  "sowingPlans": []
                }
              ]
            }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse a farm with an incorrect data type")
        }

        @Test
        fun `negative farm id`() {
            val json = """
            {
              "farms": [
                {
                  "id": -69,
                  "name": "Very Cool Farm",
                  "farmsteads": [6],
                  "fields": [2],
                  "plantations": [5],
                  "machines": [
                    {
                      "id": 0,
                      "name": "Tractor",
                      "actions": ["SOWING", "IRRIGATING"],
                      "plants": ["PUMPKIN", "WHEAT"],
                      "duration": 4,
                      "location": 6
                    }
                  ],
                  "sowingPlans": []
                }
              ]
            }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse a farm with a negative id")
        }

        @Test
        fun `negative tile ids`() {
            val json = """
            {
              "farms": [
                {
                  "id": 0,
                  "name": "Very Cool Farm",
                  "farmsteads": [6],
                  "fields": [-2],
                  "plantations": [5],
                  "machines": [
                    {
                      "id": 0,
                      "name": "Tractor",
                      "actions": ["SOWING", "IRRIGATING"],
                      "plants": ["PUMPKIN", "WHEAT"],
                      "duration": 4,
                      "location": 6
                    }
                  ],
                  "sowingPlans": []
                }
              ]
            }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse a farm with negative tile ids")
        }

        @Test
        fun `non-existent tile ids`() {
            val json = """
            {
              "farms": [
                {
                  "id": 0,
                  "name": "Very Cool Farm",
                  "farmsteads": [6],
                  "fields": [29424],
                  "plantations": [5],
                  "machines": [
                    {
                      "id": 0,
                      "name": "Tractor",
                      "actions": ["SOWING", "IRRIGATING"],
                      "plants": ["PUMPKIN", "WHEAT"],
                      "duration": 4,
                      "location": 6
                    }
                  ],
                  "sowingPlans": []
                }
              ]
            }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse a farm with non-existent tile ids")
        }

        @Test
        fun `no farmstead`() {
            val json = """
            {
              "farms": [
                {
                  "id": 0,
                  "name": "Very Cool Farm",
                  "farmsteads": [],
                  "fields": [2],
                  "plantations": [5],
                  "machines": [
                    {
                      "id": 0,
                      "name": "Tractor",
                      "actions": ["SOWING", "IRRIGATING"],
                      "plants": ["PUMPKIN", "WHEAT"],
                      "duration": 4,
                      "location": 6
                    }
                  ],
                  "sowingPlans": []
                }
              ]
            }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse a farm without a farmstead")
        }

        @Test
        fun `no fields or plantations`() {
            val json = """
            {
              "farms": [
                {
                  "id": 0,
                  "name": "Very Cool Farm",
                  "farmsteads": [6],
                  "fields": [],
                  "plantations": [],
                  "machines": [
                    {
                      "id": 0,
                      "name": "Tractor",
                      "actions": ["SOWING", "IRRIGATING"],
                      "plants": ["PUMPKIN", "WHEAT"],
                      "duration": 4,
                      "location": 6
                    }
                  ],
                  "sowingPlans": []
                }
              ]
            }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse a farm without atleast one field or plantation")
        }

        @Test
        fun `only a field present`() {
            val json = """
            {
              "farms": [
                {
                  "id": 0,
                  "name": "Very Cool Farm",
                  "farmsteads": [6],
                  "fields": [2],
                  "plantations": [],
                  "machines": [
                    {
                      "id": 0,
                      "name": "Tractor",
                      "actions": ["SOWING", "IRRIGATING"],
                      "plants": ["PUMPKIN", "WHEAT"],
                      "duration": 4,
                      "location": 6
                    }
                  ],
                  "sowingPlans": []
                }
              ]
            }
            """.trimIndent()
            assertTrue(quickParse(json), "FarmParser should parse a farm with only a field present")
        }

        @Test
        fun `only a plantation present`() {
            val json = """
            {
              "farms": [
                {
                  "id": 0,
                  "name": "Very Cool Farm",
                  "farmsteads": [6],
                  "fields": [],
                  "plantations": [5],
                  "machines": [
                    {
                      "id": 0,
                      "name": "Tractor",
                      "actions": ["SOWING", "IRRIGATING"],
                      "plants": ["PUMPKIN", "WHEAT"],
                      "duration": 4,
                      "location": 6
                    }
                  ],
                  "sowingPlans": []
                }
              ]
            }
            """.trimIndent()
            assertTrue(quickParse(json), "FarmParser should parse a farm with only a plantation present")
        }

        @Test
        fun `no duplicated farm ids`() {
            val json = """
            {
              "farms": [
                {
                  "id": 0,
                  "name": "Very Cool Farm",
                  "farmsteads": [6],
                  "fields": [],
                  "plantations": [5],
                  "machines": [
                    {
                      "id": 0,
                      "name": "Tractor",
                      "actions": ["SOWING", "IRRIGATING"],
                      "plants": ["PUMPKIN", "WHEAT"],
                      "duration": 4,
                      "location": 6
                    }
                  ],
                  "sowingPlans": []
                },
                {
                  "id": 0,
                  "name": "Very Cool Farm",
                  "farmsteads": [6],
                  "fields": [],
                  "plantations": [5],
                  "machines": [
                    {
                      "id": 0,
                      "name": "Tractor",
                      "actions": ["SOWING", "IRRIGATING"],
                      "plants": ["PUMPKIN", "WHEAT"],
                      "duration": 4,
                      "location": 6
                    }
                  ],
                  "sowingPlans": []
                }
              ]
            }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse farms with duplicated ids")
        }

        @Test
        fun `no duplicated farm names`() {
            val json = """
        {
          "farms": [
            {
              "id": 0,
              "name": "Very Cool Farm",
              "farmsteads": [6],
              "fields": [2],
              "plantations": [5],
              "machines": [
                {
                  "id": 0,
                  "name": "Tractor",
                  "actions": ["SOWING", "IRRIGATING"],
                  "plants": ["PUMPKIN", "WHEAT"],
                  "duration": 4,
                  "location": 6
                }
              ],
              "sowingPlans": []
            },
            {
              "id": 1,
              "name": "Very Cool Farm",
              "farmsteads": [37],
              "fields": [26],
              "plantations": [18],
              "machines": [
                {
                  "id": 10,
                  "name": "Tractor Pro",
                  "actions": ["SOWING", "IRRIGATING"],
                  "plants": ["PUMPKIN", "WHEAT"],
                  "duration": 3,
                  "location": 37
                }
              ],
              "sowingPlans": []
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse farms with duplicated names")
        }

        @Test
        fun `empty farm name`() {
            val json = """
            {
              "farms": [
                {
                  "id": 0,
                  "name": "",
                  "farmsteads": [6],
                  "fields": [],
                  "plantations": [5],
                  "machines": [
                    {
                      "id": 0,
                      "name": "Tractor",
                      "actions": ["SOWING", "IRRIGATING"],
                      "plants": ["PUMPKIN", "WHEAT"],
                      "duration": 4,
                      "location": 6
                    }
                  ],
                  "sowingPlans": []
                }
              ]
            }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse a farm with an empty name")
        }

        @Test
        fun `null farm name`() {
            val json = """
            {
              "farms": [
                {
                  "id": 0,
                  "name": null,
                  "farmsteads": [6],
                  "fields": [],
                  "plantations": [5],
                  "machines": [
                    {
                      "id": 0,
                      "name": "Tractor",
                      "actions": ["SOWING", "IRRIGATING"],
                      "plants": ["PUMPKIN", "WHEAT"],
                      "duration": 4,
                      "location": 6
                    }
                  ],
                  "sowingPlans": []
                }
              ]
            }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse a farm with an empty name")
        }

        @Test
        fun `no ownership in a tile`() {
            val json = """
        {
          "farms": [
            {
              "id": 0,
              "name": "Very Cool Farm",
              "farmsteads": [37],
              "fields": [2],
              "plantations": [5],
              "machines": [
                {
                  "id": 0,
                  "name": "Tractor",
                  "actions": ["SOWING", "IRRIGATING"],
                  "plants": ["PUMPKIN", "WHEAT"],
                  "duration": 4,
                  "location": 37
                }
              ],
              "sowingPlans": []
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse a farm with a tile that it does not own")
        }
    }

    @Nested
    inner class MachineFocusedTests {
        @Test
        fun `no machines`() {
            val json = """
            {
              "farms": [
                {
                  "id": 0,
                  "farmsteads": [6],
                  "fields": [2],
                  "plantations": [5],
                  "machines": [],
                  "sowingPlans": []
                }
              ]
            }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse a farm without machines")
        }

        @Test
        fun `multiple machines`() {
            val json = """
            {
              "farms": [
                {
                  "id": 0,
                  "farmsteads": [6],
                  "fields": [2],
                  "plantations": [5],
                  "machines": [
                    {
                      "id": 0,
                      "name": "Tractor",
                      "actions": ["SOWING", "IRRIGATING"],
                      "plants": ["PUMPKIN", "WHEAT"],
                      "duration": 4,
                      "location": 6
                    },
                    {
                      "id": 1,
                      "name": "Tractor Pro",
                      "actions": ["SOWING", "HARVEST", "IRRIGATING"],
                      "plants": ["POTATO", "WHEAT"],
                      "duration": 3,
                      "location": 6
                    }
                  ],
                  "sowingPlans": []
                }
              ]
            }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse a farm without machines")
        }

        @Test
        fun `no duplicated machines names`() {
            val json = """
        {
          "farms": [
            {
              "id": 0,
              "name": "Very Cool Farm",
              "farmsteads": [6],
              "fields": [2],
              "plantations": [5],
              "machines": [
                {
                  "id": 0,
                  "name": "Tractor",
                  "actions": ["SOWING", "IRRIGATING"],
                  "plants": ["PUMPKIN", "WHEAT"],
                  "duration": 4,
                  "location": 6
                },
                {
                  "id": 10,
                  "name": "Tractor",
                  "actions": ["SOWING", "IRRIGATING"],
                  "plants": ["PUMPKIN", "WHEAT"],
                  "duration": 3,
                  "location": 6
                }
              ],
              "sowingPlans": []
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse machines with duplicated names")
        }

        @Test
        fun `no duplicated machines ids`() {
            val json = """
        {
          "farms": [
            {
              "id": 0,
              "name": "Very Cool Farm",
              "farmsteads": [6],
              "fields": [2],
              "plantations": [5],
              "machines": [
                {
                  "id": 0,
                  "name": "Tractor",
                  "actions": ["SOWING", "IRRIGATING"],
                  "plants": ["PUMPKIN", "WHEAT"],
                  "duration": 4,
                  "location": 6
                },
                {
                  "id": 0,
                  "name": "Tractor Pro",
                  "actions": ["SOWING", "IRRIGATING"],
                  "plants": ["PUMPKIN", "WHEAT"],
                  "duration": 3,
                  "location": 6
                }
              ],
              "sowingPlans": []
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse machines with duplicated ids")
        }

        @Test
        fun `non-existent ActionTypes in machines`() {
            val json = """
        {
          "farms": [
            {
              "id": 0,
              "name": "Very Cool Farm",
              "farmsteads": [6],
              "fields": [2],
              "plantations": [5],
              "machines": [
                {
                  "id": 0,
                  "name": "Tractor",
                  "actions": ["SOWING", "SOMETHING", "IRRIGATING"],
                  "plants": ["PUMPKIN", "WHEAT"],
                  "duration": 4,
                  "location": 6
                }
              ],
              "sowingPlans": []
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse machines with invalid ActionTypes")
        }

        @Test
        fun `non-existent PlantTypes in machines`() {
            val json = """
        {
          "farms": [
            {
              "id": 0,
              "name": "Very Cool Farm",
              "farmsteads": [6],
              "fields": [2],
              "plantations": [5],
              "machines": [
                {
                  "id": 0,
                  "name": "Tractor",
                  "actions": ["SOWING", "IRRIGATING"],
                  "plants": ["PUMPKIN", "ORANGE", "WHEAT"],
                  "duration": 4,
                  "location": 6
                }
              ],
              "sowingPlans": []
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse machines with invalid PlantTypes")
        }

        @Test
        fun `negative id in machine`() {
            val json = """
        {
          "farms": [
            {
              "id": 0,
              "name": "Very Cool Farm",
              "farmsteads": [6],
              "fields": [2],
              "plantations": [5],
              "machines": [
                {
                  "id": -1,
                  "name": "Tractor",
                  "actions": ["SOWING", "IRRIGATING"],
                  "plants": ["PUMPKIN", "WHEAT"],
                  "duration": 4,
                  "location": 6
                }
              ],
              "sowingPlans": []
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse machines with a negative id")
        }

        @Test
        fun `empty name in machine`() {
            val json = """
        {
          "farms": [
            {
              "id": 0,
              "name": "Very Cool Farm",
              "farmsteads": [6],
              "fields": [2],
              "plantations": [5],
              "machines": [
                {
                  "id": 0,
                  "name": "",
                  "actions": ["SOWING", "IRRIGATING"],
                  "plants": ["PUMPKIN", "WHEAT"],
                  "duration": 4,
                  "location": 6
                }
              ],
              "sowingPlans": []
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse machines with an empty name")
        }

        @Test
        fun `null name in machine`() {
            val json = """
        {
          "farms": [
            {
              "id": 0,
              "name": "Very Cool Farm",
              "farmsteads": [6],
              "fields": [2],
              "plantations": [5],
              "machines": [
                {
                  "id": 0,
                  "name": null,
                  "actions": ["SOWING", "IRRIGATING"],
                  "plants": ["PUMPKIN", "WHEAT"],
                  "duration": 4,
                  "location": 6
                }
              ],
              "sowingPlans": []
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse machines with a null name")
        }

        @Test
        fun `single action in machine`() {
            val json = """
        {
          "farms": [
            {
              "id": 0,
              "name": "Very Cool Farm",
              "farmsteads": [6],
              "fields": [2],
              "plantations": [5],
              "machines": [
                {
                  "id": 0,
                  "name": "Tractor",
                  "actions": ["SOWING"],
                  "plants": ["PUMPKIN", "WHEAT"],
                  "duration": 4,
                  "location": 6
                }
              ],
              "sowingPlans": []
            }
          ]
        }
            """.trimIndent()
            assertTrue(quickParse(json), "FarmParser should parse machines with a single action")
        }

        @Test
        fun `no actions in machine`() {
            val json = """
        {
          "farms": [
            {
              "id": 0,
              "name": "Very Cool Farm",
              "farmsteads": [6],
              "fields": [2],
              "plantations": [5],
              "machines": [
                {
                  "id": 0,
                  "name": "Tractor",
                  "actions": [],
                  "plants": ["PUMPKIN", "WHEAT"],
                  "duration": 4,
                  "location": 6
                }
              ],
              "sowingPlans": []
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse machines without actions")
        }

        @Test
        fun `no plants in machine`() {
            val json = """
        {
          "farms": [
            {
              "id": 0,
              "name": "Very Cool Farm",
              "farmsteads": [6],
              "fields": [2],
              "plantations": [5],
              "machines": [
                {
                  "id": 0,
                  "name": "Tractor",
                  "actions": ["SOWING", "IRRIGATING"],
                  "plants": [],
                  "duration": 4,
                  "location": 6
                }
              ],
              "sowingPlans": []
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse machines without plants")
        }

        @Test
        fun `negative duration in machine`() {
            val json = """
        {
          "farms": [
            {
              "id": 0,
              "name": "Very Cool Farm",
              "farmsteads": [6],
              "fields": [2],
              "plantations": [5],
              "machines": [
                {
                  "id": 0,
                  "name": "Tractor",
                  "actions": ["SOWING", "IRRIGATING"],
                  "plants": ["PUMPKIN", "WHEAT"],
                  "duration": -1,
                  "location": 6
                }
              ],
              "sowingPlans": []
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse machines with a negative duration")
        }

        @Test
        fun `zero duration in machine`() {
            val json = """
        {
          "farms": [
            {
              "id": 0,
              "name": "Very Cool Farm",
              "farmsteads": [6],
              "fields": [2],
              "plantations": [5],
              "machines": [
                {
                  "id": 0,
                  "name": "Tractor",
                  "actions": ["SOWING", "IRRIGATING"],
                  "plants": ["PUMPKIN", "WHEAT"],
                  "duration": 0,
                  "location": 6
                }
              ],
              "sowingPlans": []
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse machines with a duration of zero")
        }

        @Test
        fun `over threshold duration in machine`() {
            val json = """
        {
          "farms": [
            {
              "id": 0,
              "name": "Very Cool Farm",
              "farmsteads": [6],
              "fields": [2],
              "plantations": [5],
              "machines": [
                {
                  "id": 0,
                  "name": "Tractor",
                  "actions": ["SOWING", "IRRIGATING"],
                  "plants": ["PUMPKIN", "WHEAT"],
                  "duration": 15,
                  "location": 6
                }
              ],
              "sowingPlans": []
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse machines with a duration over 14")
        }

        @Test
        fun `max duration in machine`() {
            val json = """
        {
          "farms": [
            {
              "id": 0,
              "name": "Very Cool Farm",
              "farmsteads": [6],
              "fields": [2],
              "plantations": [5],
              "machines": [
                {
                  "id": 0,
                  "name": "Tractor",
                  "actions": ["SOWING", "IRRIGATING"],
                  "plants": ["PUMPKIN", "WHEAT"],
                  "duration": 14,
                  "location": 6
                }
              ],
              "sowingPlans": []
            }
          ]
        }
            """.trimIndent()
            assertTrue(quickParse(json), "FarmParser should parse machines with a maximum duration")
        }

        @Test
        fun `invalid shed in machine`() {
            val json = """
        {
          "farms": [
            {
              "id": 0,
              "name": "Very Cool Farm",
              "farmsteads": [6],
              "fields": [2],
              "plantations": [5],
              "machines": [
                {
                  "id": 0,
                  "name": "Tractor",
                  "actions": ["SOWING", "IRRIGATING"],
                  "plants": ["PUMPKIN", "WHEAT"],
                  "duration": 4,
                  "location": 2
                }
              ],
              "sowingPlans": []
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse machines located in invalid sheds")
        }
    }

    @Nested
    inner class SowingPlanFocusedTests {

        @Test
        fun `single sowing plan with fields`() {
            val json = """
        {
          "farms": [
            {
              "id": 0,
              "name": "Very Cool Farm",
              "farmsteads": [6],
              "fields": [2],
              "plantations": [5],
              "machines": [
                {
                  "id": 0,
                  "name": "Tractor",
                  "actions": ["SOWING", "IRRIGATING"],
                  "plants": ["PUMPKIN", "WHEAT"],
                  "duration": 4,
                  "location": 6
                }
              ],
              "sowingPlans": [
                {
                    "id": 0,
                    "tick": 5,
                    "plant": "PUMPKIN",
                    "fields": [2, 3]
                }
              ]
            }
          ]
        }
            """.trimIndent()
            assertTrue(quickParse(json), "FarmParser should parse a single valid sowing plan with fields successfully")
        }

        @Test
        fun `single sowing plan with location and radius`() {
            val json = """
        {
          "farms": [
            {
              "id": 0,
              "name": "Very Cool Farm",
              "farmsteads": [6],
              "fields": [2],
              "plantations": [5],
              "machines": [
                {
                  "id": 0,
                  "name": "Tractor",
                  "actions": ["SOWING", "IRRIGATING"],
                  "plants": ["PUMPKIN", "WHEAT"],
                  "duration": 4,
                  "location": 6
                }
              ],
              "sowingPlans": [
                {
                    "id": 0,
                    "tick": 5,
                    "plant": "PUMPKIN",
                    "location": 2,
                    "radius": 1
                }
              ]
            }
          ]
        }
            """.trimIndent()
            assertTrue(quickParse(json), "FarmParser should parse a valid sowing plan with location and radius")
        }

        @Test
        fun `mixed sowing plans`() {
            val json = """
        {
          "farms": [
            {
              "id": 0,
              "name": "Very Cool Farm",
              "farmsteads": [6],
              "fields": [2],
              "plantations": [5],
              "machines": [
                {
                  "id": 0,
                  "name": "Tractor",
                  "actions": ["SOWING", "IRRIGATING"],
                  "plants": ["PUMPKIN", "WHEAT"],
                  "duration": 4,
                  "location": 6
                }
              ],
              "sowingPlans": [
                {
                    "id": 0,
                    "tick": 5,
                    "plant": "PUMPKIN",
                    "location": 2,
                    "radius": 1
                },
                {
                    "id": 1,
                    "tick": 5,
                    "plant": "PUMPKIN",
                    "fields": [2, 3]
                }
              ]
            }
          ]
        }
            """.trimIndent()
            assertTrue(quickParse(json), "FarmParser should parse a valid sowing plan with a mix of both types")
        }

        @Test
        fun `duplicated ids sowing plans`() {
            val json = """
        {
          "farms": [
            {
              "id": 0,
              "name": "Very Cool Farm",
              "farmsteads": [6],
              "fields": [2],
              "plantations": [5],
              "machines": [
                {
                  "id": 0,
                  "name": "Tractor",
                  "actions": ["SOWING", "IRRIGATING"],
                  "plants": ["PUMPKIN", "WHEAT"],
                  "duration": 4,
                  "location": 6
                }
              ],
              "sowingPlans": [
                {
                    "id": 0,
                    "tick": 5,
                    "plant": "PUMPKIN",
                    "location": 2,
                    "radius": 1
                },
                {
                    "id": 0,
                    "tick": 5,
                    "plant": "PUMPKIN",
                    "fields": [2, 3]
                }
              ]
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse sowing plans with duplicated ids")
        }

        @Test
        fun `non-existent PlantType sowing plans`() {
            val json = """
        {
          "farms": [
            {
              "id": 0,
              "name": "Very Cool Farm",
              "farmsteads": [6],
              "fields": [2],
              "plantations": [5],
              "machines": [
                {
                  "id": 0,
                  "name": "Tractor",
                  "actions": ["SOWING", "IRRIGATING"],
                  "plants": ["PUMPKIN", "WHEAT"],
                  "duration": 4,
                  "location": 6
                }
              ],
              "sowingPlans": [
                {
                    "id": 0,
                    "tick": 5,
                    "plant": "SOMETHING",
                    "location": 2,
                    "radius": 1
                }
              ]
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse sowing plans with non-existent PlantTypes")
        }

        @Test
        fun `invalid PlantType sowing plans`() {
            val json = """
        {
          "farms": [
            {
              "id": 0,
              "name": "Very Cool Farm",
              "farmsteads": [6],
              "fields": [2],
              "plantations": [5],
              "machines": [
                {
                  "id": 0,
                  "name": "Tractor",
                  "actions": ["SOWING", "IRRIGATING"],
                  "plants": ["PUMPKIN", "WHEAT"],
                  "duration": 4,
                  "location": 6
                }
              ],
              "sowingPlans": [
                {
                    "id": 0,
                    "tick": 5,
                    "plant": "APPLE",
                    "location": 2,
                    "radius": 1
                }
              ]
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse sowing plans with invalid PlantTypes")
        }

        @Test
        fun `null PlantType sowing plans`() {
            val json = """
        {
          "farms": [
            {
              "id": 0,
              "name": "Very Cool Farm",
              "farmsteads": [6],
              "fields": [2],
              "plantations": [5],
              "machines": [
                {
                  "id": 0,
                  "name": "Tractor",
                  "actions": ["SOWING", "IRRIGATING"],
                  "plants": ["PUMPKIN", "WHEAT"],
                  "duration": 4,
                  "location": 6
                }
              ],
              "sowingPlans": [
                {
                    "id": 0,
                    "tick": 5,
                    "plant": null,
                    "location": 2,
                    "radius": 1
                }
              ]
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse sowing plans with a null PlantType")
        }

        @Test
        fun `negative tick sowing plans`() {
            val json = """
        {
          "farms": [
            {
              "id": 0,
              "name": "Very Cool Farm",
              "farmsteads": [6],
              "fields": [2],
              "plantations": [5],
              "machines": [
                {
                  "id": 0,
                  "name": "Tractor",
                  "actions": ["SOWING", "IRRIGATING"],
                  "plants": ["PUMPKIN", "WHEAT"],
                  "duration": 4,
                  "location": 6
                }
              ],
              "sowingPlans": [
                {
                    "id": 0,
                    "tick": -1,
                    "plant": "POTATO",
                    "location": 2,
                    "radius": 1
                }
              ]
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser should not parse sowing plans with a negative tick")
        }

        @Test
        fun `non-field center with sowable neighbors`() {
            val json = """
        {
          "farms": [
            {
              "id": 0,
              "name": "Very Cool Farm",
              "farmsteads": [6],
              "fields": [2],
              "plantations": [5],
              "machines": [
                {
                  "id": 0,
                  "name": "Tractor",
                  "actions": ["SOWING", "IRRIGATING"],
                  "plants": ["PUMPKIN", "WHEAT"],
                  "duration": 4,
                  "location": 6
                }
              ],
              "sowingPlans": [
                {
                    "id": 0,
                    "tick": 1,
                    "plant": "PUMPKIN",
                    "location": 12,
                    "radius": 2
                }
              ]
            }
          ]
        }
            """.trimIndent()
            assertTrue(quickParse(json), "FarmParser should parse plans with a non-field center with sowable neighbors")
        }

        @Test
        fun `non-field center with non-sowable neighbors`() {
            val json = """
        {
          "farms": [
            {
              "id": 0,
              "name": "Very Cool Farm",
              "farmsteads": [6],
              "fields": [2],
              "plantations": [5],
              "machines": [
                {
                  "id": 0,
                  "name": "Tractor",
                  "actions": ["SOWING", "IRRIGATING"],
                  "plants": ["PUMPKIN", "WHEAT"],
                  "duration": 4,
                  "location": 6
                }
              ],
              "sowingPlans": [
                {
                    "id": 0,
                    "tick": 1,
                    "plant": "POTATO",
                    "location": 12,
                    "radius": 2
                }
              ]
            }
          ]
        }
            """.trimIndent()
            assertFalse(quickParse(json), "FarmParser shouldn't parse a P. w/ non-field center with non-sowable adj.")
        }
    }
}
