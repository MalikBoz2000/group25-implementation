package de.unisaarland.cs.se.selab.handlers

import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.farm.action.Task
import java.util.PriorityQueue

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
        // TODO: implement
    }

    /**
     * Get sowing plans for the given farm at a specific tick.
     */
    private fun getSowingPlans(tick: Int, farm: Farm): PriorityQueue<Task> {
        // TODO: implement
        return PriorityQueue()
    }

    /**
     * Collect all actions of a farm at a specific tick.
     */
    private fun getActionsOfFarm(tick: Int, farm: Farm): PriorityQueue<Task> {
        // TODO: implement
        return PriorityQueue()
    }

    /**
     * Merge two task queues into one priority queue.
     */
    private fun mergeLists(l1: PriorityQueue<Task>, l2: PriorityQueue<Task>): PriorityQueue<Task> {
        // TODO: implement
        return PriorityQueue()
    }
}
