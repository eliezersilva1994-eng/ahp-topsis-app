
package com.example.escolhacerta.ui.products

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.ContentScale
import coil.compose.SubcomposeAsyncImage
import com.example.escolhacerta.model.Product
import com.example.escolhacerta.ui.theme.*

@Composable
fun ProductsScreen(
    categoryName: String,
    products: List<Product>,
    onBack: () -> Unit,
    onProductClick: (String) -> Unit,
    onCompare: (List<Product>) -> Unit
) {

    // Preserva o texto da busca

    var search by rememberSaveable(categoryName) {
        mutableStateOf("")
    }

    // Preserva o filtro selecionado

    var selectedProfile by rememberSaveable(categoryName) {
        mutableStateOf("Todos")
    }

    // Preserva os produtos selecionados

    var selectedIds by rememberSaveable(categoryName) {
        mutableStateOf(arrayListOf<String>())
    }

    val selectedProducts = products.filter {
        it.id in selectedIds
    }

    val profiles = listOf("Todos") +
            products.map {
                it.profile
            }.distinct()

    val filteredProducts = products.filter { product ->

        val matchesSearch =
            product.name.contains(search.trim(), true) ||
                    product.manufacturer.contains(search.trim(), true) ||
                    product.model.contains(search.trim(), true) ||
                    product.profile.contains(search.trim(), true)

        val matchesProfile =
            selectedProfile == "Todos" ||
                    product.profile == selectedProfile

        matchesSearch && matchesProfile
    }

    Scaffold(
        containerColor = Background,

        bottomBar = {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Surface)
                    .navigationBarsPadding()
                    .padding(16.dp)
            ) {

                Text(
                    text = "${selectedProducts.size} produtos selecionados",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {

                        if (selectedProducts.size >= 2) {
                            onCompare(selectedProducts)
                        }
                    },

                    enabled = selectedProducts.size >= 2,

                    modifier = Modifier.fillMaxWidth(),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary
                    )
                ) {

                    Text("Iniciar avaliação")
                }

                if (selectedProducts.size < 2) {

                    Text(
                        text = "Selecione pelo menos 2 produtos",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary.copy(alpha = 0.6f)
                    )
                }
            }
        }

    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            TextButton(onClick = onBack) {

                Text("← Voltar")
            }

            Text(
                text = categoryName,
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Selecione os produtos para comparar",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = search,

                onValueChange = {
                    search = it
                },

                placeholder = {
                    Text("Buscar produtos")
                },

                modifier = Modifier.fillMaxWidth(),

                singleLine = true,

                shape = RoundedCornerShape(14.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyRow(
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                items(profiles) { profile ->

                    FilterChip(
                        selected = selectedProfile == profile,

                        onClick = {
                            selectedProfile = profile
                        },

                        label = {
                            Text(profile)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "${filteredProducts.size} produtos encontrados",
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (filteredProducts.isEmpty()) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),

                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = "Nenhum produto encontrado",
                        color = TextPrimary
                    )
                }

            } else {

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),

                    modifier = Modifier.weight(1f),

                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    items(
                        items = filteredProducts,
                        key = { it.id }
                    ) { product ->

                        ProductCard(
                            product = product,

                            selected = product.id in selectedIds,

                            onDetails = {
                                onProductClick(product.id)
                            },

                            onSelect = {

                                selectedIds =
                                    if (product.id in selectedIds) {

                                        ArrayList(
                                            selectedIds.filterNot {
                                                it == product.id
                                            }
                                        )

                                    } else {

                                        ArrayList(
                                            selectedIds + product.id
                                        )
                                    }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductCard(
    product: Product,
    selected: Boolean,
    onDetails: () -> Unit,
    onSelect: () -> Unit
) {

    Card(
        shape = RoundedCornerShape(16.dp),

        colors = CardDefaults.cardColors(

            containerColor = if (selected) {

                Success.copy(alpha = 0.15f)

            } else {

                Surface
            }
        )
    ) {

        Column(
            modifier = Modifier.padding(12.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement = Arrangement.End
            ) {

                Checkbox(
                    checked = selected,

                    onCheckedChange = {
                        onSelect()
                    }
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .background(
                        Background,
                        RoundedCornerShape(12.dp)
                    )
                    .clickable {
                        onDetails()
                    },

                contentAlignment = Alignment.Center
            ) {

                // Foto vinda da base remota; sem foto, mostra um ícone
                SubcomposeAsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    loading = {
                        Box(contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = Primary
                            )
                        }
                    },
                    error = {
                        Box(contentAlignment = Alignment.Center) {
                            Text(if (product.categoryId == "notebooks") "💻" else "📱")
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = product.profile,
                color = Secondary,
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                text = product.name,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )

            Text(
                text = product.manufacturer,
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary
            )

            TextButton(onClick = onDetails) {

                Text("Ver detalhes")
            }
        }
    }
}
