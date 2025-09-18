package de.unisaarland.cs.se.selab.farm

data class SowingPlan(
    val id: Int,
    val tick: Int,
    val plant: PlantType,
    val fields: MutableList<Tile>
)
