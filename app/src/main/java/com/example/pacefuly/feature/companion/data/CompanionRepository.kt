package com.example.pacefuly.feature.companion.data

import android.util.Base64
import com.example.pacefuly.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

class CompanionException(message: String) : Exception(message)

private val JSON_MEDIA_TYPE = "application/json".toMediaType()

private val companionJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
    encodeDefaults = true
}

object CompanionClient {
    val http: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }
}

class CompanionRepository(
    private val client: OkHttpClient = CompanionClient.http,
    private val baseUrl: String = BuildConfig.TASK_BREAKER_BASE_URL,
) {

    /**
     * Mengalirkan potongan balasan companion (SSE) dari server. Tiap delta
     * dikirim sebagai elemen Flow; error menjadi exception yang ramah pengguna.
     */
    fun streamReply(
        history: List<ChatMessage>,
        companionName: String? = null,
    ): Flow<String> = channelFlow {
        val payload = companionJson.encodeToString(
            CompanionChatRequest(
                messages = history.map {
                    CompanionApiMessage(
                        role = if (it.role == ChatRole.User) "user" else "assistant",
                        content = it.content,
                    )
                },
                name = companionName?.takeIf { it.isNotBlank() },
            ),
        )
        val request = Request.Builder()
            .url(baseUrl.trimEnd('/') + "/api/companion/chat")
            .header("Accept", "text/event-stream")
            .post(payload.toRequestBody(JSON_MEDIA_TYPE))
            .build()

        val call = client.newCall(request)

        val reader = launch(Dispatchers.IO) {
            try {
                call.execute().use { response ->
                    if (!response.isSuccessful) {
                        throw CompanionException(
                            httpErrorMessage(response.code, response.body.string()),
                        )
                    }

                    val source = response.body.source()
                    while (isActive) {
                        val line = source.readUtf8Line() ?: break
                        if (!line.startsWith("data:")) continue
                        val raw = line.removePrefix("data:").trim()
                        if (raw.isEmpty()) continue

                        val chunk = runCatching {
                            companionJson.decodeFromString<CompanionStreamChunk>(raw)
                        }.getOrNull() ?: continue

                        chunk.error?.let { throw CompanionException(it) }
                        if (chunk.done) break
                        chunk.text?.takeIf { it.isNotEmpty() }?.let { send(it) }
                    }
                }
                close()
            } catch (e: CancellationException) {
                call.cancel()
                throw e
            } catch (e: Throwable) {
                close(CompanionException(e.toCompanionMessage()))
            }
        }

        awaitClose {
            call.cancel()
            reader.cancel()
        }
    }

    /**
     * Minta server membuat gambar avatar dari prompt, lalu kembalikan byte
     * gambar (JPEG) siap disimpan.
     */
    suspend fun generateAvatar(prompt: String): Result<ByteArray> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = companionJson.encodeToString(AvatarGenerateRequest(prompt = prompt))
            val request = Request.Builder()
                .url(baseUrl.trimEnd('/') + "/api/companion/avatar")
                .post(payload.toRequestBody(JSON_MEDIA_TYPE))
                .build()

            client.newCall(request).execute().use { response ->
                val body = response.body.string()
                if (!response.isSuccessful) {
                    throw CompanionException(httpErrorMessage(response.code, body))
                }
                val parsed = companionJson.decodeFromString<AvatarGenerateResponse>(body)
                val raw = parsed.image
                    ?: throw CompanionException("Layanan gambar tidak mengembalikan gambar.")
                val bytes = Base64.decode(raw, Base64.DEFAULT)
                if (bytes.isEmpty()) {
                    throw CompanionException("Layanan gambar tidak mengembalikan gambar.")
                }
                bytes
            }
        }.recoverCatching { e ->
            throw CompanionException(e.toCompanionMessage())
        }
    }
}

private fun Throwable.toCompanionMessage(): String = when (this) {
    is CompanionException -> message ?: DEFAULT_ERROR
    is IOException -> "Tidak bisa menghubungi server. Periksa koneksi dan pastikan server AI menyala."
    else -> message ?: DEFAULT_ERROR
}

private fun httpErrorMessage(code: Int, body: String): String =
    parseErrorMessage(body) ?: when (code) {
        400 -> "Pesan tidak valid. Coba tulis ulang, ya."
        401 -> "API key AI tidak valid. Periksa konfigurasi server."
        429 -> "Layanan AI sedang sibuk. Tunggu sebentar lalu coba lagi, ya."
        in 500..599 -> "Layanan AI sedang bermasalah. Coba lagi, ya."
        else -> "Gagal memproses permintaan ($code)."
    }

private fun parseErrorMessage(body: String): String? = runCatching {
    if (body.isBlank()) return@runCatching null
    companionJson.decodeFromString<CompanionErrorResponse>(body)
        .error
        ?.takeIf { it.isNotBlank() }
}.getOrNull()

private const val DEFAULT_ERROR = "Terjadi kesalahan. Coba lagi, ya."
