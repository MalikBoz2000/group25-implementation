package de.unisaarland.cs.se.selab.handlers

import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.core.Config
import de.unisaarland.cs.se.selab.core.Config.FALLOW_TIME
import de.unisaarland.cs.se.selab.core.Config.HUNDRED
import de.unisaarland.cs.se.selab.core.Config.NOV_FN1
import de.unisaarland.cs.se.selab.core.Config.ORDER_CUTTING
import de.unisaarland.cs.se.selab.core.Config.ORDER_HARVESTING
import de.unisaarland.cs.se.selab.core.Config.ORDER_IRRIGATING
import de.unisaarland.cs.se.selab.core.Config.ORDER_MOWING
import de.unisaarland.cs.se.selab.core.Config.ORDER_WEEDING
import de.unisaarland.cs.se.selab.core.Config.SOW_PENALITY
import de.unisaarland.cs.se.selab.core.Simulation
import de.unisaarland.cs.se.selab.enums.ActionType
import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.environment.incident.BeeHappy
import de.unisaarland.cs.se.selab.tile.FieldPlant
import de.unisaarland.cs.se.selab.tile.Plant
import de.unisaarland.cs.se.selab.tile.PlantationPlant
import de.unisaarland.cs.se.selab.tile.Tile

/**
 * Handler to compute harvest estimate at end of every tick
 */
class HarvestHandler(private val tilesById: MutableMap<Int, Tile>) {
    private val estimateAtTickStart: MutableMap<Int, Int> = mutableMapOf()

    private val missedActionOrder = mapOf(
        ActionType.WEEDING to 0,
        ActionType.CUTTING to 1,
        ActionType.MOWING to 2,
        ActionType.HARVESTING to 3
    )

    /**
     * compute the harvest estimate and log them
     * To be implemented
     */
    fun printMissedActionsAndHarvestEstimate(tick: Int) {
        recordPreviousHarvest(tilesById.values.toList())
        tilesById.values
            .sortedBy { it.id }
            .filter {
                (it.category == TileCategory.FIELD || it.category == TileCategory.PLANTATION) &&
                    it.plant != null
            }
            .forEach { tile ->
                val plant = tile.plant ?: return@forEach

                calculateSunlightDamage(plant, tile)
                calculateMoistureDamage(plant, tile, tick)
                calculateLateSowingDamage(plant, tile, tick)
                sortMissedActions(tile)
                calculateMissedActionsDamage(plant, tile, tick)
                calculateIncidentDamage(plant, tile)

                tile.missedActions.clear()
                tile.incidentsApplied.clear()
                val yearTick = Simulation.getYearTick()
                val isPlantationDisabledByDrought = plant is PlantationPlant && plant.disabled
                val shouldLogPlantations = tile.category == TileCategory.PLANTATION && !isPlantationDisabledByDrought &&
                    yearTick == NOV_FN1

                if (estimateAtTickStart[tile.id] != plant.currentHarvestEstimate || shouldLogPlantations) {
                    Logger.logHarvestEstimateTileUpdate(
                        tile,
                        plant.currentHarvestEstimate,
                        plant
                    )
                }
            }
    }

    private fun sortMissedActions(tile: Tile) {
        tile.missedActions.sortWith(compareBy { missedActionOrder[it] ?: Int.MAX_VALUE })
    }

    /**
     * record the harvest estimate at start of the tick on every tile(before any actions)
     */
    fun recordPreviousHarvest(tiles: List<Tile>) {
        tiles.forEach { tile ->
            estimateAtTickStart[tile.id] = tile.plant?.currentHarvestEstimate ?: 0
        }
    }

    private fun calculateLateSowingDamage(plant: Plant, tile: Tile, tick: Int) {
        if (tile.category == TileCategory.FIELD) {
            val fieldPlant = plant as? FieldPlant ?: return
            if (fieldPlant.lastSowed == tick) {
                val maxp = fieldPlant.type.periods.sowing.max()
                val currentYearTick = Simulation.getYearTick() // Get the current year tick
                if (currentYearTick == maxp + 1) {
                    plant.currentHarvestEstimate = (plant.currentHarvestEstimate * SOW_PENALITY).toInt()
                } else if (currentYearTick == maxp + 2) {
                    plant.currentHarvestEstimate = (plant.currentHarvestEstimate * SOW_PENALITY).toInt()
                    plant.currentHarvestEstimate = (plant.currentHarvestEstimate * SOW_PENALITY).toInt()
                }
            }
        }
    }

