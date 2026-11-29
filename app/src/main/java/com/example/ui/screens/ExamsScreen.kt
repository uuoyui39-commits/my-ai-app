package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.DailyExamEntity
import com.example.data.local.entity.DailyExamSubmissionEntity
import com.example.data.local.entity.ExamEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.PlatformViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class TopStudent(
    val rank: Int,
    val name: String,
    val governorate: String,
    val scoreAverage: Double,
    val points: Int,
    val title: String,
    val badgeColor: Color
)

data class CommunityMessage(
    val id: String,
    val senderName: String,
    val senderRole: String, // "teacher", "student"
    val governorate: String,
    val content: String,
    val time: String,
    val likesCount: Int = 0
)

@Composable
fun ExamsScreen(
    viewModel: PlatformViewModel,
    exams: List<ExamEntity>
) {
    var selectedTab by remember { mutableStateOf("DAILY") } // "DAILY", "LEADERBOARD", "COMMUNITY", "MINISTERIAL"
    val dailyExams by viewModel.activeDailyExams.collectAsStateWithLifecycle()
    val userSubmissions by viewModel.userSubmissions.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    var activeDailyExamForTaking by remember { mutableStateOf<DailyExamEntity?>(null) }
    var activeQuizExam by remember { mutableStateOf<ExamEntity?>(null) }
    var viewSubmissionDetail by remember { mutableStateOf<DailyExamSubmissionEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightDark)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        // Platform Header Banner for Exams
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, MidnightBorder, RoundedCornerShape(16.dp)),
            color = MidnightCard
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(ElectricBlue, RoyalPurple))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AssignmentTurnedIn,
                        contentDescription = null,
                        tint = TextWhite,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "مركز الامتحانات والاختبارات اليومية",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextWhite,
                            fontSize = 15.sp
                        )
                    )
                    Text(
                        text = "امتحانات مؤقتة • رفع إجابات بالصور • تصحيح مباشر • لوحة الشرف",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = CyanAccent,
                            fontSize = 11.sp
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Navigation Tabs for Exams Screen
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                ExamsTabPill(
                    title = "الامتحانات اليومية",
                    icon = Icons.Default.Timer,
                    badgeCount = dailyExams.size,
                    isSelected = selectedTab == "DAILY"
                ) { selectedTab = "DAILY" }
            }
            item {
                ExamsTabPill(
                    title = "لوحة الشرف (أعلى 10)",
                    icon = Icons.Default.EmojiEvents,
                    badgeCount = null,
                    isSelected = selectedTab == "LEADERBOARD"
                ) { selectedTab = "LEADERBOARD" }
            }
            item {
                ExamsTabPill(
                    title = "دردشة ومجتمع الطلاب",
                    icon = Icons.Default.Forum,
                    badgeCount = null,
                    isSelected = selectedTab == "COMMUNITY"
                ) { selectedTab = "COMMUNITY" }
            }
            item {
                ExamsTabPill(
                    title = "الاختبارات الوزارية",
                    icon = Icons.Default.MenuBook,
                    badgeCount = exams.size,
                    isSelected = selectedTab == "MINISTERIAL"
                ) { selectedTab = "MINISTERIAL" }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Content Area by Tab
        when (selectedTab) {
            "DAILY" -> {
                DailyExamsSection(
                    dailyExams = dailyExams,
                    userSubmissions = userSubmissions,
                    onStartExam = { exam ->
                        if (currentUser == null) {
                            viewModel.authDialogMode.value = "LOGIN"
                            viewModel.showAuthDialog.value = true
                        } else {
                            activeDailyExamForTaking = exam
                        }
                    },
                    onViewSubmission = { sub -> viewSubmissionDetail = sub }
                )
            }

            "LEADERBOARD" -> {
                TopStudentsLeaderboardSection()
            }

            "COMMUNITY" -> {
                CommunityChatSection(
                    currentUser = currentUser,
                    onLoginRequested = {
                        viewModel.authDialogMode.value = "LOGIN"
                        viewModel.showAuthDialog.value = true
                    }
                )
            }

            "MINISTERIAL" -> {
                MinisterialExamsSection(
                    exams = exams,
                    onStartQuiz = { exam -> activeQuizExam = exam }
                )
            }
        }
    }

    // Modal: Take Daily Exam Dialog with Countdown and Image Upload
    if (activeDailyExamForTaking != null) {
        DailyExamTakerDialog(
            exam = activeDailyExamForTaking!!,
            onDismiss = { activeDailyExamForTaking = null },
            onSubmitSolution = { images ->
                viewModel.submitDailyExam(
                    examId = activeDailyExamForTaking!!.id,
                    images = images,
                    maxMarks = activeDailyExamForTaking!!.totalMarks
                ) { success, _ ->
                    if (success) {
                        activeDailyExamForTaking = null
                    }
                }
            }
        )
    }

    // Modal: View Submission Feedback & Grade
    if (viewSubmissionDetail != null) {
        SubmissionDetailDialog(
            submission = viewSubmissionDetail!!,
            onDismiss = { viewSubmissionDetail = null }
        )
    }

    // Modal: Interactive Ministerial Quiz
    if (activeQuizExam != null) {
        InteractiveQuizDialog(
            exam = activeQuizExam!!,
            onDismiss = { activeQuizExam = null }
        )
    }
}

