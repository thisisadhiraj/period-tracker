package com.infogiant.periodtracker.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.infogiant.periodtracker.data.*
import com.infogiant.periodtracker.ui.theme.BrandColors
import com.infogiant.periodtracker.ui.theme.DualDatePickerField

@Composable
fun OnboardingScreen(
    initialProfile: UserProfile,
    calendar: CalendarSystem,
    lang: AppLanguage,
    onChangeCalendar: (CalendarSystem) -> Unit,
    onChangeLang: (AppLanguage) -> Unit,
    onComplete: (UserProfile) -> Unit
) {
    var step by remember { mutableIntStateOf(1) }
    var draft by remember {
        val today = BsCalendar.getTodayIso()
        mutableStateOf(
            if (initialProfile.lastPeriodStartIso == null)
                initialProfile.copy(
                    lastPeriodStartIso = BsCalendar.addDaysIso(today, -12),
                    lastPeriodEndIso = BsCalendar.addDaysIso(today, -8)
                )
            else initialProfile
        )
    }

    val conditions = listOf("PCOS", "Anemia", "Thyroid", "Diabetes", "Hypertension")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(BrandColors.BlushBg, BrandColors.BlushSoft, BrandColors.RoseBorder)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, BrandColors.RoseBorder),
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (lang == AppLanguage.NE) "चरण $step / ३" else "Step $step of 3",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandColors.DeepRose
                        )
                        Text(
                            text = if (lang == AppLanguage.NE) "स्वास्थ्य प्रोफाइल सेटअप" else "Welcome to Period Tracker",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandColors.TextPrimary
                        )
                    }
                    OutlinedButton(
                        onClick = { onChangeLang(if (lang == AppLanguage.EN) AppLanguage.NE else AppLanguage.EN) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BrandColors.RoseBorder)
                    ) {
                        Text(if (lang == AppLanguage.EN) "नेपाली" else "English", fontSize = 12.sp, color = BrandColors.DeepRose)
                    }
                }

                HorizontalDivider(color = BrandColors.RoseBorder)

                when (step) {
                    1 -> {
                        Text(
                            text = if (lang == AppLanguage.NE) "पात्रो प्रणाली (डिफल्ट: वि.सं.)" else "Calendar System (B.S. Default)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BrandColors.TextSecondary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            CalendarSystem.entries.forEach { sys ->
                                val selected = calendar == sys
                                OutlinedButton(
                                    onClick = { onChangeCalendar(sys) },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.5.dp, if (selected) BrandColors.DeepRose else BrandColors.RoseBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (selected) BrandColors.RoseBorder else Color.White,
                                        contentColor = if (selected) BrandColors.DeepRose else BrandColors.TextSecondary
                                    ),
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) {
                                    Text(if (sys == CalendarSystem.BS) "Nepali (B.S.)" else "English (A.D.)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }

                        OutlinedTextField(
                            value = draft.name,
                            onValueChange = { draft = draft.copy(name = it) },
                            label = { Text(if (lang == AppLanguage.NE) "तपाईंको नाम" else "Your Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        DualDatePickerField(
                            label = if (lang == AppLanguage.NE) "जन्म मिति (२००० वि.सं.+)" else "Birthday (supports 2000 B.S.+)",
                            valueIso = draft.birthdayIso,
                            calendar = calendar,
                            lang = lang,
                            onChangeIso = { draft = draft.copy(birthdayIso = it) }
                        )

                        Button(
                            onClick = { step = 2 },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandColors.DeepRose),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(if (lang == AppLanguage.NE) "अर्को चरण" else "Next: Cycle & Goal", fontWeight = FontWeight.Bold)
                        }
                    }

                    2 -> {
                        Text(
                            text = if (lang == AppLanguage.NE) "तपाईंको मुख्य लक्ष्य" else "Your Goal",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BrandColors.TextSecondary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            UserGoal.entries.forEach { g ->
                                val selected = draft.goal == g
                                OutlinedButton(
                                    onClick = { draft = draft.copy(goal = g) },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.5.dp, if (selected) BrandColors.DeepRose else BrandColors.RoseBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (selected) BrandColors.RoseBorder else Color.White,
                                        contentColor = if (selected) BrandColors.DeepRose else BrandColors.TextSecondary
                                    ),
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) {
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

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = draft.unknownLastPeriod,
                                onCheckedChange = { draft = draft.copy(unknownLastPeriod = it) },
                                colors = CheckboxDefaults.colors(checkedColor = BrandColors.DeepRose)
                            )
                            Text(
                                text = if (lang == AppLanguage.NE) "थाहा छैन / अब महिनावारी सुरु हुँदा दर्ता गर्छु" else "Don't know / Log when period starts",
                                fontSize = 13.sp
                            )
                        }

                        if (!draft.unknownLastPeriod) {
                            DualDatePickerField(
                                label = if (lang == AppLanguage.NE) "पछिल्लो महिनावारी सुरु मिति" else "Last Period Start Date",
                                valueIso = draft.lastPeriodStartIso ?: BsCalendar.getTodayIso(),
                                calendar = calendar,
                                lang = lang,
                                onChangeIso = { draft = draft.copy(lastPeriodStartIso = it) }
                            )
                            DualDatePickerField(
                                label = if (lang == AppLanguage.NE) "पछिल्लो महिनावारी सकिएको मिति" else "Last Period End Date",
                                valueIso = draft.lastPeriodEndIso ?: draft.lastPeriodStartIso ?: BsCalendar.getTodayIso(),
                                calendar = calendar,
                                lang = lang,
                                onChangeIso = { draft = draft.copy(lastPeriodEndIso = it) }
                            )
                        }

                        Text(
                            text = if (lang == AppLanguage.NE) "गर्भनिरोधक साधन" else "Birth Control Method",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BrandColors.TextSecondary
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            BirthControlMethod.entries.forEach { method ->
                                val selected = draft.birthControl == method
                                OutlinedButton(
                                    onClick = { draft = draft.copy(birthControl = method) },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, if (selected) BrandColors.DeepRose else BrandColors.RoseBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (selected) BrandColors.RoseBorder else Color.White
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = if (lang == AppLanguage.NE) method.labelNe else method.labelEn,
                                        color = if (selected) BrandColors.DeepRose else BrandColors.TextPrimary,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(onClick = { step = 1 }, modifier = Modifier.weight(1f).height(48.dp)) {
                                Text(if (lang == AppLanguage.NE) "पछाडि" else "Back")
                            }
                            Button(
                                onClick = { step = 3 },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandColors.DeepRose),
                                modifier = Modifier.weight(2f).height(48.dp)
                            ) {
                                Text(if (lang == AppLanguage.NE) "अर्को चरण" else "Next: Lifestyle")
                            }
                        }
                    }

                    else -> {
                        Text(
                            text = if (lang == AppLanguage.NE) "स्वास्थ्य अवस्था" else "Medical Conditions",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        @OptIn(ExperimentalLayoutApi::class)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            conditions.forEach { cond ->
                                val active = draft.medicalConditions.contains(cond)
                                FilterChip(
                                    selected = active,
                                    onClick = {
                                        val next = if (active) draft.medicalConditions - cond else draft.medicalConditions + cond
                                        draft = draft.copy(medicalConditions = next)
                                    },
                                    label = { Text(cond, fontSize = 12.sp) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = draft.customCondition,
                            onValueChange = { draft = draft.copy(customCondition = it) },
                            label = { Text(if (lang == AppLanguage.NE) "अन्य स्वास्थ्य समस्या" else "Other Condition (optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = (if (lang == AppLanguage.NE) "दैनिक हिँडाइ: " else "Daily Walking Distance: ") + "${draft.dailyWalkingKm} km",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BrandColors.DeepRose
                        )
                        Slider(
                            value = draft.dailyWalkingKm,
                            onValueChange = { draft = draft.copy(dailyWalkingKm = (it * 2).toInt() / 2f) },
                            valueRange = 0f..15f,
                            colors = SliderDefaults.colors(thumbColor = BrandColors.DeepRose, activeTrackColor = BrandColors.DeepRose)
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(onClick = { step = 2 }, modifier = Modifier.weight(1f).height(48.dp)) {
                                Text(if (lang == AppLanguage.NE) "पछाडि" else "Back")
                            }
                            Button(
                                onClick = {
                                    val today = BsCalendar.getTodayIso()
                                    val ageGrp = CycleEngine.computeAgeGroup(draft.birthdayIso, today)
                                    onComplete(
                                        draft.copy(
                                            ageGroup = ageGrp,
                                            lastPeriodStartIso = if (draft.unknownLastPeriod) null else draft.lastPeriodStartIso,
                                            lastPeriodEndIso = if (draft.unknownLastPeriod) null else draft.lastPeriodEndIso,
                                            onboardingComplete = true
                                        )
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandColors.DeepRose),
                                modifier = Modifier.weight(2f).height(48.dp)
                            ) {
                                Text(if (lang == AppLanguage.NE) "सुरु गर्नुहोस्" else "Save & Start Tracking", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
