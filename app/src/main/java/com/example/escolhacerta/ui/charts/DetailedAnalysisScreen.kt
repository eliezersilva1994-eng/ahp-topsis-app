package com.example.escolhacerta.ui.charts

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.escolhacerta.domain.TopsisEngine
import com.example.escolhacerta.model.Criterion
import com.example.escolhacerta.model.CriterionType
import com.example.escolhacerta.model.DecisionResult
import com.example.escolhacerta.model.Product
import java.util.Locale
import kotlin.math.roundToInt

private val OlivePrimary = Color(0xFF3D4A2A)
private val CopperSecondary = Color(0xFFB5651D)
private val WinnerGold = Color(0xFFC9A227)
private val CreamBackground = Color(0xFFE7E3D4)
private val IvorySurface = Color(0xFFF7F5EC)
private val RowHighlight = Color(0xFFEBE6D5)
private val ChipSurface = Color(0xFFECE8DA)
private val OliveInk = Color(0xFF22261A)
private val PtBrLocale: Locale = Locale.forLanguageTag("pt-BR")

@Composable
fun ChartsScreen(
    criteria: List<Criterion> = defaultAnalysisCriteria(),
    products: List<Product> = defaultAnalysisProducts(),
    weights: DoubleArray = doubleArrayOf(0.41, 0.24, 0.16, 0.10, 0.09),
    onBack: () -> Unit = {},
    onNewEvaluation: () -> Unit = {},
    extraActions: @Composable () -> Unit = {}
) {
    DetailedAnalysisScreen(
        criteria = criteria,
        products = products,
        weights = weights,
        onBack = onBack,
        onNewEvaluation = onNewEvaluation,
        extraActions = extraActions
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailedAnalysisScreen(
    criteria: List<Criterion> = defaultAnalysisCriteria(),
    products: List<Product> = defaultAnalysisProducts(),
    weights: DoubleArray = doubleArrayOf(0.41, 0.24, 0.16, 0.10, 0.09),
    onBack: () -> Unit = {},
    onNewEvaluation: () -> Unit = {},
    extraActions: @Composable () -> Unit = {}
) {
    val context = LocalContext.current

    val safeCriteria = remember(criteria) { criteria.ifEmpty { defaultAnalysisCriteria() } }
    val safeProducts = remember(products) {
        if (products.size >= 2) products else defaultAnalysisProducts()
    }
    val safeWeights = remember(weights, safeCriteria.size) {
        normalizeWeightsForSize(weights, safeCriteria.size)
    }

    val detailedOutput = remember(safeProducts, safeCriteria, safeWeights) {
        TopsisEngine.computeDetailed(
            products = safeProducts,
            criteria = safeCriteria,
            weights = safeWeights
        )
    }

    val productIndexById = remember(safeProducts) {
        safeProducts.mapIndexed { index, product -> product.id to index }.toMap()
    }

    val createPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        if (uri != null) {
            val ok = writeAnalysisPdf(
                context = context,
                uri = uri,
                criteria = safeCriteria,
                weights = safeWeights,
                detailed = detailedOutput,
                productIndexById = productIndexById
            )
            val msg = if (ok) "PDF exportado com sucesso!" else "Não foi possível gerar o PDF."
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    val maxWeightIndex = remember(safeWeights) {
        safeWeights.indices.maxByOrNull { safeWeights[it] } ?: 0
    }

    Scaffold(
        containerColor = CreamBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CreamBackground,
                    titleContentColor = OliveInk
                ),
                title = {
                    Text(
                        text = "Análise detalhada",
                        color = OliveInk,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    Box(
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onBack),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "←",
                            style = MaterialTheme.typography.titleLarge,
                            color = OliveInk
                        )
                    }
                },
                actions = {
                    // Botões "?" e "⌂ Início" do app (integração)
                    extraActions()
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(IvorySurface)
                            .clickable {
                                shareAnalysisText(context, detailedOutput.results)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "↗",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OlivePrimary
                        )
                    }
                }
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CreamBackground)
                    // Não fica atrás da barra de navegação do celular
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onNewEvaluation,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(
                        text = "Nova avaliação",
                        color = OliveInk,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = {
                        createPdfLauncher.launch("analise-escolha-certa.pdf")
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OlivePrimary),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(
                        text = "Exportar PDF",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 6.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Card do Gráfico de CCi + Distâncias d+ e d-
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = IvorySurface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Coeficiente de proximidade (CCi)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OliveInk
                            )
                            Text(
                                text = "Quanto maior, mais próximo da solução ideal",
                                style = MaterialTheme.typography.bodySmall,
                                color = OliveInk.copy(alpha = 0.65f)
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        val maxBarHeight = 148.dp
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            detailedOutput.results.forEachIndexed { idx, result ->
                                val isWinner = idx == 0
                                val barFraction = result.closenessCoefficient
                                    .coerceIn(0.08, 1.0)
                                    .toFloat()
                                val barHeight = maxBarHeight * barFraction
                                val barColor = if (isWinner) WinnerGold else OlivePrimary

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = String.format(
                                            PtBrLocale,
                                            "%.2f",
                                            result.closenessCoefficient
                                        ),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = OliveInk
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .width(48.dp)
                                            .height(barHeight)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(barColor)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = shortProductName(result.product.name),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (isWinner) FontWeight.SemiBold else FontWeight.Normal,
                                        color = OliveInk.copy(alpha = 0.85f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = String.format(
                                            PtBrLocale,
                                            "d⁺ %.3f · d⁻ %.3f",
                                            result.distanceToIdeal,
                                            result.distanceToAntiIdeal
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OliveInk.copy(alpha = 0.6f),
                                        maxLines = 1,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Card da Matriz Normalizada Ponderada (V)
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = IvorySurface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Matriz normalizada ponderada (V)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OliveInk
                        )

                        // Cabeçalho das colunas (C1..Cn)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Spacer(modifier = Modifier.weight(1.35f))
                            safeCriteria.forEachIndexed { colIndex, _ ->
                                Text(
                                    text = "C${colIndex + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = CopperSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Linhas na mesma ordem do ranking
                        detailedOutput.results.forEachIndexed { rowIdx, item ->
                            val originalIndex = productIndexById[item.product.id] ?: rowIdx
                            val rowValues = detailedOutput.weightedMatrix.getOrNull(originalIndex)
                                ?: DoubleArray(safeCriteria.size)
                            val rowBg = if (rowIdx % 2 == 0) RowHighlight else Color.Transparent

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(rowBg)
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = shortProductName(item.product.name),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = OliveInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1.35f)
                                )

                                safeCriteria.indices.forEach { colIndex ->
                                    val cellValue = rowValues.getOrElse(colIndex) { 0.0 }
                                    Text(
                                        text = String.format(PtBrLocale, "%.3f", cellValue),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OliveInk,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        val legend = safeCriteria.mapIndexed { idx, c ->
                            "C${idx + 1} ${shortCriterionName(c.name)}"
                        }.joinToString(" · ")

                        Text(
                            text = legend,
                            style = MaterialTheme.typography.labelSmall,
                            color = OliveInk.copy(alpha = 0.6f),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            // 3. Card de Pesos AHP
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = IvorySurface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Pesos AHP",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OliveInk
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            safeCriteria.forEachIndexed { idx, criterion ->
                                val pct = (safeWeights.getOrElse(idx) { 0.0 } * 100.0).roundToInt()
                                val isTopWeight = idx == maxWeightIndex

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(ChipSurface)
                                        .padding(vertical = 10.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "$pct%",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isTopWeight) CopperSecondary else OlivePrimary
                                    )
                                    Text(
                                        text = shortCriterionName(criterion.name),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OliveInk.copy(alpha = 0.7f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun shortProductName(fullName: String): String {
    return fullName
        .replace("Apple ", "")
        .replace("Lenovo ", "")
        .replace("Dell ", "")
        .replace("Samsung ", "")
        .replace("Motorola ", "")
        .replace("ThinkPad X1 Carbon", "X1 Carbon")
        .replace("MacBook Pro 14", "MacBook")
        .replace("Inspiron 14", "Inspiron")
}

private fun shortCriterionName(name: String): String {
    val clean = name.substringBefore(" (").substringBefore("/")
    return when {
        clean.startsWith("Desempenho", ignoreCase = true) -> "Desemp."
        clean.startsWith("Preço", ignoreCase = true) -> "Preço"
        clean.startsWith("Autonomia", ignoreCase = true) -> "Bateria"
        clean.startsWith("Qualidade", ignoreCase = true) -> "Qualidade"
        clean.startsWith("Armazenamento", ignoreCase = true) -> "Armaz."
        else -> clean.take(9)
    }
}

private fun shareAnalysisText(context: Context, results: List<DecisionResult>) {
    val summary = buildString {
        appendLine("Escolha Certa - Análise Detalhada (AHP-TOPSIS)")
        results.forEach { item ->
            val cc = String.format(PtBrLocale, "%.2f", item.closenessCoefficient)
            val dPlus = String.format(PtBrLocale, "%.3f", item.distanceToIdeal)
            val dMinus = String.format(PtBrLocale, "%.3f", item.distanceToAntiIdeal)
            appendLine("${item.rank}º ${item.product.name} — CCi: $cc (d+: $dPlus | d-: $dMinus)")
        }
    }
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Resultado Escolha Certa (AHP-TOPSIS)")
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    context.startActivity(Intent.createChooser(sendIntent, "Compartilhar análise"))
}

private fun writeAnalysisPdf(
    context: Context,
    uri: Uri,
    criteria: List<Criterion>,
    weights: DoubleArray,
    detailed: TopsisEngine.TopsisDetailedOutput,
    productIndexById: Map<String, Int>
): Boolean {
    val pdf = PdfDocument()
    return try {
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply {
            textSize = 18f
            isFakeBoldText = true
            color = android.graphics.Color.rgb(34, 38, 26)
        }
        val sectionPaint = Paint().apply {
            textSize = 14f
            isFakeBoldText = true
            color = android.graphics.Color.rgb(61, 74, 42)
        }
        val bodyPaint = Paint().apply {
            textSize = 11f
            color = android.graphics.Color.rgb(34, 38, 26)
        }

        var y = 48f
        canvas.drawText("Escolha Certa — Análise Detalhada (AHP-TOPSIS)", 40f, y, titlePaint)

        y += 32f
        canvas.drawText("1. Ranking e Coeficientes de Proximidade (CCi)", 40f, y, sectionPaint)
        y += 20f
        detailed.results.forEach { r ->
            val line = String.format(
                PtBrLocale,
                "%dº %s — CCi: %.3f | d+: %.4f | d-: %.4f",
                r.rank,
                r.product.name,
                r.closenessCoefficient,
                r.distanceToIdeal,
                r.distanceToAntiIdeal
            )
            canvas.drawText(line, 48f, y, bodyPaint)
            y += 18f
        }

        y += 18f
        canvas.drawText("2. Pesos dos Critérios (AHP)", 40f, y, sectionPaint)
        y += 20f
        criteria.forEachIndexed { idx, c ->
            val pct = (weights.getOrElse(idx) { 0.0 } * 100.0).roundToInt()
            canvas.drawText("C${idx + 1} - ${c.name}: $pct%", 48f, y, bodyPaint)
            y += 16f
        }

        y += 18f
        canvas.drawText("3. Matriz Normalizada Ponderada (V)", 40f, y, sectionPaint)
        y += 20f
        detailed.results.forEachIndexed { rowIdx, item ->
            val origIdx = productIndexById[item.product.id] ?: rowIdx
            val row = detailed.weightedMatrix.getOrNull(origIdx) ?: DoubleArray(criteria.size)
            val cols = row.mapIndexed { j, v ->
                String.format(PtBrLocale, "C%d=%.3f", j + 1, v)
            }.joinToString("   ")
            canvas.drawText("${shortProductName(item.product.name)}:  $cols", 48f, y, bodyPaint)
            y += 18f
        }

        pdf.finishPage(page)
        context.contentResolver.openOutputStream(uri)?.use { out ->
            pdf.writeTo(out)
        } ?: return false
        true
    } catch (_: Exception) {
        false
    } finally {
        pdf.close()
    }
}

private fun normalizeWeightsForSize(weights: DoubleArray, size: Int): DoubleArray {
    if (size <= 0) return doubleArrayOf()
    if (weights.size != size || weights.any { !it.isFinite() || it < 0.0 }) {
        return DoubleArray(size) { 1.0 / size }
    }
    val sum = weights.sum()
    return if (sum > 0.0) {
        DoubleArray(size) { i -> weights[i] / sum }
    } else {
        DoubleArray(size) { 1.0 / size }
    }
}

private fun defaultAnalysisCriteria(): List<Criterion> = listOf(
    Criterion("c1", "Desempenho (CPU/RAM)", CriterionType.BENEFIT, "pts"),
    Criterion("c2", "Preço de aquisição", CriterionType.COST, "R$"),
    Criterion("c3", "Autonomia de bateria", CriterionType.BENEFIT, "h"),
    Criterion("c4", "Peso/portabilidade", CriterionType.COST, "kg"),
    Criterion("c5", "Qualidade de construção", CriterionType.BENEFIT, "nota")
)

private fun defaultAnalysisProducts(): List<Product> = listOf(
    Product(
        id = "macbook-pro-14",
        name = "MacBook Pro 14",
        manufacturer = "Apple",
        model = "M5",
        profile = "Workstation",
        imageUrl = "",
        categoryId = "notebooks",
        criteriaValues = mapOf("c1" to 18000.0, "c2" to 19999.0, "c3" to 22.0, "c4" to 1.55, "c5" to 9.5)
    ),
    Product(
        id = "thinkpad-x1",
        name = "ThinkPad X1 Carbon",
        manufacturer = "Lenovo",
        model = "Gen 13",
        profile = "Ultrabook",
        imageUrl = "",
        categoryId = "notebooks",
        criteriaValues = mapOf("c1" to 13500.0, "c2" to 12499.0, "c3" to 15.0, "c4" to 1.12, "c5" to 9.0)
    ),
    Product(
        id = "inspiron-14",
        name = "Inspiron 14",
        manufacturer = "Dell",
        model = "Plus",
        profile = "Intermediário",
        imageUrl = "",
        categoryId = "notebooks",
        criteriaValues = mapOf("c1" to 9800.0, "c2" to 4999.0, "c3" to 10.0, "c4" to 1.48, "c5" to 7.0)
    )
)