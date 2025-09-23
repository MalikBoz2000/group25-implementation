package de.unisaarland.cs.se.selab.farm.action

import de.unisaarland.cs.se.selab.enums.ActionType
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.TileCategory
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
    val sowingPlanTick: Int = -1,
    val sowingPlanId: Int = -1
) : Comparable<Task> {
    /**
     * Sets the priority of each action for the Priority Queue (PQ)
     */
    companion object {
        private val order = mapOf(
            ActionType.SOWING to 1,
            ActionType.HARVESTING to 2,
            ActionType.CUTTING to 3,
            ActionType.WEEDING to 2 * 2,
            ActionType.MOWING to 2 * 2,
            ActionType.IRRIGATING to 2 * 2
        )
    }

    /**
     * gets the priority of the ActionType and returns max int in case action type not part of map (failsafe)
     */
    fun getPriority(): Int {
        return order[actionType] ?: Int.MAX_VALUE
    }
    override fun compareTo(other: Task): Int {
        // return higher priority first
        val p1 = order[this.actionType] ?: Int.MAX_VALUE
        val p2 = order[other.actionType] ?: Int.MAX_VALUE
        // -ve value implies former action is of higher priority than later action
        return when {
            p1 != p2 -> {
                p1 - p2
            } // return action with greater priority
            actionType == ActionType.SOWING -> {
                compareValuesBy(this, other, Task::sowingPlanTick, Task::sowingPlanId)
                // can't return null since Id is unique
            } // sowing plans ordered by tick and then by Id
            actionType == ActionType.HARVESTING -> {
                val thisCategoryOrder = if (tile.category == TileCategory.PLANTATION) 0 else 1
                val otherCategoryOrder = if (other.tile.category == TileCategory.PLANTATION) 0 else 1

                if (thisCategoryOrder != otherCategoryOrder) {
                    thisCategoryOrder - otherCategoryOrder
                } else {
                    // If categories are the same, fall back to tile ID.
                    tile.id - other.tile.id
                }
            } // harvesting of Plantation before Field
            else -> {
                tile.id - other.tile.id
            }
        }
    }
}
