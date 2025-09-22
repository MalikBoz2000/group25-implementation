package de.unisaarland.cs.se.selab.handlers

import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.core.Config.DAYS_IN_TICK
import de.unisaarland.cs.se.selab.core.PathFinder
import de.unisaarland.cs.se.selab.enums.ActionType
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.farm.Machine
import de.unisaarland.cs.se.selab.farm.action.Action
import de.unisaarland.cs.se.selab.farm.action.Cutting
import de.unisaarland.cs.se.selab.farm.action.Harvesting
import de.unisaarland.cs.se.selab.farm.action.Irrigating
import de.unisaarland.cs.se.selab.farm.action.Mowing
import de.unisaarland.cs.se.selab.farm.action.Sowing
import de.unisaarland.cs.se.selab.farm.action.Task
import de.unisaarland.cs.se.selab.farm.action.Weeding
import de.unisaarland.cs.se.selab.tile.Tile
import java.util.PriorityQueue
import kotlin.collections.remove

/**
 * machine handler schedules all machines
 *
 *
 */
class MachineHandler(private val pathfinder: PathFinder) {
    /**
     * called by farm handler
     */
    fun tickActions(farm: Farm, allActions: PriorityQueue<Task>, tick: Int) {
        // to do: missed actions
        // to do: work on second priority queue
        val availableMachines = mutableListOf<Machine>()
        for (m in farm.machines) {
            if (m.isAvailable && tick > m.brokenUntil) {
                availableMachines.add(m)
            }
        }

        while (allActions.isNotEmpty()) {
            var remainingDuration = DAYS_IN_TICK
            val currentTask = allActions.peek()
            val m1 = getPossibleMachine(availableMachines, currentTask, remainingDuration)
            if (m1 == null) {
                allActions.poll()
                continue
            }

            availableMachines.remove(m1)
            move(m1, currentTask.tile)
            performAction(m1, currentTask, tick)
            remainingDuration -= m1.durationPerAction

            if (currentTask.actionType == ActionType.SOWING) {
                removeSowingPlan(farm, currentTask.sowingPlan, tick)
            }

            allActions.poll()
            val otherTasks = getOtherTasks(m1, currentTask, allActions, remainingDuration)
            for (task in otherTasks) {
                move(m1, task.tile)
                performAction(m1, task, tick)
                remainingDuration -= m1.durationPerAction
                allActions.remove(task)
            }

            val shed = findShedToReturn(m1)
            if (shed != null) {
                returnToHome(m1, shed, farm)
                Logger.logFarmMachineToShed(m1, shed)
            } else {
                m1.isAvailable = false // failed to return to a shed
                Logger.logFarmMachineFailedToReturn(m1)
            }
        }
    }

    /**
     * helper to remove sowing plan from the farm
     */
    private fun removeSowingPlan(farm: Farm, planId: Int, currentTick: Int) {
        val ticksToCheck = farm.sowingPlans.keys.filter { it <= currentTick }
        for (tick in ticksToCheck) {
            farm.sowingPlans[tick]?.removeIf { it.id == planId }
            if (farm.sowingPlans[tick].isNullOrEmpty()) {
                farm.sowingPlans.remove(tick)
            }
        }
    }

    /**
     * Finds a suitable machine that can perform the given task within the remaining duration.
     *
     * @param machines A list of available [Machine]s.
     * @param task The [Task] to be performed.
     * @param remainingDuration The remaining duration (in ticks) available for performing tasks.
     * @return A [Machine] that can perform the task, or null if no suitable machine is found.
     */
    private fun getPossibleMachine(machines: MutableList<Machine>, task: Task, remainingDuration: Int): Machine? {
        return getPrioritizedMachine(
            machines
                .filter { canPerform(it, task, remainingDuration) }
                .toMutableList()
        )
    }

    /**
     * Checks if a machine can perform a certain given task.
     *
     * @param machine The [Machine] to check.
     * @param task The [Task] to be performed.
     * @param remainingDur The remaining duration (in ticks) available for performing tasks.
     * @return Boolean
     */
    private fun canPerform(
        machine: Machine,
        task: Task,
        remainingDur: Int
    ): Boolean {
        val path = pathfinder.findPath(machine.currentLocation, task.tile) {
            val isNotForest = it.category != TileCategory.FOREST

            val canTraverseVillage = !(!machine.carriedHarvest.isEmpty() && it.category == TileCategory.VILLAGE)

            val isCorrectOwner = when (it.category) {
                TileCategory.FIELD,
                TileCategory.PLANTATION,
                TileCategory.FARMSTEAD -> it.farmId == task.tile.farmId
                else -> true
            }

            isNotForest && canTraverseVillage && isCorrectOwner
        }
        return machine.isAvailable &&
            remainingDur - machine.durationPerAction >= 0 &&
            machine.possiblePlants.contains(task.plantType) &&
            machine.possibleActions.contains(task.actionType) &&
            task.tile.plant?.type == task.plantType &&
            !path.isEmpty()
    }

    /**
     * lowest duration, lowest id
     */
    private fun getPrioritizedMachine(machines: MutableList<Machine>): Machine? {
        if (machines.isEmpty()) {
            return null
        }
        return machines.sortedWith(compareBy<Machine> { it.durationPerAction }.thenBy { it.id }).first()
    }

    /**
     * perform action using machine
     */
    private fun performAction(machine: Machine, task: Task, tick: Int) {
        val currentAction = createAction(machine, tick, task)
        Logger.logFarmAction(machine, task.actionType, task.tile, machine.durationPerAction)
        if (task.actionType == ActionType.SOWING) {
            Logger.logFarmSowing(machine, task.plantType, task.sowingPlan)
        }
        currentAction.execute()
        // Info: the logging for harvest separately is done in the execute function of the harvesting action
    }

