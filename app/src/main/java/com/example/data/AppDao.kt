package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // === Trading Points ===
    @Query("SELECT * FROM trading_points ORDER BY name ASC")
    fun getAllTradingPoints(): Flow<List<TradingPoint>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTradingPoint(tradingPoint: TradingPoint): Long

    @Delete
    suspend fun deleteTradingPoint(tradingPoint: TradingPoint)

    // === Delivery Records ===
    @Query("SELECT * FROM delivery_records WHERE pointId = :pointId ORDER BY timestamp DESC, id DESC")
    fun getRecordsForPoint(pointId: Int): Flow<List<DeliveryRecord>>

    @Query("SELECT * FROM delivery_records ORDER BY timestamp DESC")
    fun getAllRecords(): Flow<List<DeliveryRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeliveryRecord(record: DeliveryRecord): Long

    @Update
    suspend fun updateDeliveryRecord(record: DeliveryRecord)

    @Query("DELETE FROM delivery_records WHERE id = :recordId")
    suspend fun deleteDeliveryRecordById(recordId: Int)
}
