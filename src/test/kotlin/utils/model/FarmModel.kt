package utils.model

import kotlinx.serialization.Serializable

@Serializable
data class FarmModel(
    val id: Int = 0,
    val name: String? = "Model",
    val farmsteads: List<Int> = emptyList(),
    val fields: List<Int> = emptyList(),
    val plantations: List<Int> = emptyList(),
    val machines: List<MachineModel>,
    val sowingPlans: List<SowingPlanModel> = emptyList()
)
