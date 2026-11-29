package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.entity.AnnouncementEntity
import com.example.data.local.entity.ChapterEntity
import com.example.data.repository.PlatformStats
import com.example.ui.theme.*
import com.example.ui.viewmodel.BottomTab
import com.example.ui.viewmodel.PlatformViewModel
import com.example.ui.viewmodel.ScreenDestination

@Composable
fun HomeScreen(
    viewModel: PlatformViewModel,
    stats: PlatformStats,
    chapters: List<ChapterEntity>,
    announcements: List<AnnouncementEntity>,
    onStartJourney: () -> Unit,
    onOpenLibrary: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightDark),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // 1. HERO SECTION
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
            ) {
                // Background Hero Illustration
                Image(
                    painter = painterResource(id = R.drawable.dahaji_hero_banner),
                    contentDescription = "الخلفية العلمية لمنصة فيزياء السادس الإعدادي",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Dark gradient overlay for extreme text readability
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    MidnightDark.copy(alpha = 0.45f),
                                    MidnightDark.copy(alpha = 0.85f),
                                    MidnightDark
                                )
                            )
                        )
                )

                // Content in Hero
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.Bottom,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Badge
                    Surface(
                        color = MidnightCard.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(20.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CyanAccent.copy(alpha = 0.6f)),
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "المنصة الرسمية المعتمدة لفيزياء السادس العلمي",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }

                    // Main Mandatory Quote
                    Text(
                        text = "«طريقك نحو التفوق في فيزياء السادس الإعدادي يبدأ من هنا»",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = TextWhite,
                            fontSize = 18.sp,
                            lineHeight = 26.sp,
                            textAlign = TextAlign.Center
                        ),
                        modifier = Modifier.padding(bottom = 10.dp)
                    )

                    // Encouraging Description for Ministerial Exams
                    Text(
                        text = "استعد للامتحان الوزاري لعام 2026 بأعلى درجات التمكن مع الأستاذ أحمد الدهاجي، من خلال منهج منظم، ملازم وزارية نموذجية، واختبارات دورية تصنع الفارق في معدلك النهائي.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextLightGrey,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            textAlign = TextAlign.Center
                        ),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onStartJourney,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricBlue,
                                contentColor = MidnightDark
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ابدأ رحلتك الدراسية",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            )
                        }

                        OutlinedButton(
                            onClick = onOpenLibrary,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = TextWhite
                            ),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CyanAccent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = CyanAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "اكتشف المنصة",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            )
                        }
                    }
                }
            }
        }

        // 2. REAL PLATFORM STATS SECTION (Live counts from database)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Text(
                    text = "إحصائيات المنصة الحقيقية",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextWhite,
                        fontSize = 15.sp
                    ),
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatCard(
                        title = "الطلبة المسجلين",
                        value = "${stats.studentCount}",
                        icon = Icons.Default.Group,
                        accentColor = ElectricBlue,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "الفصول الدراسية",
                        value = "${stats.chapterCount}",
                        icon = Icons.Default.LibraryBooks,
                        accentColor = RoyalPurple,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "الموضوعات",
                        value = "${stats.topicCount}",
                        icon = Icons.Default.Topic,
                        accentColor = CyanAccent,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatCard(
                        title = "ملازم وملفات وزارية",
                        value = "${stats.fileCount}",
                        icon = Icons.Default.Description,
                        accentColor = GoldAccent,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "الامتحانات الوزارية",
                        value = "${stats.examCount}",
                        icon = Icons.Default.AssignmentTurnedIn,
                        accentColor = NeonCyan,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. ANNOUNCEMENTS CAROUSEL
        if (announcements.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "تنبيهات وتوجيهات الأستاذ أحمد الدهاجي",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextWhite,
                                fontSize = 15.sp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    announcements.forEach { ann ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    1.dp,
                                    if (ann.priority == "HIGH") GoldAccent.copy(alpha = 0.7f) else MidnightBorder,
                                    RoundedCornerShape(14.dp)
                                ),
                            color = MidnightCard
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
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
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = TextWhite,
                                                fontSize = 13.sp
                                            )
                                        )
                                    }
                                    Text(
                                        text = ann.date,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = TextMuted,
                                            fontSize = 10.sp
                                        )
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = ann.content,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextLightGrey,
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. PLATFORM ADVANTAGES & STUDENT JOURNEY STEPS
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "خريطة طريق الطالب نحو الـ 100 في الفيزياء",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextWhite,
                        fontSize = 15.sp
                    ),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                JourneyStepCard(
                    stepNumber = "1",
                    title = "الفهم المفاهيمي العميق",
                    desc = "شرح علمي دقيق يربط القوانين بالظواهر الفيزيائية الطبيعية، ويزيل التعقيد عن الطالب.",
                    color = ElectricBlue
                )
                JourneyStepCard(
                    stepNumber = "2",
                    title = "الملازم والوزاريات الشاملة",
                    desc = "حلول معتمدة لجميع أسئلة ومسائل الامتحانات الوزارية منذ 2013 مع بيان أخطاء الطلاب الشائعة.",
                    color = RoyalPurple
                )
                JourneyStepCard(
                    stepNumber = "3",
                    title = "الاختبارات الوزارية الدورية",
                    desc = "نماذج امتحانات تحاكي الدفتر الامتحاني الوزاري لتدريب الطالب على إدارة الوقت وثبات الأداء.",
                    color = CyanAccent
                )
                JourneyStepCard(
                    stepNumber = "4",
                    title = "المراجعة المركزة والمساعد الذكي",
                    desc = "تثبيت المعلومات عبر الكبسولات الوزارية والإجابة الفورية عن استفسارات الطالب المعقدة.",
                    color = GoldAccent
                )
            }
        }

        // 5. FREQUENTLY ASKED QUESTIONS (FAQ)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "الأسئلة الشائعة حول المنهج والمنصة",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextWhite,
                        fontSize = 15.sp
                    ),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                FaqExpandableCard(
                    question = "هل تغطي المنصة المنهج المعتمد لعام 2026 كاملاً؟",
                    answer = "نعم، تغطي المنصة فصول فيزياء السادس العلمي الثمانية وفق التكييف الوزاري الأخير المعتمد من وزارة التربية العراقية، مع التركيز على الأسئلة الوزارية الأكثر تكراراً."
                )

                FaqExpandableCard(
                    question = "كيف تساعدني المنصة في ضمان درجة الـ 100؟",
                    answer = "من خلال التدرج من استيعاب الموضوع، ثم دراسة الملازم الوزارية المعتمدة للأستاذ أحمد الدهاجي، وتطبيق الاختبارات الذاتية مع الاطلاع على الملاحظات الذهبية لمراكز الفحص."
                )

                FaqExpandableCard(
                    question = "هل يمكنني معاينة الملازم وتحميلها على هاتفي؟",
                    answer = "بكل تأكيد، تتيح المنصة مكتبة متكاملة لمعاينة ملفات PDF وقراءتها مباشرة داخل التطبيق أو تنزيلها للدراسة في أي وقت."
                )
            }
        }

        // 6. FOOTER
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp),
                color = MidnightSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "منصة الأستاذ أحمد الدهاجي التعليمية",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "فيزياء السادس الإعدادي • بغداد - العراق",
                        style = MaterialTheme.typography.bodySmall.copy(color = CyanAccent)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "جميع الحقوق محفوظة للمنصة © 2026\nسياسة الخصوصية • شروط الاستخدام • تواصل مع الأستاذ",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextMuted,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, MidnightBorder, RoundedCornerShape(14.dp)),
        color = MidnightCard
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = TextWhite,
                    fontSize = 17.sp
                )
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = TextMuted,
                    fontSize = 10.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun JourneyStepCard(
    stepNumber: String,
    title: String,
    desc: String,
    color: Color
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, MidnightBorder, RoundedCornerShape(14.dp)),
        color = MidnightCard
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.2f))
                    .border(1.dp, color, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stepNumber,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = color,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextWhite,
                        fontSize = 13.sp
                    )
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextLightGrey,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                )
            }
        }
    }
}

@Composable
private fun FaqExpandableCard(
    question: String,
    answer: String
) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, MidnightBorder, RoundedCornerShape(12.dp))
            .clickable { expanded = !expanded },
        color = MidnightCard
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = question,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = TextWhite,
                        fontSize = 13.sp
                    ),
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = CyanAccent
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    Divider(color = MidnightBorder, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = answer,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextLightGrey,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    )
                }
            }
        }
    }
}
