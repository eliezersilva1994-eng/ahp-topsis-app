
package com.example.escolhacerta.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.example.escolhacerta.data.AppContainer
import com.example.escolhacerta.model.Category
import com.example.escolhacerta.ui.splash.SplashScreen
import com.example.escolhacerta.ui.categories.CategoriesScreen
import com.example.escolhacerta.ui.products.ProductsScreen
import com.example.escolhacerta.ui.details.ProductDetailsScreen
import com.example.escolhacerta.ui.ahp.AhpScreen
import com.example.escolhacerta.ui.values.ValuesScreen
import com.example.escolhacerta.ui.summary.SummaryScreen
import com.example.escolhacerta.ui.ranking.RankingScreen
import com.example.escolhacerta.ui.help.HelpScreen
import com.example.escolhacerta.ui.charts.ChartsScreen
import com.example.escolhacerta.ui.sensitivity.SensitivityScreen
import com.example.escolhacerta.util.compartilharRanking
import com.example.escolhacerta.ui.historico.HistoricoScreen
import com.example.escolhacerta.ui.ajustes.AjustesScreen
import com.example.escolhacerta.viewmodel.HistoricoViewModel
import com.example.escolhacerta.viewmodel.AjustesViewModel
import com.example.escolhacerta.viewmodel.DecisionViewModel
import com.example.escolhacerta.viewmodel.DecisionViewModelFactory
import kotlinx.coroutines.CancellationException

