package com.example.pacefuly.feature.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pacefuly.R
import com.example.pacefuly.core.designsystem.AppleGlyph
import com.example.pacefuly.core.designsystem.BackArrowIcon
import com.example.pacefuly.core.designsystem.DividerWithLabel
import com.example.pacefuly.core.designsystem.GoogleGlyph
import com.example.pacefuly.core.designsystem.Ink
import com.example.pacefuly.core.designsystem.LabeledField
import com.example.pacefuly.core.designsystem.Lavender
import com.example.pacefuly.core.designsystem.Muted
import com.example.pacefuly.core.designsystem.OutlineSoft
import com.example.pacefuly.core.designsystem.PrimaryButton
import com.example.pacefuly.core.designsystem.SurfaceBackground

@Composable
fun LoginScreen(
    onBack: () -> Unit,
    onOpenRegister: () -> Unit,
    onSignedIn: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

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
                .clickable { viewModel.onEvent(LoginEvent.ForgotPassword) },
        )

        Spacer(Modifier.height(28.dp))

        PrimaryButton(
            text = stringResource(R.string.action_sign_in),
            onClick = {
                viewModel.onEvent(LoginEvent.Submit)
                onSignedIn()
            },
            enabled = state.canSubmit,
        )

        Spacer(Modifier.height(26.dp))

        DividerWithLabel(label = stringResource(R.string.divider_or))

        Spacer(Modifier.height(26.dp))

        SocialButton(
            text = stringResource(R.string.action_google),
            onClick = { viewModel.onEvent(LoginEvent.GoogleSignIn) },
        ) {
            GoogleGlyph()
        }

        Spacer(Modifier.height(14.dp))

        SocialButton(
            text = stringResource(R.string.action_apple),
            onClick = { viewModel.onEvent(LoginEvent.AppleSignIn) },
            container = Color(0xFF101010),
            content = Color.White,
            border = null,
        ) {
            AppleGlyph(tint = Color.White)
        }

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
}

@Composable
private fun SocialButton(
    text: String,
    onClick: () -> Unit,
    container: Color = SurfaceBackground,
    content: Color = Ink,
    border: BorderStroke? = BorderStroke(1.dp, OutlineSoft),
    icon: @Composable () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(57.dp),
        shape = RoundedCornerShape(24.dp),
        border = border,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = container,
            contentColor = content,
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp),
    ) {
        icon()
        Spacer(Modifier.size(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
        )
    }
}
