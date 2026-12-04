
package com.example.escolhacerta.domain

import com.example.escolhacerta.model.Criterion
import com.example.escolhacerta.model.DecisionResult
import com.example.escolhacerta.model.Product

object FakeTopsisEngine {

    fun rank(
        products: List<Product>,
        criteria: List<Criterion>,
        weights: DoubleArray
    ): List<DecisionResult> {

        require(products.size >= 2) {
            "Selecione pelo menos dois produtos."
        }

        require(criteria.isNotEmpty()) {
            "Nenhum critério encontrado."
        }

        require(weights.size == criteria.size) {
            "A quantidade de pesos deve corresponder aos critérios."
        }

        return products.mapIndexed { index, product ->

            DecisionResult(
                product = product,
                rank = index + 1,
                closenessCoefficient =
                    1.0 - index.toDouble() / products.size,
                distanceToIdeal = 0.0,
                distanceToAntiIdeal = 0.0
            )
        }
    }
}
