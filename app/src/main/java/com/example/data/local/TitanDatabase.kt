package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.domain.model.SignalDirection
import com.example.domain.model.SignalOutcome
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "signal_history")
data class SignalHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val marketId: String,
    val marketName: String,
    val flags: String,
    val isOtc: Boolean,
    val direction: String,
    val durationMinutes: Int,
    val confidence: Int,
    val entryPrice: Double,
    val exitPrice: Double? = null,
    val generatedAtMs: Long,
    val expiresAtMs: Long,
    val outcome: String = SignalOutcome.PENDING.name,
    val journalNote: String = "",
    val dataSource: String = ""
) {
    fun directionEnum(): SignalDirection =
        SignalDirection.entries.firstOrNull { it.name == direction } ?: SignalDirection.WAIT

    fun outcomeEnum(): SignalOutcome =
        SignalOutcome.entries.firstOrNull { it.name == outcome } ?: SignalOutcome.PENDING
}

@Entity(tableName = "favorite_markets")
data class FavoriteMarketEntity(
    @PrimaryKey val marketId: String,
    val addedAtMs: Long = System.currentTimeMillis()
)

@Dao
interface TitanDao {
    @Query("SELECT * FROM signal_history ORDER BY generatedAtMs DESC")
    fun observeSignalHistory(): Flow<List<SignalHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSignal(entity: SignalHistoryEntity): Long

    @Query("UPDATE signal_history SET outcome = :outcome, exitPrice = :exitPrice WHERE id = :id")
    suspend fun updateSignalOutcome(id: Long, outcome: String, exitPrice: Double?)

    @Query("UPDATE signal_history SET journalNote = :note WHERE id = :id")
    suspend fun updateJournalNote(id: Long, note: String)

    @Query("DELETE FROM signal_history WHERE id = :id")
    suspend fun deleteSignal(id: Long)

    @Query("SELECT marketId FROM favorite_markets")
    fun observeFavoriteMarketIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(entity: FavoriteMarketEntity)

    @Query("DELETE FROM favorite_markets WHERE marketId = :marketId")
    suspend fun removeFavorite(marketId: String)
}

@Database(
    entities = [SignalHistoryEntity::class, FavoriteMarketEntity::class],
    version = 1,
    exportSchema = false
)
abstract class TitanDatabase : RoomDatabase() {
    abstract fun titanDao(): TitanDao

    companion object {
        @Volatile
        private var INSTANCE: TitanDatabase? = null

        fun getInstance(context: Context): TitanDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TitanDatabase::class.java,
                    "titan_ai_trading_pro.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

class LocalHistoryRepository(private val dao: TitanDao) {
    val signalHistory: Flow<List<SignalHistoryEntity>> = dao.observeSignalHistory()
    val favoriteIds: Flow<List<String>> = dao.observeFavoriteMarketIds()

    suspend fun recordSignal(entity: SignalHistoryEntity): Long = dao.insertSignal(entity)

    suspend fun verifyOutcome(id: Long, outcome: SignalOutcome, exitPrice: Double?) {
        dao.updateSignalOutcome(id, outcome.name, exitPrice)
    }

    suspend fun saveJournalNote(id: Long, note: String) {
        dao.updateJournalNote(id, note)
    }

    suspend fun deleteSignal(id: Long) {
        dao.deleteSignal(id)
    }

    suspend fun toggleFavorite(marketId: String, currentlyFavorite: Boolean) {
        if (currentlyFavorite) {
            dao.removeFavorite(marketId)
        } else {
            dao.addFavorite(FavoriteMarketEntity(marketId))
        }
    }
}
