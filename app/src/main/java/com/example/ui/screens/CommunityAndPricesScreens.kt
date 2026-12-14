package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Bilingual
import com.example.data.ChatMessage
import com.example.data.CommunityQuestion
import com.example.data.QuestionAnswer
import com.example.data.SeedCatalog
import com.example.data.haversineKm
import com.example.ui.components.MentorPill
import com.example.ui.components.PhotoAsset
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.ThulirBadgeChip
import com.example.ui.components.ThulirCard
import com.example.ui.components.ThulirElevatedCard
import com.example.ui.components.ThulirOutlinedPillButton
import com.example.ui.components.ThulirPrimaryPillButton
import com.example.ui.components.ThulirSearchBar
import com.example.ui.components.ThulirTopBar
import com.example.ui.components.VerifiedPill
import com.example.ui.components.thulirPressScale
import com.example.ui.theme.CanvasWhite
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.FreshLime
import com.example.ui.theme.HarvestYellow
import com.example.ui.theme.LimeSoft
import com.example.ui.theme.LocalLanguage
import com.example.ui.theme.LocalThulirColors
import com.example.ui.theme.LocalTtsSpeaker
import com.example.ui.theme.TextCharcoal

// --- 13 Community Hub (Reference 2 Screen 1) ---
@Composable
fun CommunityHubScreen(
    questions: List<CommunityQuestion>,
    bookmarkedIds: Set<String>,
    onOpenMentors: () -> Unit,
    onOpenQuestion: (String) -> Unit,
    onToggleSaveQuestion: (CommunityQuestion) -> Unit,
    onAskQuestion: (String, String) -> Unit,
    onOpenVoiceAssistant: () -> Unit,
    onOpenNotifications: (() -> Unit)? = null,
    unreadCount: Int = 0,
    bottomDockPadding: Dp = 0.dp
) {
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    var search by remember { mutableStateOf("") }
    var selectedGroup by remember { mutableStateOf<String?>(null) }
    var showAskDialog by remember { mutableStateOf(false) }

    val cropGroups = listOf(
        Triple("Paddy", Bilingual.pick(lang, "Paddy", "நெல்"), "paddy_field"),
        Triple("Banana", Bilingual.pick(lang, "Banana", "வாழை"), "banana"),
        Triple("Vegetables", Bilingual.pick(lang, "Vegetables", "காய்கறி"), "vegetables"),
        Triple("Coconut", Bilingual.pick(lang, "Coconut", "தென்னை"), "coconut")
    )

    val filteredQuestions = remember(questions, selectedGroup, search) {
        questions.filter { q ->
            val matchesGroup = selectedGroup == null || q.cropGroup.equals(selectedGroup, true)
            val matchesSearch = search.isBlank() || q.question.contains(search, true) || q.cropGroup.contains(search, true)
            matchesGroup && matchesSearch
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = bottomDockPadding + 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header: Outlined Groups Icon + Bold "Community" + Mentors Pill + Bell
        item(key = "community_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Groups,
                        contentDescription = null,
                        tint = colors.forest,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = Bilingual.tabCommunity(lang),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = colors.card,
                        border = BorderStroke(1.dp, colors.cardBorder),
                        modifier = Modifier
                            .clip(CircleShape)
                            .thulirPressScale(onClick = onOpenMentors)
                            .defaultMinSize(minHeight = 42.dp)
                            .testTag("community_mentors_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.Groups, null, tint = colors.forest, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = Bilingual.pick(lang, "Mentors", "வழிகாட்டி"),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary,
                                maxLines = 1
                            )
                        }
                    }

                    if (onOpenNotifications != null) {
                        Box(contentAlignment = Alignment.Center) {
                            IconButton(
                                onClick = onOpenNotifications,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("community_notifications_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = Bilingual.pick(lang, "Notifications", "அறிவிப்புகள்"),
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(25.dp)
                                )
                            }
                            if (unreadCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 10.dp, end = 10.dp)
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(ForestGreen)
                                        .border(1.5.dp, colors.warmSurface, CircleShape)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Rounded Soft-Shadow Search Bar
        item(key = "community_search") {
            ThulirSearchBar(
                value = search,
                onValueChange = { search = it },
                placeholder = Bilingual.pick(lang, "Search groups or questions", "குழு அல்லது கேள்வியைத் தேடு"),
                onMicClick = onOpenVoiceAssistant,
                testTag = "community_search"
            )
        }

        // 3. Circular Photographic Crop Groups Row matching Reference 2 Screen 1
        item(key = "community_crop_groups") {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = Bilingual.pick(lang, "Crop groups", "பயிர் குழுக்கள்"),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = colors.textPrimary
                    )
                    if (selectedGroup != null) {
                        Text(
                            text = Bilingual.pick(lang, "Show all", "அனைத்தும்"),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = colors.forest,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { selectedGroup = null }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    cropGroups.forEach { (key, label, img) ->
                        val active = selectedGroup == key
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .thulirPressScale(onClick = { selectedGroup = if (active) null else key })
                                .padding(vertical = 2.dp)
                                .testTag("community_group_${key.lowercase()}"),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .shadow(
                                        elevation = if (active) 8.dp else 4.dp,
                                        shape = CircleShape,
                                        ambientColor = colors.shadowColor,
                                        spotColor = colors.shadowColor
                                    )
                                    .clip(CircleShape)
                                    .background(if (active) FreshLime else CanvasWhite)
                                    .border(
                                        width = if (active) 3.dp else 2.dp,
                                        color = if (active) colors.forest else CanvasWhite,
                                        shape = CircleShape
                                    )
                                    .padding(2.dp)
                            ) {
                                PhotoAsset(
                                    imageKey = img,
                                    contentDescription = label,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                )
                            }
                            Spacer(Modifier.height(7.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 13.sp,
                                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Bold
                                ),
                                color = if (active) colors.forest else colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 4. Trending Questions Header + Fresh Lime "Ask" Pill Button
        item(key = "community_trending_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = Bilingual.pick(lang, "Trending questions", "முக்கிய கேள்விகள்"),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = CircleShape,
                    color = FreshLime,
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .clip(CircleShape)
                        .thulirPressScale(onClick = { showAskDialog = true })
                        .defaultMinSize(minHeight = 42.dp)
                        .testTag("community_ask_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.HelpOutline,
                            contentDescription = null,
                            tint = TextCharcoal,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = Bilingual.pick(lang, "Ask", "கேள்"),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = TextCharcoal
                        )
                    }
                }
            }
        }

        // 5. Elevated Farmer Question Cards matching Reference 2 Screen 1
        itemsIndexed(filteredQuestions, key = { _, q -> q.id }) { idx, q ->
            val saved = q.id in bookmarkedIds
            StaggeredEntrance(index = idx) {
                ThulirElevatedCard(
                    onClick = { onOpenQuestion(q.id) },
                    cornerRadius = 24.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("question_card_${q.id}")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PhotoAsset(
                                imageKey = if (idx % 2 == 0) "avatar_arulselvan" else "avatar_ravi",
                                contentDescription = q.authorName,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, colors.cardBorder, CircleShape)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = q.authorName,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    ),
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${q.cropGroup} growers · 20 min",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = q.question,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                lineHeight = 24.sp
                            ),
                            color = colors.textPrimary
                        )

                        Spacer(Modifier.height(12.dp))

                        PhotoAsset(
                            imageKey = q.imageKey.ifBlank { "paddy_field" },
                            contentDescription = q.question,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(156.dp)
                                .clip(RoundedCornerShape(18.dp))
                        )

                        Spacer(Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 40.dp)
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ChatBubbleOutline,
                                    contentDescription = null,
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "${q.answersCount} ${Bilingual.pick(lang, "answers", "பதில்கள்")}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.textSecondary
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onToggleSaveQuestion(q) }
                                    .defaultMinSize(minHeight = 44.dp)
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (saved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = if (saved) "Saved" else "Save question",
                                    tint = if (saved) colors.forest else colors.textPrimary,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = if (saved) Bilingual.saved(lang) else Bilingual.save(lang),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (saved) colors.forest else colors.textPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAskDialog) {
        var askGroup by remember { mutableStateOf("Paddy") }
        var askText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAskDialog = false },
            title = { Text("Ask farmer community") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Paddy", "Banana", "Vegetables", "Coconut")) { g ->
                            ThulirBadgeChip(text = g, selected = askGroup == g, onClick = { askGroup = g })
                        }
                    }
                    OutlinedTextField(
                        value = askText,
                        onValueChange = { askText = it },
                        placeholder = { Text("Describe your crop issue or question...") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (askText.trim().length >= 5) {
                            onAskQuestion(askGroup, askText.trim())
                            showAskDialog = false
                        }
                    }
                ) { Text("Post question", color = ForestGreen) }
            },
            dismissButton = {
                TextButton(onClick = { showAskDialog = false }) { Text("Cancel") }
            }
        )
    }
}

