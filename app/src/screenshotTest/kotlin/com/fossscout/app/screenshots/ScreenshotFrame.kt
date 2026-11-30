package com.fossscout.app.screenshots

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.fossscout.app.R
import com.fossscout.core.ui.theme.FossScoutTheme

enum class NavDestination(val labelRes: Int, val icon: ImageVector) {
    DISCOVER(R.string.nav_discover, Icons.Filled.Search),
    INVENTORY(R.string.nav_inventory, Icons.AutoMirrored.Filled.List),
    SAVED(R.string.nav_saved, Icons.Filled.Star),
    STORES(R.string.nav_stores, Icons.Filled.ShoppingCart),
    SETTINGS(R.string.nav_settings, Icons.Filled.Settings),
    ABOUT(R.string.nav_about, Icons.Filled.Info),
}

/**
 * Screen shell for captures only. Production navigation stays in
 * `FossScoutApp.kt`; this copy keeps the screens renderable without
 * `AppContainer`.
 */
@Composable
fun ScreenshotFrame(
    destination: NavDestination,
    content: @Composable (Modifier) -> Unit,
) {
    FossScoutTheme(darkTheme = false) {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    NavDestination.entries.forEach { item ->
                        val label = stringResource(item.labelRes)
                        NavigationBarItem(
                            selected = item == destination,
                            onClick = {},
                            icon = { Icon(item.icon, contentDescription = label) },
                            label = { Text(label) },
                        )
                    }
                }
            },
        ) { innerPadding ->
            content(Modifier.padding(innerPadding))
        }
    }
}
