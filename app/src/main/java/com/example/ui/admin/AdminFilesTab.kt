package com.example.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.StudyFileEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.PlatformViewModel
import java.util.UUID

@Composable
fun AdminFilesTab(
    viewModel: PlatformViewModel
) {
    val files by viewModel.allStudyFilesAdmin.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }
    var fileToEdit by remember { mutableStateOf<StudyFileEntity?>(null) }
    var fileToDelete by remember { mutableStateOf<StudyFileEntity?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filtered = files.filter {
        searchQuery.isBlank() || it.title.contains(searchQuery, ignoreCase = true) || it.description.contains(searchQuery, ignoreCase = true)
    }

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
                text = "إدارة ملفات المكتبة والملازم الوزارية (${files.size})",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhite, fontSize = 15.sp)
            )

            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = MidnightDark),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("نشر ملزمة / ملف", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("بحث في الملازم والملفات...", color = TextMuted, fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = CyanAccent) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MidnightSurface,
                unfocusedContainerColor = MidnightSurface,
                focusedBorderColor = ElectricBlue,
                focusedTextColor = TextWhite
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered) { file ->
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
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(ElectricBlue.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(20.dp))
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = file.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextWhite, fontSize = 13.sp),
                                maxLines = 1
                            )
                            Text(
                                text = "${file.fileSize} • 📥 ${file.downloadCount} تنزيل • 👁 ${file.viewCount} معاينة",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp)
                            )
                        }

                        Row {
                            IconButton(onClick = { viewModel.openStudyFile(file) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Visibility, contentDescription = "معاينة", tint = CyanAccent, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { fileToEdit = file }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Edit, contentDescription = "تعديل", tint = TextLightGrey, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { fileToDelete = file }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Delete, contentDescription = "حذف", tint = ErrorRed, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // Add / Edit File Modal
    if (showAddDialog || fileToEdit != null) {
        val editing = fileToEdit
        var title by remember { mutableStateOf(editing?.title ?: "") }
        var desc by remember { mutableStateOf(editing?.description ?: "") }
        var size by remember { mutableStateOf(editing?.fileSize ?: "4.5 MB") }
        var type by remember { mutableStateOf(editing?.fileType ?: "PDF") }
        var content by remember { mutableStateOf(editing?.pdfPreviewContent ?: "") }

        Dialog(onDismissRequest = {
            showAddDialog = false
            fileToEdit = null
        }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, CyanAccent, RoundedCornerShape(16.dp)),
                color = MidnightSurface
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = if (editing != null) "تعديل بيانات الملزمة" else "نشر ملزمة وزارية جديدة",
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("عنوان الملزمة أو الملف") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyanAccent, focusedTextColor = TextWhite)
                    )

                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("الوصف وملاحظات الأستاذ للطلبة") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyanAccent, focusedTextColor = TextWhite)
                    )

                    OutlinedTextField(
                        value = size,
                        onValueChange = { size = it },
                        label = { Text("حجم الملف (مثال: 5.2 MB)") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyanAccent, focusedTextColor = TextWhite)
                    )

                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        label = { Text("محتوى الملزمة للمعاينة السريعة داخل التطبيق") },
                        minLines = 4,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyanAccent, focusedTextColor = TextWhite)
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = {
                            showAddDialog = false
                            fileToEdit = null
                        }) {
                            Text("إلغاء", color = TextMuted)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val f = StudyFileEntity(
                                    id = editing?.id ?: "file_${UUID.randomUUID().toString().take(6)}",
                                    chapterId = editing?.chapterId ?: "ch_1",
                                    title = title,
                                    description = desc,
                                    fileType = type,
                                    fileSize = size,
                                    pdfPreviewContent = content,
                                    downloadCount = editing?.downloadCount ?: 0,
                                    viewCount = editing?.viewCount ?: 0
                                )
                                viewModel.saveStudyFile(f, isNew = editing == null)
                                showAddDialog = false
                                fileToEdit = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = MidnightDark)
                        ) {
                            Text("حفظ ونشر", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Delete Confirmation
    if (fileToDelete != null) {
        val target = fileToDelete!!
        AlertDialog(
            onDismissRequest = { fileToDelete = null },
            title = { Text("تأكيد حذف الملف", fontWeight = FontWeight.Bold, color = TextWhite) },
            text = { Text("هل أنت متأكد من حذف ${target.title} من المكتبة؟", color = TextLightGrey) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteStudyFile(target.id)
                        fileToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed, contentColor = TextWhite)
                ) { Text("حذف", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { fileToDelete = null }) { Text("إلغاء", color = TextMuted) }
            },
            containerColor = MidnightSurface
        )
    }
}
