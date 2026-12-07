package com.example.pcremote.network

import com.example.pcremote.model.PcStatusState
import com.example.pcremote.model.ServerOs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Result returned by a future LAN ping / server handshake packet.
 */
data class LanPingResult(
    val isReachable: Boolean,
    val detectedOs: ServerOs? = null
)

/**
 * Stubbed LAN status monitor.
 * Defaults to the previously known machine (Windows 11) in Offline state.
 * In the future, feed real LAN ping responses into [applyPingResult].
 */
class LocalNetworkStatusTracker(
    initialHostIp: String = "192.168.1.106"
) {
    private val _statusState = MutableStateFlow(
        PcStatusState(
            lastKnownOs = ServerOs.WINDOWS_11,
            isOnline = false,
            hostIp = initialHostIp
        )
    )
    val statusState: StateFlow<PcStatusState> = _statusState.asStateFlow()

    /**
     * Stubbed ping call — currently reports unreachable so the UI displays
     * the previous machine (Windows 11) with Offline status.
     */
    suspend fun pingHostStub(): LanPingResult {
        val stubResult = LanPingResult(
            isReachable = false,
            detectedOs = null
        )
        applyPingResult(stubResult)
        return stubResult
    }

    /**
     * Updates connection state from a LAN ping result.
     * If ping fails, [PcStatusState.lastKnownOs] is preserved and only [PcStatusState.isOnline]
     * changes to false.
     */
    fun applyPingResult(result: LanPingResult) {
        _statusState.update { current ->
            if (result.isReachable) {
                current.copy(
                    lastKnownOs = result.detectedOs ?: current.lastKnownOs,
                    isOnline = true
                )
            } else {
                current.copy(
                    isOnline = false
                )
            }
        }
    }
}
