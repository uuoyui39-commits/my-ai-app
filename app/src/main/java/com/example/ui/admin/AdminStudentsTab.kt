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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.UserEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.PlatformViewModel

@Composable
fun AdminStudentsTab(
    viewModel: PlatformViewModel
) {
    val users by viewModel.allUsers.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("ALL") } // "ALL", "ACTIVE", "DISABLED", "ADMIN"

    var selectedUserForDetail by remember { mutableStateOf<UserEntity?>(null) }
    var userToDelete by remember { mutableStateOf<UserEntity?>(null) }
    var showCsvDialog by remember { mutableStateOf(false) }

    val filteredUsers = users.filter { user ->
        val matchesSearch = searchQuery.isBlank() ||
                user.fullName.contains(searchQuery, ignoreCase = true) ||
                user.email.contains(searchQuery, ignoreCase = true) ||
                user.governorate.contains(searchQuery, ignoreCase = true)

        val matchesStatus = when (statusFilter) {
            "ACTIVE" -> user.isActive
            "DISABLED" -> !user.isActive
            "ADMIN" -> user.role == "admin"
            else -> true
        }
        matchesSearch && matchesStatus
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
    ) {
        // Search & Export Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "إدارة الطلاب والحسابات المسجلة (${users.size})",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextWhite,
                    fontSize = 15.sp
                )
            )

            Button(
                onClick = { showCsvDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = MidnightDark),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("تصدير CSV", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Search Input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("ابحث بالاسم، البريد، أو المحافظة...", color = TextMuted, fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = CyanAccent) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MidnightSurface,
                unfocusedContainerColor = MidnightSurface,
                focusedBorderColor = ElectricBlue,
                unfocusedBorderColor = MidnightBorder,
                focusedTextColor = TextWhite,
                unfocusedTextColor = TextLightGrey
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Filter Pills
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            FilterTabPill("الكل (${users.size})", statusFilter == "ALL") { statusFilter = "ALL" }
            FilterTabPill("النشطون", statusFilter == "ACTIVE") { statusFilter = "ACTIVE" }
            FilterTabPill("المعطّلون", statusFilter == "DISABLED") { statusFilter = "DISABLED" }
            FilterTabPill("المشرفون", statusFilter == "ADMIN") { statusFilter = "ADMIN" }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Users List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filteredUsers) { user ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, MidnightBorder, RoundedCornerShape(12.dp)),
                    color = MidnightCard
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (user.role == "admin") RoyalPurple.copy(alpha = 0.3f) else ElectricBlue.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = user.fullName.take(1),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (user.role == "admin") RoyalPurple else CyanAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = user.fullName,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = TextWhite,
                                        fontSize = 13.sp
                                    )
                                )
                                if (user.role == "admin") {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        color = RoyalPurple.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = "مشرف",
                                            color = RoyalPurple,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "${user.email} • ${user.governorate}",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp)
                            )
                        }

                        // Status Badge
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { viewModel.toggleUserStatus(user.id, user.isActive) },
                            color = if (user.isActive) SuccessGreen.copy(alpha = 0.15f) else ErrorRed.copy(alpha = 0.15f),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (user.isActive) SuccessGreen else ErrorRed
                            )
                        ) {
                            Text(
                                text = if (user.isActive) "مفعّل" else "معطّل",
                                color = if (user.isActive) SuccessGreen else ErrorRed,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        // Details Icon
                        IconButton(onClick = { selectedUserForDetail = user }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Info, contentDescription = "تفاصيل", tint = CyanAccent, modifier = Modifier.size(18.dp))
                        }

                        // Delete Icon (cannot delete main admin)
                        if (user.id != "admin_dahaji") {
                            IconButton(onClick = { userToDelete = user }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Delete, contentDescription = "حذف", tint = ErrorRed, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // User Details Modal
    if (selectedUserForDetail != null) {
        val user = selectedUserForDetail!!
        Dialog(onDismissRequest = { selectedUserForDetail = null }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, MidnightBorder, RoundedCornerShape(16.dp)),
                color = MidnightSurface
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "تفاصيل حساب الطالب",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhite)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "الاسم: ${user.fullName}", color = TextLightGrey, fontSize = 13.sp)
                    Text(text = "البريد: ${user.email}", color = TextLightGrey, fontSize = 13.sp)
                    Text(text = "المحافظة: ${user.governorate}", color = TextLightGrey, fontSize = 13.sp)
                    Text(text = "الصف: ${user.grade}", color = TextLightGrey, fontSize = 13.sp)
                    Text(text = "الهاتف: ${user.phoneNumber.ifEmpty { "غير مسجل" }}", color = TextLightGrey, fontSize = 13.sp)
                    Text(text = "الرتبة: ${if (user.role == "admin") "مشرف عام" else "طالب"}", color = CyanAccent, fontSize = 13.sp)
                    Text(text = "حالة الحساب: ${if (user.isActive) "مفعّل" else "معطّل"}", color = if (user.isActive) SuccessGreen else ErrorRed, fontSize = 13.sp)

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (user.id != "admin_dahaji") {
                            OutlinedButton(
                                onClick = {
                                    viewModel.toggleUserRole(user.id, user.role)
                                    selectedUserForDetail = null
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalPurple),
                                border = androidx.compose.foundation.BorderStroke(1.dp, RoyalPurple)
                            ) {
                                Text(if (user.role == "admin") "سحب صلاحية المشرف" else "ترقية إلى مشرف", fontSize = 11.sp)
                            }
                        }

                        Button(
                            onClick = { selectedUserForDetail = null },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = MidnightDark),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("إغلاق", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Delete Confirmation Dialog
    if (userToDelete != null) {
        val target = userToDelete!!
        AlertDialog(
            onDismissRequest = { userToDelete = null },
            title = { Text("تأكيد حذف الحساب", fontWeight = FontWeight.Bold, color = TextWhite) },
            text = { Text("هل أنت متأكد من حذف حساب الطالب (${target.fullName}) نهائياً؟ سيتم مسح بياناته وسجلاته بالكامل.", color = TextLightGrey) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteUser(target.id)
                        userToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed, contentColor = TextWhite)
                ) {
                    Text("حذف نهائي", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { userToDelete = null }) {
                    Text("إلغاء", color = TextMuted)
                }
            },
            containerColor = MidnightSurface
        )
    }

    // Export CSV Dialog
    if (showCsvDialog) {
        val csv = viewModel.exportStudentsCsv()
        Dialog(onDismissRequest = { showCsvDialog = false }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, CyanAccent, RoundedCornerShape(16.dp)),
                color = MidnightSurface
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "تصدير تقرير الطلاب (CSV)", fontWeight = FontWeight.Bold, color = TextWhite)
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = MidnightCard,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().height(180.dp)
                    ) {
                        Text(
                            text = csv,
                            color = TextLightGrey,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            viewModel.bannerMessage.value = "تم نسخ وتصدير تقرير الطلاب بصيغة CSV بنجاح"
                            showCsvDialog = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = MidnightDark)
                    ) {
                        Text("تم التصدير بنجاح", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterTabPill(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .border(1.dp, if (isSelected) ElectricBlue else MidnightBorder, RoundedCornerShape(12.dp)),
        color = if (isSelected) ElectricBlue.copy(alpha = 0.2f) else MidnightSurface
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) CyanAccent else TextLightGrey,
                fontSize = 10.sp
            ),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
