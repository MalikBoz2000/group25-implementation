package de.unisaarland.cs.se.selab
import de.unisaarland.cs.se.selab.enums.ActionType
import de.unisaarland.cs.se.selab.enums.LogLevel
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.environment.Cloud
import de.unisaarland.cs.se.selab.environment.incident.Incident
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.farm.Machine
import de.unisaarland.cs.se.selab.tile.Plant
import de.unisaarland.cs.se.selab.tile.Tile
import java.io.PrintWriter

/**
 * Logger responsible for logging events during the simulation.
 */
object Logger {
    private var logLevel: LogLevel = LogLevel.INFO
    private var writer: PrintWriter? = null

    /**
     * Initializes the logger with a PrintWriter and log level.
     *
     * @param printWriter The PrintWriter to write logs to.
     * @param level The log level to filter logs.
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
     * Logs the help message for required and optional parameters.
     */

    fun logHelp() {
        log(
            LogLevel.INFO,
            """
            Required parameters: 
            --map <path>                Path to the map file
            --farms <path>              Path to the farms file
            --scenario <path>           Path to the scenario file
            --max_ticks <amount>            Maximum number of ticks to simulate (1-1000)
            --log_level <level>          Log level (INFO, DEBUG, IMPORTANT)
            --out <path>                Path to the output file
            
            Optional parameters:
            --start_year_tick <year>    Start year tick (default: 1)
            --help                      Show this help message
            """.trimIndent()
        )
    }

    /**
     * Logs a valid initialization of a file.
     *
     * @param filename The name of the file that was successfully parsed and validated.
     */
    fun logInitializeInfoValid(filename: String) {
        log(LogLevel.INFO, "Initialization Info: $filename successfully parsed and validated.")
    }

    /**
     * Logs an invalid initialization of a file.
     *
     * @param filename The name of the file that failed to parse or validate.
     */
    fun logInitializeInfoInvalid(filename: String) {
        log(LogLevel.IMPORTANT, "Initialization Info: $filename is invalid.")
    }

    /**
     * Logs the start of the simulation.
     *
     * @param yearTick The year tick at which the simulation starts.
     */
    fun logSimulationStart(yearTick: Int) {
        log(LogLevel.INFO, "Simulation Info: Simulation started at tick $yearTick within the year.")
    }

    /**
     * Logs the end of the simulation.
     *
     * @param tick The tick at which the simulation ended.
     */
    fun logSimulationEnded(tick: Int) {
        log(LogLevel.IMPORTANT, "Simulation Info: Simulation ended at tick $tick.")
    }

    /**
     * Logs the start of a simulation tick.
     *
     * @param tick The current simulation tick.
     * @param yearTick The year tick within the year.
     */
    fun logSimulationTick(tick: Int, yearTick: Int) {
        log(LogLevel.INFO, "Simulation Info: Tick $tick started at tick $yearTick within the year.")
    }

    /**
     * Logs the number of field and plantation tiles if the moisture is below minimum.
     *
     * @param amountField The number of field tiles below minimum soil moisture.
     * @param amountPlantation The number of plantation tiles below minimum soil moisture.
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
     *
     * @param cloud The cloud that rained.
     * @param tile The tile that received the rain.
     */
    fun logCloudRain(cloud: Cloud, tile: Tile, amount: Int) {
        log(LogLevel.IMPORTANT, "Cloud Rain: Cloud ${cloud.id} on tile ${tile.id} rained down $amount L water.")
    }

    /**
     * Logs the movement of the cloud from one tile to another.
     *
     * @param cloud The cloud that moved.
     * @param amountFluid The amount of fluid the cloud carries.
     * @param startTile The tile the cloud moved from.
     * @param endTile The tile the cloud moved to.
     */
    fun logCloudMovement(cloud: Cloud, amountFluid: Int, startTile: Tile, endTile: Tile) {
        log(
            LogLevel.INFO,
            "Cloud Movement: Cloud ${cloud.id} with $amountFluid L water moved " +
                "from tile ${startTile.id} to tile ${endTile.id}."
        )
    }

    /**
     * Logs the update in Sunlight caused by a cloud.
     *
     * @param tile The tile where the cloud is located.
     * @param amountSunlight The amount of sunlight on that tile.
     */
    fun logCloudMovementSunlight(tile: Tile, amountSunlight: Int) {
        log(
            LogLevel.DEBUG,
            "Cloud Movement: On tile ${tile.id}, the amount of sunlight is " +
                "$amountSunlight."
        )
    }

