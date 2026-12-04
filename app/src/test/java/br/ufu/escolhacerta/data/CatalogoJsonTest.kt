package br.ufu.escolhacerta.data

import br.ufu.escolhacerta.data.local.Converters
import br.ufu.escolhacerta.data.remote.CatalogResponse
import br.ufu.escolhacerta.model.CriterionType
import br.ufu.escolhacerta.model.DecisionResult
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

    private fun lerCatalogo(): CatalogResponse {
        // O teste roda a partir da pasta "app", por isso o "../"
        val arquivo = listOf("../api/dados-categorias-ahp-topsis.json", "api/dados-categorias-ahp-topsis.json")
            .map { File(it) }
            .first { it.exists() }
        return Gson().fromJson(arquivo.readText(Charsets.UTF_8), CatalogResponse::class.java)
    }

    @Test
    fun catalogo_tem_duas_categorias_com_cinco_criterios() {
        val catalogo = lerCatalogo()
        assertEquals(2, catalogo.categories.size)
        catalogo.categories.forEach { categoria ->
            assertEquals("criterios de ${categoria.id}", 5, categoria.criteria.size)
            assertTrue("${categoria.id} precisa de 2+ produtos", categoria.products.orEmpty().size >= 2)
        }
    }

    @Test
    fun todo_produto_tem_valor_para_os_cinco_criterios() {
        lerCatalogo().categories.forEach { categoria ->
            val ids = categoria.criteria.map { it.id }.toSet()
            categoria.products.orEmpty().forEach { produto ->
                assertEquals("valores de ${produto.id}", ids, produto.values.keys)
                assertEquals(categoria.id, produto.categoryId)
                produto.values.values.forEach { assertTrue("valor de ${produto.id} deve ser > 0", it > 0.0) }
            }
        }
    }

    @Test
    fun tipo_do_criterio_vira_enum() {
        val notebooks = lerCatalogo().categories.first { it.id == "notebooks" }
        assertEquals(CriterionType.COST, notebooks.criteria.first { it.id == "c2" }.type)
        assertEquals(CriterionType.BENEFIT, notebooks.criteria.first { it.id == "c1" }.type)
    }

    @Test
    fun matriz_padrao_e_reciproca_5x5() {
        lerCatalogo().categories.forEach { categoria ->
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
    fun conversor_do_room_ida_e_volta_do_ranking() {
        val produto = lerCatalogo().categories.first().products.orEmpty().first()
        val ranking = listOf(DecisionResult(produto, 0.08, 0.17, 0.68, 1))
        val conversor = Converters()
        val volta = conversor.toRanking(conversor.fromRanking(ranking))
        assertEquals(ranking, volta)
        assertEquals(listOf(0.5, 0.3, 0.2), conversor.toDoubleList(conversor.fromDoubleList(listOf(0.5, 0.3, 0.2))))
        assertEquals(listOf("a", "b"), conversor.toStringList(conversor.fromStringList(listOf("a", "b"))))
    }
}
