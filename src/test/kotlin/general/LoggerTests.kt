package general

import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.enums.ActionType
import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.enums.LogLevel
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.Shape
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.environment.Cloud
import de.unisaarland.cs.se.selab.environment.incident.BrokenMachine
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.farm.Machine
import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.Plant
import de.unisaarland.cs.se.selab.tile.Tile
import java.io.PrintWriter
import java.io.StringWriter
import kotlin.test.Test

class LoggerTests {
    private val tile0 = Tile(
        id = 0,
        coordinates = Coordinates(0, 0),
        category = TileCategory.FARMSTEAD,
        farmId = 1,
        shape = Shape.OCTAGONAL,
    )
    private val tile1 = Tile(
        id = 1,
        coordinates = Coordinates(2, 0),
        category = TileCategory.FIELD,
        farmId = 1,
        shape = Shape.OCTAGONAL,
    )
    private val tile2 = Tile(
        id = 2,
        coordinates = Coordinates(2, 2),
        category = TileCategory.PLANTATION,
        farmId = 1,
        shape = Shape.OCTAGONAL,
    )
    private val cloud0 = Cloud(
        id = 0,
        location = tile0,
        waterAmount = 100,
        duration = 0,
        maxDuration = 5,
    )
    private val cloud1 = Cloud(
        id = 1,
        location = tile1,
        waterAmount = 100,
        duration = 0,
        maxDuration = 5,
    )
    private val cloud2 = Cloud(
        id = 2,
        location = tile2,
        waterAmount = 100,
        duration = 0,
        maxDuration = 5,
    )
    private val farm0 = Farm(
        id = 0,
        name = "0 Tests passed"
    )
    private val machine0 = Machine(
        id = 0,
        name = "Tractor Pro 2000",
        currentLocation = tile0,
        homeLocation = tile0
    )
    private val plant0 = Plant(
        type = PlantType.CHERRY,
        currentHarvestEstimate = 0
    )
    private val incident0 = BrokenMachine(
        id = 0,
        tick = 5,
        location = tile0,
        radius = 2,
        machine = machine0,
        duration = 2,
        incidentType = IncidentType.BROKEN_MACHINE
    )

    fun testLog(log: () -> Unit): String {
        val stringWriter = StringWriter()
        val printWriter = PrintWriter(stringWriter)
        Logger.init(printWriter, LogLevel.DEBUG)

        log.invoke()

        printWriter.flush()
        return stringWriter.toString().trim()
    }

    @Test
    fun `log initialize info valid`() {
        val output = testLog {
            Logger.logInitializeInfoValid("somefile.json")
        }
        assert(output.contains("[INFO] Initialization Info: somefile.json successfully parsed and validated."))
    }

    @Test
    fun `log initialize info invalid`() {
        val output = testLog {
            Logger.logInitializeInfoInvalid("somefile.json")
        }
        assert(output.contains("[IMPORTANT] Initialization Info: somefile.json is invalid."))
    }

    @Test
    fun `log sim start`() {
        val output = testLog {
            Logger.logSimulationStart(1)
        }
        assert(output.contains("[INFO] Simulation Info: Simulation started at tick 1 within the year."))
    }

    @Test
    fun `log sim end`() {
        val output = testLog {
            Logger.logSimulationEnded(5)
        }
        assert(output.contains("[IMPORTANT] Simulation Info: Simulation ended at tick 5."))
    }

    @Test
    fun `log sim tick`() {
        val output = testLog {
            Logger.logSimulationTick(1, 5)
        }
        assert(output.contains("[INFO] Simulation Info: Tick 1 started at tick 5 within the year."))
    }

    @Test
    fun `log soilmoisture below min`() {
        val output = testLog {
            Logger.logSoilMoistureBelowMinimum(1, 2)
        }
        assert(
            output.contains(
                "[INFO] Soil Moisture: The soil moisture is below threshold" +
                    " in 1 FIELD and 2 PLANTATION tiles."
            )
        )
    }

    @Test
    fun `log cloud rain`() {
        val output = testLog {
            Logger.logCloudRain(cloud0, tile0, 50)
        }
        assert(output.contains("[IMPORTANT] Cloud Rain: Cloud 0 on tile 0 rained down 50 L water."))
    }

    @Test
    fun `log cloud movement`() {
        val output = testLog {
            Logger.logCloudMovement(cloud0, 50, tile0, tile1)
        }
        assert(output.contains("[INFO] Cloud Movement: Cloud 0 with 50 L water moved from tile 0 to tile 1."))
    }

    @Test
    fun `log cloud movement sunlight`() {
        val output = testLog {
            Logger.logCloudMovementSunlight(tile0, 5)
        }
        assert(output.contains("[DEBUG] Cloud Movement: On tile 0, the amount of sunlight is 5."))
    }

    @Test
    fun `log cloud union`() {
        val output = testLog {
            Logger.logCloudUnion(cloud0, cloud1, cloud2, 50, 2, tile2)
        }
        assert(
            output.contains(
                "[IMPORTANT] Cloud Union: Clouds 0 and 1 united to cloud 2" +
                    " with 50 L water and duration 2 on tile 2."
            )
        )
    }

    @Test
    fun `log cloud stuck`() {
        val output = testLog {
            Logger.logCloudStuck(cloud0, tile0)
        }
        assert(output.contains("[INFO] Cloud Dissipation: Cloud 0 got stuck on tile 0."))
    }

