package com.github.bumblebee202111.doubean.feature.settings

import android.content.Context
import android.os.Build
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.bumblebee202111.doubean.BuildConfig
import com.github.bumblebee202111.doubean.R
import com.github.bumblebee202111.doubean.model.AppTab
import com.github.bumblebee202111.doubean.model.theme.ThemeMode
import com.github.bumblebee202111.doubean.navigation.TopLevelDestination
import com.github.bumblebee202111.doubean.ui.component.BackButton
import com.github.bumblebee202111.doubean.ui.component.CheckboxItem
import com.github.bumblebee202111.doubean.ui.component.ClickablePreferenceItem
import com.github.bumblebee202111.doubean.ui.component.DangerButtonPreferenceItem
import com.github.bumblebee202111.doubean.ui.component.DoubeanTextButton
import com.github.bumblebee202111.doubean.ui.component.DoubeanTopAppBar
import com.github.bumblebee202111.doubean.ui.component.InfoDialog
import com.github.bumblebee202111.doubean.ui.component.PreferenceCategoryHeader
import com.github.bumblebee202111.doubean.ui.component.PreferenceGroup
import com.github.bumblebee202111.doubean.ui.component.RadioButtonItem
import com.github.bumblebee202111.doubean.ui.component.SelectionDialog
import com.github.bumblebee202111.doubean.ui.component.SwitchPreferenceItem
import com.github.bumblebee202111.doubean.util.OpenInUtils