// --- 14 Question & Answers ---
@Composable
fun QuestionDetailScreen(
    question: CommunityQuestion,
    answers: List<QuestionAnswer>,
    saved: Boolean,
    onToggleSave: () -> Unit,
    onPostAnswer: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalThulirColors.current
    var replyText by remember { mutableStateOf("") }
    var helpfulUpvoted by remember { mutableStateOf(setOf<String>()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
            .navigationBarsPadding()
            .imePadding()
    ) {
        ThulirTopBar(
            title = "Question",
            onBack = onBack,
            trailing = {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onToggleSave)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        null,
                        tint = colors.forest,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (saved) "Saved" else "Save", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                }
            }
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PhotoAsset("avatar_kumar", null, Modifier.size(40.dp).clip(CircleShape))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(question.authorName, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                        Text("${question.cropGroup} growers · 20 min", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(question.question, style = MaterialTheme.typography.headlineSmall, color = colors.textPrimary)
                Spacer(Modifier.height(12.dp))
                PhotoAsset(
                    imageKey = question.imageKey.ifBlank { "paddy_field" },
                    contentDescription = question.question,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(20.dp))
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${answers.size} answers", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                    Text("Helpful first", style = MaterialTheme.typography.labelMedium, color = colors.forest)
                }
            }

            items(answers.sortedByDescending { it.helpfulCount }, key = { it.id }) { ans ->
                val boosted = ans.id in helpfulUpvoted
                ThulirCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PhotoAsset(
                                if (ans.mentorBadge) "avatar_ravi" else "avatar_arulselvan",
                                null,
                                Modifier.size(38.dp).clip(CircleShape)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ans.authorName, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                                Text(ans.authorSubtitle, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                            }
                            if (ans.mentorBadge) MentorPill()
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(ans.text, style = MaterialTheme.typography.bodyLarge, color = colors.textPrimary)
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    helpfulUpvoted = if (boosted) helpfulUpvoted - ans.id else helpfulUpvoted + ans.id
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.ThumbUp,
                                null,
                                tint = if (boosted) colors.forest else colors.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "${ans.helpfulCount + if (boosted) 1 else 0} helpful",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (boosted) colors.forest else colors.textSecondary
                            )
                        }
                    }
                }
            }
        }

        // Reply Input Composer
        Surface(color = colors.card, border = BorderStroke(0.5.dp, colors.cardBorder)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = replyText,
                    onValueChange = { replyText = it },
                    placeholder = { Text("Add your answer") },
                    singleLine = true,
                    shape = CircleShape,
                    modifier = Modifier.weight(1f).testTag("answer_input")
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (replyText.trim().length >= 2) {
                            onPostAnswer(replyText.trim())
                            replyText = ""
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ForestGreen)
                        .testTag("answer_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send answer", tint = CanvasWhite)
                }
            }
        }
    }
}

