package br.ufu.escolhacerta.data.remote

import br.ufu.escolhacerta.model.Category
import br.ufu.escolhacerta.model.Criterion
import br.ufu.escolhacerta.model.Product
import retrofit2.http.GET

/**
 * Endpoint da base remota: um arquivo JSON público no repositório do GitHub.
 * A URL base fica em [RetrofitClient.BASE_URL].
 */
interface CatalogApi {
    @GET("dados-categorias-ahp-topsis.json")
    suspend fun getCatalog(): CatalogResponse
}

/** Formato do JSON inteiro (raiz do arquivo). */
data class CatalogResponse(
    val version: Int,
    val updatedAt: String?,
    val categories: List<CategoryDto>
)

/**
 * Categoria como vem no JSON: igual ao modelo [Category] + a lista de produtos.
 * O modelo [Category] do relatório não tem "products", por isso existe este DTO.
 */
data class CategoryDto(
    val id: String,
    val name: String,
    val iconUrl: String,
    val criteria: List<Criterion>,
    val defaultPairwiseMatrix: List<List<Double>>,
    val products: List<Product>?
) {
    fun toCategory(): Category = Category(
        id = id,
        name = name,
        iconUrl = iconUrl,
        criteria = criteria,
        defaultPairwiseMatrix = defaultPairwiseMatrix
    )
}
