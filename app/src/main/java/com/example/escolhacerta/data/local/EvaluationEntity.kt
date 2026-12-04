package com.example.escolhacerta.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.escolhacerta.model.Evaluation
import com.google.gson.Gson
import com.google.gson.GsonBuilder

/**
 * Linha da tabela "evaluations" no banco do aparelho.
 *
 * O modelo Evaluation do grupo tem objetos dentro de objetos (categoria,
 * produtos, ranking). Em vez de mudar o modelo compartilhado, guardamos a
 * avaliação inteira em texto JSON na coluna "json", e algumas colunas
 * simples para ordenar e filtrar.
 */
@Entity(tableName = "evaluations")
data class EvaluationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val createdAt: Long,
    val categoryId: String,
    val json: String
) {
    fun toModel(): Evaluation = EvaluationJson.fromJson(json).copy(id = id)

    companion object {
        fun from(e: Evaluation) = EvaluationEntity(
            id = e.id,
            createdAt = e.createdAt,
            categoryId = e.categoryId,
            json = EvaluationJson.toJson(e)
        )
    }
}

/** Converte Evaluation <-> texto JSON. */
object EvaluationJson {
    // serializeSpecialFloatingPointValues: aceita NaN (o cr padrão do modelo é NaN)
    private val gson: Gson = GsonBuilder().serializeSpecialFloatingPointValues().create()

    fun toJson(e: Evaluation): String = gson.toJson(e)

    fun fromJson(json: String): Evaluation = gson.fromJson(json, Evaluation::class.java)
}
