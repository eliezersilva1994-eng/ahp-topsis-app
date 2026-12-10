package com.example.escolhacerta.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.escolhacerta.data.EvaluationRepository
import com.example.escolhacerta.model.Evaluation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Uma opção de filtro: id da categoria e o nome para mostrar. */
data class FiltroCategoria(val id: String, val nome: String)

data class HistoricoUiState(
    val carregando: Boolean = true,
    val itens: List<Evaluation> = emptyList(),
    /** categorias que existem no histórico, para montar os filtros. */
    val categorias: List<FiltroCategoria> = emptyList(),
    /** null = "Todas". */
    val filtro: String? = null,
    val busca: String = "",
    val total: Int = 0
)

class HistoricoViewModel(
    private val repository: EvaluationRepository
) : ViewModel() {

    private val filtro = MutableStateFlow<String?>(null)
    private val busca = MutableStateFlow("")
    private var ultimaExcluida: Evaluation? = null

    val uiState: StateFlow<HistoricoUiState> =
        combine(repository.getAll(), filtro, busca) { todas, filtroAtual, textoBusca ->
            val recentesPrimeiro = todas.sortedByDescending { it.createdAt }
            val filtradas = recentesPrimeiro
                .filter { filtroAtual == null || it.categoryId == filtroAtual }
                .filter { textoBusca.isBlank() || nomeDoVencedor(it).contains(textoBusca.trim(), ignoreCase = true) }
            HistoricoUiState(
                carregando = false,
                itens = filtradas,
                categorias = recentesPrimeiro
                    .map { FiltroCategoria(it.categoryId, it.category.name) }
                    .distinctBy { it.id },
                filtro = filtroAtual,
                busca = textoBusca,
                total = todas.size
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoricoUiState())

    fun selecionarFiltro(categoryId: String?) {
        filtro.value = categoryId
    }

    fun buscar(texto: String) {
        busca.value = texto
    }

    fun excluir(avaliacao: Evaluation) {
        ultimaExcluida = avaliacao
        viewModelScope.launch { repository.delete(avaliacao.id) }
    }

    /** Botão "Desfazer" da mensagem que aparece depois de excluir. */
    fun desfazerExclusao() {
        val avaliacao = ultimaExcluida ?: return
        ultimaExcluida = null
        viewModelScope.launch { repository.save(avaliacao) }
    }

    companion object {
        fun nomeDoVencedor(e: Evaluation): String =
            e.ranking.firstOrNull()?.product?.name ?: "-"

        fun factory(repository: EvaluationRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { HistoricoViewModel(repository) }
        }
    }
}
