package de.unisaarland.cs.se.selab.enums
/**
 * log levels for logger
 */
enum class LogLevel {
    INFO,
    IMPORTANT,
    DEBUG;

    /**
     * actions
     */
    companion object {
        fun exists(level: String): Boolean {
            try {
                valueOf(level)
                return true
            } catch (e: IllegalArgumentException) {
                return false
            }
        }
    }
}
