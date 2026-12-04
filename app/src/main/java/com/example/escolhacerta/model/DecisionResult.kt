
package com.example.escolhacerta.model

data class DecisionResult(
    val product: Product,
    val rank: Int,
    val closenessCoefficient: Double,
    val distanceToIdeal: Double = 0.0,
    val distanceToAntiIdeal: Double = 0.0
) {

    val rankPosition: Int
        get() = rank
}
