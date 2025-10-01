package de.unisaarland.cs.se.selab.handlers

import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.core.Config.AUG_FN2
import de.unisaarland.cs.se.selab.core.Config.DAYS_IN_TICK
import de.unisaarland.cs.se.selab.core.Config.FEB_FN2
import de.unisaarland.cs.se.selab.core.Config.MOISTURE_DAMAGE_UNIT
import de.unisaarland.cs.se.selab.core.PathFinder
import de.unisaarland.cs.se.selab.core.Simulation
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
import de.unisaarland.cs.se.selab.tile.FieldPlant
import de.unisaarland.cs.se.selab.tile.Plant
import de.unisaarland.cs.se.selab.tile.PlantationPlant
import de.unisaarland.cs.se.selab.tile.Tile

/**
 * Handles machine actions associated with performing tasks on a farm.
 *
 */
class MachineHandler(private val pathfinder: PathFinder) {
    val setFieldPlants = setOf(
        PlantType.POTATO,
        PlantType.WHEAT,
        PlantType.OAT,
        PlantType.PUMPKIN
    )
    val setPlantationPlants = setOf(
        PlantType.APPLE,
        PlantType.ALMOND,
        PlantType.CHERRY,
        PlantType.GRAPE
    )
    private val specOrderActions = listOf(
        ActionType.WEEDING,
        ActionType.CUTTING,
        ActionType.MOWING,
        ActionType.IRRIGATING,
        ActionType.HARVESTING
    )

    /**
     * completes the actions of farm for that tick by assigning them to machines
     *
     /**
     * @param farm Farm where tasks are executed
     * @param allActions Priority queue of tasks to perform
     * @param tick Current execution tick
     */
     */
    fun tickActions(farm: Farm, allActions: MutableList<Task>, tick: Int) {
        val oprTiles = HashSet<Int>()
        val highPriorityTasks = allActions.filter { it.getPriority() <= 3 }.toMutableList()
        // remaining machines that can be assigned
        val remMachines = tickActionsHigh(farm, highPriorityTasks, tick, oprTiles, allActions)

        // to do: don't operate on same tiles again DONE
        // to do: prefer irrigation continuation from forum DONE
        val lowPriorityTasks = allActions.filter { it.getPriority() > 3 }.toMutableList()
        tickActionsLow(farm, lowPriorityTasks, tick, remMachines, oprTiles)

        calculateReallyMissedActions(farm, tick)
    }

    /**
     * Calculates the really missed actions.
     * and filters out the ones that will not be counted as missed due to harvest/ another chance.
     */
    private fun calculateReallyMissedActions(farm: Farm, now: Int) {
        farm.tiles.forEach { tile ->
            val plant = tile.plant ?: return@forEach

            // Keep only those actions that are truly "missed" *now*.
            val trulyMissed = specOrderActions
                .asSequence()
                .filter { it in tile.missedActions }
                .filter { action -> isActionTrulyMissedNow(action, tile, plant, now) }
                .toList()

            tile.missedActions.clear()
            tile.missedActions.addAll(trulyMissed)
        }
    }

    private fun isActionTrulyMissedNow(
        action: ActionType,
        tile: Tile,
        plant: Plant,
        now: Int
    ): Boolean = when (action) {
        ActionType.IRRIGATING -> isIrrigationMissedNow(tile, plant)
        ActionType.WEEDING -> isWeedingMissedNow(plant, now, tile)
        ActionType.MOWING -> isMowingMissedNow(tile, plant)
        ActionType.CUTTING -> isCuttingMissedNow(plant, tile)
        ActionType.HARVESTING -> isHarvestMissedNow(plant.type, tile)
        // SOWING is intentionally not logged; anything else is not considered missed.
        else -> false
    }

// irrigating

    private fun isIrrigationMissedNow(tile: Tile, plant: Plant): Boolean {
        // Missed immediately if irrigation was required this tick and wasn't done.
        // (Plantations permanently disabled by drought don't require irrigation.)
        val isPlantGone = tile.plant == null || tile.plant?.currentHarvestEstimate == 0

        val disabled = (plant as? PlantationPlant)?.disabled == true
        if (disabled || isPlantGone) return false

        val requiredByMoisture = tile.soilMoisture <= plant.type.requiredMoisture - MOISTURE_DAMAGE_UNIT
        val requiredByZeroHarvest = plant.currentHarvestEstimate == 0
        return requiredByMoisture || requiredByZeroHarvest
    }

// weeding

    private fun isWeedingMissedNow(plant: Plant, now: Int, tile: Tile): Boolean {
        val fp = plant as? FieldPlant ?: return false
        val sowTick = fp.lastSowed
        if (sowTick < 0) return false
        if (fp.currentHarvestEstimate == 0 || tile.soilMoisture == 0) return false

        // If today is one of the required weeding offsets and it wasn't done, it's missed now.
        val offset = now - sowTick
        return offset in plant.type.weedAfter
    }

// mowing

