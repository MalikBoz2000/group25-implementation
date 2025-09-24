package utils.model

import kotlinx.serialization.Serializable

@Serializable
data class CloudModel(
    val id: Int = 0,
    val location: Int,
    val duration: Int = -1,
    val amount: Int = 1
)
