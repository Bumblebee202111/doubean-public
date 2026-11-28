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
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope


class BottomNavScene(
    val entry: NavEntry<NavKey>,
    override val previousEntries: List<NavEntry<NavKey>>,
    val navigator: Navigator,
    val topLevelDestinations: List<TopLevelDestination>,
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
                        val selected = destination.route == navigator.state.topLevelRoute
                        ShortNavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                                    contentDescription = null
                                )
                            },
                            label = { Text(stringResource(destination.labelResId)) },
                            selected = selected,
                            onClick = { navigator.navigate(destination.route as NavKey) }
                        )
                    }
                }
            }
        }
    }
}


class BottomNavSceneStrategy(
    private val topLevelRoutes: Set<NavKey>,
    private val topLevelDestinations: List<TopLevelDestination>,
    private val navigator: Navigator,
) : SceneStrategy<NavKey> {

    override fun SceneStrategyScope<NavKey>.calculateScene(entries: List<NavEntry<NavKey>>): Scene<NavKey>? {
        val currentEntry = entries.lastOrNull() ?: return null

        val currentStack = navigator.state.backStacks[navigator.state.topLevelRoute]
        val currentRoute = currentStack?.lastOrNull() ?: navigator.state.topLevelRoute

        val isTopLevel = currentRoute in topLevelRoutes

        if (isTopLevel) {
            return BottomNavScene(
                entry = currentEntry,
                previousEntries = entries.dropLast(1),
                navigator = navigator,
                topLevelDestinations = topLevelDestinations
            )
        }

        return null
    }
}