@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    onGroupDefaultNotificationsPreferencesSettingsClick: () -> Unit,
    onLoginClick: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        setThemeMode = viewModel::setThemeMode,
        toggleUseDynamicColor = viewModel::toggleUseDynamicColor,
        setStartupTab = viewModel::setStartupTab,
        setVisibleTabs = viewModel::setVisibleTabs,
        toggleEnableNotifications = viewModel::toggleEnableNotifications,
        toggleAutoImportSessionAtStartup = viewModel::toggleAutoImportSessionAtStartup,
        logout = viewModel::logout,
        onGroupDefaultNotificationsPreferencesSettingsClick = onGroupDefaultNotificationsPreferencesSettingsClick,
        onLoginClick = onLoginClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    uiState: SettingsUiState?,
    onBackClick: () -> Unit,
    setThemeMode: (ThemeMode) -> Unit,
    toggleUseDynamicColor: () -> Unit,
    setStartupTab: (AppTab) -> Unit,
    setVisibleTabs: (Set<AppTab>) -> Unit,
    toggleEnableNotifications: () -> Unit,
    toggleAutoImportSessionAtStartup: () -> Unit,
    logout: () -> Unit,
    onGroupDefaultNotificationsPreferencesSettingsClick: () -> Unit,
    onLoginClick: () -> Unit,
) {
    var showNotificationInfoDialog by remember { mutableStateOf(false) }
    var showThemeModeDialog by remember { mutableStateOf(false) }
    var showStartupTabDialog by remember { mutableStateOf(false) }
    var showVisibleTabsDialog by remember { mutableStateOf(false) }

    if (showNotificationInfoDialog) {
        InfoDialog(
            onDismissRequest = { showNotificationInfoDialog = false },
            title = stringResource(R.string.notifications_info_title),
            text = stringResource(R.string.notifications_info_body)
        )
    }

    if (showThemeModeDialog && uiState != null) {
        SelectionDialog(
            onDismissRequest = { showThemeModeDialog = false },
            title = stringResource(R.string.pref_title_theme_mode),
            buttons = {
                DoubeanTextButton(onClick = { showThemeModeDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        ) {
            ThemeMode.entries.forEach { mode ->
                RadioButtonItem(
                    label = stringResource(mode.labelResId()),
                    selected = mode == uiState.themeMode,
                    onSelect = {
                        setThemeMode(mode)
                        showThemeModeDialog = false
                    },
                )
            }
        }
    }

    if (showStartupTabDialog && uiState != null) {
        val availableTabs = TopLevelDestination.entries.filter { it.tab in uiState.visibleTabs }
        SelectionDialog(
            onDismissRequest = { showStartupTabDialog = false },
            title = stringResource(R.string.pref_title_startup_tab),
            buttons = {
                DoubeanTextButton(onClick = { showStartupTabDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        ) {
            availableTabs.forEach { destination ->
                RadioButtonItem(
                    label = stringResource(destination.labelResId),
                    selected = destination.tab == uiState.startupTab,
                    onSelect = {
                        setStartupTab(destination.tab)
                        showStartupTabDialog = false
                    },
                )
            }
        }
    }

    if (showVisibleTabsDialog && uiState != null) {
        var selectedTabs by remember(uiState.visibleTabs) { mutableStateOf(uiState.visibleTabs) }
        SelectionDialog(
            onDismissRequest = { showVisibleTabsDialog = false },
            title = stringResource(R.string.pref_title_visible_tabs),
            buttons = {
                DoubeanTextButton(onClick = { showVisibleTabsDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
                DoubeanTextButton(onClick = {
                    setVisibleTabs(selectedTabs)
                    showVisibleTabsDialog = false
                }) {
                    Text(stringResource(android.R.string.ok))
                }
            },
        ) {
            TopLevelDestination.entries.forEach { destination ->
                val isMeTab = destination == TopLevelDestination.Me
                CheckboxItem(
                    label = stringResource(destination.labelResId),
                    checked = destination.tab in selectedTabs,
                    enabled = !isMeTab,
                    onCheckedChange = { checked ->
                        selectedTabs = if (checked) {
                            selectedTabs + destination.tab
                        } else {
                            selectedTabs - destination.tab
                        }
                    },
                )
            }
        }
    }

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val layoutDirection = LocalLayoutDirection.current

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            DoubeanTopAppBar(
                titleResId = R.string.settings,
                navigationIcon = {
                    BackButton(onClick = onBackClick)
                },
                scrollBehavior = scrollBehavior,
            )
        }
    ) { innerPadding ->
        val context = LocalContext.current
        if (uiState != null) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = innerPadding.calculateStartPadding(layoutDirection),
                    top = innerPadding.calculateTopPadding(),
                    end = innerPadding.calculateEndPadding(layoutDirection),
                    bottom = innerPadding.calculateBottomPadding() + 24.dp,
                ),
            ) {
                item(key = "appearance") {
                    PreferenceCategoryHeader(title = stringResource(R.string.pref_cat_title_appearance))
                    PreferenceGroup {
                        item { index, count ->
                            ClickablePreferenceItem(
                                title = stringResource(R.string.pref_title_theme_mode),
                                summary = stringResource(uiState.themeMode.labelResId()),
                                onClick = { showThemeModeDialog = true },
                                shapes = ListItemDefaults.segmentedShapes(index, count),
                            )
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            item { index, count ->
                                SwitchPreferenceItem(
                                    title = stringResource(R.string.pref_title_dynamic_color),
                                    summary = stringResource(R.string.pref_summary_dynamic_color),
                                    checked = uiState.useDynamicColor,
                                    onCheckedChange = { toggleUseDynamicColor() },
                                    shapes = ListItemDefaults.segmentedShapes(index, count),
                                )
                            }
                        }
                    }
                }

                item(key = "navigation") {
                    PreferenceCategoryHeader(title = stringResource(R.string.pref_title_navigation))
                    PreferenceGroup {
                        item { index, count ->
                            val currentTabLabel =
                                TopLevelDestination.entries.find { it.tab == uiState.startupTab }?.labelResId
                            ClickablePreferenceItem(
                                title = stringResource(R.string.pref_title_startup_tab),
                                summary = currentTabLabel?.let { stringResource(it) } ?: "",
                                onClick = { showStartupTabDialog = true },
                                shapes = ListItemDefaults.segmentedShapes(index, count),
                            )
                        }
                        item { index, count ->
                            ClickablePreferenceItem(
                                title = stringResource(R.string.pref_title_visible_tabs),
                                summary = stringResource(
                                    R.string.pref_summary_visible_tabs_count,
                                    uiState.visibleTabs.size
                                ),
                                onClick = { showVisibleTabsDialog = true },
                                shapes = ListItemDefaults.segmentedShapes(index, count),
                            )
                        }
                    }
                }

                item(key = "notifications") {
                    PreferenceCategoryHeader(title = stringResource(R.string.pref_cat_title_notifications))
                    val showWarning = !checkNotificationPermission(context)
                    PreferenceGroup {
                        item { index, count ->
                            SwitchPreferenceItem(
                                title = stringResource(R.string.enable_notifications_title),
                                checked = uiState.enableNotifications,
                                onCheckedChange = { toggleEnableNotifications() },
                                summary = if (showWarning) {
                                    stringResource(
                                        id = R.string.notification_permission_tip,
                                        stringResource(R.string.app_name)
                                    )
                                } else {
                                    stringResource(R.string.notification_permission_granted)
                                },
                                onInfoClick = { showNotificationInfoDialog = true },
                                shapes = ListItemDefaults.segmentedShapes(index, count),
                            )
                        }
                        item { index, count ->
                            ClickablePreferenceItem(
                                title = stringResource(R.string.group_default_notification_preferences_settings_title),
                                onClick = onGroupDefaultNotificationsPreferencesSettingsClick,
                                shapes = ListItemDefaults.segmentedShapes(index, count),
                            )
                        }
                    }
                }

                item(key = "account") {
                    PreferenceCategoryHeader(stringResource(R.string.title_account_and_session))
                    PreferenceGroup {
                        item { index, count ->
                            SwitchPreferenceItem(
                                title = stringResource(R.string.settings_auto_import_title),
                                summary = stringResource(R.string.settings_auto_import_summary),
                                checked = uiState.autoImportSessionAtStartup,
                                onCheckedChange = { toggleAutoImportSessionAtStartup() },
                                shapes = ListItemDefaults.segmentedShapes(index, count),
                            )
                        }
                        if (!uiState.isLoggedIn) {
                            item { index, count ->
                                ClickablePreferenceItem(
                                    title = stringResource(R.string.settings_open_login_screen),
                                    onClick = onLoginClick,
                                    shapes = ListItemDefaults.segmentedShapes(index, count),
                                )
                            }
                        }
                    }
                }

                item(key = "about") {
                    PreferenceCategoryHeader(title = stringResource(R.string.about_header))
                    PreferenceGroup {
                        item { index, count ->
                            ClickablePreferenceItem(
                                title = stringResource(R.string.app_version_title),
                                summary = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                                onClick = {
                                    OpenInUtils.viewInActivity(
                                        context,
                                        "https:
                                    )
                                },
                                shapes = ListItemDefaults.segmentedShapes(index, count),
                            )
                        }
                        item { index, count ->
                            ClickablePreferenceItem(
                                title = stringResource(R.string.app_author_title),
                                summary = stringResource(R.string.app_author),
                                onClick = {
                                    OpenInUtils.viewInActivity(
                                        context,
                                        "https:
                                    )
                                },
                                shapes = ListItemDefaults.segmentedShapes(index, count),
                            )
                        }
                        item { index, count ->
                            ClickablePreferenceItem(
                                title = stringResource(R.string.send_feedback_title),
                                onClick = {
                                    OpenInUtils.viewInActivity(
                                        context,
                                        "https:
                                    )
                                },
                                shapes = ListItemDefaults.segmentedShapes(index, count),
                            )
                        }
                    }
                }

                if (uiState.isLoggedIn) {
                    item(key = "logout") {
                        Spacer(modifier = Modifier.height(24.dp))
                        DangerButtonPreferenceItem(
                            title = stringResource(R.string.settings_logout_button),
                            onClick = logout
                        )
                    }
                }
            }
        }
    }
}

private fun checkNotificationPermission(context: Context): Boolean {
    return NotificationManagerCompat.from(context).areNotificationsEnabled()
}

private fun ThemeMode.labelResId(): Int = when (this) {
    ThemeMode.SYSTEM -> R.string.theme_mode_system
    ThemeMode.LIGHT -> R.string.theme_mode_light
    ThemeMode.DARK -> R.string.theme_mode_dark
}