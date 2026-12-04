package com.example.escolhacerta.data.fake

import com.example.escolhacerta.data.EvaluationRepository
import com.example.escolhacerta.model.Evaluation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeEvaluationRepository : EvaluationRepository {

    private val evaluations = MutableStateFlow<List<Evaluation>>(emptyList())

    override suspend fun save(e: Evaluation) {
        evaluations.value = evaluations.value + e
    }

    override fun getAll(): Flow<List<Evaluation>> {
        return evaluations
    }

    override suspend fun delete(id: Long) {
        evaluations.value = evaluations.value.filter { it.id != id }
    }
}
