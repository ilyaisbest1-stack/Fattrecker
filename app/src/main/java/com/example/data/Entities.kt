package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "trading_points")
data class TradingPoint(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "delivery_records",
    foreignKeys = [
        ForeignKey(
            entity = TradingPoint::class,
            parentColumns = ["id"],
            childColumns = ["pointId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["pointId"])]
)
data class DeliveryRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val pointId: Int,
    val dateString: String, // E.g., "14.06.2026" or custom text
    val quantity: Int,      // Количество товара
    val pricePerUnit: Double, // Цена за 1 штуку
    val amountPaid: Double,  // Сколько базар оплатил
    val timestamp: Long = System.currentTimeMillis() // Useful for filters (Today, Week, Month)
) {
    // Автоматический расчет суммы товара
    val totalAmount: Double
        get() = quantity * pricePerUnit

    // Остаток долга
    val debtRemaining: Double
        get() = totalAmount - amountPaid
}
