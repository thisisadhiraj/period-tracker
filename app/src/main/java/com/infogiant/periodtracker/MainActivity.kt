package com.infogiant.periodtracker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import com.infogiant.periodtracker.data.*
import com.infogiant.periodtracker.ui.screens.*
import com.infogiant.periodtracker.ui.theme.BrandColors
import com.infogiant.periodtracker.ui.theme.PeriodTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PeriodTrackerTheme {
                PeriodTrackerApp()
            }
        }
    }
}

private enum class MainTab { PERIOD, PREGNANCY, HELP }

@Composable
fun PeriodTrackerApp() {
    val context = LocalContext.current
    val repo = remember { HealthRepository(context) }

    var showSplash by remember { mutableStateOf(true) }
    var activeTab by remember { mutableStateOf(MainTab.PERIOD) }
    var showSettings by remember { mutableStateOf(false) }

    var calendar by remember { mutableStateOf(repo.loadCalendarSystem()) }
    var lang by remember { mutableStateOf(repo.loadLanguage()) }
    var profile by remember { mutableStateOf(repo.loadProfile()) }
    var periods by remember { mutableStateOf(repo.loadPeriods()) }
    var intimacyLogs by remember { mutableStateOf(repo.loadIntimacyLogs()) }
    var selectedDateIso by remember { mutableStateOf(BsCalendar.getTodayIso()) }

    val articles = remember { repo.loadAllHealthArticles() }

    if (showSplash) {
        SplashScreen(lang = lang, onDismiss = { showSplash = false })
        return
    }

    if (!profile.onboardingComplete) {
        OnboardingScreen(
            initialProfile = profile,
            calendar = calendar,
            lang = lang,
            onChangeCalendar = { calendar = it; repo.saveCalendarSystem(it) },
            onChangeLang = { lang = it; repo.saveLanguage(it) },
            onComplete = { completed ->
                profile = completed
                repo.saveProfile(completed)
                if (!completed.lastPeriodStartIso.isNullOrBlank()) {
                    val next = periods + PeriodEntry("p-${System.currentTimeMillis()}", completed.lastPeriodStartIso, completed.lastPeriodEndIso)
                    periods = next
                    repo.savePeriods(next)
                }
            }
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(BrandColors.BlushBg, BrandColors.BlushSoft)
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            Surface(
                color = Color.White.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, BrandColors.RoseBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.custom_app_logo),
                            contentDescription = "Period Tracker",
                            modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp))
                        )
                        Text("Period Tracker", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = BrandColors.TextPrimary)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = {
                                val next = if (calendar == CalendarSystem.BS) CalendarSystem.AD else CalendarSystem.BS
                                calendar = next
                                repo.saveCalendarSystem(next)
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            border = BorderStroke(1.dp, BrandColors.RoseBorder),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(if (calendar == CalendarSystem.BS) "B.S." else "A.D.", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandColors.DeepRose)
                        }
                        OutlinedButton(
                            onClick = {
                                val next = if (lang == AppLanguage.EN) AppLanguage.NE else AppLanguage.EN
                                lang = next
                                repo.saveLanguage(next)
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            border = BorderStroke(1.dp, BrandColors.RoseBorder),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(if (lang == AppLanguage.EN) "नेपाली" else "EN", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandColors.DeepRose)
                        }
                        IconButton(onClick = { showSettings = true }) {
                            Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = BrandColors.TextSecondary)
                        }
                    }
                }
            }

            // Scrollable Screen Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 14.dp)
            ) {
                when (activeTab) {
                    MainTab.PERIOD -> PeriodScreen(
                        profile = profile,
                        periods = periods,
                        intimacyLogs = intimacyLogs,
                        calendar = calendar,
                        lang = lang,
                        selectedDateIso = selectedDateIso,
                        onSelectDateIso = { selectedDateIso = it },
                        onChangeGoal = { g ->
                            val next = profile.copy(goal = g)
                            profile = next
                            repo.saveProfile(next)
                        },
                        onLogPeriodStartToday = {
                            val today = BsCalendar.getTodayIso()
                            if (periods.none { it.startDate == today }) {
                                val nextP = periods + PeriodEntry("p-${System.currentTimeMillis()}", today, null)
                                periods = nextP
                                repo.savePeriods(nextP)
                            }
                            val nextProf = profile.copy(unknownLastPeriod = false, lastPeriodStartIso = today, lastPeriodEndIso = null)
                            profile = nextProf
                            repo.saveProfile(nextProf)
                            selectedDateIso = today
                        },
                        onLogPeriodEndToday = {
                            val today = BsCalendar.getTodayIso()
                            val latest = periods.maxByOrNull { it.startDate }
                            if (latest != null) {
                                val nextP = periods.map { if (it.id == latest.id) it.copy(endDate = today) else it }
                                periods = nextP
                                repo.savePeriods(nextP)
                            }
                            val nextProf = profile.copy(lastPeriodEndIso = today)
                            profile = nextProf
                            repo.saveProfile(nextProf)
                        },
                        onAddIntimacyLog = { log ->
                            val next = intimacyLogs + log
                            intimacyLogs = next
                            repo.saveIntimacyLogs(next)
                        },
                        onDeleteIntimacyLog = { id ->
                            val next = intimacyLogs.filterNot { it.id == id }
                            intimacyLogs = next
                            repo.saveIntimacyLogs(next)
                        },
                        onUpdateProfile = { next ->
                            profile = next
                            repo.saveProfile(next)
                        },
                        onTestNotification = {
                            sendPillReminderNotification(context, profile.pillReminderTime)
                        }
                    )

                    MainTab.PREGNANCY -> PregnancyScreen(
                        profile = profile,
                        articles = articles,
                        lang = lang
                    )

                    MainTab.HELP -> HelpScreen(
                        profile = profile,
                        periods = periods,
                        calendar = calendar,
                        lang = lang,
                        selectedDateIso = selectedDateIso
                    )
                }

                Spacer(Modifier.height(92.dp))
            }
        }

        // Floating Pill Bottom Navigation Bar
        Surface(
            color = Color.White.copy(alpha = 0.96f),
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, BrandColors.RoseBorder),
            shadowElevation = 8.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val tabs: List<Triple<MainTab, String, ImageVector>> = listOf(
                    Triple(MainTab.PERIOD, if (lang == AppLanguage.NE) "महिनावारी" else "Period", Icons.Rounded.CalendarMonth),
                    Triple(MainTab.PREGNANCY, if (lang == AppLanguage.NE) "गर्भावस्था" else "Pregnancy", Icons.Rounded.ChildCare),
                    Triple(MainTab.HELP, if (lang == AppLanguage.NE) "सहायता" else "Help", Icons.Rounded.Chat)
                )
                tabs.forEach { (tab, label, icon) ->
                    val active = activeTab == tab
                    Button(
                        onClick = { activeTab = tab },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (active) BrandColors.DeepRose else Color.Transparent,
                            contentColor = if (active) Color.White else BrandColors.TextMuted
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
        }
    }

    if (showSettings) {
        SettingsDialog(
            profile = profile,
            calendar = calendar,
            lang = lang,
            onUpdateProfile = { next -> profile = next; repo.saveProfile(next) },
            onChangeCalendar = { c -> calendar = c; repo.saveCalendarSystem(c) },
            onChangeLang = { l -> lang = l; repo.saveLanguage(l) },
            onResetAll = {
                repo.clearAll()
                profile = UserProfile()
                periods = emptyList()
                intimacyLogs = emptyList()
                calendar = CalendarSystem.BS
                lang = AppLanguage.EN
            },
            onDismiss = { showSettings = false }
        )
    }
}

private fun sendPillReminderNotification(context: Context, pillTime: String) {
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val channelId = "period_tracker_pill_channel"
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(channelId, "Pill Reminders", NotificationManager.IMPORTANCE_HIGH)
        manager.createNotificationChannel(channel)
    }
    val notification = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle("Period Tracker — Daily Pill Reminder")
        .setContentText("Scheduled reminder time: $pillTime. Mark today's pill taken inside the app.")
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .build()
    manager.notify(1001, notification)
}
