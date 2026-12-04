
package com.example.escolhacerta.domain

import com.example.escolhacerta.model.Criterion
import com.example.escolhacerta.model.DecisionResult
import com.example.escolhacerta.model.Product

object FakeSensitivityAnalyzer {

    fun simulate(
        products: List<Product>,
        criteria: List<Criterion>,
        weights: DoubleArray,
        criterionIndex: Int,
        newWeight: Double
    ): List<DecisionResult> {

        require(criterionIndex in criteria.indices) {
            "Critério inválido."
        }

        require(newWeight.isFinite() && newWeight in 0.0..1.0) {
            "O peso deve estar entre 0 e 1."
        }

        return FakeTopsisEngine.rank(
            products,
            criteria,
            weights
        )
    }
}
