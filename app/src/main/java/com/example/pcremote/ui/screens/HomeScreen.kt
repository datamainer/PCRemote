package com.example.pcremote.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.pcremote.ApplicationsBottomSheet
import com.example.pcremote.model.DefaultApps
import com.example.pcremote.model.FavoriteAppItem
import com.example.pcremote.model.MonitorMode
import com.example.pcremote.model.PcStatusState
import com.example.pcremote.ui.components.FavoriteAppsBlock
import com.example.pcremote.ui.components.HostStatusHeader
import com.example.pcremote.ui.components.MonitorModeBlock
import com.example.pcremote.ui.components.PowerControlsBlock
import com.example.pcremote.ui.theme.PCRemoteTheme

@Composable
fun HomeScreen(
    statusState: PcStatusState = PcStatusState(),
    favoriteApps: List<FavoriteAppItem> = DefaultApps.favorites,
    allApps: List<FavoriteAppItem> = DefaultApps.allApps,
    selectedMonitorMode: MonitorMode = MonitorMode.MAIN_ONLY,
    onMonitorModeSelected: (MonitorMode) -> Unit = {},
    onPowerOff: () -> Unit = {},
    onPowerOn: () -> Unit = {},
    onCommand: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showAllAppsSheet by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        HostStatusHeader(status = statusState)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            PowerControlsBlock(
                onPowerOff = onPowerOff,
                onPowerOn = onPowerOn
            )

            FavoriteAppsBlock(
                apps = favoriteApps,
                onAppClick = { app -> onCommand(app.command) },
                onViewAllClick = { showAllAppsSheet = true }
            )

            MonitorModeBlock(
                selectedMode = selectedMonitorMode,
                onModeSelected = { mode ->
                    onMonitorModeSelected(mode)
                    onCommand(mode.command)
                }
            )

            Spacer(modifier = Modifier.height(100.dp))
        }
    }

    if (showAllAppsSheet) {
        ApplicationsBottomSheet(
            apps = allApps,
            onDismiss = { showAllAppsSheet = false },
            onAppClick = { app ->
                onCommand(app.command)
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    PCRemoteTheme(dynamicColor = false) {
        HomeScreen()
    }
}