    /**
     * Logs merging of the clouds.
     *
     * @param cloudFromTile The cloud that is moving from its tile.
     * @param cloudMovingToTile The cloud that is on the tile where the other cloud is moving to.
     * @param cloudNew The new cloud formed after the union.
     * @param amount The total amount of water in the new cloud.
     * @param duration The duration of the new cloud.
     * @param tile The tile where the clouds united.
     */
    fun logCloudUnion(
        cloudFromTile: Cloud,
        cloudMovingToTile: Cloud,
        cloudNew: Cloud,
        amount: Int,
        duration: Int,
        tile: Tile
    ) {
        log(
            LogLevel.IMPORTANT,
            "Cloud Union: Clouds ${cloudFromTile.id} and " +
                "${cloudMovingToTile.id} united to cloud ${cloudNew.id} with $amount L water " +
                "and duration $duration on tile ${tile.id}."
        )
    }

    /**
     * Logs when the cloud gets stuck.
     *
     * @param cloud The cloud that got stuck.
     * @param tile The tile where the cloud got stuck.
     */
    fun logCloudStuck(cloud: Cloud, tile: Tile) {
        log(LogLevel.INFO, "Cloud Dissipation: Cloud ${cloud.id} got stuck on tile ${tile.id}.")
    }

    /**
     * Logs the dissipation of a cloud.
     *
     * @param cloud The cloud that dissipated.
     * @param tile The tile where the cloud dissipated.
     */
    fun logDissipation(cloud: Cloud, tile: Tile) {
        log(LogLevel.INFO, "Cloud Dissipation: Cloud ${cloud.id} dissipates on tile ${tile.id}.")
    }

    /**
     * Logs cloud position and sunlight
     *
     * @param cloud The cloud whose position is being logged.
     * @param tile The tile where the cloud is located.
     * @param amountSunlight The amount of sunlight on that tile.
     */
    fun logCloudPosition(cloud: Cloud, tile: Tile, amountSunlight: Int) {
        log(
            LogLevel.DEBUG,
            "Cloud Position: Cloud ${cloud.id} is on tile ${tile.id}, where the " +
                "amount of sunlight is $amountSunlight."
        )
    }

    /**
     * Logs when a farm starts its action.
     *
     * @param farm The farm that is starting its actions.
     */
    fun logFarm(farm: Farm) {
        log(LogLevel.IMPORTANT, "Farm: Farm ${farm.id} starts its actions.")
    }

    /**
     * Logs a farm's sowing plans.
     *
     * @param farm The farm whose sowing plans are being logged.
     * @param sowingPlanIDs The sowing plans the farm intends to pursue.
     */
    fun logFarmSowingPlans(farm: Farm, sowingPlanIDs: List<Int>) {
        log(
            LogLevel.DEBUG,
            "Farm: Farm ${farm.id} has the following active sowing plans it " +
                "intends to pursue in this tick: ${sowingPlanIDs.sorted().joinToString(",") }."
        )
    }

    /**
     * Logs a farm machine performing an action.
     *
     * @param machine The machine performing the action.
     * @param actionType The type of action being performed.
     * @param tile The tile on which the action is performed.
     * @param duration The duration of the action in days.
     */
    fun logFarmAction(machine: Machine, actionType: ActionType, tile: Tile, duration: Int) {
        log(
            LogLevel.IMPORTANT,
            "Farm Action: Machine ${machine.id} performs $actionType on " +
                "tile ${tile.id} for $duration days."
        )
    }

    /**
     * Logs sowing performed by a machine.
     *
     * @param machine The machine that performed the sowing.
     * @param plantType The type of plant that was sowed.
     * @param sowingPlanID The ID of the sowing plan according to which the
     */
    fun logFarmSowing(machine: Machine, plantType: PlantType, sowingPlanID: Int) {
        log(
            LogLevel.IMPORTANT,
            "Farm Sowing: Machine ${machine.id} has sowed $plantType according " +
                "to sowing plan $sowingPlanID."
        )
    }

    /**
     * Logs harvest collected by a machine.
     *
     * @param machine The machine that collected the harvest.
     * @param amount The amount of harvest collected in grams.
     * @param plant The type of plant that was harvested.
     */
    fun logFarmHarvest(machine: Machine, amount: Int, plant: Plant) {
        log(
            LogLevel.IMPORTANT,
            "Farm Harvest: Machine ${machine.id} has collected $amount g of " +
                "${plant.type} harvest."
        )
    }

