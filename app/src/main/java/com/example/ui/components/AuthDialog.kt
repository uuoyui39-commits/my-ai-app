package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.*
import com.example.ui.viewmodel.PlatformViewModel

@Composable
fun AuthDialog(
    viewModel: PlatformViewModel,
    initialMode: String = "LOGIN",
    onDismiss: () -> Unit
) {
    var mode by remember { mutableStateOf(initialMode) } // "LOGIN", "REGISTER", "FORGOT"
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var governorate by remember { mutableStateOf("بغداد") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, MidnightBorder, RoundedCornerShape(20.dp)),
            color = MidnightSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Dialog Title
                Text(
                    text = when (mode) {
                        "LOGIN" -> "تسجيل الدخول للمنصة"
                        "REGISTER" -> "إنشاء حساب طالب جديد"
                        else -> "استعادة كلمة المرور"
                    },
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextWhite,
                        fontSize = 18.sp
                    )
                )

                Text(
                    text = "منصة الأستاذ أحمد الدهاجي | فيزياء السادس الإعدادي",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = CyanAccent,
                        fontSize = 12.sp
                    ),
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                )

                // Status messages
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = ErrorRed,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                if (successMessage != null) {
                    Text(
                        text = successMessage!!,
                        color = SuccessGreen,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                // Register Specific: Full Name
                AnimatedVisibility(visible = mode == "REGISTER") {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("الاسم الكامل الثلاثي") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricBlue,
                            unfocusedBorderColor = MidnightBorder,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextLightGrey
                        )
                    )
                }

                // Email
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("البريد الإلكتروني") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricBlue,
                        unfocusedBorderColor = MidnightBorder,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextLightGrey
                    )
                )

                // Password (for Login and Register)
                AnimatedVisibility(visible = mode != "FORGOT") {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("كلمة المرور") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricBlue,
                            unfocusedBorderColor = MidnightBorder,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextLightGrey
                        )
                    )
                }

                // Register Specific: Governorate
                AnimatedVisibility(visible = mode == "REGISTER") {
                    OutlinedTextField(
                        value = governorate,
                        onValueChange = { governorate = it },
                        label = { Text("المحافظة (بغداد، البصرة، نينوى، النجف...)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricBlue,
                            unfocusedBorderColor = MidnightBorder,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextLightGrey
                        )
                    )
                }

                // Action Button
                Button(
                    onClick = {
                        errorMessage = null
                        successMessage = null
                        if (email.isBlank()) {
                            errorMessage = "يرجى إدخال البريد الإلكتروني"
                            return@Button
                        }
                        isLoading = true

                        when (mode) {
                            "LOGIN" -> {
                                viewModel.login(email, password) { success, msg ->
                                    isLoading = false
                                    if (success) onDismiss() else errorMessage = msg
                                }
                            }
                            "REGISTER" -> {
                                if (fullName.isBlank()) {
                                    errorMessage = "يرجى إدخال الاسم الكامل"
                                    isLoading = false
                                    return@Button
                                }
                                viewModel.register(
                                    fullName = fullName,
                                    email = email,
                                    password = password,
                                    governorate = governorate,
                                    grade = "السادس الإعدادي (العلمي)"
                                ) { success, msg ->
                                    isLoading = false
                                    if (success) onDismiss() else errorMessage = msg
                                }
                            }
                            "FORGOT" -> {
                                viewModel.resetPassword(email) { success, msg ->
                                    isLoading = false
                                    if (success) successMessage = msg else errorMessage = msg
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .padding(top = 6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricBlue,
                        contentColor = MidnightDark
                    ),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MidnightDark,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = when (mode) {
                                "LOGIN" -> "تسجيل الدخول"
                                "REGISTER" -> "إنشاء الحساب الآن"
                                else -> "إرسال رابط الاستعادة"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Mode Switchers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (mode == "LOGIN") {
                        TextButton(onClick = { mode = "FORGOT"; errorMessage = null }) {
                            Text("نسيت كلمة المرور؟", color = CyanAccent, fontSize = 12.sp)
                        }
                        TextButton(onClick = { mode = "REGISTER"; errorMessage = null }) {
                            Text("حساب جديد؟ سجّل الآن", color = TextWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        TextButton(onClick = { mode = "LOGIN"; errorMessage = null }) {
                            Text("العودة لتسجيل الدخول", color = CyanAccent, fontSize = 12.sp)
                        }
                    }
                }

                // Quick Demo Accounts Switcher
                Divider(color = MidnightBorder, modifier = Modifier.padding(vertical = 12.dp))
                Text(
                    text = "حسابات تجريبية سريعة:",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 11.sp)
                )
                Row(
                    modifier = Modifier.padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            viewModel.switchToStudent()
                            onDismiss()
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricBlue),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("حساب طالب تجريبي", fontSize = 11.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            viewModel.switchToAdmin()
                            onDismiss()
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalPurple),
                        border = androidx.compose.foundation.BorderStroke(1.dp, RoyalPurple.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("حساب الأستاذ (مشرف)", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
