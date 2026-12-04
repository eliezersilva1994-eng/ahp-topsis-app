
package com.example.escolhacerta.viewmodel

import com.example.escolhacerta.model.Category
import com.example.escolhacerta.model.Product
import com.example.escolhacerta.model.Criterion
import com.example.escolhacerta.model.AhpResult
import com.example.escolhacerta.model.DecisionResult

data class DecisionUiState(

    val category: Category? = null,

    val selectedProducts: List<Product> = emptyList(),

    val criteria: List<Criterion> = emptyList(),

    val pairwiseMatrix: List<List<Double>> = emptyList(),

    val weights: List<Double> = emptyList(),

    val ahpResult: AhpResult? = null,

    val consistencyRatio: Double = 0.0,

    val isConsistent: Boolean = false,

    val productValues: Map<String, Map<String, Double>> =
        emptyMap(),

    val ranking: List<DecisionResult> = emptyList(),

    val isLoading: Boolean = false,

    val errorMessage: String? = null,

    val evaluationSaved: Boolean = false
)