    private fun calculateSunlightDamage(plant: Plant, tile: Tile) {
        val optimalSunlight = plant.type.optimalSunlight
        val sunlightBeyondComfort = maxOf(0, tile.sunlight - optimalSunlight)
        val steps = sunlightBeyondComfort / Config.SUNLIGHT_DAMAGE_UNIT

        var estimate = plant.currentHarvestEstimate
        var i = 0
        while (i < steps && estimate > 0) {
            // apply the per-step multiplier and floor to int each round
            estimate = (estimate * Config.SUNLIGHT_DAMAGE).toInt()
            i++
        }
        plant.currentHarvestEstimate = estimate
    }

    private fun calculateMoistureDamage(plant: Plant, tile: Tile, tick: Int) {
        val requiredMoisture = plant.type.requiredMoisture
        val moistureBelowRequired = maxOf(0, requiredMoisture - tile.soilMoisture)

        val damageAmount = Config.MOISTURE_DAMAGE * (moistureBelowRequired / Config.MOISTURE_DAMAGE_UNIT)
        if (tile.soilMoisture == 0) {
            plant.currentHarvestEstimate = 0
            if (tile.category == TileCategory.FIELD) {
                tile.plant = null
                tile.fallowUntil = tick + FALLOW_TIME
            }
            plant.dead = true
            return
        }
        plant.currentHarvestEstimate = maxOf(0, plant.currentHarvestEstimate - damageAmount)
    }

    private fun calculateMissedActionsDamage(plant: Plant, tile: Tile, tick: Int) {
        val actionOrder = mapOf(
            ActionType.WEEDING to ORDER_WEEDING,
            ActionType.CUTTING to ORDER_CUTTING,
            ActionType.MOWING to ORDER_MOWING,
            ActionType.IRRIGATING to ORDER_IRRIGATING,
            ActionType.HARVESTING to ORDER_HARVESTING
        )

        val missedActions = tile.missedActions
        val sortedMissedActions = missedActions.sortedBy { actionOrder[it] }.toMutableList()

        if (missedActions.isNotEmpty()) {
            Logger.logHarvestEstimateActionsIncomplete(tile, sortedMissedActions)
        } else {
            return
        }
        if (tile.category == TileCategory.FIELD) {
            applyFieldDamage(plant, tile, missedActions, tick)
        } else {
            applyPlantationDamage(plant, tile, missedActions, tick)
        }
    }

    private fun applyFieldDamage(plant: Plant, tile: Tile, missedActions: List<ActionType>, tick: Int) {
        if (ActionType.WEEDING in missedActions) {
            plant.currentHarvestEstimate = (plant.currentHarvestEstimate * Config.WEEDING_DAMAGE).toInt()
        }

        if (ActionType.HARVESTING in missedActions) {
            applyLateHarvestDamage(plant, tile, tick)
        }
    }

    private fun applyPlantationDamage(plant: Plant, tile: Tile, missedActions: List<ActionType>, tick: Int) {
        if (ActionType.CUTTING in missedActions) {
            plant.currentHarvestEstimate = (plant.currentHarvestEstimate * Config.CUTTING_DAMAGE).toInt()
        }
        if (ActionType.MOWING in missedActions) {
            plant.currentHarvestEstimate = (plant.currentHarvestEstimate * Config.MOWING_DAMAGE).toInt()
        }
        if (ActionType.HARVESTING in missedActions) {
            applyLateHarvestDamage(plant, tile, tick)
        }
    }

    private fun calculateIncidentDamage(plant: Plant, tile: Tile) {
        tile.incidentsApplied.sortBy { it.id() }
        tile.incidentsApplied.forEach { incident ->
            when (incident.incidentType()) {
                IncidentType.ANIMAL_ATTACK -> {
                    if (tile.category == TileCategory.FIELD || plant.type == PlantType.GRAPE) {
                        plant.currentHarvestEstimate =
                            (plant.currentHarvestEstimate * Config.ANIMAL_DAMAGE_FIELD_GRAPE).toInt()
                    } else {
                        plant.currentHarvestEstimate =
                            (plant.currentHarvestEstimate * Config.ANIMAL_DAMAGE_OTHER).toInt()
                    }
                }
                IncidentType.BEE_HAPPY -> {
                    if (incident !is BeeHappy) { return }
                    val pct = incident.effect()
                    val multiplier = 1.0 + (pct / HUNDRED)
                    if (plant.type in listOf(PlantType.PUMPKIN, PlantType.APPLE, PlantType.ALMOND, PlantType.CHERRY)) {
                        plant.currentHarvestEstimate =
                            (plant.currentHarvestEstimate * multiplier).toInt()
                    }
                }

                IncidentType.DROUGHT -> {
                    handleDrought(plant, tile)
                }
                else -> { return }
            }
        }
    }

