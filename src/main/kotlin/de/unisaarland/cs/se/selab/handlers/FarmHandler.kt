package de.unisaarland.cs.se.selab.handlers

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
    private fun getSowingPlans(tick: Int, farm: Farm): MutableList<Task> {
        // TODO: implement
        return mutableListOf()
    }

    /**
     * Collect all actions of a farm at a specific tick.
     */
    private fun getActionsOfFarm(tick: Int, farm: Farm): MutableList<Task> {
        // TODO: implement
        return mutableListOf()
    }

    /**
     * Merge two task queues into one priority queue.
     */
    private fun mergeLists(l1: MutableList<Task>, l2: MutableList<Task>): MutableList<Task> {
        // TODO: implement
        return mutableListOf()
    }
}

