package com.github.bumblebee202111.doubean.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.serialization.NavKeySerializer

@Composable
fun rememberNavigationState(
    startRoute: NavKey,
    visibleTopLevelRoutes: Set<NavKey>,
): NavigationState {
    val topLevelRouteState = rememberSerializable(stateSerializer = NavKeySerializer()) {
        mutableStateOf(startRoute)
    }

    val backStacks = TopLevelDestination.entries.associate { destination ->
        val routeKey = destination.route
        routeKey to key(routeKey) {
            rememberNavBackStack(routeKey)
        }
    }

    val navigationState = remember {
        NavigationState(
            startRoute = startRoute,
            topLevelRoute = topLevelRouteState,
            visibleTopLevelRoutes = visibleTopLevelRoutes,
            backStacks = backStacks,
        )
    }

    SideEffect {
        if (navigationState.startRoute != startRoute) {
            navigationState.startRoute = startRoute
        }
        if (navigationState.visibleTopLevelRoutes != visibleTopLevelRoutes) {
            navigationState.visibleTopLevelRoutes = visibleTopLevelRoutes
        }

        val currentStack = navigationState.backStacks[navigationState.topLevelRoute]
        if (navigationState.topLevelRoute !in visibleTopLevelRoutes &&
            (currentStack == null || currentStack.size <= 1)
        ) {
            navigationState.topLevelRoute = startRoute
        }
    }

    return navigationState
}

class NavigationState(
    startRoute: NavKey,
    topLevelRoute: MutableState<NavKey>,
    visibleTopLevelRoutes: Set<NavKey>,
    val backStacks: Map<NavKey, NavBackStack<NavKey>>,
) {
    var startRoute: NavKey by mutableStateOf(startRoute)
    var topLevelRoute: NavKey by topLevelRoute
    var visibleTopLevelRoutes: Set<NavKey> by mutableStateOf(visibleTopLevelRoutes)

    val currentRoute: NavKey
        get() = backStacks[topLevelRoute]?.lastOrNull() ?: topLevelRoute

    val isAtTopLevel: Boolean
        get() = currentRoute in visibleTopLevelRoutes

    val stacksInUse: List<NavKey>
        get() = if (topLevelRoute == startRoute) {
            listOf(startRoute)
        } else {
            listOf(startRoute, topLevelRoute)
        }
}

@Composable
fun NavigationState.toEntries(
    entryProvider: (NavKey) -> NavEntry<NavKey>,
): List<NavEntry<NavKey>> {
    val decoratedEntries = backStacks.mapValues { (_, stack) ->
        val decorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator<NavKey>(),
            rememberViewModelStoreNavEntryDecorator()
        )
        rememberDecoratedNavEntries(
            backStack = stack,
            entryDecorators = decorators,
            entryProvider = entryProvider
        )
    }

    return stacksInUse
        .flatMap { decoratedEntries[it] ?: emptyList() }
}