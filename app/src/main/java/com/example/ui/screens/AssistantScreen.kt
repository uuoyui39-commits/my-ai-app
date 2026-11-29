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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.PlatformViewModel

data class AssistantMessage(
    val id: String,
    val sender: String, // "USER" or "ASSISTANT"
    val text: String,
    val attachmentDescription: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Composable
fun AssistantScreen(
    viewModel: PlatformViewModel
) {
    var inputText by remember { mutableStateOf("") }
    var attachedImageDesc by remember { mutableStateOf<String?>(null) }
    var isThinking by remember { mutableStateOf(false) }

    val messages = remember {
        mutableStateListOf(
            AssistantMessage(
                id = "1",
                sender = "ASSISTANT",
                text = "مرحباً بك يا بطل السادس العلمي! أنا المساعد الذكي المتخصص في فيزياء السادس الإعدادي، المستند إلى شروحات وملازم الأستاذ أحمد الدهاجي.\n\nيمكنك كتابة أي مسألة أو سؤال وزاري، أو إرفاق صورة للمسألة وسأقوم بحلها معك خطوة بخطوة مع توضيح القوانين والتحويلات."
            )
        )
    }

    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val suggestedQuestions = listOf(
        "حل مسألة متسعات ربط مختلط وزاري",
        "كيف أحسب ثابت العزل k لمجموعة متصلة؟",
        "توضيح القوة الدافعة الحركية motional emf",
        "شروط الرنين الكهربائي في دائرة R-L-C",
        "قانون لنز ولماذا يعد حفظاً للطاقة؟"
    )

    fun handleSend(query: String, attachment: String?) {
        if (query.isBlank() && attachment == null) return

        val userText = if (query.isNotBlank()) query else "يرجى حل هذه المسألة الفيزيائية المرفقة بالصورة خطوة بخطوة."
        messages.add(
            AssistantMessage(
                id = System.currentTimeMillis().toString(),
                sender = "USER",
                text = userText,
                attachmentDescription = attachment ?: ""
            )
        )
        inputText = ""
        attachedImageDesc = null

        // Curated, structured Iraqi 6th Preparatory Physics response with step-by-step rigor
        val response = when {
            attachment != null ->
                """
                🔍 [تحليل صورة المسألة الفيزيائية المستخرجة]
                
                1. المعطيات المستخرجة:
                • السعات: C1 = 4 μF, C2 = 8 μF (ربط توازي)
                • الشحنة الكلية قبل العازل: Qtotal = 600 μC
                • الملاحظة الذهبية: 'المجموعة ما زالت متصلة بالبطارية' -> فرق الجهد الكلي ΔVtotal يبقى ثابتاً!
                • الزيادة في الشحنة بعد العازل: ΔQ = 240 μC -> Qtotal_new = 840 μC
                
                2. القوانين المعتمدة:
                • فرق الجهد قبل العازل: ΔV = Qtotal / Ceq = 600 / (4 + 8) = 50 V
                • السعة المكافئة بعد إدخال العازل: Ceq_new = Qtotal_new / ΔV = 840 / 50 = 16.8 μF
                • وبما أن العازل في C1 فقط: C1_new = Ceq_new - C2 = 16.8 - 8 = 8.8 μF
                
                3. حساب ثابت العزل k:
                k = C1_new / C1 = 8.8 / 4 = 2.2 (مجرّد من الوحدات)
                
                💡 نصيحة الأستاذ أحمد الدهاجي:
                تذكر دائماً أن عبارة 'ما زالت متصلة' تعني ثبوت فرق الجهد ΔV، بينما 'مفصولة' تعني ثبوت الشحنة Q.
                """.trimIndent()

            query.contains("عازل") ->
                """
                📐 [خطة الأستاذ أحمد الدهاجي لحل مسائل العازل]
                
                • الحالة الأولى (المجموعة مفصولة عن المصدر):
                  1. الشحنة الكلية تبقى ثابتة: Qk = Q.
                  2. احسب السعة المكافئة بوجود العازل: Ceq_k = Q / ΔVk.
                  3. طبق قانون الربط (توالي أو توازي) لإيجاد Ck.
                  4. استخرج ثابت العزل: k = Ck / C.
                
                • الحالة الثانية (المجموعة ما زالت متصلة بالمصدر):
                  1. فرق الجهد يبقى ثابتاً: ΔVk = ΔV.
                  2. احسب السعة المكافئة بعد العازل: Ceq_k = Qk / ΔV.
                  3. استخرج Ck ثم احسب k = Ck / C.
                """.trimIndent()

            query.contains("رنين") ->
                """
                ⚡ [خصائص دائرة الرنين الكهربائي R-L-C المتوالية]
                
                وفق منهج فيزياء السادس العلمي (الفصل الثالث):
                1. رادة الحث تساوي رادة السعة: XL = XC -> المحصلة X = 0.
                2. الممانعة الكلية تساوي المقاومة الصرفة فقط: Z = R (بأقل قيمة ممكنة).
                3. تيار الدائرة يكون بأعظم قيمة: I = V / R.
                4. عامل القدرة يساوي واحداً صحيحاً: pf = cos(φ) = 1.
                5. زاوية فرق الطور بين متجه الفولتية ومتجه التيار: φ = 0 (طور واحد).
                6. التردد الرنيني الزاوي: ωr = 1 / √(L · C).
                """.trimIndent()

            query.contains("لنز") || query.contains("الحث") ->
                """
                🧲 [قانون لنز والحث الكهرومغناطيسي - الفصل الثاني]
                
                • نص قانون لنز:
                التيار المحتث في دائرة كهربائية مقفلة يمتلك مجالاً مغناطيسياً محتثاً يعاكس بتأثيره الفيض المغناطيسي المسبب لتوليد هذا التيار.
                
                • الفائدة العلمية والتطبيق:
                1. تحديد اتجاه التيار المحتث في الدائرة.
                2. يُعد تطبيقاً لقانون حفظ الطاقة: لأن إنجاز شغل ميكانيكي للتغلب على القوة المغناطيسية المعرقلة (Fb2) يتحول تماماً إلى طاقة كهربائية في الحمل.
                """.trimIndent()

            query.contains("مختلط") ->
                """
                ⚙️ [طريقة حل مسائل الربط المختلط في الامتحان الوزاري]
                
                1. حدد المتسعات المتصلة على التوالي في نفس الفرع واحسب سعتها المكافئة الجزئية C'.
                2. اجمع الفرع الناتج مع المتسعات المتصلة معه على التوازي لتحصل على C''.
                3. كرر العملية حتى تتقلص الدائرة بالكامل إلى متسعة مكافئة واحدة Ceq.
                4. ارجع بالعكس باستخدام ثبوت الشحنة في التوالي وثبوت فرق الجهد في التوازي لحساب شحنة وجهد كل متسعة.
                """.trimIndent()

            else ->
                """
                أهلاً بك يا بطل! 
                في منهج فيزياء السادس الإعدادي المعتمد من الأستاذ أحمد الدهاجي، نؤكد دائماً على:
                1. كتابة الوحدات الأساسية والتحويلات قبل البدء (m = 10^-3, μ = 10^-6, n = 10^-9, p = 10^-12).
                2. كتابة الصيغة العامة للقانون قبل التعويض لتضمن درجات القانون كاملة في الكنترول الوزاري.
                3. كتابة النتيجة مع الوحدة الفيزيائية الصحيحة (Farad, Volt, Coulomb, Henry, Joule).
                
                اطرح مسألتك أو اضغط على زر الكاميرا أدناه لإرفاق صورة المسألة وسأحلها معك خطوة بخطوة!
                """.trimIndent()
        }

        messages.add(
            AssistantMessage(
                id = (System.currentTimeMillis() + 1).toString(),
                sender = "ASSISTANT",
                text = response
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightDark)
    ) {
        // Assistant Top Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MidnightSurface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(ElectricBlue, RoyalPurple))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = TextWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = "مساعدي الذكي للفيزياء",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextWhite,
                                fontSize = 14.sp
                            )
                        )
                        Text(
                            text = "حل مسائل خطوة بخطوة • تحليل صور المسائل • مستند لملازم الدهاجي",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = CyanAccent,
                                fontSize = 10.sp
                            )
                        )
                    }
                }

                // Clear Chat Action
                IconButton(
                    onClick = {
                        messages.clear()
                        messages.add(
                            AssistantMessage(
                                id = System.currentTimeMillis().toString(),
                                sender = "ASSISTANT",
                                text = "تم بدء جلسة محادثة جديدة. تفضل بطرح سؤالك أو رفع صورة المسألة."
                            )
                        )
                    }
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "جلسة جديدة", tint = TextLightGrey)
                }
            }
        }

        // Suggestions pills
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(suggestedQuestions) { suggestion ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MidnightCard,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MidnightBorder),
                    modifier = Modifier.clickable { handleSend(suggestion, null) }
                ) {
                    Text(
                        text = suggestion,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = CyanAccent,
                            fontSize = 11.sp
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Messages list
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages) { msg ->
                val isMe = msg.sender == "USER"

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (isMe) 16.dp else 4.dp,
                            bottomEnd = if (isMe) 4.dp else 16.dp
                        ),
                        color = if (isMe) ElectricBlue else MidnightCard,
                        border = if (!isMe) androidx.compose.foundation.BorderStroke(1.dp, MidnightBorder) else null,
                        modifier = Modifier.widthIn(max = 310.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            if (msg.attachmentDescription.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MidnightDark.copy(alpha = 0.35f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Image,
                                            contentDescription = null,
                                            tint = if (isMe) MidnightDark else CyanAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = msg.attachmentDescription,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (isMe) MidnightDark else TextWhite,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                            }

                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = if (isMe) MidnightDark else TextWhite,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                    fontWeight = if (isMe) FontWeight.Bold else FontWeight.Normal
                                )
                            )
                        }
                    }
                }
            }
        }

        // Image Attachment Preview Banner if selected
        AnimatedVisibility(visible = attachedImageDesc != null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                color = MidnightSurface,
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CyanAccent)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = attachedImageDesc ?: "",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextWhite, fontSize = 11.sp)
                        )
                    }
                    IconButton(
                        onClick = { attachedImageDesc = null },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "إلغاء المرفق", tint = ErrorRed, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // Bottom Input Row
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding(),
            color = MidnightSurface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Attach image button
                IconButton(
                    onClick = {
                        attachedImageDesc = "صورة المسألة الفيزيائية (الفصل الأول - ربط متسعات)"
                    },
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MidnightCard)
                        .border(1.dp, MidnightBorder, RoundedCornerShape(10.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = "إرفاق صورة مسألة",
                        tint = if (attachedImageDesc != null) GoldAccent else CyanAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            if (attachedImageDesc != null) "اكتب سؤالك أو اطلب حل الصورة..." else "اطرح سؤالك الفيزيائي هنا...",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricBlue,
                        unfocusedBorderColor = MidnightBorder,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite
                    ),
                    maxLines = 3
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = {
                        handleSend(inputText.trim(), attachedImageDesc)
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(ElectricBlue),
                    enabled = inputText.isNotBlank() || attachedImageDesc != null
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "إرسال",
                        tint = MidnightDark
                    )
                }
            }
        }
    }
}
