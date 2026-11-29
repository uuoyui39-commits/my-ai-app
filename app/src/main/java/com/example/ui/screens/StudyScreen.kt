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
import com.example.data.local.entity.StudentProgressEntity
import com.example.data.local.entity.TopicEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.PlatformViewModel

@Composable
fun StudyScreen(
    viewModel: PlatformViewModel,
    chapters: List<ChapterEntity>,
    topics: List<TopicEntity>,
    userProgress: List<StudentProgressEntity>,
    userFavorites: List<FavoriteEntity>
) {
    var selectedChapterId by remember { mutableStateOf<String?>(chapters.firstOrNull()?.id ?: "ch_1") }
    var searchQuery by remember { mutableStateOf("") }

    val filteredTopics = topics.filter { topic ->
        val matchesChapter = selectedChapterId == null || topic.chapterId == selectedChapterId
        val matchesSearch = searchQuery.isBlank() ||
                topic.title.contains(searchQuery, ignoreCase = true) ||
                topic.summary.contains(searchQuery, ignoreCase = true)
        matchesChapter && matchesSearch
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightDark)
    ) {
        // Search & Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Text(
                text = "المنهج الدراسي المعتمد • فيزياء السادس العلمي",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextWhite,
                    fontSize = 15.sp
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("ابحث في الموضوعات والمفاهيم الوزارية...", color = TextMuted, fontSize = 12.sp) },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = CyanAccent)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "مسح", tint = TextMuted)
                        }
                    }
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

        // Horizontal Chapters Selector Pills
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item {
                ChapterPill(
                    title = "جميع الفصول",
                    isSelected = selectedChapterId == null,
                    onClick = { selectedChapterId = null }
                )
            }
            items(chapters) { chapter ->
                ChapterPill(
                    title = "فصل ${chapter.number}: ${chapter.title.split(":").getOrNull(1)?.trim() ?: chapter.title}",
                    isSelected = selectedChapterId == chapter.id,
                    onClick = { selectedChapterId = chapter.id }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Topic List
        if (filteredTopics.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.MenuBook,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "لا توجد موضوعات مطابقة للبحث",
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
                items(filteredTopics) { topic ->
                    val isCompleted = userProgress.any { it.topicId == topic.id && it.isCompleted }
                    val isFav = userFavorites.any { it.itemId == topic.id }

                    TopicCard(
                        topic = topic,
                        isCompleted = isCompleted,
                        isFavorite = isFav,
                        onOpen = { viewModel.openTopic(topic) },
                        onToggleComplete = { viewModel.toggleTopicProgress(topic.id, !isCompleted) },
                        onToggleFavorite = { viewModel.toggleFavorite("TOPIC", topic.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ChapterPill(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .border(
                1.dp,
                if (isSelected) ElectricBlue else MidnightBorder,
                RoundedCornerShape(20.dp)
            ),
        color = if (isSelected) ElectricBlue.copy(alpha = 0.2f) else MidnightSurface
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) CyanAccent else TextLightGrey,
                fontSize = 11.sp
            ),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun TopicCard(
    topic: TopicEntity,
    isCompleted: Boolean,
    isFavorite: Boolean,
    onOpen: () -> Unit,
    onToggleComplete: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(
                1.dp,
                if (isCompleted) SuccessGreen.copy(alpha = 0.5f) else MidnightBorder,
                RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onOpen),
        color = MidnightCard
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Completion Toggle Checkbox
            IconButton(
                onClick = onToggleComplete,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = if (isCompleted) "مكتمل" else "غير مكتمل",
                    tint = if (isCompleted) SuccessGreen else TextMuted
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = topic.title,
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
                    text = topic.summary,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextLightGrey,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "⏱ ${topic.estimatedMinutes} دقيقة دراسة",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = CyanAccent,
                            fontSize = 10.sp
                        )
                    )
                    if (topic.ministerialNotes.isNotBlank()) {
                        Text(
                            text = "⭐ ملاحظة وزارية",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = GoldAccent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }

            // Favorite Icon
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "المفضلة",
                    tint = if (isFavorite) ErrorRed else TextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
