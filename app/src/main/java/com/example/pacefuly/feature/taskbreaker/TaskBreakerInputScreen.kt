package com.example.pacefuly.feature.taskbreaker

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pacefuly.R
import com.example.pacefuly.core.designsystem.BackArrowIcon
import com.example.pacefuly.core.designsystem.CardBlue
import com.example.pacefuly.core.designsystem.ErrorBackground
import com.example.pacefuly.core.designsystem.ErrorText
import com.example.pacefuly.core.designsystem.FieldBackground
import com.example.pacefuly.core.designsystem.Ink
import com.example.pacefuly.core.designsystem.Lavender
import com.example.pacefuly.core.designsystem.LavenderSoft
import com.example.pacefuly.core.designsystem.MicIcon
import com.example.pacefuly.core.designsystem.Muted
import com.example.pacefuly.core.designsystem.PrimaryButton

@Composable
fun TaskBreakerInputScreen(
    onBack: () -> Unit,
    onOpenPremium: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: TaskBreakerViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val context = LocalContext.current
    var isListening by remember { mutableStateOf(false) }
    var speechError by remember { mutableStateOf<String?>(null) }
    val speechRecognizer = remember { SpeechRecognizer.createSpeechRecognizer(context) }

    DisposableEffect(speechRecognizer, viewModel) {
        speechRecognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onEvent(eventType: Int, params: Bundle?) {}

            override fun onPartialResults(partialResults: Bundle?) {
                val text = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                if (!text.isNullOrBlank()) {
                    viewModel.onEvent(TaskBreakerEvent.TaskChanged(text))
                }
            }

            override fun onResults(results: Bundle?) {
                val text = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                if (!text.isNullOrBlank()) {
                    viewModel.onEvent(TaskBreakerEvent.TaskChanged(text))
                }
                isListening = false
            }

            override fun onError(error: Int) {
                isListening = false
                speechError = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH,
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT,
                    -> "Aku belum dengar apa-apa. Coba bicara lagi, ya."

                    SpeechRecognizer.ERROR_NETWORK,
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT,
                    -> "Pengenalan suara butuh koneksi internet. Coba lagi, ya."

                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                        "Izin mikrofon belum diberikan."

                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY ->
                        "Pengenalan suara sedang sibuk. Tunggu sebentar, ya."

                    else -> "Suara belum terbaca. Coba lagi, ya."
                }
            }
        })
        onDispose { speechRecognizer.destroy() }
    }

    val startListening: () -> Unit = {
        speechError = null
        isListening = true
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        val started = runCatching { speechRecognizer.startListening(intent) }.isSuccess
        if (!started) {
            isListening = false
            speechError = "Pengenalan suara tidak tersedia di perangkat ini."
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            startListening()
        } else {
            speechError = "Izin mikrofon diperlukan untuk input suara."
        }
    }

    val onMicClick: () -> Unit = {
        if (isListening) {
            speechRecognizer.stopListening()
            isListening = false
        } else {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO,
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                startListening()
            } else {
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.CenterStart,
            ) {
                BackArrowIcon(tint = Ink)
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleMedium,
                color = Muted,
            )
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.size(44.dp))
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = stringResource(R.string.tb_input_title),
            style = MaterialTheme.typography.headlineLarge,
            color = Ink,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.tb_input_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = Muted,
        )

        Spacer(Modifier.height(22.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(FieldBackground)
                .padding(18.dp),
        ) {
            if (state.task.isEmpty()) {
                Text(
                    text = stringResource(R.string.tb_input_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Muted,
                )
            }
            BasicTextField(
                value = state.task,
                onValueChange = { viewModel.onEvent(TaskBreakerEvent.TaskChanged(it)) },
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = Ink),
                cursorBrush = SolidColor(Lavender),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(end = 46.dp)
                    .verticalScroll(rememberScrollState()),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(if (isListening) Lavender else CardBlue)
                    .clickable(onClick = onMicClick),
                contentAlignment = Alignment.Center,
            ) {
                MicIcon(tint = if (isListening) Color.White else Lavender)
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isListening) {
                Text(
                    text = stringResource(R.string.tb_listening),
                    style = MaterialTheme.typography.bodySmall,
                    color = Lavender,
                    modifier = Modifier.weight(1f),
                )
            } else {
                Spacer(Modifier.weight(1f))
            }
            Text(
                text = stringResource(R.string.tb_char_count, state.task.length),
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
        }

        if (speechError != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = speechError.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
        }

        if (state.error != null) {
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ErrorBackground)
                    .padding(14.dp),
            ) {
                Column {
                    Text(
                        text = state.error.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = ErrorText,
                    )
                    if (state.paywall) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.premium_open),
                            style = MaterialTheme.typography.labelMedium,
                            color = Lavender,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onOpenPremium)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.weight(1f))

        if (state.isSubmitting) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.tb_analyzing),
                    style = MaterialTheme.typography.bodyMedium,
                    color = LavenderSoft,
                )
            }
            Spacer(Modifier.height(14.dp))
        }

        PrimaryButton(
            text = stringResource(R.string.tb_submit),
            onClick = { viewModel.onEvent(TaskBreakerEvent.Submit) },
            enabled = state.canSubmit,
        )

        Spacer(Modifier.height(28.dp))
    }
}
