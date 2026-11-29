package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.StudyFileEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.PlatformViewModel

@Composable
fun FileViewerScreen(
    viewModel: PlatformViewModel,
    file: StudyFileEntity,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var zoomLevel by remember { mutableStateOf(100) }
    var currentPage by remember { mutableStateOf(1) }
    val totalPages = 8

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightDark)
    ) {
        // Viewer Top Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MidnightSurface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع",
                            tint = TextWhite
                        )
                    }
                    Column {
                        Text(
                            text = file.title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextWhite,
                                fontSize = 13.sp
                            ),
                            maxLines = 1
                        )
                        Text(
                            text = "معاينة الملف المعتمد (${file.fileSize})",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = CyanAccent,
                                fontSize = 10.sp
                            )
                        )
                    }
                }

                // Download Button
                IconButton(onClick = { viewModel.downloadStudyFile(file) }) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = "تنزيل",
                        tint = CyanAccent
                    )
                }
            }
        }

        // Zoom and Page Controls Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MidnightCard
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { if (zoomLevel > 80) zoomLevel -= 10 },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(imageVector = Icons.Default.ZoomOut, contentDescription = "تصغير", tint = TextLightGrey)
                    }
                    Text(
                        text = "$zoomLevel%",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextWhite, fontSize = 11.sp),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    IconButton(
                        onClick = { if (zoomLevel < 150) zoomLevel += 10 },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(imageVector = Icons.Default.ZoomIn, contentDescription = "تكبير", tint = TextLightGrey)
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { if (currentPage > 1) currentPage-- },
                        enabled = currentPage > 1,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(imageVector = Icons.Default.NavigateBefore, contentDescription = "الصفحة السابقة", tint = TextLightGrey)
                    }
                    Text(
                        text = "صفحة $currentPage من $totalPages",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextWhite, fontSize = 11.sp)
                    )
                    IconButton(
                        onClick = { if (currentPage < totalPages) currentPage++ },
                        enabled = currentPage < totalPages,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(imageVector = Icons.Default.NavigateNext, contentDescription = "الصفحة التالية", tint = TextLightGrey)
                    }
                }
            }
        }

        // PDF Page Document Canvas
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter
        ) {
            // White Document Page Simulation
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(8.dp)),
                color = Color.White
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    // Document Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "جمهورية العراق - وزارة التربية",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFF334155),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            )
                            Text(
                                text = "منصة الأستاذ أحمد الدهاجي التعليمية",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFF0F172A),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp
                                )
                            )
                        }

                        Surface(
                            color = Color(0xFF0284C7).copy(alpha = 0.15f),
                            shape = RoundedCornerShape(6.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF0284C7))
                        ) {
                            Text(
                                text = "نسخة معتمدة 2026",
                                color = Color(0xFF0284C7),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Divider(color = Color(0xFFE2E8F0), thickness = 1.5.dp, modifier = Modifier.padding(vertical = 12.dp))

                    // Title
                    Text(
                        text = file.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color(0xFF0F172A),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Document Content
                    Text(
                        text = if (file.pdfPreviewContent.isNotBlank()) file.pdfPreviewContent else file.description,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFF1E293B),
                            fontSize = (13 * (zoomLevel / 100f)).sp,
                            lineHeight = (22 * (zoomLevel / 100f)).sp
                        )
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Ministerial Sample Question & Solution in Document
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0xFF93C5FD), RoundedCornerShape(8.dp)),
                        color = Color(0xFFF0F9FF)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "نموذج سؤال وزاري مكرر (دور أول 2024):",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = Color(0xFF0369A1),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "س: متسعة ذات الصفيحتين المتوازيتين سعتها (C = 10 μF) شُحنت بواسطة بطارية فرق جهدها (ΔV = 12 V)، ثم فُصلت عنها. أُدخل لوح عازل بين صفيحتيها هبط فرق الجهد إلى (3 V). احسب: 1. ثابت العزل k. 2. سعة المتسعة بوجود العازل Ck.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color(0xFF0F172A),
                                    fontSize = 11.sp,
                                    lineHeight = 17.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "الحل النموذجي المعتمد:\n1) بما أن المتسعة مفصولة: k = ΔV / ΔVk = 12 / 3 = 4\n2) Ck = k · C = 4 × 10 μF = 40 μF.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color(0xFF047857),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    lineHeight = 17.sp
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Watermark footer
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "إعداد: الأستاذ أحمد الدهاجي",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFF64748B),
                                fontSize = 10.sp
                            )
                        )
                        Text(
                            text = "- صفحة $currentPage -",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFF64748B),
                                fontSize = 10.sp
                            )
                        )
                    }
                }
            }
        }
    }
}
