package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.RoleBride
import com.example.ui.theme.RoleField
import com.example.ui.theme.RoleGroom
import com.example.ui.theme.RoleManagement
import com.example.ui.theme.RoleProvider
import com.example.ui.theme.StatusAttention
import com.example.ui.theme.StatusCancelled
import com.example.ui.theme.StatusCompleted
import com.example.ui.theme.StatusConfirmed
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusProgress
import java.text.NumberFormat
import java.util.Locale

enum class UserRole(
    val id: String,
    val labelAr: String,
    val dotColor: Color
) {
    BRIDE("bride", "العروسة", RoleBride),
    GROOM("groom", "العريس", RoleGroom),
    PROVIDER("provider", "مزود خدمة", RoleProvider),
    FIELD("field", "العمليات الميدانية", RoleField),
    MANAGEMENT("management", "الإدارة التنفيذية", RoleManagement)
}

enum class ServiceCategory(val id: String, val labelAr: String) {
    ALL("all", "الكل"),
    HALLS("halls", "القاعات"),
    PHOTOGRAPHERS("photographers", "المصورون"),
    LOCATIONS("locations", "أماكن التصوير")
}

enum class PackageTier(val id: String, val titleAr: String) {
    GOLD("gold", "الباقة الذهبية"),
    ROYAL("royal", "الباقة الملكية + تصوير")
}

enum class BookingType(val id: String, val titleAr: String, val subtitleAr: String) {
    PREVIEW("preview", "حجز معاينة مجانية", "زيارة القاعة مع منسقنا"),
    DEPOSIT("deposit", "حجز يوم الزفاف", "عربون 5,000 ج.م")
}

enum class ContractStatus(val id: String, val labelAr: String, val color: Color) {
    CONFIRMED("confirmed", "مؤكد بعقد", StatusConfirmed),
    CONFIRMED_SHORT("confirmed_short", "مؤكد", StatusConfirmed),
    IN_PROGRESS("progress", "قيد التنسيق", StatusProgress),
    EXECUTING("executing", "قيد التنفيذ", StatusProgress),
    PENDING("pending", "قيد الانتظار", StatusPending),
    COMPLETED("completed", "مكتمل", StatusCompleted),
    CANCELLED("cancelled", "ملغي", StatusCancelled)
}

enum class RequestStatus(val id: String, val labelAr: String, val color: Color) {
    PENDING("pending", "قيد الانتظار", StatusPending),
    CONFIRMED("confirmed", "مؤكد", StatusConfirmed),
    ATTENTION("attention", "يتطلب انتباه", StatusAttention)
}

data class VenueItem(
    val id: String,
    val name: String,
    val shortLocation: String,
    val fullAddress: String,
    val badgeText: String,
    val badgeIsVerified: Boolean,
    val capacityGuests: Int,
    val styleLabel: String,
    val availabilityLabel: String,
    val rating: Double,
    val reviewCount: Int,
    val goldPrice: Int,
    val royalPrice: Int,
    val goldInclusions: List<String>,
    val royalInclusions: List<String>,
    val previewDates: List<String>,
    @DrawableRes val imageRes: Int
)

data class PhotoServiceItem(
    val id: String,
    val switchLabel: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val badgeText: String,
    val rating: Double,
    val reviewCount: Int,
    val priceLabelShort: String,
    val price: Int,
    val attr1Label: String,
    val attr1Value: String,
    val attr2Label: String,
    val attr2Value: String,
    val attr3Label: String,
    val attr3Value: String,
    val inclusions: List<String>,
    val isLocation: Boolean,
    @DrawableRes val imageRes: Int
)

data class BookingTarget(
    val entityId: String,
    val title: String,
    val subtitle: String,
    val price: Int,
    val maxGuests: Int,
    @DrawableRes val imageRes: Int
)

data class NotificationItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val timeLabel: String,
    val isUnread: Boolean,
    val statusColor: Color
)

sealed interface AppScreen {
    data object OnboardingAuth : AppScreen
    data object HomeExplore : AppScreen
    data class VenueDetails(
        val venueId: String,
        val initialTier: PackageTier = PackageTier.GOLD
    ) : AppScreen
    data class PhotographerLocationDetails(
        val initialViewLocation: Boolean = false
    ) : AppScreen
    data class BookingSchedule(val target: BookingTarget) : AppScreen
    data object BookingsContracts : AppScreen
    data object ProviderDashboard : AppScreen
    data object FieldOperations : AppScreen
    data object AdminDashboard : AppScreen
}

fun formatEgp(amount: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale.US)
    return "${formatter.format(amount)} ج.م"
}
