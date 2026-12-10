package com.example.escolhacerta.ui.sensitivity

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.escolhacerta.domain.SensitivityAnalyzer
import com.example.escolhacerta.domain.TopsisEngine
import com.example.escolhacerta.model.Criterion
import com.example.escolhacerta.model.CriterionType
import com.example.escolhacerta.model.DecisionResult
import com.example.escolhacerta.model.Product
import java.util.Locale

private val OlivePrimary = Color(0xFF3D4A2A)
private val CopperSecondary = Color(0xFFB5651D)
private val WinnerGold = Color(0xFFC9A227)
private val ConsistentGreen = Color(0xFF4F7A3A)
private val InconsistentRed = Color(0xFF9E2A2B)
private val CreamBackground = Color(0xFFE7E3D4)
private val IvorySurface = Color(0xFFF7F5EC)
private val OliveInk = Color(0xFF22261A)
private val InsightBoxFill = Color(0xFFECE5D3)
private val BadgeFill = Color(0xFFEAE0CE)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SensitivityScreen(
    criteria: List<Criterion> = defaultSensitivityCriteria(),
    products: List<Product> = defaultSensitivityProducts(),
    initialWeights: DoubleArray = doubleArrayOf(0.41, 0.24, 0.16, 0.10, 0.09),
    onBack: () -> Unit = {},
    onApplyWeights: (DoubleArray) -> Unit = {},
    extraActions: @Composable () -> Unit = {}
) {
    val safeCriteria = remember(criteria) { criteria.ifEmpty { defaultSensitivityCriteria() } }
    val safeProducts = remember(products) {
        if (products.size >= 2) products else defaultSensitivityProducts()
    }
    val baseWeights = remember(initialWeights, safeCriteria.size) {
        normalizeWeightsForSize(initialWeights, safeCriteria.size)
    }

    var currentWeights by remember(baseWeights) {
        mutableStateOf(baseWeights.copyOf())
    }
    var lastChangedIndex by remember { mutableStateOf<Int?>(null) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var appliedMessage by remember { mutableStateOf<String?>(null) }

    val baseRanking = remember(safeProducts, safeCriteria, baseWeights) {
        TopsisEngine.rank(safeProducts, safeCriteria, baseWeights)
    }
    val baseRankByProductId = remember(baseRanking) {
        baseRanking.associate { it.product.id to it.rank }
    }

    val simulatedRanking = remember(safeProducts, safeCriteria, currentWeights) {
        TopsisEngine.rank(safeProducts, safeCriteria, currentWeights)
    }

    val rankingChanged = remember(baseRanking, simulatedRanking) {
        baseRanking.map { it.product.id } != simulatedRanking.map { it.product.id }
    }

    val insightText = remember(rankingChanged, lastChangedIndex, currentWeights, safeCriteria, baseRanking, simulatedRanking) {
        buildSensitivityInsight(
            rankingChanged = rankingChanged,
            changedIndex = lastChangedIndex,
            weights = currentWeights,
            criteria = safeCriteria,
            baseWinner = baseRanking.firstOrNull(),
            simulatedWinner = simulatedRanking.firstOrNull()
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = IvorySurface,
            title = {
                Text(
                    text = "Análise de sensibilidade",
                    color = OliveInk,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Mova o controle de um critério para testar cenários. O peso escolhido é aplicado e os demais são reajustados proporcionalmente para manter a soma em 100%, recalculando o TOPSIS na hora.",
                    color = OliveInk
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text(text = "Entendi", color = OlivePrimary, fontWeight = FontWeight.SemiBold)
                }
            }
        )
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
                        text = "Análise de sensibilidade",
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
                            .size(34.dp)
                            .clip(CircleShape)
                            .border(1.dp, OlivePrimary.copy(alpha = 0.25f), CircleShape)
                            .clickable { showHelpDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "?",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = OlivePrimary
                        )
                    }
                }
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CreamBackground)
                    // Não fica atrás da barra de navegação do celular
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (appliedMessage != null) {
                    Text(
                        text = appliedMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = ConsistentGreen
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            currentWeights = baseWeights.copyOf()
                            lastChangedIndex = null
                            appliedMessage = null
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(
                            text = "Restaurar pesos",
                            color = OliveInk,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Button(
                        onClick = {
                            onApplyWeights(currentWeights.copyOf())
                            appliedMessage = "Pesos aplicados à simulação."
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = OlivePrimary),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(
                            text = "Aplicar",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "E se os pesos fossem outros? Mova e compare.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OliveInk.copy(alpha = 0.75f)
                )
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = IvorySurface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Ajuste os pesos",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OliveInk
                            )
                            Text(
                                text = "peso original (AHP)",
                                style = MaterialTheme.typography.labelSmall,
                                color = OliveInk.copy(alpha = 0.6f)
                            )
                        }

                        safeCriteria.forEachIndexed { index, criterion ->
                            val weightValue = currentWeights.getOrElse(index) { 0.0 }
                            val originalWeight = baseWeights.getOrElse(index) { 0.0 }.toFloat().coerceIn(0f, 1f)
                            val pct = kotlin.math.round(weightValue * 100.0).toInt()
                            val isModified = kotlin.math.abs(weightValue - baseWeights.getOrElse(index) { 0.0 }) > 0.005

                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = criterion.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = OliveInk,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "$pct%",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isModified) CopperSecondary else OliveInk
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(34.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(14.dp)
                                            .padding(horizontal = 10.dp)
                                    ) {
                                        val xTick = size.width * originalWeight
                                        drawLine(
                                            color = Color(0xFF9A9689),
                                            start = Offset(xTick, 0f),
                                            end = Offset(xTick, size.height),
                                            strokeWidth = 3f
                                        )
                                    }

                                    Slider(
                                        value = weightValue.toFloat().coerceIn(0f, 1f),
                                        onValueChange = { rawValue ->
                                            appliedMessage = null
                                            lastChangedIndex = index
                                            currentWeights = SensitivityAnalyzer.adjustWeights(
                                                weights = currentWeights,
                                                criterionIndex = index,
                                                newWeight = rawValue.toDouble()
                                            )
                                        },
                                        valueRange = 0f..1f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = if (isModified) CopperSecondary else OlivePrimary,
                                            activeTrackColor = if (isModified) CopperSecondary else OlivePrimary,
                                            inactiveTrackColor = OlivePrimary.copy(alpha = 0.16f)
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = IvorySurface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Ranking simulado",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OliveInk
                            )
                            if (rankingChanged) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(BadgeFill)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Ranking mudou",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = CopperSecondary
                                    )
                                }
                            }
                        }

                        simulatedRanking.forEachIndexed { idx, item: DecisionResult ->
                            val previousRank = baseRankByProductId[item.product.id] ?: item.rank
                            val deltaRank = previousRank - item.rank
                            val deltaLabel = when {
                                deltaRank > 0 -> "▲ $deltaRank"
                                deltaRank < 0 -> "▼ ${kotlin.math.abs(deltaRank)}"
                                else -> "="
                            }
                            val deltaColor = when {
                                deltaRank > 0 -> ConsistentGreen
                                deltaRank < 0 -> InconsistentRed
                                else -> OliveInk.copy(alpha = 0.6f)
                            }
                            val isWinner = idx == 0
                            val barColor = if (isWinner) WinnerGold else OlivePrimary
                            val ccClamped = item.closenessCoefficient.coerceIn(0.0, 1.0).toFloat()

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = "${item.rank}º",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isWinner) WinnerGold else OliveInk.copy(alpha = 0.75f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = item.product.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isWinner) FontWeight.Bold else FontWeight.SemiBold,
                                            color = OliveInk
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = String.format(Locale("pt", "BR"), "%.2f", item.closenessCoefficient),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = OliveInk
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = deltaLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = deltaColor
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .padding(start = 24.dp)
                                        .width(140.dp)
                                        .height(4.dp)
                                        .clip(CircleShape)
                                        .background(OlivePrimary.copy(alpha = 0.12f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(ccClamped)
                                            .clip(CircleShape)
                                            .background(barColor)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(InsightBoxFill)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "i",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = CopperSecondary,
                        modifier = Modifier.padding(top = 1.dp)
                    )
                    Text(
                        text = insightText,
                        style = MaterialTheme.typography.bodySmall,
                        color = OliveInk.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

private fun buildSensitivityInsight(
    rankingChanged: Boolean,
    changedIndex: Int?,
    weights: DoubleArray,
    criteria: List<Criterion>,
    baseWinner: DecisionResult?,
    simulatedWinner: DecisionResult?
): String {
    if (!rankingChanged) {
        return "A liderança mantém-se estável neste cenário de pesos; o resultado atual é robusto a pequenas variações."
    }
    val idx = changedIndex
    val criterionName = if (idx != null && idx in criteria.indices) criteria[idx].name else "o critério ajustado"
    val pct = if (idx != null && idx in weights.indices) kotlin.math.round(weights[idx] * 100.0).toInt() else 0
    val winnerName = simulatedWinner?.product?.name ?: "novo líder"
    val prevWinnerName = baseWinner?.product?.name ?: "líder anterior"
    return "Com $criterionName em $pct%, $winnerName ultrapassa $prevWinnerName: o vencedor é sensível a esse critério."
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

private fun defaultSensitivityCriteria(): List<Criterion> = listOf(
    Criterion("c1", "Desempenho", CriterionType.BENEFIT, "pts"),
    Criterion("c2", "Preço", CriterionType.COST, "R$"),
    Criterion("c3", "Bateria", CriterionType.BENEFIT, "h"),
    Criterion("c4", "Peso", CriterionType.COST, "kg"),
    Criterion("c5", "Qualidade", CriterionType.BENEFIT, "nota")
)

private fun defaultSensitivityProducts(): List<Product> = listOf(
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