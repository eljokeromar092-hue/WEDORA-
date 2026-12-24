package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.FieldReportEntity
import com.example.data.FieldTaskEntity
import com.example.data.UserRole
import com.example.ui.components.WedoraBottomBar
import com.example.ui.components.WedoraBrandTopBar
import com.example.ui.components.WedoraMonoCode
import com.example.ui.components.WedoraNavItem
import com.example.ui.components.WedoraStatusPill
import com.example.ui.theme.Champagne
import com.example.ui.theme.Gold
import com.example.ui.theme.RoleField
import com.example.ui.theme.StatusAttention
import com.example.ui.theme.StatusCompleted
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusProgress

private val fieldNavItems = listOf(
    WedoraNavItem("tasks", "مهام اليوم", Icons.Outlined.Checklist, Icons.Rounded.Checklist),
    WedoraNavItem("events", "الحفلات", Icons.Outlined.Event, Icons.Rounded.Event),
    WedoraNavItem("reports", "البلاغات", Icons.Outlined.SupportAgent, Icons.Rounded.SupportAgent),
    WedoraNavItem("account", "حسابي", Icons.Outlined.Person, Icons.Rounded.Person)
)

@Composable
fun FieldOperationsScreen(
    tasks: List<FieldTaskEntity>,
    reports: List<FieldReportEntity>,
    unreadNotificationsCount: Int,
    onToggleTask: (String, Boolean) -> Unit,
    onSubmitReport: (String, String) -> Unit,
    onNotificationsClick: () -> Unit,
    onNavigateAccount: () -> Unit
) {
    BackHandler(onBack = onNavigateAccount)

    var activeNav by rememberSaveable { mutableStateOf("tasks") }
    var showReportDialog by rememberSaveable { mutableStateOf(false) }
    var reportToastVisible by rememberSaveable { mutableStateOf(false) }
    var reportDraft by rememberSaveable { mutableStateOf("") }

    val doneCount = tasks.count { it.isDone }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            WedoraBrandTopBar(
                subtitle = "منسق: كريم طارق · كفر الدوار",
                role = UserRole.FIELD,
                badgeCount = unreadNotificationsCount,
                onRoleClick = onNavigateAccount,
                onNotificationsClick = onNotificationsClick
            )
        },
        bottomBar = {
            WedoraBottomBar(
                items = fieldNavItems,
                selectedId = activeNav,
                activeColor = RoleField,
                onSelect = { id ->
                    if (id == "account") {
                        onNavigateAccount()
                    } else {
                        activeNav = id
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
                // Active Event Navy Card
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primary,
                        border = BorderStroke(1.dp, Gold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                WedoraStatusPill(
                                    label = "جاري التنفيذ الآن",
                                    icon = Icons.Rounded.Autorenew,
                                    iconTint = StatusProgress,
                                    textColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    backgroundColor = MaterialTheme.colorScheme.primaryContainer
                                )
                                WedoraMonoCode(code = "#WD-4088", color = Champagne)
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "حفل زفاف: سارة خالد",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Text(
                                    text = "قاعة لؤلؤة النيل الملكية · 6:00 م — 11:30 م",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Champagne
                                )
                            }

                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                thickness = 1.dp
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "تقدم قائمة التنفيذ",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Champagne
                                )
                                Text(
                                    text = "$doneCount من ${tasks.size} مكتمل",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.testTag("field_progress_label")
                                )
                            }
                        }
                    }
                }

                when (activeNav) {
                    "events" -> {
                        item {
                            Text(
                                text = "الحفلات المسندة هذا الأسبوع",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        item {
                            FieldEventSummaryCard(
                                code = "#WD-4092",
                                title = "معاينة: أحمد محمود",
                                place = "قاعة لؤلؤة النيل · 24 ديسمبر 6:00 م"
                            )
                        }
                        item {
                            FieldEventSummaryCard(
                                code = "#WD-4081",
                                title = "سيشن تصوير: كريم عادل",
                                place = "فيلا الياسمين · 27 ديسمبر 4:30 م"
                            )
                        }
                    }

                    "reports" -> {
                        item {
                            Text(
                                text = "سجل البلاغات الميدانية",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (reports.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "لا توجد بلاغات مسجلة حتى الآن. جميع العمليات تسير وفق الخطة.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                        } else {
                            items(reports, key = { it.id }) { report ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    border = BorderStroke(1.dp, Gold),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            WedoraMonoCode(code = report.eventCode)
                                            Text(
                                                text = report.createdAtLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                        Text(
                                            text = report.message,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        item {
                            Text(
                                text = "قائمة فحص موقع الحفل",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        items(tasks, key = { it.id }) { task ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(
                                    1.dp,
                                    if (task.isDone) MaterialTheme.colorScheme.outlineVariant else Gold
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onToggleTask(task.id, task.isDone) }
                                    .testTag("field_${task.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = if (task.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = if (task.isDone) "مكتمل" else "غير مكتمل",
                                        tint = if (task.isDone) StatusCompleted else StatusPending,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = task.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (task.isDone) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = task.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = { showReportDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Gold),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("field_report_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ReportProblem,
                                        contentDescription = null,
                                        tint = StatusAttention,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.size(8.dp))
                                    Text(
                                        text = "تسجيل ملاحظة ميدانية للإدارة",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }

                                AnimatedVisibility(visible = reportToastVisible) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "تم إرسال إشعار فوري لغرفة العمليات المركزية في WEDORA.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
            }
        }
    }

    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "تسجيل ملاحظة ميدانية",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            text = {
                OutlinedTextField(
                    value = reportDraft,
                    onValueChange = { reportDraft = it },
                    placeholder = { Text("اكتب تفاصيل الملاحظة أو التصعيد لغرفة العمليات...") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val msg = reportDraft.ifBlank { "ملاحظة تشغيلية من موقع حفل سارة خالد #WD-4088." }
                        onSubmitReport("#WD-4088", msg)
                        reportDraft = ""
                        showReportDialog = false
                        reportToastVisible = true
                    }
                ) {
                    Text("إرسال للإدارة")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}

@Composable
private fun FieldEventSummaryCard(
    code: String,
    title: String,
    place: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            WedoraMonoCode(code = code)
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = place,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
