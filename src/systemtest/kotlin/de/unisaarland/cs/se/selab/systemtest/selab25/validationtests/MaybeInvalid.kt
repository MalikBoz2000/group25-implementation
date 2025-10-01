package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test for soil moisture reduction
 */
/**
 * System test for soil moisture reduction
 */
class MaybeInvalid : ExampleSystemTestExtension() {
    override val name = "MaybeInvalid"
    override val description = "non-existing farmId"

    override val map = "mapValidation/no_such_farm.json"
    override val farms = "mapValidation/no_such_tile.json"
    override val scenario = "example/scenario.json"

    override val logLevel = "INFO"
    override val maxTicks = 1
    override val startYearTick = 1

    override suspend fun run() {
        // Initialization
        assertNextLine("[INFO] Initialization Info: no_such_farm.json successfully parsed and validated.")
        assertNextLine("[IMPORTANT] Initialization Info: no_such_tile.json is invalid.")
    }
}
