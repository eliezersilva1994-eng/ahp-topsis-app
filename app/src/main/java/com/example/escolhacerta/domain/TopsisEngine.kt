package com.example.escolhacerta.domain

import com.example.escolhacerta.model.Criterion
import com.example.escolhacerta.model.CriterionType
import com.example.escolhacerta.model.DecisionResult
import com.example.escolhacerta.model.Product
import kotlin.math.pow
import kotlin.math.sqrt

object TopsisEngine {

    data class TopsisDetailedOutput(
        val results: List<DecisionResult>,
        val normalizedMatrix: Array<DoubleArray>,
        val weightedMatrix: Array<DoubleArray>,
        val idealPositive: DoubleArray,
        val idealNegative: DoubleArray
    )

    fun rank(
        products: List<Product>,
        criteria: List<Criterion>,
        weights: DoubleArray
    ): List<DecisionResult> {
        return computeDetailed(products, criteria, weights).results
    }

    fun computeDetailed(
        products: List<Product>,
        criteria: List<Criterion>,
        weights: DoubleArray
    ): TopsisDetailedOutput {
        require(products.size >= 2) { "Selecione pelo menos dois produtos." }
        require(criteria.isNotEmpty()) { "Nenhum critério encontrado." }
        require(weights.size == criteria.size) {
            "A quantidade de pesos deve corresponder aos critérios."
        }
        require(weights.all { it.isFinite() && it >= 0.0 }) {
            "Os pesos não podem ser negativos."
        }

        val m = products.size
        val n = criteria.size

        // Garante que os pesos somem 1.0 (caso venham não normalizados)
        val weightSum = weights.sum()
        val normalizedWeights = if (weightSum > 0.0) {
            DoubleArray(n) { j -> weights[j] / weightSum }
        } else {
            DoubleArray(n) { 1.0 / n }
        }

        // 1. Matriz de decisão bruta X (m produtos x n critérios)
        val rawMatrix = Array(m) { i ->
            val product = products[i]
            DoubleArray(n) { j ->
                val criterionId = criteria[j].id
                product.criteriaValues[criterionId]
                    ?: throw IllegalArgumentException(
                        "Produto '${product.name}' não possui valor para o critério '$criterionId'."
                    )
            }
        }

        // 2. Normalização vetorial por coluna: r_ij = x_ij / sqrt(sum(x_ij^2))
        val normDenominators = DoubleArray(n) { j ->
            var sumSq = 0.0
            for (i in 0 until m) {
                sumSq += rawMatrix[i][j].pow(2)
            }
            sqrt(sumSq)
        }

        val normalizedMatrix = Array(m) { i ->
            DoubleArray(n) { j ->
                if (normDenominators[j] > 0.0) {
                    rawMatrix[i][j] / normDenominators[j]
                } else {
                    0.0
                }
            }
        }

        // 3. Matriz normalizada ponderada: v_ij = w_j * r_ij
        val weightedMatrix = Array(m) { i ->
            DoubleArray(n) { j ->
                normalizedMatrix[i][j] * normalizedWeights[j]
            }
        }

        // 4. Soluções Ideal Positiva (A+) e Ideal Negativa (A-)
        val idealPositive = DoubleArray(n)
        val idealNegative = DoubleArray(n)

        for (j in 0 until n) {
            var maxVal = weightedMatrix[0][j]
            var minVal = weightedMatrix[0][j]
            for (i in 1 until m) {
                val v = weightedMatrix[i][j]
                if (v > maxVal) maxVal = v
                if (v < minVal) minVal = v
            }

            if (criteria[j].type == CriterionType.BENEFIT) {
                idealPositive[j] = maxVal
                idealNegative[j] = minVal
            } else {
                // COST: menor valor é o melhor (A+), maior valor é o pior (A-)
                idealPositive[j] = minVal
                idealNegative[j] = maxVal
            }
        }

        // 5. Distâncias Euclidianas (d+ e d-) e Coeficiente de Proximidade (CCi)
        data class UnrankedItem(
            val product: Product,
            val cc: Double,
            val dPlus: Double,
            val dMinus: Double
        )

        val unranked = List(m) { i ->
            var sumSqPlus = 0.0
            var sumSqMinus = 0.0
            for (j in 0 until n) {
                sumSqPlus += (weightedMatrix[i][j] - idealPositive[j]).pow(2)
                sumSqMinus += (weightedMatrix[i][j] - idealNegative[j]).pow(2)
            }
            val dPlus = sqrt(sumSqPlus)
            val dMinus = sqrt(sumSqMinus)
            val denom = dPlus + dMinus
            // Se todos os produtos empatarem exatamente em tudo (denom == 0), CCi = 0.5
            val cc = if (denom > 0.0) dMinus / denom else 0.5

            UnrankedItem(
                product = products[i],
                cc = cc,
                dPlus = dPlus,
                dMinus = dMinus
            )
        }

        // 6. Ordena por maior CCi (desempate por menor d+ e ID do produto para estabilidade)
        val sortedResults = unranked
            .sortedWith(
                compareByDescending<UnrankedItem> { it.cc }
                    .thenBy { it.dPlus }
                    .thenBy { it.product.id }
            )
            .mapIndexed { index, item ->
                DecisionResult(
                    product = item.product,
                    rank = index + 1,
                    closenessCoefficient = item.cc,
                    distanceToIdeal = item.dPlus,
                    distanceToAntiIdeal = item.dMinus
                )
            }

        return TopsisDetailedOutput(
            results = sortedResults,
            normalizedMatrix = normalizedMatrix,
            weightedMatrix = weightedMatrix,
            idealPositive = idealPositive,
            idealNegative = idealNegative
        )
    }
}