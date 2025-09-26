package de.unisaarland.cs.se.selab.farm.action

import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.tile.FieldPlant
import de.unisaarland.cs.se.selab.tile.Tile

/** Sowing action. */
class Sowing(tile: Tile, private val plantT: PlantType, private val tick: Int) : Action(tile) {
    /**
     * execute sowing
     */
    override fun execute() {
        val ini = plantT.initialHarvestEstimate

        tile.plant = FieldPlant(plantT, ini, false, lastSowed = tick)
        // to do log for late sowing harvest estimate changed
    }
}
