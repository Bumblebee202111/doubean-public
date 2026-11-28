package com.github.bumblebee202111.doubean.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation3.runtime.NavKey
import com.github.bumblebee202111.doubean.model.user.User
import com.github.bumblebee202111.doubean.navigation.Navigator
import com.github.bumblebee202111.doubean.navigation.TopLevelDestination
import com.github.bumblebee202111.doubean.navigation.rememberNavigationState
import com.github.bumblebee202111.doubean.ui.common.SnackbarManager

private val SHORT_NAV_BAR_HEIGHT = 64.dp

@Composable
fun DoubeanApp(
    snackbarManager: SnackbarManager,
    startRoute: NavKey,
    topLevelDestinations: List<TopLevelDestination>,
    isLoggedIn: Boolean,
    fallbackUserName: String?,
    currentUser: User?,
    pendingDeepLinkKey: NavKey? = null,
    onDeepLinkConsumed: () -> Unit = {},
) {
    val snackbarHostState = remember { SnackbarHostState() }

    val topLevelRoutes = remember(topLevelDestinations) {
        topLevelDestinations.map { it.route as NavKey }.toSet()
    }

    val navigationState = rememberNavigationState(
        startRoute = startRoute,
        topLevelRoutes = topLevelRoutes
    )

    val navigator = remember { Navigator(navigationState) }

    val isBottomBarVisible by remember(navigationState, topLevelRoutes, topLevelDestinations.size) {
        derivedStateOf {
            if (topLevelDestinations.size <= 1) return@derivedStateOf false
            val currentStack = navigationState.backStacks[navigationState.topLevelRoute]
            val currentRoute = currentStack?.lastOrNull() ?: navigationState.topLevelRoute
            currentRoute in topLevelRoutes
        }
    }
    val snackbarBottomOffset by animateDpAsState(
        targetValue = if (isBottomBarVisible) SHORT_NAV_BAR_HEIGHT else 0.dp,
        label = "snackbarBottomOffset",
    )

    val currentMessage by snackbarManager.currentMessage.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    val messageToDisplay = currentMessage?.getString()
    LaunchedEffect(currentMessage, snackbarHostState, lifecycleOwner) {
        if (currentMessage != null && messageToDisplay != null) {
            lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                val result = snackbarHostState.showSnackbar(message = messageToDisplay)
                if (result == SnackbarResult.Dismissed && snackbarManager.currentMessage.value == currentMessage) {
                    snackbarManager.messageShown()
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        MainNavScreen(
            navigationState = navigationState,
            navigator = navigator,
            topLevelDestinations = topLevelDestinations,
            topLevelRoutes = topLevelRoutes,
            pendingDeepLinkKey = pendingDeepLinkKey,
            onDeepLinkConsumed = onDeepLinkConsumed,
            isLoggedIn = isLoggedIn,
            fallbackUserName = fallbackUserName,
            currentUser = currentUser,
            modifier = Modifier.fillMaxSize()
        )

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .systemBarsPadding()
                .padding(bottom = snackbarBottomOffset)
        )
    }
}