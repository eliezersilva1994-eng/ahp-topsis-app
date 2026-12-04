package com.example.escolhacerta.data

import com.example.escolhacerta.model.Evaluation
import kotlinx.coroutines.flow.Flow

interface EvaluationRepository {
    suspend fun save(e: Evaluation)
    fun getAll(): Flow<List<Evaluation>>
    suspend fun delete(id: Long)
}
