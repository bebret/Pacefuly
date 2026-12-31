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
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pacefuly.R
import com.example.pacefuly.core.designsystem.BackArrowIcon
import com.example.pacefuly.core.designsystem.CheckIcon
import com.example.pacefuly.core.designsystem.ErrorBackground
import com.example.pacefuly.core.designsystem.ErrorText
import com.example.pacefuly.core.designsystem.Ink
import com.example.pacefuly.core.designsystem.LabeledField
import com.example.pacefuly.core.designsystem.Lavender
import com.example.pacefuly.core.designsystem.LavenderSoft
import com.example.pacefuly.core.designsystem.PrimaryButton

@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    onOpenLogin: () -> Unit,
    onRegistered: (displayName: String, sensoryFriendly: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.registeredName) {
        state.registeredName?.let { onRegistered(it, state.sensoryFriendly) }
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
            text = stringResource(R.string.register_title),
            style = MaterialTheme.typography.headlineLarge,
            color = Ink,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.register_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = Ink,
        )

        Spacer(Modifier.height(30.dp))

        LabeledField(
            label = stringResource(R.string.label_display_name),
            value = state.displayName,
            onValueChange = { viewModel.onEvent(RegisterEvent.DisplayNameChanged(it)) },
            hint = stringResource(R.string.hint_display_name),
        )

        Spacer(Modifier.height(20.dp))

        LabeledField(
            label = stringResource(R.string.label_email),
            value = state.email,
            onValueChange = { viewModel.onEvent(RegisterEvent.EmailChanged(it)) },
            hint = stringResource(R.string.hint_email),
        )

        Spacer(Modifier.height(20.dp))

        LabeledField(
            label = stringResource(R.string.label_password),
            value = state.password,
            onValueChange = { viewModel.onEvent(RegisterEvent.PasswordChanged(it)) },
            hint = stringResource(R.string.hint_register_password),
            isPassword = true,
        )

        Spacer(Modifier.height(26.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    viewModel.onEvent(RegisterEvent.SensoryFriendlyChanged(!state.sensoryFriendly))
                },
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .background(
                        color = if (state.sensoryFriendly) Lavender else LavenderSoft,
                        shape = RoundedCornerShape(7.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (state.sensoryFriendly) {
                    CheckIcon(tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.sensory_option),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Medium,
                ),
                color = Ink,
            )
        }

        if (state.error != null) {
            Spacer(Modifier.height(14.dp))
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

        Spacer(Modifier.height(34.dp))

        PrimaryButton(
            text = stringResource(R.string.action_create_account),
            onClick = { viewModel.onEvent(RegisterEvent.Submit) },
            enabled = state.canSubmit,
        )

        Spacer(Modifier.height(26.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.register_have_account),
                style = MaterialTheme.typography.labelLarge,
                color = Ink,
            )
            Spacer(Modifier.size(6.dp))
            Text(
                text = stringResource(R.string.action_sign_in),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Lavender,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable(onClick = onOpenLogin),
            )
        }

        Spacer(Modifier.height(40.dp))
    }
}
