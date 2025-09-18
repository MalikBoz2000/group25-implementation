package de.unisaarland.cs.se.selab.enums

enum class LogLevel {
    INFO,
    IMPORTANT,
    DEBUG;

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
