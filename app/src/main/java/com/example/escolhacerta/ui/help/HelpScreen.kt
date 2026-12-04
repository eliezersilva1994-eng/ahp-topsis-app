
package com.example.escolhacerta.ui.help

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.escolhacerta.ui.theme.*

@Composable
fun HelpScreen(
    onBack: () -> Unit,
    onStartEvaluation: () -> Unit
) {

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
                text = "Como funciona?",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Aprenda a utilizar o Escolha Certa",
                style = MaterialTheme.typography.bodyMedium,
                color = Secondary
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Sobre o aplicativo

            HelpCard(
                title = "🎯 Sobre o aplicativo",
                description =
                    "O Escolha Certa é uma ferramenta de apoio " +
                            "à tomada de decisão que permite comparar " +
                            "produtos considerando diferentes critérios " +
                            "e as preferências de cada usuário.\n\n" +
                            "O aplicativo combina os métodos AHP e TOPSIS " +
                            "para organizar as alternativas e identificar " +
                            "aquela que melhor atende às suas prioridades."
            )

            // Método AHP

            HelpCard(
                title = "⚖️ Método AHP",
                description =
                    "AHP significa Analytic Hierarchy Process " +
                            "(Processo de Análise Hierárquica).\n\n" +
                            "Esse método permite determinar a importância " +
                            "de cada critério por meio de comparações " +
                            "par a par.\n\n" +
                            "Por exemplo, você pode considerar a bateria " +
                            "mais importante que o peso de um notebook.\n\n" +
                            "A partir dessas comparações, o AHP calcula " +
                            "os pesos dos critérios."
            )

            // Escala de Saaty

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
                        text = "📊 Escala de Saaty",
                        style =
                            MaterialTheme.typography.titleLarge,
                        color = Primary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "A escala representa a intensidade " +
                                "da importância entre dois critérios.",
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    ScaleItem("1", "Igual importância")

                    ScaleItem("3", "Importância moderada")

                    ScaleItem("5", "Importância forte")

                    ScaleItem("7", "Importância muito forte")

                    ScaleItem("9", "Importância extrema")

                    ScaleItem(
                        "2, 4, 6, 8",
                        "Valores intermediários"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Os valores recíprocos, como 1/3, " +
                                "1/5, 1/7 e 1/9, representam a " +
                                "preferência pelo segundo critério.",
                        style =
                            MaterialTheme.typography.bodySmall,
                        color = Secondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Razão de consistência

            HelpCard(
                title = "✓ Razão de consistência",
                description =
                    "A razão de consistência (RC) verifica se " +
                            "as comparações realizadas são coerentes.\n\n" +
                            "RC ≤ 0,10: consistência aceitável.\n\n" +
                            "RC > 0,10: é necessário revisar as " +
                            "comparações antes de continuar.\n\n" +
                            "Essa verificação ajuda a identificar " +
                            "contradições nas preferências informadas."
            )

            // Método TOPSIS

            HelpCard(
                title = "🏆 Método TOPSIS",
                description =
                    "TOPSIS significa Technique for Order " +
                            "Preference by Similarity to Ideal Solution.\n\n" +
                            "O método classifica os produtos considerando " +
                            "os valores dos critérios e os pesos " +
                            "calculados pelo AHP.\n\n" +
                            "A melhor alternativa é aquela que apresenta " +
                            "maior proximidade relativa da solução ideal, " +
                            "considerando também sua distância da " +
                            "solução menos desejável."
            )

            // Tipos de critérios

            HelpCard(
                title = "📋 Critérios de avaliação",
                description =
                    "Critérios de benefício: quanto maior o " +
                            "valor, melhor. Exemplos: desempenho, " +
                            "autonomia da bateria e qualidade.\n\n" +
                            "Critérios de custo: quanto menor o valor, " +
                            "melhor. Exemplos: preço e peso físico."
            )

            // Interpretação do ranking

            HelpCard(
                title = "📈 Interpretando o ranking",
                description =
                    "Cada produto recebe um coeficiente de " +
                            "proximidade, normalmente entre 0 e 1.\n\n" +
                            "Quanto mais próximo de 1, melhor a posição " +
                            "da alternativa em relação às preferências " +
                            "e aos critérios considerados.\n\n" +
                            "O resultado depende dos pesos e valores " +
                            "informados. Portanto, usuários diferentes " +
                            "podem obter rankings diferentes."
            )

            // Análise de sensibilidade

            HelpCard(
                title = "🔍 Análise de sensibilidade",
                description =
                    "A análise de sensibilidade permite verificar " +
                            "como alterações nos pesos dos critérios " +
                            "podem modificar a classificação dos produtos.\n\n" +
                            "Ela ajuda a entender se o resultado permanece " +
                            "estável quando as preferências mudam."
            )

            // Passo a passo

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
                        text = "Como realizar uma avaliação?",
                        style =
                            MaterialTheme.typography.titleLarge,
                        color = Primary
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    HelpStep(
                        1,
                        "Escolha uma categoria de produtos."
                    )

                    HelpStep(
                        2,
                        "Selecione pelo menos dois produtos."
                    )

                    HelpStep(
                        3,
                        "Compare a importância dos critérios."
                    )

                    HelpStep(
                        4,
                        "Verifique a consistência da matriz AHP."
                    )

                    HelpStep(
                        5,
                        "Confira ou edite os valores dos critérios."
                    )

                    HelpStep(
                        6,
                        "Revise o resumo da avaliação."
                    )

                    HelpStep(
                        7,
                        "Gere o ranking TOPSIS."
                    )

                    HelpStep(
                        8,
                        "Analise os resultados e salve a avaliação."
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Botão para iniciar avaliação

            Button(
                onClick = onStartEvaluation,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary
                )
            ) {

                Text("Começar avaliação")
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Escolha Certa — AHP e TOPSIS",
                style = MaterialTheme.typography.bodySmall,
                color = Secondary
            )

            Text(
                text = "Projeto acadêmico de Desenvolvimento Móvel",
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun HelpCard(
    title: String,
    description: String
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

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))
}

@Composable
private fun ScaleItem(
    value: String,
    description: String
) {

    Row(
        modifier = Modifier.fillMaxWidth()
    ) {

        Text(
            text = value,
            modifier = Modifier.width(90.dp),
            style = MaterialTheme.typography.titleMedium,
            color = Primary
        )

        Text(
            text = description,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary
        )
    }

    Spacer(modifier = Modifier.height(10.dp))

    HorizontalDivider(
        color = Primary.copy(alpha = 0.12f)
    )

    Spacer(modifier = Modifier.height(10.dp))
}

@Composable
private fun HelpStep(
    number: Int,
    description: String
) {

    Row(
        modifier = Modifier.fillMaxWidth()
    ) {

        Text(
            text = "$number.",
            modifier = Modifier.width(32.dp),
            style = MaterialTheme.typography.titleMedium,
            color = Primary
        )

        Text(
            text = description,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary
        )
    }

    Spacer(modifier = Modifier.height(12.dp))
}
