package com.poortube.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poortube.data.local.VideoCatalog
import com.poortube.data.model.ChildProfile
import com.poortube.data.model.ParentConfig
import com.poortube.data.model.WatchHistoryRecord
import com.poortube.ui.theme.DarkText
import com.poortube.ui.theme.PoorTubeGreen
import com.poortube.ui.theme.PoorTubeOrange
import com.poortube.ui.theme.PoorTubePurple
import com.poortube.ui.theme.PoorTubeRed
import com.poortube.ui.theme.PoorTubeYellow
import com.poortube.ui.theme.SubtitleText
import com.poortube.ui.viewmodel.MathChallenge
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ParentControlScreen(
    isUnlocked: Boolean,
    parentConfig: ParentConfig,
    activeProfile: ChildProfile?,
    profiles: List<ChildProfile>,
    todayMinutesWatched: Int,
    weeklyStats: List<Pair<String, Int>>,
    categoryStats: Map<String, Int>,
    watchHistory: List<WatchHistoryRecord>,
    enteredPin: String,
    pinErrorMessage: String?,
    mathChallenge: MathChallenge,
    onPinDigit: (Char) -> Unit,
    onPinBackspace: () -> Unit,
    onVerifyMath: (Int) -> Boolean,
    onLockParentZone: () -> Unit,
    onUpdateConfig: (ParentConfig) -> Unit,
    onGrantOverride: (Int) -> Unit,
    onClearHistory: () -> Unit,
    onAddNewProfile: (name: String, avatar: String, ageGroup: String, dailyLimit: Int) -> Unit,
    onDeleteProfile: (String) -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isUnlocked) {
        ParentPinGateScreen(
            enteredPin = enteredPin,
            errorMessage = pinErrorMessage,
            mathChallenge = mathChallenge,
            onDigit = onPinDigit,
            onBackspace = onPinBackspace,
            onVerifyMath = onVerifyMath,
            onBack = onBackToHome,
            modifier = modifier
        )
    } else {
        ParentDashboardScreen(
            parentConfig = parentConfig,
            activeProfile = activeProfile,
            profiles = profiles,
            todayMinutesWatched = todayMinutesWatched,
            weeklyStats = weeklyStats,
            categoryStats = categoryStats,
            watchHistory = watchHistory,
            onLockParentZone = onLockParentZone,
            onUpdateConfig = onUpdateConfig,
            onGrantOverride = onGrantOverride,
            onClearHistory = onClearHistory,
            onAddNewProfile = onAddNewProfile,
            onDeleteProfile = onDeleteProfile,
            modifier = modifier
        )
    }
}

