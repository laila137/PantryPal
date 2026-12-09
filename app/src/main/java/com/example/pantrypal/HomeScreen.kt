package com.example.pantrypal

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    products: List<ProductItem>,
    onAddClick: () -> Unit,
    onProductClick: (ProductItem) -> Unit
) {
    // État pour le texte recherché
    var searchQuery by remember { mutableStateOf("") }

    // Filtrage des produits selon le texte saisi
    val filteredProducts = products.filter {
        it.name.contains(searchQuery, ignoreCase = true) ||
                (it.brand?.contains(searchQuery, ignoreCase = true) == true)
    }

    // Nombre de produits urgents (périmés ou moins de 48h)
    val urgentCount = products.count {
        val urgency = it.getUrgency()
        urgency == ExpirationUrgency.EXPIRED || urgency == ExpirationUrgency.NEAR_EXPIRY
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("PantryPal") }
            )
        },
        floatingActionButton = {
            // Bouton rond "+" pour ajouter ou scanner un aliment
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "+",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Barre de recherche
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Rechercher un produit...") },
                singleLine = true
            )

            // Texte récapitulatif
            Text(
                text = if (urgentCount > 0) "$urgentCount produit(s) à consommer rapidement" else "Tout est sous contrôle !",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Liste optimisée des produits
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredProducts) { product ->
                    ProductRow(
                        product = product,
                        onClick = { onProductClick(product) }
                    )
                }
            }
        }
    }
}