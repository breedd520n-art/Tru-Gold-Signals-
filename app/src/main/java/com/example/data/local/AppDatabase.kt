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
import com.example.data.DispatchLog
import com.example.data.SignalDirection
import com.example.data.SignalStatus
import com.example.data.Timeframe
import com.example.data.TradingSignal
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "custom_signals")
data class CustomSignalEntity(
    @PrimaryKey val id: String,
    val pair: String,
    val direction: String,
    val entryPrice: Double,
    val takeProfit: Double,
    val stopLoss: Double,
    val confidence: Int,
    val timeframe: String,
    val session: String,
    val title: String,
    val notes: String,
    val status: String,
    val createdAtMillis: Long,
) {
    fun toDomain(): TradingSignal = TradingSignal(
        id = id,
        pair = pair,
        direction = SignalDirection.entries.firstOrNull { it.name == direction } ?: SignalDirection.BUY,
        entryPrice = entryPrice,
        takeProfit = takeProfit,
        stopLoss = stopLoss,
        confidence = confidence,
        timeframe = Timeframe.entries.firstOrNull { it.name == timeframe } ?: Timeframe.M15,
        session = session,
        title = title,
        notes = notes,
        status = SignalStatus.entries.firstOrNull { it.name == status } ?: SignalStatus.ACTIVE,
        timestampLabel = "Custom",
        isCustom = true,
        createdAtMillis = createdAtMillis,
    )
}

fun TradingSignal.toEntity(): CustomSignalEntity = CustomSignalEntity(
    id = id,
    pair = pair,
    direction = direction.name,
    entryPrice = entryPrice,
    takeProfit = takeProfit,
    stopLoss = stopLoss,
    confidence = confidence,
    timeframe = timeframe.name,
    session = session,
    title = title,
    notes = notes,
    status = status.name,
    createdAtMillis = createdAtMillis,
)

@Entity(tableName = "dispatch_logs")
data class DispatchLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val signalPair: String,
    val direction: String,
    val entryPrice: Double,
    val channel: String,
    val status: String,
    val detail: String,
    val timestampMillis: Long,
) {
    fun toDomain(): DispatchLog = DispatchLog(
        id = id,
        signalPair = signalPair,
        direction = direction,
        entryPrice = entryPrice,
        channel = channel,
        status = status,
        detail = detail,
        timestampMillis = timestampMillis,
    )
}

@Dao
interface SignalDao {
    @Query("SELECT * FROM custom_signals ORDER BY createdAtMillis DESC")
    fun observeCustomSignals(): Flow<List<CustomSignalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomSignal(entity: CustomSignalEntity)

    @Query("DELETE FROM custom_signals WHERE id = :id")
    suspend fun deleteCustomSignal(id: String)

    @Query("SELECT * FROM dispatch_logs ORDER BY timestampMillis DESC LIMIT 50")
    fun observeDispatchLogs(): Flow<List<DispatchLogEntity>>

    @Insert
    suspend fun insertDispatchLog(entity: DispatchLogEntity)

    @Query("DELETE FROM dispatch_logs")
    suspend fun clearDispatchLogs()
}

@Database(
    entities = [CustomSignalEntity::class, DispatchLogEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun signalDao(): SignalDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tru_gold_signals.db",
                ).build().also { instance = it }
            }
    }
}
