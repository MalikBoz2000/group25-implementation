package de.unisaarland.cs.se.selab.tile

import de.unisaarland.cs.se.selab.enums.PlantType

/**
 * Represents Field Plant as in Class diagram.
 *
 * @property type PlantType can be POTATO/WHEAT/OAT or PUMPKIN.
 * @property currentHarvestEstimate the current harvest estimate of the plant.
 * @property dead whether the plant is dead or not due to moisture.
 * @property lastWeed tick when it was last weed.
 * @property lastSowed tick when it was last sowed.
 */

data class FieldPlant(
    override val type: PlantType,
    override var currentHarvestEstimate: Int,
    override var dead: Boolean,
    var lastWeed: Int = -1,
    var lastSowed: Int = -1,
) : Plant(type, currentHarvestEstimate, dead)