    private fun handleDrought(plant: Plant, tile: Tile) {
        plant.currentHarvestEstimate = 0
        if (tile.category == TileCategory.FIELD) {
            tile.plant = null
        }
    }

    private fun applyLateHarvestDamage(plant: Plant, tile: Tile, tick: Int) {
        val maxHarvestTick = plant.type.periods.harvest.max() // max number tick in preferred period
        when (plant.type) {
            PlantType.POTATO, PlantType.PUMPKIN, PlantType.WHEAT, PlantType.OAT -> {
                applyHarvestDamageOnField(plant, tick, maxHarvestTick, tile)
            }

            else -> {
                applyLateHarvestDamageOnPlantation(plant, maxHarvestTick)
            }
        }
    }

    private fun applyHarvestDamageOnField(plant: Plant, tick: Int, maxHarvestTick: Int, tile: Tile) {
        val yearTick = Simulation.getYearTick()
        when (plant.type) {
            PlantType.POTATO, PlantType.PUMPKIN -> {
                if (yearTick == maxHarvestTick) {
                    plant.currentHarvestEstimate = 0
                    tile.plant = null
                    tile.fallowUntil = tick + FALLOW_TIME
                }
            }

            PlantType.WHEAT, PlantType.OAT -> {
                if (yearTick == maxHarvestTick || yearTick == maxHarvestTick + 1) {
                    plant.currentHarvestEstimate =
                        (plant.currentHarvestEstimate * Config.HARVEST_WHEAT_OAT_DAMAGE).toInt()
                }

                if (yearTick == maxHarvestTick + 2) {
                    plant.currentHarvestEstimate = 0
                    tile.plant = null
                    tile.fallowUntil = tick + FALLOW_TIME
                }
            }

            else -> {
                return
            }
        }
    }

    private fun applyLateHarvestDamageOnPlantation(plant: Plant, maxHarvestTick: Int) {
        val yearTick = Simulation.getYearTick()
        when (plant.type) {
            PlantType.APPLE -> {
                if (yearTick == maxHarvestTick) {
                    plant.currentHarvestEstimate =
                        (plant.currentHarvestEstimate * Config.HARVEST_APPLE_DAMAGE).toInt()
                }
                if (yearTick >= maxHarvestTick + 1) {
                    plant.currentHarvestEstimate = 0
                }
            }

            PlantType.ALMOND -> {
                if (yearTick == maxHarvestTick) {
                    plant.currentHarvestEstimate =
                        (plant.currentHarvestEstimate * Config.HARVEST_ALMOND_DAMAGE).toInt()
                }
                if (yearTick >= maxHarvestTick + 1) {
                    plant.currentHarvestEstimate = 0
                }
            }

            PlantType.CHERRY -> {
                if (yearTick == maxHarvestTick) {
                    plant.currentHarvestEstimate =
                        (plant.currentHarvestEstimate * Config.HARVEST_CHERRY_DAMAGE).toInt()
                }
                if (yearTick >= maxHarvestTick + 1) {
                    plant.currentHarvestEstimate = 0
                }
            }

            PlantType.GRAPE -> {
                applyHarvestDamageForGrape(plant, yearTick, maxHarvestTick)
            }

            else -> {
                return
            }
        }
    }

    private fun applyHarvestDamageForGrape(plant: Plant, yearTick: Int, maxHarvestTick: Int) {
        if (plant.type == PlantType.GRAPE) {
            if (yearTick in maxHarvestTick until maxHarvestTick + 3) {
                plant.currentHarvestEstimate =
                    (plant.currentHarvestEstimate * Config.HARVEST_GRAPE_DAMAGE).toInt()
            }
            if (yearTick >= maxHarvestTick + 3) {
                plant.currentHarvestEstimate = 0
            }
        }

        return
    }
}
