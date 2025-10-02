package de.unisaarland.cs.se.selab.tile

import de.unisaarland.cs.se.selab.enums.PlantType

/**
 * Represents Plantation Plant which is an extension of Plant as in Class diagram.
 *
 * @property type PlantType can be Apple/Almond/Cherry or Grape.
 * @property currentHarvestEstimate expected harvest of the plant.
 * @property lastCut tick plant was last cut. -1 := not yet cut
 * @property lastMowed tick plant was last mowed. -1 := not yet mowed
 * @property disabled if the plant is disabled due to a drought
 */
data class PlantationPlant(
    override val type: PlantType,
    override var currentHarvestEstimate: Int,
    override var dead: Boolean,
    var lastCut: Int = -1,
    var lastMowed: Int = -1,
    var disabled: Boolean = false
) : Plant(type, currentHarvestEstimate, dead)
