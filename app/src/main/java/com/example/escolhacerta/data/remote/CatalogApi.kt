package com.example.escolhacerta.data.remote

import com.example.escolhacerta.model.Category
import com.example.escolhacerta.model.Criterion
import com.example.escolhacerta.model.Product
import com.google.gson.annotations.SerializedName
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
    val version: Int?,
    val updatedAt: String?,
    val categories: List<CategoryDto>?
) {
    fun toCategories(): List<Category> = categories.orEmpty().map { it.toCategory() }
}

/**
 * Categoria como vem no JSON. Todos os campos são opcionais (?) porque o Gson
 * não usa os valores padrão do Kotlin: se faltar um campo no JSON, ele viria null
 * e o app quebraria. Aqui a conversão para o modelo coloca um valor seguro.
 */
data class CategoryDto(
    val id: String?,
    val name: String?,
    val description: String?,
    val icon: String?,
    val iconUrl: String?,
    val criteria: List<Criterion>?,
    val defaultPairwiseMatrix: List<List<Double>>?,
    val products: List<ProductDto>?
) {
    fun toCategory(): Category {
        val listaCriterios = criteria.orEmpty()
        val tamanho = listaCriterios.size
        return Category(
            id = id.orEmpty(),
            name = name.orEmpty(),
            description = description.orEmpty(),
            icon = icon.orEmpty(),
            criteria = listaCriterios,
            products = products.orEmpty().map { it.toProduct(id.orEmpty()) },
            iconUrl = iconUrl.orEmpty(),
            defaultPairwiseMatrix = defaultPairwiseMatrix ?: List(tamanho) { List(tamanho) { 1.0 } }
        )
    }
}

data class ProductDto(
    val id: String?,
    val categoryId: String?,
    val name: String?,
    val model: String?,
    val manufacturer: String?,
    val profile: String?,
    val description: String?,
    val specs: String?,
    val imageUrl: String?,
    @SerializedName(value = "values", alternate = ["criteriaValues"])
    val values: Map<String, Double>?
) {
    fun toProduct(categoriaPadrao: String): Product = Product(
        id = id.orEmpty(),
        name = name.orEmpty(),
        manufacturer = manufacturer.orEmpty(),
        model = model.orEmpty(),
        profile = profile.orEmpty(),
        description = description.orEmpty(),
        imageUrl = imageUrl.orEmpty(),
        categoryId = categoryId ?: categoriaPadrao,
        criteriaValues = values.orEmpty(),
        specs = specs.orEmpty()
    )
}
