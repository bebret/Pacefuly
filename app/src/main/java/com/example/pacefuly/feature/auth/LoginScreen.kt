package com.example.pacefuly.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pacefuly.R
import com.example.pacefuly.core.designsystem.BackArrowIcon
import com.example.pacefuly.core.designsystem.CardBlue
import com.example.pacefuly.core.designsystem.ErrorBackground
import com.example.pacefuly.core.designsystem.ErrorText
import com.example.pacefuly.core.designsystem.Ink
import com.example.pacefuly.core.designsystem.LabeledField
import com.example.pacefuly.core.designsystem.Lavender
import com.example.pacefuly.core.designsystem.Muted
import com.example.pacefuly.core.designsystem.PrimaryButton
import com.example.pacefuly.core.designsystem.SurfaceElevated

@Composable
fun LoginScreen(
    onBack: () -> Unit,
    onOpenRegister: () -> Unit,
    onSignedIn: (displayName: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.signedInAs) {
        state.signedInAs?.let(onSignedIn)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .size(44.dp)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.CenterStart,
        ) {
            BackArrowIcon(tint = Ink)
        }

        Spacer(Modifier.height(28.dp))

        Text(
            text = stringResource(R.string.login_title),
            style = MaterialTheme.typography.headlineLarge,
            color = Ink,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.login_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = Ink,
        )

        Spacer(Modifier.height(32.dp))

        LabeledField(
            label = stringResource(R.string.label_email),
            value = state.email,
            onValueChange = { viewModel.onEvent(LoginEvent.EmailChanged(it)) },
            hint = stringResource(R.string.hint_email),
        )

        Spacer(Modifier.height(20.dp))

        LabeledField(
            label = stringResource(R.string.label_password),
            value = state.password,
            onValueChange = { viewModel.onEvent(LoginEvent.PasswordChanged(it)) },
            hint = stringResource(R.string.hint_password),
            isPassword = true,
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = stringResource(R.string.action_forgot_password),
            style = MaterialTheme.typography.labelMedium,
            color = Lavender,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier
                .align(Alignment.End)
                .clip(RoundedCornerShape(10.dp))
                .clickable { viewModel.onEvent(LoginEvent.ForgotPassword) }
                .padding(vertical = 4.dp, horizontal = 4.dp),
        )

        if (state.info != null) {
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardBlue)
                    .padding(14.dp),
            ) {
                Text(
                    text = state.info.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = Ink,
                )
            }
        }

        if (state.error != null) {
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ErrorBackground)
                    .padding(14.dp),
            ) {
                Text(
                    text = state.error.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = ErrorText,
                )
            }
        }

        Spacer(Modifier.height(28.dp))

        PrimaryButton(
            text = stringResource(R.string.action_sign_in),
            onClick = { viewModel.onEvent(LoginEvent.Submit) },
            enabled = state.canSubmit,
        )

        Spacer(Modifier.height(32.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.login_no_account),
                style = MaterialTheme.typography.labelLarge,
                color = Ink,
            )
            Spacer(Modifier.size(6.dp))
            Text(
                text = stringResource(R.string.action_register),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Lavender,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable(onClick = onOpenRegister),
            )
        }

        Spacer(Modifier.height(40.dp))
    }

    if (state.showResetDialog) {
        ResetPasswordDialog(
            email = state.resetEmail,
            newPassword = state.resetPassword,
            error = state.resetError,
            canSubmit = state.canSubmitReset,
            onEmailChange = { viewModel.onEvent(LoginEvent.ResetEmailChanged(it)) },
            onPasswordChange = { viewModel.onEvent(LoginEvent.ResetPasswordChanged(it)) },
            onSubmit = { viewModel.onEvent(LoginEvent.SubmitReset) },
            onDismiss = { viewModel.onEvent(LoginEvent.DismissReset) },
        )
    }
}

@Composable
private fun ResetPasswordDialog(
    email: String,
    newPassword: String,
    error: String?,
    canSubmit: Boolean,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(SurfaceElevated)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 26.dp),
        ) {
            Text(
                text = stringResource(R.string.reset_password_title),
                style = MaterialTheme.typography.titleLarge,
                color = Ink,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.reset_password_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )

            Spacer(Modifier.height(18.dp))

            LabeledField(
                label = stringResource(R.string.label_email),
                value = email,
                onValueChange = onEmailChange,
                hint = stringResource(R.string.hint_email),
            )

            Spacer(Modifier.height(14.dp))

            LabeledField(
                label = stringResource(R.string.reset_password_new_label),
                value = newPassword,
                onValueChange = onPasswordChange,
                hint = stringResource(R.string.hint_register_password),
                isPassword = true,
            )

            if (error != null) {
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ErrorBackground)
                        .padding(12.dp),
                ) {
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = ErrorText,
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            PrimaryButton(
                text = stringResource(R.string.reset_password_submit),
                onClick = onSubmit,
                enabled = canSubmit,
                modifier = Modifier.height(56.dp),
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.reset_password_cancel),
                style = MaterialTheme.typography.labelMedium,
                color = Muted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onDismiss)
                    .padding(vertical = 12.dp),
            )
        }
    }
}