@Composable
private fun ParentPinGateScreen(
    enteredPin: String,
    errorMessage: String?,
    mathChallenge: MathChallenge,
    onDigit: (Char) -> Unit,
    onBackspace: () -> Unit,
    onVerifyMath: (Int) -> Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showMathFallback by remember { mutableStateOf(false) }
    var mathInput by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF9FAFC))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Kembali", tint = DarkText)
            }
            Text(
                text = "Area Kontrol Orang Tua",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Box(
            modifier = Modifier
                .size(70.dp)
                .clip(CircleShape)
                .background(Color(0xFFEDE7F6)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = PoorTubePurple,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Masukkan PIN Orang Tua",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText
        )
        Text(
            text = "Hanya untuk Ayah & Bunda (Default: 1234)",
            fontSize = 12.sp,
            color = SubtitleText
        )

        Spacer(modifier = Modifier.height(18.dp))

        // 4 PIN Dots
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(vertical = 10.dp)
        ) {
            for (i in 0 until 4) {
                val isFilled = i < enteredPin.length
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(if (isFilled) PoorTubePurple else Color(0xFFD1D5DB))
                )
            }
        }

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = errorMessage,
                color = PoorTubeRed,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (!showMathFallback) {
            // Numeric Keypad
            val digits = listOf(
                listOf('1', '2', '3'),
                listOf('4', '5', '6'),
                listOf('7', '8', '9'),
                listOf('C', '0', 'B')
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                digits.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        row.forEach { char ->
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        when (char) {
                                            'B' -> onBackspace()
                                            'C' -> {
                                                repeat(enteredPin.length) { onBackspace() }
                                            }
                                            else -> onDigit(char)
                                        }
                                    }
                                    .testTag("keypad_digit_$char")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (char == 'B') {
                                        Icon(
                                            imageVector = Icons.Default.Backspace,
                                            contentDescription = "Hapus",
                                            tint = SubtitleText
                                        )
                                    } else {
                                        Text(
                                            text = if (char == 'C') "Batal" else char.toString(),
                                            fontSize = if (char == 'C') 12.sp else 22.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DarkText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = { showMathFallback = true }) {
                Text(
                    text = "Lupa PIN? Gunakan Tantangan Matematika",
                    fontSize = 12.sp,
                    color = PoorTubePurple,
                    fontWeight = FontWeight.SemiBold
                )
            }
        } else {
            // Math Challenge Box
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth(0.9f)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Tantangan Khusus Orang Tua:",
                        fontSize = 13.sp,
                        color = SubtitleText
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = mathChallenge.question,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PoorTubePurple
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = mathInput,
                        onValueChange = { mathInput = it },
                        placeholder = { Text("Ketik hasil jawaban") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showMathFallback = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Pakai PIN")
                        }
                        Button(
                            onClick = {
                                val ans = mathInput.trim().toIntOrNull()
                                if (ans != null) {
                                    onVerifyMath(ans)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PoorTubePurple),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Masuk", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ParentDashboardScreen(
    parentConfig: ParentConfig,
    activeProfile: ChildProfile?,
    profiles: List<ChildProfile>,
    todayMinutesWatched: Int,
    weeklyStats: List<Pair<String, Int>>,
    categoryStats: Map<String, Int>,
    watchHistory: List<WatchHistoryRecord>,
    onLockParentZone: () -> Unit,
    onUpdateConfig: (ParentConfig) -> Unit,
    onGrantOverride: (Int) -> Unit,
    onClearHistory: () -> Unit,
    onAddNewProfile: (name: String, avatar: String, ageGroup: String, dailyLimit: Int) -> Unit,
    onDeleteProfile: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("📊 Ringkasan", "📜 Riwayat", "🛡️ Keamanan", "👦 Akun Anak")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF9FAFC))
            .testTag("parent_dashboard_screen")
    ) {
        // Dashboard Top Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEDE7F6)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = PoorTubePurple,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Kontrol Orang Tua",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkText
                        )
                        Text(
                            text = "Pemantau Tontonan Harian",
                            fontSize = 11.sp,
                            color = SubtitleText
                        )
                    }
                }

                Button(
                    onClick = onLockParentZone,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F5F9)),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("lock_parent_zone_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Kunci",
                        tint = DarkText,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Kunci Kembali", fontSize = 11.sp, color = DarkText, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Tabs
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.White,
            edgePadding = 16.dp,
            contentColor = PoorTubePurple
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = title,
                            fontSize = 13.sp,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                )
            }
        }

        // Tab Content
        when (selectedTab) {
            0 -> SummaryTab(
                parentConfig = parentConfig,
                todayMinutesWatched = todayMinutesWatched,
                weeklyStats = weeklyStats,
                categoryStats = categoryStats,
                activeProfile = activeProfile,
                onGrantOverride = onGrantOverride
            )
            1 -> WatchHistoryTab(
                watchHistory = watchHistory,
                onClearHistory = onClearHistory
            )
            2 -> SecuritySettingsTab(
                config = parentConfig,
                onUpdateConfig = onUpdateConfig
            )
            3 -> ChildProfilesTab(
                profiles = profiles,
                activeProfile = activeProfile,
                onAddNewProfile = onAddNewProfile,
                onDeleteProfile = onDeleteProfile
            )
        }
    }
}

