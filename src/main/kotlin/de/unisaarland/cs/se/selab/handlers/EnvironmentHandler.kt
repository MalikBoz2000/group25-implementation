package de.unisaarland.cs.se.selab.handlers

import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.tile.Tile
private const val REDUCTION_WHEN_GROWING = 100
private const val REDUCTION_WHEN_FALLOW = 70

/**
 * Handles environmental factors in the simulation including soil moisture reduction,
 * sunlight updates, and plantation harvest resets.
 *
 * @property tilesById A mutable map of tile IDs to Tile objects representing the simulation map.
 */
class EnvironmentHandler(private val tilesById: MutableMap<Int, Tile>) {

    /**
     * Reduces soil moisture for all FIELD and PLANTATION tiles at the start of each tick.
     * According to specification:
     * - 100 L/tick if plants are growing (harvest estimate > 0)
     * - 70 L/tick if no plants are growing (harvest estimate = 0 or tile is fallow)
     * - Does not reduce below 0
     * Also logs tiles where moisture is below the plant's required threshold.
     */

    private data class LowMoistureCounts(var fields: Int = 0, var plantations: Int = 0)

    /**
     * Reduces soil moisture for all FIELD and PLANTATION tiles at the start of each tick.
     * According to specification:
     * - 100 L/tick if plants are growing (harvest estimate > 0)
     * - 70 L/tick if no plants are growing (harvest estimate = 0 or tile is fallow)
     * - Does not reduce below 0
     * Also logs tiles where moisture is below the plant's required threshold.
     */

    fun reduceMoistureAll() {
        val counts = LowMoistureCounts()

        // iterate and delegate per-tile work
        tilesById.values.forEach { tile ->
            processTile(tile, counts)
        }

        Logger.logSoilMoistureBelowMinimum(counts.fields, counts.plantations)
    }

    private fun processTile(tile: Tile, counts: LowMoistureCounts) {
        // Early exit for irrelevant tiles -> reduces nesting
        if (tile.category !in setOf(TileCategory.FIELD, TileCategory.PLANTATION)) return

        val plant = tile.plant
        val hasGrowingPlants = plant?.currentHarvestEstimate?.let { it > 0 } == true

        val moistureReduction = if (hasGrowingPlants) {
            REDUCTION_WHEN_GROWING
        } else {
            REDUCTION_WHEN_FALLOW
        }

        // Reduce moisture, don't go below 0
        tile.soilMoisture = maxOf(0, tile.soilMoisture - moistureReduction)

        // If there is no growing plant, nothing more to check
        if (!hasGrowingPlants || plant == null) return

        // Check required moisture (plant is non-null here)
        val requiredMoisture = plant.type.requiredMoisture
        if (tile.soilMoisture < requiredMoisture) {
            when (tile.category) {
                TileCategory.FIELD -> counts.fields++
                TileCategory.PLANTATION -> counts.plantations++
                else -> Unit
            }
        }
    }
}
