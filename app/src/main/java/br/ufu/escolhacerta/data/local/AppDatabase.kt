package br.ufu.escolhacerta.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import br.ufu.escolhacerta.model.Evaluation

/** Banco local (SQLite via Room). Arquivo no aparelho: escolha_certa.db */
@Database(entities = [Evaluation::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun evaluationDao(): EvaluationDao

    companion object {
        @Volatile
        private var instancia: AppDatabase? = null

        /** Sempre devolve o MESMO banco (abrir dois ao mesmo tempo dá problema). */
        fun get(context: Context): AppDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "escolha_certa.db"
                ).build().also { instancia = it }
            }
    }
}
