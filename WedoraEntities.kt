package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contracts")
data class ContractEntity(
    @PrimaryKey val code: String,
    val title: String,
    val clientName: String,
    val subtitle: String,
    val totalAmount: Int,
    val paidAmount: Int,
    val statusId: String,
    val targetEntityId: String,
    val isPhotoService: Boolean,
    val eventDate: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val meta: String,
    val amount: Int,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val entityId: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "provider_requests")
data class ProviderRequestEntity(
    @PrimaryKey val code: String,
    val clientAndPackage: String,
    val scheduleText: String,
    val guestText: String?,
    val priceText: String?,
    val noteText: String?,
    val statusId: String,
    val sortOrder: Int = 0
)

@Entity(tableName = "field_tasks")
data class FieldTaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val isDone: Boolean,
    val sortOrder: Int = 0
)

@Entity(tableName = "field_reports")
data class FieldReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val eventCode: String,
    val message: String,
    val createdAtLabel: String,
    val createdAt: Long = System.currentTimeMillis()
)
