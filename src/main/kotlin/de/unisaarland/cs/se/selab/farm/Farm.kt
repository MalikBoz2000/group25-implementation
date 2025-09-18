package de.unisaarland.cs.se.selab.farm

import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.tile.Tile

data class Farm(
    val id: Int,
    val name: String,
    val tiles: MutableList<Tile>,
    val machines: MutableList<Machine>,
    val sowingPlans: MutableMap<Int, MutableList<SowingPlan>>,
    val harvestStorage: MutableMap<Int, PlantType>

)
