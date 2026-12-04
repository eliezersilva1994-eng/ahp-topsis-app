package com.example.escolhacerta.ui.common

import com.google.gson.JsonParseException
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/** Os 4 estados de uma tela que depende de dados (seção 6 do relatório). */
sealed interface UiState<out T> {
    data object Idle : UiState<Nothing>
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val mensagem: String) : UiState<Nothing>
}

/** Traduz o erro técnico em uma frase que o usuário entende. */
fun Throwable.mensagemAmigavel(): String = when (this) {
    is UnknownHostException, is ConnectException ->
        "Sem conexão com a internet. Verifique o Wi-Fi ou os dados móveis."
    is SocketTimeoutException ->
        "A conexão está lenta e o catálogo não respondeu a tempo."
    is HttpException ->
        "O servidor do catálogo respondeu com erro (${code()}). Tente de novo em instantes."
    is JsonParseException ->
        "O catálogo veio em um formato inesperado."
    else ->
        "Não foi possível carregar o catálogo."
}

/**
 * Executa uma busca e já devolve Success ou Error.
 * Uso no ViewModel:
 *   _estado.value = UiState.Loading
 *   _estado.value = carregarComEstado { repository.getCategories() }
 */
suspend fun <T> carregarComEstado(bloco: suspend () -> T): UiState<T> =
    try {
        UiState.Success(bloco())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        UiState.Error(e.mensagemAmigavel())
    }
