package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppScreen
import com.example.data.PackageTier
import com.example.data.UserRole
import com.example.ui.WedoraViewModel
import com.example.ui.components.WedoraNotificationsSheet
import com.example.ui.components.WedoraRoleSwitcherSheet
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.BookingScheduleScreen
import com.example.ui.screens.BookingsContractsScreen
import com.example.ui.screens.FieldOperationsScreen
import com.example.ui.screens.HomeExploreScreen
import com.example.ui.screens.OnboardingAuthScreen
import com.example.ui.screens.PhotographerLocationDetailsScreen
import com.example.ui.screens.ProviderDashboardScreen
import com.example.ui.screens.VenueDetailsScreen
import com.example.ui.theme.WedoraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WedoraTheme {
                WedoraApp()
            }
        }
    }
}

@Composable
fun WedoraApp(
    viewModel: WedoraViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Crossfade(
        targetState = state.currentScreen,
        animationSpec = tween(durationMillis = 220),
        label = "wedora_screen_transition"
    ) { screen ->
        when (screen) {
            is AppScreen.OnboardingAuth -> {
                OnboardingAuthScreen(
                    selectedRole = state.currentRole,
                    onSelectRole = viewModel::selectRole,
                    onLoginClick = viewModel::loginAsSelectedRole,
                    onCreateAccountClick = viewModel::loginAsSelectedRole,
                    onQuickRoleJump = viewModel::switchRoleAndNavigate
                )
            }

            is AppScreen.HomeExplore -> {
                HomeExploreScreen(
                    role = state.currentRole,
                    selectedCategory = state.selectedCategory,
                    searchQuery = state.searchQuery,
                    unreadNotificationsCount = state.unreadNotificationsCount,
                    onRoleClick = { viewModel.setShowRoleSwitcher(true) },
                    onNotificationsClick = { viewModel.setShowNotifications(true) },
                    onCategorySelected = viewModel::setCategory,
                    onSearchQueryChange = viewModel::setSearchQuery,
                    onOpenVenue = { venueId, tier -> viewModel.openVenueDetails(venueId, tier) },
                    onOpenPhotographerOrLocation = { showLocation ->
                        viewModel.openPhotographerOrLocation(showLocation)
                    },
                    onNavigateBookings = { viewModel.navigateTo(AppScreen.BookingsContracts) },
                    onNavigateAccount = { viewModel.setShowRoleSwitcher(true) }
                )
            }

            is AppScreen.VenueDetails -> {
                VenueDetailsScreen(
                    venueId = screen.venueId,
                    initialTier = screen.initialTier,
                    isFavorite = screen.venueId in state.favoriteIds,
                    onToggleFavorite = { viewModel.toggleFavorite(screen.venueId) },
                    onBack = viewModel::navigateBack,
                    onBookPreview = viewModel::openBookingSchedule
                )
            }

            is AppScreen.PhotographerLocationDetails -> {
                PhotographerLocationDetailsScreen(
                    initialViewLocation = screen.initialViewLocation,
                    favoriteIds = state.favoriteIds,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onBack = viewModel::navigateBack,
                    onBookNow = viewModel::openBookingSchedule
                )
            }

            is AppScreen.BookingSchedule -> {
                BookingScheduleScreen(
                    target = screen.target,
                    lastCreatedBookingCode = state.lastCreatedBookingCode,
                    onBack = viewModel::navigateBack,
                    onConfirmBooking = { type, day, slot, guests ->
                        viewModel.confirmBooking(screen.target, type, day, slot, guests)
                    },
                    onGoToBookings = {
                        viewModel.navigateTo(AppScreen.BookingsContracts, replaceRoot = false)
                    }
                )
            }

            is AppScreen.BookingsContracts -> {
                BookingsContractsScreen(
                    role = state.currentRole,
                    contracts = state.contracts,
                    payments = state.payments,
                    unreadNotificationsCount = state.unreadNotificationsCount,
                    onBack = { viewModel.navigateTo(AppScreen.HomeExplore, replaceRoot = true) },
                    onRoleClick = { viewModel.setShowRoleSwitcher(true) },
                    onNotificationsClick = { viewModel.setShowNotifications(true) },
                    onPayInstallment = viewModel::payNextInstallment,
                    onOpenContractDetails = { contract ->
                        if (contract.isPhotoService) {
                            viewModel.openPhotographerOrLocation(showLocation = contract.targetEntityId == "jasmine_villa")
                        } else {
                            viewModel.openVenueDetails(contract.targetEntityId, PackageTier.GOLD)
                        }
                    },
                    onNavigateHome = { viewModel.navigateTo(AppScreen.HomeExplore, replaceRoot = true) },
                    onNavigateExplore = { viewModel.openPhotographerOrLocation(false) },
                    onNavigateAccount = { viewModel.setShowRoleSwitcher(true) }
                )
            }

            is AppScreen.ProviderDashboard -> {
                ProviderDashboardScreen(
                    requests = state.providerRequests,
                    unreadNotificationsCount = state.unreadNotificationsCount,
                    onSwitchAccountClick = { viewModel.setShowRoleSwitcher(true) },
                    onNotificationsClick = { viewModel.setShowNotifications(true) },
                    onAcceptRequest = viewModel::acceptProviderRequest,
                    onRescheduleRequest = viewModel::rescheduleProviderRequest
                )
            }

            is AppScreen.FieldOperations -> {
                FieldOperationsScreen(
                    tasks = state.fieldTasks,
                    reports = state.fieldReports,
                    unreadNotificationsCount = state.unreadNotificationsCount,
                    onToggleTask = viewModel::toggleFieldTask,
                    onSubmitReport = viewModel::submitFieldReport,
                    onNotificationsClick = { viewModel.setShowNotifications(true) },
                    onNavigateAccount = { viewModel.setShowRoleSwitcher(true) }
                )
            }

            is AppScreen.AdminDashboard -> {
                AdminDashboardScreen(
                    contracts = state.contracts,
                    onSwitchAccountClick = { viewModel.setShowRoleSwitcher(true) },
                    onOpenFieldOps = { viewModel.switchRoleAndNavigate(UserRole.FIELD) },
                    onCreateContract = viewModel::createAdminContract
                )
            }
        }
    }

    if (state.showNotificationsSheet) {
        WedoraNotificationsSheet(
            notifications = state.notifications,
            onDismiss = { viewModel.setShowNotifications(false) }
        )
    }

    if (state.showRoleSwitcherSheet) {
        WedoraRoleSwitcherSheet(
            currentRole = state.currentRole,
            onSelectRole = viewModel::switchRoleAndNavigate,
            onBackToLogin = {
                viewModel.setShowRoleSwitcher(false)
                viewModel.navigateToOnboarding()
            },
            onDismiss = { viewModel.setShowRoleSwitcher(false) }
        )
    }
}
