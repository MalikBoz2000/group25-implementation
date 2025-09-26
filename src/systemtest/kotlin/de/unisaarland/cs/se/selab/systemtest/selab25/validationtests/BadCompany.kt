package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test for soil moisture reduction
 */
/**
 * System test for soil moisture reduction
 */
class BadCompany : ExampleSystemTestExtension() {
    override val name = "Bad Company"
    override val description = "Village cannot adjoin forest."

    override val map = "example/mapParserTests/VILLAGE_adjoin_FOREST.json"
    override val farms = "example/map.json"
    override val scenario = "example/scenario.json"

    override val logLevel = "INFO"
    override val maxTicks = 1
    override val startYearTick = 1

    override suspend fun run() {
        // Initialization
        assertNextLine("[IMPORTANT] Initialization Info: VILLAGE_adjoin_FOREST.json is invalid.")
    }
}
