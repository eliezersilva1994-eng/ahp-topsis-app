
package com.example.escolhacerta.model

data class Category(
    val id: String,
    val name: String,
    val description: String = "",
    val icon: String = "",
    val criteria: List<Criterion>,
    val products: List<Product> = emptyList(),
    val iconUrl: String = "",
    val defaultPairwiseMatrix: List<List<Double>> =
        List(criteria.size) {
            List(criteria.size) { 1.0 }
        }
)
