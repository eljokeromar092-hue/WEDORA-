package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.ProviderRequestEntity
import com.example.data.RequestStatus
import com.example.data.UserRole
import com.example.ui.components.WedoraBottomBar
import com.example.ui.components.WedoraBrandTopBar
import com.example.ui.components.WedoraMonoCode
import com.example.ui.components.WedoraNavItem
import com.example.ui.components.WedoraStatusPill
import com.example.ui.theme.Champagne
import com.example.ui.theme.Gold
import com.example.ui.theme.RoleProvider
import com.example.ui.theme.StatusAttention
import com.example.ui.theme.StatusConfirmed
import com.example.ui.theme.StatusPending

private val providerNavItems = listOf(
    WedoraNavItem("home", "الرئيسية", Icons.Outlined.Dashboard, Icons.Rounded.Dashboard),
    WedoraNavItem("requests", "الطلبات", Icons.Outlined.Assignment, Icons.Rounded.Assignment),
    WedoraNavItem("schedule", "الجدول", Icons.Outlined.CalendarMonth, Icons.Rounded.CalendarMonth),
    WedoraNavItem("finance", "المالية", Icons.Outlined.AccountBalanceWallet, Icons.Rounded.AccountBalanceWallet)
)

private enum class ProviderFilter(val id: String, val label: String) {
    ALL("all", "الكل"),
    PENDING("pending", "قيد الانتظار"),
    CONFIRMED("confirmed", "مؤكد")
}

private val alternateSlots = listOf(
    "السبت 26 ديسمبر · 5:00 م",
    "الأحد 27 ديسمبر · 6:30 م",
    "الإثنين 28 ديسمبر · 7:00 م"
)

