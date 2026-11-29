package com.example.ui.admin

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.*
import com.example.ui.viewmodel.PlatformViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AdminAuditLogsTab(
    viewModel: PlatformViewModel
) {
    val logs by viewModel.allAuditLogs.collectAsStateWithLifecycle()
    val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Security, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "سجل العمليات والتدقيق الأمني (${logs.size})",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhite, fontSize = 15.sp)
            )
        }
        Text(
            text = "تسجيل هوية المسؤول ووقت ونوع كل عملية إدارية لضمان موثوقية وأمان المنصة",
            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp),
            modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
        )

        if (logs.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "لا توجد عمليات مسجلة حالياً", color = TextMuted)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(logs) { log ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, MidnightBorder, RoundedCornerShape(10.dp)),
                        color = MidnightCard
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = when (log.actionType) {
                                        "GRADE_SUBMISSION" -> GoldAccent.copy(alpha = 0.2f)
                                        "DELETE_CONTENT" -> ErrorRed.copy(alpha = 0.2f)
                                        "CHANGE_ROLE", "CHANGE_USER_STATUS" -> RoyalPurple.copy(alpha = 0.2f)
                                        else -> ElectricBlue.copy(alpha = 0.2f)
                                    },
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = log.actionType,
                                        color = TextWhite,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }

                                Text(
                                    text = dateFormat.format(Date(log.timestamp)),
                                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.sp)
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = log.details,
                                style = MaterialTheme.typography.bodySmall.copy(color = TextLightGrey, fontSize = 12.sp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "المسؤول: ${log.adminName} (${log.entityName} #${log.entityId})",
                                style = MaterialTheme.typography.labelSmall.copy(color = CyanAccent, fontSize = 10.sp)
                            )
                        }
                    }
                }
            }
        }
    }
}
