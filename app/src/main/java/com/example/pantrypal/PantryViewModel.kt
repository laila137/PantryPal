package com.example.pantrypal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PantryViewModel(
    private val productDao: ProductDao
) : ViewModel() {

    // Convertit le Flow de Room en StateFlow pour que Jetpack Compose puisse l'écouter
    val productsList: StateFlow<List<ProductItem>> = productDao.getAllProducts()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Ajouter un produit dans la base de données (en arrière-plan via coroutine)
    fun addProduct(product: ProductItem) {
        viewModelScope.launch {
            productDao.insertProduct(product)
        }
    }

    // Supprimer un produit de la base de données
    fun removeProduct(product: ProductItem) {
        viewModelScope.launch {
            productDao.deleteProduct(product)
        }
    }
}