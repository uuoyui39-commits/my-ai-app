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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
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
import com.example.data.local.entity.TeacherSupportThreadEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.PlatformViewModel

@Composable
fun AdminSupportTab(
    viewModel: PlatformViewModel
) {
    val threads by viewModel.allSupportThreads.collectAsStateWithLifecycle()
    var selectedThread by remember { mutableStateOf<TeacherSupportThreadEntity?>(null) }
    var statusFilter by remember { mutableStateOf("ALL") }

    val filtered = threads.filter {
        statusFilter == "ALL" || it.status == statusFilter
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
    ) {
        Text(
            text = "استفسارات وأسئلة الطلاب للأستاذ (${threads.size})",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhite, fontSize = 15.sp)
        )
        Text(
            text = "متابعة تساؤلات الطلاب العلمية والوزارية والرد المباشر عليها كمعلم للمادة",
            style = MaterialTheme.typography.bodySmall.copy(color = CyanAccent, fontSize = 11.sp),
            modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
        )

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            SupportStatusPill("الكل (${threads.size})", statusFilter == "ALL") { statusFilter = "ALL" }
            SupportStatusPill("جديد", statusFilter == "NEW") { statusFilter = "NEW" }
            SupportStatusPill("قيد المعالجة", statusFilter == "IN_PROGRESS") { statusFilter = "IN_PROGRESS" }
            SupportStatusPill("تمت الإجابة", statusFilter == "ANSWERED") { statusFilter = "ANSWERED" }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "لا توجد استفسارات في هذا التصنيف حالياً", color = TextMuted)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered) { thread ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, MidnightBorder, RoundedCornerShape(12.dp))
                            .clickable {
                                selectedThread = thread
                                viewModel.loadThreadMessages(thread.id)
                            },
                        color = MidnightCard
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(ElectricBlue.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.QuestionAnswer, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(18.dp))
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = thread.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextWhite, fontSize = 13.sp),
                                    maxLines = 1
                                )
                                Text(
                                    text = "الطالب: ${thread.studentName} • ${thread.category}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextLightGrey, fontSize = 11.sp)
                                )
                            }

                            Surface(
                                color = when (thread.status) {
                                    "NEW" -> GoldAccent.copy(alpha = 0.2f)
                                    "ANSWERED" -> SuccessGreen.copy(alpha = 0.2f)
                                    else -> CyanAccent.copy(alpha = 0.2f)
                                },
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = when (thread.status) {
                                        "NEW" -> "جديد"
                                        "ANSWERED" -> "تمت الإجابة"
                                        "CLOSED" -> "مغلق"
                                        else -> "قيد المعالجة"
                                    },
                                    color = when (thread.status) {
                                        "NEW" -> GoldAccent
                                        "ANSWERED" -> SuccessGreen
                                        else -> CyanAccent
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Support Chat Thread Modal
    if (selectedThread != null) {
        val thread = selectedThread!!
        val messages by viewModel.activeThreadMessages.collectAsStateWithLifecycle()
        var replyText by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { selectedThread = null }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, MidnightBorder, RoundedCornerShape(16.dp)),
                color = MidnightSurface
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = thread.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextWhite),
                                maxLines = 1
                            )
                            Text(
                                text = "محادثة مع الطالب: ${thread.studentName}",
                                style = MaterialTheme.typography.labelSmall.copy(color = CyanAccent)
                            )
                        }

                        IconButton(onClick = { selectedThread = null }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = TextLightGrey)
                        }
                    }

                    Divider(color = MidnightBorder, modifier = Modifier.padding(vertical = 8.dp))

                    // Messages List
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(messages) { msg ->
                            val isAdmin = msg.senderRole == "admin"
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (isAdmin) Arrangement.End else Arrangement.Start
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .widthIn(max = 240.dp)
                                        .clip(RoundedCornerShape(10.dp)),
                                    color = if (isAdmin) RoyalPurple.copy(alpha = 0.35f) else MidnightCard
                                ) {
                                    Column(modifier = Modifier.padding(8.dp)) {
                                        Text(
                                            text = if (isAdmin) "الأستاذ أحمد الدهاجي" else msg.senderName,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (isAdmin) CyanAccent else GoldAccent,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 9.sp
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = msg.content,
                                            style = MaterialTheme.typography.bodySmall.copy(color = TextWhite, fontSize = 11.sp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Reply Input
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = replyText,
                            onValueChange = { replyText = it },
                            placeholder = { Text("اكتب رد الأستاذ للطالب هنا...", color = TextMuted, fontSize = 11.sp) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalPurple, focusedTextColor = TextWhite)
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        IconButton(
                            onClick = {
                                if (replyText.isNotBlank()) {
                                    viewModel.sendSupportMessage(thread.id, replyText)
                                    replyText = ""
                                }
                            },
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(RoyalPurple)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "إرسال", tint = TextWhite, modifier = Modifier.size(18.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Status Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { viewModel.updateSupportStatus(thread.id, "CLOSED"); selectedThread = null }) {
                            Text("إغلاق الاستفسار", color = TextMuted, fontSize = 11.sp)
                        }

                        Button(
                            onClick = { viewModel.updateSupportStatus(thread.id, "ANSWERED"); selectedThread = null },
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = TextWhite),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(30.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("تمت الإجابة والاعتماد", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SupportStatusPill(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .border(1.dp, if (isSelected) CyanAccent else MidnightBorder, RoundedCornerShape(10.dp)),
        color = if (isSelected) CyanAccent.copy(alpha = 0.2f) else MidnightSurface
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(color = if (isSelected) CyanAccent else TextLightGrey, fontSize = 10.sp),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
