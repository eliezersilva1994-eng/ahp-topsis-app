
package com.example.escolhacerta.data

import com.example.escolhacerta.model.Category

interface ProductRepository {
    suspend fun getCategories(): List<Category>
}


