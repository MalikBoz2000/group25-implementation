package de.unisaarland.cs.se.selab.systemtest.selab25.machines

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class MachineActions1 : ExampleSystemTestExtension() {
    override val name = "MachineActions1 Normal actions of machine, harvest calculation"
    override val description = "Simulate 2 ticks of machines behaviour r"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "tasks/farm1_med.json"
    override val scenario = "tasks/empty_sce.json"
    override val map = "tasks/map1_med.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 14
    override val startYearTick = 9

    override suspend fun run() {
        assertNextLine("[INFO] Initialization Info: map1_med.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: farm1_med.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: empty_sce.json successfully parsed and validated.")
        assertNextLine("[INFO] Simulation Info: Simulation started at tick 9 within the year.")
        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick 9 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 0 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 0 has the following active sowing plans it intends" +
                " to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 0 finished its actions.")
        assertNextLine("[IMPORTANT] Farm: Farm 1 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 1 has the following active sowing plans it intends" +
                " to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 1 finished its actions.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 5 changed to 1080000 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 8 changed to 1080000 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 11 changed to 1115370 g of APPLE.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 18 changed to 720000 g of ALMOND.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 29 changed to 1115370 g of APPLE.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 27 changed to 1080000 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 23 changed to 1115370 g of APPLE.")
        assertNextLine("[INFO] Simulation Info: Tick 1 started at tick 10 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 0 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 0 has the following active sowing plans it intends" +
                " to pursue in this tick: 1."
        )
        assertNextLine("[IMPORTANT] Farm Action: Machine 0 performs SOWING on tile 4 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 0 has sowed POTATO according to sowing plan 1.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 0 is finished and returns to the shed at 6.")
        assertNextLine("[IMPORTANT] Farm: Farm 0 finished its actions.")
        assertNextLine("[IMPORTANT] Farm: Farm 1 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 1 has the following active sowing plans it intends" +
                " to pursue in this tick: 2."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 1 finished its actions.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 4 changed to 900000 g of POTATO.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 5 changed to 972000 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 8 changed to 972000 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 11 changed to 731793 g of APPLE.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 18 changed to 648000 g of ALMOND.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 29 changed to 731793 g of APPLE.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 27 changed to 972000 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 23 changed to 731793 g of APPLE.")

        skipLines()
    }
}
