package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AppRepository
import com.example.data.DeliveryRecord
import com.example.data.TradingPoint
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository

    val allTradingPoints: StateFlow<List<TradingPoint>>
    val allRecords: StateFlow<List<DeliveryRecord>>

    private val _activePoint = MutableStateFlow<TradingPoint?>(null)
    val activePoint: StateFlow<TradingPoint?> = _activePoint.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = AppRepository(database.appDao())

        allTradingPoints = repository.allTradingPoints
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allRecords = repository.allRecords
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    // Records filtered specifically for the active point
    val activeRecords: StateFlow<List<DeliveryRecord>> = _activePoint
        .flatMapLatest { point ->
            if (point == null) {
                flowOf(emptyList())
            } else {
                repository.getRecordsForPoint(point.id)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setActivePoint(point: TradingPoint?) {
        _activePoint.value = point
    }

    fun addTradingPoint(name: String, description: String = "") {
        viewModelScope.launch {
            repository.insertTradingPoint(TradingPoint(name = name, description = description))
        }
    }

    fun deleteTradingPoint(point: TradingPoint) {
        viewModelScope.launch {
            if (_activePoint.value?.id == point.id) {
                _activePoint.value = null
            }
            repository.deleteTradingPoint(point)
        }
    }

    fun addDeliveryRecord(
        dateString: String,
        quantity: Int,
        pricePerUnit: Double,
        amountPaid: Double,
        customTimestamp: Long = System.currentTimeMillis()
    ) {
        val currentPointId = _activePoint.value?.id ?: return
        viewModelScope.launch {
            val record = DeliveryRecord(
                pointId = currentPointId,
                dateString = dateString,
                quantity = quantity,
                pricePerUnit = pricePerUnit,
                amountPaid = amountPaid,
                timestamp = customTimestamp
            )
            repository.insertDeliveryRecord(record)
        }
    }

    fun updateDeliveryRecord(
        recordId: Int,
        pointId: Int,
        dateString: String,
        quantity: Int,
        pricePerUnit: Double,
        amountPaid: Double,
        originalTimestamp: Long
    ) {
        viewModelScope.launch {
            val record = DeliveryRecord(
                id = recordId,
                pointId = pointId,
                dateString = dateString,
                quantity = quantity,
                pricePerUnit = pricePerUnit,
                amountPaid = amountPaid,
                timestamp = originalTimestamp
            )
            repository.updateDeliveryRecord(record)
        }
    }

    fun deleteDeliveryRecord(recordId: Int) {
        viewModelScope.launch {
            repository.deleteDeliveryRecordById(recordId)
        }
    }
}
