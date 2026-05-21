package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.scale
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainFeedScreen(
    viewModel: FeedViewModel,
    modifier: Modifier = Modifier
) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val isPaid by viewModel.isPaid.collectAsState()
    val credits by viewModel.credits.collectAsState()
    val newsUsed by viewModel.newsUsed.collectAsState()
    val feedList by viewModel.feedList.collectAsState()
    val activeFilter by viewModel.activeFilter.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val savedLocationsSet by viewModel.savedLocations.collectAsState()
    val savedRoutesSet by viewModel.savedRoutes.collectAsState()

    var showUpsellSheet by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showWeatherFilterSheet by remember { mutableStateOf(false) }
    var showTransitFilterSheet by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Listen to ViewModel UI Effects
    LaunchedEffect(key1 = true) {
        viewModel.uiEffects.collect { effect ->
            when (effect) {
                is UiEffect.ShowUpsellSheet -> {
                    showUpsellSheet = true
                }
                is UiEffect.ShowToast -> {
                    // Quick visual toast simulation inside UI
                }
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "StatHub MY",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = (-0.2).sp
                            )
                        )
                        Text(
                            text = "SEMASA • LIVE MALAYSIA FEED",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFF49454F),
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showSettingsDialog = true },
                        modifier = Modifier.testTag("settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Tetapan",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            if (isLoggedIn) {
                Surface(
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, Color(0xFFCAC4D0).copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MainPrimaryLight.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = MainPrimaryLight,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = viewModel.userName.collectAsState().value,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = if (isPaid) "Semasa Plus ✨" else "Simpanan: $credits 🪙 | Berita hari ini: $newsUsed/3",
                                    fontSize = 12.sp,
                                    color = if (isPaid) SemasaAmber else Color.Gray,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        if (!isPaid) {
                            Button(
                                onClick = { showUpsellSheet = true },
                                colors = ButtonDefaults.buttonColors(containerColor = SemasaAmber),
                                shape = RoundedCornerShape(50.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                                modifier = Modifier.height(36.dp).testTag("plus_upgrade_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Semasa Plus", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(50.dp),
                                color = SemasaAmber.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, SemasaAmber)
                            ) {
                                Text(
                                    text = "PLUS AKTIF",
                                    color = SemasaAmber,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Horizontal scrollable tags filter
            FilterChipsRow(
                activeFilter = activeFilter,
                onFilterSelected = { filter ->
                    viewModel.setFilter(filter)
                },
                onOpenWeatherFilter = { showWeatherFilterSheet = true },
                onOpenTransitFilter = { showTransitFilterSheet = true }
            )

            // Combined feed scroll
            val filteredFeed = remember(feedList, activeFilter) {
                if (activeFilter == "Semua") {
                    feedList
                } else {
                    feedList.filter { it.botId == activeFilter }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1.0f)
                    .fillMaxWidth()
            ) {
                if (isRefreshing && filteredFeed.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(strokeWidth = 3.dp)
                    }
                } else if (filteredFeed.isEmpty()) {
                    EmptyFeedState(
                        onRefresh = { viewModel.refreshFeedList() }
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("feed_list"),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (activeFilter == "Semua") {
                            item(key = "stathub_highlights") {
                                StatHubHighlightsSection()
                            }
                        }

                        // If user is not logged in, only show exactly 3 teaser card items
                        val visibleFeed = if (isLoggedIn) filteredFeed else filteredFeed.take(3)

                        items(visibleFeed, key = { it.id }) { card ->
                            AnimatedFeedItem(
                                card = card,
                                isLoggedIn = isLoggedIn,
                                isPaid = isPaid,
                                onSummaryClicked = { viewModel.requestSummary(card) }
                            )
                        }

                        // Locked teaser banner for guest mode
                        if (!isLoggedIn) {
                            item {
                                LockedTeaserView(
                                    onLoginClicked = {
                                        viewModel.login("Fahim Zahar", "fahimzahar94@gmail.com")
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Upsell alert card sheet
    if (showUpsellSheet) {
        Dialog(onDismissRequest = { showUpsellSheet = false }) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 12.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .testTag("upsell_dialog")
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🪙 Kredit AI Habis",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SemasaAmber,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Had percuma anda telah dicapai. Mahu teruskan tanpa sempadan?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = SemasaAmber.copy(alpha = 0.08f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = SemasaAmber,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Semasa Plus",
                                    fontWeight = FontWeight.Bold,
                                    color = SemasaAmber,
                                    fontSize = 15.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("• Rumusan AI Tanpa Had untuk berita, cuaca, petrol & transit", fontSize = 13.sp)
                            Text("• Makluman Amaran Cuaca Terus (Push Alerts)", fontSize = 13.sp)
                            Text("• Simpan 3 Laluan Transit & 3 Daerah tersuai", fontSize = 13.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            viewModel.subscribe()
                            showUpsellSheet = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SemasaAmber),
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("Semasa Plus — RM4.99/bulan", fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = {
                            viewModel.addCredits(10)
                            showUpsellSheet = false
                        },
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("Dapatkan +10 Kredit AI Percuma", fontWeight = FontWeight.SemiBold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    TextButton(onClick = { showUpsellSheet = false }) {
                        Text("Teruskan tanpa AI", color = Color.Gray)
                    }
                }
            }
        }
    }

    // Weather filter settings dialog
    if (showWeatherFilterSheet) {
        Dialog(onDismissRequest = { showWeatherFilterSheet = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Tapis Cuaca",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = BotCuaca
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Simpan daerah ramalan cuaca:",
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    listOf("Petaling Jaya", "Kuala Lumpur", "Shah Alam", "Klang", "Gombak").forEach { loc ->
                        val hasLoc = savedLocationsSet.contains(loc)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (hasLoc) {
                                        viewModel.removeLocation(loc)
                                    } else {
                                        viewModel.addLocation(loc)
                                    }
                                }
                                .padding(vertical = 8.dp)
                        ) {
                            Checkbox(
                                checked = hasLoc,
                                onCheckedChange = {
                                    if (hasLoc) viewModel.removeLocation(loc) else viewModel.addLocation(loc)
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = loc, fontSize = 15.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            showWeatherFilterSheet = false
                            viewModel.refreshFeedList()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BotCuaca),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Simpan & Kemaskini")
                    }
                }
            }
        }
    }

    // Transit Filter Dialog
    if (showTransitFilterSheet) {
        Dialog(onDismissRequest = { showTransitFilterSheet = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Tapis Laluan Transit",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = BotTransit
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Pilih laluan rapid-bus-kl yang aktif:",
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    TransitSimulator.routes.forEach { r ->
                        val hasRoute = savedRoutesSet.contains(r.routeId)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (hasRoute) {
                                        viewModel.removeRoute(r.routeId)
                                    } else {
                                        viewModel.addRoute(r.routeId)
                                    }
                                }
                                .padding(vertical = 8.dp)
                        ) {
                            Checkbox(
                                checked = hasRoute,
                                onCheckedChange = {
                                    if (hasRoute) viewModel.removeRoute(r.routeId) else viewModel.addRoute(r.routeId)
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(text = "${r.shortName} (${r.routeId})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(text = r.longName, color = Color.Gray, fontSize = 11.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            showTransitFilterSheet = false
                            viewModel.refreshFeedList()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BotTransit),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Simpan Maklumat")
                    }
                }
            }
        }
    }

    // Settings Profile Dialog
    if (showSettingsDialog) {
        Dialog(onDismissRequest = { showSettingsDialog = false }) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Tetapan Profil",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    if (isLoggedIn) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                            modifier = Modifier.size(64.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = viewModel.userName.collectAsState().value,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = viewModel.userEmail.collectAsState().value,
                            color = Color.Gray,
                            fontSize = 14.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Versi Semasa Plus", fontWeight = FontWeight.Medium)
                            Switch(
                                checked = isPaid,
                                onCheckedChange = { checked ->
                                    if (checked) viewModel.subscribe() else viewModel.unsubscribe()
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = SemasaAmber)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Kredit AI Semasa", fontWeight = FontWeight.Medium)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("$credits 🪙", fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(8.dp))
                                TextButton(onClick = { viewModel.addCredits(10) }) {
                                    Text("+10 Perkakas")
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                viewModel.logout()
                                showSettingsDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            shape = RoundedCornerShape(50.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Log Keluar dari Semasa", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Text(
                            text = "Anda menggunakan mod tetamu tanpa log masuk.",
                            textAlign = TextAlign.Center,
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                viewModel.login("Fahim Zahar", "fahimzahar94@gmail.com")
                                showSettingsDialog = false
                            },
                            shape = RoundedCornerShape(50.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Log Masuk Segera")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    TextButton(onClick = { showSettingsDialog = false }) {
                        Text("Tutup", color = Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
fun FilterChipsRow(
    activeFilter: String,
    onFilterSelected: (String) -> Unit,
    onOpenWeatherFilter: () -> Unit,
    onOpenTransitFilter: () -> Unit
) {
    val filters = listOf(
        "Semua" to "Semua",
        "fuelprice" to "⛽ @FuelMY",
        "news" to "📰 @BeritaMY",
        "weather" to "🌦️ @CuacaMY",
        "transit" to "🚉 @TransitMY"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        LazyRow(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filters) { (id, label) ->
                val isSelected = activeFilter == id
                FilterChip(
                    selected = isSelected,
                    onClick = { onFilterSelected(id) },
                    label = { Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold) },
                    shape = RoundedCornerShape(50.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = when (id) {
                            "fuelprice" -> BotFuel.copy(alpha = 0.15f)
                            "news" -> BotBerita.copy(alpha = 0.15f)
                            "weather" -> BotCuaca.copy(alpha = 0.15f)
                            "transit" -> BotTransit.copy(alpha = 0.15f)
                            else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        },
                        selectedLabelColor = when (id) {
                            "fuelprice" -> BotFuel
                            "news" -> BotBerita
                            "weather" -> BotCuaca
                            "transit" -> BotTransit
                            else -> MaterialTheme.colorScheme.primary
                        }
                    )
                )
            }
        }

        // Contextual Filter Settings Button
        if (activeFilter == "weather") {
            IconButton(
                onClick = onOpenWeatherFilter,
                modifier = Modifier.padding(end = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = "Tapis Lokasi Cuaca",
                    tint = BotCuaca
                )
            }
        }

        if (activeFilter == "transit") {
            IconButton(
                onClick = onOpenTransitFilter,
                modifier = Modifier.padding(end = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = "Tapis Laluan Bas",
                    tint = BotTransit
                )
            }
        }
    }
}


@Composable
fun StatHubHighlightsSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    ) {
        // Core card (Consumer Price Index)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFFEADDFF))
                .padding(20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = "CONSUMER PRICE INDEX",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D),
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "132.8",
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ArrowUpward,
                                contentDescription = null,
                                tint = Color(0xFF21005D),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "1.8% dari bulan lepas",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF21005D)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFD0BCFF))
                            .padding(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = Color(0xFF21005D),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Vector sparkline graph layout
                androidx.compose.foundation.Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp)
                ) {
                    val width = size.width
                    val height = size.height
                    val path = androidx.compose.ui.graphics.Path().apply {
                        moveTo(0f, height * 0.75f)
                        quadraticTo(width * 0.15f, height * 0.6f, width * 0.25f, height * 0.8f)
                        quadraticTo(width * 0.4f, height * 0.35f, width * 0.55f, height * 0.65f)
                        quadraticTo(width * 0.7f, height * 0.2f, width * 0.85f, height * 0.55f)
                        lineTo(width, height * 0.25f)
                    }
                    drawPath(
                        path = path,
                        color = Color(0xFF21005D),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = 3.dp.toPx(),
                            cap = androidx.compose.ui.graphics.StrokeCap.Round
                        )
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // Grid cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFFF3EDF7))
                    .padding(16.dp)
            ) {
                Column {
                    Icon(
                        imageVector = Icons.Default.Groups,
                        contentDescription = null,
                        tint = Color(0xFF6750A4),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "33.4M", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1C1B1F))
                    Text(
                        text = "TOTAL POPULATION",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF49454F),
                        letterSpacing = 0.5.sp
                    )
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFFF3EDF7))
                    .padding(16.dp)
            ) {
                Column {
                    Icon(
                        imageVector = Icons.Default.Work,
                        contentDescription = null,
                        tint = Color(0xFF6750A4),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "3.3%", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1C1B1F))
                    Text(
                        text = "UNEMPLOYMENT",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF49454F),
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(10.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFFF3EDF7))
                    .padding(16.dp)
            ) {
                Column {
                    Icon(
                        imageVector = Icons.Default.Payments,
                        contentDescription = null,
                        tint = Color(0xFF6750A4),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "RM 1.5T", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1C1B1F))
                    Text(
                        text = "NOMINAL GDP",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF49454F),
                        letterSpacing = 0.5.sp
                    )
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White)
                    .border(BorderStroke(1.5.dp, Color(0xFFCAC4D0)), RoundedCornerShape(24.dp))
                    .padding(16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Column {
                    Icon(
                        imageVector = Icons.Default.AddCircle,
                        contentDescription = null,
                        tint = Color(0xFF49454F),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "TAMBAH", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF49454F))
                    Text(
                        text = "METRIK BAHARU",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF49454F),
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}

@Composable
fun AnimatedFeedItem(
    card: FeedCard,
    isLoggedIn: Boolean,
    isPaid: Boolean,
    onSummaryClicked: () -> Unit
) {
    val animScale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "bounce"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .scale(animScale)
    ) {
        when (card) {
            is FeedCard.Fuel -> FuelCardView(card, onSummaryClicked)
            is FeedCard.News -> NewsCardView(card, isLoggedIn, onSummaryClicked)
            is FeedCard.Weather -> WeatherCardView(card, onSummaryClicked)
            is FeedCard.Transit -> TransitCardView(card, onSummaryClicked)
        }
    }
}

@Composable
fun FuelCardView(card: FeedCard.Fuel, onSummaryClicked: () -> Unit) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            // Left border accent
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(BotFuel)
            )

            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                // Header of Fuel Bot
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(BotFuel.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("⛽", fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(card.botName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Kemaskini terbaru • ${card.fuelPrice.date}", color = Color.Gray, fontSize = 11.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Price grid display
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PriceDisplayItem(label = "RON95", price = "RM${card.fuelPrice.ron95}", color = BotFuel)
                    PriceDisplayItem(label = "RON97", price = "RM${card.fuelPrice.ron97}", color = BotBerita)
                    PriceDisplayItem(label = "Diesel", price = "RM${card.fuelPrice.diesel}", color = Color.DarkGray)
                }

                Spacer(modifier = Modifier.height(16.dp))

                AiSummarySection(
                    aiSummary = card.aiSummary,
                    isLoading = card.isLoadingAi,
                    colorAccent = BotFuel,
                    creditCost = "1 kredit",
                    onSummaryClicked = onSummaryClicked
                )
            }
        }
    }
}

@Composable
fun PriceDisplayItem(label: String, price: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            fontWeight = FontWeight.Bold,
            color = Color.Gray,
            fontSize = 12.sp
        )
        Text(
            text = price,
            style = MaterialTheme.typography.displaySmall.copy(
                fontSize = 24.sp,
                color = color
            )
        )
    }
}

