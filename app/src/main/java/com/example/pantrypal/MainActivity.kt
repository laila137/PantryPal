package com.example.pantrypal

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.pantrypal.ui.theme.PantryPalTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Initialisation de la base locale
        val database = AppDatabase.getDatabase(this)

        // 2. Création du ViewModel (Cours 5)
        val viewModel = PantryViewModel(database)
        setContent {
            PantryPalTheme {
                // On observe en temps réel la liste des produits depuis Room
                val productsList by viewModel.productsList.collectAsState()

                // États de navigation
                var isAddingProduct by remember { mutableStateOf(false) }
                var selectedProduct by remember { mutableStateOf<ProductItem?>(null) }

                val currentSelected = selectedProduct

                when {
                    // ÉCRAN 2 : SCAN & AJOUT
                    isAddingProduct -> {
                        AddProductScreen(
                            onBack = { isAddingProduct = false },
                            onSaveProduct = { newProduct ->
                                // Sauvegarde dans Room via le ViewModel !
                                viewModel.addProduct(newProduct)
                                isAddingProduct = false
                                Toast.makeText(this, "${newProduct.name} enregistré !", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }

                    // ÉCRAN 3 : DÉTAIL D'UN PRODUIT
                    currentSelected != null -> {
                        ProductDetailScreen(
                            product = currentSelected,
                            onBack = { selectedProduct = null },
                            onConsumed = {
                                // Suppression de Room car consommé
                                viewModel.removeProduct(currentSelected)
                                selectedProduct = null
                                Toast.makeText(this, "${currentSelected.name} consommé !", Toast.LENGTH_SHORT).show()
                            },
                            onDiscarded = {
                                // Suppression de Room car jeté
                                viewModel.removeProduct(currentSelected)
                                selectedProduct = null
                                Toast.makeText(this, "${currentSelected.name} retiré du stock !", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }

                    // ÉCRAN 1 : ACCUEIL
                    else -> {
                        HomeScreen(
                            products = productsList,
                            onAddClick = { isAddingProduct = true },
                            onProductClick = { product -> selectedProduct = product }
                        )
                    }
                }
            }
        }
    }
}