@Composable
fun AppNavigation(appContainer: AppContainer) {

    val navController = rememberNavController()

    val factory = remember(appContainer) {
        DecisionViewModelFactory(appContainer)
    }

    val decisionViewModel: DecisionViewModel = viewModel(
        factory = factory
    )

    val decisionState by
    decisionViewModel.uiState.collectAsState()

    var categories by remember {
        mutableStateOf<List<Category>>(emptyList())
    }

    var loading by remember {
        mutableStateOf(true)
    }

    var catalogError by remember {
        mutableStateOf(false)
    }

    // Muda de valor quando o usuário toca em "Tentar de novo"
    var reloadKey by remember {
        mutableIntStateOf(0)
    }

    LaunchedEffect(appContainer, reloadKey) {

        loading = true
        catalogError = false

        try {

            categories =
                appContainer.productRepository.getCategories()

        } catch (e: CancellationException) {

            throw e

        } catch (_: Exception) {

            catalogError = true

        } finally {

            loading = false
        }
    }

    // Rota da tela aberta agora (para os botões "?" e "Início")
    val backStackEntry by navController.currentBackStackEntryAsState()

    val rotaAtual = backStackEntry?.destination?.route

    // Volta direto ao Início (botão "⌂")
    val irParaInicio: () -> Unit = {
        navController.navigate(Routes.CATEGORIES) {
            popUpTo(Routes.CATEGORIES) {
                inclusive = false
            }
            launchSingleTop = true
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {

        // 1. Tela de abertura

        composable(Routes.SPLASH) {

            SplashScreen(
                onFinished = {
                    navController.navigate(Routes.CATEGORIES) {
                        popUpTo(Routes.SPLASH) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        // 2. Tela de categorias dinamicas

        composable(Routes.CATEGORIES) {

            // Ao voltar para o Início, relê o catálogo (vem do cache;
            // pega a versão nova se o usuário usou "Atualizar catálogo" nos Ajustes)
            LaunchedEffect(Unit) {
                if (!loading && !catalogError) {
                    try {
                        categories =
                            appContainer.productRepository.getCategories()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        // mantém a lista atual
                    }
                }
            }

            CategoriesScreen(

                categories = categories,

                isLoading = loading,

                hasError = catalogError,

                onRetry = {
                    reloadKey++
                },

                onCategoryClick = { categoryId ->

                    decisionViewModel.resetEvaluation()

                    navController.navigate(
                        Routes.products(categoryId)
                    )
                },

                onHistoryClick = {
                    navController.navigate(Routes.HISTORY)
                },

                onSettingsClick = {
                    navController.navigate(Routes.SETTINGS)
                },

                onHelpClick = {
                    navController.navigate(Routes.HELP)
                }
            )
        }

        // 3. Tela de produtos

        composable(
            route = Routes.PRODUCTS,
            arguments = listOf(
                navArgument("categoryId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->

            val categoryId =
                backStackEntry.arguments?.getString("categoryId")

            val category = categories.find {
                it.id == categoryId
            }

            when {

                loading -> {
                    PlaceholderScreen("Carregando produtos...")
                }

                catalogError -> {
                    PlaceholderScreen("Erro ao carregar catálogo")
                }

                category != null -> {

                    ProductsScreen(
                        categoryName = category.name,
                        products = category.products,

                        onBack = {
                            navController.popBackStack()
                        },

                        onProductClick = { productId ->
                            navController.navigate(
                                Routes.productDetails(productId)
                            )
                        },

                        onCompare = { products ->

                            if (products.size >= 2) {

                                decisionViewModel.startEvaluation(
                                    category = category,
                                    products = products
                                )

                                navController.navigate(Routes.AHP)
                            }
                        }
                    )
                }

                else -> {
                    PlaceholderScreen("Categoria não encontrada")
                }
            }
        }

        // 4. Detalhes do produto

        composable(
            route = Routes.PRODUCT_DETAILS,
            arguments = listOf(
                navArgument("productId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->

            val productId =
                backStackEntry.arguments?.getString("productId")

            val category = categories.find { category ->
                category.products.any {
                    it.id == productId
                }
            }

            val product = category?.products?.find {
                it.id == productId
            }

            when {

                loading -> {
                    PlaceholderScreen("Carregando produto...")
                }

                catalogError -> {
                    PlaceholderScreen("Erro ao carregar catálogo")
                }

                category != null && product != null -> {

                    ProductDetailsScreen(
                        product = product,
                        criteria = category.criteria,

                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }

                else -> {
                    PlaceholderScreen("Produto não encontrado")
                }
            }
        }

        // 5. Matriz AHP

        composable(Routes.AHP) {

            AhpScreen(
                state = decisionState,

                onComparisonChange = { row, column, value ->

                    decisionViewModel.updateComparison(
                        row = row,
                        column = column,
                        value = value
                    )
                },

                onBack = {
                    navController.popBackStack()
                },

                onContinue = {

                    if (decisionViewModel.uiState.value.isConsistent) {

                        navController.navigate(Routes.VALUES)
                    }
                }
            )
        }

        // 6. Valores por criterio

        composable(Routes.VALUES) {

            ValuesScreen(
                state = decisionState,

                onValueChange = { productId, criterionId, value ->

                    decisionViewModel.updateProductValue(
                        productId = productId,
                        criterionId = criterionId,
                        value = value
                    )
                },

                onBack = {
                    navController.popBackStack()
                },

                onContinue = {

                    val state = decisionViewModel.uiState.value

                    val validValues =
                        state.selectedProducts.size >= 2 &&
                                state.criteria.isNotEmpty() &&
                                state.selectedProducts.all { product ->

                                    state.criteria.all { criterion ->

                                        val value =
                                            state.productValues[product.id]
                                                ?.get(criterion.id)

                                        value != null &&
                                                value.isFinite() &&
                                                value >= 0.0
                                    }
                                }

                    if (state.isConsistent && validValues) {

                        navController.navigate(Routes.SUMMARY)
                    }
                }
            )
        }

        // 7. Resumo da avaliacao

        composable(Routes.SUMMARY) {

            SummaryScreen(
                state = decisionState,

                onBack = {
                    navController.popBackStack()
                },

                onGenerateRanking = {

                    decisionViewModel.calculateRanking()

                    val updatedState =
                        decisionViewModel.uiState.value

                    if (
                        updatedState.ranking.isNotEmpty() &&
                        updatedState.errorMessage == null
                    ) {

                        navController.navigate(Routes.RANKING)
                    }
                }
            )
        }

        // 8. Ranking TOPSIS

        composable(Routes.RANKING) {

            val context = LocalContext.current

            RankingScreen(
                state = decisionState,

                onBack = {

                    if (!decisionViewModel.uiState.value.isLoading) {
                        navController.popBackStack()
                    }
                },

                onCharts = {
                    navController.navigate(Routes.CHARTS)
                },

                onSensitivity = {
                    navController.navigate(Routes.SENSITIVITY)
                },

                onSave = {
                    decisionViewModel.saveEvaluation()
                },

                onShare = {
                    compartilharRanking(
                        context = context,
                        categoria = decisionState.category?.name.orEmpty(),
                        ranking = decisionState.ranking,
                        cr = decisionState.consistencyRatio
                    )
                },

                onNewEvaluation = {

                    if (!decisionViewModel.uiState.value.isLoading) {

                        decisionViewModel.resetEvaluation()

                        navController.navigate(Routes.CATEGORIES) {

                            popUpTo(Routes.CATEGORIES) {
                                inclusive = false
                            }

                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        // 9. Analise detalhada

        composable(Routes.CHARTS) {

            val produtos = remember(decisionState.ranking) {
                decisionState.ranking.map { it.product }
            }

            val pesos = remember(decisionState.weights) {
                decisionState.weights.toDoubleArray()
            }

            if (produtos.size < 2 || pesos.size != decisionState.criteria.size) {

                PlaceholderScreen("Gere o ranking antes de abrir a análise.")

            } else {

                ChartsScreen(
                    criteria = decisionState.criteria,
                    products = produtos,
                    weights = pesos,

                    extraActions = {
                        BotoesAcoes(rota = Routes.CHARTS, onInicio = irParaInicio)
                    },

                    onBack = {
                        navController.popBackStack()
                    },

                    onNewEvaluation = {

                        decisionViewModel.resetEvaluation()

                        navController.navigate(Routes.CATEGORIES) {

                            popUpTo(Routes.CATEGORIES) {
                                inclusive = false
                            }

                            launchSingleTop = true
                        }
                    }
                )
            }
        }

        // 10. Analise de sensibilidade

        composable(Routes.SENSITIVITY) {

            val produtos = remember(decisionState.ranking) {
                decisionState.ranking.map { it.product }
            }

            val pesos = remember(decisionState.weights) {
                decisionState.weights.toDoubleArray()
            }

            if (produtos.size < 2 || pesos.size != decisionState.criteria.size) {

                PlaceholderScreen("Gere o ranking antes de abrir a sensibilidade.")

            } else {

                SensitivityScreen(
                    criteria = decisionState.criteria,
                    products = produtos,
                    initialWeights = pesos,

                    extraActions = {
                        BotoesAcoes(rota = Routes.SENSITIVITY, onInicio = irParaInicio)
                    },

                    onBack = {
                        navController.popBackStack()
                    },

                    // "Aplicar": recalcula o ranking com os novos pesos e volta
                    onApplyWeights = { novosPesos ->

                        decisionViewModel.applyWeights(novosPesos)

                        navController.popBackStack()
                    }
                )
            }
        }

        // 11. Historico

        composable(Routes.HISTORY) {

            val historicoViewModel: HistoricoViewModel = viewModel(
                factory = HistoricoViewModel.factory(
                    appContainer.evaluationRepository
                )
            )

            HistoricoScreen(
                viewModel = historicoViewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // 12. Ajustes

        composable(Routes.SETTINGS) {

            val ajustesViewModel: AjustesViewModel = viewModel(
                factory = AjustesViewModel.factory(
                    settings = appContainer.settingsRepository,
                    atualizarCatalogo = { appContainer.atualizarCatalogo() },
                    limparHistorico = { appContainer.limparHistorico() }
                )
            )

            AjustesScreen(
                viewModel = ajustesViewModel,
                onBack = {
                    navController.popBackStack()
                },
                onComoFunciona = {
                    navController.navigate(Routes.HELP)
                }
            )
        }

        // 13. Como funciona

        composable(Routes.HELP) {

            HelpScreen(

                onBack = {
                    navController.popBackStack()
                },

                onStartEvaluation = {

                    decisionViewModel.resetEvaluation()

                    navController.navigate(Routes.CATEGORIES) {

                        popUpTo(Routes.CATEGORIES) {
                            inclusive = false
                        }

                        launchSingleTop = true
                    }
                }
            )
        }
    }

    // Botões "?" e "⌂ Início" por cima de todas as telas (menos Splash e Início)
    BotoesGlobais(
        rota = rotaAtual,
        onInicio = irParaInicio,
        modifier = Modifier.align(Alignment.TopEnd)
    )

    } // fim do Box
}

@Composable
private fun PlaceholderScreen(title: String) {

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = title)
    }
}
