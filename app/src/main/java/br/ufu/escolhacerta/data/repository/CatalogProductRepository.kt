package br.ufu.escolhacerta.data.repository

import android.content.Context
import android.util.Log
import br.ufu.escolhacerta.data.ProductRepository
import br.ufu.escolhacerta.data.remote.CatalogApi
import br.ufu.escolhacerta.data.remote.CatalogResponse
import br.ufu.escolhacerta.model.Category
import br.ufu.escolhacerta.model.Product
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Lógica comum aos repositórios de produtos: carrega o catálogo UMA vez,
 * guarda em memória (cache) e responde categorias e produtos a partir dele.
 * Quem herda só diz DE ONDE o catálogo vem (internet ou arquivo local).
 */
abstract class CatalogProductRepository : ProductRepository {

    private val mutex = Mutex()
    private var cache: CatalogResponse? = null

    /** De onde o JSON vem. */
    protected abstract suspend fun carregar(): CatalogResponse

    /** Chamado depois de cada carga com sucesso (ex.: salvar a hora da sincronização). */
    protected open suspend fun aoCarregar(catalogo: CatalogResponse) {}

    private suspend fun catalogo(forcar: Boolean = false): CatalogResponse = mutex.withLock {
        val atual = cache
        if (atual != null && !forcar) return@withLock atual
        val novo = carregar()
        val totalProdutos = novo.categories.sumOf { it.products.orEmpty().size }
        Log.d(TAG, "Catálogo v${novo.version}: ${novo.categories.size} categorias, $totalProdutos produtos")
        cache = novo
        aoCarregar(novo)
        novo
    }

    override suspend fun getCategories(): List<Category> =
        catalogo().categories.map { it.toCategory() }

    override suspend fun getProducts(categoryId: String): List<Product> =
        catalogo().categories.firstOrNull { it.id == categoryId }?.products.orEmpty()

    override suspend fun getProduct(productId: String): Product? =
        catalogo().categories.flatMap { it.products.orEmpty() }.firstOrNull { it.id == productId }

    /** Ignora o cache e busca de novo (botão "Atualizar catálogo" e "Tentar de novo"). */
    override suspend fun refresh() {
        catalogo(forcar = true)
    }

    private companion object {
        const val TAG = "EscolhaCerta-Repo"
    }
}

/** Versão REAL: busca o JSON no GitHub via Retrofit. */
class RemoteProductRepository(
    private val api: CatalogApi,
    private val onSincronizado: (suspend () -> Unit)? = null
) : CatalogProductRepository() {

    override suspend fun carregar(): CatalogResponse = api.getCatalog()

    override suspend fun aoCarregar(catalogo: CatalogResponse) {
        onSincronizado?.invoke()
    }
}

/**
 * Versão LOCAL: lê o mesmo formato de JSON de app/src/main/assets.
 * Útil como "fake" enquanto o real não está ligado, e nos testes sem internet.
 */
class AssetProductRepository(
    private val context: Context,
    private val arquivo: String = "catalogo-exemplo.json"
) : CatalogProductRepository() {

    override suspend fun carregar(): CatalogResponse = withContext(Dispatchers.IO) {
        context.assets.open(arquivo).bufferedReader(Charsets.UTF_8).use { leitor ->
            Gson().fromJson(leitor, CatalogResponse::class.java)
        }
    }
}
