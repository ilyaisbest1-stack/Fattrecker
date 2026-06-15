package com.example.data

import kotlinx.coroutines.flow.Flow

class AppRepository(private val appDao: AppDao) {
    val allTradingPoints: Flow<List<TradingPoint>> = appDao.getAllTradingPoints()
    val allRecords: Flow<List<DeliveryRecord>> = appDao.getAllRecords()

    fun getRecordsForPoint(pointId: Int): Flow<List<DeliveryRecord>> {
        return appDao.getRecordsForPoint(pointId)
    }

    suspend fun insertTradingPoint(point: TradingPoint): Long {
        return appDao.insertTradingPoint(point)
    }

    suspend fun deleteTradingPoint(point: TradingPoint) {
        appDao.deleteTradingPoint(point)
    }

    suspend fun insertDeliveryRecord(record: DeliveryRecord): Long {
        return appDao.insertDeliveryRecord(record)
    }

    suspend fun updateDeliveryRecord(record: DeliveryRecord) {
        appDao.updateDeliveryRecord(record)
    }

    suspend fun deleteDeliveryRecordById(id: Int) {
        appDao.deleteDeliveryRecordById(id)
    }
}
