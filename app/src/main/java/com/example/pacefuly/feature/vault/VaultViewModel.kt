package com.example.pacefuly.feature.vault

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pacefuly.feature.vault.data.VaultCatalog
import com.example.pacefuly.feature.vault.data.VaultCollectible
import com.example.pacefuly.feature.vault.data.VaultKind
import com.example.pacefuly.feature.vault.data.VaultRules
import com.example.pacefuly.feature.vault.data.VaultSnapshot
import com.example.pacefuly.feature.vault.data.VaultStore
import com.example.pacefuly.feature.vault.data.LevelInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class VaultItemUi(
    val collectible: VaultCollectible,
    val unlocked: Boolean,
)

data class VaultUiState(
    val level: LevelInfo = VaultRules.levelInfo(0),
    val selectedKind: VaultKind = VaultKind.Character,
    val items: List<VaultItemUi> = emptyList(),
    val selectedItem: VaultItemUi? = null,
    val unlockedCount: Int = 0,
    val totalCount: Int = VaultCatalog.items.size,
)

sealed interface VaultEvent {
    data class SelectKind(val kind: VaultKind) : VaultEvent
    data class SelectItem(val id: String) : VaultEvent
    data object DismissItem : VaultEvent
}

class VaultViewModel : ViewModel() {

    private val selectedKind = MutableStateFlow(VaultKind.Character)
    private val selectedItemId = MutableStateFlow<String?>(null)

    val uiState: StateFlow<VaultUiState> = combine(
        VaultStore.state,
        selectedKind,
        selectedItemId,
    ) { snapshot, kind, itemId ->
        buildState(snapshot, kind, itemId)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = buildState(VaultStore.state.value, VaultKind.Character, null),
    )

    fun onEvent(event: VaultEvent) {
        when (event) {
            is VaultEvent.SelectKind -> {
                selectedKind.value = event.kind
                selectedItemId.value = null
            }

            is VaultEvent.SelectItem -> selectedItemId.value = event.id

            VaultEvent.DismissItem -> selectedItemId.value = null
        }
    }

    private fun buildState(
        snapshot: VaultSnapshot,
        kind: VaultKind,
        itemId: String?,
    ): VaultUiState {
        val unlocked = snapshot.unlockedIds
        val selected = itemId
            ?.let(VaultCatalog.byId::get)
            ?.let { VaultItemUi(it, it.id in unlocked) }
        return VaultUiState(
            level = VaultRules.levelInfo(snapshot.xp),
            selectedKind = kind,
            items = VaultCatalog.ofKind(kind).map { VaultItemUi(it, it.id in unlocked) },
            selectedItem = selected,
            unlockedCount = unlocked.count { VaultCatalog.byId.containsKey(it) },
            totalCount = VaultCatalog.items.size,
        )
    }
}
