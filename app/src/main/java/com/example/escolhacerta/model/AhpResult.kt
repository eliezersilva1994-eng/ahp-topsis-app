
package com.example.escolhacerta.model

data class AhpResult(
    val weights: DoubleArray,
    val lambdaMax: Double,
    val consistencyIndex: Double,
    val consistencyRatio: Double,
    val ri: Double = 1.12
) {

    val ci: Double
        get() = consistencyIndex

    val cr: Double
        get() = consistencyRatio

    val consistent: Boolean
        get() = cr.isFinite() && cr >= 0.0 && cr <= 0.10
}
