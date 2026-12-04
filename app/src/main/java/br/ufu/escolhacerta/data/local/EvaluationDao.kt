package br.ufu.escolhacerta.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import br.ufu.escolhacerta.model.Evaluation
import kotlinx.coroutines.flow.Flow

/** Comandos SQL do histórico. O Room gera a implementação sozinho. */
@Dao
interface EvaluationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(evaluation: Evaluation): Long

    /** Flow: a tela é avisada sozinha sempre que a tabela muda. */
    @Query("SELECT * FROM evaluations ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<Evaluation>>

    @Query("SELECT * FROM evaluations WHERE id = :id")
    suspend fun getById(id: Long): Evaluation?

    @Query("DELETE FROM evaluations WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM evaluations")
    suspend fun deleteAll()
}
