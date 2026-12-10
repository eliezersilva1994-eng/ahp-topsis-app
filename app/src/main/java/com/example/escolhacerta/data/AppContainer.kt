package com.example.escolhacerta.data

import android.content.Context
import com.example.escolhacerta.data.local.AppDatabase
import com.example.escolhacerta.data.remote.RetrofitClient
import com.example.escolhacerta.data.repository.RemoteProductRepository
import com.example.escolhacerta.data.repository.RoomEvaluationRepository
import com.example.escolhacerta.data.settings.SettingsRepository
import com.example.escolhacerta.domain.AhpEngine
import com.example.escolhacerta.domain.SensitivityAnalyzer
import com.example.escolhacerta.domain.TopsisEngine

class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    // Preferências (tema escuro, data da última sincronização) — Paulo
    val settingsRepository = SettingsRepository(appContext)

    // Catálogo real, lido da base remota no GitHub — Paulo
    // (antes: FakeProductRepository(context.applicationContext))
    private val remoteProductRepository = RemoteProductRepository(
        api = RetrofitClient.catalogApi,
        onSincronizado = { settingsRepository.registrarSincronizacao() }
    )
    val productRepository: ProductRepository = remoteProductRepository

    // Histórico real, salvo no aparelho com Room — Paulo
    // (antes: FakeEvaluationRepository())
    private val roomEvaluationRepository =
        RoomEvaluationRepository(AppDatabase.get(appContext).evaluationDao())
    val evaluationRepository: EvaluationRepository = roomEvaluationRepository

    // Ações usadas pela tela de Ajustes
    suspend fun atualizarCatalogo() = remoteProductRepository.refresh()
    suspend fun limparHistorico() = roomEvaluationRepository.clear()

    // Motores reais — Luiz (integração: antes eram os Fake*)
    val ahpEngine = AhpEngine

    val topsisEngine = TopsisEngine

    val sensitivityAnalyzer = SensitivityAnalyzer
}
