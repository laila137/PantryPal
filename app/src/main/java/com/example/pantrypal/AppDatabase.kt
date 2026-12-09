package com.example.pantrypal

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Gestionnaire de persistance locale autonome.
 * Il enregistre les produits dans un fichier local sur le téléphone.
 */
class AppDatabase private constructor(private val context: Context) : ProductDao {

    private val file = File(context.filesDir, "pantry_products.json")
    private val _productsFlow = MutableStateFlow<List<ProductItem>>(emptyList())

    init {
        loadFromDisk()
    }

    override fun getAllProducts(): Flow<List<ProductItem>> {
        return _productsFlow.asStateFlow()
    }

    override suspend fun insertProduct(product: ProductItem) {
        val current = _productsFlow.value.toMutableList()
        // Remplace si déjà présent, sinon ajoute
        current.removeAll { it.id == product.id }
        current.add(0, product)
        // Tri automatique par date de péremption la plus proche
        current.sortBy { it.expirationDateMillis }
        _productsFlow.value = current
        saveToDisk(current)
    }

    override suspend fun deleteProduct(product: ProductItem) {
        val current = _productsFlow.value.toMutableList()
        current.removeAll { it.id == product.id }
        _productsFlow.value = current
        saveToDisk(current)
    }

    private fun loadFromDisk() {
        if (!file.exists()) {
            // Produits par défaut lors de la première ouverture
            val now = System.currentTimeMillis()
            val day = 24L * 60 * 60 * 1000
            val initial = listOf(
                ProductItem(1, "3017620422003", "Yaourt nature", "Danone", "Frigo", now + (2 * day)),
                ProductItem(2, "8001234567890", "Tomates concassées", "Cirio", "Placard", now + (7 * day)),
                ProductItem(3, "3228881234567", "Lait demi-écrémé", "Candia", "Frigo", now - (1 * day))
            )
            _productsFlow.value = initial
            saveToDisk(initial)
            return
        }

        try {
            val jsonStr = file.readText()
            val array = JSONArray(jsonStr)
            val list = mutableListOf<ProductItem>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    ProductItem(
                        id = obj.getLong("id"),
                        barcode = obj.getString("barcode"),
                        name = obj.getString("name"),
                        brand = if (obj.has("brand")) obj.getString("brand") else null,
                        location = obj.optString("location", "Frigo"),
                        expirationDateMillis = obj.getLong("expirationDateMillis")
                    )
                )
            }
            list.sortBy { it.expirationDateMillis }
            _productsFlow.value = list
        } catch (e: Exception) {
            _productsFlow.value = emptyList()
        }
    }

    private fun saveToDisk(list: List<ProductItem>) {
        try {
            val array = JSONArray()
            for (item in list) {
                val obj = JSONObject()
                obj.put("id", item.id)
                obj.put("barcode", item.barcode)
                obj.put("name", item.name)
                obj.put("brand", item.brand)
                obj.put("location", item.location)
                obj.put("expirationDateMillis", item.expirationDateMillis)
                array.put(obj)
            }
            file.writeText(array.toString())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = AppDatabase(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }
}