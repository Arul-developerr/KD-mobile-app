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
import androidx.compose.foundation.Canvas
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Handyman
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.WbCloudy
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
import androidx.compose.material.icons.rounded.LocalFireDepartment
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
import androidx.compose.material3.VerticalDivider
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Bilingual
import com.example.data.BookmarkItem
import com.example.data.CropTask
import com.example.data.ExpenseEntry
import com.example.data.MarketplaceListing
import com.example.data.SeedCatalog
import com.example.data.SellerReview
import com.example.data.UserProfile
import com.example.ui.components.DeadlinePill
import com.example.ui.components.DonutSegment
import com.example.ui.components.EmptySavedIllustration
import com.example.ui.components.ExpenseDonutChart
import com.example.ui.components.FarmHealthRing
import com.example.ui.components.GoldenPaddyStalkArt
import com.example.ui.components.MonthlyFinanceBar
import com.example.ui.components.OfflineBanner
import com.example.ui.components.OrganicBottomWaveShape
import com.example.ui.components.OrganicWaveBandShape
import com.example.ui.components.PhotoAsset
import com.example.ui.components.SeasonMonthlyBarChart
import com.example.ui.components.ThulirBadgeChip
import com.example.ui.components.ThulirBuddyMascot
import com.example.ui.components.ThulirCard
import com.example.ui.components.ThulirElevatedCard
import com.example.ui.components.ThulirPrimaryPillButton
import com.example.ui.components.ThulirTopBar
import com.example.ui.components.VerifiedPill
import com.example.ui.components.thulirPressScale
import com.example.ui.theme.CanvasWhite
import com.example.ui.theme.DeepGreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.HarvestYellow
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LocalLanguage
import com.example.ui.theme.LocalThulirColors
import com.example.ui.theme.TextCharcoal
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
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
    onOpenProfile: () -> Unit,
    bottomDockPadding: Dp = 0.dp
) {
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current

    val seasons = listOf(
        "Samba paddy (>145d · Aug)",
        "Kuruvai paddy (<120d · Jul)",
        "Late Samba / Thaladi (Sep)",
        "Navarai (<120d · Dec–Jan)",
        "Horticulture / Vegetables"
    )
    var selectedSeasonIdx by remember { mutableIntStateOf(0) }
    var showAllEntries by remember { mutableStateOf(false) }
    var showAddSheet by remember { mutableStateOf(false) }

    val totalIncome = remember(expenses) { expenses.filter { it.entryType == "INCOME" }.sumOf { it.amount } }
    val totalExpense = remember(expenses) { expenses.filter { it.entryType == "EXPENSE" }.sumOf { it.amount } }
    val seasonProfit = totalIncome - totalExpense

    val breakdown = remember(expenses) {
        expenses
            .filter { it.entryType == "EXPENSE" }
            .groupBy { it.category }
            .map { (cat, list) -> cat to list.sumOf { it.amount } }
            .sortedByDescending { it.second }
    }

    // Build honest monthly chart directly from recorded ledger entries (no fabricated pacing weights)
    val monthlyBars = remember(expenses) {
        val months = listOf(
            "Aug" to "-08-",
            "Sep" to "-09-",
            "Oct" to "-10-",
            "Nov" to "-11-",
            "Dec" to "-12-"
        )
        months.map { (label, isoPart) ->
            val inc = expenses
                .filter { it.entryType == "INCOME" && (it.dateLabel.contains(label, ignoreCase = true) || it.dateLabel.contains(isoPart)) }
                .sumOf { it.amount }
            val exp = expenses
                .filter { it.entryType == "EXPENSE" && (it.dateLabel.contains(label, ignoreCase = true) || it.dateLabel.contains(isoPart)) }
                .sumOf { it.amount }
            MonthlyFinanceBar(label, inc, exp)
        }
    }

    val donutColors = remember {
        listOf(
            Color(0xFF67A82E), // Labour green
            Color(0xFFF5B83D), // Seeds harvest yellow
            Color(0xFF1D9E8A), // Irrigation teal
            Color(0xFF1F6F43), // Forest green
            Color(0xFF9AC93E)  // Fresh lime-olive
        )
    }
    val donutSegments = remember(breakdown) {
        breakdown.mapIndexed { idx, (category, amount) ->
            DonutSegment(
                label = category,
                amount = amount,
                color = donutColors[idx % donutColors.size]
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
    ) {
        // Header matching Reference 2 Screen 2: Green sprout icon + bold "My farm" + outlined Calendar pill + avatar shortcut
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Eco,
                    contentDescription = null,
                    tint = colors.forest,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (lang == "ta") "என் பண்ணை" else "My farm",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = 29.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.card,
                    border = BorderStroke(1.dp, colors.cardBorder),
                    shadowElevation = if (colors.isDark) 0.dp else 2.dp,
                    modifier = Modifier
                        .clip(CircleShape)
                        .thulirPressScale(onClick = onOpenCropCalendar)
                        .defaultMinSize(minHeight = 42.dp)
                        .testTag("my_farm_calendar_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.CalendarMonth,
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (lang == "ta") "நாட்காட்டி" else "Calendar",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textPrimary
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, colors.cardBorder, CircleShape)
                        .clickable(onClick = onOpenProfile)
                        .testTag("farm_tool_profile")
                ) {
                    PhotoAsset(
                        imageKey = "avatar_arulselvan",
                        contentDescription = "Open profile",
                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(
                start = 0.dp,
                end = 0.dp,
                top = 2.dp,
                bottom = bottomDockPadding + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 3 Elevated Square-Rounded Quick Farm Tool Cards (Weather & mandi, Services, Prices)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FarmToolQuickTile(
                        label = if (lang == "ta") "வானிலை &\nமண்டி" else "Weather &\nmandi",
                        icon = Icons.Outlined.WbCloudy,
                        onClick = onOpenWeatherMandi,
                        testTag = "farm_tool_weather",
                        modifier = Modifier.weight(1f)
                    )
                    FarmToolQuickTile(
                        label = if (lang == "ta") "பண்ணை\nசேவைகள்" else "Services",
                        icon = Icons.Outlined.Handyman,
                        onClick = onOpenFarmServices,
                        testTag = "farm_tool_services",
                        modifier = Modifier.weight(1f)
                    )
                    FarmToolQuickTile(
                        label = if (lang == "ta") "விலை\nஒப்பீடு" else "Prices",
                        icon = Icons.AutoMirrored.Outlined.TrendingUp,
                        onClick = onOpenPriceCompare,
                        testTag = "farm_tool_prices",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Rounded pill Season Selector Card
            item {
                ThulirElevatedCard(
                    onClick = { selectedSeasonIdx = (selectedSeasonIdx + 1) % seasons.size },
                    cornerRadius = 26.dp,
                    elevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("season_selector_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 50.dp)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Grass,
                            contentDescription = null,
                            tint = colors.forest,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = seasons[selectedSeasonIdx],
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            Icons.Outlined.KeyboardArrowDown,
                            contentDescription = "Switch season",
                            tint = colors.textSecondary
                        )
                    }
                }
            }

            // Organic Full-Bleed Deep Emerald Season Profit Wave Hero + Overlapping Golden Paddy Stalks
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(OrganicWaveBandShape(topWaveDp = 14.dp, bottomWaveDp = 16.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(DeepGreen, ForestGreen, DeepGreen)
                                )
                            )
                    ) {
                        // Subtle light emerald wave sheen
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val sheen = Path().apply {
                                moveTo(0f, size.height * 0.78f)
                                cubicTo(
                                    size.width * 0.30f, size.height * 0.50f,
                                    size.width * 0.65f, size.height * 0.96f,
                                    size.width, size.height * 0.60f
                                )
                                lineTo(size.width, size.height)
                                lineTo(0f, size.height)
                                close()
                            }
                            drawPath(sheen, color = Color(0x22B6E04B))
                        }

                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(start = 22.dp, end = 140.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (lang == "ta") "பருவ லாபம்" else "Season profit",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 18.sp
                                ),
                                color = CanvasWhite.copy(alpha = 0.94f)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = formatRupees(seasonProfit),
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontSize = 38.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = CanvasWhite,
                                maxLines = 1
                            )
                        }
                    }

                    // Golden paddy stalks bursting gracefully across the right edge
                    GoldenPaddyStalkArt(
                        modifier = Modifier
                            .size(width = 164.dp, height = 162.dp)
                            .align(Alignment.CenterEnd)
                            .offset(x = 8.dp, y = (-4).dp)
                    )
                }
            }

            // Season Balance Card with Live Grouped Monthly Vertical Bar Chart
            item {
                ThulirElevatedCard(
                    cornerRadius = 24.dp,
                    elevation = 8.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = if (lang == "ta") "பருவ கணக்கு" else "Season balance",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            ),
                            color = colors.textPrimary
                        )
                        Spacer(Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Income Column
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF5FA832))
                                    )
                                    Spacer(Modifier.width(7.dp))
                                    Text(
                                        text = if (lang == "ta") "வருமானம்" else "Income",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = colors.textSecondary
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = formatRupees(totalIncome),
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 22.sp
                                    ),
                                    color = colors.forest
                                )
                            }

                            VerticalDivider(
                                modifier = Modifier
                                    .height(42.dp)
                                    .padding(horizontal = 12.dp),
                                color = colors.cardBorder
                            )

                            // Expenses Column
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(HarvestYellow)
                                    )
                                    Spacer(Modifier.width(7.dp))
                                    Text(
                                        text = if (lang == "ta") "செலவுகள்" else "Expenses",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = colors.textSecondary
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = formatRupees(totalExpense),
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 22.sp
                                    ),
                                    color = Color(0xFFC47D12)
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        if (expenses.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.warmSurface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = Bilingual.pick(
                                        lang,
                                        "Private ledger starts at ₹0. Add your recorded cash income and expenses below to track actual profit.",
                                        "தனிப்பட்ட கணக்கு ₹0-இல் தொடங்கும். உண்மையான லாபத்தைக் கணக்கிட உங்கள் வரவு மற்றும் செலவுகளைக் கீழே சேர்க்கவும்."
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        } else {
                            SeasonMonthlyBarChart(bars = monthlyBars)
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = Bilingual.pick(
                                lang,
                                "Profit = recorded income − recorded expenses. Unsold stock and accepted offers are not cash income.",
                                "லாபம் = பதிவு செய்யப்பட்ட வருமானம் − செலவுகள். விற்கப்படாத இருப்பு மற்றும் ஒப்புக்கொண்ட சலுகைகள் ரொக்க வருமானம் அல்ல."
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }

            // Expense Breakdown Card with Animated Donut Chart + Category Legend + Fresh Lime "+ Add entry" Pill
            item {
                ThulirElevatedCard(
                    cornerRadius = 24.dp,
                    elevation = 8.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (lang == "ta") "செலவு விவரம்" else "Expense breakdown",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp
                                ),
                                color = colors.textPrimary
                            )
                            Text(
                                text = if (showAllEntries) {
                                    if (lang == "ta") "விளக்கப்படம்" else "Chart"
                                } else {
                                    if (lang == "ta") "பதிவுகள் (${expenses.size})" else "Entries (${expenses.size})"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = colors.forest,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { showAllEntries = !showAllEntries }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("toggle_entries_view")
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        if (expenses.isEmpty()) {
                            Text(
                                text = Bilingual.pick(
                                    lang,
                                    "No ledger entries recorded yet. Tap Add entry to record farm, season, date, category, amount, and transaction type.",
                                    "இன்னும் கணக்கு பதிவுகள் இல்லை. பண்ணை, பருவம், தேதி, வகை மற்றும் தொகையைச் சேர்க்க 'கணக்கு சேர்' என்பதைத் தட்டவும்."
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                        } else if (!showAllEntries) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ExpenseDonutChart(
                                    segments = donutSegments,
                                    totalDisplay = formatRupees(totalExpense),
                                    centerSubtitle = if (lang == "ta") "மொத்தம்" else "Total",
                                    modifier = Modifier.size(134.dp)
                                )
                                Spacer(Modifier.width(16.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    if (donutSegments.isEmpty()) {
                                        Text(
                                            text = Bilingual.pick(lang, "No expense entries yet.", "இன்னும் செலவுப் பதிவுகள் இல்லை."),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.textSecondary
                                        )
                                    } else {
                                        donutSegments.take(4).forEach { seg ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(10.dp)
                                                        .clip(CircleShape)
                                                        .background(seg.color)
                                                )
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    text = seg.label,
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                                    color = colors.textPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Text(
                                                    text = formatRupees(seg.amount),
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = colors.textPrimary
                                                )
                                            }
                                        }
                                    }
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
                                            text = listOf(entry.dateLabel, entry.season, entry.note)
                                                .filter { it.isNotBlank() }
                                                .joinToString(" · "),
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

                        Spacer(Modifier.height(18.dp))

                        // Fresh Lime "+ Add entry" pill CTA matching Reference 2 Screen 2
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = colors.lime,
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .thulirPressScale { showAddSheet = true }
                                    .defaultMinSize(minWidth = 176.dp, minHeight = 48.dp)
                                    .testTag("add_expense_entry_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.Add,
                                        contentDescription = null,
                                        tint = TextCharcoal,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (lang == "ta") "கணக்கு சேர்" else "Add entry",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = TextCharcoal
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // 28b — Add Expense / Income Modal Bottom Sheet (Private Ledger: farm, season, date, category, amount, type)
    if (showAddSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var entryType by remember { mutableStateOf("EXPENSE") }
        var amountText by remember { mutableStateOf("") }
        val categories = listOf("Labour", "Seeds", "Irrigation", "Fertilizer", "Harvest sale")
        var selectedCatIdx by remember { mutableIntStateOf(0) }
        var farmName by remember { mutableStateOf("") }
        var dateText by remember {
            mutableStateOf(
                runCatching { LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM", Locale.US)) }
                    .getOrDefault("Today")
            )
        }
        var cropText by remember { mutableStateOf(profile.crops.firstOrNull().orEmpty()) }
        var noteText by remember { mutableStateOf("") }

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
                        text = Bilingual.pick(lang, "New private ledger entry", "புதிய பண்ணைக் கணக்குப் பதிவு"),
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
                    placeholder = { Text("Enter cash amount") },
                    leadingIcon = { Text("₹", style = MaterialTheme.typography.titleMedium, color = colors.textSecondary) },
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

                OutlinedTextField(
                    value = farmName,
                    onValueChange = { farmName = it },
                    label = { Text("Farm / Plot") },
                    placeholder = { Text("e.g., East field · 2 acres") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("expense_farm_input")
                )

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
                        placeholder = { Text("e.g., Paddy") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Note (optional)") },
                    placeholder = { Text("Cash paid or received details") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                ThulirPrimaryPillButton(
                    text = if (entryType == "INCOME") "Save income" else "Save expense",
                    icon = Icons.Rounded.Check,
                    enabled = (amountText.toDoubleOrNull() ?: 0.0) > 0.0,
                    onClick = {
                        val amt = amountText.toDoubleOrNull() ?: 0.0
                        if (amt > 0.0) {
                            val farmPrefix = farmName.trim().ifBlank { "Main farm" }
                            onAddExpense(
                                ExpenseEntry(
                                    entryType = entryType,
                                    category = categories[selectedCatIdx],
                                    crop = cropText.trim().ifBlank { "Paddy" },
                                    amount = amt,
                                    dateLabel = dateText.trim().ifBlank { "Today" },
                                    note = noteText.trim(),
                                    season = "$farmPrefix · ${seasons[selectedSeasonIdx]}"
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
private fun FarmToolQuickTile(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalThulirColors.current
    ThulirElevatedCard(
        onClick = onClick,
        cornerRadius = 18.dp,
        elevation = 5.dp,
        modifier = modifier
            .defaultMinSize(minHeight = 84.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.forest,
                modifier = Modifier.size(26.dp)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    lineHeight = 15.sp
                ),
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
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

    val savedSchemes = remember(bookmarks) {
        val ids = bookmarks.filter { it.itemType == "SCHEME" }.map { it.targetId }.toSet()
        SeedCatalog.schemes.filter { it.id in ids }
    }
    val savedListings = remember(bookmarks) {
        bookmarks.filter { it.itemType == "LISTING" }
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
                    if (savedSchemes.isEmpty()) {
                        item {
                            EmptySavedIllustration(
                                title = Bilingual.pick(lang, "No saved schemes yet", "சேமித்த திட்டங்கள் இன்னும் இல்லை"),
                                subtitle = Bilingual.pick(
                                    lang,
                                    "Bookmark schemes from the Schemes tab to keep their document checklists handy.",
                                    "ஆவண சரிபார்ப்புப் பட்டியலை எளிதாகக் காண திட்டங்கள் பிரிவில் சேமிக்கவும்."
                                ),
                                actionLabel = Bilingual.pick(lang, "Manage offline data", "ஆஃப்லைன் தரவு"),
                                onAction = onOpenOfflineData
                            )
                        }
                    } else {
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
                                        DeadlinePill(Bilingual.pick(lang, scheme.noticeStatusEn, scheme.noticeStatusTa))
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
                                        VerifiedPill(Bilingual.pick(lang, "Topic match · Verify locally", "தலைப்புப் பொருத்தம்"))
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
                        items(savedListings, key = { it.id }) { item ->
                            ThulirCard(
                                onClick = { onOpenListing(item.targetId) },
                                cornerRadius = 20.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(item.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
                                    if (item.subtitle.isNotBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = colors.forest)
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
    val avgRatingDisplay = remember(reviews) {
        if (reviews.isEmpty()) "—" else {
            val rounded = ((reviews.sumOf { it.rating }.toDouble() / reviews.size) * 10).toInt() / 10.0
            "$rounded"
        }
    }
    val starBreakdown = remember(reviews) {
        (5 downTo 1).map { star ->
            val pct = if (reviews.isEmpty()) 0f else reviews.count { it.rating == star }.toFloat() / reviews.size.toFloat()
            star to pct
        }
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
            // Rating summary + real 5..1 bars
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
                                text = avgRatingDisplay,
                                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 36.sp, fontWeight = FontWeight.Bold),
                                color = colors.textPrimary
                            )
                            Row {
                                val filledCount = if (reviews.isEmpty()) 0 else (reviews.sumOf { it.rating }.toDouble() / reviews.size).toInt()
                                repeat(5) { idx ->
                                    Icon(
                                        imageVector = if (idx < filledCount) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                        contentDescription = null,
                                        tint = HarvestYellow,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${reviews.size} verified reviews",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        Spacer(Modifier.width(20.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            starBreakdown.forEach { (star, pct) ->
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

            if (sortedReviews.isEmpty()) {
                item {
                    ThulirCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "No reviews yet for $sellerName",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Reviews appear here once verified buyers submit feedback after a real marketplace transaction.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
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

                Text(
                    text = "Share feedback about your actual transaction with $sellerName.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )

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
// 31 — Farmer Profile (Reference 2 Screen 3)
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
    onOpenAdmin: () -> Unit,
    cropTasks: List<CropTask> = emptyList(),
    schemeProgressCount: Int = 0
) {
    BackHandler(onBack = onBack)
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = My listings, 1 = Activity

    val shownListings = myListings
    val displayLocation = listOf(profile.village, profile.district)
        .filter { it.isNotBlank() }
        .distinct()
        .joinToString(" · ")
        .ifBlank { "Nagapattinam" }
    val displayName = profile.fullName.ifBlank { Bilingual.pick(lang, "Farmer profile", "விவசாயி சுயவிவரம்") }

    // Compute live Farm Health Score & activity count purely from real user state
    val completedTasks = remember(cropTasks) { cropTasks.count { it.completed } }
    val totalTasks = remember(cropTasks) { cropTasks.size }
    val farmHealthScore = remember(profile, completedTasks, totalTasks, schemeProgressCount, myListings) {
        var score = 40
        if (profile.verified) score += 12
        if (profile.district.isNotBlank()) score += 8
        if (profile.village.isNotBlank()) score += 6
        if (profile.crops.isNotEmpty()) score += 6
        if (totalTasks > 0) {
            score += ((completedTasks.toFloat() / totalTasks.toFloat()) * 16f).toInt()
        }
        score += (schemeProgressCount.coerceAtMost(4) * 2)
        score += (myListings.size.coerceAtMost(2) * 2)
        score.coerceIn(0, 100)
    }
    val activeStreakDays = remember(completedTasks, schemeProgressCount, myListings) {
        (completedTasks + schemeProgressCount + myListings.size).coerceAtLeast(0)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
    ) {
        // Header matching Reference 2 Screen 3: Back + Person icon + "Profile" + outlined "Settings" pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.textPrimary
                    )
                }
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = null,
                    tint = colors.textPrimary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (lang == "ta") "சுயவிவரம்" else "Profile",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 27.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = colors.textPrimary
                )
            }
            Surface(
                shape = CircleShape,
                color = colors.card,
                border = BorderStroke(1.dp, colors.cardBorder),
                shadowElevation = if (colors.isDark) 0.dp else 2.dp,
                modifier = Modifier
                    .padding(end = 6.dp)
                    .clip(CircleShape)
                    .thulirPressScale(onClick = onOpenSettings)
                    .defaultMinSize(minHeight = 42.dp)
                    .testTag("profile_settings_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Outlined.Settings,
                        contentDescription = "Settings",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (lang == "ta") "அமைப்புகள்" else "Settings",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textPrimary
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Full-bleed curved paddy landscape cover + left-aligned overlapping circular avatar + farmer identity
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        PhotoAsset(
                            imageKey = "splash_sunrise",
                            contentDescription = "Farm landscape cover",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(152.dp)
                                .clip(OrganicBottomWaveShape(waveDepthDp = 26.dp))
                        )
                        // Left-aligned overlapping farmer portrait with crisp white ring
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 20.dp)
                                .offset(y = 26.dp)
                                .size(92.dp)
                                .shadow(8.dp, CircleShape)
                                .clip(CircleShape)
                                .background(CanvasWhite)
                                .padding(3.5.dp)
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

                    Spacer(Modifier.height(34.dp))

                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = displayName,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = colors.textPrimary
                            )
                            if (profile.verified) {
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Verified farmer",
                                    tint = colors.forest,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = colors.forest,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = displayLocation,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = colors.textSecondary
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Eco,
                                contentDescription = null,
                                tint = colors.forest,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "${profile.crops.firstOrNull() ?: "Paddy"} · ${profile.landSizeAcres.toInt()} acres",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }

            // Deep-Green Farm Health Score Card with Animated Lime Progress Ring
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(DeepGreen, ForestGreen, DeepGreen)
                            )
                        )
                ) {
                    // Subtle organic wave accent inside card
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val wave = Path().apply {
                            moveTo(0f, size.height * 0.72f)
                            cubicTo(
                                size.width * 0.35f, size.height * 0.42f,
                                size.width * 0.65f, size.height * 0.98f,
                                size.width, size.height * 0.62f
                            )
                            lineTo(size.width, size.height)
                            lineTo(0f, size.height)
                            close()
                        }
                        drawPath(wave, color = Color(0x1EB6E04B))
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (lang == "ta") "பண்ணை நலன்\nமதிப்பெண்" else "Farm health\nscore",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontSize = 23.sp,
                                    lineHeight = 28.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = CanvasWhite
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (lang == "ta") {
                                    "$completedTasks/$totalTasks பயிர் நிலைகள் நிறைவு"
                                } else {
                                    "$completedTasks of $totalTasks crop stages done"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = CanvasWhite.copy(alpha = 0.84f)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        FarmHealthRing(
                            score = farmHealthScore,
                            modifier = Modifier.size(96.dp)
                        )
                    }
                }
            }

            // Achievements Section with Thulir Buddy Trophy Mascot + Streak
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = if (lang == "ta") "சாதனைகள்" else "Achievements",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = colors.textPrimary,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    ThulirElevatedCard(
                        cornerRadius = 24.dp,
                        elevation = 7.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.weight(1.25f),
                                contentAlignment = Alignment.Center
                            ) {
                                ThulirBuddyMascot(
                                    holdingTrophy = true,
                                    modifier = Modifier.size(width = 124.dp, height = 104.dp)
                                )
                            }
                            VerticalDivider(
                                modifier = Modifier
                                    .height(74.dp)
                                    .padding(horizontal = 8.dp),
                                color = colors.cardBorder
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = Color(0xFFFF6D1F),
                                    modifier = Modifier.size(34.dp)
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = if (lang == "ta") "$activeStreakDays நாள்" else "$activeStreakDays day",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 22.sp
                                    ),
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = if (lang == "ta") "தொடர்ச்சி" else "streak",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }

            // 2x2 Navigation Action Grid matching Reference 2 Screen 3
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProfileNavGridCard(
                            label = if (lang == "ta") "என் விற்பனைகள்" else "My listings",
                            icon = Icons.Outlined.Storefront,
                            onClick = onOpenMyListings,
                            testTag = "profile_my_listings_card",
                            modifier = Modifier.weight(1f)
                        )
                        ProfileNavGridCard(
                            label = if (lang == "ta") "சேமித்தவை" else "Saved items",
                            icon = Icons.Outlined.BookmarkBorder,
                            onClick = onOpenSaved,
                            testTag = "profile_saved_card",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProfileNavGridCard(
                            label = if (lang == "ta") "மதிப்புரைகள்" else "Reviews",
                            icon = Icons.Outlined.StarBorder,
                            onClick = onOpenReviews,
                            testTag = "profile_reviews_card",
                            modifier = Modifier.weight(1f)
                        )
                        ProfileNavGridCard(
                            label = if (lang == "ta") "உதவி & ஆதரவு" else "Help & support",
                            icon = Icons.Outlined.SupportAgent,
                            onClick = onOpenSettings,
                            testTag = "profile_help_card",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Admin Dashboard card for admin account
            if (isAdminUser) {
                item {
                    ThulirElevatedCard(
                        onClick = onOpenAdmin,
                        cornerRadius = 20.dp,
                        elevation = 5.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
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

            // Preserved Segmented My listings | Activity section
            item {
                Surface(
                    shape = CircleShape,
                    color = colors.card,
                    border = BorderStroke(1.dp, colors.cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(modifier = Modifier.padding(4.dp)) {
                        listOf("My listings", "Activity").forEachIndexed { idx, label ->
                            val active = selectedTab == idx
                            Surface(
                                shape = CircleShape,
                                color = if (active) LimeAccent else Color.Transparent,
                                shadowElevation = 0.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp)
                                    .clip(CircleShape)
                                    .clickable { selectedTab = idx }
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold
                                        ),
                                        color = if (active) TextCharcoal else colors.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (selectedTab == 0) {
                if (shownListings.isEmpty()) {
                    item {
                        ThulirElevatedCard(
                            onClick = onOpenMyListings,
                            cornerRadius = 22.dp,
                            elevation = 5.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = Bilingual.pick(lang, "No active listings yet", "இன்னும் செயலில் உள்ள விற்பனைகள் இல்லை"),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = Bilingual.pick(
                                        lang,
                                        "Publish produce, seeds, cattle, or equipment from My Listings to see them here.",
                                        "உங்கள் விற்பனைப் பட்டியல்களை இங்கே காண 'என் விற்பனைகள்' பகுதியில் பதிவிடவும்."
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                } else {
                    items(shownListings.take(2), key = { it.id }) { listing ->
                        ThulirElevatedCard(
                            onClick = { onOpenListing(listing.id) },
                            cornerRadius = 22.dp,
                            elevation = 5.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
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
                }

                item {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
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
                    ThulirElevatedCard(
                        cornerRadius = 22.dp,
                        elevation = 5.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Recent farm activity", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
                            Text("• Completed $completedTasks of $totalTasks crop calendar stages", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                            Text("• Checked $schemeProgressCount scheme checklist documents", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                            Text("• ${shownListings.size} active marketplace listings in $displayLocation", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileNavGridCard(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalThulirColors.current
    ThulirElevatedCard(
        onClick = onClick,
        cornerRadius = 18.dp,
        elevation = 5.dp,
        modifier = modifier
            .defaultMinSize(minHeight = 56.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.textPrimary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
