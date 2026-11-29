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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.ChapterEntity
import com.example.data.local.entity.TopicEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.PlatformViewModel
import java.util.UUID

@Composable
fun AdminCurriculumTab(
    viewModel: PlatformViewModel
) {
    val chapters by viewModel.allChaptersAdmin.collectAsStateWithLifecycle()
    val topics by viewModel.allTopicsAdmin.collectAsStateWithLifecycle()

    var showAddChapterDialog by remember { mutableStateOf(false) }
    var chapterToEdit by remember { mutableStateOf<ChapterEntity?>(null) }
    var chapterToDelete by remember { mutableStateOf<ChapterEntity?>(null) }

    var showAddTopicDialog by remember { mutableStateOf(false) }
    var topicToEdit by remember { mutableStateOf<TopicEntity?>(null) }
    var topicToDelete by remember { mutableStateOf<TopicEntity?>(null) }

    var selectedChapterId by remember { mutableStateOf(chapters.firstOrNull()?.id ?: "ch_1") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
    ) {
        // Top Action Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "إدارة المنهج والفصول والموضوعات",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextWhite,
                    fontSize = 15.sp
                )
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                    onClick = { showAddChapterDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple, contentColor = TextWhite),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("فصل جديد", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { showAddTopicDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = MidnightDark),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("موضوع جديد", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(chapters) { chapter ->
                val chapterTopics = topics.filter { it.chapterId == chapter.id }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, MidnightBorder, RoundedCornerShape(14.dp)),
                    color = MidnightCard
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = chapter.title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = TextWhite,
                                        fontSize = 14.sp
                                    )
                                )
                                Text(
                                    text = "${chapterTopics.size} موضوعات • ${chapter.totalHours} ساعة دراسية",
                                    style = MaterialTheme.typography.bodySmall.copy(color = CyanAccent, fontSize = 11.sp)
                                )
                            }

                            Row {
                                IconButton(onClick = { chapterToEdit = chapter }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Edit, contentDescription = "تعديل", tint = CyanAccent, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { chapterToDelete = chapter }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = "حذف", tint = ErrorRed, modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        // Topics List under chapter
                        if (chapterTopics.isNotEmpty()) {
                            Divider(color = MidnightBorder, modifier = Modifier.padding(vertical = 8.dp))
                            chapterTopics.forEach { topic ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "• ${topic.title}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = TextLightGrey, fontSize = 12.sp),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row {
                                        IconButton(onClick = { topicToEdit = topic }, modifier = Modifier.size(28.dp)) {
                                            Icon(Icons.Default.Edit, contentDescription = null, tint = TextLightGrey, modifier = Modifier.size(14.dp))
                                        }
                                        IconButton(onClick = { topicToDelete = topic }, modifier = Modifier.size(28.dp)) {
                                            Icon(Icons.Default.Delete, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add / Edit Chapter Modal
    if (showAddChapterDialog || chapterToEdit != null) {
        val editing = chapterToEdit
        var numberText by remember { mutableStateOf(editing?.number?.toString() ?: (chapters.size + 1).toString()) }
        var title by remember { mutableStateOf(editing?.title ?: "الفصل ${chapters.size + 1}: ") }
        var desc by remember { mutableStateOf(editing?.description ?: "") }
        var hours by remember { mutableStateOf(editing?.totalHours?.toString() ?: "12") }

        Dialog(onDismissRequest = {
            showAddChapterDialog = false
            chapterToEdit = null
        }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, RoyalPurple, RoundedCornerShape(16.dp)),
                color = MidnightSurface
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (editing != null) "تعديل الفصل الدراسي" else "إضافة فصل جديد للمنهج",
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("عنوان الفصل (مثال: الفصل الأول: المتسعات)") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalPurple, focusedTextColor = TextWhite)
                    )

                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("وصف الفصل ومحتواه") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalPurple, focusedTextColor = TextWhite)
                    )

                    OutlinedTextField(
                        value = hours,
                        onValueChange = { hours = it },
                        label = { Text("عدد الساعات المقدرة") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalPurple, focusedTextColor = TextWhite)
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = {
                            showAddChapterDialog = false
                            chapterToEdit = null
                        }) {
                            Text("إلغاء", color = TextMuted)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val ch = ChapterEntity(
                                    id = editing?.id ?: "ch_${UUID.randomUUID().toString().take(6)}",
                                    number = numberText.toIntOrNull() ?: (chapters.size + 1),
                                    title = title,
                                    description = desc,
                                    orderIndex = numberText.toIntOrNull() ?: (chapters.size + 1),
                                    totalHours = hours.toIntOrNull() ?: 12
                                )
                                viewModel.saveChapter(ch, isNew = editing == null)
                                showAddChapterDialog = false
                                chapterToEdit = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple, contentColor = TextWhite)
                        ) {
                            Text("حفظ الفصل", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Add / Edit Topic Modal
    if (showAddTopicDialog || topicToEdit != null) {
        val editing = topicToEdit
        var targetChapterId by remember { mutableStateOf(editing?.chapterId ?: chapters.firstOrNull()?.id ?: "ch_1") }
        var topicTitle by remember { mutableStateOf(editing?.title ?: "") }
        var summary by remember { mutableStateOf(editing?.summary ?: "") }
        var content by remember { mutableStateOf(editing?.content ?: "") }
        var formulas by remember { mutableStateOf(editing?.keyFormulas ?: "") }
        var notes by remember { mutableStateOf(editing?.ministerialNotes ?: "") }

        Dialog(onDismissRequest = {
            showAddTopicDialog = false
            topicToEdit = null
        }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, ElectricBlue, RoundedCornerShape(16.dp)),
                color = MidnightSurface
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = if (editing != null) "تعديل الموضوع الدراسي" else "إضافة موضوع دراسي جديد",
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = topicTitle,
                        onValueChange = { topicTitle = it },
                        label = { Text("عنوان الموضوع") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricBlue, focusedTextColor = TextWhite)
                    )

                    OutlinedTextField(
                        value = summary,
                        onValueChange = { summary = it },
                        label = { Text("نبذة مختصرة") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricBlue, focusedTextColor = TextWhite)
                    )

                    OutlinedTextField(
                        value = formulas,
                        onValueChange = { formulas = it },
                        label = { Text("العلاقات والصيغ الرياضية") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricBlue, focusedTextColor = TextWhite)
                    )

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("الملاحظات الوزارية الذهبية") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricBlue, focusedTextColor = TextWhite)
                    )

                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        label = { Text("الشرح العلمي الكامل للموضوع") },
                        minLines = 4,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricBlue, focusedTextColor = TextWhite)
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = {
                            showAddTopicDialog = false
                            topicToEdit = null
                        }) {
                            Text("إلغاء", color = TextMuted)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val top = TopicEntity(
                                    id = editing?.id ?: "top_${UUID.randomUUID().toString().take(6)}",
                                    chapterId = targetChapterId,
                                    title = topicTitle,
                                    summary = summary,
                                    content = content,
                                    orderIndex = 1,
                                    keyFormulas = formulas,
                                    ministerialNotes = notes
                                )
                                viewModel.saveTopic(top, isNew = editing == null)
                                showAddTopicDialog = false
                                topicToEdit = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = MidnightDark)
                        ) {
                            Text("حفظ الموضوع", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Delete Chapter Confirmation
    if (chapterToDelete != null) {
        val target = chapterToDelete!!
        AlertDialog(
            onDismissRequest = { chapterToDelete = null },
            title = { Text("تأكيد حذف الفصل", fontWeight = FontWeight.Bold, color = TextWhite) },
            text = { Text("هل أنت متأكد من حذف ${target.title}؟", color = TextLightGrey) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteChapter(target.id)
                        chapterToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed, contentColor = TextWhite)
                ) { Text("حذف", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { chapterToDelete = null }) { Text("إلغاء", color = TextMuted) }
            },
            containerColor = MidnightSurface
        )
    }

    // Delete Topic Confirmation
    if (topicToDelete != null) {
        val target = topicToDelete!!
        AlertDialog(
            onDismissRequest = { topicToDelete = null },
            title = { Text("تأكيد حذف الموضوع", fontWeight = FontWeight.Bold, color = TextWhite) },
            text = { Text("هل أنت متأكد من حذف الموضوع: ${target.title}؟", color = TextLightGrey) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteTopic(target.id)
                        topicToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed, contentColor = TextWhite)
                ) { Text("حذف", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { topicToDelete = null }) { Text("إلغاء", color = TextMuted) }
            },
            containerColor = MidnightSurface
        )
    }
}
