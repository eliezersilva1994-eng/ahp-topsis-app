package com.example.escolhacerta.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.escolhacerta.ui.theme.Primary as CorPrimaria
import com.example.escolhacerta.ui.theme.Surface as CorSuperficie
import com.example.escolhacerta.ui.theme.TextPrimary as CorTexto

/**
 * Botões que aparecem no canto superior direito de todas as telas
 * (menos Splash e Início):
 *  - "?"  abre uma explicação simples dos termos daquela tela
 *  - "⌂"  volta direto para o Início (categorias)
 */
@Composable
fun BotoesGlobais(
    rota: String?,
    onInicio: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (rota == null || rota == Routes.SPLASH || rota == Routes.CATEGORIES) return

    // Análise e Sensibilidade têm barra superior própria:
    // nelas os botões entram na barra (BotoesAcoes), não por cima.
    if (rota == Routes.CHARTS || rota == Routes.SENSITIVITY) return

    Box(
        modifier = modifier
            .statusBarsPadding()
            .padding(top = 24.dp, end = 20.dp)
    ) {
        BotoesAcoes(rota = rota, onInicio = onInicio)
    }
}

/** Os botões "?" e "⌂" em linha, sem posição fixa (usados também dentro de barras superiores). */
@Composable
fun BotoesAcoes(
    rota: String,
    onInicio: () -> Unit
) {
    val ajuda = ajudaDaTela(rota)

    var mostrarAjuda by remember(rota) { mutableStateOf(false) }

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        if (ajuda != null) {
            BotaoRedondo(texto = "?", descricao = "Ajuda") {
                mostrarAjuda = true
            }
        }

        BotaoRedondo(texto = "⌂", descricao = "Início", onClick = onInicio)

        Spacer(modifier = Modifier.width(4.dp))
    }

    if (mostrarAjuda && ajuda != null) {

        AlertDialog(
            onDismissRequest = { mostrarAjuda = false },
            containerColor = CorSuperficie,
            title = {
                Text(
                    text = ajuda.titulo,
                    color = CorTexto,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    ajuda.itens.forEachIndexed { indice, (termo, explicacao) ->

                        if (indice > 0) {
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        Text(
                            text = termo,
                            color = CorPrimaria,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Text(
                            text = explicacao,
                            color = CorTexto,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { mostrarAjuda = false }) {
                    Text("Entendi", color = CorPrimaria)
                }
            }
        )
    }
}

@Composable
private fun BotaoRedondo(
    texto: String,
    descricao: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(CorSuperficie)
            .border(1.dp, CorPrimaria.copy(alpha = 0.3f), CircleShape)
            .clickable(onClickLabel = descricao, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = texto,
            color = CorPrimaria,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    }
}

/** Texto de ajuda de cada tela: título + lista de (termo, explicação). */
private data class Ajuda(
    val titulo: String,
    val itens: List<Pair<String, String>>
)

private val BENEFICIO =
    "Benefício" to "Critério em que quanto MAIOR, melhor (ex.: bateria, desempenho)."

private val CUSTO =
    "Custo" to "Critério em que quanto MENOR, melhor (ex.: preço, peso)."

private fun ajudaDaTela(rota: String): Ajuda? = when (rota) {

    Routes.PRODUCTS -> Ajuda(
        "Escolher produtos",
        listOf(
            "Seleção" to "Marque pelo menos 2 produtos para comparar e toque em \"Iniciar avaliação\".",
            "Detalhes" to "Toque na foto ou em \"Ver detalhes\" para ver a ficha do produto.",
            "Busca e filtros" to "Procure pelo nome ou fabricante, ou filtre pelo perfil do produto."
        )
    )

    Routes.PRODUCT_DETAILS -> Ajuda(
        "Ficha do produto",
        listOf(
            "Critério" to "Cada característica usada na comparação. Cada categoria tem 5.",
            BENEFICIO,
            CUSTO
        )
    )

    Routes.AHP -> Ajuda(
        "Etapa 1 · O que importa mais?",
        listOf(
            "AHP" to "Método que descobre o quanto cada critério importa para você, comparando os critérios de dois em dois.",
            "Escala de Saaty (1 a 9)" to "1 = igualmente importantes · 3 = um pouco mais · 5 = bem mais · 7 = muito mais · 9 = extremamente mais. Arraste para o lado do critério que você prefere.",
            "Peso" to "Quanto cada critério vale na decisão. A soma de todos os pesos é 100%.",
            "RC (Razão de Consistência)" to "Confere se as suas respostas não se contradizem. Até 0,10 está coerente. Acima de 0,10 o app pede para revisar antes de continuar."
        )
    )

    Routes.VALUES -> Ajuda(
        "Etapa 2 · Valores",
        listOf(
            "Valores" to "Dados de cada produto em cada critério, vindos da base de dados. Você pode corrigir um valor se quiser.",
            BENEFICIO,
            CUSTO
        )
    )

    Routes.SUMMARY -> Ajuda(
        "Etapa 3 · Resumo",
        listOf(
            "Pesos" to "O quanto cada critério vale, calculado pelo AHP na etapa 1.",
            "Matriz de decisão" to "Tabela com os valores de cada produto em cada critério.",
            "Processar" to "Gera o ranking com o método TOPSIS."
        )
    )

    Routes.RANKING -> Ajuda(
        "Ranking",
        listOf(
            "TOPSIS" to "Compara cada produto com um produto \"ideal\" (o melhor valor em todos os critérios) e um \"anti-ideal\" (o pior em todos).",
            "CCi (coeficiente de proximidade)" to "Nota de 0 a 1. Quanto mais perto de 1, mais perto do ideal. O maior CCi é o vencedor."
        )
    )

    Routes.CHARTS -> Ajuda(
        "Análise detalhada",
        listOf(
            "d⁺" to "Distância do produto até o ideal. Quanto menor, melhor.",
            "d⁻" to "Distância do produto até o anti-ideal. Quanto maior, melhor.",
            "CCi" to "d⁻ ÷ (d⁺ + d⁻). Nota de 0 a 1 que define o ranking.",
            "Matriz normalizada" to "Valores convertidos para a mesma escala, para dar para comparar reais com horas, por exemplo.",
            "Matriz ponderada" to "Valores normalizados multiplicados pelo peso de cada critério."
        )
    )

    Routes.HISTORY -> Ajuda(
        "Histórico",
        listOf(
            "Avaliações salvas" to "Ficam guardadas neste celular, mesmo depois de fechar o app.",
            "Ações" to "Toque em uma avaliação para ver o ranking. Você pode compartilhar ou excluir."
        )
    )

    Routes.SETTINGS -> Ajuda(
        "Ajustes",
        listOf(
            "Atualizar catálogo" to "Baixa de novo a lista de produtos da base de dados na internet.",
            "Limpar histórico" to "Apaga todas as avaliações salvas neste celular."
        )
    )

    // Sensibilidade já tem o próprio "?"; Como funciona já é a ajuda.
    else -> null
}
