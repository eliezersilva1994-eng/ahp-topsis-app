
package com.example.escolhacerta.ui.values

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.escolhacerta.model.CriterionType
import com.example.escolhacerta.ui.theme.*
import com.example.escolhacerta.viewmodel.DecisionUiState

@Composable
fun ValuesScreen(
    state: DecisionUiState,
    onValueChange: (String, String, Double) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {

    val inputValues = remember(
        state.category?.id,
        state.selectedProducts.map { it.id }
    ) {

        mutableStateMapOf<Pair<String, String>, String>().apply {

            state.selectedProducts.forEach { product ->

                state.criteria.forEach { criterion ->

                    val value =
                        state.productValues[product.id]
                            ?.get(criterion.id)

                    this[product.id to criterion.id] =
                        value?.toString()
                            ?.replace(".", ",")
                            .orEmpty()
                }
            }
        }
    }

    val allValuesValid =
        state.selectedProducts.size >= 2 &&
                state.criteria.isNotEmpty() &&
                state.selectedProducts.all { product ->

                    state.criteria.all { criterion ->

                        val value =
                            inputValues[product.id to criterion.id]
                                ?.replace(",", ".")
                                ?.toDoubleOrNull()

                        value != null &&
                                value.isFinite() &&
                                value >= 0.0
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
                text = "Valores por critério",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = state.category?.name.orEmpty(),
                style = MaterialTheme.typography.titleMedium,
                color = Secondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Confira ou edite os valores dos " +
                        "produtos selecionados antes de continuar.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "${state.selectedProducts.size} produtos · " +
                        "${state.criteria.size} critérios",
                style = MaterialTheme.typography.titleSmall,
                color = Primary
            )

            Spacer(modifier = Modifier.height(20.dp))

            state.selectedProducts.forEach { product ->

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
                            text = product.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = Primary
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = product.profile,
                            style = MaterialTheme.typography.bodySmall,
                            color = Secondary
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        state.criteria.forEach { criterion ->

                            val key =
                                product.id to criterion.id

                            val currentText =
                                inputValues[key].orEmpty()

                            val numericValue =
                                currentText
                                    .replace(",", ".")
                                    .toDoubleOrNull()

                            val invalid =
                                numericValue == null ||
                                        !numericValue.isFinite() ||
                                        numericValue < 0.0

                            OutlinedTextField(

                                value = currentText,

                                onValueChange = { newText ->

                                    inputValues[key] = newText

                                    val value =
                                        newText
                                            .replace(",", ".")
                                            .toDoubleOrNull()

                                    if (
                                        value != null &&
                                        value.isFinite() &&
                                        value >= 0.0
                                    ) {

                                        onValueChange(
                                            product.id,
                                            criterion.id,
                                            value
                                        )
                                    }
                                },

                                label = {
                                    Text(criterion.name)
                                },

                                suffix = {
                                    Text(criterion.unit)
                                },

                                supportingText = {

                                    Text(
                                        text = when {

                                            invalid ->
                                                "Informe um valor válido."

                                            criterion.type ==
                                                    CriterionType.BENEFIT ->
                                                "Benefício · Maior é melhor"

                                            else ->
                                                "Custo · Menor é melhor"
                                        },

                                        color = when {

                                            invalid -> Error

                                            criterion.type ==
                                                    CriterionType.BENEFIT ->
                                                Success

                                            else -> Secondary
                                        }
                                    )
                                },

                                keyboardOptions = KeyboardOptions(
                                    keyboardType =
                                        KeyboardType.Decimal
                                ),

                                singleLine = true,

                                isError = invalid,

                                modifier = Modifier.fillMaxWidth(),

                                shape = RoundedCornerShape(12.dp),

                                colors =
                                    OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Primary,
                                        focusedLabelColor = Primary,
                                        cursorColor = Primary
                                    )
                            )

                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Informação sobre os valores editados

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Primary.copy(alpha = 0.08f)
                )
            ) {

                Text(
                    text = "As alterações serão utilizadas " +
                            "somente nesta avaliação e não " +
                            "modificarão o catálogo original.",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = Primary
                )
            }

            if (!allValuesValid) {

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Preencha corretamente todos os valores " +
                            "para continuar.",
                    color = Error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(

                onClick = onContinue,

                enabled = allValuesValid &&
                        state.isConsistent,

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
