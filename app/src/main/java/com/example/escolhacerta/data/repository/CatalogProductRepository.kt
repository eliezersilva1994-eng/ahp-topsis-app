package com.example.escolhacerta.data.repository

import android.content.Context
import android.util.Log
import com.example.escolhacerta.data.ProductRepository
import com.example.escolhacerta.data.remote.CatalogApi
import com.example.escolhacerta.data.remote.CatalogResponse
import com.example.escolhacerta.model.Category
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Lógica comum: carrega o catálogo UMA vez, guarda em memória (cache)
 * e entrega as categorias (cada uma já com seus produtos).
 * Quem herda só diz DE ONDE o catálogo vem (internet ou arquivo local).
 * Respeita o contrato do grupo: ProductRepository.getCategories().
 */
abstract class CatalogProductRepository : ProductRepository {

    private val mutex = Mutex()
    private var cache: List<Category>? = null

    /** De onde o JSON vem. */
    protected abstract suspend fun carregar(): CatalogResponse

    /** Chamado depois de cada carga com sucesso (ex.: salvar a hora da sincronização). */
    protected open suspend fun aoCarregar() {}

    private suspend fun categorias(forcar: Boolean): List<Category> = mutex.withLock {
        val atual = cache
        if (atual != null && !forcar) return@withLock atual
        val novas = carregar().toCategories()
        Log.d(TAG, "Catálogo: ${novas.size} categorias, ${novas.sumOf { it.products.size }} produtos")
        cache = novas
        aoCarregar()
        novas
    }

    override suspend fun getCategories(): List<Category> = categorias(forcar = false)

    /** Ignora o cache e busca de novo (botão "Atualizar catálogo" dos Ajustes). */
    suspend fun refresh() {
        categorias(forcar = true)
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

    override suspend fun aoCarregar() {
        onSincronizado?.invoke()
    }
}

/** Versão LOCAL: lê o mesmo formato de JSON de app/src/main/assets (útil sem internet). */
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
