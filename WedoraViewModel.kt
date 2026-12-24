package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppScreen
import com.example.data.BookingTarget
import com.example.data.BookingType
import com.example.data.ContractEntity
import com.example.data.FieldReportEntity
import com.example.data.FieldTaskEntity
import com.example.data.NotificationItem
import com.example.data.PackageTier
import com.example.data.PaymentEntity
import com.example.data.ProviderRequestEntity
import com.example.data.ServiceCategory
import com.example.data.UserRole
import com.example.data.WedoraDatabase
import com.example.data.WedoraRepository
import com.example.data.WedoraSeedData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WedoraUiState(
    val backStack: List<AppScreen> = listOf(AppScreen.OnboardingAuth),
    val currentRole: UserRole = UserRole.BRIDE,
    val selectedCategory: ServiceCategory = ServiceCategory.ALL,
    val searchQuery: String = "",
    val contracts: List<ContractEntity> = emptyList(),
    val payments: List<PaymentEntity> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val providerRequests: List<ProviderRequestEntity> = emptyList(),
    val fieldTasks: List<FieldTaskEntity> = emptyList(),
    val fieldReports: List<FieldReportEntity> = emptyList(),
    val notifications: List<NotificationItem> = WedoraSeedData.notifications,
    val unreadNotificationsCount: Int = WedoraSeedData.notifications.count { it.isUnread },
    val showNotificationsSheet: Boolean = false,
    val showRoleSwitcherSheet: Boolean = false,
    val lastCreatedBookingCode: String? = null
) {
    val currentScreen: AppScreen
        get() = backStack.lastOrNull() ?: AppScreen.OnboardingAuth

    val canNavigateBack: Boolean
        get() = backStack.size > 1
}

class WedoraViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: WedoraRepository

    private val _backStack = MutableStateFlow<List<AppScreen>>(listOf(AppScreen.OnboardingAuth))
    private val _currentRole = MutableStateFlow(UserRole.BRIDE)
    private val _selectedCategory = MutableStateFlow(ServiceCategory.ALL)
    private val _searchQuery = MutableStateFlow("")
    private val _showNotificationsSheet = MutableStateFlow(false)
    private val _showRoleSwitcherSheet = MutableStateFlow(false)
    private val _unreadCount = MutableStateFlow(WedoraSeedData.notifications.count { it.isUnread })
    private val _lastCreatedBookingCode = MutableStateFlow<String?>(null)

    private data class NavSlice(
        val backStack: List<AppScreen>,
        val role: UserRole,
        val category: ServiceCategory,
        val query: String,
        val showNotifications: Boolean,
        val showRoleSwitcher: Boolean,
        val unread: Int,
        val lastBookingCode: String?
    )

    private data class DbSlice(
        val contracts: List<ContractEntity>,
        val payments: List<PaymentEntity>,
        val favorites: List<String>,
        val requests: List<ProviderRequestEntity>,
        val tasks: List<FieldTaskEntity>,
        val reports: List<FieldReportEntity>
    )

    val uiState: StateFlow<WedoraUiState>

    init {
        val dao = WedoraDatabase.getInstance(application).wedoraDao()
        repository = WedoraRepository(dao)

        viewModelScope.launch {
            repository.ensureSeeded()
        }

        val navSliceFlow = combine(
            _backStack,
            _currentRole,
            _selectedCategory,
            _searchQuery,
            _showNotificationsSheet
        ) { stack, role, category, query, showNotif ->
            listOf(stack, role, category, query, showNotif)
        }.combine(
            combine(_showRoleSwitcherSheet, _unreadCount, _lastCreatedBookingCode) { showRoles, unread, code ->
                Triple(showRoles, unread, code)
            }
        ) { first, second ->
            @Suppress("UNCHECKED_CAST")
            NavSlice(
                backStack = first[0] as List<AppScreen>,
                role = first[1] as UserRole,
                category = first[2] as ServiceCategory,
                query = first[3] as String,
                showNotifications = first[4] as Boolean,
                showRoleSwitcher = second.first,
                unread = second.second,
                lastBookingCode = second.third
            )
        }

        val dbSliceFlow = combine(
            repository.contracts,
            repository.payments,
            repository.favoriteIds
        ) { contracts, payments, favorites ->
            Triple(contracts, payments, favorites)
        }.combine(
            combine(
                repository.providerRequests,
                repository.fieldTasks,
                repository.fieldReports
            ) { requests, tasks, reports ->
                Triple(requests, tasks, reports)
            }
        ) { first, second ->
            DbSlice(
                contracts = first.first,
                payments = first.second,
                favorites = first.third,
                requests = second.first,
                tasks = second.second,
                reports = second.third
            )
        }

        uiState = combine(navSliceFlow, dbSliceFlow) { nav, db ->
            WedoraUiState(
                backStack = nav.backStack,
                currentRole = nav.role,
                selectedCategory = nav.category,
                searchQuery = nav.query,
                contracts = db.contracts,
                payments = db.payments,
                favoriteIds = db.favorites.toSet(),
                providerRequests = db.requests,
                fieldTasks = db.tasks,
                fieldReports = db.reports,
                notifications = WedoraSeedData.notifications,
                unreadNotificationsCount = nav.unread,
                showNotificationsSheet = nav.showNotifications,
                showRoleSwitcherSheet = nav.showRoleSwitcher,
                lastCreatedBookingCode = nav.lastBookingCode
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = WedoraUiState()
        )
    }

    fun selectRole(role: UserRole) {
        _currentRole.value = role
    }

    fun loginAsSelectedRole() {
        val destination = destinationForRole(_currentRole.value)
        _backStack.value = listOf(destination)
    }

    fun switchRoleAndNavigate(role: UserRole) {
        _currentRole.value = role
        _showRoleSwitcherSheet.value = false
        _backStack.value = listOf(destinationForRole(role))
    }

    private fun destinationForRole(role: UserRole): AppScreen = when (role) {
        UserRole.BRIDE, UserRole.GROOM -> AppScreen.HomeExplore
        UserRole.PROVIDER -> AppScreen.ProviderDashboard
        UserRole.FIELD -> AppScreen.FieldOperations
        UserRole.MANAGEMENT -> AppScreen.AdminDashboard
    }

    fun navigateTo(screen: AppScreen, replaceRoot: Boolean = false) {
        if (replaceRoot) {
            _backStack.value = listOf(screen)
        } else {
            val current = _backStack.value
            if (current.lastOrNull() != screen) {
                _backStack.value = current + screen
            }
        }
    }

    fun navigateToOnboarding() {
        _backStack.value = listOf(AppScreen.OnboardingAuth)
    }

    fun navigateBack() {
        val current = _backStack.value
        if (current.size > 1) {
            _backStack.value = current.dropLast(1)
        } else if (current.lastOrNull() != AppScreen.OnboardingAuth) {
            _backStack.value = listOf(AppScreen.HomeExplore)
        }
    }

    fun openVenueDetails(venueId: String, tier: PackageTier = PackageTier.GOLD) {
        navigateTo(AppScreen.VenueDetails(venueId = venueId, initialTier = tier))
    }

    fun openPhotographerOrLocation(showLocation: Boolean = false) {
        navigateTo(AppScreen.PhotographerLocationDetails(initialViewLocation = showLocation))
    }

    fun openBookingSchedule(target: BookingTarget) {
        _lastCreatedBookingCode.value = null
        navigateTo(AppScreen.BookingSchedule(target))
    }

    fun setCategory(category: ServiceCategory) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun cycleCustomerRole() {
        val next = when (_currentRole.value) {
            UserRole.BRIDE -> UserRole.GROOM
            UserRole.GROOM -> UserRole.PROVIDER
            UserRole.PROVIDER -> UserRole.FIELD
            UserRole.FIELD -> UserRole.MANAGEMENT
            UserRole.MANAGEMENT -> UserRole.BRIDE
        }
        _showRoleSwitcherSheet.value = true
        if (next == UserRole.BRIDE || next == UserRole.GROOM) {
            _currentRole.value = next
        }
    }

    fun setShowNotifications(show: Boolean) {
        _showNotificationsSheet.value = show
        if (show) {
            _unreadCount.value = 0
        }
    }

    fun setShowRoleSwitcher(show: Boolean) {
        _showRoleSwitcherSheet.value = show
    }

    fun toggleFavorite(entityId: String) {
        val isCurrentlyFav = entityId in uiState.value.favoriteIds
        viewModelScope.launch {
            repository.toggleFavorite(entityId, isCurrentlyFav)
        }
    }

    fun confirmBooking(
        target: BookingTarget,
        bookingType: BookingType,
        day: Int,
        timeSlot: String,
        guestCount: Int
    ) {
        viewModelScope.launch {
            val created = repository.createBooking(
                target = target,
                bookingType = bookingType,
                day = day,
                timeSlot = timeSlot,
                guestCount = guestCount
            )
            _lastCreatedBookingCode.value = created.code
        }
    }

    fun payNextInstallment() {
        val unpaidContract = uiState.value.contracts.firstOrNull {
            it.paidAmount < it.totalAmount && it.code == "#CON-2026-114"
        } ?: uiState.value.contracts.firstOrNull { it.paidAmount < it.totalAmount }
        ?: return

        val remaining = unpaidContract.totalAmount - unpaidContract.paidAmount
        val paymentAmount = minOf(10000, remaining)
        if (paymentAmount <= 0) return

        viewModelScope.launch {
            repository.payNextInstallment(unpaidContract.code, paymentAmount)
        }
    }

    fun acceptProviderRequest(code: String) {
        viewModelScope.launch {
            repository.acceptProviderRequest(code)
        }
    }

    fun rescheduleProviderRequest(code: String, suggestedSlot: String) {
        viewModelScope.launch {
            repository.rescheduleProviderRequest(code, suggestedSlot)
        }
    }

    fun toggleFieldTask(taskId: String, currentDone: Boolean) {
        viewModelScope.launch {
            repository.toggleFieldTask(taskId, currentDone)
        }
    }

    fun submitFieldReport(eventCode: String, message: String) {
        val clean = message.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            repository.addFieldReport(eventCode, clean)
        }
    }

    fun createAdminContract(
        clientName: String,
        serviceTitle: String,
        totalAmount: Int,
        paidAmount: Int
    ) {
        if (clientName.isBlank() || serviceTitle.isBlank() || totalAmount <= 0) return
        viewModelScope.launch {
            repository.createAdminContract(
                clientName = clientName.trim(),
                serviceTitle = serviceTitle.trim(),
                totalAmount = totalAmount,
                paidAmount = paidAmount.coerceAtLeast(0)
            )
        }
    }
}