// --- 15 Farmer Mentors ---
@Composable
fun FarmerMentorsScreen(
    onOpenChat: (String, String, String) -> Unit,
    onBack: () -> Unit,
    onOpenVoiceAssistant: () -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalThulirColors.current
    var search by remember { mutableStateOf("") }
    var selectedCrop by remember { mutableStateOf("All") }

    val filtered = SeedCatalog.mentors.filter { m ->
        val matchesCrop = selectedCrop == "All" || m.cropSpecialty.contains(selectedCrop, true)
        val matchesSearch = search.isBlank() || m.name.contains(search, true) || m.location.contains(search, true) || m.cropSpecialty.contains(search, true)
        matchesCrop && matchesSearch
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
    ) {
        ThulirTopBar(
            title = "Find a mentor",
            onBack = onBack,
            listenText = "Find experienced farmer mentors for paddy, banana, and coconut advice."
        )
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ThulirSearchBar(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = "Name, crop or village",
                    onMicClick = onOpenVoiceAssistant
                )
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("All", "Paddy", "Banana", "Coconut")) { c ->
                        ThulirBadgeChip(text = c, selected = selectedCrop == c, onClick = { selectedCrop = c })
                    }
                }
            }
            items(filtered, key = { it.id }) { mentor ->
                ThulirCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PhotoAsset(mentor.avatarKey, mentor.name, Modifier.size(54.dp).clip(CircleShape))
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(mentor.name, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                                Text("${mentor.cropSpecialty} · ${mentor.location}", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Star, null, tint = HarvestYellow, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(3.dp))
                                Text("${mentor.rating}", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MentorPill()
                            Text("${mentor.yearsExperience} years of experience", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                        }
                        Spacer(Modifier.height(12.dp))
                        ThulirOutlinedPillButton(
                            text = "Ask for advice",
                            icon = Icons.Rounded.ChatBubbleOutline,
                            onClick = { onOpenChat("chat_${mentor.id}", mentor.name, "${mentor.cropSpecialty} mentor") },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "mentor_chat_${mentor.id}"
                        )
                    }
                }
            }
        }
    }
}