    private fun isMowingMissedNow(tile: Tile, plant: Plant): Boolean {
        if (plant !is PlantationPlant) return false
        val isPlantGone = plant.currentHarvestEstimate == 0 || tile.soilMoisture == 0
        if (isPlantGone) return false
        val yearTick = Simulation.getYearTick()
        val ticks = plant.type.periods.mowing
        // Mowing is due on specific ticks; if today is one of them and it wasn't done, it's missed now.
        return yearTick in ticks
    }

// cutting

    private fun isCuttingMissedNow(plant: Plant, tile: Tile): Boolean {
        val pp = plant as? PlantationPlant ?: return false
        val yearTick = Simulation.getYearTick()
        val isPlantGone = plant.currentHarvestEstimate == 0 || tile.soilMoisture == 0
        if (isPlantGone) return false
        val lastChance = when (pp.type) {
            PlantType.CHERRY, PlantType.APPLE, PlantType.ALMOND -> yearTick == FEB_FN2
            PlantType.GRAPE -> yearTick == AUG_FN2
            else -> false
        }
        return plant.lastCut == -1 && lastChance
    }

// HARVESTING

    private fun isHarvestMissedNow(pt: PlantType, tile: Tile): Boolean {
        val plantGone = tile.soilMoisture == 0
        if (plantGone) return false
        val yearTick = Simulation.getYearTick()
        val endPreferred = preferredHarvestEnd(pt) ?: return false
        // Not missed while still inside the preferred window.

        return yearTick >= endPreferred
    }

    private fun preferredHarvestEnd(pt: PlantType): Int? =
        pt.periods.harvest.maxOrNull()

    /**
     * Processes farm tasks in order SOWING, HARVESTING, CUTTING, and assigns them to available machines.
     *
     * @param farm Contains machines and tiles
     * @param allActions Tasks to process this tick
     * @param tick Current tick
     * @return Available machines after task completion
     */
    private fun tickActionsHigh(
        farm: Farm,
        allActions: MutableList<Task>,
        tick: Int,
        oprTiles: HashSet<Int>,
        all: MutableList<Task>
    ): MutableList<Machine> {
        val availableMachines = farm.machines.filter { it.isAvailable && tick > it.brokenUntil }.toMutableList()

        val sowingTasks = allActions
            .filter { it.actionType == ActionType.SOWING }
            .sortedWith(
                compareBy<Task> { it.sowingPlanTick }
                    .thenBy { it.sowingPlanId }
                    .thenBy { it.tile.id }
            )

        // Harvesting plantation plants
        val harvestingPlantations = allActions
            .filter { it.actionType == ActionType.HARVESTING && it.plantType in setPlantationPlants }
            .sortedBy { it.tile.id }

// Harvesting field plants
        val harvestingFields = allActions
            .filter { it.actionType == ActionType.HARVESTING && it.plantType in setFieldPlants }
            .sortedBy { it.tile.id }

// Cutting plantations
        val cuttingPlantations = allActions
            .filter { it.actionType == ActionType.CUTTING }
            .sortedBy { it.tile.id }

// Merge into a single mutable list, keeping group order
        val finalTasks = (sowingTasks + harvestingPlantations + harvestingFields + cuttingPlantations).toMutableList()

        while (finalTasks.isNotEmpty()) {
            var remainingDuration = DAYS_IN_TICK
            val currentTask = finalTasks[0]

            if (oprTiles.contains(currentTask.tile.id)) {
                finalTasks.removeFirst()
                continue
            }
            val m1 = getPossibleMachine(availableMachines, currentTask, remainingDuration)
            if (m1 == null) {
                finalTasks.removeFirst()
                // adding the missed actions
                if (currentTask.actionType != ActionType.SOWING) {
                    currentTask.tile.missedActions.add(currentTask.actionType)
                }

                continue
            }

            availableMachines.remove(m1)
            move(m1, currentTask.tile)
            performAction(m1, currentTask, tick, all)
            oprTiles.add(currentTask.tile.id) // tile operated
            remainingDuration -= m1.durationPerAction

            if (currentTask.actionType == ActionType.SOWING) {
                removeSowingPlan(farm, currentTask.sowingPlanId, tick)
            }

            finalTasks.removeFirst()
            doRest(m1, currentTask, finalTasks, remainingDuration, farm, tick, oprTiles, all)
        }
        return availableMachines
    }

