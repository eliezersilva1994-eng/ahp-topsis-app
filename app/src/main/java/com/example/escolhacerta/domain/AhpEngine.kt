package com.example.escolhacerta.domain

import com.example.escolhacerta.model.AhpResult
import kotlin.math.max

object AhpEngine {

    // Tabela de Índices Randômicos (IR) de Saaty para matrizes de ordem n = 1..10
    private val RI_TABLE = mapOf(
        1 to 0.00,
        2 to 0.00,
        3 to 0.58,
        4 to 0.90,
        5 to 1.12,
        6 to 1.24,
        7 to 1.32,
        8 to 1.41,
        9 to 1.45,
        10 to 1.49
    )

    fun calculate(matrix: Array<DoubleArray>): AhpResult {
        val n = matrix.size
        require(n > 0) { "A matriz não pode estar vazia." }
        require(matrix.all { it.size == n }) { "A matriz deve ser quadrada." }
        require(matrix.all { row -> row.all { it.isFinite() && it > 0.0 } }) {
            "Todos os elementos da matriz AHP devem ser números positivos."
        }

        // 1. Soma de cada coluna j
        val colSums = DoubleArray(n) { j ->
            var sum = 0.0
            for (i in 0 until n) {
                sum += matrix[i][j]
            }
            require(sum > 0.0) { "A soma da coluna $j deve ser maior que zero." }
            sum
        }

        // 2. Normalização por coluna e média de cada linha i -> vetor de pesos (w)
        val weights = DoubleArray(n) { i ->
            var rowSum = 0.0
            for (j in 0 until n) {
                rowSum += matrix[i][j] / colSums[j]
            }
            rowSum / n
        }

        // 3. Cálculo de Lambda Max: média de (A * w)_i / w_i
        var lambdaSum = 0.0
        for (i in 0 until n) {
            var awRow = 0.0
            for (j in 0 until n) {
                awRow += matrix[i][j] * weights[j]
            }
            lambdaSum += awRow / weights[i]
        }
        val lambdaMax = lambdaSum / n

        // 4. Índice de Consistência (IC) e Razão de Consistência (RC)
        val ri = RI_TABLE[n] ?: 1.12
        val ci = if (n > 1) max(0.0, (lambdaMax - n) / (n - 1)) else 0.0
        val cr = if (n > 2 && ri > 0.0) ci / ri else 0.0

        return AhpResult(
            weights = weights,
            lambdaMax = lambdaMax,
            consistencyIndex = ci,
            consistencyRatio = cr,
            ri = ri
        )
    }
}