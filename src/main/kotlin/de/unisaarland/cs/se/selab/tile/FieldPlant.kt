package de.unisaarland.cs.se.selab.tile

import de.unisaarland.cs.se.selab.enums.PlantType

data class FieldPlant(
    override val type: PlantType,
    override var currentHarvestEstimate: Int,
    var lastWeed: Int = -1,
    var lastSowed: Int = -1,
    var fallowUntil: Int = -1
) : Plant()