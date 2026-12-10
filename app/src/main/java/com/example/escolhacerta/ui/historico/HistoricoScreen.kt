package com.example.escolhacerta.ui.historico

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.escolhacerta.model.Evaluation
import com.example.escolhacerta.ui.theme.Success
import com.example.escolhacerta.ui.theme.Winner
import com.example.escolhacerta.util.compartilharAvaliacao
import com.example.escolhacerta.util.formatarBR
import com.example.escolhacerta.viewmodel.FiltroCategoria
import com.example.escolhacerta.viewmodel.HistoricoUiState
import com.example.escolhacerta.viewmodel.HistoricoViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.escolhacerta.ui.theme.Error as CorErro

/** Tela 10 – Histórico (rota Routes.HISTORY). */
@Composable
fun HistoricoScreen(
    viewModel: HistoricoViewModel,
    onBack: () -> Unit
) {
    val estado by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            HistoricoConteudo(
                estado = estado,
                onBack = onBack,
                onFiltro = viewModel::selecionarFiltro,
                onBusca = viewModel::buscar,
                onCompartilhar = { compartilharAvaliacao(context, it) },
                onExcluir = { avaliacao ->
                    viewModel.excluir(avaliacao)
                    scope.launch {
                        snackbar.currentSnackbarData?.dismiss()
                        val resultado = snackbar.showSnackbar(
                            message = "Avaliação excluída",
                            actionLabel = "Desfazer",
                            duration = SnackbarDuration.Short
                        )
                        if (resultado == SnackbarResult.ActionPerformed) viewModel.desfazerExclusao()
                    }
                }
            )
        }
    }
}

@Composable
fun HistoricoConteudo(
    estado: HistoricoUiState,
    onBack: () -> Unit,
    onFiltro: (String?) -> Unit,
    onBusca: (String) -> Unit,
    onCompartilhar: (Evaluation) -> Unit,
    onExcluir: (Evaluation) -> Unit
) {
    var buscaAberta by rememberSaveable { mutableStateOf(false) }
    var expandidaId by rememberSaveable { mutableStateOf<Long?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TextButton(onClick = onBack) { Text("← Voltar") }
        }
        item {
            Cabecalho(
                buscaAberta = buscaAberta,
                onAlternarBusca = {
                    if (buscaAberta) onBusca("")
                    buscaAberta = !buscaAberta
                }
            )
        }
        item {
            AnimatedVisibility(visible = buscaAberta) {
                OutlinedTextField(
                    value = estado.busca,
                    onValueChange = onBusca,
                    placeholder = { Text("Buscar pelo produto vencedor") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        item {
            FiltrosCategoria(estado.categorias, estado.filtro, onFiltro)
        }

        when {
            estado.carregando -> item { Text("Carregando...", Modifier.padding(top = 24.dp)) }
            estado.total == 0 -> item {
                MensagemVazia("Nenhuma avaliação salva ainda. Gere um ranking e toque em Salvar para ela aparecer aqui.")
            }
            estado.itens.isEmpty() -> item { MensagemVazia("Nenhuma avaliação encontrada com esse filtro.") }
            else -> {
                items(estado.itens, key = { it.id }) { avaliacao ->
                    ItemDeslizavel(
                        avaliacao = avaliacao,
                        expandida = expandidaId == avaliacao.id,
                        onClick = { expandidaId = if (expandidaId == avaliacao.id) null else avaliacao.id },
                        onCompartilhar = { onCompartilhar(avaliacao) },
                        onExcluir = { onExcluir(avaliacao) }
                    )
                }
                item { Dica() }
            }
        }
    }
}

@Composable
private fun Cabecalho(buscaAberta: Boolean, onAlternarBusca: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                "Histórico",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Suas avaliações salvas neste aparelho",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .clickable(onClick = onAlternarBusca),
            contentAlignment = Alignment.Center
        ) {
            Text(if (buscaAberta) "✕" else "🔍", fontSize = 20.sp)
        }
    }
}

@Composable
private fun FiltrosCategoria(
    categorias: List<FiltroCategoria>,
    selecionada: String?,
    onFiltro: (String?) -> Unit
) {
    val opcoes = listOf(FiltroCategoria("", "Todas")) + categorias
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(opcoes, key = { it.id }) { opcao ->
            val id = opcao.id.ifEmpty { null }
            FilterChip(
                selected = id == selecionada,
                onClick = { onFiltro(id) },
                label = { Text(opcao.nome) },
                shape = RoundedCornerShape(50),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ItemDeslizavel(
    avaliacao: Evaluation,
    expandida: Boolean,
    onClick: () -> Unit,
    onCompartilhar: () -> Unit,
    onExcluir: () -> Unit
) {
    val estadoDeslize = rememberSwipeToDismissBoxState()

    // Quando o cartão termina de deslizar para a esquerda, exclui.
    LaunchedEffect(estadoDeslize.currentValue) {
        if (estadoDeslize.currentValue == SwipeToDismissBoxValue.EndToStart) onExcluir()
    }

    SwipeToDismissBox(
        state = estadoDeslize,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(20.dp))
                    .background(CorErro)
                    .padding(end = 24.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text("🗑  Excluir", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    ) {
        CartaoAvaliacao(avaliacao, expandida, onClick, onCompartilhar, onExcluir)
    }
}

@Composable
private fun CartaoAvaliacao(
    avaliacao: Evaluation,
    expandida: Boolean,
    onClick: () -> Unit,
    onCompartilhar: () -> Unit,
    onExcluir: () -> Unit
) {
    val ranking = avaliacao.ranking
    val vencedor = ranking.firstOrNull()
    val consistente = avaliacao.cr.isFinite() && avaliacao.cr <= 0.10

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .animateContentSize()
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text(avaliacao.category.icon.ifBlank { "📦" }, fontSize = 22.sp)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🏆", fontSize = 16.sp)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        vencedor?.product?.name ?: "-",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        formatarData(avaliacao.createdAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    "${avaliacao.category.name} · ${avaliacao.products.size} produtos",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "RC ${avaliacao.cr.formatarBR()}" + if (consistente) " ✓" else "",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (consistente) Success else CorErro
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        "CCi ${(vencedor?.closenessCoefficient ?: 0.0).formatarBR()}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }

        if (expandida) {
            Spacer(Modifier.height(14.dp))
            HorizontalDivider()
            Spacer(Modifier.height(12.dp))
            Text("Ranking salvo", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            ranking.forEach { r ->
                Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${r.rankPosition}º", fontWeight = FontWeight.Bold, modifier = Modifier.width(32.dp))
                    Text(r.product.name, modifier = Modifier.weight(1f))
                    Text(
                        "CCi ${r.closenessCoefficient.formatarBR()}",
                        color = if (r.rankPosition == 1) Winner else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (r.rankPosition == 1) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
            if (avaliacao.weights.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    "Pesos: " + avaliacao.weights.joinToString(" · ") { it.formatarBR() },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onCompartilhar) { Text("↗ Compartilhar") }
                TextButton(onClick = onExcluir) { Text("🗑 Excluir", color = CorErro) }
            }
        }
    }
}

@Composable
private fun MensagemVazia(texto: String) {
    Text(
        texto,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 32.dp)
    )
}

@Composable
private fun Dica() {
    Text(
        "ⓘ  Toque para rever · deslize para a esquerda para excluir",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 8.dp)
    )
}

private fun formatarData(millis: Long): String =
    SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("pt-BR")).format(Date(millis))
