package com.example.memfree.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.memfree.domain.model.DeviceStats
import com.example.memfree.domain.model.MediaItem
import com.example.memfree.domain.repository.DeleteRequest
import com.example.memfree.domain.usecase.ClearCacheUseCase
import com.example.memfree.domain.usecase.CreateDeleteRequestUseCase
import com.example.memfree.domain.usecase.FindLargeMediaUseCase
import com.example.memfree.domain.usecase.FreeRamUseCase
import com.example.memfree.domain.usecase.GetDeviceStatsUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainUiState(
    val stats: DeviceStats? = null,
    val media: List<MediaItem> = emptyList(),
    val selected: Set<String> = emptySet(),
) {
    val selectedItems: List<MediaItem> get() = media.filter { it.uri in selected }
}

/** One-shot effects the UI must handle exactly once (toasts, launching system dialogs). */
sealed interface MainEvent {
    data class CacheCleared(val bytes: Long) : MainEvent
    data class RamFreed(val bytes: Long) : MainEvent
    data class ConfirmDelete(val request: DeleteRequest) : MainEvent
    data object DeleteUnsupported : MainEvent
}

class MainViewModel(
    private val getDeviceStats: GetDeviceStatsUseCase,
    private val freeRam: FreeRamUseCase,
    private val clearCache: ClearCacheUseCase,
    private val findLargeMedia: FindLargeMediaUseCase,
    private val createDeleteRequest: CreateDeleteRequestUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(MainUiState(stats = getDeviceStats()))
    val state: StateFlow<MainUiState> = _state.asStateFlow()

    private val _events = Channel<MainEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun refresh() = _state.update { it.copy(stats = getDeviceStats()) }

    fun onFreeRam() = viewModelScope.launch {
        val result = freeRam()
        refresh()
        _events.send(MainEvent.RamFreed(result.gainedBytes))
    }

    fun onClearCache() = viewModelScope.launch {
        val freed = clearCache()
        refresh()
        _events.send(MainEvent.CacheCleared(freed))
    }

    fun onLoadLargeMedia() = viewModelScope.launch {
        val items = findLargeMedia()
        _state.update { it.copy(media = items, selected = emptySet()) }
    }

    fun onToggleSelection(item: MediaItem) = _state.update {
        val next = if (item.uri in it.selected) it.selected - item.uri else it.selected + item.uri
        it.copy(selected = next)
    }

    fun onDeleteSelected() = viewModelScope.launch {
        val request = createDeleteRequest(_state.value.selectedItems)
        _events.send(request?.let(MainEvent::ConfirmDelete) ?: MainEvent.DeleteUnsupported)
    }

    class Factory(
        private val getDeviceStats: GetDeviceStatsUseCase,
        private val freeRam: FreeRamUseCase,
        private val clearCache: ClearCacheUseCase,
        private val findLargeMedia: FindLargeMediaUseCase,
        private val createDeleteRequest: CreateDeleteRequestUseCase,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            MainViewModel(getDeviceStats, freeRam, clearCache, findLargeMedia, createDeleteRequest) as T
    }
}
