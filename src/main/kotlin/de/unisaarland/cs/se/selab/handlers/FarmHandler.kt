package de.unisaarland.cs.se.selab.handlers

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
            machineHandler.tickActions(farm, allTasks)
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
        // TODO: implement
        val yearTick = Simulation.getYearTick()
        val tasks = PriorityQueue<Task>()

        for (tile in farm.tiles) {
            when (tile.category) {
                TileCategory.PLANTATION -> {
                    (tile.plant as? PlantationPlant)?.let { plantation ->
                        if (plantation.lastCut == -1 && yearTick in plantation.type.cuttingPeriod) {
                            tasks.add(
                                Task(ActionType.CUTTING, (tile.plant as PlantationPlant).type, tile, -1)
                            ) // add Cutting
                        }
                        if (plantation.lastMowed == -1 && yearTick in plantation.type.mowingPeriod) {
                            tasks.add(
                                Task(ActionType.MOWING, (tile.plant as PlantationPlant).type, tile, -1)
                            ) // add Mowing
                        }
                        if (plantation.currentHarvestEstimate != 0 && yearTick in plantation.type.harvestPeriod) {
                            tasks.add(
                                Task(ActionType.HARVESTING, (tile.plant as PlantationPlant).type, tile, -1)
                            ) // add Harvesting
                        }
                        if (tile.soilMoisture < plantation.type.requiredMoisture) {
                            tasks.add(
                                Task(ActionType.IRRIGATING, (tile.plant as PlantationPlant).type, tile, -1)
                            ) // add Irrigating
                        }
                    }
                }

                TileCategory.FIELD -> {
                    (tile.plant as? FieldPlant)?.let { field ->
                        if (field.lastWeed == -1)
                    }
                }
                else -> {
                }
            }
        }
        return PriorityQueue()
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
