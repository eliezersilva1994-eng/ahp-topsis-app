package com.example.escolhacerta.data

import com.example.escolhacerta.data.local.EvaluationJson
import com.example.escolhacerta.data.remote.CatalogResponse
import com.example.escolhacerta.model.Category
import com.example.escolhacerta.model.CriterionType
import com.example.escolhacerta.model.DecisionResult
import com.example.escolhacerta.model.Evaluation
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.math.abs

/**
 * Testes da camada de dados que rodam no computador (sem emulador e sem internet).
 * Android Studio: botão direito no arquivo > Run 'CatalogoJsonTest'.
 */
class CatalogoJsonTest {

    private fun lerCategorias(): List<Category> {
        // O teste roda a partir da pasta "app", por isso o "../"
        val arquivo = listOf("../api/dados-categorias-ahp-topsis.json", "api/dados-categorias-ahp-topsis.json")
            .map { File(it) }
            .first { it.exists() }
        return Gson().fromJson(arquivo.readText(Charsets.UTF_8), CatalogResponse::class.java).toCategories()
    }

    @Test
    fun catalogo_tem_duas_categorias_com_cinco_criterios_e_produtos() {
        val categorias = lerCategorias()
        assertEquals(4, categorias.size)
        categorias.forEach { categoria ->
            assertEquals("criterios de ${categoria.id}", 5, categoria.criteria.size)
            assertTrue("${categoria.id} precisa de 2+ produtos", categoria.products.size >= 2)
            assertTrue("${categoria.id} sem descricao", categoria.description.isNotBlank())
        }
    }

    @Test
    fun todo_produto_tem_valor_para_os_cinco_criterios() {
        lerCategorias().forEach { categoria ->
            val ids = categoria.criteria.map { it.id }.toSet()
            categoria.products.forEach { produto ->
                assertEquals("valores de ${produto.id}", ids, produto.criteriaValues.keys)
                assertEquals(categoria.id, produto.categoryId)
                produto.criteriaValues.values.forEach { assertTrue("valor de ${produto.id} deve ser > 0", it > 0.0) }
            }
        }
    }

    @Test
    fun tipo_do_criterio_vira_enum() {
        val notebooks = lerCategorias().first { it.id == "notebooks" }
        assertEquals(CriterionType.COST, notebooks.criteria.first { it.id == "c2" }.type)
        assertEquals(CriterionType.BENEFIT, notebooks.criteria.first { it.id == "c1" }.type)
    }

    @Test
    fun matriz_padrao_e_reciproca_5x5() {
        lerCategorias().forEach { categoria ->
            val m = categoria.defaultPairwiseMatrix
            assertEquals(5, m.size)
            for (i in 0 until 5) {
                assertEquals(5, m[i].size)
                assertEquals(1.0, m[i][i], 1e-9)
                for (j in 0 until 5) {
                    assertTrue("a[$i][$j] * a[$j][$i] deve ser 1", abs(m[i][j] * m[j][i] - 1.0) < 0.01)
                }
            }
        }
    }

    @Test
    fun avaliacao_vai_e_volta_do_json_do_room() {
        val categoria = lerCategorias().first()
        val produtos = categoria.products.take(2)
        val avaliacao = Evaluation(
            id = 7,
            category = categoria,
            products = produtos,
            criteria = categoria.criteria,
            weights = listOf(0.47, 0.19, 0.09, 0.08, 0.17),
            results = listOf(
                DecisionResult(produtos[0], rank = 1, closenessCoefficient = 0.68),
                DecisionResult(produtos[1], rank = 2, closenessCoefficient = 0.40)
            ),
            createdAt = 1_764_806_400_000,
            cr = 0.04
        )
        val volta = EvaluationJson.fromJson(EvaluationJson.toJson(avaliacao))
        assertEquals(avaliacao, volta)
        assertEquals(produtos[0].id, volta.winnerId)
    }
}
