package de.unisaarland.cs.se.selab
import de.unisaarland.cs.se.selab.enums.ActionType
import de.unisaarland.cs.se.selab.enums.LogLevel
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.environment.Cloud
import de.unisaarland.cs.se.selab.environment.incident.Incident
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.farm.Machine
import de.unisaarland.cs.se.selab.farm.SowingPlan
import de.unisaarland.cs.se.selab.tile.Plant
import de.unisaarland.cs.se.selab.tile.Tile
import java.io.PrintWriter

/**
 * Logs everything.
 */
object Logger {
    private var logLevel: LogLevel = LogLevel.INFO
    private var writer: PrintWriter? = null

    /**
     * Initializes writer and takes a path for the logging file
     */
    fun init(printWriter: PrintWriter, level: LogLevel) {
        writer = printWriter
        logLevel = level
    }

    private fun log(level: LogLevel, message: String) {
        val logWhen = when (level) {
            LogLevel.IMPORTANT -> true
            LogLevel.INFO -> logLevel != LogLevel.IMPORTANT
            LogLevel.DEBUG -> logLevel == LogLevel.DEBUG
        }

        if (logWhen) {
            writer?.println("[${level.name}] $message")
            writer?.flush()
        }
    }

    /**
     * Logs a valid initialization of a file.
     */

    fun logHelp() {
        log(
            LogLevel.INFO,
            """
            Required parameters: 
            --map <path>                Path to the map file
            --farms <path>              Path to the farms file
            --scenario <path>           Path to the scenario file
            --ticks <amount>            Maximum number of ticks to simulate (1-1000)
            --logLevel <level>          Log level (INFO, DEBUG, ERROR)
            --out <path>                Path to the output file
            
            Optional parameters:
            --start_year_tick <year>    Start year tick (default: 1)
            --help                      Show this help message
            """.trimIndent()
        )
    }

    /**
     * Logs a valid initialization of a file.
     */
    fun logInitializeInfoValid(filename: String) {
        log(LogLevel.INFO, "Initialization Info: $filename successfully parsed and validated.")
    }

    /**
     * Logs an invalid initialization of a file.
     */
    fun logInitializeInfoInvalid(filename: String) {
        log(LogLevel.IMPORTANT, "Initialization Info: $filename is invalid.")
    }

    /**
     * Logs the start of the simulation.
     */
    fun logSimulationStart(yearTick: Int) {
        log(LogLevel.INFO, "Simulation Info: Simulation started at tick ${yearTick}Tick within the year.")
    }

    /**
     * Logs the end of the simulation.
     */
    fun logSimulationEnded(tick: Int) {
        log(LogLevel.IMPORTANT, "Simulation Info: Simulation ended at tick $tick.")
    }

    /**
     * Logs the start of a simulation tick.
     */
    fun logSimulationTick(tick: Int, yearTick: Int) {
        log(LogLevel.INFO, "Simulation Info: Tick $tick started at tick ${yearTick}earTick within the year.")
    }

    /**
     * Logs the number of field and plantation tiles if the moisture is below minimum.
     */
    fun logSoilMoistureBelowMinimum(amountField: Int, amountPlantation: Int) {
        log(
            LogLevel.INFO,
            "Soil Moisture: The soil moisture is below threshold in $amountField FIELD " +
                "and $amountPlantation PLANTATION tiles."
        )
    }

    /**
     * Logs the amount a cloud rained on a tile.
     */
    fun logCloudRain(cloudID: Cloud, tileID: Tile, amount: Int) {
        log(LogLevel.IMPORTANT, "Cloud Rain: Cloud ${cloudID.id} on tile ${tileID.id} rained down $amount L water")
    }

    /**
     * Logs the movement of the cloud from one tile to another.
     */
    fun logCloudMovement(cloudID: Cloud, amountFluid: Int, startTileID: Tile, endTileID: Tile) {
        log(
            LogLevel.INFO,
            "Cloud Movement: Cloud ${cloudID.id} with $amountFluid L water moved " +
                "from tile ${startTileID.id} to tile ${endTileID.id}."
        )
    }

    /**
     * Logs the update in Sunlight caused by a cloud
     */
    fun logCloudMovementSunlight(startTileID: Tile, amountSunlight: Int) {
        log(
            LogLevel.DEBUG,
            "Cloud Movement: On tile ${startTileID.id}, the amount of sunlight is " +
                "$amountSunlight."
        )
    }

    /**
     * Logs merging of the clouds.
     */
    fun logCloudUnion(
        cloudIDFromTile: Cloud,
        cloudIDMovingToTile: Cloud,
        cloudIDNew: Cloud,
        amount: Int,
        duration: Int,
        tileID: Tile
    ) {
        log(
            LogLevel.IMPORTANT,
            "Cloud Union: Clouds ${cloudIDFromTile.id} and " +
                "${cloudIDMovingToTile.id} united to cloud ${cloudIDNew.id} with $amount L water " +
                "and duration $duration on tile ${tileID.id}."
        )
    }

    /**
     * Logs when the cloud gets stuck.
     */
    fun logCloudStuck(cloudID: Cloud, tileID: Tile) {
        log(LogLevel.INFO, "Cloud Dissipation: Cloud ${cloudID.id} got stuck on tile ${tileID.id}.")
    }

    /**
     * Logs the dissipation of a cloud.
     */
    fun logDissipation(cloudID: Cloud, tileID: Tile) {
        log(LogLevel.INFO, "Cloud Dissipation: Cloud ${cloudID.id} dissipates on tile ${tileID.id}.")
    }

