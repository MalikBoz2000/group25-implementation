package de.unisaarland.cs.se.selab.farm
import de.unisaarland.cs.se.selab.enums.ActionType
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.tile.Tile

/**
 * Represents a machine as in Class diagram
 *
 *
 * @param id Machine identifier
 * @param possibleActions Available machine actions
 * @param possiblePlants Compatible plant types
 * @param durationPerAction Time (ticks) per action
 * @param currentLocation Current [Tile] position
 * @param brokenUntil Tick until machine remains broken
 * @param sheds Associated shed locations
 * @param isAvailable Operation availability status
 * @param carriedHarvest Map of carried harvest (PlantType to quantity)
 */
data class Machine(
    val id: Int,
    val name: String,
    val possibleActions: Set<ActionType> = emptySet(),
    val possiblePlants: Set<PlantType> = emptySet(),
    val durationPerAction: Int = 1,
    var currentLocation: Tile,
    var homeLocation: Tile,
    var brokenUntil: Int = -1,
    var isAvailable: Boolean = true,
    val sheds: MutableList<Tile> = mutableListOf(),
    val carriedHarvest: MutableMap<PlantType, Int> = mutableMapOf()
) {
    override fun toString(): String {
        return "Machine $id (farm ${homeLocation.farmId})"
    }
}
