package utils.model

import de.unisaarland.cs.se.selab.enums.PlantType
import kotlinx.serialization.Serializable

@Serializable
data class SowingPlanModel(
    val id: Int = 0,
    val tick: Int = 0,
    val plant: PlantType?,
    val fields: List<Int>? = emptyList(),
    val location: Int? = 0,
    val radius: Int? = 0
)
