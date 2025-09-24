package utils.model

import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.TileCategory
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TileModel(
    val id: Int = 0,
    val coordinates: CoordinatesModel = CoordinatesModel(),
    val category: TileCategory,
    val farm: Int = 0,
    val airflow: Boolean = false,
    val direction: TileDirection? = null,
    val capacity: Int? = null,
    val plant: PlantType? = null,
    val possiblePlants: List<PlantType> = emptyList(),
    val shed: Boolean? = null
) {
    enum class TileDirection(val value: String) {
        @SerialName("0")
        N("0"),

        @SerialName("45")
        NE("45"),

        @SerialName("90")
        E("90"),

        @SerialName("135")
        SE("135"),

        @SerialName("180")
        S("180"),

        @SerialName("225")
        SW("225"),

        @SerialName("270")
        W("270"),

        @SerialName("315")
        NW("315")
    }
}
