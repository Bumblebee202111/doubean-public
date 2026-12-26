package com.github.bumblebee202111.doubean.feature.login

import android.annotation.SuppressLint
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalToggleButton
import androidx.compose.material3.FilledTonalToggleButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.bumblebee202111.doubean.R
import com.github.bumblebee202111.doubean.ui.component.BackButton
import com.github.bumblebee202111.doubean.ui.component.DoubeanButton
import com.github.bumblebee202111.doubean.ui.component.DoubeanOutlinedButton
import com.github.bumblebee202111.doubean.ui.component.DoubeanTopAppBar
import com.github.bumblebee202111.doubean.ui.component.doubeanConnectedToggleButtonShapes

private enum class LoginMode(@StringRes val labelResId: Int) {
    PASSWORD(R.string.login_tab_password),
    SESSION_IMPORT(R.string.login_tab_session_import),
}

@Composable
fun LoginScreen(
    onBackClick: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
    onOpenDeepLinkUrl: (url: String) -> Boolean,
) {
    val isFormValid by viewModel.isFormValid.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val phoneNumber = viewModel.phoneNumber
    val password = viewModel.password

    LaunchedEffect(viewModel) {
        viewModel.navigationEvents.collect { event ->
            when (event) {
                LoginNavigationEvent.NavigateBack -> onBackClick()
                is LoginNavigationEvent.OpenSolutionUri -> onOpenDeepLinkUrl(event.uri)
            }
        }
    }

    LoginScreen(
        phoneNumber = phoneNumber,
        password = password,
        isFormValid = isFormValid,
        isLoading = isLoading,
        updatePhoneNumber = viewModel::updatePhoneNumber,
        updatePassword = viewModel::updatePassword,
        triggerAutoImport = viewModel::triggerAutoImport,
        onSubmitSessionPreference = viewModel::loginWithDoubanSession,
        login = viewModel::login,
        onPopBackStack = onBackClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    phoneNumber: String,
    password: String,
    isFormValid: Boolean,
    isLoading: Boolean,
    updatePhoneNumber: (phoneNumberInput: String) -> Unit,
    updatePassword: (passwordInput: String) -> Unit,
    triggerAutoImport: () -> Unit,
    onSubmitSessionPreference: (sessionPref: String) -> Unit,
    login: () -> Unit,
    onPopBackStack: () -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    var selectedMode by rememberSaveable { mutableStateOf(LoginMode.PASSWORD) }
    var sessionPref by rememberSaveable { mutableStateOf("") }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            DoubeanTopAppBar(
                titleResId = R.string.title_login,
                navigationIcon = {
                    BackButton(onClick = onPopBackStack)
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            LoginModeSwitcher(
                selectedMode = selectedMode,
                enabled = !isLoading,
                onModeSelected = { selectedMode = it },
            )

            when (selectedMode) {
                LoginMode.PASSWORD -> LoginSection(
                    phoneNumber = phoneNumber,
                    password = password,
                    isFormValid = isFormValid,
                    isLoading = isLoading,
                    updatePhoneNumber = updatePhoneNumber,
                    updatePassword = updatePassword,
                    login = login,
                )

                LoginMode.SESSION_IMPORT -> SessionImportSection(
                    sessionPref = sessionPref,
                    onSessionPrefChange = { sessionPref = it },
                    isLoading = isLoading,
                    triggerAutoImport = triggerAutoImport,
                    onSubmitSessionPreference = onSubmitSessionPreference,
                )
            }

            FinalReminderText()
        }
    }
}

@Composable
private fun LoginModeSwitcher(
    selectedMode: LoginMode,
    enabled: Boolean,
    onModeSelected: (LoginMode) -> Unit,
) {
    val toggleColors = FilledTonalToggleButtonDefaults.colors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        LoginMode.entries.forEachIndexed { index, mode ->
            val isSelected = selectedMode == mode
            FilledTonalToggleButton(
                checked = isSelected,
                onCheckedChange = { checked ->
                    if (checked) {
                        onModeSelected(mode)
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .semantics { role = Role.Tab },
                enabled = enabled,
                shapes = doubeanConnectedToggleButtonShapes(
                    index = index,
                    count = LoginMode.entries.size,
                ),
                colors = toggleColors,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text(
                    text = stringResource(mode.labelResId),
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

@Composable
private fun LoginSection(
    phoneNumber: String,
    password: String,
    isFormValid: Boolean,
    isLoading: Boolean,
    updatePhoneNumber: (String) -> Unit,
    updatePassword: (String) -> Unit,
    login: () -> Unit,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val passwordFocusRequester = remember { FocusRequester() }
    val passwordState = rememberTextFieldState(initialText = password)
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(passwordState.text) {
        val current = passwordState.text.toString()
        if (current != password) {
            updatePassword(current)
        }
    }

    LaunchedEffect(password) {
        if (passwordState.text.toString() != password) {
            passwordState.setTextAndPlaceCursorAtEnd(password)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        OutlinedTextField(
            value = phoneNumber,
            onValueChange = updatePhoneNumber,
            enabled = !isLoading,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.login_phone_label)) },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Next,
            ),
            keyboardActions = KeyboardActions(
                onNext = { passwordFocusRequester.requestFocus() },
            ),
        )

        OutlinedSecureTextField(
            state = passwordState,
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(passwordFocusRequester),
            label = { Text(stringResource(R.string.login_password_label)) },
            textObfuscationMode = if (passwordVisible) {
                TextObfuscationMode.Visible
            } else {
                TextObfuscationMode.RevealLastTyped
            },
            trailingIcon = {
                IconButton(
                    onClick = { passwordVisible = !passwordVisible },
                    enabled = !isLoading,
                ) {
                    Icon(
                        imageVector = if (passwordVisible) {
                            Icons.Outlined.VisibilityOff
                        } else {
                            Icons.Outlined.Visibility
                        },
                        contentDescription = stringResource(
                            if (passwordVisible) R.string.hide_password else R.string.show_password
                        ),
                    )
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
            ),
            onKeyboardAction = {
                keyboardController?.hide()
                if (isFormValid && !isLoading) {
                    login()
                }
            },
        )

        DoubeanButton(
            onClick = {
                keyboardController?.hide()
                login()
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = isFormValid && !isLoading,
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = LocalContentColor.current,
                )
            } else {
                Text(text = stringResource(R.string.login_button))
            }
        }
    }
}

@SuppressLint("SdCardPath")
@Composable
private fun SessionImportSection(
    sessionPref: String,
    onSessionPrefChange: (String) -> Unit,
    isLoading: Boolean,
    triggerAutoImport: () -> Unit,
    onSubmitSessionPreference: (String) -> Unit,
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.login_session_import_title),
                    style = MaterialTheme.typography.titleMediumEmphasized,
                )
                Text(
                    text = stringResource(R.string.login_session_import_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                DoubeanButton(
                    onClick = triggerAutoImport,
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = LocalContentColor.current,
                        )
                    } else {
                        Text(stringResource(R.string.login_session_import_auto_button))
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.login_session_import_manual_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = sessionPref,
                    onValueChange = onSessionPrefChange,
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.login_session_import_textfield_label)) },
                    supportingText = {
                        Column(modifier = Modifier.padding(top = 4.dp)) {
                            val path =
                                "/data/data/com.douban.frodo/shared_prefs/com.douban.frodo_preferences.xml"
                            val format = "<string name=\"key_current_account_info\">...</string>"
                            Text(stringResource(R.string.label_path, path))
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(stringResource(R.string.label_format, format))
                        }
                    },
                    maxLines = 5,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { keyboardController?.hide() },
                    ),
                )
                DoubeanOutlinedButton(
                    onClick = {
                        keyboardController?.hide()
                        onSubmitSessionPreference(sessionPref)
                    },
                    enabled = sessionPref.isNotBlank() && !isLoading,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(R.string.login_session_import_manual_button))
                }
            }
        }
    }
}

@Composable
private fun FinalReminderText() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Text(
            text = stringResource(R.string.login_final_reminder),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
        )
    }
}
