package com.github.bumblebee202111.doubean.navigation

import androidx.navigation3.runtime.NavKey
import kotlin.reflect.KClass

class Navigator(val state: NavigationState) {
    fun navigate(key: NavKey) {
        if (key in state.visibleTopLevelRoutes) {
            state.topLevelRoute = key
        } else {
            state.backStacks[state.topLevelRoute]?.add(key)
        }
    }

    fun goBack() {
        val currentStack = state.backStacks[state.topLevelRoute]
            ?: error("Stack for ${state.topLevelRoute} not found")
        val currentRoute = currentStack.last()

        if (currentRoute == state.topLevelRoute) {
            state.topLevelRoute = state.startRoute
        } else {
            currentStack.removeLastOrNull()
            if (currentStack.size <= 1 && state.topLevelRoute !in state.visibleTopLevelRoutes) {
                state.topLevelRoute = state.startRoute
            }
        }
    }

    fun popUpTo(routeClass: KClass<out NavKey>, inclusive: Boolean = false) {
        val currentStack = state.backStacks[state.topLevelRoute] ?: return

        val index = currentStack.indexOfLast { it::class == routeClass }
        if (index != -1) {
            val dropCount = currentStack.size - index - (if (inclusive) 0 else 1)
            repeat(dropCount) {
                currentStack.removeLastOrNull()
            }
        }
    }
}