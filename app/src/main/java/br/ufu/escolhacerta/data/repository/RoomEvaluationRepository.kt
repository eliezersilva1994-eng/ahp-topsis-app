package br.ufu.escolhacerta.data.repository

import br.ufu.escolhacerta.data.EvaluationRepository
import br.ufu.escolhacerta.data.local.EvaluationDao
import br.ufu.escolhacerta.model.AhpResult
import br.ufu.escolhacerta.model.DecisionResult
import br.ufu.escolhacerta.model.Evaluation
import kotlinx.coroutines.flow.Flow

/** Versão REAL do histórico: grava no banco local (Room). */
class RoomEvaluationRepository(
    private val dao: EvaluationDao
) : EvaluationRepository {

    override suspend fun save(e: Evaluation) {
        dao.insert(e)
    }

    override fun getAll(): Flow<List<Evaluation>> = dao.observeAll()

    override suspend fun delete(id: Long) {
        dao.deleteById(id)
    }

    /** Usado pelo botão "Limpar histórico" da tela de Ajustes. */
    suspend fun clear() {
        dao.deleteAll()
    }
}

/**
 * Monta a Evaluation a partir do resultado do fluxo.
 * No DecisionViewModel basta 1 linha:
 *   viewModelScope.launch { evaluationRepository.save(novaAvaliacao(categoria.id, ahp, ranking)) }
 */
fun novaAvaliacao(
    categoryId: String,
    ahp: AhpResult,
    ranking: List<DecisionResult>
): Evaluation {
    val ordenado = ranking.sortedBy { it.rankPosition }
    return Evaluation(
        timestamp = System.currentTimeMillis(),
        categoryId = categoryId,
        productIds = ordenado.map { it.product.id },
        weights = ahp.weights.toList(),
        cr = ahp.cr,
        winnerId = ordenado.first().product.id,
        ranking = ordenado
    )
}
