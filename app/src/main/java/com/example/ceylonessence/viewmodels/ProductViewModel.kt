package com.example.ceylonessence.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ceylonessence.data.Product
import com.example.ceylonessence.data.remote.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class ProductState(
    val isLoading: Boolean = false,
    val items: List<Product> = emptyList(),
    val error: String? = null
)

class ProductViewModel(private val repo: ProductRepository) : ViewModel() {
    private val _state = MutableStateFlow(ProductState())
    val state: StateFlow<ProductState> = _state

    fun load() = viewModelScope.launch {
        _state.value = _state.value.copy(isLoading = true, error = null)
        runCatching { repo.list() }
            .onSuccess { _state.value = ProductState(items = it) }
            .onFailure { _state.value = ProductState(error = it.message ?: "Failed to load products") }
    }
}

class ProductVMFactory(private val repo: ProductRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        ProductViewModel(repo) as T
}
