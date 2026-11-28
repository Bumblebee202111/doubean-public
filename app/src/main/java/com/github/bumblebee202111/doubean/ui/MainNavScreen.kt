package com.github.bumblebee202111.doubean.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import com.github.bumblebee202111.doubean.R
import com.github.bumblebee202111.doubean.feature.doulists.mydoulists.navigation.navigateToMyDouLists
import com.github.bumblebee202111.doubean.feature.login.navigation.navigateToLogin
import com.github.bumblebee202111.doubean.feature.settings.navigation.navigateToSettings
import com.github.bumblebee202111.doubean.model.user.User
import com.github.bumblebee202111.doubean.navigation.BottomNavSceneStrategy
import com.github.bumblebee202111.doubean.navigation.NavigationState
import com.github.bumblebee202111.doubean.navigation.Navigator
import com.github.bumblebee202111.doubean.navigation.TopLevelDestination
import com.github.bumblebee202111.doubean.navigation.UserDrawerHeader
import com.github.bumblebee202111.doubean.navigation.createDoubeanEntryProvider
import com.github.bumblebee202111.doubean.navigation.toEntries
import com.github.bumblebee202111.doubean.navigation.toNavKeyOrNull
import com.github.bumblebee202111.doubean.ui.common.LocalCanOpenUriInternally
import kotlinx.coroutines.launch

private const val NAV_SLIDE_DURATION_MS = 260
private const val NAV_FADE_IN_DURATION_MS = 210
private const val NAV_FADE_OUT_DURATION_MS = 150

@Composable
fun MainNavScreen(
    navigationState: NavigationState,
    navigator: Navigator,
    topLevelDestinations: List<TopLevelDestination>,
    topLevelRoutes: Set<NavKey>,
    modifier: Modifier = Modifier,
    pendingDeepLinkKey: NavKey? = null,
    onDeepLinkConsumed: () -> Unit = {},
    isLoggedIn: Boolean,
    fallbackUserName: String?,
    currentUser: User?,
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    LaunchedEffect(pendingDeepLinkKey) {
        if (pendingDeepLinkKey != null) {
            navigator.navigate(pendingDeepLinkKey)
            onDeepLinkConsumed()
        }
    }

    val currentKey by remember {
        derivedStateOf {
            val currentStack = navigationState.backStacks[navigationState.topLevelRoute]
            currentStack?.lastOrNull() ?: navigationState.topLevelRoute
        }
    }

    val topLevelContentKeys = remember(topLevelRoutes) {
        topLevelRoutes.map { it.toString() }.toSet()
    }

    val isTopLevel by remember {
        derivedStateOf { currentKey.toString() in topLevelContentKeys }
    }

    LaunchedEffect(isTopLevel) {
        if (!isTopLevel && drawerState.isOpen) {
            drawerState.close()
        }
    }

    val dialogStrategy = remember { DialogSceneStrategy<NavKey>() }
    val bottomNavStrategy = remember(topLevelRoutes, navigator, topLevelDestinations) {
        BottomNavSceneStrategy(topLevelRoutes, topLevelDestinations, navigator)
    }

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch {
            drawerState.close()
        }
    }

    val canOpenUriInternally = remember { { uri: String -> uri.toNavKeyOrNull() != null } }

    CompositionLocalProvider(LocalCanOpenUriInternally provides canOpenUriInternally) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = drawerState.isOpen,
            drawerContent = {
                NavigationDrawerSheet(
                    isLoggedIn = isLoggedIn,
                    fallbackUserName = fallbackUserName,
                    currentUser = currentUser,
                    onHeaderClick = {
                        scope.launch { drawerState.close() }
                        if (isLoggedIn) {
                            navigator.navigate(TopLevelDestination.Me.route as NavKey)
                        } else {
                            navigator.navigateToLogin()
                        }
                    },
                    onCollectClick = {
                        scope.launch { drawerState.close() }
                        navigator.navigateToMyDouLists()
                    },
                    onSettingsClick = {
                        scope.launch { drawerState.close() }
                        navigator.navigateToSettings()
                    }
                )
            }
        ) {
            NavDisplay(
                entries = navigationState.toEntries(
                    createDoubeanEntryProvider(navigator) {
                        scope.launch { drawerState.open() }
                    }
                ),
                onBack = { navigator.goBack() },
                sceneStrategies = listOf(dialogStrategy, bottomNavStrategy),
                transitionSpec = {
                    (slideInHorizontally(
                        animationSpec = tween(NAV_SLIDE_DURATION_MS, easing = FastOutSlowInEasing),
                        initialOffsetX = { it / 10 },
                    ) + fadeIn(tween(NAV_FADE_IN_DURATION_MS))) togetherWith
                            (slideOutHorizontally(
                                animationSpec = tween(
                                    NAV_SLIDE_DURATION_MS,
                                    easing = FastOutSlowInEasing
                                ),
                                targetOffsetX = { -it / 20 },
                            ) + fadeOut(tween(NAV_FADE_OUT_DURATION_MS)))
                },
                popTransitionSpec = {
                    (slideInHorizontally(
                        animationSpec = tween(NAV_SLIDE_DURATION_MS, easing = FastOutSlowInEasing),
                        initialOffsetX = { -it / 20 },
                    ) + fadeIn(tween(NAV_FADE_IN_DURATION_MS))) togetherWith
                            (slideOutHorizontally(
                                animationSpec = tween(
                                    NAV_SLIDE_DURATION_MS,
                                    easing = FastOutSlowInEasing
                                ),
                                targetOffsetX = { it / 10 },
                            ) + fadeOut(tween(NAV_FADE_OUT_DURATION_MS)))
                },
                modifier = modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun NavigationDrawerSheet(
    isLoggedIn: Boolean,
    fallbackUserName: String?,
    currentUser: User?,
    onHeaderClick: () -> Unit,
    onCollectClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    ModalDrawerSheet(modifier = Modifier.widthIn(max = 300.dp)) {
        Column(modifier = Modifier.fillMaxHeight()) {
            UserDrawerHeader(
                isLoggedIn = isLoggedIn,
                fallbackUserName = fallbackUserName,
                currentUser = currentUser,
                onHeaderClick = onHeaderClick,
            )
            HorizontalDivider()
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp)
            ) {
                NavigationDrawerItem(
                    label = { Text(stringResource(id = R.string.title_slide_menu_collect)) },
                    selected = false,
                    onClick = onCollectClick,
                    icon = { Icon(Icons.Outlined.Collections, contentDescription = null) },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }
            HorizontalDivider()
            NavigationDrawerItem(
                label = { Text(text = stringResource(id = R.string.settings)) },
                selected = false,
                icon = { Icon(Icons.Outlined.Settings, contentDescription = null) },
                onClick = onSettingsClick,
                modifier = Modifier
                    .padding(vertical = 8.dp)
                    .padding(NavigationDrawerItemDefaults.ItemPadding)
            )
        }
    }
}