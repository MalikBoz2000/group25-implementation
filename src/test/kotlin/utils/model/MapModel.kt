package utils.model

import kotlinx.serialization.Serializable

@Serializable
data class MapModel(
    val tiles: List<TileModel> = emptyList()
)
