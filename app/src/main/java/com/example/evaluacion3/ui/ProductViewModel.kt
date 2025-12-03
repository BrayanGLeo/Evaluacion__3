package com.example.evaluacion3.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.evaluacion3.data.model.Product
import com.example.evaluacion3.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProductUiState(
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class ProductViewModel(
    private val repository: ProductRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductUiState())
    val uiState: StateFlow<ProductUiState> = _uiState.asStateFlow()

    fun loadFromApi() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = repository.getProductsFromApi()
            result.fold(
                onSuccess = { list ->
                    _uiState.update { it.copy(products = list, isLoading = false) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, error = "Error API: ${err.message}") }
                }
            )
        }
    }

    fun loadFromDb() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val list = repository.getProductsFromDb()
            if (list.isEmpty()) {
                _uiState.update { it.copy(isLoading = false, error = "Base de datos vacía. Carga de la API primero.") }
            } else {
                _uiState.update { it.copy(products = list, isLoading = false) }
            }
        }
    }

    fun saveToDb() {
        val currentList = _uiState.value.products
        if (currentList.isNotEmpty()) {
            viewModelScope.launch {
                repository.saveProductsToLocal(currentList)
            }
        }
    }

    fun deleteAllProducts() {
        viewModelScope.launch {
            repository.deleteAllProductsFromDb()
            loadFromDb()
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            repository.deleteProductFromDb(product)
            loadFromDb()
        }
    }

    fun saveSingleProduct(product: Product) {
        viewModelScope.launch {
            repository.saveSingleProductToLocal(product)
        }
    }
}