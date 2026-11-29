package com.example.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.ChapterEntity
import com.example.data.local.entity.FavoriteEntity
import com.example.data.local.entity.StudyFileEntity
import com.example.data.local.entity.UserEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.PlatformViewModel

@Composable
fun LibraryScreen(
    viewModel: PlatformViewModel,
    currentUser: UserEntity?,
    chapters: List<ChapterEntity>,
    files: List<StudyFileEntity>,
    userFavorites: List<FavoriteEntity>,
    onOpenFile: (StudyFileEntity) -> Unit
) {
    var selectedType by remember { mutableStateOf("ALL") } // "ALL", "PDF", "MINISTERIAL", "SUMMARY"
    var selectedChapterId by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredFiles = files.filter { file ->
        val matchesType = selectedType == "ALL" || file.fileType == selectedType
        val matchesChapter = selectedChapterId == null || file.chapterId == selectedChapterId
        val matchesSearch = searchQuery.isBlank() ||
                file.title.contains(searchQuery, ignoreCase = true) ||
                file.description.contains(searchQuery, ignoreCase = true)
        matchesType && matchesChapter && matchesSearch
    }

    Scaffold(
        floatingActionButton = {
            if (currentUser?.role == "admin") {
                FloatingActionButton(
                    onClick = { viewModel.showAdminDialog.value = true },
                    containerColor = RoyalPurple,
                    contentColor = TextWhite
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "إضافة ملزمة جديدة")
                }
            }
        },
        containerColor = MidnightDark
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MidnightDark)
        ) {
            // Header & Search
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "المكتبة الوزارية الشاملة للملازم والملفات",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextWhite,
                            fontSize = 15.sp
                        )
                    )

                    if (currentUser?.role == "admin") {
                        Surface(
                            color = RoyalPurple.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, RoyalPurple)
                        ) {
                            Text(
                                text = "إدارة المحتوى",
                                color = TextWhite,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("ابحث عن ملزمة، وزاريات، أو ملخص...", color = TextMuted, fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = CyanAccent)
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MidnightSurface,
                        unfocusedContainerColor = MidnightSurface,
                        focusedBorderColor = ElectricBlue,
                        unfocusedBorderColor = MidnightBorder,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextLightGrey
                    )
                )
            }

            // Type Filter Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChipItem(title = "جميع الملفات", isSelected = selectedType == "ALL") {
                        selectedType = "ALL"
                    }
                }
                item {
                    FilterChipItem(title = "ملازم PDF وزارية", isSelected = selectedType == "PDF") {
                        selectedType = "PDF"
                    }
                }
                item {
                    FilterChipItem(title = "كبسولات وملاحظات ذهبية", isSelected = selectedType == "MINISTERIAL") {
                        selectedType = "MINISTERIAL"
                    }
                }
                item {
                    FilterChipItem(title = "ملخصات الفصول", isSelected = selectedType == "SUMMARY") {
                        selectedType = "SUMMARY"
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // File Cards List
            if (filteredFiles.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.FolderOff,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "لا توجد ملفات مطابقة للبحث حالياً",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredFiles) { file ->
                        val isFav = userFavorites.any { it.itemId == file.id }

                        StudyFileCard(
                            file = file,
                            isFavorite = isFav,
                            onOpen = { onOpenFile(file) },
                            onDownload = { viewModel.downloadStudyFile(file) },
                            onToggleFavorite = { viewModel.toggleFavorite("FILE", file.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChipItem(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .border(
                1.dp,
                if (isSelected) ElectricBlue else MidnightBorder,
                RoundedCornerShape(16.dp)
            ),
        color = if (isSelected) ElectricBlue.copy(alpha = 0.2f) else MidnightSurface
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) CyanAccent else TextLightGrey,
                fontSize = 11.sp
            ),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun StudyFileCard(
    file: StudyFileEntity,
    isFavorite: Boolean,
    onOpen: () -> Unit,
    onDownload: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, MidnightBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onOpen),
        color = MidnightCard
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            when (file.fileType) {
                                "PDF" -> ErrorRed.copy(alpha = 0.15f)
                                "MINISTERIAL" -> GoldAccent.copy(alpha = 0.15f)
                                else -> CyanAccent.copy(alpha = 0.15f)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (file.fileType) {
                            "PDF" -> Icons.Default.PictureAsPdf
                            "MINISTERIAL" -> Icons.Default.Verified
                            else -> Icons.Default.Article
                        },
                        contentDescription = null,
                        tint = when (file.fileType) {
                            "PDF" -> ErrorRed
                            "MINISTERIAL" -> GoldAccent
                            else -> CyanAccent
                        },
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = file.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextWhite,
                            fontSize = 13.sp
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = file.description,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextLightGrey,
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(onClick = onToggleFavorite, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "المفضلة",
                        tint = if (isFavorite) ErrorRed else TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Footer with Stats and Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "💾 ${file.fileSize}",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.sp)
                    )
                    Text(
                        text = "📥 ${file.downloadCount} تنزيل",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.sp)
                    )
                    Text(
                        text = "👁 ${file.viewCount} معاينة",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.sp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onOpen,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ElectricBlue),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricBlue),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text("معاينة وقراءة", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onDownload,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = MidnightDark),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Download, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("تنزيل", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
