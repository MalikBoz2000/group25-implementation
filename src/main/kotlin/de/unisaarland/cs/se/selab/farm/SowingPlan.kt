package de.unisaarland.cs.se.selab.farm

import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.tile.Tile

/**
 * Data class representing a sowing plan for planting crops on specific tiles at a given tick.
 *
 * @property id The unique identifier for the sowing plan.
 * @property tick The simulation tick when the sowing is planned to occur.
 * @property plant The type of plant to be sown.
 * @property fields The list of [Tile]s where the plants will be sown.
 */

data class SowingPlan(
    val id: Int,
    val tick: Int,
    val plant: PlantType,
    val fields: MutableList<Tile>
)
