package de.unisaarland.cs.se.selab.core

import de.unisaarland.cs.se.selab.Logger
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

        while (simulationTick < maxTicks) {
            Logger.logSimulationTick(simulationTick, getYearTick())

            simulationTick++
        }
    }

    /**
     * Returns the current simulation tick.
     *
     * @return The current simulation tick.
     */
    fun currentTick(): Int {
        return simulationTick
    }

    /**
     * Sets the current simulation tick to the specified value.
     *
     * @param tick The tick value to set as the current simulation tick.
     */
    fun currentTick(tick: Int) = { simulationTick = tick }

    /**
     * Prints the end statistics of the simulation.
     */
    fun printEndStats() {
        Logger.logSimulationEnded(simulationTick)
    }
}