    /**
     * Logs cloud position and sunlight
     */
    fun logCloudPosition(cloudID: Cloud, tileID: Tile, amountSunlight: Int) {
        log(
            LogLevel.DEBUG,
            "Cloud Position: Cloud ${cloudID.id} is on tile ${tileID.id}, where the " +
                "amount of sunlight is $amountSunlight."
        )
    }

    /**
     * Logs when a farm starts its action.
     */
    fun logFarm(farmID: Farm) {
        log(LogLevel.IMPORTANT, "Farm: Farm ${farmID.id} starts its actions.")
    }

    /**
     * Logs a farm's sowing plans.
     */
    fun logFarmSowingPlans(farmID: Farm, sowingPlanIDs: SowingPlan) {
        log(
            LogLevel.DEBUG,
            "Farm: Farm ${farmID.id} has the following active sowing plans it " +
                "intends to pursue in this tick: ${sowingPlanIDs.id}."
        )
    }

    /**
     * Logs a farm machine performing an action.
     */
    fun logFarmAction(machineID: Machine, actionType: ActionType, tileID: Tile, duration: Int) {
        log(
            LogLevel.IMPORTANT,
            "Farm Action: Machine ${machineID.id} performs $actionType on " +
                "tile ${tileID.id} for $duration days."
        )
    }

    /**
     * Logs sowing performed by a machine.
     */
    fun logFarmSowing(machineID: Machine, plant: PlantType, sowingPlanID: Int) {
        log(
            LogLevel.IMPORTANT,
            "Machine ${machineID.id} has sowed $plant according " +
                "to sowing plan $sowingPlanID."
        )
    }

    /**
     * Logs harvest collected by a machine.
     */
    fun logFarmHarvest(machineID: Machine, amount: Int, plant: Plant) {
        log(
            LogLevel.IMPORTANT,
            "Farm Harvest: Machine ${machineID.id} has collected $amount g of " +
                "${plant.type} harvest."
        )
    }

    /**
     * Logs a machine returning to the shed.
     */
    fun logFarmMachineToShed(machineID: Machine, tileID: Tile) {
        log(
            LogLevel.IMPORTANT,
            "Farm Machine: Machine ${machineID.id} is finished and returns to " +
                "the shed at ${tileID.id}."
        )
    }

    /**
     * Logs when a machine fails to return to the shed.
     */
    fun logFarmMachineFailedToReturn(machineID: Machine) {
        log(
            LogLevel.IMPORTANT,
            "Machine ${machineID.id} is finished but failed to " +
                "return."
        ) // not in logger
    }

    /**
     * Logs unloading of harvest into the shed.
     */
    fun logFarmMachineUnloadInShed(machineID: Machine, amount: Int, plantType: PlantType) {
        log(
            LogLevel.IMPORTANT,
            "Farm Machine: Machine ${machineID.id} unloads $amount g of " +
                "$plantType harvest in the shed."
        )
    }

    /**
     * Logs farm finishing actions.
     */
    fun logFarmFinished(farmID: Farm) {
        log(LogLevel.IMPORTANT, "Farm: Farm ${farmID.id} finished its actions.")
    }

    /**
     * Logs an incident affecting tiles.
     */
    fun logIncident(incident: Incident, tileIDs: MutableList<Tile>) {
        log(
            LogLevel.IMPORTANT,
            "Incident: Incident ${incident.id()} of type ${incident.incidentType()} " +
                "happened and affected tiles ${tileIDs.map { it.id }}."
        )
    }

    /**
     * Logs incomplete harvest estimate actions.
     */
    fun logHarvestEstimateActionsIncomplete(tileID: Tile, actions: MutableList<ActionType>) {
        log(
            LogLevel.DEBUG,
            "Harvest Estimate: Required actions on tile ${tileID.id} were not" +
                "performed: ${actions.map{ it.name }}."
        )
    }

    /**
     * Logs update to a harvest estimate.
     */
    fun logHarvestEstimateTileUpdate(tileID: Tile, amount: Int, plant: Plant) {
        log(
            LogLevel.INFO,
            "Harvest Estimate: Harvest estimate on tile ${tileID.id} changed to" +
                "$amount g of ${plant.type}."
        )
    }

    /**
     * Logs calculation of simulation statistics.
     */
    fun logSimulationStatsCalculated() {
        log(LogLevel.IMPORTANT, "Simulation Info: Simulation stats are calculated.")
    }

    /**
     * Logs farm harvest in simulation statistics.
     */
    fun logSimulationStatsFarmHarvest(farmID: Farm, amount: Int) {
        log(
            LogLevel.IMPORTANT,
            "Simulation Statistics: Farm ${farmID.id} collected $amount g of" +
                "harvest."
        )
    }

    /**
     * Logs plant harvest in simulation statistics.
     */
    fun logSimulationStatsPlantHarvest(plant: PlantType, amount: Int) {
        log(
            LogLevel.IMPORTANT,
            "Simulation Statistics: Total amount of $plant harvested:" +
                "$amount g."
        )
    }

    /**
     * Logs total harvest estimate remaining.
     */
    fun logSimulationStatsTotalHarvest(amount: Int) {
        log(
            LogLevel.IMPORTANT,
            "Simulation Statistics: Total harvest estimate still in" +
                "fields and plantations: $amount g."
        )
    }
}
