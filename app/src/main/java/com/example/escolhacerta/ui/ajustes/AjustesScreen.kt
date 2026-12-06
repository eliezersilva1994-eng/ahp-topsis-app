package com.example.escolhacerta.ui.ajustes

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.escolhacerta.viewmodel.AjustesUiState
import com.example.escolhacerta.viewmodel.AjustesViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import com.example.escolhacerta.ui.theme.Error as CorErro

/** Tela 13 – Ajustes (rota Routes.SETTINGS). */
@Composable
fun AjustesScreen(
    viewModel: AjustesViewModel,
    onBack: () -> Unit,
    onComoFunciona: () -> Unit
) {
    val estado by viewModel.uiState.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(estado.mensagem) {
        estado.mensagem?.let {
            snackbar.showSnackbar(it)
            viewModel.mensagemExibida()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            AjustesConteudo(
                estado = estado,
                onBack = onBack,
                onTema = viewModel::alternarTema,
                onAtualizarCatalogo = viewModel::atualizarCatalogo,
                onLimparHistorico = viewModel::limparHistorico,
                onComoFunciona = onComoFunciona
            )
        }
    }
}

@Composable
fun AjustesConteudo(
    estado: AjustesUiState,
    onBack: () -> Unit,
    onTema: (Boolean) -> Unit,
    onAtualizarCatalogo: () -> Unit,
    onLimparHistorico: () -> Unit,
    onComoFunciona: () -> Unit
) {
    var confirmarLimpeza by rememberSaveable { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Voltar") }

        Text(
            "Ajustes",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        Secao("PREFERÊNCIAS") {
            Linha("🌙", "Tema escuro", onClick = { onTema(!estado.temaEscuro) }) {
                Switch(
                    checked = estado.temaEscuro,
                    onCheckedChange = onTema,
                    colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary)
                )
            }
            Divisor()
            Linha("🌐", "Idioma") { Valor("Português") }
        }

        Secao("CÁLCULO") {
            Linha("⚖️", "Método de pesos (AHP)") { Valor("Normalização") }
            Divisor()
            Linha("✓", "Limite de consistência") { Valor("RC ≤ 0,10") }
        }

        Secao("DADOS") {
            Linha(
                "↻",
                "Atualizar catálogo",
                subtitulo = textoSincronizacao(estado.ultimaSincronizacao),
                onClick = onAtualizarCatalogo
            ) {
                if (estado.atualizando) CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
            }
            Divisor()
            Linha(
                "🗑",
                "Limpar histórico",
                cor = CorErro,
                onClick = { confirmarLimpeza = true }
            )
        }

        Secao("SOBRE") {
            Linha("❓", "Como funciona o AHP-TOPSIS", onClick = onComoFunciona) { Valor("›") }
            Divisor()
            Linha("ⓘ", "Escolha Certa v1.0", subtitulo = "Equipe PDM 2026-2 · UFU")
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
                }) { Text("Apagar tudo", color = CorErro) }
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
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp)
    ) { conteudo() }
}

@Composable
private fun Linha(
    icone: String,
    titulo: String,
    subtitulo: String? = null,
    cor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: (() -> Unit)? = null,
    acessorio: @Composable () -> Unit = {}
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(icone, fontSize = 20.sp, color = cor, textAlign = TextAlign.Center, modifier = Modifier.width(28.dp))
        Spacer(Modifier.width(14.dp))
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
private fun Valor(texto: String) {
    Text(texto, color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.bodyMedium)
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
