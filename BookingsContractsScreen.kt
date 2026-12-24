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
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.ContractEntity
import com.example.data.ContractStatus
import com.example.data.PaymentEntity
import com.example.data.UserRole
import com.example.data.WedoraSeedData
import com.example.data.formatEgp
import com.example.ui.components.WedoraBottomBar
import com.example.ui.components.WedoraBrandTopBar
import com.example.ui.components.WedoraMonoCode
import com.example.ui.components.WedoraStatusPill
import com.example.ui.theme.Champagne
import com.example.ui.theme.Gold
import com.example.ui.theme.StatusCompleted
import com.example.ui.theme.StatusConfirmed
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusProgress

private enum class BookingsFilterTab(val label: String) {
    ALL("الكل"),
    CONTRACTS("العقود النشطة"),
    PAYMENTS("سجل المدفوعات")
}

@Composable
fun BookingsContractsScreen(
    role: UserRole,
    contracts: List<ContractEntity>,
    payments: List<PaymentEntity>,
    unreadNotificationsCount: Int,
    onBack: () -> Unit,
    onRoleClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onPayInstallment: () -> Unit,
    onOpenContractDetails: (ContractEntity) -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateExplore: () -> Unit,
    onNavigateAccount: () -> Unit
) {
    BackHandler(onBack = onBack)

    var activeTab by rememberSaveable { mutableStateOf(BookingsFilterTab.ALL) }
    val customerContracts = contracts.filter {
        it.code in WedoraSeedData.userContractCodes || it.clientName == "عميل جديد"
    }.ifEmpty { contracts.take(2) }

    val totalAmount = customerContracts.sumOf { it.totalAmount }
    val paidAmount = customerContracts.sumOf { it.paidAmount }
    val remainingAmount = (totalAmount - paidAmount).coerceAtLeast(0)
    val nextPaymentAmount = minOf(10000, remainingAmount)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            WedoraBrandTopBar(
                subtitle = "حجوزاتي والعقود والمدفوعات",
                role = role,
                badgeCount = unreadNotificationsCount,
                onRoleClick = onRoleClick,
                onNotificationsClick = onNotificationsClick
            )
        },
        bottomBar = {
            WedoraBottomBar(
                items = customerNavItems,
                selectedId = "bookings",
                onSelect = { id ->
                    when (id) {
                        "home" -> onNavigateHome()
                        "explore" -> onNavigateExplore()
                        "account" -> onNavigateAccount()
                    }
                }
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
                // Financial & Wedding Summary Card
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primary,
                        border = BorderStroke(1.dp, Gold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "موعد الزفاف",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Champagne
                                    )
                                    Text(
                                        text = "15 يناير 2027",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                                WedoraStatusPill(
                                    label = "متبقي 24 يوم",
                                    icon = Icons.Rounded.HourglassTop,
                                    iconTint = MaterialTheme.colorScheme.secondary,
                                    textColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    backgroundColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            }

                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                thickness = 1.dp
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FinancialMetricColumn(
                                    label = "الإجمالي",
                                    value = formatEgp(totalAmount),
                                    valueColor = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                FinancialMetricColumn(
                                    label = "المدفوع",
                                    value = formatEgp(paidAmount),
                                    valueColor = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                FinancialMetricColumn(
                                    label = "المتبقي",
                                    value = formatEgp(remainingAmount),
                                    valueColor = Champagne,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Button(
                                onClick = onPayInstallment,
                                enabled = remainingAmount > 0,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("pay_installment_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Payments,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(
                                    text = if (remainingAmount > 0) {
                                        "سداد الدفعة التالية (${formatEgp(nextPaymentAmount)})"
                                    } else {
                                        "تم سداد كامل المستحقات"
                                    },
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }

                // Filter Tabs
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BookingsFilterTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            val label = if (tab == BookingsFilterTab.ALL) {
                                "الكل (${customerContracts.size + payments.size})"
                            } else {
                                tab.label
                            }
                            Surface(
                                shape = CircleShape,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .height(42.dp)
                                    .clip(CircleShape)
                                    .clickable { activeTab = tab }
                                    .testTag("bookings_tab_${tab.name.lowercase()}")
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

                // Contracts List
                if (activeTab == BookingsFilterTab.ALL || activeTab == BookingsFilterTab.CONTRACTS) {
                    items(customerContracts, key = { it.code }) { contract ->
                        ContractCard(
                            contract = contract,
                            onActionClick = { onOpenContractDetails(contract) }
                        )
                    }
                }

                // Payments History
                if (activeTab == BookingsFilterTab.ALL || activeTab == BookingsFilterTab.PAYMENTS) {
                    item {
                        Text(
                            text = "أحدث المدفوعات",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    items(payments, key = { it.id }) { payment ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = StatusCompleted,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Column {
                                        Text(
                                            text = payment.title,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = payment.meta,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Text(
                                    text = formatEgp(payment.amount),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = StatusCompleted
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
            }
        }
    }
}

@Composable
private fun FinancialMetricColumn(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Champagne
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = valueColor,
            maxLines = 1
        )
    }
}

@Composable
private fun ContractCard(
    contract: ContractEntity,
    onActionClick: () -> Unit
) {
    val (statusLabel, statusIcon, statusTint) = when (contract.statusId) {
        ContractStatus.CONFIRMED.id, ContractStatus.CONFIRMED_SHORT.id -> Triple("مؤكد بعقد", Icons.Rounded.Verified, StatusConfirmed)
        ContractStatus.IN_PROGRESS.id, ContractStatus.EXECUTING.id -> Triple("قيد التنسيق", Icons.Rounded.Autorenew, StatusProgress)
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
                    WedoraMonoCode(code = contract.code)
                    Text(
                        text = contract.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                WedoraStatusPill(
                    label = statusLabel,
                    icon = statusIcon,
                    iconTint = statusTint
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = contract.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                Text(
                    text = formatEgp(contract.totalAmount),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainer, thickness = 1.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "عربون مدفوع: ${formatEgp(contract.paidAmount)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (contract.isPhotoService) "تفاصيل الباقة" else "عرض العقد",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onActionClick)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
