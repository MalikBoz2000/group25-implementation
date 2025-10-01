package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class CheckCloudCreationFullMove : ExampleSystemTestExtension() {
    override val name = "CheckCloudCreation1"
    override val description = "Testing how newly created cloud behaves"

    override val map = "incident/map_boogalo_1.json"
    override val farms = "incident/farms_boogalo_1.json"
    override val scenario = "incident/checkcloudcreation.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 3
    override val startYearTick = 8

    override suspend fun run() {
        assertNextLine("[INFO] Initialization Info: map_boogalo_1.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: farms_boogalo_1.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: checkcloudcreation.json successfully parsed and validated.")
        skipLines(3)
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 10 L water moved from tile 110 to tile 109.")
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 10 L water moved from tile 109 to tile 108.")
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 10 L water moved from tile 108 to tile 107.")
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 10 L water moved from tile 107 to tile 106.")
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 10 L water moved from tile 106 to tile 105.")
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 10 L water moved from tile 105 to tile 104.")
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 10 L water moved from tile 104 to tile 103.")
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 10 L water moved from tile 103 to tile 102.")
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 10 L water moved from tile 102 to tile 101.")
        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 10 L water moved from tile 101 to tile 1.")
        skipLines(3)

        assertNextLine("[INFO] Simulation Info: Tick 1 started at tick 9 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 1 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 1 has the following active sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 1 finished its actions.")
        assertNextLine("[IMPORTANT] Incident: Incident 0 of type CLOUD_CREATION happened and affected tiles 1.")
        assertNextLine(
            "[IMPORTANT] Cloud Union: Clouds 1 and 2 united to cloud 3 with 5010 L water and duration 1 on tile 1."
        )
        assertNextLine("[INFO] Simulation Info: Tick 2 started at tick 10 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Cloud Rain: Cloud 3 on tile 1 rained down 5010 L water.")
        assertNextLine("[INFO] Cloud Dissipation: Cloud 3 dissipates on tile 1.")
        assertNextLine("[IMPORTANT] Farm: Farm 1 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 1 has the following active sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 1 finished its actions.")
        assertNextLine("[IMPORTANT] Simulation Info: Simulation ended at tick 3.")
        skipLines()
    }
}
