package com.example.escolhacerta.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.escolhacerta.data.settings.SettingsRepository
import com.example.escolhacerta.ui.common.mensagemAmigavel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AjustesUiState(
    val temaEscuro: Boolean = false,
    val ultimaSincronizacao: Long? = null,
    val atualizando: Boolean = false,
    val mensagem: String? = null
)

/**
 * As ações "atualizar catálogo" e "limpar histórico" chegam como funções
 * para esta tela não depender da implementação dos repositórios.
 */
class AjustesViewModel(
    private val settings: SettingsRepository,
    private val atualizarCatalogoAcao: suspend () -> Unit,
    private val limparHistoricoAcao: suspend () -> Unit
) : ViewModel() {

    private val atualizando = MutableStateFlow(false)
    private val mensagem = MutableStateFlow<String?>(null)

    val uiState: StateFlow<AjustesUiState> = combine(
        settings.temaEscuro,
        settings.ultimaSincronizacao,
        atualizando,
        mensagem
    ) { tema, sinc, atualizandoAgora, msg ->
        AjustesUiState(tema, sinc, atualizandoAgora, msg)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AjustesUiState())

    fun alternarTema(ativo: Boolean) {
        viewModelScope.launch { settings.setTemaEscuro(ativo) }
    }

    fun atualizarCatalogo() {
        if (atualizando.value) return
        viewModelScope.launch {
            atualizando.value = true
            try {
                atualizarCatalogoAcao()
                settings.registrarSincronizacao()
                mensagem.value = "Catálogo atualizado"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mensagem.value = e.mensagemAmigavel()
            } finally {
                atualizando.value = false
            }
        }
    }

    fun limparHistorico() {
        viewModelScope.launch {
            limparHistoricoAcao()
            mensagem.value = "Histórico apagado"
        }
    }

    fun mensagemExibida() {
        mensagem.value = null
    }

    companion object {
        fun factory(
            settings: SettingsRepository,
            atualizarCatalogo: suspend () -> Unit,
            limparHistorico: suspend () -> Unit
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { AjustesViewModel(settings, atualizarCatalogo, limparHistorico) }
        }
    }
}
