package com.example.pantrypal

import androidx.compose.ui.graphics.Color
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Les trois niveaux d'urgence demandés dans le pitch.
 */
enum class ExpirationUrgency(val color: Color) {
    EXPIRED(Color(0xFFE53935)),        // Rouge
    NEAR_EXPIRY(Color(0xFFFB8C00)),    // Orange (moins de 48h)
    VALID(Color(0xFF43A047))           // Vert (plus de 48h)
}

/**
 * Représente un aliment enregistré dans la base de données locale Room.
 */
@Entity(tableName = "products")
data class ProductItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,               // Numéro unique auto-généré
    val barcode: String,            // Code-barres
    val name: String,               // Nom du produit
    val brand: String? = null,      // Marque
    val location: String = "Frigo", // Frigo ou Placard
    val expirationDateMillis: Long  // Date de péremption en millisecondes
) {
    fun getUrgency(): ExpirationUrgency {
        val now = System.currentTimeMillis()
        val diffMillis = expirationDateMillis - now
        val hoursRemaining = diffMillis / (1000 * 60 * 60)

        return when {
            diffMillis <= 0 -> ExpirationUrgency.EXPIRED
            hoursRemaining <= 48 -> ExpirationUrgency.NEAR_EXPIRY
            else -> ExpirationUrgency.VALID
        }
    }

    fun getRemainingDaysText(): String {
        val now = System.currentTimeMillis()
        val diffMillis = expirationDateMillis - now
        val days = diffMillis / (1000 * 60 * 60 * 24)

        return when {
            diffMillis <= 0 -> "Périmé"
            days == 0L -> "Aujourd'hui"
            days == 1L -> "1 jour restant"
            else -> "$days jours restants"
        }
    }
}