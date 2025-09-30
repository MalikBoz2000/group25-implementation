package de.unisaarland.cs.se.selab.core

import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.core.Config.HARVEST_ALMOND_DAMAGE
import de.unisaarland.cs.se.selab.core.Config.HARVEST_APPLE_DAMAGE
import de.unisaarland.cs.se.selab.core.Config.HARVEST_CHERRY_DAMAGE
import de.unisaarland.cs.se.selab.core.Config.HARVEST_GRAPE_DAMAGE
import de.unisaarland.cs.se.selab.core.Config.JUL_FN2
import de.unisaarland.cs.se.selab.core.Config.OCT_FN1
import de.unisaarland.cs.se.selab.core.Config.SEP_FN1
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.handlers.CloudHandler
import de.unisaarland.cs.se.selab.handlers.EnvironmentHandler
import de.unisaarland.cs.se.selab.handlers.FarmHandler
import de.unisaarland.cs.se.selab.handlers.HarvestHandler
import de.unisaarland.cs.se.selab.handlers.IncidentHandler
import de.unisaarland.cs.se.selab.handlers.MachineHandler
import de.unisaarland.cs.se.selab.parser.SimulationData
import de.unisaarland.cs.se.selab.tile.PlantationPlant
import de.unisaarland.cs.se.selab.tile.Tile
import kotlin.math.floor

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
    private var startYearTick: Int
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

        /**
         * Sets the starting year tick for the simulation.
         * Mainly used for testing purposes.
         *
         * @param tick The starting year tick to set (1-24).
         */
        fun startYearTick(tick: Int) {
            startYearTick = tick
        }
    }

    /**
     * Runs the simulation for the specified number of ticks in [maxTicks].
     */
    fun run() {
        Logger.logSimulationStart(getYearTick())
        if (getYearTick() < Config.NOV_FN1) {
            applyPlantationLateHarvestPenaltiesAtStart(data.tilesById.values, Companion.startYearTick)
        }

        while (simulationTick < maxTicks) {
            Logger.logSimulationTick(simulationTick, getYearTick())

//            harvestHandler.recordPreviousHarvest(data.tilesById.values.toList())
            environmentHandler.resetPlantationHarvest()
            environmentHandler.updateSunlight()
            environmentHandler.reduceMoistureAll()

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

        // Spec: print farms in ascending farm id
        data.farmsById.values
            .sortedBy { it.id }
            .forEach { farm ->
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

        // Spec: print plants in the mandated order
        val mandatedOrder = listOf(
            PlantType.POTATO,
            PlantType.WHEAT,
            PlantType.OAT,
            PlantType.PUMPKIN,
            PlantType.APPLE,
            PlantType.GRAPE,
            PlantType.ALMOND,
            PlantType.CHERRY
        )
        mandatedOrder.forEach {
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

    // funcitons related to plantation reset

    private fun applyPlantationLateHarvestPenaltiesAtStart(
        tiles: Iterable<Tile>,
        startYearTick: Int
    ) {
        tiles.forEach { applyPenaltyIfNeeded(it, startYearTick) }
    }

// ---------- Small helpers; each does one thing ----------

    private fun applyPenaltyIfNeeded(tile: Tile, startYearTick: Int) {
        val plant = eligiblePlant(tile) ?: return

        val lastPreferred = lastPreferredTick(plant.type) ?: return
        val rawLate = rawLateTicks(startYearTick, lastPreferred)

        if (rawLate <= 0) return

        plant.currentHarvestEstimate =
            computePenalizedEstimate(plant.type, plant.currentHarvestEstimate, rawLate)
    }

    private fun eligiblePlant(tile: Tile): PlantationPlant? {
        if (tile.category != TileCategory.PLANTATION) return null
        val p = tile.plant as? PlantationPlant ?: return null
        if (p.disabled || p.dead) return null
        if (p.currentHarvestEstimate <= 0) return null
        return p
    }

    /**
     * Last tick in the *preferred* harvest window for each plantation plant.
     */
    private fun lastPreferredTick(pt: PlantType): Int? = when (pt) {
        PlantType.APPLE -> OCT_FN1
        PlantType.ALMOND -> OCT_FN1
        PlantType.CHERRY -> JUL_FN2
        PlantType.GRAPE -> SEP_FN1
        else -> null
    }

    /**
     * Number of *late* ticks that should already have hit by the time we start at startYearTick.
     */
    private fun rawLateTicks(startYearTick: Int, lastPreferred: Int): Int {
        val late = startYearTick - lastPreferred
        return if (late > 0) late else 0
    }

    private data class LateRule(
        val maxLateTicks: Int,
        val factorForLateCount: (Int) -> Double
    )

    /**
     * Late windows and single-step factors:
     * - APPLE: 1 late tick → 0.5; later → 0
     * - ALMOND: 1 late tick → 0.9; later → 0
     * - CHERRY: 1 late tick → 0.3; later → 0
     * - GRAPE: up to 3 late ticks, each −5%
     */
    private fun lateRuleFor(pt: PlantType): LateRule? = when (pt) {
        PlantType.APPLE -> LateRule(1) { n -> if (n == 0) 1.0 else HARVEST_APPLE_DAMAGE } // e.g., 0.5
        PlantType.ALMOND -> LateRule(1) { n -> if (n == 0) 1.0 else HARVEST_ALMOND_DAMAGE } // e.g., 0.9
        PlantType.CHERRY -> LateRule(1) { n -> if (n == 0) 1.0 else HARVEST_CHERRY_DAMAGE } // e.g., 0.3
        PlantType.GRAPE -> LateRule(3) { _ -> 1.0 } // handled stepwise below
        else -> null
    }

    private fun computePenalizedEstimate(
        pt: PlantType,
        initialEstimate: Int,
        rawLate: Int
    ): Int {
        val rule = lateRuleFor(pt) ?: return initialEstimate
        val cappedLate = rawLate.coerceAtMost(rule.maxLateTicks)

        return when (pt) {
            // Single-step late factors; if too late beyond window -> 0
            PlantType.APPLE, PlantType.ALMOND, PlantType.CHERRY -> {
                if (rawLate > rule.maxLateTicks) {
                    0
                } else {
                    val factor = rule.factorForLateCount(cappedLate)
                    floor(initialEstimate * factor).toInt().coerceAtLeast(0)
                }
            }

            // GRAPE: stepwise 0.95 with rounding each step; up to 3 ticks
            PlantType.GRAPE -> {
                var estimate = initialEstimate
                repeat(cappedLate) {
                    // multiply by 0.95 and round down each step
                    estimate = (estimate * HARVEST_GRAPE_DAMAGE).toInt()
                }
                estimate.coerceAtLeast(0)
            }

            else -> {
                initialEstimate
            }
        }
    }
}
