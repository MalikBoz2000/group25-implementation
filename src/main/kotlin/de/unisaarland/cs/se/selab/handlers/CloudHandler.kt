package de.unisaarland.cs.se.selab.handlers
import  de.unisaarland.cs.se.selab.environment.Cloud
import  de.unisaarland.cs.se.selab.tile.Tile
import  de.unisaarland.cs.se.selab.enums.Direction


class CloudHandler(private val cloudsById: MutableMap<Int, Cloud>) {

    fun updateClouds() {
        TODO()
    }

    private fun canRain(cloud: Cloud, tile: Tile): Boolean {
        TODO()
    }

    private fun rain(cloud: Cloud, tile: Tile): Int {
        TODO()
    }

    private fun shouldDissipate(cloud: Cloud): Boolean {
        TODO()
    }

    private fun dissipate(cloud: Cloud) {
        TODO()
    }

    private fun canMove(cloud: Cloud, direction: Direction): Tile? {
        TODO()
    }

    private fun reduceSunlight(cloud: Cloud, tile: Tile, amount: Int): Int {
        TODO()
    }

    private fun getAdjacentCloud(target: Tile): Cloud? {
        TODO()
    }

    private fun move(cloud: Cloud, targetTile: Tile) {
        TODO()
    }

    private fun merge(original: Cloud, other: Cloud): Cloud {
        TODO()
    }
}