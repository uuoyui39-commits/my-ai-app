package com.example.ui.admin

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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.*
import com.example.ui.viewmodel.PlatformViewModel

@Composable
fun AdminSettingsTab(
    viewModel: PlatformViewModel
) {
    val settings by viewModel.allSettings.collectAsStateWithLifecycle()

    var platformName by remember { mutableStateOf("منصة الأستاذ أحمد الدهاجي") }
    var phone by remember { mutableStateOf("+964 770 123 4567") }
    var location by remember { mutableStateOf("بغداد - العراق") }
    var examDate by remember { mutableStateOf("2026-06-15") }
    var maxImages by remember { mutableStateOf("10") }
    var defaultDuration by remember { mutableStateOf("60") }

    LaunchedEffect(settings) {
        settings.forEach { s ->
            when (s.key) {
                "platform_name" -> platformName = s.value
                "contact_phone" -> phone = s.value
                "contact_location" -> location = s.value
                "ministerial_exam_date" -> examDate = s.value
                "max_exam_images" -> maxImages = s.value
                "default_exam_duration" -> defaultDuration = s.value
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "إعدادات المنصة المركزية",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhite, fontSize = 15.sp)
        )
        Text(
            text = "تعديل البيانات العامة، موعد الامتحان الوزاري، ومعايير الامتحانات اليومية",
            style = MaterialTheme.typography.bodySmall.copy(color = CyanAccent, fontSize = 11.sp)
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, MidnightBorder, RoundedCornerShape(14.dp)),
            color = MidnightCard
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(text = "البيانات الأساسية والتواصل", fontWeight = FontWeight.Bold, color = TextWhite, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = platformName,
                    onValueChange = { platformName = it },
                    label = { Text("اسم المنصة") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricBlue, focusedTextColor = TextWhite)
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("رقم هاتف الدعم والتواصل") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricBlue, focusedTextColor = TextWhite)
                )

                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("مقر الأكاديمية والمحافظة") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricBlue, focusedTextColor = TextWhite)
                )
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, MidnightBorder, RoundedCornerShape(14.dp)),
            color = MidnightCard
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(text = "معايير الامتحانات اليومية والعد التنازلي الوزاري", fontWeight = FontWeight.Bold, color = TextWhite, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = examDate,
                    onValueChange = { examDate = it },
                    label = { Text("التاريخ المستهدف للامتحان الوزاري (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyanAccent, focusedTextColor = TextWhite)
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = maxImages,
                        onValueChange = { maxImages = it },
                        label = { Text("الحد الأقصى لصور التسليم") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyanAccent, focusedTextColor = TextWhite)
                    )
                    OutlinedTextField(
                        value = defaultDuration,
                        onValueChange = { defaultDuration = it },
                        label = { Text("المدة الافتراضية (دقيقة)") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyanAccent, focusedTextColor = TextWhite)
                    )
                }
            }
        }

        Button(
            onClick = {
                viewModel.saveSetting("platform_name", platformName)
                viewModel.saveSetting("contact_phone", phone)
                viewModel.saveSetting("contact_location", location)
                viewModel.saveSetting("ministerial_exam_date", examDate)
                viewModel.saveSetting("max_exam_images", maxImages)
                viewModel.saveSetting("default_exam_duration", defaultDuration)
            },
            modifier = Modifier.fillMaxWidth().height(46.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = MidnightDark),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text("حفظ التغييرات في قاعدة البيانات", fontWeight = FontWeight.Bold)
        }
    }
}
