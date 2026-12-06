
package com.example.escolhacerta.ui.details

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.ContentScale
import coil.compose.SubcomposeAsyncImage
import com.example.escolhacerta.model.Product
import com.example.escolhacerta.model.Criterion
import com.example.escolhacerta.model.CriterionType
import com.example.escolhacerta.ui.theme.*

@Composable
fun ProductDetailsScreen(
    product: Product,
    criteria: List<Criterion>,
    onBack: () -> Unit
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
                text = "Detalhes do produto",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(
                        Surface,
                        RoundedCornerShape(20.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {

                // Foto vinda da base remota; sem foto, mostra um ícone
                SubcomposeAsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    loading = {
                        Box(contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Primary)
                        }
                    },
                    error = {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (product.categoryId == "notebooks") {
                                    "💻"
                                } else {
                                    "📱"
                                },
                                style = MaterialTheme.typography.headlineLarge
                            )
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = product.profile,
                color = Secondary,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = product.name,
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )

            Text(
                text = "${product.manufacturer} · ${product.model}",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Sobre o produto",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = product.description,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Critérios de avaliação",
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

                        val value =
                            product.criteriaValues[criterion.id]

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {

                                Text(
                                    text = criterion.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )

                                Text(
                                    text = if (
                                        criterion.type == CriterionType.BENEFIT
                                    ) {
                                        "Benefício · Maior é melhor"
                                    } else {
                                        "Custo · Menor é melhor"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (
                                        criterion.type == CriterionType.BENEFIT
                                    ) {
                                        Success
                                    } else {
                                        Secondary
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = if (value != null) {
                                    "$value ${criterion.unit}"
                                } else {
                                    "—"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = Primary
                            )
                        }

                        if (index < criteria.lastIndex) {
                            HorizontalDivider(
                                color = Background
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Voltar aos produtos")
            }
        }
    }
}


