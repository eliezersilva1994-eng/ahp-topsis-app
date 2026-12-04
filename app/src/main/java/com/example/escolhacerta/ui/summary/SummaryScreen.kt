
package com.example.escolhacerta.ui.summary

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

@Composable
fun SummaryScreen(
    state: DecisionUiState,
    onBack: () -> Unit,
    onGenerateRanking: () -> Unit
) {

    val canGenerateRanking =
        state.isConsistent &&
                state.selectedProducts.size >= 2 &&
                state.criteria.isNotEmpty() &&
                state.weights.size == state.criteria.size &&
                !state.isLoading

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
                text = "Resumo da avaliação",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Confira as informações antes de gerar o ranking.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Categoria selecionada

            SummaryCard(title = "Categoria") {

                Text(
                    text = state.category?.name
                        ?: "Nenhuma categoria selecionada",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Produtos selecionados

            SummaryCard(
                title = "Produtos selecionados"
            ) {

                Text(
                    text = "${state.selectedProducts.size} produtos",
                    color = Secondary,
                    style = MaterialTheme.typography.bodySmall
                )

                Spacer(modifier = Modifier.height(12.dp))

                state.selectedProducts.forEach { product ->

                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )

                    Text(
                        text = product.profile,
                        style = MaterialTheme.typography.bodySmall,
                        color = Secondary
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Pesos calculados pelo AHP

            SummaryCard(title = "Pesos dos critérios") {

                state.criteria.forEachIndexed { index, criterion ->

                    val weight =
                        state.weights.getOrElse(index) { 0.0 }

                    val percentage = String.format(
                        Locale("pt", "BR"),
                        "%.1f%%",
                        weight * 100
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.SpaceBetween,
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(
                            text = criterion.name,
                            color = TextPrimary
                        )

                        Text(
                            text = percentage,
                            color = Primary,
                            style =
                                MaterialTheme.typography.titleSmall
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LinearProgressIndicator(
                        progress = {
                            if (weight.isFinite()) {
                                weight.toFloat()
                                    .coerceIn(0f, 1f)
                            } else {
                                0f
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        color = Primary,
                        trackColor = Background
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Consistência da matriz AHP

            SummaryCard(title = "Consistência da matriz") {

                val consistencyColor =
                    if (state.isConsistent) Success else Error

                Text(
                    text = if (state.isConsistent) {
                        "Matriz consistente"
                    } else {
                        "Matriz inconsistente"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = consistencyColor
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Razão de consistência (RC): " +
                            String.format(
                                Locale("pt", "BR"),
                                "%.3f",
                                state.consistencyRatio
                            ),
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Limite aceitável: RC ≤ 0,10",
                    style = MaterialTheme.typography.bodySmall,
                    color = consistencyColor
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Valores utilizados na avaliação

            SummaryCard(title = "Valores por produto") {

                state.selectedProducts.forEach { product ->

                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = Primary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    state.criteria.forEach { criterion ->

                        val value =
                            state.productValues[product.id]
                                ?.get(criterion.id)

                        val formattedValue =
                            value?.let {
                                String.format(
                                    Locale("pt", "BR"),
                                    "%.2f",
                                    it
                                )
                            } ?: "Não informado"

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.SpaceBetween
                        ) {

                            Text(
                                text = criterion.name,
                                modifier = Modifier.weight(1f),
                                style =
                                    MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )

                            Text(
                                text = "$formattedValue ${criterion.unit}",
                                style =
                                    MaterialTheme.typography.bodyMedium,
                                color = Primary
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    HorizontalDivider(
                        color = Primary.copy(alpha = 0.15f)
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Explicação sobre o TOPSIS

            SummaryCard(title = "Próxima etapa") {

                Text(
                    text = "O método TOPSIS utilizará os pesos " +
                            "calculados pelo AHP e os valores dos " +
                            "critérios para classificar os produtos " +
                            "de acordo com sua proximidade da " +
                            "solução ideal.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
            }

            state.errorMessage?.let { message ->

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = message,
                    color = Error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Botão para gerar ranking

            Button(
                onClick = onGenerateRanking,

                enabled = canGenerateRanking,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary
                )
            ) {

                if (state.isLoading) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Surface,
                        strokeWidth = 2.dp
                    )

                } else {

                    Text("Gerar ranking TOPSIS")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SummaryCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {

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
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = Primary
            )

            Spacer(modifier = Modifier.height(12.dp))

            content()
        }
    }
}
