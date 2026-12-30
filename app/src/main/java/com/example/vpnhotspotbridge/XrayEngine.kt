package com.example.vpnhotspotbridge

/**
 * Adapter boundary for a maintained Android Xray-core binding.
 * Implement start(configJson), stop(), and status() using a pinned library.
 * Do not shell out to an arbitrary downloaded binary.
 */
interface XrayEngine {
    suspend fun start(configJson: String)
    suspend fun stop()
    suspend fun isRunning(): Boolean
}

/** Placeholder deliberately fails closed until a real core adapter is wired in. */
class MissingXrayEngine : XrayEngine {
    override suspend fun start(configJson: String) {
        error("Xray adapter is not installed. Integrate a maintained Android Xray-core binding.")
    }
    override suspend fun stop() = Unit
    override suspend fun isRunning() = false
}
