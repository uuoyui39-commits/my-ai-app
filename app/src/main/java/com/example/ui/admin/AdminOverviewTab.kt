package com.example.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.repository.PlatformStats
import com.example.ui.theme.*
import com.example.ui.viewmodel.AdminTab
import com.example.ui.viewmodel.PlatformViewModel

@Composable
fun AdminOverviewTab(
    viewModel: PlatformViewModel,
    stats: PlatformStats
) {
    val users by viewModel.allUsers.collectAsStateWithLifecycle()
    val submissions by viewModel.allSubmissions.collectAsStateWithLifecycle()
    val auditLogs by viewModel.allAuditLogs.collectAsStateWithLifecycle()
    val pendingCount by viewModel.pendingGradingCount.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Welcome and Quick Alerts
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, MidnightBorder, RoundedCornerShape(16.dp)),
                color = MidnightSurface
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "مرحباً بك في لوحة الإدارة المركزية للأستاذ أحمد الدهاجي",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextWhite,
                            fontSize = 15.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "إحصائيات المنصة الحية، إدارة الطلاب، الامتحانات اليومية وتصحيح الإجابات بالصور.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextLightGrey, fontSize = 12.sp)
                    )

                    if (pendingCount > 0) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { viewModel.selectedAdminTab.value = AdminTab.EXAMS },
                            color = GoldAccent.copy(alpha = 0.15f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, GoldAccent)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.PendingActions, contentDescription = null, tint = GoldAccent)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "يوجد $pendingCount إجابات امتحانات يومية بانتظار تصحيحك اليدوي واعتماد الدرجات.",
                                    style = MaterialTheme.typography.bodySmall.copy(color = GoldAccent, fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live Statistics Grid
        item {
            Column {
                Text(
                    text = "الإحصائيات الحقيقية لقاعدة البيانات",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    ),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdminMetricCard("إجمالي الطلبة", "${stats.studentCount}", Icons.Default.People, ElectricBlue, Modifier.weight(1f))
                    AdminMetricCard("الطلبة النشطين", "${stats.activeStudentCount}", Icons.Default.CheckCircle, SuccessGreen, Modifier.weight(1f))
                    AdminMetricCard("الفصول الدراسية", "${stats.chapterCount}", Icons.Default.LibraryBooks, RoyalPurple, Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdminMetricCard("الموضوعات", "${stats.topicCount}", Icons.Default.Topic, CyanAccent, Modifier.weight(1f))
                    AdminMetricCard("ملازم وملفات", "${stats.fileCount}", Icons.Default.Description, GoldAccent, Modifier.weight(1f))
                    AdminMetricCard("بانتظار التصحيح", "$pendingCount", Icons.Default.HourglassBottom, if (pendingCount > 0) WarningOrange else TextMuted, Modifier.weight(1f))
                }
            }
        }

        // Quick Administrative Actions
        item {
            Column {
                Text(
                    text = "إجراءات إدارية سريعة",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    ),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionTile("إدارة الطلاب", Icons.Default.People, ElectricBlue, Modifier.weight(1f)) {
                        viewModel.selectedAdminTab.value = AdminTab.STUDENTS
                    }
                    QuickActionTile("تصحيح الامتحانات", Icons.Default.EditNote, GoldAccent, Modifier.weight(1f)) {
                        viewModel.selectedAdminTab.value = AdminTab.EXAMS
                    }
                    QuickActionTile("نشر ملزمة جديدة", Icons.Default.UploadFile, CyanAccent, Modifier.weight(1f)) {
                        viewModel.selectedAdminTab.value = AdminTab.FILES
                    }
                    QuickActionTile("إعلان وزاري", Icons.Default.Campaign, RoyalPurple, Modifier.weight(1f)) {
                        viewModel.selectedAdminTab.value = AdminTab.ANNOUNCEMENTS
                    }
                }
            }
        }

        // Recent Registered Students
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, MidnightBorder, RoundedCornerShape(16.dp)),
                color = MidnightCard
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "أحدث الطلاب المسجلين",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )
                        )
                        TextButton(onClick = { viewModel.selectedAdminTab.value = AdminTab.STUDENTS }) {
                            Text("عرض الكل", color = CyanAccent, fontSize = 11.sp)
                        }
                    }

                    users.take(3).forEach { user ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(ElectricBlue.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = user.fullName.take(1),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = CyanAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = user.fullName,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = TextWhite,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                    Text(
                                        text = "${user.email} • ${user.governorate}",
                                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.sp)
                                    )
                                }
                            }

                            Surface(
                                color = if (user.isActive) SuccessGreen.copy(alpha = 0.2f) else ErrorRed.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = if (user.isActive) "مفعّل" else "معطّل",
                                    color = if (user.isActive) SuccessGreen else ErrorRed,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent Audit Logs
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, MidnightBorder, RoundedCornerShape(16.dp)),
                color = MidnightCard
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "آخر العمليات الإدارية المسجلة",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        ),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    auditLogs.take(4).forEach { log ->
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Text(
                                text = "• ${log.details}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextLightGrey,
                                    fontSize = 11.sp
                                )
                            )
                            Text(
                                text = "بواسطة: ${log.adminName}",
                                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 9.sp)
                            )
                            Divider(color = MidnightBorder.copy(alpha = 0.5f), modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminMetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, MidnightBorder, RoundedCornerShape(12.dp)),
        color = MidnightCard
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = TextWhite,
                    fontSize = 16.sp
                )
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
        color = MidnightSurface
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = color, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(color = TextWhite, fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
