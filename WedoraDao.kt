package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WedoraDao {
    // Contracts
    @Query("SELECT * FROM contracts ORDER BY createdAt DESC")
    fun observeContracts(): Flow<List<ContractEntity>>

    @Query("SELECT COUNT(*) FROM contracts")
    suspend fun countContracts(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContract(contract: ContractEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertContracts(contracts: List<ContractEntity>)

    @Query("UPDATE contracts SET paidAmount = paidAmount + :amount WHERE code = :code")
    suspend fun addPaymentToContract(code: String, amount: Int)

    // Payments
    @Query("SELECT * FROM payments ORDER BY createdAt DESC, id DESC")
    fun observePayments(): Flow<List<PaymentEntity>>

    @Query("SELECT COUNT(*) FROM payments")
    suspend fun countPayments(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPayments(payments: List<PaymentEntity>)

    // Favorites
    @Query("SELECT entityId FROM favorites")
    fun observeFavoriteIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE entityId = :entityId")
    suspend fun removeFavorite(entityId: String)

    // Provider Requests
    @Query("SELECT * FROM provider_requests ORDER BY sortOrder ASC")
    fun observeProviderRequests(): Flow<List<ProviderRequestEntity>>

    @Query("SELECT COUNT(*) FROM provider_requests")
    suspend fun countProviderRequests(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProviderRequests(requests: List<ProviderRequestEntity>)

    @Query("UPDATE provider_requests SET statusId = :statusId WHERE code = :code")
    suspend fun updateProviderRequestStatus(code: String, statusId: String)

    @Query("UPDATE provider_requests SET scheduleText = :newSchedule, statusId = :statusId, noteText = :note WHERE code = :code")
    suspend fun rescheduleProviderRequest(code: String, newSchedule: String, statusId: String, note: String)

    // Field Tasks
    @Query("SELECT * FROM field_tasks ORDER BY sortOrder ASC")
    fun observeFieldTasks(): Flow<List<FieldTaskEntity>>

    @Query("SELECT COUNT(*) FROM field_tasks")
    suspend fun countFieldTasks(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFieldTasks(tasks: List<FieldTaskEntity>)

    @Query("UPDATE field_tasks SET isDone = :isDone WHERE id = :id")
    suspend fun updateFieldTaskDone(id: String, isDone: Boolean)

    // Field Reports
    @Query("SELECT * FROM field_reports ORDER BY createdAt DESC, id DESC")
    fun observeFieldReports(): Flow<List<FieldReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFieldReport(report: FieldReportEntity)
}
