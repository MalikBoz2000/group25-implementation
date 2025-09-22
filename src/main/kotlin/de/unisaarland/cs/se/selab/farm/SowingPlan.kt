package de.unisaarland.cs.se.selab.farm

import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.tile.Tile

/**
 *  Sowing plan class
 */
data class SowingPlan(
    val id: Int,
    val tick: Int,
    val plant: PlantType,
    val fields: MutableList<Tile>
)
