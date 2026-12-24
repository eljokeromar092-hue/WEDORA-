package com.example.data

import kotlinx.coroutines.flow.Flow

class WedoraRepository(private val dao: WedoraDao) {
    val contracts: Flow<List<ContractEntity>> = dao.observeContracts()
    val payments: Flow<List<PaymentEntity>> = dao.observePayments()
    val favoriteIds: Flow<List<String>> = dao.observeFavoriteIds()
    val providerRequests: Flow<List<ProviderRequestEntity>> = dao.observeProviderRequests()
    val fieldTasks: Flow<List<FieldTaskEntity>> = dao.observeFieldTasks()
    val fieldReports: Flow<List<FieldReportEntity>> = dao.observeFieldReports()

    suspend fun ensureSeeded() {
        if (dao.countContracts() == 0) {
            dao.insertContracts(WedoraSeedData.initialContracts)
        }
        if (dao.countPayments() == 0) {
            dao.insertPayments(WedoraSeedData.initialPayments)
        }
        if (dao.countProviderRequests() == 0) {
            dao.insertProviderRequests(WedoraSeedData.initialProviderRequests)
        }
        if (dao.countFieldTasks() == 0) {
            dao.insertFieldTasks(WedoraSeedData.initialFieldTasks)
        }
    }

    suspend fun toggleFavorite(entityId: String, currentlyFavorite: Boolean) {
        if (currentlyFavorite) {
            dao.removeFavorite(entityId)
        } else {
            dao.addFavorite(FavoriteEntity(entityId))
        }
    }

    suspend fun createBooking(
        target: BookingTarget,
        bookingType: BookingType,
        day: Int,
        timeSlot: String,
        guestCount: Int
    ): ContractEntity {
        val codeSuffix = (120..999).random()
        val code = "#CON-2026-$codeSuffix"
        val isDeposit = bookingType == BookingType.DEPOSIT
        val deposit = if (isDeposit) 5000 else 0
        val contract = ContractEntity(
            code = code,
            title = target.title,
            clientName = "عميل جديد",
            subtitle = if (isDeposit) {
                "حجز زفاف · $guestCount ضيف · $timeSlot"
            } else {
                "معاينة مجانية · $day ديسمبر · $timeSlot"
            },
            totalAmount = target.price,
            paidAmount = deposit,
            statusId = if (isDeposit) ContractStatus.CONFIRMED.id else ContractStatus.PENDING.id,
            targetEntityId = target.entityId,
            isPhotoService = target.entityId == WedoraSeedData.photographer.id ||
                target.entityId == WedoraSeedData.shootLocation.id,
            eventDate = "$day ديسمبر 2026"
        )
        dao.insertContract(contract)
        if (isDeposit) {
            dao.insertPayment(
                PaymentEntity(
                    title = "عربون حجز ${target.title}",
                    meta = "$day ديسمبر 2026 · حجز فوري",
                    amount = deposit
                )
            )
        }
        return contract
    }

    suspend fun payNextInstallment(contractCode: String, amount: Int = 10000) {
        dao.addPaymentToContract(contractCode, amount)
        dao.insertPayment(
            PaymentEntity(
                title = "دفعة إضافية لعقد $contractCode",
                meta = "22 ديسمبر 2026 · فوري / تحويل",
                amount = amount
            )
        )
    }

    suspend fun acceptProviderRequest(code: String) {
        dao.updateProviderRequestStatus(code, RequestStatus.CONFIRMED.id)
    }

    suspend fun rescheduleProviderRequest(code: String, suggestedSlot: String) {
        dao.rescheduleProviderRequest(
            code = code,
            newSchedule = "موعد مقترح: $suggestedSlot",
            statusId = RequestStatus.ATTENTION.id,
            note = "تم إرسال اقتراح موعد بديل للعميل."
        )
    }

    suspend fun toggleFieldTask(taskId: String, currentDone: Boolean) {
        dao.updateFieldTaskDone(taskId, !currentDone)
    }

    suspend fun addFieldReport(eventCode: String, message: String) {
        dao.insertFieldReport(
            FieldReportEntity(
                eventCode = eventCode,
                message = message,
                createdAtLabel = "الآن · تم الإرسال لغرفة العمليات"
            )
        )
    }

    suspend fun createAdminContract(
        clientName: String,
        serviceTitle: String,
        totalAmount: Int,
        paidAmount: Int
    ) {
        val codeSuffix = (200..999).random()
        val contract = ContractEntity(
            code = "#CON-2026-$codeSuffix",
            title = serviceTitle,
            clientName = clientName,
            subtitle = "عقد مركزي · كفر الدوار",
            totalAmount = totalAmount,
            paidAmount = paidAmount.coerceAtMost(totalAmount),
            statusId = if (paidAmount >= totalAmount) {
                ContractStatus.EXECUTING.id
            } else {
                ContractStatus.CONFIRMED_SHORT.id
            },
            targetEntityId = "nile_pearl",
            isPhotoService = false,
            eventDate = "يناير 2027"
        )
        dao.insertContract(contract)
    }
}
