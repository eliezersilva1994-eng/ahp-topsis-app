package br.ufu.escolhacerta.ui.historico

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Laptop
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import br.ufu.escolhacerta.model.Evaluation
import br.ufu.escolhacerta.util.compartilharAvaliacao
import br.ufu.escolhacerta.util.formatarBR
import br.ufu.escolhacerta.util.nomeCategoria
import br.ufu.escolhacerta.viewmodel.HistoricoUiState
import br.ufu.escolhacerta.viewmodel.HistoricoViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Cores fixas do protótipo (paleta Oliva & Cobre). As demais vêm do tema.
private val Dourado = Color(0xFFC9A227)
private val VerdeConsistente = Color(0xFF4F7A3A)
private val VinhoInconsistente = Color(0xFF9E2A2B)

/** Tela 10 – Histórico. Ligue no NavHost na rota "history". */
@Composable
fun HistoricoScreen(
    viewModel: HistoricoViewModel,
    modifier: Modifier = Modifier
) {
    val estado by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Box(modifier = modifier.fillMaxSize()) {
        HistoricoConteudo(
            estado = estado,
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
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
fun HistoricoConteudo(
    estado: HistoricoUiState,
    onFiltro: (String?) -> Unit,
    onBusca: (String) -> Unit,
    onCompartilhar: (Evaluation) -> Unit,
    onExcluir: (Evaluation) -> Unit
) {
    var buscaAberta by rememberSaveable { mutableStateOf(false) }
    var expandidaId by rememberSaveable { mutableStateOf<Long?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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
            estado.total == 0 -> item { MensagemVazia("Nenhuma avaliação salva ainda. Faça uma comparação e ela aparece aqui.") }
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
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                "Suas avaliações salvas neste aparelho",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        IconButton(
            onClick = onAlternarBusca,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
        ) {
            Icon(
                if (buscaAberta) Icons.Outlined.Close else Icons.Outlined.Search,
                contentDescription = if (buscaAberta) "Fechar busca" else "Buscar no histórico"
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FiltrosCategoria(categorias: List<String>, selecionada: String?, onFiltro: (String?) -> Unit) {
    val opcoes = listOf<String?>(null) + categorias
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(opcoes) { id ->
            val ativo = id == selecionada
            FilterChip(
                selected = ativo,
                onClick = { onFiltro(id) },
                label = { Text(if (id == null) "Todas" else nomeCategoria(id)) },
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
                    .clip(RoundedCornerShape(24.dp))
                    .background(VinhoInconsistente)
                    .padding(end = 24.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(Icons.Outlined.Delete, contentDescription = "Excluir", tint = Color.White)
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
    val vencedor = avaliacao.ranking.firstOrNull { it.product.id == avaliacao.winnerId }
        ?: avaliacao.ranking.minByOrNull { it.rankPosition }
    val consistente = avaliacao.cr <= 0.10

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .animateContentSize()
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (avaliacao.categoryId == "smartphones") Icons.Outlined.Smartphone else Icons.Outlined.Laptop,
                    contentDescription = nomeCategoria(avaliacao.categoryId),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.EmojiEvents, contentDescription = "Vencedor", tint = Dourado, modifier = Modifier.size(20.dp))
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
                        formatarData(avaliacao.timestamp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    "${nomeCategoria(avaliacao.categoryId)} · ${avaliacao.productIds.size} produtos",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "RC ${avaliacao.cr.formatarBR()}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (consistente) VerdeConsistente else VinhoInconsistente
                    )
                    if (consistente) {
                        Icon(Icons.Outlined.Check, contentDescription = "Consistente", tint = VerdeConsistente, modifier = Modifier.size(16.dp))
                    }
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
            Spacer(Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(Modifier.height(12.dp))
            Text("Ranking salvo", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            avaliacao.ranking.sortedBy { it.rankPosition }.forEach { r ->
                Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${r.rankPosition}º", fontWeight = FontWeight.Bold, modifier = Modifier.width(32.dp))
                    Text(r.product.name, modifier = Modifier.weight(1f))
                    Text(
                        "CCi ${r.closenessCoefficient.formatarBR()}",
                        color = if (r.rankPosition == 1) Dourado else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (r.rankPosition == 1) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "Pesos: " + avaliacao.weights.joinToString(" · ") { it.formatarBR() },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onCompartilhar) {
                    Icon(Icons.Outlined.Share, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Compartilhar")
                }
                TextButton(onClick = onExcluir) {
                    Icon(Icons.Outlined.Delete, contentDescription = null, tint = VinhoInconsistente)
                    Spacer(Modifier.width(6.dp))
                    Text("Excluir", color = VinhoInconsistente)
                }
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
    Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Outlined.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            "Toque para rever · deslize para a esquerda para excluir",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun formatarData(millis: Long): String =
    SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("pt-BR")).format(Date(millis))
