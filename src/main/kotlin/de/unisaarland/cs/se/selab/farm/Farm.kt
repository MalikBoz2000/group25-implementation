package de.unisaarland.cs.se.selab.farm

import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.tile.Tile

/**
 * Represents farm as in Class diagram.
 *
 * @property id A unique integer identifier for each farm.
 * @property name The unique name of the farm.
 * @property tiles A mutable list of [Tile] objects that stores the PlantationTile, FieldTile and
 * MeadowTile instances that the farm owns.
 * @property machines A mutable list of [Machine] objects, representing the machinery
 * available on the farm for various operations.
 * @property sowingPlans A mutable map where the key is the Tick of the Sowing Plan and the value
 * is a mutable list of [SowingPlan] objects.
 * @property harvestStorage A mutable map where the key is the PlantType and the value is the
 * total amount of harvest stored by the Farm after the machine unloads.
 */
data class Farm(
    val id: Int,
    val name: String,
    val tiles: MutableList<Tile> = mutableListOf(),
    val machines: MutableList<Machine> = mutableListOf(),
    val sowingPlans: MutableMap<Int, MutableList<SowingPlan>> = mutableMapOf(),
    val harvestStorage: MutableMap<PlantType, Int> = mutableMapOf()
) {
    override fun toString(): String {
        return "Farm $id"
    }
}
