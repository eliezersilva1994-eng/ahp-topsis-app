package br.ufu.escolhacerta.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** Tela de "Carregando..." (RF22). */
@Composable
fun CarregandoView(
    modifier: Modifier = Modifier,
    texto: String = "Carregando catálogo..."
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(16.dp))
        Text(texto, style = MaterialTheme.typography.bodyLarge)
    }
}

/** Tela de erro com o botão "Tentar de novo" (RF22). */
@Composable
fun ErroView(
    mensagem: String,
    onTentarNovo: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Outlined.CloudOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(64.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "Não deu para carregar",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            mensagem,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onTentarNovo,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Icon(Icons.Outlined.Refresh, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text("Tentar de novo")
        }
    }
}

/**
 * Atalho: mostra Carregando, Erro ou o conteúdo, conforme o estado.
 * Exemplo na tela de Categorias:
 *   EstadoDaTela(estado, onTentarNovo = viewModel::carregar) { categorias -> ListaDeCategorias(categorias) }
 */
@Composable
fun <T> EstadoDaTela(
    estado: UiState<T>,
    onTentarNovo: () -> Unit,
    modifier: Modifier = Modifier,
    conteudo: @Composable (T) -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (estado) {
            UiState.Idle, UiState.Loading -> CarregandoView()
            is UiState.Error -> ErroView(estado.mensagem, onTentarNovo)
            is UiState.Success -> conteudo(estado.data)
        }
    }
}
