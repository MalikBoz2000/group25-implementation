package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test for soil moisture reduction
 */
/**
 * System test for soil moisture reduction
 */
class MoistureReduction : ExampleSystemTestExtension() {
    override val name = "Soil Moisture Reduction"
    override val description = "Checks logging of soil moisture reduction when plants need more water"

    override val map = "soilMoistureValidation/soilMoistureMap.json"
    override val farms = "mapValidation/valid_2Farms_ownTiles.json"
    override val scenario = "example/scenario.json"

    override val logLevel = "INFO"
    override val maxTicks = 1
    override val startYearTick = 1

    override suspend fun run() {
        // Initialization
        assertNextLine("[INFO] Initialization Info: soilMoistureMap.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: valid_2Farms_ownTiles.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: scenario.json successfully parsed and validated.")

        // Simulation start
        assertNextLine("[INFO] Simulation Info: Simulation started at tick 1 within the year.")

        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick 1 within the year.")

        //  soil moisture below threshold log
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 2 PLANTATION tiles.")

        skipLines()
    }
}
