package utils.model

import kotlinx.serialization.Serializable

@Serializable
data class CoordinatesModel(
    val x: Int = 0,
    val y: Int = 0
)
