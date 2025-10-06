package com.example.ceylonessence.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ceylonessence.data.Product
import com.example.ceylonessence.data.remote.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class HomeState(
    val isLoading: Boolean = false,
    val featured: List<Product> = emptyList(),
    val error: String? = null
)

class HomeViewModel(private val repo: ProductRepository) : ViewModel() {
    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state

    fun loadFeatured() = viewModelScope.launch {
        _state.value = _state.value.copy(isLoading = true, error = null)
        runCatching { repo.topSellers() }
            .onSuccess { _state.value = HomeState(featured = it) }
            .onFailure { _state.value = HomeState(error = it.message ?: "Failed to load hot sellers") }
    }
}

class HomeVMFactory(private val repo: ProductRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        HomeViewModel(repo) as T
}