    /**
     * action continuation of machine
     */
    private fun getOtherTasks(
        machine: Machine,
        pastTask: Task,
        allActions: PriorityQueue<Task>,
        remainingDuration: Int
    ): MutableList<Task> {
        var start = machine.currentLocation

        var similarActions: MutableList<Task> =
            allActions.filter { it.actionType == pastTask.actionType }.toMutableList()

        similarActions = when (pastTask.actionType) {
            ActionType.HARVESTING ->
                similarActions.filter { it.plantType == pastTask.plantType }.toMutableList()
            ActionType.SOWING ->
                similarActions.filter { it.sowingPlan == pastTask.sowingPlan }.toMutableList()
            else -> similarActions
        }

        val actionsToPerform = mutableListOf<Task>()
        while (true) {
            val nextTask = getNextTask(start, machine, similarActions, remainingDuration)
            allActions.remove(nextTask)
            similarActions.remove(nextTask)
            if (nextTask != null) {
                actionsToPerform.add(nextTask)
                start = nextTask.tile
            }
            if (nextTask == null || nextTask.tile == pastTask.tile) {
                break
            }
        }
        return actionsToPerform
    }

    /**
     * helper for getOtherTasks for getting to know which tiles are nearby to current one
     */
    private fun getNextTask(loc: Tile, machine: Machine, similarActions: MutableList<Task>, dur: Int): Task? {
        val nearbyCoordinates = loc.coordinates.getAdjacents(2)
        val possibleTasks = mutableListOf<Task>()
        for (t in similarActions) {
            if (t.tile.coordinates in nearbyCoordinates && canPerform(machine, t, dur)) {
                possibleTasks.add(t)
            }
        }
        val minTask = possibleTasks.minByOrNull { it.tile.id }

        return minTask
    }

    /**
     * move machine to location
     */
    private fun move(machine: Machine, tile: Tile) {
        machine.currentLocation = tile
    }

    /**
     * unload storage
     */
    private fun unloadStorage(machine: Machine, farm: Farm) {
        val unloadedHarvest = mutableMapOf<PlantType, Int>()

        // Transfer each plant type from machine to farm storage
        for ((plantType, amount) in machine.carriedHarvest) {
            // Add to farm storage
            farm.harvestStorage[plantType] = farm.harvestStorage.getOrDefault(plantType, 0) + amount

            // Record what was unloaded
            unloadedHarvest[plantType] = amount

            // Log the unloading (as specified in requirements)
            Logger.logFarmMachineUnloadInShed(machine, amount, plantType)
        }

        // Clear machine's carried harvest
        machine.carriedHarvest.clear()
    }

    /**
     * prefer home shed, then other sheds (lowest tile id) if reachable
     */
    private fun findShedToReturn(machine: Machine): Tile? {
        val farmId = machine.currentLocation.farmId
        val allFarmsteadTiles = pathfinder.tilesByCoordinates.values.filter {
            it.category == TileCategory.FARMSTEAD && it.farmId == farmId && it.shed
        }

        // 1. Try returning to home shed (initial location)
        val homeShed = machine.homeLocation
        val pathToHome = pathfinder.findPath(machine.currentLocation, homeShed) { tile ->
            canTraverse(tile, machine)
        }
        if (pathToHome.isNotEmpty()) {
            return homeShed
        }

        // 2. Try other sheds, pick the lowest id
        val reachableOtherSheds = allFarmsteadTiles
            .filter { it.id != homeShed.id }
            .filter {
                pathfinder.findPath(machine.currentLocation, it) { tile ->
                    canTraverse(tile, machine)
                }.isNotEmpty()
            }

        return reachableOtherSheds.minByOrNull { it.id }
    }

    /**
     * Helper to check if a machine can traverse a tile when returning.
     */
    private fun canTraverse(tile: Tile, machine: Machine): Boolean {
        val isNotForest = tile.category != TileCategory.FOREST
        val canTraverseVillage = !(machine.carriedHarvest.isNotEmpty() && tile.category == TileCategory.VILLAGE)
        val isCorrectOwner = when (tile.category) {
            TileCategory.FIELD, TileCategory.PLANTATION, TileCategory.FARMSTEAD ->
                tile.farmId == machine.currentLocation.farmId
            else -> true
        }
        return isNotForest && canTraverseVillage && isCorrectOwner
    }

    /**
     * return machine to home
     */
    private fun returnToHome(machine: Machine, tile: Tile, farm: Farm) {
        move(machine, tile)

        if (machine.carriedHarvest.isNotEmpty()) {
            unloadStorage(machine, farm)
        }
    }

    /**
     * creates the action
     */
    private fun createAction(machine: Machine, tick: Int, task: Task): Action {
        val act: Action
        when (task.actionType) {
            ActionType.HARVESTING -> {
                act = Harvesting(task.tile, machine, tick)
            }

            ActionType.MOWING -> {
                act = Mowing(task.tile, tick)
            }

            ActionType.WEEDING -> {
                act = Weeding(task.tile, tick)
            }

            ActionType.CUTTING -> {
                act = Cutting(task.tile, tick)
            }

            ActionType.IRRIGATING -> {
                act = Irrigating(task.tile)
            }

            ActionType.SOWING -> {
                act = Sowing(task.tile, task.plantType, tick)
            }
        }
        return act
    }
}
