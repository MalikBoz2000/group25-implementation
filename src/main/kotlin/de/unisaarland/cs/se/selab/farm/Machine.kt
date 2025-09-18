package de.unisaarland.cs.se.selab.farm
import  de.unisaarland.cs.se.selab.enums.PlantType
import  de.unisaarland.cs.se.selab.enums.ActionType
import  de.unisaarland.cs.se.selab.tile.Tile


/**
 * Represents a machine as in Class diagram
 *
 *
 * @param id Machine identifier
 * @param possibleActions Available machine actions
 * @param possiblePlants Compatible plant types
 * @param duractionPerAction Time (ticks) per action
 * @param currentLocation Current [Tile] position
 * @param brokenUntil Tick until machine remains broken
 * @param sheds Associated shed locations
 * @param isAvailable Operation availability status
 * @param carriedHarvest Map of carried harvest (PlantType to quantity)
 */
class Machine(
    id: Int,
    possibleActions: Set<ActionType>,
    possiblePlants: Set<PlantType>,
    durationPerAction: Int,
    currentLocation: Tile,
    brokenUntil: Int,
    sheds: MutableList<Tile>,
    isAvailable: Boolean,
    carriedHarvest: MutableMap<PlantType, Int>
)

