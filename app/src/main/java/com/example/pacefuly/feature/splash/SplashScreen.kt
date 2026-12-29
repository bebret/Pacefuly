package com.example.pacefuly.feature.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pacefuly.R
import com.example.pacefuly.core.designsystem.Ink
import com.example.pacefuly.core.designsystem.Lavender
import com.example.pacefuly.core.designsystem.PacefulyTheme
import com.example.pacefuly.core.designsystem.PrimaryButton
import com.example.pacefuly.core.designsystem.PurpleBackground
import com.example.pacefuly.core.designsystem.SecondaryButton

@Composable
fun SplashScreen(
    onSignIn: () -> Unit,
    onSignUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.weight(0.75f))

            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displayLarge,
                color = Lavender,
            )

            Spacer(Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.splash_tagline),
                style = MaterialTheme.typography.titleMedium,
                fontSize = 17.sp,
                color = Ink,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 300.dp),
            )

            Spacer(Modifier.weight(0.35f))

            Box(contentAlignment = Alignment.TopCenter) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(Modifier.height(105.dp))
                    PrimaryButton(
                        text = stringResource(R.string.action_sign_in),
                        onClick = onSignIn,
                    )
                    Spacer(Modifier.height(18.dp))
                    SecondaryButton(
                        text = stringResource(R.string.action_sign_up),
                        onClick = onSignUp,
                    )
                }

                Image(
                    painter = painterResource(R.drawable.il_cat_sit),
                    contentDescription = stringResource(R.string.cd_cat),
                    modifier = Modifier
                        .size(250.dp)
                        .offset(y = (-118).dp),
                )
            }

            Spacer(Modifier.height(48.dp))
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun SplashScreenPreview() {
    PacefulyTheme {
        Box(Modifier.fillMaxSize()) {
            SplashScreen(onSignIn = {}, onSignUp = {})
        }
    }
}
