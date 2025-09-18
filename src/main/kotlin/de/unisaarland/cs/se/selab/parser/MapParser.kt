package de.unisaarland.cs.se.selab.parser
import de.unisaarland.cs.se.selab.parser.SimulationData
import de.unisaarland.cs.se.selab.tile.Tile
import de.unisaarland.cs.se.selab.tile.Coordinates



import org.json.JSONArray
import org.json.JSONObject


class MapParser {
    private val data: SimulationData = SimulationData()
    private val tilesById: MutableMap<Int, Tile> = mutableMapOf()
    private val tilesByCoordinates: MutableMap<Coordinates, Tile> = mutableMapOf()

    fun parse(jsonString: String): Boolean {
        TODO()
    }

    private fun parseTiles(tiles: JSONArray): Boolean {
        TODO()
    }

    private fun validateAndCreateTile(tile: JSONObject): Result<Tile> {
        TODO()
    }

    private fun validateKeySet(tile: JSONObject): Boolean {
        TODO()
    }

    private fun validateUniqueId(tileId: Int): Boolean {
        TODO()
    }

    private fun validateCoordinates(coords: Coordinates): Boolean {
        TODO()
    }

    private fun addAdjacentTiles(): Boolean {
        TODO()
    }

    private fun validateAdjacentTiles(): Boolean {
        TODO()
    }
}
