package utils.model

import kotlinx.serialization.Serializable

@Serializable
data class ScenarioModel(
    val clouds: List<CloudModel> = emptyList(),
    val incidents: List<IncidentModel> = emptyList()
)
