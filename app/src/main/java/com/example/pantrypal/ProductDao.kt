package com.example.pantrypal

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {

    // Récupère tous les produits triés du plus urgent au moins urgent (date croissante)
    @Query("SELECT * FROM products ORDER BY expirationDateMillis ASC")
    fun getAllProducts(): Flow<List<ProductItem>>

    // Insère un nouveau produit
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductItem)

    // Supprime un produit (quand on clique sur Consommé ou Jeter)
    @Delete
    suspend fun deleteProduct(product: ProductItem)
}