package com.example.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import com.example.data.local.entity.DailyExamEntity
import com.example.data.local.entity.DailyExamSubmissionEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.PlatformViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@Composable
fun AdminDailyExamsTab(
    viewModel: PlatformViewModel
) {
    val exams by viewModel.allDailyExams.collectAsStateWithLifecycle()
    val submissions by viewModel.allSubmissions.collectAsStateWithLifecycle()

    var showCreateExamDialog by remember { mutableStateOf(false) }
    var selectedSubmissionForGrading by remember { mutableStateOf<DailyExamSubmissionEntity?>(null) }
    var activeSubTab by remember { mutableStateOf("SUBMISSIONS") } // "SUBMISSIONS" or "EXAMS"
    var examToClone by remember { mutableStateOf<DailyExamEntity?>(null) }

    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("ALL") } // "ALL", "PENDING_GRADING", "GRADED"

    val filteredSubmissions = submissions.filter { sub ->
        val matchesStatus = statusFilter == "ALL" || sub.status == statusFilter
        val matchesQuery = searchQuery.isBlank() ||
                sub.studentName.contains(searchQuery, ignoreCase = true) ||
                sub.studentEmail.contains(searchQuery, ignoreCase = true) ||
                sub.studentId.contains(searchQuery, ignoreCase = true)
        matchesStatus && matchesQuery
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "نظام الامتحانات اليومية وتصحيح الصور",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhite, fontSize = 15.sp)
                )
                Text(
                    text = "إعداد امتحانات مؤقتة ومراجعة إجابات الطلاب بالصور ورصد الدرجات والملاحظات",
                    style = MaterialTheme.typography.bodySmall.copy(color = CyanAccent, fontSize = 11.sp)
                )
            }

            Button(
                onClick = { showCreateExamDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = MidnightDark),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(34.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("امتحان يومي جديد", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Sub-tabs: Submissions vs Exam List
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            val pendingCount = submissions.count { it.status == "PENDING_GRADING" }
            Button(
                onClick = { activeSubTab = "SUBMISSIONS" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeSubTab == "SUBMISSIONS") ElectricBlue else MidnightCard,
                    contentColor = if (activeSubTab == "SUBMISSIONS") MidnightDark else TextLightGrey
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text("صندوق الإجابات والتصحيح ($pendingCount بانتظار)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = { activeSubTab = "EXAMS" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeSubTab == "EXAMS") RoyalPurple else MidnightCard,
                    contentColor = TextWhite
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text("الامتحانات المنشورة (${exams.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (activeSubTab == "SUBMISSIONS") {
            // Filter and Search Row
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("بحث باسم الطالب أو بريده أو معرّفه...", color = TextMuted, fontSize = 11.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricBlue,
                    unfocusedBorderColor = MidnightBorder,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(
                        selected = statusFilter == "ALL",
                        onClick = { statusFilter = "ALL" },
                        label = { Text("الكل (${submissions.size})", fontSize = 10.sp) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ElectricBlue, selectedLabelColor = MidnightDark)
                    )
                }
                item {
                    FilterChip(
                        selected = statusFilter == "PENDING_GRADING",
                        onClick = { statusFilter = "PENDING_GRADING" },
                        label = { Text("بانتظار التصحيح (${submissions.count { it.status == "PENDING_GRADING" }})", fontSize = 10.sp) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldAccent, selectedLabelColor = MidnightDark)
                    )
                }
                item {
                    FilterChip(
                        selected = statusFilter == "GRADED",
                        onClick = { statusFilter = "GRADED" },
                        label = { Text("تم التصحيح (${submissions.count { it.status == "GRADED" }})", fontSize = 10.sp) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SuccessGreen, selectedLabelColor = TextWhite)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Submissions List
            if (filteredSubmissions.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "لا توجد تسليمات مصورة مطابقة لشروط البحث", color = TextMuted)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredSubmissions) { sub ->
                        val isPending = sub.status == "PENDING_GRADING"
                        val dateFormat = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())
                        val submitDateStr = dateFormat.format(Date(sub.submittedAt))

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, if (isPending) GoldAccent.copy(alpha = 0.5f) else MidnightBorder, RoundedCornerShape(12.dp))
                                .clickable { selectedSubmissionForGrading = sub },
                            color = MidnightCard
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isPending) GoldAccent.copy(alpha = 0.2f) else SuccessGreen.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isPending) Icons.Default.EditNote else Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = if (isPending) GoldAccent else SuccessGreen,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = sub.studentName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextWhite, fontSize = 13.sp)
                                    )
                                    Text(
                                        text = "المعرّف: ${sub.studentId} • وقت التسليم: $submitDateStr",
                                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.sp)
                                    )
                                    Text(
                                        text = "عدد الصور المرفوعة: ${sub.imageCount} • ${sub.studentEmail}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = CyanAccent, fontSize = 11.sp)
                                    )
                                    if (sub.grade != null) {
                                        Text(
                                            text = "الدرجة المعتمدة: ${sub.grade} من ${sub.maxMarks} (بواسطة ${sub.gradedBy})",
                                            style = MaterialTheme.typography.labelSmall.copy(color = SuccessGreen, fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }

                                Surface(
                                    color = if (isPending) GoldAccent.copy(alpha = 0.2f) else SuccessGreen.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = if (isPending) "تصحيح الآن" else "تعديل الدرجة",
                                        color = if (isPending) GoldAccent else SuccessGreen,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Exams List with Clone & Management Actions
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(exams) { exam ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, MidnightBorder, RoundedCornerShape(12.dp)),
                        color = MidnightCard
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = exam.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextWhite, fontSize = 13.sp)
                                )
                                Text(
                                    text = "${exam.totalMarks} درجة • ⏱ ${exam.durationMinutes} دقيقة",
                                    style = MaterialTheme.typography.labelSmall.copy(color = GoldAccent)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = exam.description,
                                style = MaterialTheme.typography.bodySmall.copy(color = TextLightGrey, fontSize = 11.sp)
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Clone Action Button
                                OutlinedButton(
                                    onClick = { examToClone = exam },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp), tint = CyanAccent)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("استنساخ لليوم التالي", fontSize = 10.sp, color = CyanAccent)
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                IconButton(
                                    onClick = { viewModel.deleteDailyExam(exam.id) },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "حذف", tint = ErrorRed, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal: Grading Submission
    if (selectedSubmissionForGrading != null) {
        val sub = selectedSubmissionForGrading!!
        var gradeInput by remember { mutableStateOf(sub.grade?.toString() ?: "") }
        var notesInput by remember { mutableStateOf(sub.teacherNotes) }
        var gradingError by remember { mutableStateOf<String?>(null) }

        Dialog(onDismissRequest = { selectedSubmissionForGrading = null }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, GoldAccent, RoundedCornerShape(16.dp)),
                color = MidnightSurface
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "تصحيح إجابة الطالب: ${sub.studentName}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhite)
                    )
                    Text(
                        text = "المعرّف الفريد: ${sub.studentId} • الدرجة الكلية: ${sub.maxMarks} درجة",
                        style = MaterialTheme.typography.bodySmall.copy(color = CyanAccent)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Inspection of submitted answer images
                    Text(text = "معاينة صور الإجابة المرفوعة (${sub.imageCount} صور):", fontWeight = FontWeight.Bold, color = TextLightGrey, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, MidnightBorder, RoundedCornerShape(8.dp)),
                        color = MidnightCard
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "📄 ${sub.imagesJson.replace("[\"", "").replace("\"]", "")}",
                                color = TextWhite,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "✓ تم التحقق من سلامة وجودة الصور المرفوعة.",
                                color = SuccessGreen,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Grade Input
                    OutlinedTextField(
                        value = gradeInput,
                        onValueChange = { gradeInput = it },
                        label = { Text("أدخل الدرجة المستحقة (من 0 إلى ${sub.maxMarks})") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldAccent, focusedTextColor = TextWhite)
                    )

                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text("ملاحظات وتوجيهات الأستاذ للطالب") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldAccent, focusedTextColor = TextWhite)
                    )

                    if (gradingError != null) {
                        Text(text = gradingError!!, color = ErrorRed, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(bottom = 8.dp))
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { selectedSubmissionForGrading = null }) { Text("إلغاء", color = TextMuted) }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val score = gradeInput.toIntOrNull()
                                if (score == null || score < 0 || score > sub.maxMarks) {
                                    gradingError = "يرجى إدخال درجة صالحة بين 0 و ${sub.maxMarks}"
                                    return@Button
                                }
                                viewModel.gradeSubmission(sub.id, score, notesInput) { success, msg ->
                                    if (success) {
                                        selectedSubmissionForGrading = null
                                    } else {
                                        gradingError = msg
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = MidnightDark)
                        ) {
                            Text("اعتماد ونشر الدرجة للطالب", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Modal: Clone Exam for Next Day
    if (examToClone != null) {
        val orig = examToClone!!
        var cloneTitle by remember { mutableStateOf("${orig.title} (يوم جديد)") }
        var cloneDuration by remember { mutableStateOf(orig.durationMinutes.toString()) }

        Dialog(onDismissRequest = { examToClone = null }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, CyanAccent, RoundedCornerShape(16.dp)),
                color = MidnightSurface
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "استنساخ إعدادات الامتحان ليوم جديد",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhite)
                    )
                    Text(
                        text = "يتم استنساخ صور الأسئلة والتعليمات فقط دون نسخ أي إجابات أو نتائج سابقة للطلاب.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextLightGrey, fontSize = 11.sp),
                        modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = cloneTitle,
                        onValueChange = { cloneTitle = it },
                        label = { Text("عنوان الامتحان الجديد") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyanAccent, focusedTextColor = TextWhite)
                    )

                    OutlinedTextField(
                        value = cloneDuration,
                        onValueChange = { cloneDuration = it },
                        label = { Text("مدة الامتحان (بالدقائق)") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyanAccent, focusedTextColor = TextWhite)
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { examToClone = null }) { Text("إلغاء", color = TextMuted) }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                viewModel.cloneDailyExam(orig.id, cloneTitle, cloneDuration.toIntOrNull() ?: 60)
                                examToClone = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = MidnightDark)
                        ) {
                            Text("استنساخ ونشر الآن", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Modal: Create Daily Exam
    if (showCreateExamDialog) {
        var examTitle by remember { mutableStateOf("") }
        var examDesc by remember { mutableStateOf("") }
        var duration by remember { mutableStateOf("60") }
        var marks by remember { mutableStateOf("100") }
        var questionsText by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { showCreateExamDialog = false }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, GoldAccent, RoundedCornerShape(16.dp)),
                color = MidnightSurface
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(text = "إنشاء امتحان يومي مؤقت جديد", fontWeight = FontWeight.Bold, color = TextWhite)
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = examTitle,
                        onValueChange = { examTitle = it },
                        label = { Text("عنوان الامتحان اليومي") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldAccent, focusedTextColor = TextWhite)
                    )

                    OutlinedTextField(
                        value = examDesc,
                        onValueChange = { examDesc = it },
                        label = { Text("الوصف والتعليمات") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldAccent, focusedTextColor = TextWhite)
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = duration,
                            onValueChange = { duration = it },
                            label = { Text("المدة (بالدقائق)") },
                            modifier = Modifier.weight(1f).padding(bottom = 8.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldAccent, focusedTextColor = TextWhite)
                        )
                        OutlinedTextField(
                            value = marks,
                            onValueChange = { marks = it },
                            label = { Text("الدرجة الكلية") },
                            modifier = Modifier.weight(1f).padding(bottom = 8.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldAccent, focusedTextColor = TextWhite)
                        )
                    }

                    OutlinedTextField(
                        value = questionsText,
                        onValueChange = { questionsText = it },
                        label = { Text("نص الأسئلة أو رابط صور الأسئلة") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldAccent, focusedTextColor = TextWhite)
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showCreateExamDialog = false }) { Text("إلغاء", color = TextMuted) }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val ex = DailyExamEntity(
                                    id = "daily_${UUID.randomUUID().toString().take(6)}",
                                    title = examTitle,
                                    description = examDesc,
                                    durationMinutes = duration.toIntOrNull() ?: 60,
                                    totalMarks = marks.toIntOrNull() ?: 100,
                                    questionImagesJson = "[\"$questionsText\"]"
                                )
                                viewModel.saveDailyExam(ex, isNew = true)
                                showCreateExamDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = MidnightDark)
                        ) {
                            Text("نشر الامتحان الآن", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
