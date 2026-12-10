
package com.example.escolhacerta.ui.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.escolhacerta.model.Category
import com.example.escolhacerta.ui.theme.*

@Composable
fun CategoriesScreen(
    categories: List<Category>,
    isLoading: Boolean,
    hasError: Boolean,
    onRetry: () -> Unit = {},
    onCategoryClick: (String) -> Unit,
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onHelpClick: () -> Unit
) {

    var search by rememberSaveable {
        mutableStateOf("")
    }

    val filteredCategories = categories.filter { category ->

        category.name.contains(
            search.trim(),
            ignoreCase = true
        ) ||
                category.description.contains(
                    search.trim(),
                    ignoreCase = true
                )
    }

    Scaffold(
        containerColor = Background,

        bottomBar = {

            NavigationBar(
                containerColor = Surface
            ) {

                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Text("⌂") },
                    label = { Text("Início") }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = onHistoryClick,
                    icon = { Text("◷") },
                    label = { Text("Histórico") }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = onSettingsClick,
                    icon = { Text("⚙") },
                    label = { Text("Ajustes") }
                )
            }
        }

    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Text(
                    text = "Olá!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )

                TextButton(onClick = onHelpClick) {
                    Text("ⓘ", color = Primary)
                }
            }

            Text(
                text = "O que você quer comparar?",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = search,
                onValueChange = {
                    search = it
                },
                placeholder = {
                    Text("Buscar categoria")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Categorias",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            when {

                isLoading -> {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        CircularProgressIndicator(
                            color = Primary
                        )

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        Text(
                            text = "Carregando categorias...",
                            color = TextPrimary
                        )
                    }
                }

                hasError -> {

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

                            Text(
                                text = "Não foi possível carregar as categorias. Verifique a internet.",
                                color = MaterialTheme.colorScheme.error
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = onRetry,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Primary
                                )
                            ) {
                                Text("Tentar de novo")
                            }
                        }
                    }
                }

                categories.isEmpty() -> {

                    Text(
                        text = "Nenhuma categoria cadastrada.",
                        color = TextPrimary,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                filteredCategories.isEmpty() -> {

                    Text(
                        text = "Nenhuma categoria encontrada.",
                        color = TextPrimary,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                else -> {

                    filteredCategories.forEach { category ->

                        CategoryCard(
                            name = category.name,

                            description =
                                "${category.products.size} produtos · " +
                                        "${category.criteria.size} critérios",

                            icon = category.icon.ifBlank {
                                "📦"
                            },

                            onClick = {
                                onCategoryClick(category.id)
                            }
                        )

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Surface.copy(alpha = 0.5f)
                )
            ) {

                Text(
                    text = "Novas categorias em breve",
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(16.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Última avaliação",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Surface
                )
            ) {

                Text(
                    text = "Nenhuma avaliação realizada.",
                    modifier = Modifier.padding(20.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
            }
        }
    }
}

@Composable
private fun CategoryCard(
    name: String,
    description: String,
    icon: String,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onClick()
            },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Surface
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        Primary,
                        RoundedCornerShape(24.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Text(icon)
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary.copy(alpha = 0.6f)
                )
            }

            Text(
                text = "›",
                color = Secondary
            )
        }
    }
}
