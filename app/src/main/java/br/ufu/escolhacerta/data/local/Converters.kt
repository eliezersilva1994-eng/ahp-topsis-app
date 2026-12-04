package br.ufu.escolhacerta.data.local

import androidx.room.TypeConverter
import br.ufu.escolhacerta.model.DecisionResult
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * O SQLite só guarda tipos simples (texto, número).
 * Estes conversores transformam as listas da Evaluation em texto JSON e de volta.
 */
class Converters {

    private val gson = Gson()

    @TypeConverter
    fun fromStringList(valor: List<String>): String = gson.toJson(valor)

    @TypeConverter
    fun toStringList(json: String): List<String> =
        gson.fromJson(json, object : TypeToken<List<String>>() {}.type)

    @TypeConverter
    fun fromDoubleList(valor: List<Double>): String = gson.toJson(valor)

    @TypeConverter
    fun toDoubleList(json: String): List<Double> =
        gson.fromJson(json, object : TypeToken<List<Double>>() {}.type)

    @TypeConverter
    fun fromRanking(valor: List<DecisionResult>): String = gson.toJson(valor)

    @TypeConverter
    fun toRanking(json: String): List<DecisionResult> =
        gson.fromJson(json, object : TypeToken<List<DecisionResult>>() {}.type)
}
