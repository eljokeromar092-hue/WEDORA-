package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ContractEntity
import com.example.data.ContractStatus
import com.example.data.UserRole
import com.example.data.WedoraSeedData
import com.example.data.formatEgp
import com.example.ui.components.WedoraCircleIconButton
import com.example.ui.components.WedoraMonoCode
import com.example.ui.components.WedoraRoleChip
import com.example.ui.components.WedoraStatusPill
import com.example.ui.theme.Champagne
import com.example.ui.theme.Charcoal
import com.example.ui.theme.Gold
import com.example.ui.theme.RoleManagement
import com.example.ui.theme.StatusCompleted
import com.example.ui.theme.StatusConfirmed
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusProgress

private enum class AdminSection(val label: String, val icon: ImageVector) {
    OVERVIEW("نظرة عامة والمالية", Icons.Rounded.Dashboard),
    CONTRACTS("العقود والحجوزات", Icons.Rounded.Description),
    PROVIDERS("مزودو الخدمة والقاعات", Icons.Rounded.Storefront),
    FIELD("العمليات الميدانية", Icons.Rounded.Engineering),
    REPORTS("التقارير والتحليلات", Icons.Rounded.Analytics)
}

@Composable
fun AdminDashboardScreen(
    contracts: List<ContractEntity>,
    onSwitchAccountClick: () -> Unit,
    onOpenFieldOps: () -> Unit,
    onCreateContract: (clientName: String, serviceTitle: String, total: Int, paid: Int) -> Unit
) {
    BackHandler(onBack = onSwitchAccountClick)

    var selectedSection by rememberSaveable { mutableStateOf(AdminSection.OVERVIEW) }
    var showCreateDialog by rememberSaveable { mutableStateOf(false) }

    val extraContractsTotal = contracts.drop(3).sumOf { it.totalAmount }
    val extraContractsPaid = contracts.drop(3).sumOf { it.paidAmount }
    val liveContractValue = 1_480_000 + extraContractsTotal
    val liveCollected = 642_500 + extraContractsPaid

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        val isExpanded = maxWidth >= 840.dp

        if (isExpanded) {
            Row(modifier = Modifier.fillMaxSize()) {
                AdminSidebar(
                    selectedSection = selectedSection,
                    onSelectSection = { section ->
                        if (section == AdminSection.FIELD) {
                            onOpenFieldOps()
                        } else {
                            selectedSection = section
                        }
                    },
                    modifier = Modifier
                        .width(264.dp)
                        .fillMaxHeight()
                )
                AdminMainArea(
                    selectedSection = selectedSection,
                    contracts = contracts,
                    liveContractValue = liveContractValue,
                    liveCollected = liveCollected,
                    isExpanded = true,
                    onSelectSection = { selectedSection = it },
                    onSwitchAccountClick = onSwitchAccountClick,
                    onNewContractClick = { showCreateDialog = true },
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "WEDORA",
                                    style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 1.sp),
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Text(
                                    text = "النظام المركزي للإدارة والمالية",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Champagne
                                )
                            }
                            WedoraCircleIconButton(
                                icon = Icons.Rounded.SwapHoriz,
                                contentDescription = "تبديل الحساب",
                                onClick = onSwitchAccountClick
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AdminSection.entries.forEach { section ->
                                val active = selectedSection == section
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) MaterialTheme.colorScheme.primaryContainer else Charcoal,
                                    border = BorderStroke(1.dp, if (active) Gold else Color.Transparent),
                                    modifier = Modifier
                                        .height(40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            if (section == AdminSection.FIELD) {
                                                onOpenFieldOps()
                                            } else {
                                                selectedSection = section
                                            }
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = section.icon,
                                            contentDescription = null,
                                            tint = if (active) MaterialTheme.colorScheme.onPrimaryContainer else Champagne,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = section.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else Champagne,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(Gold))

                AdminMainArea(
                    selectedSection = selectedSection,
                    contracts = contracts,
                    liveContractValue = liveContractValue,
                    liveCollected = liveCollected,
                    isExpanded = false,
                    onSelectSection = { selectedSection = it },
                    onSwitchAccountClick = onSwitchAccountClick,
                    onNewContractClick = { showCreateDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                )
            }
        }
    }

    if (showCreateDialog) {
        CreateContractDialog(
            onDismiss = { showCreateDialog = false },
            onSave = { client, service, total, paid ->
                onCreateContract(client, service, total, paid)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun AdminSidebar(
    selectedSection: AdminSection,
    onSelectSection: (AdminSection) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "WEDORA",
                            style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 1.5.sp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = "النظام المركزي للإدارة والمالية",
                            style = MaterialTheme.typography.labelSmall,
                            color = Champagne
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        AdminSection.entries.forEach { section ->
                            val active = selectedSection == section
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onSelectSection(section) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = section.icon,
                                        contentDescription = null,
                                        tint = if (active) MaterialTheme.colorScheme.onPrimaryContainer else Champagne,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = section.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else Champagne,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Charcoal,
                    border = BorderStroke(1.dp, Gold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "نطاق التشغيل الحالي",
                            style = MaterialTheme.typography.labelSmall,
                            color = Champagne
                        )
                        Text(
                            text = "كفر الدوار · البحيرة",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
            Box(modifier = Modifier.width(2.dp).fillMaxHeight().background(Gold))
        }
    }
}

@Composable
private fun AdminMainArea(
    selectedSection: AdminSection,
    contracts: List<ContractEntity>,
    liveContractValue: Int,
    liveCollected: Int,
    isExpanded: Boolean,
    onSelectSection: (AdminSection) -> Unit,
    onSwitchAccountClick: () -> Unit,
    onNewContractClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "لوحة الإدارة والنظام المالي",
                            style = if (isExpanded) MaterialTheme.typography.displayLarge else MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "متابعة العقود المركزية، التسويات المالية مع مزودي الخدمة، وحالة الحفلات النشطة.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (isExpanded) {
                        WedoraRoleChip(
                            role = UserRole.MANAGEMENT,
                            onClick = onSwitchAccountClick,
                            borderColor = RoleManagement
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isExpanded) {
                        WedoraRoleChip(
                            role = UserRole.MANAGEMENT,
                            onClick = onSwitchAccountClick,
                            borderColor = RoleManagement
                        )
                    } else {
                        Spacer(modifier = Modifier.size(1.dp))
                    }

                    Button(
                        onClick = onNewContractClick,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("admin_new_contract_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "إنشاء عقد جديد",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)
            }
        }

        // KPI Grid
        item {
            if (isExpanded) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AdminKpiCard("إجمالي قيمة العقود", formatEgp(liveContractValue), "+18% عن الشهر الماضي", StatusCompleted, Modifier.weight(1f))
                    AdminKpiCard("المحصل الفعلي", formatEgp(liveCollected), "من ${31 + contracts.size} عقداً نشطاً", MaterialTheme.colorScheme.onSurfaceVariant, Modifier.weight(1f))
                    AdminKpiCard("تسويات مزودي الخدمة", "215,000 ج.م", "5 دفعات مجدولة هذا الأسبوع", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                    AdminKpiCard("حفلات قيد التنفيذ", "6", "جميع الفرق الميدانية متصلة", MaterialTheme.colorScheme.onSurfaceVariant, Modifier.weight(1f))
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminKpiCard("إجمالي قيمة العقود", formatEgp(liveContractValue), "+18% عن الشهر الماضي", StatusCompleted, Modifier.weight(1f))
                        AdminKpiCard("المحصل الفعلي", formatEgp(liveCollected), "من ${31 + contracts.size} عقداً نشطاً", MaterialTheme.colorScheme.onSurfaceVariant, Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminKpiCard("تسويات مزودي الخدمة", "215,000 ج.م", "5 دفعات مجدولة", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                        AdminKpiCard("حفلات قيد التنفيذ", "6", "الفرق متصلة", MaterialTheme.colorScheme.onSurfaceVariant, Modifier.weight(1f))
                    }
                }
            }
        }

        if (selectedSection == AdminSection.PROVIDERS) {
            item {
                Text(
                    text = "مزودو الخدمة والقاعات المعتمدة",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            items(WedoraSeedData.venues, key = { it.id }) { venue ->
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(venue.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                            Text(venue.fullAddress, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(formatEgp(venue.goldPrice), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        } else {
            // Contracts & Settlements Table / Cards
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "أحدث العقود والتسويات المالية",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f).padding(end = 8.dp)
                            )
                            WedoraMonoCode(code = "KAFR EL DAWWAR · LIVE")
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainer)

                        contracts.forEachIndexed { index, contract ->
                            AdminContractRow(contract = contract)
                            if (index < contracts.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainer)
                            }
                        }
                    }
                }
            }
        }

        if (selectedSection == AdminSection.REPORTS) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, Gold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "ملخص الأداء الشهري",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "معدل تحويل المعاينات إلى عقود موثقة في كفر الدوار وصل إلى 64% خلال ديسمبر 2026 مع رضا عملاء 4.9/5.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun AdminKpiCard(
    label: String,
    value: String,
    trend: String,
    trendColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1
            )
            Text(
                text = trend,
                style = MaterialTheme.typography.bodySmall,
                color = trendColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AdminContractRow(contract: ContractEntity) {
    val (statusLabel, icon, tint) = when (contract.statusId) {
        ContractStatus.EXECUTING.id, ContractStatus.IN_PROGRESS.id -> Triple("قيد التنفيذ", Icons.Rounded.Autorenew, StatusProgress)
        ContractStatus.PENDING.id -> Triple("قيد الانتظار", Icons.Rounded.Schedule, StatusPending)
        else -> Triple("مؤكد", Icons.Rounded.Verified, StatusConfirmed)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            WedoraMonoCode(code = contract.code)
            WedoraStatusPill(label = statusLabel, icon = icon, iconTint = tint)
        }
        Text(
            text = "${contract.clientName} · ${contract.title}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "الإجمالي: ${formatEgp(contract.totalAmount)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "المدفوع: ${formatEgp(contract.paidAmount)}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun CreateContractDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Int, Int) -> Unit
) {
    var clientName by rememberSaveable { mutableStateOf("") }
    var serviceTitle by rememberSaveable { mutableStateOf("قاعة لؤلؤة النيل الملكية") }
    var totalText by rememberSaveable { mutableStateOf("45000") }
    var paidText by rememberSaveable { mutableStateOf("10000") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = "إنشاء عقد جديد",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = clientName,
                    onValueChange = { clientName = it },
                    label = { Text("اسم العميل") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = serviceTitle,
                    onValueChange = { serviceTitle = it },
                    label = { Text("الخدمة أو القاعة") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = totalText,
                    onValueChange = { totalText = it.filter(Char::isDigit) },
                    label = { Text("القيمة الإجمالية (ج.م)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = paidText,
                    onValueChange = { paidText = it.filter(Char::isDigit) },
                    label = { Text("المبلغ المدفوع (ج.م)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val total = totalText.toIntOrNull() ?: 45000
                    val paid = paidText.toIntOrNull() ?: 0
                    val client = clientName.ifBlank { "عميل جديد" }
                    onSave(client, serviceTitle.ifBlank { "قاعة لؤلؤة النيل الملكية" }, total, paid)
                }
            ) {
                Text("حفظ العقد")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}
