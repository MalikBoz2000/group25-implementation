package de.unisaarland.cs.se.selab.tile

import de.unisaarland.cs.se.selab.enums.PlantType

/**
 * Represents Plant as in Class diagram.
 *
 * @property type A unique integer identifier for each farm.
 * @property currentHarvestEstimate The unique name of the farm.

 */

open class Plant(
    open val type: PlantType,
    open var currentHarvestEstimate: Int,
    open var dead: Boolean
)
