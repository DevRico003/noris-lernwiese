package de.nori.lernwiese.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Entity(tableName = "attempts")
data class AttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val skillId: String,
    val activityId: String,
    val roundId: String,
    val timestamp: Long,
    val correctFirstTry: Boolean,
    val usedHint: Boolean
)

@Dao
interface AttemptDao {
    @Query("SELECT * FROM attempts ORDER BY timestamp ASC")
    suspend fun getAll(): List<AttemptEntity>

    @Insert
    suspend fun insert(attempt: AttemptEntity)

    @Query("DELETE FROM attempts")
    suspend fun clear()
}

@Database(entities = [AttemptEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun attemptDao(): AttemptDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "noris_lernwiese.db"
                ).build().also { instance = it }
            }
    }
}

class ProgressRepository(private val dao: AttemptDao) {
    private val _attempts = MutableStateFlow<List<AttemptEntity>>(emptyList())
    val attempts: StateFlow<List<AttemptEntity>> = _attempts.asStateFlow()

    suspend fun load() {
        _attempts.value = dao.getAll()
    }

    suspend fun record(attempt: AttemptEntity) {
        dao.insert(attempt)
        _attempts.value = dao.getAll()
    }

    suspend fun clear() {
        dao.clear()
        _attempts.value = emptyList()
    }
}
