package com.example.pacefuly.feature.taskbreaker.data

import com.example.pacefuly.BuildConfig
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.HttpException
import retrofit2.Retrofit
import java.io.IOException
import java.util.concurrent.TimeUnit

object TaskBreakerClient {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    val api: TaskBreakerApi by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.TASK_BREAKER_BASE_URL)
            .client(httpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(TaskBreakerApi::class.java)
    }
}

class TaskBreakerException(message: String) : Exception(message)

class TaskBreakerRepository(
    private val api: TaskBreakerApi = TaskBreakerClient.api,
) {

    suspend fun breakdown(task: String): Result<BreakdownResponse> = runCatching {
        val res = api.breakdown(BreakdownRequest(task = task))
        if (!res.allowed && res.reason.isNullOrBlank()) {
            throw TaskBreakerException(
                "Aku belum bisa memecah itu jadi langkah tugas. Coba tulis tugas yang lebih konkret, ya.",
            )
        }
        res
    }.mapError()

    suspend fun breakdownSub(
        task: String,
        step: String,
        prevStep: String = "",
    ): Result<SubBreakdownResponse> = runCatching {
        api.subBreakdown(SubBreakdownRequest(task = task, step = step, prevStep = prevStep))
    }.mapError()

    private fun <T> Result<T>.mapError(): Result<T> = recoverCatching { e ->
        throw TaskBreakerException(e.toUserMessage())
    }
}

private fun Throwable.toUserMessage(): String = when (this) {
    is TaskBreakerException -> message ?: "Terjadi kesalahan. Coba lagi, ya."

    is HttpException -> when (val status = code()) {
        400 -> parseErrorMessage() ?: "Permintaan tidak valid. Coba tulis tugas lain, ya."
        401 -> "API key AI tidak valid. Periksa konfigurasi server."
        429 -> "Layanan AI sedang sibuk. Tunggu sebentar lalu coba lagi, ya."
        in 500..599 -> parseErrorMessage() ?: "Layanan AI sedang bermasalah. Coba lagi, ya."
        else -> parseErrorMessage() ?: "Gagal memproses permintaan ($status)."
    }

    is IOException -> "Tidak bisa menghubungi server. Periksa koneksi dan pastikan server AI menyala."
    else -> message ?: "Terjadi kesalahan. Coba lagi, ya."
}

private fun HttpException.parseErrorMessage(): String? = runCatching {
    val body = response()?.errorBody()?.string().orEmpty()
    if (body.isBlank()) return@runCatching null
    kotlinx.serialization.json.Json { ignoreUnknownKeys = true }
        .decodeFromString<ErrorResponse>(body)
        .error
        ?.takeIf { it.isNotBlank() }
}.getOrNull()
