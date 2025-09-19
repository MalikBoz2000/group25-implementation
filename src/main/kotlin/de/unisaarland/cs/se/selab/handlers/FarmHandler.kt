package de.unisaarland.cs.se.selab.handlers

import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.core.Simulation
import de.unisaarland.cs.se.selab.enums.ActionType
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.farm.action.Task
import de.unisaarland.cs.se.selab.tile.FieldPlant
import de.unisaarland.cs.se.selab.tile.PlantationPlant
import java.util.PriorityQueue
import kotlin.collections.get

/**
 * farm handler schedules all farms
 */
class FarmHandler(
    private val farmsById: MutableMap<Int, Farm>,
    private val machineHandler: MachineHandler
) {

    /**
     * Perform scheduled actions for all farms at the given simulation tick.
     */
    fun performFarmActions(simulationTick: Int) {
        for (farm in farmsById.values) {
            val sowingPlans = getSowingPlans(simulationTick, farm)
            val otherTasks = getActionsOfFarm(simulationTick, farm)
            val allTasks = mergeLists(sowingPlans, otherTasks)
            Logger.logFarm(farm)
            machineHandler.tickActions(farm, allTasks, simulationTick)
            Logger.logFarmFinished(farm)
        }
    }

    /**
     * Get sowing plans for the given farm at a specific tick and make a priority queue.
     */
    fun getSowingPlans(tick: Int, farm: Farm): PriorityQueue<Task> {
        val yearTick = Simulation.getYearTick()
        val tasks = PriorityQueue<Task>()

        val tickSowingPlans = farm.sowingPlans[tick] ?: return tasks // if null return empty queue

        for (plan in tickSowingPlans) {
            val sowingPeriod = plan.plant.sowingPeriod // from plantType smart enum
            if (yearTick in sowingPeriod) {
                for (tile in plan.fields) {
                    val isfield = tile.plant as? FieldPlant ?: continue
                    if (isfield.fallowUntil <= tick) continue
                    tasks.add(
                        Task(
                            actionType = ActionType.SOWING,
                            plantType = plan.plant,
                            tile = tile,
                            sowingPlan = plan.id
                        )
                    )
                }
            }
        }
        return tasks
    }

    /**
     * Collect all actions of a farm at a specific tick.
     */
    private fun getActionsOfFarm(tick: Int, farm: Farm): PriorityQueue<Task> {
        val yearTick = Simulation.getYearTick()
        val tasks = PriorityQueue<Task>()

        for (tile in farm.tiles) {
            when (tile.category) {
                TileCategory.PLANTATION -> {
                    (tile.plant as? PlantationPlant)?.let { plantation ->
                        if (plantation.lastCut == -1 && yearTick in plantation.type.cuttingPeriod) {
                            tasks.add(
                                Task(ActionType.CUTTING, plantation.type, tile, -1)
                            ) // add Cutting
                        }
                        if (plantation.lastMowed == -1 && yearTick in plantation.type.mowingPeriod) {
                            tasks.add(
                                Task(ActionType.MOWING, plantation.type, tile, -1)
                            ) // add Mowing
                        }
                        if (plantation.currentHarvestEstimate != 0 && yearTick in plantation.type.harvestPeriod) {
                            tasks.add(
                                Task(ActionType.HARVESTING, plantation.type, tile, -1)
                            ) // add Harvesting
                        }
                        if (tile.soilMoisture < plantation.type.requiredMoisture) {
                            tasks.add(
                                Task(ActionType.IRRIGATING, plantation.type, tile, -1)
                            ) // add Irrigating
                        }
                    }
                }

                TileCategory.FIELD -> {
                    (tile.plant as? FieldPlant)?.let { field ->
                        if (field.currentHarvestEstimate != 0 && yearTick in field.type.harvestPeriod) {
                            tasks.add(Task(ActionType.HARVESTING, (tile.plant as FieldPlant).type, tile, -1))
                        } // add Harvesting
                        if (tile.soilMoisture < field.type.requiredMoisture) {
                            tasks.add(
                                Task(ActionType.IRRIGATING, (tile.plant as FieldPlant).type, tile, -1)
                            ) // add Irrigating
                        }
                        if (field.lastSowed != -1) {
                            val tickSinceSowing = tick - field.lastSowed
                            if (tickSinceSowing in field.type.mowingPeriod) { // change to weedAfter
                                tasks.add(Task(ActionType.WEEDING, field.type, tile, -1))
                            }
                        }
                    } // add Weeding
                }
                else -> {
                    continue
                }
            }
        }
        return tasks
    }

    /**
     * Merge two task queues into one priority queue.
     */
    private fun mergeLists(l1: PriorityQueue<Task>, l2: PriorityQueue<Task>): PriorityQueue<Task> {
        val merged = PriorityQueue<Task>()
        merged.addAll(l1)
        merged.addAll(l2)
        return merged
    }
}
