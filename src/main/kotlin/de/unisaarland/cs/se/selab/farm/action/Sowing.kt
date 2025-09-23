package de.unisaarland.cs.se.selab.farm.action

import de.unisaarland.cs.se.selab.core.Config.SOW_PENALITY
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.tile.FieldPlant
import de.unisaarland.cs.se.selab.tile.Tile
import kotlin.math.roundToInt

/** Sowing action. */
class Sowing(tile: Tile, private val plantT: PlantType, private val tick: Int) : Action(tile) {
    /**
     * execute sowing
     */
    override fun execute() {
        val max = plantT.periods.sowing.maxOrNull() ?: error("list empty")
        val ini = plantT.initialHarvestEstimate
        when (tick) {
            in plantT.periods.sowing -> {
                tile.plant = FieldPlant(plantT, ini, lastSowed = tick)
            }
            max + 1 -> {
                tile.plant = FieldPlant(plantT, (SOW_PENALITY * ini).roundToInt(), lastSowed = tick)
            }
            max + 2 -> {
                tile.plant = FieldPlant(plantT, (SOW_PENALITY * SOW_PENALITY * ini).roundToInt(), lastSowed = tick)
            }
        }
        // to do log for late sowing harvest estimate changed
    }
}
