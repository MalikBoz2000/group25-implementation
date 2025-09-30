package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.invalid

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * This is a validation test. It checks if the simulation correctly identifies an invalid
 * configuration where a farm file does not claim all the fields assigned to it on the map.
 *
 * - A correct implementation will fail validation.
 * - A mutant that does not perform this check will incorrectly validate the files and
 * attempt to run, causing this test to fail.
 */
class UnclaimedFieldTest : ExampleSystemTestExtension() {

    override val name = "Unclaimed Fields"
    override val description = "tests if all fields are claimed by the farm"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "testConfig/farm_unclaimed.json"
    override val scenario = "example/scenario.json"
    override val map = "testConfig/map_unclaimed.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        skipLines(1)
        assertNextLine(
            "[IMPORTANT] Initialization Info: farm_unclaimed.json is invalid."
        )
    }
}
