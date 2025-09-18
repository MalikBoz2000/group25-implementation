package de.unisaarland.cs.se.selab.handlers

import de.unisaarland.cs.se.selab.core.PathFinder
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.farm.Machine
import de.unisaarland.cs.se.selab.farm.action.Task
import de.unisaarland.cs.se.selab.tile.Tile
import java.util.PriorityQueue

/**
 * machine handler schedules all machines
 *
 *
 */
class MachineHandler(private val pathfinder: PathFinder) {
    /**
     * called by farm handler
     */
    fun tickActions(farm: Farm, allActions: PriorityQueue<Task>) {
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
    private fun canPerform(machine: Machine, task: Task, remainingDuration: Int): Boolean {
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
    private fun performAction(machine: Machine, task: Task) {
        // TODO: implement
    }

    /**
     * action continuation of machine
     */
    private fun getOtherTasks(
        machine: Machine,
        pastTask: Task,
        allActions: PriorityQueue<Task>,
        remainingDuration: Int
    ): PriorityQueue<Task> {
        // TODO: implement
        return PriorityQueue()
    }

    /**
     * move machine to location
     */
    private fun move(machine: Machine, tile: Tile) {
        // TODO: implement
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
}