@Composable
fun NewsCardView(card: FeedCard.News, isLoggedIn: Boolean, onSummaryClicked: () -> Unit) {
    val context = LocalContext.current
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(BotBerita)
            )

            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                // Header News
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(BotBerita.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("📰", fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(card.botName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("${card.item.source} • ${card.item.pubDate}", color = Color.Gray, fontSize = 11.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = card.item.title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(card.item.link))
                            context.startActivity(intent)
                        },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Baca Lanjut ↗", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                AiSummarySection(
                    aiSummary = card.aiSummary,
                    isLoading = card.isLoadingAi,
                    colorAccent = BotBerita,
                    creditCost = "3 harian",
                    onSummaryClicked = onSummaryClicked
                )
            }
        }
    }
}

@Composable
fun WeatherCardView(card: FeedCard.Weather, onSummaryClicked: () -> Unit) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(BotCuaca)
            )

            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                // Header Weather
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(BotCuaca.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🌦️", fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("${card.botName} • ${card.locationName}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Suhu: ${card.forecast?.minTemp ?: 25}°C - ${card.forecast?.maxTemp ?: 33}°C", color = Color.Gray, fontSize = 11.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Forecast timeline items
                card.forecast?.let { f ->
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ForecastRow(label = "Pagi 🌤️", desc = f.morningForecast ?: "Tiada hujan")
                        ForecastRow(label = "Petang ⛈️", desc = f.afternoonForecast ?: "Ribut petir di beberapa tempat")
                        ForecastRow(label = "Malam ☁️", desc = f.nightForecast ?: "Tiada hujan")
                    }
                }

                // Weather Urgent Warning Banner if active
                card.warning?.let { w ->
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SemasaAmber.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, SemasaAmber)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text("⚠️", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = w.title ?: "AMARAN CUACA",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = SemasaAmber
                                )
                                Text(
                                    text = w.description ?: "Hujan lebat melanda daerah.",
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                    color = Color.DarkGray
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                AiSummarySection(
                    aiSummary = card.aiSummary,
                    isLoading = card.isLoadingAi,
                    colorAccent = BotCuaca,
                    creditCost = "1 kredit",
                    onSummaryClicked = onSummaryClicked
                )
            }
        }
    }
}

