package com.example.pantrypal

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductScreen(
    onBack: () -> Unit,
    onSaveProduct: (ProductItem) -> Unit
) {
    // Champs du formulaire
    var name by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("Frigo") }
    var daysUntilExpiry by remember { mutableStateOf("7") } // Par défaut 7 jours

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scanner & Ajouter") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("< Annuler")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Zone simulant le cadre du scanner caméra
            Text(
                text = "SCANNEZ LE CODE-BARRES",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .size(width = 240.dp, height = 120.dp)
                    .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "[ Cadre Caméra ]",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Formulaire
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nom de l'aliment *") },
                placeholder = { Text("ex. Pâtes complètes") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = brand,
                onValueChange = { brand = it },
                label = { Text("Marque (optionnel)") },
                placeholder = { Text("ex. Barilla") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = daysUntilExpiry,
                onValueChange = { daysUntilExpiry = it },
                label = { Text("Périme dans combien de jours ?") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Choix du lieu de rangement (Frigo vs Placard)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Rangement : ", fontWeight = FontWeight.SemiBold)

                RadioButton(
                    selected = location == "Frigo",
                    onClick = { location = "Frigo" }
                )
                Text("Frigo")

                Spacer(modifier = Modifier.size(16.dp))

                RadioButton(
                    selected = location == "Placard",
                    onClick = { location = "Placard" }
                )
                Text("Placard")
            }

            Spacer(modifier = Modifier.weight(1f))

            // Bouton de validation
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val days = daysUntilExpiry.toLongOrNull() ?: 7L
                        val expiryMillis = System.currentTimeMillis() + (days * 24L * 60 * 60 * 1000)

                        val newProduct = ProductItem(
                            id = System.currentTimeMillis(), // Génère un identifiant unique
                            barcode = "MANUAL_${System.currentTimeMillis()}",
                            name = name.trim(),
                            brand = brand.trim().ifEmpty { null },
                            location = location,
                            expirationDateMillis = expiryMillis
                        )
                        onSaveProduct(newProduct)
                    }
                },
                enabled = name.isNotBlank(), // Actif seulement si l'utilisateur a donné un nom
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00796B))
            ) {
                Text(
                    text = "Enregistrer dans l'inventaire",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}