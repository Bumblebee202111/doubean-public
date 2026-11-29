package com.github.bumblebee202111.doubean.feature.login

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.bumblebee202111.doubean.R
import com.github.bumblebee202111.doubean.ui.component.BackButton
import com.github.bumblebee202111.doubean.ui.component.DoubeanButton
import com.github.bumblebee202111.doubean.ui.component.DoubeanHorizontalDivider
import com.github.bumblebee202111.doubean.ui.component.DoubeanTextButton
import com.github.bumblebee202111.doubean.ui.component.DoubeanTopAppBar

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
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            LoginSection(
                phoneNumber = phoneNumber,
                password = password,
                isFormValid = isFormValid,
                isLoading = isLoading,
                updatePhoneNumber = updatePhoneNumber,
                updatePassword = updatePassword,
                login = login
            )
            Spacer(modifier = Modifier.height(24.dp))
            DoubeanHorizontalDivider()
            Spacer(modifier = Modifier.height(24.dp))
            SessionImportSection(
                isLoading = isLoading,
                triggerAutoImport = triggerAutoImport,
                onSubmitSessionPreference = onSubmitSessionPreference,
            )
            Spacer(modifier = Modifier.height(24.dp))
            FinalReminderText()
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
    Text(
        text = stringResource(R.string.login_phone_password_title),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary
    )
    Spacer(modifier = Modifier.height(16.dp))
    OutlinedTextField(
        value = phoneNumber,
        onValueChange = updatePhoneNumber,
        enabled = !isLoading,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.login_phone_label)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
    )
    Spacer(modifier = Modifier.height(16.dp))
    OutlinedTextField(
        value = password,
        onValueChange = updatePassword,
        enabled = !isLoading,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.login_password_label)) },
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
    )
    Spacer(modifier = Modifier.height(24.dp))
    DoubeanButton(
        onClick = login,
        modifier = Modifier.fillMaxWidth(),
        enabled = isFormValid && !isLoading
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

@SuppressLint("SdCardPath")
@Composable
private fun SessionImportSection(
    isLoading: Boolean,
    triggerAutoImport: () -> Unit,
    onSubmitSessionPreference: (String) -> Unit,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    Text(
        text = stringResource(R.string.login_session_import_title),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = stringResource(R.string.login_session_import_note),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(modifier = Modifier.height(8.dp))
    DoubeanTextButton(
        onClick = triggerAutoImport,
        enabled = !isLoading,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(stringResource(R.string.login_session_import_auto_button))
    }
    Spacer(modifier = Modifier.height(16.dp))
    Text(
        text = stringResource(R.string.login_session_import_manual_note),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(modifier = Modifier.height(8.dp))
    var pref by remember { mutableStateOf("") }
    OutlinedTextField(
        value = pref,
        onValueChange = { pref = it },
        enabled = !isLoading,
        modifier = Modifier
            .fillMaxWidth(),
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
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
        keyboardActions = KeyboardActions(
            onDone = {
                keyboardController?.hide()
            }
        ),
    )
    Spacer(modifier = Modifier.height(16.dp))
    DoubeanButton(
        onClick = {
            keyboardController?.hide()
            onSubmitSessionPreference(pref)
        },
        enabled = !isLoading,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(text = stringResource(R.string.login_session_import_manual_button))
    }
}

@Composable
private fun FinalReminderText() {
    Text(
        text = stringResource(R.string.login_final_reminder),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
