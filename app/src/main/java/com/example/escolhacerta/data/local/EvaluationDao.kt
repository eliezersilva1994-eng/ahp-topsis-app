package com.example.escolhacerta.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** Comandos SQL do histórico. O Room gera a implementação sozinho. */
@Dao
interface EvaluationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(evaluation: EvaluationEntity): Long

    /** Flow: a tela é avisada sozinha sempre que a tabela muda. */
    @Query("SELECT * FROM evaluations ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<EvaluationEntity>>

    @Query("DELETE FROM evaluations WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM evaluations")
    suspend fun deleteAll()
}
