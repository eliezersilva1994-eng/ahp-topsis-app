package com.example.escolhacerta.domain

import com.example.escolhacerta.model.Criterion
import com.example.escolhacerta.model.DecisionResult
import com.example.escolhacerta.model.Product

object SensitivityAnalyzer {

    fun simulate(
        products: List<Product>,
        criteria: List<Criterion>,
        weights: DoubleArray,
        criterionIndex: Int,
        newWeight: Double
    ): List<DecisionResult> {
        val adjustedWeights = adjustWeights(weights, criterionIndex, newWeight)
        return TopsisEngine.rank(products, criteria, adjustedWeights)
    }

    fun adjustWeights(
        weights: DoubleArray,
        criterionIndex: Int,
        newWeight: Double
    ): DoubleArray {
        require(weights.isNotEmpty()) { "O vetor de pesos não pode estar vazio." }
        require(criterionIndex in weights.indices) { "Critério inválido." }
        require(newWeight.isFinite() && newWeight in 0.0..1.0) {
            "O peso deve estar entre 0 e 1."
        }

        val n = weights.size
        if (n == 1) return doubleArrayOf(1.0)

        val clampedNewWeight = newWeight.coerceIn(0.0, 1.0)
        val remainingTarget = 1.0 - clampedNewWeight

        // Soma atual dos demais critérios (exceto o alterado)
        var otherSum = 0.0
        for (i in 0 until n) {
            if (i != criterionIndex) {
                otherSum += weights[i]
            }
        }

        return DoubleArray(n) { i ->
            when {
                i == criterionIndex -> clampedNewWeight
                otherSum > 0.0 -> weights[i] * (remainingTarget / otherSum)
                else -> remainingTarget / (n - 1)
            }
        }
    }
}