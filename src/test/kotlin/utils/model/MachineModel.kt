package utils.model

import de.unisaarland.cs.se.selab.enums.ActionType
import de.unisaarland.cs.se.selab.enums.PlantType
import kotlinx.serialization.Serializable

@Serializable
data class MachineModel(
    val id: Int = 0,
    val name: String? = "Model",
    val actions: List<ActionType> = emptyList(),
    val plants: List<PlantType> = emptyList(),
    val duration: Int = 1,
    val location: Int = 0
)
