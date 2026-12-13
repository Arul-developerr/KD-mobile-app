package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Grass
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BookmarkItem
import com.example.data.ExpenseEntry
import com.example.data.MarketplaceListing
import com.example.data.SeedCatalog
import com.example.data.SellerReview
import com.example.data.UserProfile
import com.example.ui.components.DeadlinePill
import com.example.ui.components.EmptySavedIllustration
import com.example.ui.components.OfflineBanner
import com.example.ui.components.PhotoAsset
import com.example.ui.components.ThulirBadgeChip
import com.example.ui.components.ThulirCard
import com.example.ui.components.ThulirPrimaryPillButton
import com.example.ui.components.ThulirTopBar
import com.example.ui.components.VerifiedPill
import com.example.ui.theme.CanvasWhite
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.HarvestYellow
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LocalLanguage
import com.example.ui.theme.LocalThulirColors
import java.text.NumberFormat
import java.util.Locale

private fun formatRupees(value: Double): String {
    val nf = NumberFormat.getIntegerInstance(Locale("en", "IN"))
    return "₹${nf.format(value.toLong())}"
}

// -----------------------------------------------------------------------------
// 28a & 28b — Season Finances (Farm Tab Root + Add Expense / Income Sheet)
// -----------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeasonFinancesScreen(
    profile: UserProfile,
    expenses: List<ExpenseEntry>,
    onAddExpense: (ExpenseEntry, () -> Unit) -> Unit,
    onOpenCropCalendar: () -> Unit,
    onOpenWeatherMandi: () -> Unit,
    onOpenFarmServices: () -> Unit,
    onOpenPriceCompare: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current

    val seasons = listOf("Samba paddy · Aug – Dec", "Kuruvai paddy · Jun – Sep", "Banana · Annual")
    var selectedSeasonIdx by remember { mutableIntStateOf(0) }
    var showAllEntries by remember { mutableStateOf(false) }
    var showAddSheet by remember { mutableStateOf(false) }

    val totalIncome = remember(expenses) { expenses.filter { it.entryType == "INCOME" }.sumOf { it.amount } }
    val totalExpense = remember(expenses) { expenses.filter { it.entryType == "EXPENSE" }.sumOf { it.amount } }
    val seasonProfit = totalIncome - totalExpense
    val maxBar = maxOf(totalIncome, totalExpense, 1.0)

    val breakdown = remember(expenses) {
        expenses
            .filter { it.entryType == "EXPENSE" }
            .groupBy { it.category }
            .map { (cat, list) -> cat to list.sumOf { it.amount } }
            .sortedByDescending { it.second }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
    ) {
        // Header row matching Sheet 07 (28a): "My farm" + Calendar shortcut
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (lang == "ta") "என் பண்ணை" else "My farm",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary
            )
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onOpenCropCalendar)
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .testTag("my_farm_calendar_button"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = colors.forest, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(5.dp))
                Text(
                    text = if (lang == "ta") "நாட்காட்டி" else "Calendar",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.forest
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Quick Farm Tools Strip (Weather, Services, Prices, Profile)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FarmToolQuickChip(
                        label = if (lang == "ta") "வானிலை & மண்டி" else "Weather & mandi",
                        icon = Icons.Rounded.WbCloudy,
                        onClick = onOpenWeatherMandi,
                        testTag = "farm_tool_weather"
                    )
                    FarmToolQuickChip(
                        label = if (lang == "ta") "பண்ணை சேவைகள்" else "Services",
                        icon = Icons.Rounded.Agriculture,
                        onClick = onOpenFarmServices,
                        testTag = "farm_tool_services"
                    )
                    FarmToolQuickChip(
                        label = if (lang == "ta") "விலை ஒப்பீடு" else "Prices",
                        icon = Icons.Rounded.LocalOffer,
                        onClick = onOpenPriceCompare,
                        testTag = "farm_tool_prices"
                    )
                    FarmToolQuickChip(
                        label = if (lang == "ta") "சுயவிவரம்" else "Profile",
                        icon = Icons.Rounded.Group,
                        onClick = onOpenProfile,
                        testTag = "farm_tool_profile"
                    )
                }
            }

            // Season selector card
            item {
                ThulirCard(
                    onClick = { selectedSeasonIdx = (selectedSeasonIdx + 1) % seasons.size },
                    cornerRadius = 18.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("season_selector_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Grass, contentDescription = null, tint = colors.forest, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = seasons[selectedSeasonIdx],
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Switch season", tint = colors.textSecondary)
                    }
                }
            }

            // Dark-green photographic SEASON PROFIT hero card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(126.dp)
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    PhotoAsset(
                        imageKey = "paddy_seeds",
                        contentDescription = "Season profit",
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        ForestGreenDeep.copy(alpha = 0.94f),
                                        ForestGreenDeep.copy(alpha = 0.80f),
                                        ForestGreenDeep.copy(alpha = 0.42f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (lang == "ta") "பருவ லாபம்" else "SEASON PROFIT",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            ),
                            color = LimeAccent
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = formatRupees(seasonProfit),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = CanvasWhite
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (lang == "ta") "வருமானம் கழித்தல் பதிவான செலவுகள்" else "Income minus recorded expenses",
                            style = MaterialTheme.typography.bodySmall,
                            color = CanvasWhite.copy(alpha = 0.86f)
                        )
                    }
                }
            }

            // Season balance (Income vs Expenses bars)
            item {
                ThulirCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = if (lang == "ta") "பருவ கணக்கு" else "Season balance",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.textPrimary
                        )
                        Spacer(Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Income", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
                            Text(formatRupees(totalIncome), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = colors.forest)
                        }
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (totalIncome / maxBar).toFloat().coerceIn(0f, 1f) },
                            color = colors.forest,
                            trackColor = colors.cardBorder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(CircleShape)
                        )

                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Expenses", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
                            Text(formatRupees(totalExpense), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = colors.textSecondary)
                        }
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (totalExpense / maxBar).toFloat().coerceIn(0f, 1f) },
                            color = HarvestYellow,
                            trackColor = colors.cardBorder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(CircleShape)
                        )
                    }
                }
            }

            // Expense Breakdown header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (lang == "ta") "செலவு விவரம்" else "Expense breakdown",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary
                    )
                    Text(
                        text = if (showAllEntries) "Summary" else "Entries (${expenses.size})",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.forest,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { showAllEntries = !showAllEntries }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("toggle_entries_view")
                    )
                }
            }

            // Breakdown card or detailed entries list
            item {
                ThulirCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        if (!showAllEntries) {
                            breakdown.forEachIndexed { idx, (category, sum) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = when (category) {
                                            "Labour" -> Icons.Rounded.Group
                                            "Seeds" -> Icons.Rounded.Grass
                                            "Irrigation" -> Icons.Rounded.WaterDrop
                                            else -> Icons.Rounded.Agriculture
                                        },
                                        contentDescription = null,
                                        tint = colors.forest,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = category,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = colors.textPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = formatRupees(sum),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = colors.textPrimary
                                    )
                                }
                                if (idx < breakdown.lastIndex) {
                                    HorizontalDivider(color = colors.cardBorder)
                                }
                            }
                        } else {
                            expenses.forEachIndexed { idx, entry ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${entry.category} · ${entry.crop}",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = colors.textPrimary
                                        )
                                        Text(
                                            text = "${entry.dateLabel}${if (entry.note.isNotBlank()) " · ${entry.note}" else ""}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.textSecondary
                                        )
                                    }
                                    Text(
                                        text = "${if (entry.entryType == "INCOME") "+" else "-"}${formatRupees(entry.amount)}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (entry.entryType == "INCOME") colors.forest else colors.textPrimary
                                    )
                                }
                                if (idx < expenses.lastIndex) {
                                    HorizontalDivider(color = colors.cardBorder)
                                }
                            }
                        }
                    }
                }
            }

            // Primary "+ Add entry" CTA
            item {
                ThulirPrimaryPillButton(
                    text = if (lang == "ta") "+ கணக்கு சேர்" else "Add entry",
                    onClick = { showAddSheet = true },
                    icon = Icons.Rounded.Add,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "add_expense_entry_button"
                )
            }
        }
    }

    // 28b — Add Expense / Income Modal Bottom Sheet
    if (showAddSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var entryType by remember { mutableStateOf("EXPENSE") }
        var amountText by remember { mutableStateOf("1200") }
        val categories = listOf("Labour", "Seeds", "Irrigation", "Fertilizer", "Harvest sale")
        var selectedCatIdx by remember { mutableIntStateOf(0) }
        var dateText by remember { mutableStateOf("14 Sep") }
        var cropText by remember { mutableStateOf(profile.crops.firstOrNull() ?: "Paddy") }
        var noteText by remember { mutableStateOf("Field preparation") }

        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            sheetState = sheetState,
            containerColor = colors.card,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "New entry",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary
                    )
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { showAddSheet = false }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = colors.textSecondary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Close", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                    }
                }

                // Segmented Expense | Income toggle
                Surface(shape = CircleShape, color = colors.warmSurface, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(4.dp)) {
                        listOf("EXPENSE" to "Expense", "INCOME" to "Income").forEach { (typeKey, label) ->
                            val active = entryType == typeKey
                            Surface(
                                shape = CircleShape,
                                color = if (active) colors.card else Color.Transparent,
                                shadowElevation = if (active) 2.dp else 0.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(CircleShape)
                                    .clickable {
                                        entryType = typeKey
                                        if (typeKey == "INCOME") selectedCatIdx = 4 else if (selectedCatIdx == 4) selectedCatIdx = 0
                                    }
                                    .testTag("entry_type_${typeKey.lowercase()}")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Medium),
                                        color = if (active) colors.forest else colors.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Amount (₹)") },
                    leadingIcon = { Text("₹", style = MaterialTheme.typography.titleMedium, color = colors.textSecondary) },
                    trailingIcon = { Icon(Icons.Rounded.Mic, contentDescription = null, tint = colors.textSecondary) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("expense_amount_input")
                )

                // Category chip row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEachIndexed { idx, cat ->
                        ThulirBadgeChip(
                            text = cat,
                            selected = selectedCatIdx == idx,
                            onClick = { selectedCatIdx = idx }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = dateText,
                        onValueChange = { dateText = it },
                        label = { Text("Date") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = cropText,
                        onValueChange = { cropText = it },
                        label = { Text("Crop") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Note") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                ThulirPrimaryPillButton(
                    text = if (entryType == "INCOME") "Save income" else "Save expense",
                    icon = Icons.Rounded.Check,
                    onClick = {
                        val amt = amountText.toDoubleOrNull() ?: 0.0
                        if (amt > 0.0) {
                            onAddExpense(
                                ExpenseEntry(
                                    entryType = entryType,
                                    category = categories[selectedCatIdx],
                                    crop = cropText.trim().ifBlank { "Paddy" },
                                    amount = amt,
                                    dateLabel = dateText.trim().ifBlank { "Today" },
                                    note = noteText.trim(),
                                    season = seasons[selectedSeasonIdx]
                                )
                            ) {
                                showAddSheet = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "save_expense_submit"
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun FarmToolQuickChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    val colors = LocalThulirColors.current
    Surface(
        shape = CircleShape,
        color = colors.card,
        border = BorderStroke(1.dp, colors.cardBorder),
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .defaultMinSize(minHeight = 42.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = colors.forest, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
        }
    }
}

// -----------------------------------------------------------------------------
// 29 & S3 — Saved Items (+ Empty Saved Questions State)
// -----------------------------------------------------------------------------
@Composable
fun SavedItemsScreen(
    bookmarks: List<BookmarkItem>,
    isOffline: Boolean,
    onBack: () -> Unit,
    onRetrySync: () -> Unit,
    onOpenScheme: (String) -> Unit,
    onOpenListing: (String) -> Unit,
    onOpenQuestion: (String) -> Unit,
    onExploreCommunity: () -> Unit,
    onOpenOfflineData: () -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Schemes, 1 = Listings, 2 = Questions

    // Default helpful saved schemes so screen 29 immediately mirrors design even before user saves more
    val savedSchemes = remember(bookmarks) {
        val ids = bookmarks.filter { it.itemType == "SCHEME" }.map { it.targetId }.toSet()
        if (ids.isEmpty()) SeedCatalog.schemes.take(2) else SeedCatalog.schemes.filter { it.id in ids }
    }
    val savedListings = remember(bookmarks) {
        val ids = bookmarks.filter { it.itemType == "LISTING" }.map { it.targetId }.toSet()
        SeedCatalog.seedListings.filter { it.id in ids }
    }
    val savedQuestions = remember(bookmarks) {
        bookmarks.filter { it.itemType == "QUESTION" }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
    ) {
        ThulirTopBar(
            title = if (lang == "ta") "சேமித்தவை" else "Saved items",
            onBack = onBack,
            listenText = "Your saved schemes, listings, and community questions are available offline."
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Segmented Tabs: Schemes | Listings | Questions
            item {
                Surface(shape = CircleShape, color = colors.cardBorder.copy(alpha = 0.55f), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(4.dp)) {
                        listOf("Schemes", "Listings", "Questions").forEachIndexed { idx, label ->
                            val active = selectedTab == idx
                            Surface(
                                shape = CircleShape,
                                color = if (active) colors.card else Color.Transparent,
                                shadowElevation = if (active) 2.dp else 0.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(CircleShape)
                                    .clickable { selectedTab = idx }
                                    .testTag("saved_tab_${label.lowercase()}")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Medium),
                                        color = if (active) colors.textPrimary else colors.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (isOffline) {
                item {
                    OfflineBanner(onRetry = onRetrySync)
                }
            }

            when (selectedTab) {
                0 -> {
                    items(savedSchemes, key = { it.id }) { scheme ->
                        ThulirCard(
                            onClick = { onOpenScheme(scheme.id) },
                            cornerRadius = 22.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("saved_scheme_${scheme.id}")
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(shape = CircleShape, color = colors.selectedCard) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = colors.forest, modifier = Modifier.size(13.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(scheme.level, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = colors.forest)
                                        }
                                    }
                                    DeadlinePill("${scheme.daysLeft} days left")
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (lang == "ta") scheme.titleTa else scheme.titleEn,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = colors.textPrimary
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = if (lang == "ta") scheme.shortBenefitTa else scheme.shortBenefitEn,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.textSecondary
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    PhotoAsset(
                                        imageKey = scheme.imageKey,
                                        contentDescription = scheme.titleEn,
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    VerifiedPill("Eligible")
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = colors.forest, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("View scheme", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = colors.forest)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = onOpenOfflineData)
                                .padding(vertical = 8.dp)
                                .testTag("saved_manage_offline_data"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = colors.forest, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Manage offline data", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = colors.forest)
                        }
                    }
                }

                1 -> {
                    if (savedListings.isEmpty()) {
                        item {
                            EmptySavedIllustration(
                                title = "No saved listings yet",
                                subtitle = "Tap Save on any produce, seed, or cattle listing to compare later.",
                                actionLabel = "Back to saved schemes",
                                onAction = { selectedTab = 0 }
                            )
                        }
                    } else {
                        items(savedListings, key = { it.id }) { listing ->
                            ThulirCard(
                                onClick = { onOpenListing(listing.id) },
                                cornerRadius = 20.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PhotoAsset(
                                        imageKey = listing.imageKey,
                                        contentDescription = listing.title,
                                        modifier = Modifier
                                            .size(66.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(listing.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
                                        Text("${listing.priceDisplay} · ${listing.quantity}", style = MaterialTheme.typography.bodySmall, color = colors.forest)
                                        Text(listing.location, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // S3 Empty - Saved questions exact state!
                    if (savedQuestions.isEmpty()) {
                        item {
                            EmptySavedIllustration(
                                title = "No saved questions yet",
                                subtitle = "Tap the bookmark on a question to find it here, even offline.",
                                actionLabel = "Explore community",
                                onAction = onExploreCommunity
                            )
                        }
                    } else {
                        items(savedQuestions, key = { it.id }) { item ->
                            ThulirCard(
                                onClick = { onOpenQuestion(item.targetId) },
                                cornerRadius = 20.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(item.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
                                    Spacer(Modifier.height(4.dp))
                                    Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 30a & 30b — Seller Reviews (+ Write a Review Modal Bottom Sheet)
// -----------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerReviewsScreen(
    sellerId: String,
    sellerName: String,
    reviews: List<SellerReview>,
    onBack: () -> Unit,
    onPostReview: (rating: Int, comment: String) -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalThulirColors.current
    var selectedSort by remember { mutableStateOf("Recent") }
    var showWriteSheet by remember { mutableStateOf(false) }
    var helpfulIds by remember { mutableStateOf(setOf<String>()) }

    val sortedReviews = remember(reviews, selectedSort) {
        when (selectedSort) {
            "Highest" -> reviews.sortedByDescending { it.rating }
            "Lowest" -> reviews.sortedBy { it.rating }
            else -> reviews
        }
    }
    val avgRating = remember(reviews) {
        if (reviews.isEmpty()) 4.8 else ((reviews.sumOf { it.rating }.toDouble() / reviews.size) * 10).toInt() / 10.0
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
    ) {
        ThulirTopBar(
            title = "Reviews",
            onBack = onBack,
            trailing = {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { showWriteSheet = true }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("reviews_top_write"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, tint = colors.forest, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Write", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = colors.forest)
                }
            }
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Rating summary + 5..1 bars
            item {
                ThulirCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = "$avgRating",
                                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 36.sp, fontWeight = FontWeight.Bold),
                                color = colors.textPrimary
                            )
                            Row {
                                repeat(5) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = HarvestYellow, modifier = Modifier.size(18.dp))
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${reviews.size + 60} reviews",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        Spacer(Modifier.width(20.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            listOf(5 to 0.82f, 4 to 0.14f, 3 to 0.03f, 2 to 0.01f, 1 to 0.0f).forEach { (star, pct) ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("$star", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary, modifier = Modifier.width(14.dp))
                                    LinearProgressIndicator(
                                        progress = { pct },
                                        color = colors.forest,
                                        trackColor = colors.cardBorder,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(6.dp)
                                            .clip(CircleShape)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Sort chips
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Recent", "Highest", "Lowest").forEach { sort ->
                        ThulirBadgeChip(
                            text = sort,
                            selected = selectedSort == sort,
                            onClick = { selectedSort = sort },
                            testTag = "reviews_sort_${sort.lowercase()}"
                        )
                    }
                }
            }

            items(sortedReviews, key = { it.id }) { rev ->
                val markedHelpful = rev.id in helpfulIds
                ThulirCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PhotoAsset(
                                imageKey = if (rev.fromUserName.contains("Kumar")) "avatar_kumar" else "avatar_arulselvan",
                                contentDescription = rev.fromUserName,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rev.fromUserName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
                                Text(rev.itemLabel.ifBlank { "Verified buyer" }, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = HarvestYellow, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(3.dp))
                                Text("${rev.rating}.0", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(rev.comment, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    helpfulIds = if (markedHelpful) helpfulIds - rev.id else helpfulIds + rev.id
                                }
                                .padding(vertical = 4.dp, horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.ThumbUp,
                                contentDescription = "Helpful",
                                tint = if (markedHelpful) colors.forest else colors.textSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Helpful (${rev.helpfulCount + if (markedHelpful) 1 else 0})",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (markedHelpful) colors.forest else colors.textSecondary
                            )
                        }
                    }
                }
            }

            item {
                ThulirPrimaryPillButton(
                    text = "Write a review",
                    icon = Icons.Rounded.StarBorder,
                    onClick = { showWriteSheet = true },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "write_review_button"
                )
            }
        }
    }

    if (showWriteSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var pickedStars by remember { mutableIntStateOf(5) }
        var comment by remember { mutableStateOf("") }

        ModalBottomSheet(
            onDismissRequest = { showWriteSheet = false },
            sheetState = sheetState,
            containerColor = colors.card,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Review $sellerName",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary
                    )
                    IconButton(onClick = { showWriteSheet = false }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = colors.textSecondary)
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    PhotoAsset(
                        imageKey = "paddy_seeds",
                        contentDescription = null,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Paddy seed · ADT 43", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
                        Text("5 kg pack", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    }
                }

                Text("Your rating", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (1..5).forEach { star ->
                        IconButton(
                            onClick = { pickedStars = star },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("review_star_$star")
                        ) {
                            Icon(
                                imageVector = if (star <= pickedStars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                contentDescription = "$star stars",
                                tint = HarvestYellow,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Tell others about your experience") },
                    placeholder = { Text("Easy pickup and the seed bags were sealed.") },
                    minLines = 3,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("review_comment_input")
                )

                Text(
                    text = "Your name will appear with this review.",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )

                ThulirPrimaryPillButton(
                    text = "Post review",
                    icon = Icons.AutoMirrored.Rounded.Send,
                    enabled = comment.trim().length >= 3,
                    onClick = {
                        onPostReview(pickedStars, comment.trim())
                        showWriteSheet = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "post_review_submit"
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 31 — Farmer Profile
// -----------------------------------------------------------------------------
@Composable
fun FarmerProfileScreen(
    profile: UserProfile,
    myListings: List<MarketplaceListing>,
    isAdminUser: Boolean,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSaved: () -> Unit,
    onOpenReviews: () -> Unit,
    onOpenMyListings: () -> Unit,
    onOpenListing: (String) -> Unit,
    onMarkSold: (String) -> Unit,
    onOpenAdmin: () -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = My listings, 1 = Activity

    val shownListings = if (myListings.isNotEmpty()) myListings else SeedCatalog.seedListings.take(2)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
    ) {
        ThulirTopBar(
            title = if (lang == "ta") "சுயவிவரம்" else "Profile",
            onBack = onBack,
            trailing = {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onOpenSettings)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("profile_settings_button"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = colors.textPrimary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Settings", style = MaterialTheme.typography.labelMedium, color = colors.textPrimary)
                }
            }
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Scenic farm banner with overlapping circular avatar
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(142.dp)
                    ) {
                        PhotoAsset(
                            imageKey = "farm_banner",
                            contentDescription = "Farm banner",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(112.dp)
                                .clip(RoundedCornerShape(24.dp))
                        )
                        Box(
                            modifier = Modifier
                                .size(78.dp)
                                .align(Alignment.BottomCenter)
                                .clip(CircleShape)
                                .background(colors.warmSurface)
                                .padding(3.dp)
                        ) {
                            PhotoAsset(
                                imageKey = "avatar_arulselvan",
                                contentDescription = profile.fullName,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = profile.fullName,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = colors.textPrimary
                        )
                        Spacer(Modifier.width(8.dp))
                        VerifiedPill()
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "${profile.village}, ${profile.district} · ${profile.landSizeAcres.toInt()} acres",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        profile.crops.take(2).forEach { crop ->
                            Surface(shape = CircleShape, color = colors.selectedCard) {
                                Text(
                                    text = crop,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.forest,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = HarvestYellow, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("4.8 (26)", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
                        }
                    }
                }
            }

            // Saved & Reviews quick action cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ThulirCard(
                        onClick = onOpenSaved,
                        cornerRadius = 18.dp,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profile_saved_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.BookmarkBorder, contentDescription = null, tint = colors.forest, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Saved", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
                        }
                    }
                    ThulirCard(
                        onClick = onOpenReviews,
                        cornerRadius = 18.dp,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profile_reviews_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.StarBorder, contentDescription = null, tint = colors.forest, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Reviews", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
                        }
                    }
                }
            }

            // Admin Dashboard card for admin account
            if (isAdminUser) {
                item {
                    ThulirCard(
                        onClick = onOpenAdmin,
                        selected = true,
                        cornerRadius = 20.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_admin_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = colors.forest, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Admin dashboard", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
                                Text("Review verifications & moderation queue", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                            }
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = colors.forest)
                        }
                    }
                }
            }

            // Segmented My listings | Activity toggle
            item {
                Surface(shape = CircleShape, color = colors.cardBorder.copy(alpha = 0.55f), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(4.dp)) {
                        listOf("My listings", "Activity").forEachIndexed { idx, label ->
                            val active = selectedTab == idx
                            Surface(
                                shape = CircleShape,
                                color = if (active) colors.card else Color.Transparent,
                                shadowElevation = if (active) 2.dp else 0.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(CircleShape)
                                    .clickable { selectedTab = idx }
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Medium),
                                        color = if (active) colors.textPrimary else colors.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (selectedTab == 0) {
                items(shownListings.take(2), key = { it.id }) { listing ->
                    ThulirCard(
                        onClick = { onOpenListing(listing.id) },
                        cornerRadius = 22.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                PhotoAsset(
                                    imageKey = listing.imageKey,
                                    contentDescription = listing.title,
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(listing.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
                                    Text("${listing.priceDisplay} · ${listing.quantity}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = colors.forest)
                                    Text("${listing.viewsCount} views · ${listing.enquiriesCount} enquiries", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            HorizontalDivider(color = colors.cardBorder)
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable(onClick = onOpenMyListings)
                                        .padding(horizontal = 6.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("Edit listing", style = MaterialTheme.typography.labelMedium, color = colors.textPrimary)
                                }
                                Row(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { onMarkSold(listing.id) }
                                        .padding(horizontal = 6.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = colors.forest, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("Mark as sold", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = colors.forest)
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onOpenMyListings)
                            .padding(vertical = 6.dp)
                            .testTag("profile_see_all_listings"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = colors.forest, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("See all listings", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = colors.forest)
                    }
                }
            } else {
                item {
                    ThulirCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Recent farm activity", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
                            Text("• Completed Paddy seed support checklist (2 of 3 docs ready)", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                            Text("• Asked question in Paddy growers community", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                            Text("• Recorded Samba season expenses in My farm", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                        }
                    }
                }
            }
        }
    }
}
