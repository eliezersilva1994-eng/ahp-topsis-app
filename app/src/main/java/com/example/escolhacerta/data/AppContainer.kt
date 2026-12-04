
package com.example.escolhacerta.data

import android.content.Context
import com.example.escolhacerta.data.fake.FakeEvaluationRepository
import com.example.escolhacerta.data.fake.FakeProductRepository
import com.example.escolhacerta.domain.FakeAhpEngine
import com.example.escolhacerta.domain.FakeSensitivityAnalyzer
import com.example.escolhacerta.domain.FakeTopsisEngine

class AppContainer(context: Context) {

    val productRepository: ProductRepository =
        FakeProductRepository(context.applicationContext)

    val evaluationRepository: EvaluationRepository =
        FakeEvaluationRepository()

    val ahpEngine = FakeAhpEngine

    val topsisEngine = FakeTopsisEngine

    val sensitivityAnalyzer = FakeSensitivityAnalyzer
}
