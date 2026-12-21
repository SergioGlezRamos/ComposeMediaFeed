package com.composemediafeed.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composemediafeed.core.designsystem.component.CmfTopBar
import com.composemediafeed.core.designsystem.component.MessageState
import com.composemediafeed.core.designsystem.component.PrimaryButton

/** Invitación a iniciar sesión para las pantallas que la necesitan. */
@Composable
fun SignInPrompt(onSignIn: () -> Unit, modifier: Modifier = Modifier) {
    MessageState(
        icon = Icons.Outlined.AccountCircle,
        title = stringResource(R.string.auth_prompt_title),
        body = stringResource(R.string.auth_prompt_body),
        modifier = modifier,
        actionLabel = stringResource(R.string.auth_sign_in),
        onAction = onSignIn,
    )
}

@Composable
fun SignInScreen(
    onBack: () -> Unit,
    onSignedIn: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SignInViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnSignedIn by rememberUpdatedState(onSignedIn)
    LaunchedEffect(state.isDone) { if (state.isDone) currentOnSignedIn() }

    Column(modifier.fillMaxSize()) {
        CmfTopBar(stringResource(R.string.auth_sign_in), onBack = onBack)
        PrimaryTabRow(selectedTabIndex = state.method.ordinal) {
            SignInMethod.entries.forEach { method ->
                Tab(
                    selected = state.method == method,
                    onClick = { viewModel.selectMethod(method) },
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    text = {
                        Text(stringResource(if (method == SignInMethod.EMAIL) R.string.auth_email else R.string.auth_phone))
                    },
                )
            }
        }
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when (state.method) {
                SignInMethod.EMAIL -> EmailFields(state, viewModel::setEmail, viewModel::setPassword, viewModel::submit)
                SignInMethod.PHONE -> PhoneField(state, viewModel::setPhone, viewModel::submit)
            }
            PrimaryButton(
                stringResource(R.string.auth_continue),
                onClick = viewModel::submit,
                modifier = Modifier.fillMaxWidth(),
                loading = state.isSubmitting,
            )
            Text(
                stringResource(R.string.auth_demo_notice),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun EmailFields(
    state: SignInUiState,
    onEmail: (String) -> Unit,
    onPassword: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    var visible by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = state.email,
        onValueChange = onEmail,
        modifier = Modifier.fillMaxWidth().semantics { contentType = ContentType.EmailAddress },
        label = { Text(stringResource(R.string.auth_email)) },
        isError = state.emailError,
        supportingText = errorText(state.emailError, R.string.auth_email_error),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
    )
    OutlinedTextField(
        value = state.password,
        onValueChange = onPassword,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.auth_password)) },
        isError = state.passwordError,
        supportingText = { Text(pluralStringResource(R.plurals.auth_password_hint, MIN_PASSWORD_LENGTH, MIN_PASSWORD_LENGTH)) },
        singleLine = true,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    stringResource(if (visible) R.string.auth_hide_password else R.string.auth_show_password),
                )
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onSubmit() }),
    )
}

@Composable
private fun PhoneField(state: SignInUiState, onPhone: (String) -> Unit, onSubmit: () -> Unit) {
    OutlinedTextField(
        value = state.phone,
        onValueChange = onPhone,
        modifier = Modifier.fillMaxWidth().semantics { contentType = ContentType.PhoneNumber },
        label = { Text(stringResource(R.string.auth_phone)) },
        isError = state.phoneError,
        supportingText = errorText(state.phoneError, R.string.auth_phone_error),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onSubmit() }),
    )
}

private fun errorText(visible: Boolean, text: Int): (@Composable () -> Unit)? =
    if (visible) { { Text(stringResource(text)) } } else null
