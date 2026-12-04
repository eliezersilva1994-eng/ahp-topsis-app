
package com.example.escolhacerta.data.fake

import android.content.Context
import com.example.escolhacerta.data.ProductRepository
import com.example.escolhacerta.model.Category
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class FakeProductRepository(
    private val context: Context
) : ProductRepository {

    private data class CatalogResponse(
        val categories: List<Category>
    )

    override suspend fun getCategories(): List<Category> =
        withContext(Dispatchers.IO) {

            val json = context.assets
                .open("catalogo-exemplo.json")
                .bufferedReader()
                .use { it.readText() }

            val catalog = Gson().fromJson(
                json,
                CatalogResponse::class.java
            )

            catalog.categories
        }
}