@Composable
private fun ExamsTabPill(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    badgeCount: Int?,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .border(
                1.dp,
                if (isSelected) CyanAccent else MidnightBorder,
                RoundedCornerShape(10.dp)
            ),
        color = if (isSelected) ElectricBlue.copy(alpha = 0.2f) else MidnightSurface
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) CyanAccent else TextLightGrey,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (isSelected) TextWhite else TextLightGrey,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 12.sp
                )
            )
            if (badgeCount != null) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isSelected) CyanAccent else MidnightCard)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "$badgeCount",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isSelected) MidnightDark else TextLightGrey,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// SECTION 1: DAILY EXAMS WITH REAL TIME & PHOTO SUBMISSION
// -------------------------------------------------------------------------
@Composable
private fun DailyExamsSection(
    dailyExams: List<DailyExamEntity>,
    userSubmissions: List<DailyExamSubmissionEntity>,
    onStartExam: (DailyExamEntity) -> Unit,
    onViewSubmission: (DailyExamSubmissionEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Active Daily Exams Group
        item {
            Text(
                text = "الامتحانات اليومية المتاحة حالياً",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextWhite,
                    fontSize = 14.sp
                )
            )
            Text(
                text = "تفتح في مواعيد محددة وتحتوي على أسئلة مصورة وتتطلب رفع صور الحل قبل انتهاء المؤقت",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextLightGrey,
                    fontSize = 11.sp
                ),
                modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
            )
        }

        if (dailyExams.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MidnightSurface
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.HourglassEmpty, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("لا توجد امتحانات يومية نشطة في هذا الوقت", color = TextWhite, fontWeight = FontWeight.Bold)
                        Text("يرجى مراجعة إعلانات المنصة لمعرفة مواعيد الامتحانات اليومية القادمة.", color = TextMuted, fontSize = 11.sp)
                    }
                }
            }
        } else {
            items(dailyExams) { exam ->
                val hasSubmitted = userSubmissions.any { it.examId == exam.id }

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
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = exam.title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = TextWhite,
                                        fontSize = 14.sp
                                    )
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = exam.description,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextLightGrey,
                                        fontSize = 11.sp,
                                        lineHeight = 16.sp
                                    )
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(RoyalPurple.copy(alpha = 0.25f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${exam.totalMarks} درجة",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = GoldAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Features Badges
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MidnightSurface
                            ) {
                                Text(
                                    text = "⏱ المدة: ${exam.durationMinutes} دقيقة",
                                    style = MaterialTheme.typography.labelSmall.copy(color = CyanAccent, fontSize = 10.sp),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MidnightSurface
                            ) {
                                Text(
                                    text = "📷 رفع 1-10 صور إجابة",
                                    style = MaterialTheme.typography.labelSmall.copy(color = GoldAccent, fontSize = 10.sp),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MidnightSurface
                            ) {
                                Text(
                                    text = "✍️ تصحيح الأستاذ",
                                    style = MaterialTheme.typography.labelSmall.copy(color = SuccessGreen, fontSize = 10.sp),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (hasSubmitted) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = SuccessGreen.copy(alpha = 0.2f),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        text = "✓ تم تسليم إجابتك بنجاح",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = SuccessGreen,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        ),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            } else {
                                Button(
                                    onClick = { onStartExam(exam) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ElectricBlue,
                                        contentColor = MidnightDark
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("دخول الامتحان والحل الآن", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Student's Submissions and Feedback
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "سجل إجاباتي وتصحيحات الأستاذ أحمد الدهاجي (${userSubmissions.size})",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextWhite,
                    fontSize = 14.sp
                )
            )
            Text(
                text = "راجع درجاتك وملاحظات التصحيح الوزارية الدقيقة التي أرسلها لك الأستاذ",
                style = MaterialTheme.typography.bodySmall.copy(color = TextLightGrey, fontSize = 11.sp),
                modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
            )
        }

        if (userSubmissions.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MidnightSurface
                ) {
                    Text(
                        text = "لم تقدم أي إجابة امتحان يومي حتى الآن. ادخل على الامتحان النشط أعلاه وقم بحل المسألة ورفع الصور.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, textAlign = TextAlign.Center),
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(userSubmissions) { sub ->
                val isGraded = sub.status == "GRADED"
                val dateFormat = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())
                val submissionDate = dateFormat.format(Date(sub.submittedAt))

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .border(
                            1.dp,
                            if (isGraded) SuccessGreen.copy(alpha = 0.5f) else GoldAccent.copy(alpha = 0.4f),
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { onViewSubmission(sub) },
                    color = MidnightCard
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "تسليم الامتحان اليومي",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = TextWhite,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                )
                                Text(
                                    text = "تاريخ التسليم: $submissionDate • ${sub.imageCount} صور إجابة",
                                    style = MaterialTheme.typography.labelSmall.copy(color = TextLightGrey, fontSize = 10.sp)
                                )
                            }

                            if (isGraded) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = SuccessGreen.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = "${sub.grade} / ${sub.maxMarks} درجة",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = GoldAccent,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp
                                        ),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = GoldAccent.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = "⏳ بانتظار التصحيح",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = GoldAccent,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        ),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        if (isGraded && sub.teacherNotes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MidnightSurface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "ملاحظات الأستاذ أحمد الدهاجي:",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = CyanAccent,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    )
                                    Text(
                                        text = sub.teacherNotes,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = TextWhite,
                                            fontSize = 11.sp,
                                            lineHeight = 16.sp
                                        ),
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// SECTION 2: TOP 10 STUDENTS LEADERBOARD (لوحة الشرف)
// -------------------------------------------------------------------------
@Composable
private fun TopStudentsLeaderboardSection() {
    val topStudents = remember {
        listOf(
            TopStudent(1, "فاطمة محمد الزبيدي", "بغداد - الكرخ", 99.4, 1480, "الأول على العراق", Color(0xFFFFD700)),
            TopStudent(2, "علي حيدر الكرخي", "بغداد - الرصافة", 98.2, 1390, "المركز الثاني", Color(0xFFC0C0C0)),
            TopStudent(3, "زينب حسن العامري", "البصرة", 97.8, 1320, "المركز الثالث", Color(0xFFCD7F32)),
            TopStudent(4, "سجاد كرار الموسوي", "النجف الأشرف", 96.5, 1250, "وسام التميز الوزاري", CyanAccent),
            TopStudent(5, "مريم أحمد الجبوري", "أربيل", 96.0, 1210, "متفوق الفيزياء", RoyalPurple),
            TopStudent(6, "حسين علي الربيعي", "بابل", 95.4, 1180, "متفوق الفيزياء", ElectricBlue),
            TopStudent(7, "هدى مصطفى السامرائي", "صلاح الدين", 94.8, 1150, "متفوق الفيزياء", ElectricBlue),
            TopStudent(8, "عمر فاروق الدليمي", "الأنبار", 94.2, 1120, "متفوق الفيزياء", ElectricBlue),
            TopStudent(9, "نور الهدى جاسم", "ذي قار", 93.6, 1090, "متفوق الفيزياء", ElectricBlue),
            TopStudent(10, "عبد الله ليث التميمي", "كركوك", 93.0, 1060, "متفوق الفيزياء", ElectricBlue)
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            // Hero Leaderboard Banner
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, GoldAccent.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                color = MidnightCard
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(GoldAccent.copy(alpha = 0.2f))
                            .border(1.5.dp, GoldAccent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "لوحة الشرف لأبطال فيزياء السادس الإعدادي",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextWhite,
                            fontSize = 15.sp
                        )
                    )

                    Text(
                        text = "تصنيف أعلى 10 طلاب في العراق بناءً على درجات الامتحانات اليومية وسرعة التسليم والحل النموذجي",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextLightGrey,
                            textAlign = TextAlign.Center,
                            fontSize = 11.sp
                        ),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        items(topStudents) { student ->
            val isPodium = student.rank <= 3

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .border(
                        1.dp,
                        if (student.rank == 1) GoldAccent else if (student.rank == 2) Color(0xFFC0C0C0) else if (student.rank == 3) Color(0xFFCD7F32) else MidnightBorder,
                        RoundedCornerShape(14.dp)
                    ),
                color = if (student.rank == 1) MidnightSurface else MidnightCard
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Rank badge
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (isPodium) student.badgeColor.copy(alpha = 0.25f) else MidnightSurface
                            )
                            .border(
                                1.dp,
                                if (isPodium) student.badgeColor else MidnightBorder,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "#${student.rank}",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = if (isPodium) student.badgeColor else TextLightGrey,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = student.name,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = TextWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            )
                            if (student.rank == 1) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Default.Star, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                            }
                        }

                        Text(
                            text = "${student.governorate} • ${student.title}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isPodium) student.badgeColor else CyanAccent,
                                fontSize = 10.sp
                            )
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${student.scoreAverage}%",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = GoldAccent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        )
                        Text(
                            text = "${student.points} نقطة",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// SECTION 3: COMMUNITY CHAT & DISCUSSION
// -------------------------------------------------------------------------
@Composable
private fun CommunityChatSection(
    currentUser: com.example.data.local.entity.UserEntity?,
    onLoginRequested: () -> Unit
) {
    var newMsgText by remember { mutableStateOf("") }
    val messages = remember {
        mutableStateListOf(
            CommunityMessage(
                id = "1",
                senderName = "الأستاذ أحمد الدهاجي",
                senderRole = "teacher",
                governorate = "بغداد",
                content = "أهلاً وسهلاً بجميع طلابنا في عموم محافظات العراق! هذا الفضاء مخصص لمناقشة أصعب الأفكار الوزارية وطرح أي استفسار فيزياء.",
                time = "منذ ساعة",
                likesCount = 42
            ),
            CommunityMessage(
                id = "2",
                senderName = "علي حيدر الكرخي",
                senderRole = "student",
                governorate = "بغداد - الكرخ",
                content = "أستاذنا، هل متوقع يأتي سؤال ربط مختلط في الامتحان الوزاري لهذا العام؟",
                time = "منذ 45 دقيقة",
                likesCount = 12
            ),
            CommunityMessage(
                id = "3",
                senderName = "الأستاذ أحمد الدهاجي",
                senderRole = "teacher",
                governorate = "بغداد",
                content = "نعم يا بطل، الربط المختلط ورد في الدور الأول 2017 والدور التمهيدي 2021، وشرحنا خطة تجزئة الدائرة إلى توالي وتوازي في ملزمة الوزاريات بالصفحة 24.",
                time = "منذ 30 دقيقة",
                likesCount = 38
            ),
            CommunityMessage(
                id = "4",
                senderName = "فاطمة محمد الزبيدي",
                senderRole = "student",
                governorate = "بغداد - الكرخ",
                content = "الامتحان اليومي رقم (1) كان شاملاً جداً وركز على فكرة العازل المجهول k، شكراً جزيلاً أستاذ أحمد على التصحيح السريع!",
                time = "منذ 15 دقيقة",
                likesCount = 19
            )
        )
    }

    val listState = rememberLazyListState()

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MidnightCard
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.People, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "مجتمع فيزياء السادس الإعدادي • دردشة علمية تفاعلية مع الأستاذ",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { msg ->
                val isTeacher = msg.senderRole == "teacher"

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = if (isTeacher) MidnightSurface else MidnightCard,
                    border = if (isTeacher) androidx.compose.foundation.BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)) else androidx.compose.foundation.BorderStroke(1.dp, MidnightBorder)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = msg.senderName,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = if (isTeacher) GoldAccent else CyanAccent,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                if (isTeacher) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = GoldAccent.copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = "مدرّس المادة",
                                            style = MaterialTheme.typography.labelSmall.copy(color = GoldAccent, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "(${msg.governorate})",
                                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.sp)
                                    )
                                }
                            }

                            Text(
                                text = msg.time,
                                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 9.sp)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = msg.content,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextWhite,
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Message Input Row
        if (currentUser == null) {
            Button(
                onClick = onLoginRequested,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = MidnightDark),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("تسجيل الدخول للمشاركة في الدردشة وطرح الأسئلة", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newMsgText,
                    onValueChange = { newMsgText = it },
                    placeholder = { Text("اكتب سؤالك أو مشاركتك في المجتمع...", color = TextMuted, fontSize = 11.sp) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricBlue,
                        unfocusedBorderColor = MidnightBorder,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite
                    ),
                    maxLines = 2
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = {
                        if (newMsgText.isNotBlank()) {
                            messages.add(
                                CommunityMessage(
                                    id = System.currentTimeMillis().toString(),
                                    senderName = currentUser.fullName,
                                    senderRole = currentUser.role,
                                    governorate = currentUser.governorate,
                                    content = newMsgText.trim(),
                                    time = "الآن"
                                )
                            )
                            newMsgText = ""
                        }
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(ElectricBlue),
                    enabled = newMsgText.isNotBlank()
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "إرسال", tint = MidnightDark)
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// SECTION 4: MINISTERIAL MULTIPLE CHOICE QUIZZES
// -------------------------------------------------------------------------
@Composable
private fun MinisterialExamsSection(
    exams: List<ExamEntity>,
    onStartQuiz: (ExamEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(exams) { exam ->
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
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = exam.title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextWhite,
                                    fontSize = 13.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = exam.description,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextLightGrey,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp
                                )
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(RoyalPurple.copy(alpha = 0.25f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${exam.totalMarks} درجة",
                                style = MaterialTheme.typography.labelSmall.copy(color = GoldAccent, fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(text = "⏱ ${exam.durationMinutes} دقيقة", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 11.sp))
                            Text(text = "📝 ${exam.questionCount} أسئلة اختيارية", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 11.sp))
                        }

                        Button(
                            onClick = { onStartQuiz(exam) },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = MidnightDark),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text("بدء الاختبار الآن", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// DIALOG 1: DAILY EXAM TAKER WITH COUNTDOWN TIMER AND IMAGE SOLUTION UPLOADER
// -------------------------------------------------------------------------
@Composable
private fun DailyExamTakerDialog(
    exam: DailyExamEntity,
    onDismiss: () -> Unit,
    onSubmitSolution: (List<String>) -> Unit
) {
    var remainingSeconds by remember { mutableStateOf(exam.durationMinutes * 60) }
    var timerRunning by remember { mutableStateOf(true) }
    val uploadedImages = remember {
        mutableStateListOf(
            "ورقة الإجابة (1) - كتابة المعطيات والقانون الأساسي",
            "ورقة الإجابة (2) - خطوات حل ثابت العزل k والتحقق الرياضي"
        )
    }

    LaunchedEffect(timerRunning) {
        while (timerRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
        }
    }

    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    val timeFormatted = String.format(Locale.US, "%02d:%02d", minutes, seconds)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(20.dp))
                .border(1.5.dp, ElectricBlue, RoundedCornerShape(20.dp)),
            color = MidnightDark
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Top Header with Live Countdown
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "إلغاء", tint = TextLightGrey)
                    }

                    // Live Countdown Badge
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (remainingSeconds < 300) ErrorRed.copy(alpha = 0.25f) else ElectricBlue.copy(alpha = 0.2f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (remainingSeconds < 300) ErrorRed else CyanAccent)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = null,
                                tint = if (remainingSeconds < 300) ErrorRed else CyanAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "المتبقي: $timeFormatted",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (remainingSeconds < 300) ErrorRed else TextWhite,
                                    fontSize = 13.sp
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = exam.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhite, fontSize = 15.sp)
                    )

                    // Instructions Box
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MidnightSurface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MidnightBorder)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "تعليمات الأستاذ أحمد الدهاجي:",
                                style = MaterialTheme.typography.labelSmall.copy(color = GoldAccent, fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = exam.instructions,
                                style = MaterialTheme.typography.bodySmall.copy(color = TextLightGrey, fontSize = 11.sp, lineHeight = 16.sp),
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }

                    // Question Content Box
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MidnightCard,
                        border = androidx.compose.foundation.BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "📄 ورقة الأسئلة المصورة والمسائل",
                                    style = MaterialTheme.typography.titleSmall.copy(color = CyanAccent, fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "الدرجة الكلية: ${exam.totalMarks}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = GoldAccent, fontWeight = FontWeight.Bold)
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "سؤال الامتحان الوزاري اليومي:\nمتسعتان (C1 = 4μF, C2 = 8μF) مربوطتان على التوازي مع بطارية، شُحنت المجموعة بشحنة كلية (Qtotal = 600μC).\nأُدخل لوح من مادة عازلة كهربائياً ثابت عزلها (k) بين صفيحتي المتسعة الأولى (C1) والمجموعة ما زالت متصلة بالمصدر، فازدادت شحنة المجموعة الكلية بمقدار 240μC.\n\nالمطلوب:\n1. ما مقدار ثابت العزل الكهربائي k؟\n2. ما مقدار شحنة كل متسعة قبل وبعد إدخال المادة العازلة؟\n3. احسب الطاقة المختزنة في المجال الكهربائي للمتسعة الثانية بعد إدخال العازل.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextWhite,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }

                    // Upload Answers Section (1 - 10 Images)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MidnightSurface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MidnightBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "📷 رفع صور الحل (${uploadedImages.size} / 10)",
                                    style = MaterialTheme.typography.titleSmall.copy(color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                )

                                if (uploadedImages.size < 10) {
                                    Button(
                                        onClick = {
                                            val nextIndex = uploadedImages.size + 1
                                            uploadedImages.add("ورقة الإجابة ($nextIndex) - التقطت الآن")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple, contentColor = TextWhite),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("إضافة صفحة", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            if (uploadedImages.isEmpty()) {
                                Text(
                                    text = "يجب رفع ورقة واحدة على الأقل بخط واضح لتسليم الامتحان.",
                                    style = MaterialTheme.typography.bodySmall.copy(color = WarningOrange, fontSize = 11.sp)
                                )
                            } else {
                                uploadedImages.forEachIndexed { index, imgDesc ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MidnightCard)
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Image, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = imgDesc,
                                                style = MaterialTheme.typography.bodySmall.copy(color = TextWhite, fontSize = 11.sp)
                                            )
                                        }

                                        IconButton(
                                            onClick = { uploadedImages.removeAt(index) },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "حذف", tint = ErrorRed, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Submit Button
                Button(
                    onClick = {
                        timerRunning = false
                        onSubmitSolution(uploadedImages.toList())
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    enabled = uploadedImages.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = TextWhite),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.CloudUpload, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("إنهاء وتسليم الإجابة للأستاذ أحمد الدهاجي", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// DIALOG 2: VIEW SUBMISSION FEEDBACK AND GRADING DETAIL
// -------------------------------------------------------------------------
@Composable
private fun SubmissionDetailDialog(
    submission: DailyExamSubmissionEntity,
    onDismiss: () -> Unit
) {
    val isGraded = submission.status == "GRADED"

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .border(1.5.dp, if (isGraded) SuccessGreen else GoldAccent, RoundedCornerShape(20.dp)),
            color = MidnightDark
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "تفاصيل إجابة الامتحان",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhite)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "إغلاق", tint = TextLightGrey)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (isGraded) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SuccessGreen.copy(alpha = 0.2f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("الدرجة الوزارية المعتمدة:", style = MaterialTheme.typography.labelSmall.copy(color = SuccessGreen))
                                Text(
                                    "${submission.grade} / ${submission.maxMarks}",
                                    style = MaterialTheme.typography.headlineMedium.copy(color = GoldAccent, fontWeight = FontWeight.ExtraBold)
                                )
                            }
                            Icon(Icons.Default.Verified, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(36.dp))
                        }
                    }

                    if (submission.teacherNotes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "ملاحظات وتوجيهات الأستاذ أحمد الدهاجي:",
                            style = MaterialTheme.typography.labelSmall.copy(color = CyanAccent, fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = submission.teacherNotes,
                            style = MaterialTheme.typography.bodySmall.copy(color = TextWhite, lineHeight = 18.sp),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = GoldAccent.copy(alpha = 0.2f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("⏳ بانتظار تصحيح الأستاذ", style = MaterialTheme.typography.titleSmall.copy(color = GoldAccent, fontWeight = FontWeight.Bold))
                            Text(
                                "تم استلام أوراق الحل الخاصة بك بنجاح، وسيقوم الأستاذ بمراجعة الصور ووضع الدرجة والملاحظات وإرسال إشعار لك فورياً.",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextLightGrey, fontSize = 11.sp),
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = MidnightDark),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("تم", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// DIALOG 3: INTERACTIVE QUIZ DIALOG
// -------------------------------------------------------------------------
@Composable
private fun InteractiveQuizDialog(
    exam: ExamEntity,
    onDismiss: () -> Unit
) {
    val sampleQuestions = listOf(
        QuizQuestion(
            question = "متسعة مشحونة ومفصولة عن المصدر، عند إدخال مادة عازلة كهربائياً ثابت عزلها (k = 2) بين صفيحتيها، ماذا يحصل لسعتها ولفرق الجهد بين الصفيحتين؟",
            options = listOf(
                "تزداد السعة للضعف ويهبط فرق الجهد إلى النصف",
                "تهبط السعة للنصف ويزداد فرق الجهد للضعف",
                "تبقى السعة ثابتة ويزداد فرق الجهد",
                "تزداد السعة ويبقى فرق الجهد ثابتاً"
            ),
            correctIndex = 0,
            explanation = "التعليل: Ck = k · C فتتضاعف السعة، وبما أن المتسعة مفصولة فالشحنة Q ثابتة مما يؤدي لنقصان فرق الجهد ΔVk = ΔV / k."
        ),
        QuizQuestion(
            question = "يُعد قانون لنز في الحث الكهرومغناطيسي تطبيقاً مباشراً لقانون:",
            options = listOf(
                "حفظ الشحنة الكهربائية",
                "حفظ الطاقة",
                "الجاذبية العامة لنيوتن",
                "كولوم في الشحنات"
            ),
            correctIndex = 1,
            explanation = "لأن إنجاز شغل ميكانيكي لتحريك المغناطيس ضد القوة المعرقلة يتحول إلى طاقة كهربائية في الدائرة المقفلة."
        ),
        QuizQuestion(
            question = "في دائرة تيار متناوب متوالية الربط R-L-C، متى تكون الدائرة في حالة رنين كهربائي؟",
            options = listOf(
                "عندما تكون رادة الحث XL أكبر بكثير من رادة السعة XC",
                "عندما تكون الممانعة الكلية Z مساوية تماماً للمقاومة الصرفة R",
                "عندما يكون عامل القدرة يساوي صفراً",
                "عندما يكون التيار في الدائرة أقل ما يمكن"
            ),
            correctIndex = 1,
            explanation = "في حالة الرنين: XL = XC فتكون المحصلة صفراً وتصبح الممانعة الكلية Z = R بأقل قيمة ممكنة والتيار بأكبر قيمة."
        )
    )

    var currentQuestionIdx by remember { mutableStateOf(0) }
    var selectedOptionIdx by remember { mutableStateOf<Int?>(null) }
    var hasAnswered by remember { mutableStateOf(false) }
    var correctAnswersCount by remember { mutableStateOf(0) }
    var isQuizCompleted by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .border(1.5.dp, ElectricBlue, RoundedCornerShape(20.dp)),
            color = MidnightDark
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                if (!isQuizCompleted) {
                    val q = sampleQuestions[currentQuestionIdx]

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "السؤال ${currentQuestionIdx + 1} من ${sampleQuestions.size}",
                            style = MaterialTheme.typography.labelSmall.copy(color = CyanAccent, fontWeight = FontWeight.Bold)
                        )
                        IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "إغلاق", tint = TextLightGrey)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = q.question,
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = TextWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    q.options.forEachIndexed { idx, opt ->
                        val isChosen = selectedOptionIdx == idx
                        val isCorrect = idx == q.correctIndex

                        val borderCol = when {
                            !hasAnswered && isChosen -> ElectricBlue
                            hasAnswered && isCorrect -> SuccessGreen
                            hasAnswered && isChosen -> ErrorRed
                            else -> MidnightBorder
                        }

                        val bgCol = when {
                            !hasAnswered && isChosen -> ElectricBlue.copy(alpha = 0.2f)
                            hasAnswered && isCorrect -> SuccessGreen.copy(alpha = 0.2f)
                            hasAnswered && isChosen -> ErrorRed.copy(alpha = 0.2f)
                            else -> MidnightCard
                        }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, borderCol, RoundedCornerShape(10.dp))
                                .clickable(enabled = !hasAnswered) { selectedOptionIdx = idx },
                            color = bgCol
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${('أ'.code + idx).toChar()})",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (isChosen) CyanAccent else TextLightGrey,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = opt,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextWhite,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp
                                    )
                                )
                            }
                        }
                    }

                    if (hasAnswered) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            color = MidnightSurface
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "💡 التفسير العلمي والوزاري:",
                                    style = MaterialTheme.typography.labelSmall.copy(color = GoldAccent, fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = q.explanation,
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextLightGrey, fontSize = 11.sp, lineHeight = 16.sp),
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        if (!hasAnswered) {
                            Button(
                                onClick = {
                                    if (selectedOptionIdx != null) {
                                        hasAnswered = true
                                        if (selectedOptionIdx == q.correctIndex) {
                                            correctAnswersCount += 1
                                        }
                                    }
                                },
                                enabled = selectedOptionIdx != null,
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = MidnightDark),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("تأكيد الإجابة", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = {
                                    if (currentQuestionIdx < sampleQuestions.size - 1) {
                                        currentQuestionIdx += 1
                                        selectedOptionIdx = null
                                        hasAnswered = false
                                    } else {
                                        isQuizCompleted = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = MidnightDark),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    if (currentQuestionIdx < sampleQuestions.size - 1) "السؤال التالي" else "عرض النتيجة",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                } else {
                    // Result Screen
                    val finalScore = ((correctAnswersCount.toFloat() / sampleQuestions.size) * 100).toInt()

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .clip(CircleShape)
                                .background(SuccessGreen.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(36.dp))
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = if (finalScore >= 80) "ممتاز! أداء وزاري باهر" else "تم إتمام الاختبار بنجاح",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhite)
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "درجتك النهائية: $finalScore من 100",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold, color = CyanAccent)
                        )

                        Text(
                            text = "أجبت بشكل صحيح على $correctAnswersCount من أصل ${sampleQuestions.size} أسئلة.",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextLightGrey),
                            modifier = Modifier.padding(top = 4.dp, bottom = 18.dp)
                        )

                        Button(
                            onClick = onDismiss,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = MidnightDark),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("العودة لقائمة الامتحانات", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
