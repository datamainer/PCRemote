package com.example.pcremote.model

import androidx.annotation.DrawableRes
import com.example.pcremote.R

/**
 * Operating systems reported by the desktop PC server over LAN.
 */
enum class ServerOs(val displayName: String) {
    WINDOWS_11("Windows 11"),
    WINDOWS_10("Windows 10"),
    LINUX("Linux"),
    MACOS("macOS")
}

/**
 * Current host state shown in the top header.
 * When a LAN ping fails, [lastKnownOs] stays unchanged (remembering the previous machine)
 * while [isOnline] transitions to false.
 */
data class PcStatusState(
    val lastKnownOs: ServerOs = ServerOs.WINDOWS_11,
    val isOnline: Boolean = false,
    val hostIp: String = "192.168.1.106"
)

/**
 * Represents a favorite application synced/parsed from the PC server.
 */
data class FavoriteAppItem(
    val id: String,
    val name: String,
    val command: String,
    @DrawableRes val iconRes: Int? = null
)

object DefaultApps {
    val favorites: List<FavoriteAppItem> = listOf(
        FavoriteAppItem(
            id = "spotify",
            name = "Spotify",
            command = "Spotify",
            iconRes = R.drawable.spotify
        ),
        FavoriteAppItem(
            id = "steam",
            name = "Steam",
            command = "Steam",
            iconRes = R.drawable.steam
        ),
        FavoriteAppItem(
            id = "chrome",
            name = "Chrome",
            command = "Chrome",
            iconRes = R.drawable.chrome
        )
    )

    val allApps: List<FavoriteAppItem> = favorites + listOf(
        FavoriteAppItem(
            id = "minecraft",
            name = "Minecraft",
            command = "Minecraft",
            iconRes = null
        )
    )
}

/**
 * Single-choice display topology options for the Monitor mode tweak.
 */
enum class MonitorMode(val label: String, val command: String) {
    MAIN_ONLY("Main only", "monitor:main"),
    MIRROR("Mirror", "monitor:mirror"),
    EXPAND("Expand", "monitor:expand")
}
