
package com.example.escolhacerta.ui.ranking

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.escolhacerta.model.DecisionResult
import com.example.escolhacerta.ui.theme.*
import com.example.escolhacerta.viewmodel.DecisionUiState
import java.util.Locale

@Composable
fun RankingScreen(
    state: DecisionUiState,
    onBack: () -> Unit,
    onCharts: () -> Unit,
    onSensitivity: () -> Unit,
    onSave: () -> Unit,
    onNewEvaluation: () -> Unit,
    onShare: (() -> Unit)? = null
) {

    val ranking = state.ranking.sortedBy { it.rank }

    val winner = ranking.firstOrNull()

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
                text = "Ranking TOPSIS",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Resultado da sua avaliação",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )

            Text(
                text = state.category?.name.orEmpty(),
                style = MaterialTheme.typography.titleSmall,
                color = Secondary
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Produto vencedor

            if (winner != null) {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(2.dp, Winner),
                    colors = CardDefaults.cardColors(
                        containerColor = Surface
                    )
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = "🏆",
                            style =
                                MaterialTheme.typography.displayMedium
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "1º lugar — Melhor escolha",
                            style =
                                MaterialTheme.typography.titleMedium,
                            color = Primary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = winner.product.name,
                            style =
                                MaterialTheme.typography.headlineSmall,
                            color = TextPrimary
                        )

                        Text(
                            text = winner.product.profile,
                            style =
                                MaterialTheme.typography.bodyMedium,
                            color = Secondary
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = formatScore(
                                winner.closenessCoefficient
                            ),
                            style =
                                MaterialTheme.typography.displaySmall,
                            color = Success
                        )

                        Text(
                            text = "Coeficiente de proximidade",
                            style =
                                MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                    }
                }

            } else {

                Text(
                    text = "Nenhum resultado disponível.",
                    color = Error
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Classificação geral

            Text(
                text = "Classificação geral",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            ranking.forEach { result ->

                RankingItem(result = result)

                Spacer(modifier = Modifier.height(12.dp))
            }

            // Explicação do coeficiente

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Surface
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "Como interpretar o resultado?",
                        style =
                            MaterialTheme.typography.titleMedium,
                        color = Primary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "O coeficiente de proximidade varia " +
                                "entre 0 e 1. Quanto mais próximo " +
                                "de 1, mais próxima a alternativa " +
                                "está da solução ideal, considerando " +
                                "os critérios e pesos escolhidos.",
                        style =
                            MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Análise detalhada

            OutlinedButton(
                onClick = onCharts,
                enabled = ranking.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                border = BorderStroke(1.dp, Primary),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Primary
                )
            ) {

                Text("Análise detalhada")
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Análise de sensibilidade

            OutlinedButton(
                onClick = onSensitivity,
                enabled = ranking.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                border = BorderStroke(1.dp, Primary),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Primary
                )
            ) {

                Text("Análise de sensibilidade")
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Salvar avaliação

            Button(
                onClick = onSave,

                enabled = ranking.isNotEmpty() &&
                        !state.evaluationSaved &&
                        !state.isLoading,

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

                    Text(
                        if (state.evaluationSaved) {
                            "Avaliação salva"
                        } else {
                            "Salvar avaliação"
                        }
                    )
                }
            }

            if (state.evaluationSaved) {

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Avaliação registrada com sucesso!",
                    color = Success,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            state.errorMessage?.let { message ->

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = message,
                    color = Error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Compartilhar resultado (WhatsApp, e-mail...)

            if (onShare != null) {

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onShare,
                    enabled = ranking.isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    border = BorderStroke(1.dp, Primary),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Primary
                    )
                ) {

                    Text("Compartilhar resultado")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Iniciar uma nova avaliação

            TextButton(
                onClick = onNewEvaluation,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {

                Text(
                    text = "Nova avaliação",
                    color = Primary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun RankingItem(
    result: DecisionResult
) {

    val isWinner = result.rank == 1

    val rankingColor =
        if (isWinner) Winner else Primary

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Surface
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = "${result.rank}º",
                    style =
                        MaterialTheme.typography.headlineSmall,
                    color = rankingColor
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = result.product.name,
                        style =
                            MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )

                    Text(
                        text = result.product.profile,
                        style =
                            MaterialTheme.typography.bodySmall,
                        color = Secondary
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = formatScore(
                        result.closenessCoefficient
                    ),
                    style =
                        MaterialTheme.typography.titleMedium,
                    color = rankingColor
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = {
                    val score =
                        result.closenessCoefficient

                    if (score.isFinite()) {
                        score.toFloat().coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                color = rankingColor,
                trackColor = Background
            )
        }
    }
}

private fun formatScore(value: Double): String {

    return String.format(
        Locale("pt", "BR"),
        "%.3f",
        value
    )
}
