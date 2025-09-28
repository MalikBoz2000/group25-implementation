package de.unisaarland.cs.se.selab.core

import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.handlers.CloudHandler
import de.unisaarland.cs.se.selab.handlers.EnvironmentHandler
import de.unisaarland.cs.se.selab.handlers.FarmHandler
import de.unisaarland.cs.se.selab.handlers.HarvestHandler
import de.unisaarland.cs.se.selab.handlers.IncidentHandler
import de.unisaarland.cs.se.selab.handlers.MachineHandler
import de.unisaarland.cs.se.selab.parser.SimulationData

/**
 * The main simulation class that runs every aspect of the simulation.
 *
 * @property data The simulation data containing all necessary information.
 * @property maxTicks The maximum number of ticks the simulation will run.
 * @property startYearTick The starting tick of the year for the simulation.
 */
class Simulation(
    private val data: SimulationData,
    private val maxTicks: Int,
    private val startYearTick: Int
) {
    val environmentHandler: EnvironmentHandler = EnvironmentHandler(data.tilesById)
    val incidentHandler: IncidentHandler = IncidentHandler(data.incidentsByTick)
    val cloudHandler: CloudHandler = CloudHandler(data.cloudsById)
    val pathFinder: PathFinder = PathFinder(data.tilesByCoordinates)
    val machineHandler: MachineHandler = MachineHandler(pathFinder)
    val farmHandler: FarmHandler = FarmHandler(data.farmsById, machineHandler)
    val harvestHandler: HarvestHandler = HarvestHandler(data.tilesById)

    init {
        Companion.simulationTick = 0
        Companion.startYearTick = startYearTick
    }

    /**
     * Companion object to hold static members and methods related to the Simulation class.
     */
    companion object {
        private var simulationTick: Int = 0
        var startYearTick: Int = 0

        /**
         * Returns the current year tick of the simulation.
         *
         * @return The current year tick (1-24).
         */
        fun getYearTick(): Int {
            return (simulationTick + startYearTick - 1) % Config.TOTAL_YEAR_TICKS + 1
        }
    }

    /**
     * Runs the simulation for the specified number of ticks in [maxTicks].
     */
    fun run() {
        Logger.logSimulationStart(getYearTick())
        if (getYearTick() <= Config.NOV_FN1) {
            harvestHandler.applySimStartPlantationPenalities()
        }

        while (simulationTick < maxTicks) {
            Logger.logSimulationTick(simulationTick, getYearTick())

//            harvestHandler.recordPreviousHarvest(data.tilesById.values.toList())
            environmentHandler.resetPlantationHarvest()
            environmentHandler.reduceMoistureAll()
            environmentHandler.updateSunlight()

            cloudHandler.updateClouds()

            farmHandler.performFarmActions(simulationTick)

            incidentHandler.executeIncident(simulationTick)

            harvestHandler.printMissedActionsAndHarvestEstimate(simulationTick)

            simulationTick++
        }

        Logger.logSimulationEnded(simulationTick)
    }

    /**
     * Prints the end statistics of the simulation.
     */
    fun printEndStats() {
        Logger.logSimulationStatsCalculated()

        val totalHarvestsByPlant = data.farmsById.values
            .flatMap { farm ->
                farm.harvestStorage.asSequence() +
                    farm.machines.asSequence().flatMap { it.carriedHarvest.asSequence() }
            }
            .groupingBy { it.key }
            .fold(0) { acc, e -> acc + e.value }
            .toMutableMap()

        data.farmsById.values.forEach { farm ->
            val total = (
                farm.harvestStorage.entries + farm.machines.flatMap { machine ->
                    machine.carriedHarvest.entries
                }
                )
                .groupingBy { entry -> entry.key }
                .fold(0) { acc, entry -> acc + entry.value }
                .toMutableMap()

            Logger.logSimulationStatsFarmHarvest(farm, total.values.sum())
        }

        PlantType.entries.forEach {
            Logger.logSimulationStatsPlantHarvest(it, totalHarvestsByPlant[it] ?: 0)
        }

        val totalMissingHarvest = data.tilesById.values
            .filter {
                val isFieldOrPlantation = it.category == TileCategory.FIELD || it.category == TileCategory.PLANTATION
                it.plant != null && isFieldOrPlantation
            }
            .mapNotNull { it.plant?.currentHarvestEstimate }
            .sum()
        Logger.logSimulationStatsTotalHarvest(totalMissingHarvest)
    }
}
