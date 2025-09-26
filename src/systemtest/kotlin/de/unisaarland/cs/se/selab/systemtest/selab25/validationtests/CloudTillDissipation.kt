package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/** */
class CloudTillDissipation : ExampleSystemTestExtension() {
    override val name = "CloudTillDissipation"
    override val description = "two cloud moves to a road which has no airflow the get merged and rain then dissipate "

    override val map = "mapValidation/small_map_edited.json"
    override val farms = "mapValidation/valid_2Farms_ownTiles.json"
    override val scenario = "cloudValidationMap/cloudScenario.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 1

    override suspend fun run() {
        // Initialization
        assertNextLine(
            "[INFO] Initialization Info: small_map_edited.json successfully parsed and validated."
        )
        assertNextLine(
            "[INFO] Initialization Info: valid_2Farms_ownTiles.json successfully parsed and validated."
        )
        assertNextLine("[INFO] Initialization Info: cloudScenario.json successfully parsed and validated.")

        // Simulation start
        assertNextLine("[INFO] Simulation Info: Simulation started at tick 1 within the year.")

        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick 1 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")

        assertNextLine("[INFO] Cloud Movement: Cloud 0 with 3000 L water moved from tile 1 to tile 2.")
        assertNextLine("[DEBUG] Cloud Movement: On tile 1, the amount of sunlight is 95.")
        assertNextLine("[INFO] Cloud Movement: Cloud 0 with 3000 L water moved from tile 2 to tile 3.")
        assertNextLine("[DEBUG] Cloud Movement: On tile 2, the amount of sunlight is 95.")

        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 3000 L water moved from tile 9 to tile 2.")

        assertNextLine("[INFO] Cloud Movement: Cloud 1 with 3000 L water moved from tile 2 to tile 3.")

        assertNextLine("[DEBUG] Cloud Movement: On tile 2, the amount of sunlight is 92.")

        assertNextLine(
            "[IMPORTANT] Cloud Union: Clouds 0 and 1 united to cloud 2 with 6000 L water " +
                "and duration 4 on tile 3."
        )
        assertNextLine("[IMPORTANT] Cloud Rain: Cloud 2 on tile 3 rained down 6000 L water.")

        assertNextLine(
            "[INFO] Cloud Dissipation: Cloud 2 dissipates on tile 3."
        )
    }
}
