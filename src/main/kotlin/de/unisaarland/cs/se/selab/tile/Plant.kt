package de.unisaarland.cs.se.selab.tile

import de.unisaarland.cs.se.selab.enums.PlantType

abstract class Plant() {
    abstract val type: PlantType
    abstract var currentHarvestEstimate: Int

    //getters and setters by default for val and var
}