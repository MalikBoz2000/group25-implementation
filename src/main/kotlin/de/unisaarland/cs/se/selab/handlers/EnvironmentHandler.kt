package de.unisaarland.cs.se.selab.handlers

import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.core.Config
import de.unisaarland.cs.se.selab.core.Simulation
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.tile.PlantationPlant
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
        tilesById.values.filter {
            it.category == TileCategory.PLANTATION || it.category == TileCategory.FIELD
        }.forEach {
                tile ->
            processTile(tile, counts)
        }
        Logger.logSoilMoistureBelowMinimum(counts.fields, counts.plantations)
    }

    private fun processTile(tile: Tile, counts: LowMoistureCounts) {
        val plant = tile.plant
        val plantNotNull = plant != null
        val moistureReduction = if (plantNotNull) {
            REDUCTION_WHEN_GROWING
        } else {
            REDUCTION_WHEN_FALLOW
        }
        val hasGrowingPlants = plant != null && !isPlantationDisabledByDrought(tile)
        // Reduce moisture, don't go below 0
        tile.soilMoisture = maxOf(0, tile.soilMoisture - moistureReduction)

        // If there is no growing plant, nothing more to check
        if (!hasGrowingPlants) return

//        if (tile.soilMoisture == 0) {
//            plant.dead = true
//        }
//        if (plant == null) return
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

    /**
     * Updates sunlight for all tiles based on the current tick within the year.
     * Uses the SUNLIGHT_TABLE from Config to get base sunlight hours per tick.
     *
     */
    fun updateSunlight() {
        // Calculate current year tick (1-24)
        // val currentYearTick = ((startYearTick - 1 + tick) % Config.TOTAL_YEAR_TICKS) + 1
        val currentYearTick = Simulation.getYearTick()

        // Get base sunlight hours for this year tick
        val baseSunlightHours = Config.SUNLIGHT_TABLE[currentYearTick] ?: 0

        // Set base sunlight for all tiles that can grow plants
        tilesById.values.forEach { tile ->
            if (tile.category == TileCategory.FIELD || tile.category == TileCategory.PLANTATION) {
                tile.sunlight = baseSunlightHours
            }
        }
    }

    /**
     * Resets harvest estimate for all plantation tiles at the start of November (yearTick = 21).
     * Only resets plantations that are not permanently disabled by drought incidents.
     *
     */
    fun resetPlantationHarvest() {
        val currentYearTick = Simulation.getYearTick()
        if (currentYearTick != Config.NOV_FN1) return // early exit

        for (tile in tilesById.values) {
            val plant = tile.plant
            if (tile.category == TileCategory.PLANTATION &&
                plant != null &&
                !isPlantationDisabledByDrought(tile)
            ) {
                // Reset to initial harvest estimate based on plant type
                val plantationPlant = plant as PlantationPlant
                plantationPlant.dead = false
                plantationPlant.currentHarvestEstimate = plantationPlant.type.initialHarvestEstimate
                plantationPlant.lastCut = -1
                plantationPlant.lastMowed = -1
            }
        }
    }

    /**
     * Helper method to check if a plantation is permanently disabled by drought.
     * This would need to be implemented based on how drought incidents mark tiles.
     */
    private fun isPlantationDisabledByDrought(tile: Tile): Boolean {
        val plant = tile.plant
        return plant is PlantationPlant && plant.disabled
    }
}
