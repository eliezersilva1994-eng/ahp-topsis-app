
package com.example.escolhacerta.model

data class Evaluation(
    val id: Long = 0,
    val category: Category,
    val products: List<Product>,
    val criteria: List<Criterion>,
    val weights: List<Double>,
    val results: List<DecisionResult>,
    val createdAt: Long = System.currentTimeMillis(),
    val cr: Double = Double.NaN
) {

    val timestamp: Long
        get() = createdAt

    val categoryId: String
        get() = category.id

    val productIds: List<String>
        get() = products.map { it.id }

    val winnerId: String
        get() = results.minByOrNull {
            it.rankPosition
        }?.product?.id.orEmpty()

    val ranking: List<DecisionResult>
        get() = results.sortedBy {
            it.rankPosition
        }
}
