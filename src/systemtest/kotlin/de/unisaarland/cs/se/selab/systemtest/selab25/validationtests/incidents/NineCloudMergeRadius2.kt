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
class NineCloudMergeRadius2 : ExampleSystemTestExtension() {
    override val name = "NineCloudMergeRadius2"
    override val description = "Checking if the cloud that is created Merges with the existing cloud with Radius2"

    // Note: Ensure your config files are named this way.
    override val farms = "sysFarm/plantationfarm8tiles.json"
    override val scenario = "incident/ninecloudmergeRadius2.json"
    override val map = "sysMap/plantationswith8tiles.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 3
    override val startYearTick = 5 // Start in March

    override suspend fun run() {
        skipLines(19)
        assertNextLine(
            "[IMPORTANT] Incident: Incident 0 of type CLOUD_CREATION happened and affected tiles " +
                "0,1,2,3,4,5,6,7,8,9,10,11,12."
        )
        assertNextLine(
            "[IMPORTANT] Cloud Union: Clouds 0 and 1 united to cloud 2 with 5810 L water and duration 4 on tile 0."
        )
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 0 changed to 1377000 g of APPLE.")
        assertNextLine("[INFO] Simulation Info: Tick 2 started at tick 7 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Cloud Rain: Cloud 2 on tile 0 rained down 100 L water.")
        assertNextLine("[DEBUG] Cloud Position: Cloud 2 is on tile 0, where the amount of sunlight is 90.")
        assertNextLine("[DEBUG] Cloud Position: Cloud 3 is on tile 1, where the amount of sunlight is 90.")
        assertNextLine("[DEBUG] Cloud Position: Cloud 4 is on tile 2, where the amount of sunlight is 90.")
        assertNextLine("[DEBUG] Cloud Position: Cloud 5 is on tile 3, where the amount of sunlight is 90.")
        assertNextLine("[DEBUG] Cloud Position: Cloud 6 is on tile 4, where the amount of sunlight is 90.")
        assertNextLine("[DEBUG] Cloud Position: Cloud 7 is on tile 5, where the amount of sunlight is 90.")
        assertNextLine("[DEBUG] Cloud Position: Cloud 8 is on tile 6, where the amount of sunlight is 90.")
        assertNextLine("[DEBUG] Cloud Position: Cloud 9 is on tile 7, where the amount of sunlight is 90.")
        assertNextLine("[DEBUG] Cloud Position: Cloud 10 is on tile 8, where the amount of sunlight is 90.")
        assertNextLine("[IMPORTANT] Farm: Farm 0 starts its actions.")
        skipLines()
    }
}
