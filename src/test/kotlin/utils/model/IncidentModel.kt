package utils.model

import de.unisaarland.cs.se.selab.enums.IncidentType
import kotlinx.serialization.Serializable

@Serializable
data class IncidentModel(
    val id: Int = 0,
    val type: IncidentType,
    val tick: Int = 1,
    val location: Int = 0,
    val radius: Int = 0,
    val duration: Int = -1,
    val amount: Int = 1,
    val effect: Int = 1,
    val machineId: Int = 0
)