    @Test
    fun `log cloud dissipation`() {
        val output = testLog {
            Logger.logDissipation(cloud0, tile0)
        }
        assert(output.contains("[INFO] Cloud Dissipation: Cloud 0 dissipates on tile 0."))
    }

    @Test
    fun `log cloud position`() {
        val output = testLog {
            Logger.logCloudPosition(cloud0, tile0, 5)
        }
        assert(output.contains("[DEBUG] Cloud Position: Cloud 0 is on tile 0, where the amount of sunlight is 5."))
    }

    @Test
    fun `log farm`() {
        val output = testLog {
            Logger.logFarm(farm0)
        }
        assert(output.contains("[IMPORTANT] Farm: Farm 0 starts its actions."))
    }

    @Test
    fun `log farm sowing plans`() {
        val output = testLog {
            Logger.logFarmSowingPlans(farm0, listOf(1, 3, 2))
        }
        assert(
            output.contains(
                "[DEBUG] Farm: Farm 0 has the following active sowing plans it" +
                    " intends to pursue in this tick: 1, 3, 2."
            )
        )
    }

    @Test
    fun `log farm action`() {
        val output = testLog {
            Logger.logFarmAction(machine0, ActionType.SOWING, tile1, 3)
        }
        assert(output.contains("[IMPORTANT] Farm Action: Machine 0 performs SOWING on tile 1 for 3 days."))
    }

    @Test
    fun `log farm sowing`() {
        val output = testLog {
            Logger.logFarmSowing(machine0, PlantType.POTATO, 3)
        }
        assert(output.contains("[IMPORTANT] Farm Sowing: Machine 0 has sowed POTATO according to sowing plan 3."))
    }

    @Test
    fun `log farm harvest`() {
        val output = testLog {
            Logger.logFarmHarvest(machine0, 50000, plant0)
        }
        assert(output.contains("[IMPORTANT] Farm Harvest: Machine 0 has collected 50000 g of CHERRY harvest."))
    }

    @Test
    fun `log farm machine return success`() {
        val output = testLog {
            Logger.logFarmMachineToShed(machine0, tile0)
        }
        assert(output.contains("[IMPORTANT] Farm Machine: Machine 0 is finished and returns to the shed at 0."))
    }

    @Test
    fun `log farm machine return failed`() {
        val output = testLog {
            Logger.logFarmMachineFailedToReturn(machine0)
        }
        assert(output.contains("[IMPORTANT] Farm Machine: Machine 0 is finished but failed to return."))
    }

    @Test
    fun `log farm machine unload`() {
        val output = testLog {
            Logger.logFarmMachineUnloadInShed(machine0, 500, PlantType.APPLE)
        }
        assert(output.contains("[IMPORTANT] Farm Machine: Machine 0 unloads 500 g of APPLE harvest in the shed."))
    }

    @Test
    fun `log farm finished`() {
        val output = testLog {
            Logger.logFarmFinished(farm0)
        }
        assert(output.contains("[IMPORTANT] Farm: Farm 0 finished its actions."))
    }

    @Test
    fun `log incident`() {
        val output = testLog {
            Logger.logIncident(incident0, mutableListOf(tile0, tile1))
        }
        assert(
            output.contains(
                "[IMPORTANT] Incident: Incident 0 of type BROKEN_MACHINE happened " +
                    "and affected tiles 0, 1."
            )
        )
    }

    @Test
    fun `log harvest actions incomplete`() {
        val output = testLog {
            Logger.logHarvestEstimateActionsIncomplete(tile0, mutableListOf(ActionType.CUTTING, ActionType.HARVESTING))
        }
        assert(
            output.contains(
                "[DEBUG] Harvest Estimate: Required actions on tile 0 were not performed: " +
                    "CUTTING, HARVESTING."
            )
        )
    }

    @Test
    fun `log harvest tile update`() {
        val output = testLog {
            Logger.logHarvestEstimateTileUpdate(tile0, 500, plant0)
        }
        assert(output.contains("[INFO] Harvest Estimate: Harvest estimate on tile 0 changed to 500 g of CHERRY."))
    }

    @Test
    fun `log stats calculated`() {
        val output = testLog {
            Logger.logSimulationStatsCalculated()
        }
        assert(output.contains("[IMPORTANT] Simulation Info: Simulation statistics are calculated."))
    }

    @Test
    fun `log stats farm harvest`() {
        val output = testLog {
            Logger.logSimulationStatsFarmHarvest(farm0, 500)
        }
        assert(output.contains("[IMPORTANT] Simulation Statistics: Farm 0 collected 500 g of harvest."))
    }

    @Test
    fun `log stats plant harvest`() {
        val output = testLog {
            Logger.logSimulationStatsPlantHarvest(PlantType.POTATO, 500000)
        }
        assert(output.contains("[IMPORTANT] Simulation Statistics: Total amount of POTATO harvested: 500000 g."))
    }

    @Test
    fun `log stats total harvest`() {
        val output = testLog {
            Logger.logSimulationStatsTotalHarvest(42069420)
        }
        assert(
            output.contains(
                "[IMPORTANT] Simulation Statistics: Total harvest estimate still " +
                    "in fields and plantations: 42069420 g."
            )
        )
    }
}
