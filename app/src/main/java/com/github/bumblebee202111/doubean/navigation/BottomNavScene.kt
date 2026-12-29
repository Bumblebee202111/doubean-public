package com.github.bumblebee202111.doubean.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material3.Icon
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.NavMetadataKey
import androidx.navigation3.runtime.get
import androidx.navigation3.runtime.metadata
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope


data class BottomNavScene(
    val entry: NavEntry<NavKey>,
    override val previousEntries: List<NavEntry<NavKey>>,
    val topLevelDestinations: List<TopLevelDestination>,
    val selectedDestination: TopLevelDestination,
    val navigator: Navigator,
) : Scene<NavKey> {

    override val key: Any = "BottomNavSceneKey"

    override val entries: List<NavEntry<NavKey>> = listOf(entry)

    override val content: @Composable () -> Unit = {
        val showBottomBar = topLevelDestinations.size > 1
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (showBottomBar) {
                            Modifier.consumeWindowInsets(WindowInsets.navigationBars)
                        } else {
                            Modifier
                        }
                    )
            ) {
                entry.Content()
            }

            if (showBottomBar) {
                ShortNavigationBar {
                    topLevelDestinations.forEach { destination ->
                        val selected = destination == selectedDestination
                        ShortNavigationBarItem(
                            icon = {
                                Icon(
                                    painter = painterResource(
                                        if (selected) destination.selectedIconResId else destination.unselectedIconResId
                                    ),
                                    contentDescription = null
                                )
                            },
                            label = { Text(stringResource(destination.labelResId)) },
                            selected = selected,
                            onClick = { navigator.navigate(destination.route) }
                        )
                    }
                }
            }
        }
    }
}


class BottomNavSceneStrategy(
    private val topLevelDestinations: List<TopLevelDestination>,
    private val navigator: Navigator,
) : SceneStrategy<NavKey> {

    override fun SceneStrategyScope<NavKey>.calculateScene(entries: List<NavEntry<NavKey>>): Scene<NavKey>? {
        val currentEntry = entries.lastOrNull() ?: return null
        val destination = currentEntry.metadata[TopLevelDestinationKey] ?: return null
        if (destination !in topLevelDestinations) return null

        return BottomNavScene(
            entry = currentEntry,
            previousEntries = entries.dropLast(1),
            topLevelDestinations = topLevelDestinations,
            selectedDestination = destination,
            navigator = navigator,
        )
    }

    companion object {
        object TopLevelDestinationKey : NavMetadataKey<TopLevelDestination>

        fun topLevelDestination(destination: TopLevelDestination): Map<String, Any> = metadata {
            put(TopLevelDestinationKey, destination)
        }
    }
}