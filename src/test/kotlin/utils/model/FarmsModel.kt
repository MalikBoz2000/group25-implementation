package utils.model

import kotlinx.serialization.Serializable

@Serializable
data class FarmsModel(
    val farms: List<FarmModel> = emptyList()
)