@Composable
fun ForecastRow(label: String, desc: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color.Gray)
        Text(text = desc, fontWeight = FontWeight.Medium, fontSize = 13.sp, textAlign = TextAlign.End)
    }
}

@Composable
fun TransitCardView(card: FeedCard.Transit, onSummaryClicked: () -> Unit) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(BotTransit)
            )

            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                // Header Transit
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(BotTransit.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🚉", fontSize = 16.sp)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(card.botName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Maklumat GPS Bas Rapid KL", color = Color.Gray, fontSize = 11.sp)
                        }
                    }

                    // Pulsing LIVE light
                    LivePulsingDot()
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Raw GPS Info (sell the premium translate as instructed!)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        RawTextRow(label = "VEHICLE_ID", value = card.vehicle.vehicleId)
                        RawTextRow(label = "ROUTE_ID", value = card.vehicle.routeId ?: "null")
                        RawTextRow(label = "COORDINATE", value = "${String.format("%.4f", card.vehicle.latitude)}, ${String.format("%.4f", card.vehicle.longitude)}")
                        RawTextRow(label = "BEARING", value = "${card.vehicle.bearing?.toInt() ?: 0}°")
                        RawTextRow(label = "STATUS_CODE", value = card.vehicle.currentStatus)
                        RawTextRow(label = "NEXT_STOP_ID", value = card.vehicle.stopId ?: "Lembah Klang")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                AiSummarySection(
                    aiSummary = card.aiSummary,
                    isLoading = card.isLoadingAi,
                    colorAccent = BotTransit,
                    creditCost = "1 kredit",
                    onSummaryClicked = onSummaryClicked
                )
            }
        }
    }
}

