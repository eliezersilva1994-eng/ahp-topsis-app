package com.example.escolhacerta.domain

import com.example.escolhacerta.model.Criterion
import com.example.escolhacerta.model.CriterionType
import com.example.escolhacerta.model.Product
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DecisionEnginesTest {

    private val tolerance = 1e-4

    @Test
    fun `AhpEngine - matriz 5x5 uniforme gera pesos iguais a 0,20 e RC zero com IR 1,12`() {
        val uniform5x5 = Array(5) { DoubleArray(5) { 1.0 } }

        val result = AhpEngine.calculate(uniform5x5)

        assertEquals(5, result.weights.size)
        result.weights.forEach { weight ->
            assertEquals(0.20, weight, tolerance)
        }
        assertEquals(1.0, result.weights.sum(), tolerance)
        assertEquals(5.0, result.lambdaMax, tolerance)
        assertEquals(0.0, result.consistencyIndex, tolerance)
        assertEquals(0.0, result.consistencyRatio, tolerance)
        assertEquals(1.12, result.ri, tolerance)
        assertTrue(result.consistent)
    }

    @Test
    fun `AhpEngine - matriz 5x5 consistente na escala de Saaty tem RC menor ou igual a 0,10`() {
        val matrix = arrayOf(
            doubleArrayOf(1.0,   2.0,   3.0,   4.0,   5.0),
            doubleArrayOf(1/2.0, 1.0,   2.0,   3.0,   4.0),
            doubleArrayOf(1/3.0, 1/2.0, 1.0,   2.0,   3.0),
            doubleArrayOf(1/4.0, 1/3.0, 1/2.0, 1.0,   2.0),
            doubleArrayOf(1/5.0, 1/4.0, 1/3.0, 1/2.0, 1.0)
        )

        val result = AhpEngine.calculate(matrix)

        val expectedWeights = doubleArrayOf(0.4162, 0.2618, 0.1611, 0.0986, 0.0624)
        for (i in expectedWeights.indices) {
            assertEquals("Peso do critério $i incorreto", expectedWeights[i], result.weights[i], 1e-3)
        }

        assertEquals(1.0, result.weights.sum(), tolerance)
        assertEquals(1.12, result.ri, tolerance)
        assertEquals(5.0681, result.lambdaMax, 1e-3)
        assertEquals(0.0170, result.ci, 1e-3)
        assertEquals(0.0152, result.cr, 1e-3)
        assertTrue("Matriz deveria ser aprovada (RC <= 0.10)", result.consistent)
    }

    @Test
    fun `AhpEngine - matriz 5x5 contraditoria gera RC maior que 0,10 e bloqueia avanco`() {
        val inconsistentMatrix = arrayOf(
            doubleArrayOf(1.0,   9.0,   1/9.0, 5.0,   1/5.0),
            doubleArrayOf(1/9.0, 1.0,   9.0,   1/5.0, 5.0),
            doubleArrayOf(9.0,   1/9.0, 1.0,   5.0,   1/5.0),
            doubleArrayOf(1/5.0, 5.0,   1/5.0, 1.0,   9.0),
            doubleArrayOf(5.0,   1/5.0, 5.0,   1/9.0, 1.0)
        )

        val result = AhpEngine.calculate(inconsistentMatrix)

        assertTrue("RC deveria ser > 0.10, mas foi ${result.cr}", result.cr > 0.10)
        assertFalse("Propriedade consistent deveria ser false", result.consistent)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `AhpEngine - rejeita matriz nao quadrada`() {
        val invalid = arrayOf(
            doubleArrayOf(1.0, 2.0, 3.0),
            doubleArrayOf(0.5, 1.0)
        )
        AhpEngine.calculate(invalid)
    }

    @Test
    fun `TopsisEngine - confere valores exatos de normalizacao vetorial, dPlus, dMinus e CCi`() {
        val criteria = listOf(
            Criterion(id = "c2", name = "Preço de aquisição", type = CriterionType.COST, unit = "R$"),
            Criterion(id = "c1", name = "Desempenho (CPU/RAM)", type = CriterionType.BENEFIT, unit = "pontos")
        )

        val p1 = buildProduct(
            id = "p1",
            categoryId = "notebooks",
            name = "MacBook Pro 14",
            values = mapOf("c2" to 3000.0, "c1" to 80.0)
        )
        val p2 = buildProduct(
            id = "p2",
            categoryId = "notebooks",
            name = "ThinkPad X1 Carbon",
            values = mapOf("c2" to 4000.0, "c1" to 60.0)
        )

        val results = TopsisEngine.rank(
            products = listOf(p1, p2),
            criteria = criteria,
            weights = doubleArrayOf(0.5, 0.5)
        )

        assertEquals(2, results.size)

        val winner = results[0]
        assertEquals("p1", winner.product.id)
        assertEquals(1, winner.rank)
        assertEquals(1.0, winner.closenessCoefficient, tolerance)
        assertEquals(0.0, winner.distanceToIdeal, tolerance)
        assertEquals(0.141421, winner.distanceToAntiIdeal, tolerance)

        val runnerUp = results[1]
        assertEquals("p2", runnerUp.product.id)
        assertEquals(2, runnerUp.rank)
        assertEquals(0.0, runnerUp.closenessCoefficient, tolerance)
        assertEquals(0.141421, runnerUp.distanceToIdeal, tolerance)
        assertEquals(0.0, runnerUp.distanceToAntiIdeal, tolerance)
    }

    @Test
    fun `TopsisEngine - ranqueia Notebooks Corporativos com os 5 criterios do relatorio`() {
        val criteria = notebookCriteriaFromReport()
        val products = sampleNotebooks()

        val ahpMatrix = arrayOf(
            doubleArrayOf(1.0,   2.0,   3.0,   2.0,   4.0),
            doubleArrayOf(1/2.0, 1.0,   2.0,   1.0,   3.0),
            doubleArrayOf(1/3.0, 1/2.0, 1.0,   1/2.0, 2.0),
            doubleArrayOf(1/2.0, 1.0,   2.0,   1.0,   3.0),
            doubleArrayOf(1/4.0, 1/3.0, 1/2.0, 1/3.0, 1.0)
        )
        val ahp = AhpEngine.calculate(ahpMatrix)
        assertTrue(ahp.consistent)

        val ranking = TopsisEngine.rank(products, criteria, ahp.weights)

        assertEquals(4, ranking.size)
        assertEquals(listOf(1, 2, 3, 4), ranking.map { it.rank })
        for (i in 0 until ranking.lastIndex) {
            assertTrue(ranking[i].closenessCoefficient in 0.0..1.0)
            assertTrue(ranking[i].closenessCoefficient >= ranking[i + 1].closenessCoefficient)
        }
    }

    @Test
    fun `TopsisEngine - ranqueia Smartphones Premium com os 5 criterios do relatorio`() {
        val criteria = smartphoneCriteriaFromReport()
        val products = sampleSmartphones()

        val weights = doubleArrayOf(0.30, 0.25, 0.20, 0.15, 0.10)
        val ranking = TopsisEngine.rank(products, criteria, weights)

        assertEquals(4, ranking.size)
        assertEquals(1, ranking.first().rank)
        for (i in 0 until ranking.lastIndex) {
            assertTrue(ranking[i].closenessCoefficient >= ranking[i + 1].closenessCoefficient)
        }
    }

    @Test
    fun `SensitivityAnalyzer - redistribui pesos mantendo soma igual a 1 e altera vencedor`() {
        val criteria = notebookCriteriaFromReport()
        val products = sampleNotebooks()
        val baseWeights = doubleArrayOf(0.20, 0.20, 0.20, 0.20, 0.20)

        val adjustedPrice = SensitivityAnalyzer.adjustWeights(
            weights = baseWeights,
            criterionIndex = 1,
            newWeight = 0.85
        )
        assertEquals(1.0, adjustedPrice.sum(), tolerance)
        assertEquals(0.85, adjustedPrice[1], tolerance)
        for (j in adjustedPrice.indices) {
            if (j != 1) {
                assertEquals(0.0375, adjustedPrice[j], tolerance)
            }
        }

        val rankFocusPrice = SensitivityAnalyzer.simulate(
            products = products,
            criteria = criteria,
            weights = baseWeights,
            criterionIndex = 1,
            newWeight = 0.85
        )
        assertEquals("nb_economico", rankFocusPrice.first().product.id)

        val rankFocusPerformance = SensitivityAnalyzer.simulate(
            products = products,
            criteria = criteria,
            weights = baseWeights,
            criterionIndex = 0,
            newWeight = 0.85
        )
        assertEquals("nb_pro", rankFocusPerformance.first().product.id)
    }

    private fun notebookCriteriaFromReport(): List<Criterion> = listOf(
        Criterion("c1", "Desempenho (CPU/RAM)", CriterionType.BENEFIT, "pontos"),
        Criterion("c2", "Preço de aquisição", CriterionType.COST, "R$"),
        Criterion("c3", "Autonomia de bateria", CriterionType.BENEFIT, "horas"),
        Criterion("c4", "Peso/portabilidade", CriterionType.COST, "kg"),
        Criterion("c5", "Qualidade de construção", CriterionType.BENEFIT, "nota 1-10")
    )

    private fun smartphoneCriteriaFromReport(): List<Criterion> = listOf(
        Criterion("c1", "Desempenho (Geekbench)", CriterionType.BENEFIT, "pontos"),
        Criterion("c2", "Preço de venda", CriterionType.COST, "R$"),
        Criterion("c3", "Qualidade de câmeras", CriterionType.BENEFIT, "nota 1-10"),
        Criterion("c4", "Autonomia de bateria", CriterionType.BENEFIT, "mAh"),
        Criterion("c5", "Armazenamento interno", CriterionType.BENEFIT, "GB")
    )

    private fun sampleNotebooks(): List<Product> = listOf(
        buildProduct(
            id = "nb_economico",
            categoryId = "notebooks",
            name = "Dell Inspiron 14",
            values = mapOf("c1" to 6500.0, "c2" to 3800.0, "c3" to 9.0, "c4" to 1.48, "c5" to 7.0)
        ),
        buildProduct(
            id = "nb_equilibrado",
            categoryId = "notebooks",
            name = "Lenovo ThinkPad X1 Carbon",
            values = mapOf("c1" to 13500.0, "c2" to 12499.0, "c3" to 15.0, "c4" to 1.12, "c5" to 9.0)
        ),
        buildProduct(
            id = "nb_pro",
            categoryId = "notebooks",
            name = "Apple MacBook Pro 14",
            values = mapOf("c1" to 18000.0, "c2" to 19999.0, "c3" to 22.0, "c4" to 1.55, "c5" to 9.5)
        ),
        buildProduct(
            id = "nb_pesado",
            categoryId = "notebooks",
            name = "Lenovo ThinkPad T14",
            values = mapOf("c1" to 11500.0, "c2" to 8900.0, "c3" to 12.0, "c4" to 1.65, "c5" to 8.5)
        )
    )

    private fun sampleSmartphones(): List<Product> = listOf(
        buildProduct(
            id = "sp_flagship",
            categoryId = "smartphones",
            name = "Samsung Galaxy S26 Ultra",
            values = mapOf("c1" to 7800.0, "c2" to 8999.0, "c3" to 9.5, "c4" to 5000.0, "c5" to 512.0)
        ),
        buildProduct(
            id = "sp_camera",
            categoryId = "smartphones",
            name = "Apple iPhone 17 Pro",
            values = mapOf("c1" to 8100.0, "c2" to 9499.0, "c3" to 9.6, "c4" to 4600.0, "c5" to 256.0)
        ),
        buildProduct(
            id = "sp_custo_beneficio",
            categoryId = "smartphones",
            name = "Samsung Galaxy A56",
            values = mapOf("c1" to 3900.0, "c2" to 2199.0, "c3" to 8.0, "c4" to 5000.0, "c5" to 256.0)
        ),
        buildProduct(
            id = "sp_bateria",
            categoryId = "smartphones",
            name = "Motorola Moto G Power",
            values = mapOf("c1" to 2800.0, "c2" to 1699.0, "c3" to 7.2, "c4" to 6000.0, "c5" to 128.0)
        )
    )

    private fun buildProduct(
        id: String,
        categoryId: String,
        name: String,
        values: Map<String, Double>
    ): Product = Product(
        id = id,
        name = name,
        manufacturer = "Fabricante Teste",
        model = name,
        profile = "Teste",
        description = "Produto de teste unitário",
        imageUrl = "",
        categoryId = categoryId,
        criteriaValues = values
    )
}