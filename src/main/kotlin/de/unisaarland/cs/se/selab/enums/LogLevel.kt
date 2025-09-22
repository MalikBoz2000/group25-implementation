package de.unisaarland.cs.se.selab.enums
/**
 * Enum representing different log levels.
 */
enum class LogLevel {
    INFO,
    IMPORTANT,
    DEBUG;

    /**
     * Companion object containing utility functions for the LogLevel enum.
     */
    companion object {
        /**
         * Checks if a log level exists by given String.
         *
         * @param level The string to check.
         * @return true if it exists, false otherwise.
         */
        fun exists(level: String): Boolean =
            enumValues<LogLevel>().any { it.name.equals(level, ignoreCase = true) }
    }
}
