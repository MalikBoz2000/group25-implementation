package de.unisaarland.cs.se.selab.enums
import de.unisaarland.cs.se.selab.core.Config

/**
 * Represents the eight cardinal and intercardinal directions with their corresponding angles.
 *
 * This enum class provides a clear and type-safe way to handle direction values.
 *
 * @property angle The angle in degrees (0-360) corresponding to the direction.
 */
enum class Direction(val angle: Int) {
    N(Config.N),
    NE(Config.NE),
    E(Config.E),
    SE(Config.SE),
    S(Config.S),
    SW(Config.SW),
    W(Config.W),
    NW(Config.NW);

    /**
     * Companion object containing utility functions for the Direction enum.
     *
     * Currently, provides:
     * - [fromDegrees]: get the Direction corresponding to a given angle in degrees.
     */
    companion object {
        /**
         * Returns the Direction corresponding to the given angle in degrees.
         * Returns null if no matching Direction exists.
         *
         * @param degrees the angle in degrees
         * @return the matching Direction or null
         */
        fun fromDegrees(degrees: Int): Direction? = values().find { it.angle == degrees }
    }
}
