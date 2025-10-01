package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * This test is designed to catch the `hostiletakeover` validation mutant.
 * The strategy is to provide an invalid `farms.json` where one farm's sowing plan
 * targets a tile that belongs to a different farm.
 * We then assert that the simulation correctly identifies the farm file as invalid.
 */
class SeperateFarmsTest : ExampleSystemTestExtension() {
    override val name = "SeperateFarmsTest"
    override val description = "Tests that a farm cannot create a sowing plan for another farm's tile."

    override val logLevel = "INFO"
    override val maxTicks = 0 // The simulation must not start
    override val startYearTick = 1

    // Paths to the deliberately invalid configuration files.
    override val farms = "testConfig/farm_seperate.json"
    override val scenario = "example/scenario.json"
    override val map = "testConfig/map_seperate.json"

    override suspend fun run() {
        // The correct program will validate that Farm 40 owns the tiles in its sowing plan.
        // It will see the plan for tile 41 (owned by Farm 41) and log an error.
        assertNextLine("[INFO] Initialization Info: map_seperate.json successfully parsed and validated.")

        // THE KEY ASSERTION:
        // The mutated code will SKIP this ownership check and log a success message instead.
        // The test will fail because the expected error line is never found.
        // This failure is what catches the mutant.
        assertNextLine("[IMPORTANT] Initialization Info: farm_seperate.json is invalid.")
    }
}
