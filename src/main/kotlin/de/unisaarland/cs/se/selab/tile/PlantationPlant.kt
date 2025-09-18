package de.unisaarland.cs.se.selab.tile

import de.unisaarland.cs.se.selab.enums.PlantType


data class PlantationPlant(
    override val type: PlantType,
    override var currentHarvestEstimate: Int,
    var lastCut: Int = -1,
    var lastMowed: Int = -1,
    var disabled: Boolean = false
) : Plant()