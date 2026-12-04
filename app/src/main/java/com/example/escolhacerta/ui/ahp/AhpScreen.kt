
package com.example.escolhacerta.ui.ahp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.escolhacerta.ui.theme.*
import com.example.escolhacerta.viewmodel.DecisionUiState
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.math.abs

@Composable
fun AhpScreen(
    state: DecisionUiState,
    onComparisonChange: (Int, Int, Double) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {

    val criteria = state.criteria

    val pairs = criteria.indices.flatMap { row ->
        (row + 1 until criteria.size).map { column ->
            row to column
        }
    }

    Scaffold(
        containerColor = Background
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {

            TextButton(onClick = onBack) {
                Text("← Voltar")
            }

            Text(
                text = "Comparação de critérios",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = state.category?.name.orEmpty(),
                color = Secondary,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Compare a importância dos critérios " +
                        "de acordo com suas preferências.",
                color = TextPrimary,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${pairs.size} comparações",
                color = Primary,
                style = MaterialTheme.typography.titleSmall
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Comparações par a par

            pairs.forEachIndexed { index, pair ->

                val row = pair.first
                val column = pair.second

                val currentValue =
                    state.pairwiseMatrix
                        .getOrNull(row)
                        ?.getOrNull(column) ?: 1.0

                val sliderValue = when {

                    currentValue > 1.0 ->
                        -(currentValue - 1.0).toFloat()

                    currentValue < 1.0 ->
                        ((1.0 / currentValue) - 1.0).toFloat()

                    else -> 0f
                }.coerceIn(-8f, 8f)

                ComparisonCard(
                    number = index + 1,
                    firstCriterion = criteria[row].name,
                    secondCriterion = criteria[column].name,
                    sliderValue = sliderValue,
                    onValueChange = { position ->

                        val level = position.roundToInt()

                        val comparison = when {

                            level < 0 ->
                                (abs(level) + 1).toDouble()

                            level > 0 ->
                                1.0 / (level + 1)

                            else -> 1.0
                        }

                        onComparisonChange(
                            row,
                            column,
                            comparison
                        )
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Pesos calculados pelo AHP

            Text(
                text = "Pesos dos critérios",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Surface
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    criteria.forEachIndexed { index, criterion ->

                        val weight =
                            state.weights.getOrNull(index) ?: 0.0

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Text(
                                text = criterion.name,
                                modifier = Modifier.weight(1f),
                                color = TextPrimary
                            )

                            Text(
                                text = String.format(
                                    Locale.forLanguageTag("pt-BR"),
                                    "%.1f%%",
                                    weight * 100
                                ),
                                color = Primary
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        LinearProgressIndicator(
                            progress = {
                                weight.toFloat().coerceIn(0f, 1f)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            color = Primary,
                            trackColor = Background
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Indicador de consistência

            val consistencyColor = if (state.isConsistent) {
                Success
            } else {
                Error
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor =
                        consistencyColor.copy(alpha = 0.12f)
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "Razão de consistência (RC)",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (state.ahpResult != null) {
                            String.format(
                                Locale.forLanguageTag("pt-BR"),
                                "%.3f",
                                state.consistencyRatio
                            )
                        } else {
                            "—"
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        color = consistencyColor
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (state.isConsistent) {
                            "Comparações consistentes"
                        } else {
                            "Revise suas comparações para obter RC ≤ 0,10."
                        },
                        color = consistencyColor
                    )

                    Text(
                        text = "Limite aceitável: 0,10",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                }
            }

            state.errorMessage?.let { message ->

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = message,
                    color = Error
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onContinue,
                enabled = state.isConsistent &&
                        criteria.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary
                )
            ) {

                Text("Continuar")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ComparisonCard(
    number: Int,
    firstCriterion: String,
    secondCriterion: String,
    sliderValue: Float,
    onValueChange: (Float) -> Unit
) {

    val level = sliderValue.roundToInt()

    val intensity = abs(level) + 1

    val description = when {

        level < 0 ->
            "$firstCriterion é mais importante"

        level > 0 ->
            "$secondCriterion é mais importante"

        else ->
            "Igualmente importantes"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Surface
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = "Comparação $number",
                style = MaterialTheme.typography.bodySmall,
                color = Secondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = firstCriterion,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )

                Text(
                    text = "×",
                    color = Secondary,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Text(
                    text = secondCriterion,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = intensity.toString(),
                modifier = Modifier.align(
                    Alignment.CenterHorizontally
                ),
                style = MaterialTheme.typography.headlineMedium,
                color = Primary
            )

            Slider(
                value = sliderValue,
                onValueChange = onValueChange,
                valueRange = -8f..8f,
                steps = 15,
                colors = SliderDefaults.colors(
                    thumbColor = Primary,
                    activeTrackColor = Primary
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                Text("9", color = TextPrimary)

                Text("1", color = TextPrimary)

                Text("9", color = TextPrimary)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = description,
                modifier = Modifier.align(
                    Alignment.CenterHorizontally
                ),
                style = MaterialTheme.typography.bodySmall,
                color = Primary
            )
        }
    }
}