    /**
     * Logs a machine returning to the shed.
     *
     * @param machine The machine that is returning to the shed.
     * @param tile The tile where the shed is located.
     */
    fun logFarmMachineToShed(machine: Machine, tile: Tile) {
        log(
            LogLevel.IMPORTANT,
            "Farm Machine: Machine ${machine.id} is finished and returns to " +
                "the shed at ${tile.id}."
        )
    }

    /**
     * Logs when a machine fails to return to the shed.
     *
     * @param machine The machine that failed to return.
     */
    fun logFarmMachineFailedToReturn(machine: Machine) {
        log(
            LogLevel.IMPORTANT,
            "Farm Machine: Machine ${machine.id} is finished but failed to " +
                "return."
        ) // not in logger
    }

    /**
     * Logs unloading of harvest into the shed.
     *
     * @param machine The machine that is unloading the harvest.
     * @param amount The amount of harvest being unloaded in grams.
     * @param plantType The type of plant being unloaded.
     */
    fun logFarmMachineUnloadInShed(machine: Machine, amount: Int, plantType: PlantType) {
        log(
            LogLevel.IMPORTANT,
            "Farm Machine: Machine ${machine.id} unloads $amount g of " +
                "$plantType harvest in the shed."
        )
    }

    /**
     * Logs farm finishing actions.
     *
     * @param farm The farm that has finished its actions.
     */
    fun logFarmFinished(farm: Farm) {
        log(LogLevel.IMPORTANT, "Farm: Farm ${farm.id} finished its actions.")
    }

    /**
     * Logs an incident affecting tiles.
     *
     * @param incident The incident that occurred.
     * @param tiles The list of tiles affected by the incident.
     */
    fun logIncident(incident: Incident, tiles: MutableList<Tile>) {
        val formattedIDs = tiles.map { it.id }.sorted().joinToString(",")
        log(
            LogLevel.IMPORTANT,
            "Incident: Incident ${incident.id()} of type ${incident.incidentType()} " +
                "happened and affected tiles $formattedIDs."
        )
    }

    /**
     * Logs incomplete harvest estimate actions.
     *
     * @param tile The tile where actions were not completed.
     * @param actions The list of actions that were not performed.
     */
    fun logHarvestEstimateActionsIncomplete(tile: Tile, actions: MutableList<ActionType>) {
        log(
            LogLevel.DEBUG,
            "Harvest Estimate: Required actions on tile ${tile.id} were not " +
                "performed: ${actions.joinToString(", ") { it.name }}."
        )
    }

    /**
     * Logs update to a harvest estimate.
     *
     * @param tile The tile where the harvest estimate was updated.
     * @param amount The new estimated amount of harvest in grams.
     * @param plant The type of plant associated with the harvest estimate.
     */
    fun logHarvestEstimateTileUpdate(tile: Tile, amount: Int, plant: Plant) {
        log(
            LogLevel.INFO,
            "Harvest Estimate: Harvest estimate on tile ${tile.id} changed to " +
                "$amount g of ${plant.type}."
        )
    }

    /**
     * Logs calculation of simulation statistics.
     */
    fun logSimulationStatsCalculated() {
        log(LogLevel.IMPORTANT, "Simulation Info: Simulation statistics are calculated.")
    }

    /**
     * Logs farm harvest in simulation statistics.
     *
     * @param farm The farm that collected the harvest.
     * @param amount The amount of harvest collected in grams.
     */
    fun logSimulationStatsFarmHarvest(farm: Farm, amount: Int) {
        log(
            LogLevel.IMPORTANT,
            "Simulation Statistics: Farm ${farm.id} collected $amount g of " +
                "harvest."
        )
    }

    /**
     * Logs plant harvest in simulation statistics.
     *
     * @param plant The type of plant that was harvested.
     * @param amount The amount of harvest collected in grams.
     */
    fun logSimulationStatsPlantHarvest(plant: PlantType, amount: Int) {
        log(
            LogLevel.IMPORTANT,
            "Simulation Statistics: Total amount of $plant harvested:" +
                " $amount g."
        )
    }

    /**
     * Logs total harvest estimate remaining.
     *
     * @param amount The total estimated amount of harvest still in fields and plantations in grams.
     */
    fun logSimulationStatsTotalHarvest(amount: Int) {
        log(
            LogLevel.IMPORTANT,
            "Simulation Statistics: Total harvest estimate still in " +
                "fields and plantations: $amount g."
        )
    }
}
