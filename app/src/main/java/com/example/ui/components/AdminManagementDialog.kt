package com.example.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.*
import com.example.ui.viewmodel.PlatformViewModel

@Composable
fun AdminManagementDialog(
    viewModel: PlatformViewModel,
    onDismiss: () -> Unit
) {
    var selectedAction by remember { mutableStateOf("FILE") } // "FILE" or "ANNOUNCEMENT"
    
    // File fields
    var fileTitle by remember { mutableStateOf("") }
    var fileDescription by remember { mutableStateOf("") }
    var fileChapterId by remember { mutableStateOf("ch_1") }
    var fileType by remember { mutableStateOf("PDF") }
    var fileSize by remember { mutableStateOf("4.2 MB") }
    var fileContent by remember { mutableStateOf("") }

    // Announcement fields
    var annTitle by remember { mutableStateOf("") }
    var annContent by remember { mutableStateOf("") }
    var annPriority by remember { mutableStateOf("NORMAL") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, RoyalPurple, RoundedCornerShape(20.dp)),
            color = MidnightSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "لوحة إدارة المحتوى • الأستاذ أحمد الدهاجي",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextWhite,
                        fontSize = 16.sp
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Action Switcher
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { selectedAction = "FILE" },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedAction == "FILE") ElectricBlue else MidnightCard,
                            contentColor = if (selectedAction == "FILE") MidnightDark else TextLightGrey
                        ),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("نشر ملزمة / ملف PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { selectedAction = "ANNOUNCEMENT" },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedAction == "ANNOUNCEMENT") RoyalPurple else MidnightCard,
                            contentColor = TextWhite
                        ),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("نشر إعلان وزاري", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (selectedAction == "FILE") {
                    OutlinedTextField(
                        value = fileTitle,
                        onValueChange = { fileTitle = it },
                        label = { Text("عنوان الملزمة / الملف الوزاري") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricBlue,
                            unfocusedBorderColor = MidnightBorder,
                            focusedTextColor = TextWhite
                        )
                    )

                    OutlinedTextField(
                        value = fileDescription,
                        onValueChange = { fileDescription = it },
                        label = { Text("الوصف وملاحظات الأستاذ للطلبة") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricBlue,
                            unfocusedBorderColor = MidnightBorder,
                            focusedTextColor = TextWhite
                        )
                    )

                    OutlinedTextField(
                        value = fileSize,
                        onValueChange = { fileSize = it },
                        label = { Text("حجم الملف (مثال: 5.4 MB)") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricBlue,
                            unfocusedBorderColor = MidnightBorder,
                            focusedTextColor = TextWhite
                        )
                    )

                    OutlinedTextField(
                        value = fileContent,
                        onValueChange = { fileContent = it },
                        label = { Text("محتوى المعاينة السريعة داخل التطبيق") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricBlue,
                            unfocusedBorderColor = MidnightBorder,
                            focusedTextColor = TextWhite
                        )
                    )

                    Button(
                        onClick = {
                            if (fileTitle.isNotBlank()) {
                                viewModel.addStudyFile(
                                    title = fileTitle,
                                    desc = fileDescription,
                                    chapterId = fileChapterId,
                                    type = fileType,
                                    size = fileSize,
                                    content = fileContent.ifEmpty { "معاينة ملزمة $fileTitle معتمدة من الأستاذ أحمد الدهاجي." }
                                )
                                onDismiss()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = MidnightDark),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("حفظ ونشر الملف للطلاب الآن", fontWeight = FontWeight.Bold)
                    }
                } else {
                    OutlinedTextField(
                        value = annTitle,
                        onValueChange = { annTitle = it },
                        label = { Text("عنوان التنبيه أو الإعلان الوزاري") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalPurple,
                            unfocusedBorderColor = MidnightBorder,
                            focusedTextColor = TextWhite
                        )
                    )

                    OutlinedTextField(
                        value = annContent,
                        onValueChange = { annContent = it },
                        label = { Text("نص الإعلان والتوجيهات للطلبة") },
                        minLines = 4,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalPurple,
                            unfocusedBorderColor = MidnightBorder,
                            focusedTextColor = TextWhite
                        )
                    )

                    Button(
                        onClick = {
                            if (annTitle.isNotBlank()) {
                                viewModel.addAnnouncement(
                                    title = annTitle,
                                    content = annContent,
                                    priority = annPriority
                                )
                                onDismiss()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple, contentColor = TextWhite),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("إرسال الإعلان لجميع الطلاب", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                TextButton(onClick = onDismiss) {
                    Text("إلغاء", color = TextMuted)
                }
            }
        }
    }
}
