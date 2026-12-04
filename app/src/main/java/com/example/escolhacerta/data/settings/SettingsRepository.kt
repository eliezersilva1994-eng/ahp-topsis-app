package com.example.escolhacerta.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

/** Um único arquivo de preferências para o app inteiro: "ajustes". */
private val Context.ajustesDataStore: DataStore<Preferences> by preferencesDataStore(name = "ajustes")

/** Preferências do usuário (DataStore): continuam salvas depois de fechar o app. */
class SettingsRepository(context: Context) {

    private val dataStore = context.applicationContext.ajustesDataStore

    private object Chaves {
        val TEMA_ESCURO = booleanPreferencesKey("tema_escuro")
        val ULTIMA_SINCRONIZACAO = longPreferencesKey("ultima_sincronizacao")
    }

    private val preferencias: Flow<Preferences> = dataStore.data.catch { erro ->
        if (erro is IOException) emit(emptyPreferences()) else throw erro
    }

    val temaEscuro: Flow<Boolean> = preferencias.map { it[Chaves.TEMA_ESCURO] ?: false }

    /** Hora (em milissegundos) da última vez que o catálogo veio da internet; null = nunca. */
    val ultimaSincronizacao: Flow<Long?> = preferencias.map { it[Chaves.ULTIMA_SINCRONIZACAO] }

    suspend fun setTemaEscuro(ativo: Boolean) {
        dataStore.edit { it[Chaves.TEMA_ESCURO] = ativo }
    }

    suspend fun registrarSincronizacao(quando: Long = System.currentTimeMillis()) {
        dataStore.edit { it[Chaves.ULTIMA_SINCRONIZACAO] = quando }
    }
}
