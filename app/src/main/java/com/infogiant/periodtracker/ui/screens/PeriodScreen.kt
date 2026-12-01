package com.infogiant.periodtracker.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.infogiant.periodtracker.data.*
import com.infogiant.periodtracker.ui.theme.BrandColors
import com.infogiant.periodtracker.ui.theme.DualDatePickerField

@Composable
fun PeriodScreen(
    profile: UserProfile,
    periods: List<PeriodEntry>,
    intimacyLogs: List<IntimacyLog>,
    calendar: CalendarSystem,
    lang: AppLanguage,
    selectedDateIso: String,
    onSelectDateIso: (String) -> Unit,
    onChangeGoal: (UserGoal) -> Unit,
    onLogPeriodStartToday: () -> Unit,
    onLogPeriodEndToday: () -> Unit,
    onAddIntimacyLog: (IntimacyLog) -> Unit,
    onDeleteIntimacyLog: (String) -> Unit,
    onUpdateProfile: (UserProfile) -> Unit,
    onTestNotification: () -> Unit
) {
    val todayIso = remember { BsCalendar.getTodayIso() }
    val initBs = remember(selectedDateIso) { BsCalendar.adToBs(selectedDateIso) }
    val initAd = remember(selectedDateIso) { BsCalendar.parseIso(selectedDateIso) }

    var viewYearBs by remember { mutableIntStateOf(initBs.year) }
    var viewMonthBs by remember { mutableIntStateOf(initBs.month) }
    var viewYearAd by remember { mutableIntStateOf(initAd.year) }
    var viewMonthAd by remember { mutableIntStateOf(initAd.month) }

    var showSexDialog by remember { mutableStateOf(false) }
    var ecAlertVisible by remember { mutableStateOf(false) }

    val metrics = remember(periods, profile) { CycleEngine.computeCycleMetrics(periods, profile) }
    val monthGrid = remember(calendar, viewYearBs, viewMonthBs, viewYearAd, viewMonthAd, todayIso) {
        if (calendar == CalendarSystem.BS) BsCalendar.buildMonthGrid(CalendarSystem.BS, viewYearBs, viewMonthBs, todayIso)
        else BsCalendar.buildMonthGrid(CalendarSystem.AD, viewYearAd, viewMonthAd, todayIso)
    }

    val selectedStatus = remember(selectedDateIso, periods, intimacyLogs, profile, metrics) {
        CycleEngine.evaluateCycleDay(selectedDateIso, periods, intimacyLogs, profile, metrics)
    }

    val activeOpenPeriod = remember(periods, todayIso) {
        val latest = periods.maxByOrNull { it.startDate }
        if (latest != null && latest.endDate == null && BsCalendar.diffDaysIso(latest.startDate, todayIso) in 0..14) latest else null
    }

    val recentSexLog = remember(selectedStatus, intimacyLogs, todayIso) {
        selectedStatus.intimacyLogs.lastOrNull() ?: intimacyLogs
            .filter { BsCalendar.diffDaysIso(it.date, todayIso) in 0..5 }
            .maxByOrNull { "${it.date}T${it.time}" }
    }

    val postSexGuidance = remember(recentSexLog, periods, intimacyLogs, profile, metrics) {
        recentSexLog?.let { log ->
            val st = CycleEngine.evaluateCycleDay(log.date, periods, intimacyLogs, profile, metrics)
            CycleEngine.getImmediatePostSexGuidance(log, st, profile)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Goal Switcher Card
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, BrandColors.RoseBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    UserGoal.entries.forEach { g ->
                        val active = profile.goal == g
                        Button(
                            onClick = { onChangeGoal(g) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (active) BrandColors.DeepRose else BrandColors.BlushBg,
                                contentColor = if (active) Color.White else BrandColors.TextSecondary
                            ),
                            modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                        ) {
                            Icon(
                                imageVector = if (g == UserGoal.AVOID) Icons.Rounded.Shield else Icons.Rounded.Favorite,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = when {
                                    g == UserGoal.AVOID && lang == AppLanguage.NE -> "गर्भ रोक्ने"
                                    g == UserGoal.AVOID -> "Avoid Pregnancy"
                                    lang == AppLanguage.NE -> "गर्भधारण गर्ने"
                                    else -> "Get Pregnant"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Text(
                    text = (if (lang == AppLanguage.NE) "औसत चक्र: " else "Avg Cycle: ") +
                        "${BsCalendar.formatNum(metrics.averageCycleLength, lang)} " +
                        (if (lang == AppLanguage.NE) "दिन · रक्तस्राव: " else "days · Bleeding: ") +
                        "${BsCalendar.formatNum(metrics.averagePeriodLength, lang)} " +
                        (if (lang == AppLanguage.NE) "दिन" else "days"),
                    fontSize = 12.sp,
                    color = BrandColors.TextMuted,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }

        // Amber Irregular Cycle Warning
        if (metrics.hasIrregularWarning) {
            Surface(
                color = BrandColors.AmberBg,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BrandColors.AmberWarn),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = BrandColors.AmberWarn)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (lang == AppLanguage.NE) "चिकित्सकीय सल्लाह सुझाव" else "Cycle Attention Recommended",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFF7A3E00)
                        )
                        val msgs = if (lang == AppLanguage.NE) metrics.warningMessagesNe else metrics.warningMessagesEn
                        msgs.forEach { Text(it, fontSize = 12.sp, color = Color(0xFF5C3000)) }
                    }
                }
            }
        }

        // Emergency Contraception Immediate Card
        if (ecAlertVisible) {
            Surface(
                color = BrandColors.AmberBg,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.5.dp, BrandColors.AmberWarn),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (lang == AppLanguage.NE) "आकस्मिक गर्भनिरोधक जानकारी" else "Emergency Contraception Info",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color(0xFF7A3E00)
                        )
                        IconButton(onClick = { ecAlertVisible = false }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color(0xFF7A3E00))
                        }
                    }
                    Text(
                        text = if (lang == AppLanguage.NE)
                            "• Levonorgestrel 1.5 mg (i-Pill / E-Con) २४-७२ घण्टाभित्र अति प्रभावकारी हुन्छ।\n• Copper IUD १२० घण्टा (५ दिन) भित्र राख्न सकिन्छ।"
                        else
                            "• Levonorgestrel 1.5 mg (i-Pill / Plan B) works best within 24h and up to 72 hours.\n• Copper IUD works up to 120 hours (5 days) after unprotected sex.",
                        fontSize = 12.sp,
                        color = Color(0xFF5C3000)
                    )
                }
            }
        }

        // Color-Coded Monthly Calendar
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, BrandColors.RoseBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        if (calendar == CalendarSystem.BS) {
                            if (viewMonthBs == 1) { if (viewYearBs > BsCalendar.MIN_BS_YEAR) { viewYearBs--; viewMonthBs = 12 } }
                            else viewMonthBs--
                        } else {
                            if (viewMonthAd == 1) { if (viewYearAd > 1943) { viewYearAd--; viewMonthAd = 12 } }
                            else viewMonthAd--
                        }
                    }) {
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous", tint = BrandColors.DeepRose)
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (lang == AppLanguage.NE) monthGrid.titleNe else monthGrid.titleEn,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandColors.TextPrimary
                        )
                        Text(
                            text = if (lang == AppLanguage.NE) "आजमा फर्कनुहोस्" else "Jump to Today",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BrandColors.DeepRose,
                            modifier = Modifier.clickable {
                                onSelectDateIso(todayIso)
                                val b = BsCalendar.adToBs(todayIso)
                                val a = BsCalendar.parseIso(todayIso)
                                viewYearBs = b.year; viewMonthBs = b.month
                                viewYearAd = a.year; viewMonthAd = a.month
                            }
                        )
                    }

                    IconButton(onClick = {
                        if (calendar == CalendarSystem.BS) {
                            if (viewMonthBs == 12) { if (viewYearBs < BsCalendar.MAX_BS_YEAR) { viewYearBs++; viewMonthBs = 1 } }
                            else viewMonthBs++
                        } else {
                            if (viewMonthAd == 12) { if (viewYearAd < 2038) { viewYearAd++; viewMonthAd = 1 } }
                            else viewMonthAd++
                        }
                    }) {
                        Icon(Icons.Rounded.ChevronRight, contentDescription = "Next", tint = BrandColors.DeepRose)
                    }
                }

                // Weekday Header
                val weekdays = if (lang == AppLanguage.NE) BsCalendar.weekdaysNe else BsCalendar.weekdaysEn
                Row(modifier = Modifier.fillMaxWidth()) {
                    weekdays.forEach { wd ->
                        Text(
                            text = wd,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BrandColors.TextMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 7-column Grid Rows
                val totalSlots = monthGrid.leadingEmpty + monthGrid.cells.size
                val rows = (totalSlots + 6) / 7
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (r in 0 until rows) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                            for (c in 0 until 7) {
                                val idx = r * 7 + c - monthGrid.leadingEmpty
                                if (idx < 0 || idx >= monthGrid.cells.size) {
                                    Spacer(Modifier.weight(1f).height(48.dp))
                                } else {
                                    val cell = monthGrid.cells[idx]
                                    val st = CycleEngine.evaluateCycleDay(cell.isoDate, periods, intimacyLogs, profile, metrics)
                                    val isSelected = cell.isoDate == selectedDateIso
                                    val bgColor = when {
                                        st.isPeriodDay -> BrandColors.PeriodCrimson
                                        st.isOvulationDay -> BrandColors.FertileBerry
                                        st.isFertileDay -> BrandColors.FertileBerry.copy(alpha = 0.16f)
                                        st.isSafeDay -> BrandColors.SafeMintFill
                                        st.phase == DayPhase.IRREGULAR -> BrandColors.AmberBg
                                        else -> BrandColors.BlushBg
                                    }
                                    val fgColor = when {
                                        st.isPeriodDay || st.isOvulationDay -> Color.White
                                        st.isFertileDay -> BrandColors.FertileBerry
                                        st.isSafeDay -> BrandColors.SafeMintText
                                        st.phase == DayPhase.IRREGULAR -> BrandColors.AmberWarn
                                        else -> BrandColors.TextPrimary
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(bgColor)
                                            .then(
                                                if (isSelected) Modifier.border(2.dp, BrandColors.DeepRose, RoundedCornerShape(12.dp))
                                                else Modifier
                                            )
                                            .clickable { onSelectDateIso(cell.isoDate) }
                                            .padding(2.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = BsCalendar.formatNum(cell.displayDay, lang),
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = fgColor
                                            )
                                            Text(
                                                text = cell.secondaryDay,
                                                fontSize = 8.sp,
                                                color = fgColor.copy(alpha = 0.8f)
                                            )
                                        }
                                        if (st.intimacyLogs.isNotEmpty()) {
                                            val hasUnprot = st.intimacyLogs.any { !it.isProtected }
                                            Icon(
                                                imageVector = if (hasUnprot) Icons.Rounded.Favorite else Icons.Rounded.Shield,
                                                contentDescription = null,
                                                tint = if (st.isPeriodDay || st.isOvulationDay) Color.White else BrandColors.DeepRose,
                                                modifier = Modifier.size(10.dp).align(Alignment.BottomEnd)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // "Days Since Last Period" Split Card
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, BrandColors.RoseBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (lang == AppLanguage.NE) "पछिल्लो महिनावारी भएको दिन" else "Days Since Last Period",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = BrandColors.TextPrimary
                    )
                    Text(
                        text = BsCalendar.formatBsDate(BsCalendar.adToBs(selectedDateIso), lang),
                        fontSize = 11.sp,
                        color = BrandColors.TextMuted
                    )
                }

                HorizontalDivider(color = BrandColors.RoseBorder)

                val badgeColor = when (selectedStatus.phase) {
                    DayPhase.MENSTRUAL -> BrandColors.PeriodCrimson
                    DayPhase.FERTILE, DayPhase.OVULATION -> BrandColors.FertileBerry
                    DayPhase.SAFE -> BrandColors.SafeMintText
                    DayPhase.IRREGULAR -> BrandColors.AmberWarn
                    DayPhase.UNKNOWN -> BrandColors.DeepRose
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    // Left Side Circular Badge
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(104.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .clip(CircleShape)
                                .background(badgeColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = if (lang == AppLanguage.NE) "दिन" else "Day",
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                                Text(
                                    text = selectedStatus.cycleDay?.let { BsCalendar.formatNum(it, lang) } ?: "—",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (lang == AppLanguage.NE) selectedStatus.phaseLabelNe else selectedStatus.phaseLabelEn,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeColor,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Right Side What to Do & What to Avoid
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (lang == AppLanguage.NE) "के गर्ने" else "What to Do",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandColors.SafeMintText
                        )
                        val doItems = if (lang == AppLanguage.NE) selectedStatus.whatToDoNe else selectedStatus.whatToDoEn
                        doItems.forEach { item ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = BrandColors.SafeMintText, modifier = Modifier.size(15.dp))
                                Text(item, fontSize = 12.sp, color = BrandColors.TextPrimary)
                            }
                        }

                        HorizontalDivider(color = BrandColors.RoseBorder)

                        Text(
                            text = if (lang == AppLanguage.NE) "के नगर्ने" else "What to Avoid",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFC62828)
                        )
                        val avoidItems = if (lang == AppLanguage.NE) selectedStatus.whatToAvoidNe else selectedStatus.whatToAvoidEn
                        avoidItems.forEach { item ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Cancel, contentDescription = null, tint = Color(0xFFC62828), modifier = Modifier.size(15.dp))
                                Text(item, fontSize = 12.sp, color = BrandColors.TextPrimary)
                            }
                        }
                    }
                }

                if (selectedStatus.intimacyLogs.isNotEmpty()) {
                    HorizontalDivider(color = BrandColors.RoseBorder)
                    selectedStatus.intimacyLogs.forEach { log ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = (if (log.isProtected) "Protected" else "Unprotected") + " · ${log.time}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = BrandColors.DeepRose
                            )
                            IconButton(onClick = { onDeleteIntimacyLog(log.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = BrandColors.TextMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                Text(
                    text = if (lang == AppLanguage.NE)
                        "पात्रोको अनुमान व्यक्तिगत योजनाका लागि मात्र हो; यो भरपर्दो गर्भनिरोधकको विकल्प होइन।"
                    else
                        "Calendar estimates are for planning only and are not a substitute for reliable contraception.",
                    fontSize = 11.sp,
                    color = BrandColors.TextMuted
                )
            }
        }

        // Immediate Post-Sex Guidance Card
        if (postSexGuidance != null) {
            Surface(
                color = if (postSexGuidance.isUrgentEcWindow) BrandColors.AmberBg else Color.White,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, if (postSexGuidance.isUrgentEcWindow) BrandColors.AmberWarn else BrandColors.RoseBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (lang == AppLanguage.NE) postSexGuidance.headlineNe else postSexGuidance.headlineEn,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = BrandColors.TextPrimary
                    )
                    (if (lang == AppLanguage.NE) postSexGuidance.doNowNe else postSexGuidance.doNowEn).forEach {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = BrandColors.SafeMintText, modifier = Modifier.size(15.dp))
                            Text(it, fontSize = 12.sp, color = BrandColors.TextPrimary)
                        }
                    }
                    (if (lang == AppLanguage.NE) postSexGuidance.avoidNowNe else postSexGuidance.avoidNowEn).forEach {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Cancel, contentDescription = null, tint = Color(0xFFC62828), modifier = Modifier.size(15.dp))
                            Text(it, fontSize = 12.sp, color = BrandColors.TextPrimary)
                        }
                    }
                }
            }
        }

        // Quick Actions Row
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onLogPeriodStartToday,
                colors = ButtonDefaults.buttonColors(containerColor = BrandColors.DeepRose),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f).heightIn(min = 50.dp)
            ) {
                Icon(Icons.Rounded.WaterDrop, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (lang == AppLanguage.NE) "आज महिनावारी सुरु" else "Period Today", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = { showSexDialog = true },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BrandColors.DeepRose),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = BrandColors.DeepRose),
                modifier = Modifier.weight(1f).heightIn(min = 50.dp)
            ) {
                Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (lang == AppLanguage.NE) "सम्पर्क दर्ता" else "Log Intimacy", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (activeOpenPeriod != null) {
            OutlinedButton(
                onClick = onLogPeriodEndToday,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (lang == AppLanguage.NE) "आज महिनावारी सकियो" else "Log Period Ended Today", color = BrandColors.DeepRose)
            }
        }

        // Birth Control Module
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, BrandColors.RoseBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = (if (lang == AppLanguage.NE) "गर्भनिरोधक रिमाइन्डर: " else "Birth Control: ") +
                        (if (lang == AppLanguage.NE) profile.birthControl.labelNe else profile.birthControl.labelEn),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                if (profile.birthControl == BirthControlMethod.PILL) {
                    val taken = profile.pillTakenDates.contains(todayIso)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                val next = if (taken) profile.pillTakenDates - todayIso else profile.pillTakenDates + todayIso
                                onUpdateProfile(profile.copy(pillTakenDates = next))
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (taken) BrandColors.SafeMintText else BrandColors.DeepRose
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (taken) "Pill Taken Today" else "Mark Pill Taken", fontSize = 12.sp)
                        }
                        OutlinedButton(onClick = onTestNotification) {
                            Icon(Icons.Rounded.Notifications, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Test Alert", fontSize = 12.sp)
                        }
                    }
                } else if (profile.birthControl == BirthControlMethod.INJECTION) {
                    DualDatePickerField(
                        label = if (lang == AppLanguage.NE) "पछिल्लो सङ्गिनी मिति" else "Last Sangini Injection Date",
                        valueIso = profile.lastInjectionDateIso ?: todayIso,
                        calendar = calendar,
                        lang = lang,
                        onChangeIso = { onUpdateProfile(profile.copy(lastInjectionDateIso = it)) }
                    )
                    profile.lastInjectionDateIso?.let { last ->
                        val nextDue = BsCalendar.addDaysIso(last, 90)
                        val daysLeft = BsCalendar.diffDaysIso(todayIso, nextDue)
                        Text(
                            text = "Next Renewal: ${BsCalendar.formatBsDate(BsCalendar.adToBs(nextDue), lang)} ($daysLeft days left)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (daysLeft <= 7) BrandColors.PeriodCrimson else BrandColors.SafeMintText
                        )
                    }
                }
            }
        }
    }

    if (showSexDialog) {
        var sexDate by remember { mutableStateOf(selectedDateIso) }
        var sexTime by remember { mutableStateOf(BsCalendar.getCurrentTimeHhMm()) }
        var isProt by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { showSexDialog = false },
            title = { Text(if (lang == AppLanguage.NE) "यौन सम्पर्क दर्ता" else "Log Intimacy (Date & Time)", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    DualDatePickerField(
                        label = if (lang == AppLanguage.NE) "सम्पर्क मिति" else "Date",
                        valueIso = sexDate,
                        calendar = calendar,
                        lang = lang,
                        onChangeIso = { sexDate = it }
                    )
                    OutlinedTextField(
                        value = sexTime,
                        onValueChange = { sexTime = it },
                        label = { Text(if (lang == AppLanguage.NE) "समय (HH:mm)" else "Time (HH:mm)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        FilterChip(selected = isProt, onClick = { isProt = true }, label = { Text("Protected") }, modifier = Modifier.weight(1f))
                        FilterChip(selected = !isProt, onClick = { isProt = false }, label = { Text("Unprotected") }, modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val log = IntimacyLog("sex-${System.currentTimeMillis()}", sexDate, sexTime, isProt)
                        onAddIntimacyLog(log)
                        onSelectDateIso(sexDate)
                        showSexDialog = false
                        val st = CycleEngine.evaluateCycleDay(sexDate, periods, intimacyLogs + log, profile, metrics)
                        val hormonal = profile.birthControl in setOf(BirthControlMethod.PILL, BirthControlMethod.INJECTION, BirthControlMethod.IUD, BirthControlMethod.IMPLANT)
                        if (profile.goal == UserGoal.AVOID && !isProt && !hormonal && (st.isFertileDay || st.isOvulationDay || st.phase == DayPhase.UNKNOWN)) {
                            ecAlertVisible = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandColors.DeepRose)
                ) {
                    Text(if (lang == AppLanguage.NE) "सुरक्षित गर्नुहोस्" else "Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSexDialog = false }) {
                    Text(if (lang == AppLanguage.NE) "रद्द" else "Cancel")
                }
            }
        )
    }
}
