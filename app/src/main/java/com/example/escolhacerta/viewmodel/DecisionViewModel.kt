
package com.example.escolhacerta.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.escolhacerta.data.AppContainer
import com.example.escolhacerta.model.Category
import com.example.escolhacerta.model.Product
import com.example.escolhacerta.model.Evaluation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

class DecisionViewModel(
    private val appContainer: AppContainer
) : ViewModel() {

    private val _uiState = MutableStateFlow(DecisionUiState())

    val uiState: StateFlow<DecisionUiState> =
        _uiState.asStateFlow()

    // 1. Iniciar uma nova avaliação

    fun startEvaluation(
        category: Category,
        products: List<Product>
    ) {

        if (products.size < 2) {
            _uiState.update {
                it.copy(
                    errorMessage = "Selecione pelo menos dois produtos."
                )
            }
            return
        }

        val size = category.criteria.size

        val initialMatrix = category.defaultPairwiseMatrix

        val matrix = if (
            initialMatrix.size == size &&
            initialMatrix.all { row ->
                row.size == size && row.all { value ->
                    value.isFinite() && value in (1.0 / 9.0)..9.0
                }
            } && initialMatrix.indices.all { i ->
                kotlin.math.abs(initialMatrix[i][i] - 1.0) < 1e-6 &&
                        initialMatrix.indices.all { j ->
                            kotlin.math.abs(initialMatrix[i][j] * initialMatrix[j][i] - 1.0) < 1e-6
                        }
            }
        ) {
            initialMatrix.map { it.toList() }
        } else {
            List(size) { List(size) { 1.0 } }
        }

        val values = products.associate { product ->
            product.id to product.criteriaValues.toMap()
        }

        _uiState.value = DecisionUiState(
            category = category,
            selectedProducts = products,
            criteria = category.criteria,
            pairwiseMatrix = matrix,
            productValues = values
        )

        calculateAhp()
    }

    // 2. Atualizar comparação entre critérios

    fun updateComparison(
        row: Int,
        column: Int,
        value: Double
    ) {

        val state = _uiState.value

        if (row !in state.pairwiseMatrix.indices ||
            column !in state.pairwiseMatrix.indices ||
            row == column ||
            !value.isFinite() ||
            value < 1.0 / 9.0 ||
            value > 9.0
        ) {
            return
        }

        val matrix = state.pairwiseMatrix.map {
            it.toMutableList()
        }.toMutableList()

        matrix[row][column] = value

        matrix[column][row] = 1.0 / value

        _uiState.update {
            it.copy(
                pairwiseMatrix = matrix.map { row ->
                    row.toList()
                },
                ranking = emptyList(),
                evaluationSaved = false
            )
        }

        calculateAhp()
    }

    // 3. Calcular pesos e consistência AHP

    fun calculateAhp() {

        val state = _uiState.value

        if (state.pairwiseMatrix.isEmpty()) {
            return
        }

        try {

            val matrix = state.pairwiseMatrix.map {
                it.toDoubleArray()
            }.toTypedArray()

            val result =
                appContainer.ahpEngine.calculate(matrix)

            _uiState.update {
                it.copy(
                    ahpResult = result,
                    weights = result.weights.toList(),
                    consistencyRatio = result.consistencyRatio,
                    isConsistent = result.consistent,
                    ranking = emptyList(),
                    evaluationSaved = false,
                    errorMessage = null
                )
            }

        } catch (e: Exception) {

            _uiState.update {
                it.copy(
                    ahpResult = null,
                    weights = emptyList(),
                    isConsistent = false,
                    ranking = emptyList(),
                    evaluationSaved = false,
                    errorMessage = "Erro ao calcular o AHP."
                )
            }
        }
    }

    // 4. Editar valores dos produtos

    fun updateProductValue(
        productId: String,
        criterionId: String,
        value: Double
    ) {

        val state = _uiState.value

        if (!value.isFinite() || value < 0.0) {
            return
        }

        if (state.selectedProducts.none { it.id == productId } ||
            state.criteria.none { it.id == criterionId }
        ) {
            return
        }

        val values = state.productValues.toMutableMap()

        val productCriteria =
            values[productId].orEmpty().toMutableMap()

        productCriteria[criterionId] = value

        values[productId] = productCriteria.toMap()

        _uiState.update {
            it.copy(
                productValues = values.toMap(),
                ranking = emptyList(),
                evaluationSaved = false,
                errorMessage = null
            )
        }
    }

    // 5. Obter produtos com valores atualizados

    private fun getUpdatedProducts(
        state: DecisionUiState
    ): List<Product> {

        return state.selectedProducts.map { product ->

            product.copy(
                criteriaValues =
                    state.productValues[product.id]
                        ?: product.criteriaValues
            )
        }
    }

    // 6. Calcular ranking TOPSIS

    fun calculateRanking() {

        val state = _uiState.value

        if (!state.isConsistent ||
            state.selectedProducts.size < 2 ||
            state.criteria.isEmpty() ||
            state.weights.size != state.criteria.size
        ) {

            _uiState.update {
                it.copy(
                    errorMessage =
                        "Verifique os produtos e a consistência da matriz AHP."
                )
            }

            return
        }

        try {

            val products = getUpdatedProducts(state)

            val results = appContainer.topsisEngine.rank(
                products,
                state.criteria,
                state.weights.toDoubleArray()
            )

            _uiState.update {
                it.copy(
                    ranking = results,
                    evaluationSaved = false,
                    errorMessage = null
                )
            }

        } catch (e: Exception) {

            _uiState.update {
                it.copy(
                    ranking = emptyList(),
                    errorMessage = "Erro ao calcular o ranking TOPSIS."
                )
            }
        }
    }

    // 7. Salvar avaliação no histórico

    fun saveEvaluation() {

        val state = _uiState.value

        val category = state.category ?: return

        if (state.ranking.isEmpty() ||
            state.evaluationSaved ||
            state.isLoading
        ) {
            return
        }

        _uiState.update {
            it.copy(isLoading = true)
        }

        viewModelScope.launch {

            try {

                val evaluation = Evaluation(
                    category = category,
                    products = getUpdatedProducts(state),
                    criteria = state.criteria,
                    weights = state.weights,
                    results = state.ranking,
                    cr = state.consistencyRatio
                )

                appContainer.evaluationRepository.save(
                    evaluation
                )

                _uiState.update {
                    it.copy(
                        evaluationSaved = true,
                        errorMessage = null
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        errorMessage = "Erro ao salvar avaliação."
                    )
                }

            } finally {

                _uiState.update {
                    it.copy(isLoading = false)
                }
            }
        }
    }

    // 8. Limpar mensagem de erro

    fun clearError() {

        _uiState.update {
            it.copy(errorMessage = null)
        }
    }

    // 9. Reiniciar avaliação

    fun resetEvaluation() {

        _uiState.value = DecisionUiState()
    }
}