@Composable
private fun SummaryTab(
    parentConfig: ParentConfig,
    todayMinutesWatched: Int,
    weeklyStats: List<Pair<String, Int>>,
    categoryStats: Map<String, Int>,
    activeProfile: ChildProfile?,
    onGrantOverride: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Quick Status Metric Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Timer, contentDescription = null, tint = PoorTubeOrange, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Total Hari Ini", fontSize = 11.sp, color = SubtitleText)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "$todayMinutesWatched Menit",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkText
                        )
                        Text(
                            text = "Batas: ${activeProfile?.dailyLimitMinutes ?: parentConfig.dailyLimitMinutes} mnt",
                            fontSize = 10.sp,
                            color = SubtitleText
                        )
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Bedtime, contentDescription = null, tint = Color(0xFF3F51B5), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Jam Malam", fontSize = 11.sp, color = SubtitleText)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${parentConfig.bedtimeHour}:00 Malam",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkText
                        )
                        Text(
                            text = if (parentConfig.isCurfewEnabled) "Status: Aktif" else "Nonaktif",
                            fontSize = 10.sp,
                            color = if (parentConfig.isCurfewEnabled) PoorTubeGreen else PoorTubeRed,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Temporary Override Action Row
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9E6)),
                border = androidx.compose.foundation.BorderStroke(1.dp, PoorTubeYellow),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Izin Tambahan Waktu Nonton:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = DarkText
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onGrantOverride(15) },
                            colors = ButtonDefaults.buttonColors(containerColor = PoorTubeOrange),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("+15 Menit", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { onGrantOverride(30) },
                            colors = ButtonDefaults.buttonColors(containerColor = PoorTubeOrange),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("+30 Menit", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Weekly Activity Bar Chart (Last 7 Days)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.BarChart, contentDescription = null, tint = PoorTubePurple, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Aktivitas Tontonan 7 Hari Terakhir",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkText
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))

                    val maxMins = (weeklyStats.maxOfOrNull { it.second } ?: 1).coerceAtLeast(30)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        weeklyStats.forEach { (day, minutes) ->
                            val heightRatio = (minutes.toFloat() / maxMins.toFloat()).coerceIn(0.08f, 1f)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = if (minutes > 0) "${minutes}m" else "-",
                                    fontSize = 9.sp,
                                    color = SubtitleText
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .width(18.dp)
                                        .height((90 * heightRatio).dp)
                                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                        .background(if (minutes > 0) PoorTubePurple else Color(0xFFE2E8F0))
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = day,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkText
                                )
                            }
                        }
                    }
                }
            }
        }

        // Category Breakdown Today
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Rincian Kategori yang Ditonton",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    if (categoryStats.isEmpty()) {
                        Text(
                            text = "Belum ada riwayat tontonan untuk hari ini.",
                            fontSize = 12.sp,
                            color = SubtitleText
                        )
                    } else {
                        categoryStats.forEach { (cat, mins) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "• $cat", fontSize = 12.sp, color = DarkText)
                                Text(text = "$mins menit", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PoorTubePurple)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WatchHistoryTab(
    watchHistory: List<WatchHistoryRecord>,
    onClearHistory: () -> Unit
) {
    val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Riwayat Aktivitas (${watchHistory.size})",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )
            if (watchHistory.isNotEmpty()) {
                TextButton(onClick = onClearHistory) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = PoorTubeRed, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hapus Riwayat", fontSize = 11.sp, color = PoorTubeRed)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (watchHistory.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.History, contentDescription = null, tint = SubtitleText, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Belum Ada Catatan Tontonan", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkText)
                    Text("Setiap video yang ditonton anak akan tercatat di sini secara otomatis.", fontSize = 12.sp, color = SubtitleText, textAlign = TextAlign.Center)
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(watchHistory) { record ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = record.videoTitle,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkText,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${record.profileName} • ${record.category}",
                                    fontSize = 11.sp,
                                    color = SubtitleText
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${record.durationWatchedSec / 60}m ${record.durationWatchedSec % 60}s",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PoorTubePurple
                                )
                                Text(
                                    text = timeFormat.format(Date(record.timestamp)),
                                    fontSize = 10.sp,
                                    color = SubtitleText
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SecuritySettingsTab(
    config: ParentConfig,
    onUpdateConfig: (ParentConfig) -> Unit
) {
    var bedtimeHour by remember { mutableIntStateOf(config.bedtimeHour) }
    var dailyLimit by remember { mutableIntStateOf(config.dailyLimitMinutes) }
    var isCurfewEnabled by remember { mutableStateOf(config.isCurfewEnabled) }
    var newPin by remember { mutableStateOf(config.parentPin) }
    var allowedCategories by remember { mutableStateOf(config.allowedCategories) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Bedtime Curfew Settings (User requested 9 PM)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Batas Jam Malam (Bedtime)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkText)
                            Text("Kunci otomatis pada malam hari untuk keamanan anak", fontSize = 11.sp, color = SubtitleText)
                        }
                        Switch(
                            checked = isCurfewEnabled,
                            onCheckedChange = {
                                isCurfewEnabled = it
                                onUpdateConfig(config.copy(isCurfewEnabled = it))
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = PoorTubePurple)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Pilih Jam Mulai Istirahat:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = DarkText)
                    Spacer(modifier = Modifier.height(6.dp))

                    val hours = listOf(19, 20, 21, 22)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        hours.forEach { hr ->
                            val isSel = (bedtimeHour == hr)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSel) PoorTubePurple else Color(0xFFF1F5F9),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        bedtimeHour = hr
                                        onUpdateConfig(config.copy(bedtimeHour = hr))
                                    }
                            ) {
                                Text(
                                    text = if (hr == 21) "21:00\n(Jam 9)" else "$hr:00",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) Color.White else DarkText,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Daily Watch Limit Settings
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Batas Waktu Tonton Harian", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkText)
                    Text("Membatasi total durasi tonton anak per hari", fontSize = 11.sp, color = SubtitleText)

                    Spacer(modifier = Modifier.height(10.dp))

                    val limits = listOf(15, 30, 45, 60, 90)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        limits.forEach { lim ->
                            val isSel = (dailyLimit == lim)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSel) PoorTubeOrange else Color(0xFFF1F5F9),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        dailyLimit = lim
                                        onUpdateConfig(config.copy(dailyLimitMinutes = lim))
                                    }
                            ) {
                                Text(
                                    text = "$lim Menit",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) Color.White else DarkText,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Allowed Content Categories
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Filter Kategori Halal & Edukatif", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkText)
                    Text("Pilih konten yang diperbolehkan untuk anak", fontSize = 11.sp, color = SubtitleText)

                    Spacer(modifier = Modifier.height(10.dp))

                    VideoCatalog.categories.forEach { cat ->
                        val isAllowed = allowedCategories.contains(cat)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val newSet = allowedCategories.toMutableSet()
                                    if (isAllowed) newSet.remove(cat) else newSet.add(cat)
                                    allowedCategories = newSet
                                    onUpdateConfig(config.copy(allowedCategories = newSet))
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = cat, fontSize = 13.sp, color = DarkText)
                            Switch(
                                checked = isAllowed,
                                onCheckedChange = {
                                    val newSet = allowedCategories.toMutableSet()
                                    if (it) newSet.add(cat) else newSet.remove(cat)
                                    allowedCategories = newSet
                                    onUpdateConfig(config.copy(allowedCategories = newSet))
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = PoorTubeGreen)
                            )
                        }
                    }
                }
            }
        }

        // Change PIN
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Ubah PIN Orang Tua", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkText)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = {
                            if (it.length <= 4 && it.all { ch -> ch.isDigit() }) {
                                newPin = it
                                if (it.length == 4) {
                                    onUpdateConfig(config.copy(parentPin = it))
                                }
                            }
                        },
                        label = { Text("PIN 4 Digit") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Parent Email Configuration
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                var emailInput by remember { mutableStateOf(config.parentEmail) }
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Email Notifikasi Orang Tua", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkText)
                    Text("Alamat email penerima permintaan tambahan waktu anak", fontSize = 11.sp, color = SubtitleText)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = {
                            emailInput = it
                            onUpdateConfig(config.copy(parentEmail = it))
                        },
                        label = { Text("Email Orang Tua") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun ChildProfilesTab(
    profiles: List<ChildProfile>,
    activeProfile: ChildProfile?,
    onAddNewProfile: (name: String, avatar: String, ageGroup: String, dailyLimit: Int) -> Unit,
    onDeleteProfile: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var selectedAvatar by remember { mutableStateOf("🦁") }
    var selectedAgeGroup by remember { mutableStateOf("TK / PAUD (5-7 thn)") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Akun Profil Anak Lokal", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DarkText)
                    Text("Kelola profil masing-masing anak", fontSize = 11.sp, color = SubtitleText)
                }
                Button(
                    onClick = { showAddDialog = !showAddDialog },
                    colors = ButtonDefaults.buttonColors(containerColor = PoorTubePurple),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Tambah", fontSize = 12.sp)
                }
            }
        }

        // Add Profile Box if toggled
        if (showAddDialog) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, PoorTubePurple),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Buat Akun Anak Baru", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkText)
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = newName,
                            onValueChange = { newName = it },
                            label = { Text("Nama Anak") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            VideoCatalog.availableAvatars.take(5).forEach { (em, _) ->
                                Surface(
                                    shape = CircleShape,
                                    color = if (selectedAvatar == em) Color(0xFFFFEBEE) else Color(0xFFF1F5F9),
                                    border = if (selectedAvatar == em) androidx.compose.foundation.BorderStroke(2.dp, PoorTubeRed) else null,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .clickable { selectedAvatar = em }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(text = em, fontSize = 18.sp)
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                if (newName.isNotBlank()) {
                                    onAddNewProfile(newName.trim(), selectedAvatar, selectedAgeGroup, 45)
                                    newName = ""
                                    showAddDialog = false
                                }
                            },
                            enabled = newName.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = PoorTubeGreen),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Simpan Akun Anak", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        items(profiles) { prof ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF1F5F9)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = prof.avatarEmoji, fontSize = 22.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = prof.name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkText
                        )
                        Text(
                            text = "${prof.ageGroup} • Batas: ${prof.dailyLimitMinutes} menit",
                            fontSize = 11.sp,
                            color = SubtitleText
                        )
                    }
                    if (profiles.size > 1) {
                        IconButton(onClick = { onDeleteProfile(prof.id) }) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Hapus", tint = PoorTubeRed)
                        }
                    }
                }
            }
        }
    }
}
