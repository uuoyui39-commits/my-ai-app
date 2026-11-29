package com.example.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import com.example.data.local.entity.AnnouncementEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.PlatformViewModel
import java.util.UUID

@Composable
fun AdminAnnouncementsTab(
    viewModel: PlatformViewModel
) {
    val announcements by viewModel.announcements.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }
    var annToDelete by remember { mutableStateOf<AnnouncementEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "إدارة الإعلانات والتوجيهات الوزارية (${announcements.size})",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhite, fontSize = 15.sp)
            )

            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple, contentColor = TextWhite),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("إعلان جديد", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(announcements) { ann ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, if (ann.priority == "HIGH") GoldAccent.copy(alpha = 0.6f) else MidnightBorder, RoundedCornerShape(12.dp)),
                    color = MidnightCard
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (ann.priority == "HIGH") GoldAccent else ElectricBlue)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = ann.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextWhite, fontSize = 13.sp)
                                )
                            }
                            IconButton(onClick = { annToDelete = ann }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(16.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = ann.content,
                            style = MaterialTheme.typography.bodySmall.copy(color = TextLightGrey, fontSize = 11.sp, lineHeight = 16.sp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "بواسطة: ${ann.author} • ${ann.date}",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 9.sp)
                        )
                    }
                }
            }
        }
    }

    // Add Announcement Dialog
    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var content by remember { mutableStateOf("") }
        var isHighPriority by remember { mutableStateOf(false) }

        Dialog(onDismissRequest = { showAddDialog = false }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, RoyalPurple, RoundedCornerShape(16.dp)),
                color = MidnightSurface
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "كتابة ونشر إعلان وتنبيه جديد للطلاب", fontWeight = FontWeight.Bold, color = TextWhite)
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("عنوان التنبيه") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalPurple, focusedTextColor = TextWhite)
                    )

                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        label = { Text("نص الإعلان والتوجيهات") },
                        minLines = 4,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalPurple, focusedTextColor = TextWhite)
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = isHighPriority,
                            onCheckedChange = { isHighPriority = it },
                            colors = CheckboxDefaults.colors(checkedColor = GoldAccent)
                        )
                        Text(text = "إعلان عاجل وهام ذو أولوية مرتفعة", color = TextLightGrey, fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showAddDialog = false }) { Text("إلغاء", color = TextMuted) }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val ann = AnnouncementEntity(
                                    id = "ann_${UUID.randomUUID().toString().take(6)}",
                                    title = title,
                                    content = content,
                                    priority = if (isHighPriority) "HIGH" else "NORMAL",
                                    date = "2026-10-14"
                                )
                                viewModel.saveAnnouncement(ann, isNew = true)
                                showAddDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple, contentColor = TextWhite)
                        ) {
                            Text("نشر الإعلان الآن", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Delete confirmation
    if (annToDelete != null) {
        val target = annToDelete!!
        AlertDialog(
            onDismissRequest = { annToDelete = null },
            title = { Text("تأكيد الحذف", fontWeight = FontWeight.Bold, color = TextWhite) },
            text = { Text("هل أنت متأكد من حذف الإعلان: ${target.title}؟", color = TextLightGrey) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteAnnouncement(target.id)
                        annToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed, contentColor = TextWhite)
                ) { Text("حذف", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { annToDelete = null }) { Text("إلغاء", color = TextMuted) }
            },
            containerColor = MidnightSurface
        )
    }
}
