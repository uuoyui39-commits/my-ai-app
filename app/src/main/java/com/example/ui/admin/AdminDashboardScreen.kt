package com.example.ui.admin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.UserEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.AdminTab
import com.example.ui.viewmodel.BottomTab
import com.example.ui.viewmodel.PlatformViewModel
import com.example.ui.viewmodel.ScreenDestination

@Composable
fun AdminDashboardScreen(
    viewModel: PlatformViewModel,
    currentUser: UserEntity?,
    onExitAdmin: () -> Unit
) {
    // 1. Strict Security Guard: Authentication & Admin Role Enforcement
    if (currentUser == null) {
        // Unauthenticated visitor -> Prompt login
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MidnightDark)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = GoldAccent,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "تسجيل الدخول الإداري مطلوب",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = TextWhite,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "يرجى تسجيل الدخول بحساب المشرف (الأستاذ أحمد الدهاجي) للوصول إلى لوحة الإدارة.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextLightGrey,
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier.padding(top = 6.dp, bottom = 20.dp)
                )
                Button(
                    onClick = {
                        viewModel.authDialogMode.value = "LOGIN"
                        viewModel.showAuthDialog.value = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = MidnightDark),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("تسجيل الدخول الآن", fontWeight = FontWeight.Bold)
                }
            }
        }
        return
    }

    if (currentUser.role != "admin") {
        // Forbidden 403: Regular student blocked from accessing /dashboard
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MidnightDark)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, ErrorRed, RoundedCornerShape(20.dp)),
                color = MidnightSurface
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(ErrorRed.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = ErrorRed,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "غير مصرح لك بالوصول (403)",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "عفواً يا ${currentUser.fullName}، لوحة التحكم والإدارة (/dashboard) مخصصة فقط للأستاذ أحمد الدهاجي والمشرفين المعتمدين. حسابك مسجل برتبة 'طالب'.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextLightGrey,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onExitAdmin,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = MidnightDark),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("العودة للواجهة الرئيسية", fontWeight = FontWeight.Bold)
                        }

                        // Developer test switch button
                        OutlinedButton(
                            onClick = { viewModel.switchToAdmin() },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalPurple),
                            border = androidx.compose.foundation.BorderStroke(1.dp, RoyalPurple),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("التبديل لحساب الأستاذ", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
        return
    }

    // 2. Authenticated Admin Session: Render Complete Dashboard
    val selectedTab by viewModel.selectedAdminTab.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val pendingGradingCount by viewModel.pendingGradingCount.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightDark)
    ) {
        // Admin Top Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MidnightSurface,
            tonalElevation = 6.dp
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onExitAdmin) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "خروج",
                                tint = TextWhite
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "لوحة إدارة المنصة",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = TextWhite,
                                        fontSize = 15.sp
                                    )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    color = RoyalPurple.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(6.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, RoyalPurple)
                                ) {
                                    Text(
                                        text = "/dashboard",
                                        color = CyanAccent,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "المشرف: ${currentUser.fullName}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = CyanAccent,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (pendingGradingCount > 0) {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { viewModel.selectedAdminTab.value = AdminTab.EXAMS },
                                color = GoldAccent.copy(alpha = 0.2f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, GoldAccent)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.HourglassTop, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "$pendingGradingCount بانتظار التصحيح",
                                        color = GoldAccent,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = { viewModel.showNotificationsSheet.value = true },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = TextLightGrey)
                        }
                    }
                }

                Divider(color = MidnightBorder, thickness = 1.dp)

                // Admin Navigation Tabs Bar (Scrollable for Mobile)
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        AdminNavPill("📊 الإحصائيات", selectedTab == AdminTab.OVERVIEW) {
                            viewModel.selectedAdminTab.value = AdminTab.OVERVIEW
                        }
                    }
                    item {
                        AdminNavPill("👥 الطلاب والحسابات", selectedTab == AdminTab.STUDENTS) {
                            viewModel.selectedAdminTab.value = AdminTab.STUDENTS
                        }
                    }
                    item {
                        AdminNavPill("📝 الامتحانات والتصحيح", selectedTab == AdminTab.EXAMS) {
                            viewModel.selectedAdminTab.value = AdminTab.EXAMS
                        }
                    }
                    item {
                        AdminNavPill("📚 المنهج والفصول", selectedTab == AdminTab.CURRICULUM) {
                            viewModel.selectedAdminTab.value = AdminTab.CURRICULUM
                        }
                    }
                    item {
                        AdminNavPill("📁 المكتبة والملازم", selectedTab == AdminTab.FILES) {
                            viewModel.selectedAdminTab.value = AdminTab.FILES
                        }
                    }
                    item {
                        AdminNavPill("📢 الإعلانات", selectedTab == AdminTab.ANNOUNCEMENTS) {
                            viewModel.selectedAdminTab.value = AdminTab.ANNOUNCEMENTS
                        }
                    }
                    item {
                        AdminNavPill("💬 استفسارات الطلاب", selectedTab == AdminTab.SUPPORT) {
                            viewModel.selectedAdminTab.value = AdminTab.SUPPORT
                        }
                    }
                    item {
                        AdminNavPill("⚙️ الإعدادات", selectedTab == AdminTab.SETTINGS) {
                            viewModel.selectedAdminTab.value = AdminTab.SETTINGS
                        }
                    }
                    item {
                        AdminNavPill("🛡️ سجل العمليات", selectedTab == AdminTab.AUDIT_LOGS) {
                            viewModel.selectedAdminTab.value = AdminTab.AUDIT_LOGS
                        }
                    }
                }
            }
        }

        // Active Tab Screen Content
        Box(modifier = Modifier.fillMaxSize().weight(1f)) {
            when (selectedTab) {
                AdminTab.OVERVIEW -> AdminOverviewTab(viewModel = viewModel, stats = stats)
                AdminTab.STUDENTS -> AdminStudentsTab(viewModel = viewModel)
                AdminTab.CURRICULUM -> AdminCurriculumTab(viewModel = viewModel)
                AdminTab.FILES -> AdminFilesTab(viewModel = viewModel)
                AdminTab.ANNOUNCEMENTS -> AdminAnnouncementsTab(viewModel = viewModel)
                AdminTab.SUPPORT -> AdminSupportTab(viewModel = viewModel)
                AdminTab.EXAMS -> AdminDailyExamsTab(viewModel = viewModel)
                AdminTab.SETTINGS -> AdminSettingsTab(viewModel = viewModel)
                AdminTab.AUDIT_LOGS -> AdminAuditLogsTab(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun AdminNavPill(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .border(
                1.dp,
                if (isSelected) ElectricBlue else MidnightBorder,
                RoundedCornerShape(16.dp)
            ),
        color = if (isSelected) ElectricBlue.copy(alpha = 0.2f) else MidnightCard
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) CyanAccent else TextLightGrey,
                fontSize = 11.sp
            ),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
