
package com.example.escolhacerta.domain

import com.example.escolhacerta.model.AhpResult

object FakeAhpEngine {

    fun calculate(matrix: Array<DoubleArray>): AhpResult {

        val n = matrix.size

        require(n > 0) {
            "A matriz não pode estar vazia."
        }

        require(matrix.all { it.size == n }) {
            "A matriz deve ser quadrada."
        }

        val weights = DoubleArray(n) { 1.0 / n }

        return AhpResult(
            weights = weights,
            lambdaMax = n.toDouble(),
            consistencyIndex = 0.0,
            consistencyRatio = 0.0
        )
    }
}
