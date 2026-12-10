package com.example.escolhacerta.data.repository

import com.example.escolhacerta.data.EvaluationRepository
import com.example.escolhacerta.data.local.EvaluationDao
import com.example.escolhacerta.data.local.EvaluationEntity
import com.example.escolhacerta.model.Evaluation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Versão REAL do histórico: grava no banco local (Room).
 * O DecisionViewModel da Kamylla já chama save() no botão "Salvar" do Ranking.
 */
class RoomEvaluationRepository(
    private val dao: EvaluationDao
) : EvaluationRepository {

    override suspend fun save(e: Evaluation) {
        dao.insert(EvaluationEntity.from(e))
    }

    override fun getAll(): Flow<List<Evaluation>> =
        dao.observeAll().map { linhas -> linhas.map { it.toModel() } }

    override suspend fun delete(id: Long) {
        dao.deleteById(id)
    }

    /** Usado pelo botão "Limpar histórico" da tela de Ajustes. */
    suspend fun clear() {
        dao.deleteAll()
    }
}
