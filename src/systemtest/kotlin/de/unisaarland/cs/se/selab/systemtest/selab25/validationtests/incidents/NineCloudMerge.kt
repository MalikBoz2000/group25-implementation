package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * This test is designed to find the "KnowYourLimits" mutant for the BEE_HAPPY incident.
 * It creates a situation with two plantations: one within the 2-tile range of a meadow,
 * and one just outside the range.
 *
 * - A correct implementation will only apply the harvest bonus to the plantation within the limit.
 * - The mutant will likely apply the bonus to both, failing the assertion for the distant tile.
 */
class NineCloudMerge : ExampleSystemTestExtension() {
    override val name = "NineCloudMerge"
    override val description = "Checking if the cloud that is created Merges with the existing cloud"

    // Note: Ensure your config files are named this way.
    override val farms = "sysFarm/plantationfarm8tiles.json"
    override val scenario = "incident/ninecloudmerge.json"
    override val map = "sysMap/plantationswith8tiles.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 3
    override val startYearTick = 5 // Start in March

    override suspend fun run() {
        skipLines(3)
        assertNextLine("[INFO] Simulation Info: Simulation started at tick 5 within the year.")
        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick 5 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Cloud Rain: Cloud 0 on tile 0 rained down 100 L water.")
        assertNextLine("[DEBUG] Cloud Position: Cloud 0 is on tile 0, where the amount of sunlight is 76.")
        assertNextLine("[IMPORTANT] Farm: Farm 0 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 0 has the following active sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 0 finished its actions.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 0 changed to 1530000 g of APPLE.")
        assertNextLine("[INFO] Simulation Info: Tick 1 started at tick 6 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Cloud Rain: Cloud 0 on tile 0 rained down 100 L water.")
        assertNextLine("[DEBUG] Cloud Position: Cloud 0 is on tile 0, where the amount of sunlight is 76.")
        assertNextLine("[IMPORTANT] Farm: Farm 0 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 0 has the following active sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 0 finished its actions.")
        assertNextLine(
            "[IMPORTANT] Incident: Incident 0 of type CLOUD_CREATION happened and affected tiles 0,1,2,3,4,9,10,11,12."
        )
        assertNextLine(
            "[IMPORTANT] Cloud Union: Clouds 0 and 1 united to cloud 2 with 5810 L water and duration 4 on tile 0."
        )
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 0 changed to 1377000 g of APPLE.")
        skipLines(2)
        assertNextLine("[IMPORTANT] Cloud Rain: Cloud 2 on tile 0 rained down 100 L water.")
        assertNextLine("[DEBUG] Cloud Position: Cloud 2 is on tile 0, where the amount of sunlight is 90.")
        assertNextLine("[DEBUG] Cloud Position: Cloud 3 is on tile 1, where the amount of sunlight is 90.")
        assertNextLine("[DEBUG] Cloud Position: Cloud 4 is on tile 2, where the amount of sunlight is 90.")
        assertNextLine("[DEBUG] Cloud Position: Cloud 5 is on tile 3, where the amount of sunlight is 90.")
        assertNextLine("[DEBUG] Cloud Position: Cloud 6 is on tile 4, where the amount of sunlight is 90.")
        skipLines()
    }
}
