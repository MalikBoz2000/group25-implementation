package de.unisaarland.cs.se.selab.farm.action

import de.unisaarland.cs.se.selab.enums.ActionType
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.tile.Tile

/**
 * task to be done by machine
 *
 * For `sowingPlan`:
 *   -1 -> Not part of a sowing plan
 *   n>=0 -> ID of the sowing plan
 */
data class Task(
    val actionType: ActionType,
    val plantType: PlantType,
    val tile: Tile,
    val sowingPlan: Int
)
