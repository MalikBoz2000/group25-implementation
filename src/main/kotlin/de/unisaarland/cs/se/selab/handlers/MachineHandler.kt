package de.unisaarland.cs.se.selab.handlers

import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.core.PathFinder
import de.unisaarland.cs.se.selab.enums.ActionType
import de.unisaarland.cs.se.selab.enums.PlantType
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
        // TODO: implement
    }

    /**
     * getting possible machine for that task
     */
    private fun getPossibleMachine(machines: MutableList<Machine>, task: Task, remainingDuration: Int): Machine? {
        // TODO: implement
        return null
    }

    /**
     * check if machine can perform task
     */
    private fun canPerform(
        machine: Machine,
        task: Task,
        remainingDur: Int,
        start: Tile = machine.currentLocation
    ): Boolean {
        // TODO: implement
        return false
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
            if (t.tile.coordinates in nearbyCoordinates && canPerform(machine, t, dur, loc)) {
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
    private fun unloadStorage(machine: Machine, farm: Farm): MutableMap<PlantType, Int> {
        // TODO: implement
        return mutableMapOf()
    }

    /**
     * prefer home shed then other sheds
     */
    private fun findShedToReturn(machine: Machine): Tile? {
        // TODO: implement
        return null
    }

    /**
     * return machine to home
     */
    private fun returnToHome(machine: Machine, tile: Tile): Boolean {
        // TODO: implement
        return false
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
