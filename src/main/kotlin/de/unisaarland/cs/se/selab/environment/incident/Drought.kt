package de.unisaarland.cs.se.selab.environment.incident

import de.unisaarland.cs.se.selab.environment.incident.Incident

class Drought(

    id : Int ,
    tick : Int ,
    location : Tile ,
    radius : Int ,
    private val tilesByCoordinates: Map<Coordinates, Tile>
): Incident(id ,tick ,location ,radius){


    override fun execute(): Unit {

        val affectedTile =  getLocation().coordinates

        val affectedNeighbors = affectedTile.getAdjacents(getRadius()) + affectedTile

        val coordinateToTile = affectedNeighbors.mapNotNull { coordinate ->
            tilesByCoordinates[coordinate]
        }

        val hasFieldOrPlantation = coordinateToTile.any {
            it.category == TileCategory.FIELD || it.category == TileCategory.PLANTATION
        }

        if (!hasFieldOrPlantation) return


        coordinateToTile.forEach {
            tile ->
            if (tile.category == TileCategory.PLANTATION || tile.category == TileCategory.FIELD) {
                tile.soilMoisture = 0

            }
            when (tile.category) {
                TileCategory.FIELD -> {
                    if (tile.plant is FieldPlant) {
                        val field = tile.plant as FieldPlant
                        field.fallowUntil = 4 // no idea what should it be
                        tile.plant?.currentHarvestEstimate = 0
                    }

                    tile.plant = null
                }

                TileCategory.PLANTATION -> {
                    if (tile.plant is PlantationPlant) {
                        val plantation = tile.plant as PlantationPlant
                        plantation.disabled = true   // this tile can't be used for rest simulation
                        tile.plant?.currentHarvestEstimate = 0
                    }

                    tile.plant = null
                }

                else -> {
                    // do nothing for VILLAGE, FOREST, MEADOW , ROAD and FARMSTEAD
                }
            }
        }
        logger.logImportant(
            "Incident: Incident ${getId()} of type ${IncidentType.DROUGHT} " +
                    "happened and affected tiles ${coordinateToTile.map { it.id }}"
        )

    }

}