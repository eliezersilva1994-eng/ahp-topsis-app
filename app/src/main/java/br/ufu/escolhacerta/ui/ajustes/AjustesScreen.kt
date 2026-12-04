package br.ufu.escolhacerta.ui.ajustes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.ufu.escolhacerta.viewmodel.AjustesUiState
import br.ufu.escolhacerta.viewmodel.AjustesViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val VinhoInconsistente = Color(0xFF9E2A2B)

/** Tela 13 – Ajustes. Ligue no NavHost na rota "settings". */
@Composable
fun AjustesScreen(
    viewModel: AjustesViewModel,
    onComoFunciona: () -> Unit,
    modifier: Modifier = Modifier
) {
    val estado by viewModel.uiState.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(estado.mensagem) {
        estado.mensagem?.let {
            snackbar.showSnackbar(it)
            viewModel.mensagemExibida()
        }
    }

    Box(modifier.fillMaxSize()) {
        AjustesConteudo(
            estado = estado,
            onTema = viewModel::alternarTema,
            onAtualizarCatalogo = viewModel::atualizarCatalogo,
            onLimparHistorico = viewModel::limparHistorico,
            onComoFunciona = onComoFunciona
        )
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
fun AjustesConteudo(
    estado: AjustesUiState,
    onTema: (Boolean) -> Unit,
    onAtualizarCatalogo: () -> Unit,
    onLimparHistorico: () -> Unit,
    onComoFunciona: () -> Unit
) {
    var confirmarLimpeza by rememberSaveable { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp)
    ) {
        Text(
            "Ajustes",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Secao("PREFERÊNCIAS") {
            Linha(Icons.Outlined.DarkMode, "Tema escuro", onClick = { onTema(!estado.temaEscuro) }) {
                Switch(
                    checked = estado.temaEscuro,
                    onCheckedChange = onTema,
                    colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary)
                )
            }
            Divisor()
            Linha(Icons.Outlined.Language, "Idioma") { ValorComSeta("Português") }
        }

        Secao("CÁLCULO") {
            Linha(Icons.Outlined.Calculate, "Método de pesos (AHP)") { ValorComSeta("Normalização") }
            Divisor()
            Linha(Icons.Outlined.Check, "Limite de consistência") {
                Text("RC ≤ 0,10", color = MaterialTheme.colorScheme.secondary)
            }
        }

        Secao("DADOS") {
            Linha(
                Icons.Outlined.Refresh,
                "Atualizar catálogo",
                subtitulo = textoSincronizacao(estado.ultimaSincronizacao),
                onClick = onAtualizarCatalogo
            ) {
                if (estado.atualizando) CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
            }
            Divisor()
            Linha(
                Icons.Outlined.Delete,
                "Limpar histórico",
                cor = VinhoInconsistente,
                onClick = { confirmarLimpeza = true }
            )
        }

        Secao("SOBRE") {
            Linha(Icons.Outlined.HelpOutline, "Como funciona o AHP-TOPSIS", onClick = onComoFunciona) {
                Icon(Icons.Outlined.ChevronRight, contentDescription = null)
            }
            Divisor()
            Linha(Icons.Outlined.Info, "Escolha Certa v1.0", subtitulo = "Equipe PDM 2026-2 · UFU")
        }
    }

    if (confirmarLimpeza) {
        AlertDialog(
            onDismissRequest = { confirmarLimpeza = false },
            title = { Text("Limpar histórico?") },
            text = { Text("Todas as avaliações salvas neste aparelho serão apagadas. Não dá para desfazer.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarLimpeza = false
                    onLimparHistorico()
                }) { Text("Apagar tudo", color = VinhoInconsistente) }
            },
            dismissButton = {
                TextButton(onClick = { confirmarLimpeza = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun Secao(titulo: String, conteudo: @Composable () -> Unit) {
    Spacer(Modifier.height(24.dp))
    Text(
        titulo,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
    )
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp)
    ) { conteudo() }
}

@Composable
private fun Linha(
    icone: ImageVector,
    titulo: String,
    subtitulo: String? = null,
    cor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: (() -> Unit)? = null,
    acessorio: @Composable () -> Unit = {}
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icone, contentDescription = null, tint = cor)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.bodyLarge, color = cor)
            if (subtitulo != null) {
                Text(subtitulo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        acessorio()
    }
}

@Composable
private fun ValorComSeta(valor: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(valor, color = MaterialTheme.colorScheme.secondary)
        Icon(Icons.Outlined.ChevronRight, contentDescription = null)
    }
}

@Composable
private fun Divisor() = HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

private fun textoSincronizacao(millis: Long?): String {
    if (millis == null) return "Ainda não sincronizado"
    val ptBR = Locale.forLanguageTag("pt-BR")
    val data = Calendar.getInstance().apply { timeInMillis = millis }
    val hoje = Calendar.getInstance()
    val mesmoDia = data.get(Calendar.YEAR) == hoje.get(Calendar.YEAR) &&
        data.get(Calendar.DAY_OF_YEAR) == hoje.get(Calendar.DAY_OF_YEAR)
    val texto = if (mesmoDia) {
        "hoje, " + SimpleDateFormat("HH:mm", ptBR).format(Date(millis))
    } else {
        SimpleDateFormat("dd/MM/yyyy, HH:mm", ptBR).format(Date(millis))
    }
    return "Última sincronização: $texto"
}