@Composable
fun ProviderDashboardScreen(
    requests: List<ProviderRequestEntity>,
    unreadNotificationsCount: Int,
    onSwitchAccountClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onAcceptRequest: (String) -> Unit,
    onRescheduleRequest: (String, String) -> Unit
) {
    BackHandler(onBack = onSwitchAccountClick)

    var activeNav by rememberSaveable { mutableStateOf("home") }
    var activeFilter by rememberSaveable { mutableStateOf(ProviderFilter.ALL) }
    var rescheduleTargetCode by rememberSaveable { mutableStateOf<String?>(null) }

    val filteredRequests = requests.filter { req ->
        when (activeFilter) {
            ProviderFilter.ALL -> true
            ProviderFilter.PENDING -> req.statusId == RequestStatus.PENDING.id || req.statusId == RequestStatus.ATTENTION.id
            ProviderFilter.CONFIRMED -> req.statusId == RequestStatus.CONFIRMED.id
        }
    }

    val confirmedCount = requests.count { it.statusId == RequestStatus.CONFIRMED.id }
    val pendingCount = requests.count { it.statusId != RequestStatus.CONFIRMED.id }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            WedoraBrandTopBar(
                subtitle = "قاعة لؤلؤة النيل · كفر الدوار",
                role = UserRole.PROVIDER,
                badgeCount = unreadNotificationsCount,
                onRoleClick = onSwitchAccountClick,
                onNotificationsClick = onNotificationsClick,
                showAccountSwitch = true,
                onAccountSwitchClick = onSwitchAccountClick
            )
        },
        bottomBar = {
            WedoraBottomBar(
                items = providerNavItems,
                selectedId = activeNav,
                activeColor = RoleProvider,
                onSelect = { activeNav = it }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // KPI Summary Row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProviderKpiCard(
                            label = "حجوزات الشهر",
                            value = (13 + confirmedCount).toString(),
                            containerColor = MaterialTheme.colorScheme.primary,
                            labelColor = Champagne,
                            valueColor = MaterialTheme.colorScheme.onPrimary,
                            hasBorder = false,
                            modifier = Modifier.weight(1f)
                        )
                        ProviderKpiCard(
                            label = "طلبات جديدة",
                            value = (3 + pendingCount).toString(),
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            valueColor = StatusPending,
                            hasBorder = true,
                            modifier = Modifier.weight(1f)
                        )
                        ProviderKpiCard(
                            label = "المستحقات",
                            value = "125,000 ج.م",
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            valueColor = RoleProvider,
                            hasBorder = true,
                            isCompactValue = true,
                            modifier = Modifier.weight(1.2f)
                        )
                    }
                }

                when (activeNav) {
                    "schedule" -> {
                        item {
                            Text(
                                text = "جدول المعاينات والحفلات المؤكدة",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        items(requests.filter { it.statusId == RequestStatus.CONFIRMED.id }, key = { it.code }) { req ->
                            ProviderRequestCard(
                                request = req,
                                onAccept = {},
                                onSuggestOther = {}
                            )
                        }
                    }

                    "finance" -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "ملخص التسويات المالية",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    FinanceLineRow("إجمالي تعاقدات ديسمبر", "193,000 ج.م", MaterialTheme.colorScheme.primary)
                                    FinanceLineRow("تم تحويله لمزود الخدمة", "68,000 ج.م", RoleProvider)
                                    FinanceLineRow("مستحقات قيد الجدولة", "125,000 ج.م", StatusPending)
                                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainer)
                                    Text(
                                        text = "الدفعة القادمة تُحوّل تلقائياً يوم 28 ديسمبر 2026 بعد تأكيد المنسق الميداني.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        // Request Filter Header + Chips
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "طلبات الحجز والمعاينة",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    WedoraMonoCode(code = "DEC 2026", color = MaterialTheme.colorScheme.secondary)
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ProviderFilter.entries.forEach { filter ->
                                        val selected = activeFilter == filter
                                        val label = if (filter == ProviderFilter.ALL) {
                                            "الكل (${requests.size})"
                                        } else {
                                            filter.label
                                        }
                                        Surface(
                                            shape = CircleShape,
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest,
                                            border = BorderStroke(
                                                1.dp,
                                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                            ),
                                            modifier = Modifier
                                                .height(40.dp)
                                                .clip(CircleShape)
                                                .clickable { activeFilter = filter }
                                                .testTag("provider_filter_${filter.id}")
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(horizontal = 16.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        items(filteredRequests, key = { it.code }) { req ->
                            ProviderRequestCard(
                                request = req,
                                onAccept = { onAcceptRequest(req.code) },
                                onSuggestOther = { rescheduleTargetCode = req.code }
                            )
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
            }
        }
    }

    if (rescheduleTargetCode != null) {
        val code = rescheduleTargetCode.orEmpty()
        AlertDialog(
            onDismissRequest = { rescheduleTargetCode = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "اقتراح موعد بديل",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "اختر موعداً مناسباً لإرساله للعميل للطلب $code:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    alternateSlots.forEach { slot ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, Gold),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onRescheduleRequest(code, slot)
                                    rescheduleTargetCode = null
                                }
                        ) {
                            Text(
                                text = slot,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { rescheduleTargetCode = null }) {
                    Text("إغلاق")
                }
            }
        )
    }
}

@Composable
private fun ProviderKpiCard(
    label: String,
    value: String,
    containerColor: Color,
    labelColor: Color,
    valueColor: Color,
    hasBorder: Boolean,
    isCompactValue: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        border = if (hasBorder) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null,
        modifier = modifier.height(86.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = labelColor,
                maxLines = 1
            )
            Text(
                text = value,
                style = if (isCompactValue) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineMedium,
                color = valueColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ProviderRequestCard(
    request: ProviderRequestEntity,
    onAccept: () -> Unit,
    onSuggestOther: () -> Unit
) {
    val isPending = request.statusId == RequestStatus.PENDING.id
    val isConfirmed = request.statusId == RequestStatus.CONFIRMED.id
    val (statusLabel, statusIcon, statusTint) = when (request.statusId) {
        RequestStatus.CONFIRMED.id -> Triple("مؤكد", Icons.Rounded.Verified, StatusConfirmed)
        RequestStatus.ATTENTION.id -> Triple("يتطلب انتباه", Icons.Rounded.PriorityHigh, StatusAttention)
        else -> Triple("قيد الانتظار", Icons.Rounded.Schedule, StatusPending)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    WedoraMonoCode(code = request.code)
                    Text(
                        text = request.clientAndPackage,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                WedoraStatusPill(
                    label = statusLabel,
                    icon = statusIcon,
                    iconTint = statusTint,
                    textColor = if (isConfirmed || request.statusId == RequestStatus.ATTENTION.id) statusTint else MaterialTheme.colorScheme.onSurface
                )
            }

            if (request.priceText != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = request.scheduleText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = request.priceText,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = request.scheduleText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (request.guestText != null) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Groups,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = request.guestText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (request.noteText != null) {
                Text(
                    text = request.noteText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isPending) {
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainer, thickness = 1.dp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onAccept,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("accept_req_${request.code}")
                    ) {
                        Text(
                            text = "قبول الموعد",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    OutlinedButton(
                        onClick = onSuggestOther,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(
                            text = "اقتراح وقت آخر",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FinanceLineRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = valueColor
        )
    }
}