@Composable
fun RawTextRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
            fontSize = 11.sp,
            color = Color.Gray,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = value,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
            fontSize = 11.sp,
            color = Color.DarkGray
        )
    }
}

@Composable
fun AiSummarySection(
    aiSummary: String?,
    isLoading: Boolean,
    colorAccent: Color,
    creditCost: String,
    onSummaryClicked: () -> Unit
) {
    if (isLoading) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = colorAccent, strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.height(4.dp))
                Text("Semasa AI sedang merumus...", fontSize = 11.sp, color = colorAccent)
            }
        }
    } else if (aiSummary == null) {
        Button(
            onClick = onSummaryClicked,
            colors = ButtonDefaults.buttonColors(containerColor = colorAccent.copy(alpha = 0.12f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ai_summary_button")
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = colorAccent,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                "Semasa AI — $creditCost",
                color = colorAccent,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
    } else {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colorAccent.copy(alpha = 0.06f),
            border = BorderStroke(1.dp, colorAccent.copy(alpha = 0.3f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = colorAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Semasa AI ✨",
                        color = colorAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = aiSummary,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                )
            }
        }
    }
}

@Composable
fun LivePulsingDot() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .alpha(alpha)
                .clip(CircleShape)
                .background(Color.Red)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "LIVE",
            color = Color.Red,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun EmptyFeedState(onRefresh: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🌦️⛽📰🚉", fontSize = 48.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Tiada Suapan Ditemui",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Sambungkan peranti ke internet atau cuba refresh ramalan cuaca dan harga minyak terkini.",
            textAlign = TextAlign.Center,
            color = Color.Gray,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onRefresh,
            shape = RoundedCornerShape(50.dp)
        ) {
            Text("Muatkan Semula Suapan")
        }
    }
}

@Composable
fun LockedTeaserView(onLoginClicked: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "🇲🇾 Teroka Selengkapnya",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Masuk tanpa bayaran untuk mendapatkan suapan penuh tanpa had dan 30 kredit percuma Semasa AI!",
                textAlign = TextAlign.Center,
                fontSize = 13.sp,
                color = Color.DarkGray,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onLoginClicked,
                shape = RoundedCornerShape(50.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Log Masuk Dengan Google", fontWeight = FontWeight.Bold)
            }
        }
    }
}
