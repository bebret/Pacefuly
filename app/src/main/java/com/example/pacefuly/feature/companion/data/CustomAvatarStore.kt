package com.example.pacefuly.feature.companion.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

@Serializable
data class CustomAvatar(
    val id: String,
    val name: String,
    val prompt: String,
    val fileName: String,
    val createdAt: Long,
)

/**
 * Galeri avatar buatan pengguna: gambar disimpan di penyimpanan internal
 * aplikasi, daftar metadatanya di SharedPreferences.
 */
object CustomAvatarStore {

    private const val PREFS = "pacefuly_custom_avatars"
    private const val KEY_LIST = "list"
    private const val DIR_NAME = "companion_avatars"

    private val json = Json { ignoreUnknownKeys = true }

    private var prefs: SharedPreferences? = null
    private var dir: File? = null

    private val _avatars = MutableStateFlow<List<CustomAvatar>>(emptyList())
    val avatars: StateFlow<List<CustomAvatar>> = _avatars.asStateFlow()

    fun init(context: Context) {
        if (prefs != null) return
        val app = context.applicationContext
        prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val folder = File(app.filesDir, DIR_NAME).apply { mkdirs() }
        dir = folder
        val raw = prefs?.getString(KEY_LIST, null)
        if (!raw.isNullOrBlank()) {
            val stored = runCatching { json.decodeFromString<List<CustomAvatar>>(raw) }
                .getOrNull()
                .orEmpty()
            _avatars.value = stored.filter { File(folder, it.fileName).exists() }
        }
    }

    fun filePath(fileName: String): String {
        val folder = dir ?: return ""
        return File(folder, fileName).absolutePath
    }

    fun add(name: String, prompt: String, bytes: ByteArray): CustomAvatar? {
        val folder = dir ?: return null
        val id = UUID.randomUUID().toString().replace("-", "").take(12)
        val fileName = "avatar_$id.jpg"
        val saved = runCatching { File(folder, fileName).writeBytes(bytes) }.isSuccess
        if (!saved) return null
        val avatar = CustomAvatar(
            id = id,
            name = name,
            prompt = prompt,
            fileName = fileName,
            createdAt = System.currentTimeMillis(),
        )
        persist(_avatars.value + avatar)
        return avatar
    }

    fun remove(id: String) {
        val folder = dir ?: return
        val target = _avatars.value.firstOrNull { it.id == id } ?: return
        File(folder, target.fileName).delete()
        persist(_avatars.value.filterNot { it.id == id })
    }

    fun clear() {
        dir?.listFiles()?.forEach { it.delete() }
        _avatars.value = emptyList()
        prefs?.edit { clear() }
    }

    private fun persist(list: List<CustomAvatar>) {
        _avatars.value = list
        prefs?.edit {
            putString(KEY_LIST, json.encodeToString(list))
        }
    }
}