// --- 16 Messages & Voice Chat ---
@Composable
fun MessagesChatScreen(
    peerName: String,
    peerRole: String,
    cloudMessages: List<ChatMessage>,
    currentUserId: String,
    onSendMessage: (String, String, String?) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalThulirColors.current
    val context = LocalContext.current
    val speak = LocalTtsSpeaker.current
    var draft by remember { mutableStateOf("") }
    var playingVoice by remember { mutableStateOf(false) }

    val seedMessages = remember(peerName) {
        listOf(
            ChatMessage("s1", emptyList(), currentUserId, "You", "வணக்கம்! Can I show you a photo of my crop?", "TEXT"),
            ChatMessage("s2", emptyList(), "peer", peerName, "Of course. Please share a view of the whole field.", "TEXT"),
            ChatMessage("s3", emptyList(), currentUserId, "You", "Shared field photo", "PHOTO"),
            ChatMessage("s4", emptyList(), "peer", peerName, "Check lower leaves for nitrogen levels and drain standing water before urea application.", "VOICE", "0:12"),
            ChatMessage("s5", emptyList(), currentUserId, "You", "நன்றி, அண்ணா!", "TEXT")
        )
    }
    val allMessages = seedMessages + cloudMessages

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
            .navigationBarsPadding()
            .imePadding()
    ) {
        ThulirTopBar(
            title = peerName,
            onBack = onBack,
            trailing = {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            val dial = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+919842111220"))
                            context.startActivity(dial)
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Call, null, tint = colors.forest, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Call", style = MaterialTheme.typography.labelLarge, color = colors.forest)
                }
            }
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Surface(shape = CircleShape, color = colors.selectedCard) {
                        Text("Today · $peerRole", style = MaterialTheme.typography.labelSmall, color = colors.forest, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
                    }
                }
            }

            items(allMessages, key = { it.id.ifBlank { it.text + it.hashCode() } }) { msg ->
                val isMine = msg.senderId == currentUserId
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                ) {
                    when (msg.messageType) {
                        "PHOTO" -> {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = LimeSoft,
                                modifier = Modifier.padding(2.dp)
                            ) {
                                PhotoAsset(
                                    imageKey = "weather_hills",
                                    contentDescription = "Shared crop photo",
                                    modifier = Modifier
                                        .width(210.dp)
                                        .height(132.dp)
                                        .padding(6.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                            }
                        }

                        "VOICE" -> {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (isMine) LimeSoft else colors.card,
                                border = if (!isMine) BorderStroke(1.dp, colors.cardBorder) else null
                            ) {
                                Row(
                                    modifier = Modifier
                                        .clickable {
                                            playingVoice = !playingVoice
                                            if (playingVoice) speak(msg.text)
                                        }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(colors.forest),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            if (playingVoice) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = "Play voice note",
                                            tint = CanvasWhite,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    // Waveform bars matching Sheet 00 & 16
                                    Canvas(modifier = Modifier.width(116.dp).height(26.dp)) {
                                        val bars = listOf(0.3f, 0.7f, 0.5f, 0.95f, 0.6f, 0.85f, 0.4f, 0.9f, 0.65f, 0.5f, 0.8f, 0.35f, 0.75f, 0.45f)
                                        val step = size.width / bars.size
                                        bars.forEachIndexed { idx, frac ->
                                            val x = idx * step + step / 2f
                                            val barH = size.height * frac
                                            drawLine(
                                                color = if (playingVoice && idx < 8) ForestGreen else Color(0xFF47644E),
                                                start = Offset(x, (size.height - barH) / 2f),
                                                end = Offset(x, (size.height + barH) / 2f),
                                                strokeWidth = 5f,
                                                cap = StrokeCap.Round
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text(msg.voiceDuration ?: "0:12", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                                }
                            }
                        }

                        else -> {
                            Surface(
                                shape = RoundedCornerShape(
                                    topStart = 20.dp,
                                    topEnd = 20.dp,
                                    bottomStart = if (isMine) 20.dp else 6.dp,
                                    bottomEnd = if (isMine) 6.dp else 20.dp
                                ),
                                color = if (isMine) LimeSoft else colors.card,
                                border = if (!isMine) BorderStroke(1.dp, colors.cardBorder) else null
                            ) {
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (isMine) TextCharcoal else colors.textPrimary,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Surface(color = colors.card, border = BorderStroke(0.5.dp, colors.cardBorder)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { onSendMessage("Shared crop field photo", "PHOTO", null) }) {
                    Icon(Icons.Rounded.Image, contentDescription = "Send photo", tint = colors.forest)
                }
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Message") },
                    singleLine = true,
                    shape = CircleShape,
                    modifier = Modifier.weight(1f).testTag("chat_message_input")
                )
                IconButton(onClick = { onSendMessage("Recorded Tamil voice update about crop.", "VOICE", "0:08") }) {
                    Icon(Icons.Rounded.Mic, contentDescription = "Send voice note", tint = colors.forest)
                }
                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onSendMessage(draft.trim(), "TEXT", null)
                            draft = ""
                        }
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(ForestGreen)
                        .testTag("chat_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = CanvasWhite)
                }
            }
        }
    }
}

// --- 17 Compare Local Prices ---
@Composable
fun ComparePricesScreen(
    onOpenShop: (String) -> Unit,
    onBack: () -> Unit,
    onOpenVoiceAssistant: () -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalThulirColors.current
    var category by remember { mutableStateOf("Seeds") }
    var search by remember { mutableStateOf("Paddy seed · ADT 43") }
    var sortBy by remember { mutableStateOf("PRICE") } // PRICE or DISTANCE

    val rankedEntries = remember(category, search, sortBy) {
        val list = SeedCatalog.shops.mapNotNull { shop ->
            val matchingProduct = shop.products.firstOrNull { p ->
                p.category.equals(category, true) && (search.isBlank() || p.productName.contains(search.substringBefore("·").trim(), true) || search.contains("ADT", true))
            } ?: shop.products.firstOrNull { it.category.equals(category, true) }
            if (matchingProduct != null) {
                val dist = haversineKm(SeedCatalog.FARMER_LAT, SeedCatalog.FARMER_LNG, shop.lat, shop.lng)
                Triple(shop, matchingProduct, dist)
            } else null
        }
        if (sortBy == "PRICE") list.sortedBy { it.second.price } else list.sortedBy { it.third }
    }
    val lowestPrice = rankedEntries.minOfOrNull { it.second.price } ?: 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
    ) {
        ThulirTopBar(
            title = "Compare prices",
            onBack = onBack,
            listenText = "Compare local seed and pesticide shop prices near Kandiyur. Lowest price is Cauvery Agro at 480 rupees."
        )

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Segmented Seeds / Pesticides toggle
            item {
                Surface(shape = CircleShape, color = colors.card, border = BorderStroke(1.dp, colors.cardBorder)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
                        listOf("Seeds", "Pesticides").forEach { tab ->
                            val selected = category == tab
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) colors.lime else Color.Transparent)
                                    .clickable {
                                        category = tab
                                        search = if (tab == "Seeds") "Paddy seed · ADT 43" else "Neem oil"
                                    }
                                    .padding(vertical = 10.dp)
                                    .testTag("price_tab_${tab.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    tab,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                                    ),
                                    color = if (selected) TextCharcoal else colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }

            item {
                ThulirSearchBar(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = "Search seed or pesticide",
                    onMicClick = onOpenVoiceAssistant
                )
            }

            // Stylized Interactive Price Pin Map matching Sheet 17
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xFFDDEBD3))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Stylized Thanjavur rural roads & canal
                        drawLine(Color(0xFFFFFFFF), Offset(0f, size.height * 0.72f), Offset(size.width, size.height * 0.25f), 14f)
                        drawLine(Color(0xFFFFFFFF), Offset(size.width * 0.28f, 0f), Offset(size.width * 0.62f, size.height), 10f)
                        drawLine(Color(0xFF9AC7DC), Offset(0f, size.height * 0.18f), Offset(size.width, size.height * 0.65f), 8f)
                        // Farmer location blue/green pulse dot
                        drawCircle(ForestGreen.copy(alpha = 0.2f), 26f, Offset(size.width * 0.50f, size.height * 0.54f))
                        drawCircle(ForestGreen, 10f, Offset(size.width * 0.50f, size.height * 0.54f))
                    }
                    rankedEntries.take(3).forEachIndexed { idx, (shop, prod, _) ->
                        val offset = when (idx) {
                            0 -> Pair(28.dp, 46.dp)
                            1 -> Pair(168.dp, 22.dp)
                            else -> Pair(215.dp, 86.dp)
                        }
                        val isLowest = prod.price == lowestPrice
                        Surface(
                            shape = CircleShape,
                            color = if (isLowest) ForestGreen else CanvasWhite,
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .offset(x = offset.first, y = offset.second)
                                .clickable { onOpenShop(shop.id) }
                        ) {
                            Text(
                                text = "₹${prod.price}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isLowest) CanvasWhite else TextCharcoal,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Sort Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${rankedEntries.size} shops", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThulirBadgeChip("Lowest price", sortBy == "PRICE", { sortBy = "PRICE" })
                        ThulirBadgeChip("Distance", sortBy == "DISTANCE", { sortBy = "DISTANCE" })
                    }
                }
            }

            items(rankedEntries, key = { it.first.id }) { (shop, prod, dist) ->
                val isLowest = prod.price == lowestPrice
                ThulirCard(
                    onClick = { onOpenShop(shop.id) },
                    cornerRadius = 22.dp,
                    modifier = Modifier.fillMaxWidth().testTag("shop_price_card_${shop.id}")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(shop.name, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                            Text("₹${prod.price}", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("$dist km · ${prod.packSize}", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                            if (isLowest) {
                                Row(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(colors.selectedCard)
                                        .padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.TrendingDown, null, tint = colors.forest, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Lowest price", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = colors.forest)
                                }
                            } else {
                                Text(prod.updatedLabel, style = MaterialTheme.typography.labelSmall, color = colors.forest)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Star, null, tint = HarvestYellow, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("${shop.rating}", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = colors.forest, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("View shop", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = colors.forest)
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- 18 Shop Detail ---
@Composable
fun ShopDetailScreen(
    shopId: String,
    onOpenReviews: (String) -> Unit,
    onReportWrongPrice: (String, String, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalThulirColors.current
    val context = LocalContext.current
    val shop = SeedCatalog.shops.firstOrNull { it.id == shopId } ?: SeedCatalog.shops.first()
    val dist = haversineKm(SeedCatalog.FARMER_LAT, SeedCatalog.FARMER_LNG, shop.lat, shop.lng)
    var showReportDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
    ) {
        ThulirTopBar(
            title = "Shop details",
            onBack = onBack,
            trailing = {
                IconButton(onClick = {
                    val share = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "${shop.name} (${shop.village}) — ADT 43 paddy seed ₹480 on Thulir")
                    }
                    context.startActivity(Intent.createChooser(share, "Share shop"))
                }) {
                    Icon(Icons.Rounded.Share, contentDescription = "Share shop", tint = colors.forest)
                }
            }
        )

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                PhotoAsset(
                    imageKey = "agro_shop",
                    contentDescription = shop.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(24.dp))
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(shop.name, style = MaterialTheme.typography.headlineSmall, color = colors.textPrimary)
                    if (shop.verified) VerifiedPill()
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.LocationOn, null, tint = colors.forest, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("${shop.village} · $dist km", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                    }
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onOpenReviews(shop.name) }
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Star, null, tint = HarvestYellow, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("${shop.rating} (${shop.reviewCount})", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ThulirOutlinedPillButton(
                        text = "Directions",
                        icon = Icons.Rounded.Directions,
                        onClick = {
                            val gmm = Uri.parse("geo:${shop.lat},${shop.lng}?q=${Uri.encode(shop.name)}")
                            context.startActivity(Intent(Intent.ACTION_VIEW, gmm))
                        },
                        modifier = Modifier.weight(1f)
                    )
                    ThulirPrimaryPillButton(
                        text = "Call shop",
                        icon = Icons.Rounded.Call,
                        onClick = {
                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${shop.phone}")))
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Products", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                    Text(shop.updatedLabel, style = MaterialTheme.typography.labelMedium, color = colors.forest)
                }
            }
            items(shop.products, key = { it.id }) { prod ->
                ThulirCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PhotoAsset(
                            if (prod.category == "Seeds") "paddy_seeds" else "vegetables",
                            prod.productName,
                            Modifier.size(46.dp).clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prod.productName, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                            Text(
                                "${prod.packSize}${if (prod.outdated) " · Outdated" else ""}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (prod.outdated) colors.harvestText else colors.textSecondary
                            )
                        }
                        Text("₹${prod.price}", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { showReportDialog = true }
                        .padding(vertical = 8.dp)
                        .testTag("shop_report_price_button"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Flag, null, tint = colors.error, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Report wrong price", style = MaterialTheme.typography.labelLarge, color = colors.error)
                }
            }
        }
    }

    if (showReportDialog) {
        var reason by remember { mutableStateOf("Actual price at shop was higher") }
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text("Report wrong price") },
            text = {
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Details") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onReportWrongPrice(shop.id, shop.name, reason)
                    showReportDialog = false
                }) { Text("Submit report", color = ForestGreen) }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) { Text("Cancel") }
            }
        )
    }
}
