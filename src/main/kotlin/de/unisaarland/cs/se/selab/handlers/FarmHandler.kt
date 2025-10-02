package de.unisaarland.cs.se.selab.handlers

import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.core.Simulation
import de.unisaarland.cs.se.selab.enums.ActionType
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.farm.SowingPlan
import de.unisaarland.cs.se.selab.farm.action.Task
import de.unisaarland.cs.se.selab.tile.FieldPlant
import de.unisaarland.cs.se.selab.tile.PlantationPlant
import de.unisaarland.cs.se.selab.tile.Tile

/**
 * farm handler is used to get the sowing plans and actions of each farm
 */
class FarmHandler(
    private val farmsById: MutableMap<Int, Farm>,
    private val machineHandler: MachineHandler
) {
    private fun harvestLateLength(pt: PlantType): Int = when (pt) {
        PlantType.POTATO, PlantType.PUMPKIN -> 0
        PlantType.WHEAT, PlantType.OAT -> 2
        PlantType.GRAPE -> 3
        PlantType.APPLE, PlantType.ALMOND, PlantType.CHERRY -> 1
    }

    /**
     * public method called by the Simulation class to do all the required actions of the farm in the given tick
     * @param simulationTick uses the current simulation tick to get the actions and sowing plans of farm
     * using helper method respectively
     */
    fun performFarmActions(simulationTick: Int) {
        val farms = farmsById.values.sortedBy { it.id }
        for (farm in farms) {
            val sowingPlans = getSowingPlans(simulationTick, farm)
            val otherTasks = getActionsOfFarm(simulationTick, farm)
            val allTasks = mergeLists(sowingPlans, otherTasks)
            val sowingPlansById = farm.sowingPlans.values
                .flatMap { it }
                .filter { it.tick <= simulationTick }
                .map { it.id }

            Logger.logFarm(farm)
            Logger.logFarmSowingPlans(farm, sowingPlansById)
            machineHandler.tickActions(farm, allTasks, simulationTick)
            Logger.logFarmFinished(farm)
        }
    }

    /**
     * Helper method to get sowing plans for the given farm at a specific tick and make a priority queue.
     * @param tick is the simulation tick passed by the performFarmActions method
     * @param farm is the farm instance of which to get the active plans
     */
    private fun getSowingPlans(tick: Int, farm: Farm): MutableList<Task> {
        val yearTick = Simulation.getYearTick()
        val tasks = mutableListOf<Task>()
        // get active plans:= all plans till the current tick
        val allSowingPlans = (0..tick)
            .flatMap { currentTick -> farm.sowingPlans[currentTick].orEmpty() }
        // val tickSowingPlans = farm.sowingPlans[tick] ?: return tasks // if null return empty queue

        for (plan in allSowingPlans) {
            val sowingPeriod = plan.plant.periods.sowing // from plantType smart enum
            if (sowingPeriod.isEmpty()) continue
            val sowingStart = sowingPeriod.min()
            val sowingEnd = sowingPeriod.max()
            if (yearTick in sowingStart..(sowingEnd + 2)) { // checks upto 2 ticks after period
                addSowingPlanToTask(plan, tick, tasks)
            }
        }
        return tasks
    }

    /**
     * Collect all actions of a farm at a specific tick.
     * @param tick current simulation tick
     * @param farm is the farm instance of which to get the necessary actions
     */
    private fun getActionsOfFarm(tick: Int, farm: Farm): MutableList<Task> {
        val yearTick = Simulation.getYearTick()
        val tasks = mutableListOf<Task>()

        for (tile in farm.tiles) {
            when (tile.category) {
                TileCategory.PLANTATION -> tasks.addAll(getPlantationTasks(tile, yearTick, tick))
                TileCategory.FIELD -> tasks.addAll(getFieldTasks(tile, yearTick, tick))
                else -> {}
            }
        }
        return tasks
    }

    /**
     * Merge two task queues into one priority queue (PQ).
     * @param l1: first list
     * @param l2: second list
     */
    private fun mergeLists(l1: MutableList<Task>, l2: MutableList<Task>): MutableList<Task> {
        val merged = mutableListOf<Task>()
        merged.addAll(l1)
        merged.addAll(l2)
        return merged
    }

    // Helper functions cuz Detekt no likey too complex functions

    // getFarmAction Helper
    /**
     * Collect all Plantation Plant actions of a farm at a specific tick
     * @param tile: the Plantation Tile
     * @param yearTick: the corresponding year tick of the simulationTick
     * @param simulationTick: the current simulation tick
     */
    private fun getPlantationTasks(tile: Tile, yearTick: Int, simulationTick: Int): MutableList<Task> {
        val tasks = mutableListOf<Task>()
        val plantation = tile.plant as? PlantationPlant ?: return tasks // plantation plant should exist
        // if plantation is disabled due to drought return empty queue
        if (plantation.disabled) return tasks
        if (tile.soilMoisture < plantation.type.requiredMoisture) {
            tasks.add(
                Task(ActionType.IRRIGATING, plantation.type, tile)
            ) // add Irrigating
        }
        if (plantation.dead) return tasks
        if (plantation.lastCut == -1 && yearTick in plantation.type.periods.cutting) {
            tasks.add(
                Task(ActionType.CUTTING, plantation.type, tile)
            ) // add Cutting
        }
        val alreadyMowed = plantation.lastMowed == simulationTick
        if (!alreadyMowed && yearTick in plantation.type.periods.mowing) { // removed lastMowed = -1 check
            tasks.add(
                Task(ActionType.MOWING, plantation.type, tile)
            ) // add Mowing
        }

        if (
            plantation.currentHarvestEstimate != 0 &&
            isInHarvestOrLate(yearTick, plantation.type, plantation.type.periods.harvest)
        ) {
            tasks.add(Task(ActionType.HARVESTING, plantation.type, tile))
        }

        return tasks
    }

    /**
     * Collect all Field Plant actions of a farm at a specific tick
     * @param tile: the Field Tile
     * @param yearTick: the corresponding year tick of the simulationTick
     * @param tick: the current simulation tick
     */
    private fun getFieldTasks(tile: Tile, yearTick: Int, tick: Int): MutableList<Task> {
        val tasks = mutableListOf<Task>()
        val field = tile.plant as? FieldPlant ?: return tasks
        // check if a field is disabled due to drought
        val stillFallow = tick <= tile.fallowUntil
        if (stillFallow) return tasks // extra check if it died by moisture zero
        // continue otherwise
        if (
            field.currentHarvestEstimate != 0 &&
            isInHarvestOrLate(yearTick, field.type, field.type.periods.harvest)
        ) {
            tasks.add(Task(ActionType.HARVESTING, field.type, tile))
        } // add Harvesting
        if (tile.soilMoisture < field.type.requiredMoisture) {
            tasks.add(
                Task(ActionType.IRRIGATING, field.type, tile)
            ) // add Irrigating
        }
        if (field.lastSowed != -1) {
            val tickSinceSowing = tick - field.lastSowed
            if (tickSinceSowing in field.type.weedAfter) {
                tasks.add(Task(ActionType.WEEDING, field.type, tile))
            }
        }
        return tasks
    }

    private fun isInHarvestOrLate(
        yearTick: Int,
        pt: PlantType,
        harvestTicks: Iterable<Int> // works with Set, List, IntRange.toList(), etc.
    ): Boolean {
        val preferred = harvestTicks.toSet()
        if (yearTick in preferred) return true

        val lateLen = harvestLateLength(pt)
        if (lateLen == 0 || preferred.isEmpty()) return false

        val lastPreferred = preferred.maxOrNull() ?: return false // latest preferred tick
        val lateWindow = (lastPreferred + 1)..(lastPreferred + lateLen)
        return yearTick in lateWindow
    }

    // getSowingPlans Helper
    /**
     * Helper method for the helper method to add the sowing plan to the PQ if restrictions are met
     * @param plan: the Plantation Tile
     * @param SowingPlan: instance of sowing plan to add
     * @param tasks: the PQ to add the action to
     */
    private fun addSowingPlanToTask(plan: SowingPlan, tick: Int, tasks: MutableList<Task>) {
        for (tile in plan.fields) {
            if (tile.category != TileCategory.FIELD) continue
            if (
                tile.possiblePlants?.contains(plan.plant) == false || // plantType is in possiblePlants
                tile.plant != null || // another plant is already planted
                tick <= tile.fallowUntil // fallowing period is not over
            ) {
                continue
            }
            tasks +=
                Task(
                    actionType = ActionType.SOWING,
                    plantType = plan.plant,
                    tile = tile,
                    sowingPlanTick = plan.tick,
                    sowingPlanId = plan.id
                )
        }
    }
}
