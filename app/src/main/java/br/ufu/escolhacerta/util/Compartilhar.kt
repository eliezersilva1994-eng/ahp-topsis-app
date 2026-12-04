package br.ufu.escolhacerta.util

import android.content.Context
import android.content.Intent
import br.ufu.escolhacerta.model.DecisionResult
import br.ufu.escolhacerta.model.Evaluation
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ptBR: Locale = Locale.forLanguageTag("pt-BR")

fun Double.formatarBR(casas: Int = 2): String = String.format(ptBR, "%.${casas}f", this)

fun nomeCategoria(categoryId: String): String = when (categoryId) {
    "notebooks" -> "Notebooks"
    "smartphones" -> "Smartphones"
    else -> categoryId.replaceFirstChar { it.uppercase() }
}

/** Texto do ranking, pronto para WhatsApp/e-mail. */
fun textoDoRanking(
    categoria: String,
    ranking: List<DecisionResult>,
    cr: Double,
    quando: Long = System.currentTimeMillis()
): String {
    val data = SimpleDateFormat("dd/MM/yyyy 'às' HH:mm", ptBR).format(Date(quando))
    val linhas = ranking.sortedBy { it.rankPosition }.joinToString("\n") { r ->
        val trofeu = if (r.rankPosition == 1) " 🏆" else ""
        "${r.rankPosition}º ${r.product.name} (${r.product.manufacturer}) – CCi ${r.closenessCoefficient.formatarBR()}$trofeu"
    }
    val vencedor = ranking.minByOrNull { it.rankPosition }?.product?.name ?: "-"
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
        textoDoRanking(nomeCategoria(avaliacao.categoryId), avaliacao.ranking, avaliacao.cr, avaliacao.timestamp)
    )
}

/** Usado na tela de Ranking (Kamylla): compartilharRanking(context, "Notebooks", resultado, ahp.cr) */
fun compartilharRanking(context: Context, categoria: String, ranking: List<DecisionResult>, cr: Double) {
    compartilharTexto(context, textoDoRanking(categoria, ranking, cr))
}
