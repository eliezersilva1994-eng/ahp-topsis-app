package com.example.escolhacerta.util

import android.content.Context
import android.content.Intent
import com.example.escolhacerta.model.DecisionResult
import com.example.escolhacerta.model.Evaluation
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ptBR: Locale = Locale.forLanguageTag("pt-BR")

fun Double.formatarBR(casas: Int = 2): String =
    if (isFinite()) String.format(ptBR, "%.${casas}f", this) else "–"

/** Texto do ranking, pronto para WhatsApp/e-mail. */
fun textoDoRanking(
    categoria: String,
    ranking: List<DecisionResult>,
    cr: Double,
    quando: Long = System.currentTimeMillis()
): String {
    val data = SimpleDateFormat("dd/MM/yyyy 'às' HH:mm", ptBR).format(Date(quando))
    val ordenado = ranking.sortedBy { it.rankPosition }
    val linhas = ordenado.joinToString("\n") { r ->
        val trofeu = if (r.rankPosition == 1) " 🏆" else ""
        "${r.rankPosition}º ${r.product.name} (${r.product.manufacturer}) – CCi ${r.closenessCoefficient.formatarBR()}$trofeu"
    }
    val vencedor = ordenado.firstOrNull()?.product?.name ?: "-"
    return buildString {
        appendLine("Escolha Certa – resultado AHP-TOPSIS")
        appendLine("Categoria: $categoria")
        appendLine("Data: $data")
        appendLine("Consistência dos pesos: RC = ${cr.formatarBR()}")
        appendLine()
        appendLine(linhas)
        appendLine()
        append("Melhor opção: $vencedor")
    }
}

/** Abre a janela de compartilhamento do Android (WhatsApp, e-mail, etc.). */
fun compartilharTexto(context: Context, texto: String) {
    val envio = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Resultado – Escolha Certa")
        putExtra(Intent.EXTRA_TEXT, texto)
    }
    context.startActivity(Intent.createChooser(envio, "Compartilhar resultado"))
}

/** Usado no Histórico. */
fun compartilharAvaliacao(context: Context, avaliacao: Evaluation) {
    compartilharTexto(
        context,
        textoDoRanking(avaliacao.category.name, avaliacao.ranking, avaliacao.cr, avaliacao.createdAt)
    )
}

/**
 * Para a tela de Ranking (Kamylla), se ela quiser o botão:
 *   compartilharRanking(context, state.category?.name.orEmpty(), state.ranking, state.consistencyRatio)
 */
fun compartilharRanking(context: Context, categoria: String, ranking: List<DecisionResult>, cr: Double) {
    compartilharTexto(context, textoDoRanking(categoria, ranking, cr))
}