    /**
     * Processes low-priority tasks IRRIGATING, WEEDING, MOWING for a given tick according to machine id
     *
     * @param farm The farm where tasks are executed
     * @param allActions Tasks to be performed
     * @param tick Current execution tick
     * @param lsMachines Available machines
     */
    private fun tickActionsLow(
        farm: Farm,
        allActions: MutableList<Task>,
        tick: Int,
        lsMachines: MutableList<Machine>,
        oprTiles: HashSet<Int>
    ) {
//        lsMachines.sortBy { it.id }
        lsMachines.sortWith(compareBy<Machine> { it.durationPerAction }.thenBy { it.id })

        val irrigationFields = allActions.filter { action ->
            action.actionType == ActionType.IRRIGATING &&
                action.plantType in setFieldPlants
        }.sortedBy { it.tile.id }

        val weedingTasks = allActions.filter { it.actionType == ActionType.WEEDING }.sortedBy { it.tile.id }

        val irrigationPlantations = allActions.filter { action ->
            action.actionType == ActionType.IRRIGATING &&
                action.plantType in setPlantationPlants
        }.sortedBy { it.tile.id }

        val mowingTasks = allActions.filter { it.actionType == ActionType.MOWING }.sortedBy { it.tile.id }

        val allTasks = (irrigationFields + weedingTasks + irrigationPlantations + mowingTasks).toMutableList()

        for (m in lsMachines) {
            var remainingDur = DAYS_IN_TICK
            val taskToPerform = allTasks.find {
                !oprTiles.contains(it.tile.id) && canPerform(m, it, remainingDur)
            }

            if (taskToPerform != null) {
                move(m, taskToPerform.tile)
                performAction(m, taskToPerform, tick, allActions)
                oprTiles.add(taskToPerform.tile.id)
                remainingDur -= m.durationPerAction
                allTasks.remove(taskToPerform)
                doRest(m, taskToPerform, allTasks, remainingDur, farm, tick, oprTiles, allActions)
            }
        }
        // adding the missed actions
        for (t in allTasks) {
            t.tile.missedActions.add(t.actionType)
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
    fun getPossibleMachine(machines: MutableList<Machine>, task: Task, remainingDuration: Int): Machine? {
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
    fun canPerform(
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
            path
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
     * Executes a task with the given machine and logs it.
     *
     * @param machine Machine executing the action
     * @param task Task to be performed
     * @param tick Current sim. tick
     */
    private fun performAction(machine: Machine, task: Task, tick: Int, allActions: MutableList<Task>) {
        val currentAction = createAction(machine, tick, task)
        Logger.logFarmAction(machine, task.actionType, task.tile, machine.durationPerAction)
        if (task.actionType == ActionType.SOWING) {
            Logger.logFarmSowing(machine, task.plantType, task.sowingPlanId)
            if (task.tile.soilMoisture < task.plantType.requiredMoisture) {
                allActions.add(
                    Task(ActionType.IRRIGATING, task.plantType, task.tile)
                ) // add Irrigating
            }
        }
        currentAction.execute()
        // Info: the logging for harvest separately is done in the execute function of the harvesting action
    }

    /**
     * processes remaining tasks and handles machine return to shed.
     *
     * @param m Machine to process tasks with
     * @param pastTask Previously completed task
     * @param allTasks List of remaining tasks to check
     * @param remainingDur Duration left in current tick
     * @param farm Farm instance for resource management
     * @param tick Current game tick
     */
    private fun doRest(
        m: Machine,
        pastTask: Task,
        allTasks: MutableList<Task>,
        remainingDur: Int,
        farm: Farm,
        tick: Int,
        oprTiles: HashSet<Int>,
        all: MutableList<Task>
    ) {
        val otherTasks = getOtherTasks(m, pastTask, allTasks, remainingDur, oprTiles)
        for (task in otherTasks) {
//            if (oprTiles.contains(task.tile.id)) continue
            move(m, task.tile)
            performAction(m, task, tick, all)
//            oprTiles.add(task.tile.id)
//            remainingDur -= m.durationPerAction
            allTasks.remove(task)
        }
        val shed = findShedToReturn(m)
        if (shed != null) {
            move(m, shed)

            m.homeLocation = shed
            Logger.logFarmMachineToShed(m, shed)

            if (m.carriedHarvest.isNotEmpty()) {
                unloadStorage(m, farm)
            }
        } else {
            m.isAvailable = false // failed to return to a shed
            Logger.logFarmMachineFailedToReturn(m)
        }
    }

    /**
     * Gets additional tasks for a machine based on the past task and similar remaining tasks.
     *
     * @param machine Machine to get tasks for
     * @param pastTask Previous task performed
     * @param allActions Remaining tasks
     * @param remainingDuration Time left for execution
     * @return List of suitable tasks to perform
     */
    private fun getOtherTasks(
        machine: Machine,
        pastTask: Task,
        allActions: MutableList<Task>,
        remainingDuration: Int,
        oprTiles: HashSet<Int>
    ): MutableList<Task> {
        var start = machine.currentLocation

        val similarActions: MutableList<Task> = when (pastTask.actionType) {
            ActionType.HARVESTING ->
                allActions
                    .filter { it.actionType == pastTask.actionType && it.plantType == pastTask.plantType }
                    .filterNot { oprTiles.contains(it.tile.id) }
                    .toMutableList()

            ActionType.SOWING ->
                allActions
                    .filter { it.actionType == pastTask.actionType && it.sowingPlanId == pastTask.sowingPlanId }
                    .filterNot { oprTiles.contains(it.tile.id) }
                    .toMutableList()

            else ->
                allActions
                    .filter { it.actionType == pastTask.actionType }
                    .filterNot { oprTiles.contains(it.tile.id) }
                    .toMutableList()
        }

        val actionsToPerform = mutableListOf<Task>()
        var timeLeft = remainingDuration
        while (true) {
//            val next = getNextTask(start, machine, similarActions, timeLeft, oprTiles)
            val next = getNextTask(start, machine, similarActions, timeLeft, oprTiles, pastTask.actionType)

            if (next == null) break
            oprTiles.add(next.tile.id)
            actionsToPerform.add(next)
            start = next.tile
            timeLeft -= machine.durationPerAction // after we actually scheduled it
//            allActions.remove(next)
            similarActions.remove(next)
        }
        return actionsToPerform
    }

    /**
     * Finds the next suitable task for a machine among similar actions in nearby tiles.
     *
     * @param loc Current location tile of the machine
     * @param machine Machine to perform the task
     * @param similarActions List tasks of the same action type
     * @param dur Remaining duration available for task execution
     * @param oprTiles Tiles already operated by the machine
     * @param actionType The type of action to find the next task for.
     * @return The next suitable task with lowest tile ID within 2 tiles radius, or null if none found
     */
    private fun getNextTask(
        loc: Tile,
        machine: Machine,
        similarActions: MutableList<Task>,
        dur: Int,
        oprTiles: HashSet<Int>,
        actionType: ActionType
    ): Task? {
        val nearbyCoordinates = loc.coordinates.getAdjacents(2)

        // within 2 tiles, not already operated, reachable, fits machine and time
        val candidates = similarActions.filter { t ->
            !oprTiles.contains(t.tile.id) &&
                t.tile.coordinates in nearbyCoordinates &&
                canPerform(machine, t, dur)
        }

        if (candidates.isEmpty()) return null

        return if (actionType == ActionType.IRRIGATING) {
            // Prioritize FIELD over PLANTATION, then by tile id
            candidates.minWith(
                compareBy<Task> { irrigationCategoryPriority(it.tile.category) }
                    .thenBy { it.tile.id }
            )
        } else {
            // Original behavior: lowest tile id
            candidates.minByOrNull { it.tile.id }
        }
    }

    private fun irrigationCategoryPriority(cat: TileCategory): Int = when (cat) {
        TileCategory.FIELD -> 0
        TileCategory.PLANTATION -> 1
        else -> 2 // anything else comes after
    }

    /**
     * moves a machine to the specified tile
     *
     * @param machine The machine to be moved.
     * @param tile The target tile
     */
    fun move(machine: Machine, tile: Tile) {
        machine.currentLocation = tile
    }

    /**
     * Transfers harvest from a machine to the farm's storage and logs the transaction.
     *
     * @param machine The machine to unload
     * @param farm The farm receiving the harvest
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
     *
     * @param machine current machine
     * @return target tile to return to home or null if no shed is reachable
     */
    fun findShedToReturn(machine: Machine): Tile? {
        val farmId = machine.currentLocation.farmId
        val allFarmsteadTiles = pathfinder.tilesByCoordinates.values.filter {
            it.category == TileCategory.FARMSTEAD && it.farmId == farmId && it.shed
        }

        // 1. Try returning to home shed (initial location)
        val homeShed = machine.homeLocation
        val pathToHome = pathfinder.findPath(machine.currentLocation, homeShed) { tile ->
            canTraverse(tile, machine)
        }
        if (pathToHome) {
            return homeShed
        }

        // 2. Try other sheds, pick the lowest id
        val reachableOtherSheds = allFarmsteadTiles
            .filter { it.id != homeShed.id }.sortedBy { it.id }
            .filter {
                pathfinder.findPath(machine.currentLocation, it) { tile ->
                    canTraverse(tile, machine)
                }
            }

        return reachableOtherSheds.minByOrNull { it.id }
    }

    /**
     * Helper to check if a machine can traverse a tile when returning.
     */
    fun canTraverse(tile: Tile, machine: Machine): Boolean {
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
     * Creates an action based on the given task.
     *
     * @param machine Machine performing the action
     * @param tick Current tick
     * @param task Task containing action details
     * @return Appropriate Action instance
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
