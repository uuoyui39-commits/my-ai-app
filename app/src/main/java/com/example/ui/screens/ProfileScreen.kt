package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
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
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.FavoriteEntity
import com.example.data.local.entity.TeacherSupportThreadEntity
import com.example.data.local.entity.UserEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.PlatformViewModel
import com.example.ui.viewmodel.ScreenDestination

@Composable
fun ProfileScreen(
    viewModel: PlatformViewModel,
    currentUser: UserEntity?,
    favorites: List<FavoriteEntity>,
    onOpenAuth: () -> Unit
) {
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showNewInquiryDialog by remember { mutableStateOf(false) }
    val userThreads by viewModel.userSupportThreads.collectAsStateWithLifecycle()

    if (currentUser == null) {
        // Guest Visitor State
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MidnightDark)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = null,
                    tint = CyanAccent,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "سجّل دخولك لحفظ درجاتك وملازمك ومتابعة تقدمك",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextLightGrey,
                        fontWeight = FontWeight.Medium
                    )
                )
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onOpenAuth,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = MidnightDark),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("تسجيل الدخول / إنشاء حساب جديد", fontWeight = FontWeight.Bold)
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightDark),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // User Profile Header Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, MidnightBorder, RoundedCornerShape(20.dp)),
                color = MidnightSurface
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    if (currentUser.role == "admin") listOf(RoyalPurple, CyanAccent)
                                    else listOf(ElectricBlue, RoyalPurple)
                                )
                            )
                            .border(2.dp, CyanAccent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = currentUser.fullName.take(1),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = TextWhite,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = currentUser.fullName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = TextWhite,
                            fontSize = 17.sp
                        )
                    )

                    if (currentUser.displayName.isNotBlank()) {
                        Text(
                            text = "اسم الشهرة في لوحة الشرف: ${currentUser.displayName}",
                            style = MaterialTheme.typography.bodySmall.copy(color = GoldAccent, fontSize = 11.sp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Surface(
                        color = if (currentUser.role == "admin") RoyalPurple.copy(alpha = 0.25f) else ElectricBlue.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (currentUser.role == "admin") RoyalPurple else ElectricBlue
                        )
                    ) {
                        Text(
                            text = if (currentUser.role == "admin") "المشرف العام والأستاذ المعتمد" else "طالب مسجل في السادس العلمي",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (currentUser.role == "admin") TextWhite else CyanAccent,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedButton(
                        onClick = { showEditProfileDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanAccent),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CyanAccent)
                    ) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تعديل البيانات وإعدادات الخصوصية", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Account Details Info
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, MidnightBorder, RoundedCornerShape(16.dp)),
                color = MidnightCard
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "البيانات المسجلة والخصوصية",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextWhite,
                            fontSize = 14.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    ProfileInfoRow(label = "البريد الإلكتروني", value = currentUser.email, icon = Icons.Default.Email)
                    ProfileInfoRow(label = "المحافظة", value = currentUser.governorate, icon = Icons.Default.LocationOn)
                    ProfileInfoRow(label = "الصف الدراسي", value = currentUser.grade, icon = Icons.Default.School)
                    ProfileInfoRow(label = "رقم الهاتف", value = currentUser.phoneNumber.ifEmpty { "غير محدد" }, icon = Icons.Default.Phone)
                    ProfileInfoRow(
                        label = "الظهور بلوحة الشرف",
                        value = if (currentUser.showInLeaderboard) "مفعّل (يظهر اسمك أو لقبك للمتفوقين)" else "مخفي بناءً على طلبك",
                        icon = Icons.Default.Visibility
                    )
                }
            }
        }

        // Student Inquiries & Direct Teacher Support (Section 8)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, MidnightBorder, RoundedCornerShape(16.dp)),
                color = MidnightCard
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "تواصل مع الأستاذ أحمد الدهاجي",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextWhite, fontSize = 14.sp)
                            )
                            Text(
                                text = "اطرح أسئلتك الفيزيائية الخاصة وتابع ردود الأستاذ",
                                style = MaterialTheme.typography.bodySmall.copy(color = CyanAccent, fontSize = 11.sp)
                            )
                        }

                        Button(
                            onClick = { showNewInquiryDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = MidnightDark),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("استفسار جديد", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (userThreads.isEmpty()) {
                        Text(
                            text = "لا توجد استفسارات مرسلة بعد. انقر على 'استفسار جديد' لطرح سؤال فيزيائي مباشر على الأستاذ.",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp),
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    } else {
                        userThreads.forEach { thread ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { viewModel.navigateTo(ScreenDestination.SupportChat(thread)) },
                                color = MidnightSurface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, MidnightBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = thread.title,
                                            style = MaterialTheme.typography.titleSmall.copy(color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        )
                                        Text(
                                            text = thread.category,
                                            style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.sp)
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = when (thread.status) {
                                            "ANSWERED" -> SuccessGreen.copy(alpha = 0.2f)
                                            "IN_PROGRESS" -> GoldAccent.copy(alpha = 0.2f)
                                            else -> RoyalPurple.copy(alpha = 0.25f)
                                        }
                                    ) {
                                        Text(
                                            text = when (thread.status) {
                                                "ANSWERED" -> "تمت الإجابة ✓"
                                                "IN_PROGRESS" -> "قيد المتابعة"
                                                else -> "جديد"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = when (thread.status) {
                                                    "ANSWERED" -> SuccessGreen
                                                    "IN_PROGRESS" -> GoldAccent
                                                    else -> CyanAccent
                                                },
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Saved Favorites Section
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, MidnightBorder, RoundedCornerShape(16.dp)),
                color = MidnightCard
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "العناصر والموضوعات المحفوظة في المفضلة",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextWhite,
                                fontSize = 14.sp
                            )
                        )
                        Text(
                            text = "${favorites.size} عناصر",
                            style = MaterialTheme.typography.labelSmall.copy(color = GoldAccent)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (favorites.isEmpty()) {
                        Text(
                            text = "لم تقم بحفظ أي موضوع أو ملزمة في المفضلة بعد. انقر على أيقونة القلب في أي موضوع لحفظه هنا.",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp),
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        favorites.forEach { fav ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (fav.itemType == "TOPIC") Icons.Default.MenuBook else Icons.Default.Description,
                                    contentDescription = null,
                                    tint = CyanAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (fav.itemType == "TOPIC") "موضوع دراسي محفوظ" else "ملزمة وزارية محفوظة",
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextLightGrey, fontSize = 12.sp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Account Switcher / Testing Panel
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, RoyalPurple.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                color = MidnightSurface
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "تبديل وضع المستخدم (للاختبار والمراجعة)",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextWhite,
                            fontSize = 13.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.switchToStudent() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentUser.role == "student") ElectricBlue else MidnightCard,
                                contentColor = if (currentUser.role == "student") MidnightDark else TextLightGrey
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("وضع الطالب (علي)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { viewModel.switchToAdmin() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentUser.role == "admin") RoyalPurple else MidnightCard,
                                contentColor = TextWhite
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("الأستاذ أحمد (مشرف)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Logout Button
        item {
            Button(
                onClick = { viewModel.logout() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ErrorRed.copy(alpha = 0.15f),
                    contentColor = ErrorRed
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, ErrorRed.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Icon(imageVector = Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("تسجيل الخروج من الحساب", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }

    // Modal: Edit Profile Dialog
    if (showEditProfileDialog) {
        EditProfileDialog(
            user = currentUser,
            onDismiss = { showEditProfileDialog = false },
            onSave = { name, phone, gov, alias, showInBoard ->
                viewModel.updateProfile(name, phone, gov) { _, _ -> }
                viewModel.updateLeaderboardPrivacy(alias, showInBoard)
                showEditProfileDialog = false
            }
        )
    }

    // Modal: New Inquiry to Professor
    if (showNewInquiryDialog) {
        var inqTitle by remember { mutableStateOf("") }
        var inqCategory by remember { mutableStateOf("سؤال علمي") }
        var inqMessage by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { showNewInquiryDialog = false }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, CyanAccent, RoundedCornerShape(18.dp)),
                color = MidnightSurface
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "طرح استفسار للأستاذ أحمد الدهاجي",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhite)
                    )
                    Text(
                        text = "سيصل سؤالك مباشرة للمدرس للمراجعة والرد المفصل",
                        style = MaterialTheme.typography.bodySmall.copy(color = CyanAccent, fontSize = 11.sp),
                        modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
                    )

                    OutlinedTextField(
                        value = inqTitle,
                        onValueChange = { inqTitle = it },
                        label = { Text("عنوان السؤال (مثلاً: استفسار حول تجربة فرداي)") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyanAccent, focusedTextColor = TextWhite)
                    )

                    Text("التصنيف:", style = MaterialTheme.typography.labelSmall.copy(color = TextLightGrey, fontSize = 11.sp))
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("سؤال علمي", "استفسار وزاري", "ملاحظة فنية").forEach { cat ->
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (inqCategory == cat) CyanAccent.copy(alpha = 0.25f) else MidnightCard,
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (inqCategory == cat) CyanAccent else MidnightBorder),
                                modifier = Modifier.clickable { inqCategory = cat }
                            ) {
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (inqCategory == cat) CyanAccent else TextMuted,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = inqMessage,
                        onValueChange = { inqMessage = it },
                        label = { Text("نص السؤال أو الاستفسار") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyanAccent, focusedTextColor = TextWhite)
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showNewInquiryDialog = false }) { Text("إلغاء", color = TextMuted) }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (inqTitle.isNotBlank() && inqMessage.isNotBlank()) {
                                    viewModel.startSupportThread(inqTitle, inqCategory, inqMessage) {
                                        showNewInquiryDialog = false
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = MidnightDark)
                        ) {
                            Text("إرسال السؤال الآن", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileInfoRow(
    label: String,
    value: String,
    icon: ImageVector
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 12.sp),
            modifier = Modifier.width(125.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                color = TextWhite,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp
            )
        )
    }
}

@Composable
private fun EditProfileDialog(
    user: UserEntity,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, Boolean) -> Unit
) {
    var name by remember { mutableStateOf(user.fullName) }
    var alias by remember { mutableStateOf(user.displayName) }
    var phone by remember { mutableStateOf(user.phoneNumber) }
    var gov by remember { mutableStateOf(user.governorate) }
    var showInBoard by remember { mutableStateOf(user.showInLeaderboard) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, MidnightBorder, RoundedCornerShape(20.dp)),
            color = MidnightSurface
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(androidx.compose.foundation.rememberScrollState())
            ) {
                Text(
                    text = "تعديل البيانات وإعدادات الخصوصية",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("الاسم الكامل الحقيقي") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricBlue, unfocusedBorderColor = MidnightBorder, focusedTextColor = TextWhite)
                )

                OutlinedTextField(
                    value = alias,
                    onValueChange = { alias = it },
                    label = { Text("اسم الشهرة / اللقب (اختياري للوحة المتفوقين)") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldAccent, unfocusedBorderColor = MidnightBorder, focusedTextColor = TextWhite)
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("رقم الهاتف") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricBlue, unfocusedBorderColor = MidnightBorder, focusedTextColor = TextWhite)
                )

                OutlinedTextField(
                    value = gov,
                    onValueChange = { gov = it },
                    label = { Text("المحافظة") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricBlue, unfocusedBorderColor = MidnightBorder, focusedTextColor = TextWhite)
                )

                // Privacy Switch
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MidnightCard)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "الظهور في لوحة الشرف (أعلى 10)",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        )
                        Text(
                            text = if (showInBoard) "سيظهر اسمك أو لقبك ضمن المتفوقين" else "إخفاء اسمك التزاماً بخصوصيتك",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 9.sp)
                        )
                    }

                    Switch(
                        checked = showInBoard,
                        onCheckedChange = { showInBoard = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = MidnightDark, checkedTrackColor = ElectricBlue)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("إلغاء", color = TextMuted)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSave(name, phone, gov, alias, showInBoard) },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = MidnightDark),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("حفظ التعديلات", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
