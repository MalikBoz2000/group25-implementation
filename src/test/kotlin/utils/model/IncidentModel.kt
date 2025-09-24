package utils.model

import de.unisaarland.cs.se.selab.enums.IncidentType
import kotlinx.serialization.Serializable

@Serializable
data class IncidentModel(
    val id: Int = 0,
    val type: IncidentType,
    val tick: Int = 1,
    val location: Int = 0,
    val radius: Int? = null,
    val duration: Int? = null,
    val amount: Int? = null,
    val effect: Int? = null,
    val machineId: Int? = null
)
