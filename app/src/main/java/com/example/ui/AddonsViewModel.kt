package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.model.StremioAddon
import com.example.model.StremioCatalogRef
import com.example.model.StremioMetaItem
import com.example.model.StremioStreamSource
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddonCatalogUiState(
    val addon: StremioAddon? = null,
    val selectedCatalog: StremioCatalogRef? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val items: List<StremioMetaItem> = emptyList(),
    val activeItemForStreams: StremioMetaItem? = null,
    val isLoadingStreams: Boolean = false,
    val streams: List<StremioStreamSource> = emptyList()
)

class AddonsViewModel(
    private val container: AppContainer
) : ViewModel() {

    private val repo = container.addonRepository

    val addons: StateFlow<List<StremioAddon>> = repo.addonsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _urlInput = MutableStateFlow("")
    val urlInput: StateFlow<String> = _urlInput.asStateFlow()

    private val _isInstalling = MutableStateFlow(false)
    val isInstalling: StateFlow<Boolean> = _isInstalling.asStateFlow()

    private val _installError = MutableStateFlow<String?>(null)
    val installError: StateFlow<String?> = _installError.asStateFlow()

    private val _refreshingUrl = MutableStateFlow<String?>(null)
    val refreshingUrl: StateFlow<String?> = _refreshingUrl.asStateFlow()

    private val _catalogState = MutableStateFlow(AddonCatalogUiState())
    val catalogState: StateFlow<AddonCatalogUiState> = _catalogState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    fun onUrlInputChange(value: String) {
        _urlInput.value = value
        if (_installError.value != null) _installError.value = null
    }

    fun installFromInput() {
        installAddon(_urlInput.value, clearInputOnSuccess = true)
    }

    fun installAddon(rawUrl: String, clearInputOnSuccess: Boolean = false) {
        if (_isInstalling.value) return
        viewModelScope.launch {
            _isInstalling.value = true
            _installError.value = null
            val result = repo.installOrRefreshAddon(rawUrl)
            _isInstalling.value = false
            result.fold(
                onSuccess = { addon ->
                    if (clearInputOnSuccess) _urlInput.value = ""
                    _messages.tryEmit("Installed ${addon.name} v${addon.version}")
                },
                onFailure = { err ->
                    _installError.value = err.message ?: "Could not load addon manifest."
                }
            )
        }
    }

    fun refreshAddon(addon: StremioAddon) {
        viewModelScope.launch {
            _refreshingUrl.value = addon.manifestUrl
            val result = repo.installOrRefreshAddon(addon.manifestUrl)
            _refreshingUrl.value = null
            result.fold(
                onSuccess = { updated ->
                    _messages.tryEmit("Updated ${updated.name} v${updated.version}")
                },
                onFailure = { err ->
                    _messages.tryEmit("Refresh failed: ${err.message ?: "network error"}")
                }
            )
        }
    }

    fun setAddonEnabled(addon: StremioAddon, enabled: Boolean) {
        viewModelScope.launch {
            repo.setAddonEnabled(addon.manifestUrl, enabled)
            _messages.tryEmit(if (enabled) "Enabled ${addon.name}" else "Disabled ${addon.name}")
        }
    }

    fun removeAddon(addon: StremioAddon) {
        viewModelScope.launch {
            repo.removeAddon(addon.manifestUrl)
            _messages.tryEmit("Removed ${addon.name}")
        }
    }

    fun openAddonCatalog(manifestUrl: String) {
        val addon = addons.value.firstOrNull { it.manifestUrl == manifestUrl } ?: return
        val firstCatalog = addon.catalogs.firstOrNull()
        _catalogState.value = AddonCatalogUiState(
            addon = addon,
            selectedCatalog = firstCatalog,
            searchQuery = "",
            isLoading = firstCatalog != null
        )
        if (firstCatalog != null) {
            loadCatalogItems(addon, firstCatalog, "")
        }
    }

    fun selectCatalog(catalog: StremioCatalogRef) {
        val addon = _catalogState.value.addon ?: return
        val query = _catalogState.value.searchQuery
        _catalogState.update { it.copy(selectedCatalog = catalog, isLoading = true, errorMessage = null) }
        loadCatalogItems(addon, catalog, query)
    }

    fun setCatalogSearchQuery(query: String) {
        _catalogState.update { it.copy(searchQuery = query) }
    }

    fun executeCatalogSearch() {
        val state = _catalogState.value
        val addon = state.addon ?: return
        val catalog = state.selectedCatalog ?: return
        loadCatalogItems(addon, catalog, state.searchQuery)
    }

    private fun loadCatalogItems(
        addon: StremioAddon,
        catalog: StremioCatalogRef,
        query: String
    ) {
        viewModelScope.launch {
            _catalogState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repo.fetchCatalog(addon, catalog, query)
            result.fold(
                onSuccess = { metas ->
                    _catalogState.update { it.copy(isLoading = false, items = metas, errorMessage = null) }
                },
                onFailure = { err ->
                    _catalogState.update {
                        it.copy(
                            isLoading = false,
                            items = emptyList(),
                            errorMessage = err.message ?: "Failed to load catalog."
                        )
                    }
                }
            )
        }
    }

    fun loadStreamsForItem(item: StremioMetaItem) {
        viewModelScope.launch {
            _catalogState.update {
                it.copy(
                    activeItemForStreams = item,
                    isLoadingStreams = true,
                    streams = emptyList()
                )
            }
            val found = repo.fetchStreamsFromEnabledAddons(item.type, item.id)
            _catalogState.update {
                it.copy(
                    isLoadingStreams = false,
                    streams = found
                )
            }
        }
    }

    fun dismissStreamsSheet() {
        _catalogState.update {
            it.copy(
                activeItemForStreams = null,
                isLoadingStreams = false,
                streams = emptyList()
            )
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AddonsViewModel(container) as T
        }
    }
}
