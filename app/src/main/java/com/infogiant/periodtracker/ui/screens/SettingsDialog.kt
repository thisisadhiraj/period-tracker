package com.infogiant.periodtracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.infogiant.periodtracker.data.*
import com.infogiant.periodtracker.ui.theme.BrandColors
import com.infogiant.periodtracker.ui.theme.DualDatePickerField

@Composable
fun SettingsDialog(
    profile: UserProfile,
    calendar: CalendarSystem,
    lang: AppLanguage,
    onUpdateProfile: (UserProfile) -> Unit,
    onChangeCalendar: (CalendarSystem) -> Unit,
    onChangeLang: (AppLanguage) -> Unit,
    onResetAll: () -> Unit,
    onDismiss: () -> Unit
) {
    var draft by remember { mutableStateOf(profile) }
    val conditions = listOf("PCOS", "Anemia", "Thyroid", "Diabetes", "Hypertension")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (lang == AppLanguage.NE) "सेटिङ्स" else "Settings & Profile", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    FilterChip(
                        selected = calendar == CalendarSystem.BS,
                        onClick = { onChangeCalendar(CalendarSystem.BS) },
                        label = { Text("B.S.") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = calendar == CalendarSystem.AD,
                        onClick = { onChangeCalendar(CalendarSystem.AD) },
                        label = { Text("A.D.") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    FilterChip(
                        selected = lang == AppLanguage.EN,
                        onClick = { onChangeLang(AppLanguage.EN) },
                        label = { Text("English") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = lang == AppLanguage.NE,
                        onClick = { onChangeLang(AppLanguage.NE) },
                        label = { Text("नेपाली") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = draft.name,
                    onValueChange = { draft = draft.copy(name = it) },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                DualDatePickerField(
                    label = "Birthday",
                    valueIso = draft.birthdayIso,
                    calendar = calendar,
                    lang = lang,
                    onChangeIso = { draft = draft.copy(birthdayIso = it) }
                )

                Text("Birth Control", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                BirthControlMethod.entries.forEach { m ->
                    FilterChip(
                        selected = draft.birthControl == m,
                        onClick = { draft = draft.copy(birthControl = m) },
                        label = { Text(if (lang == AppLanguage.NE) m.labelNe else m.labelEn, fontSize = 12.sp) }
                    )
                }

                Text("Medical Conditions", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    conditions.forEach { c ->
                        val active = draft.medicalConditions.contains(c)
                        FilterChip(
                            selected = active,
                            onClick = {
                                val next = if (active) draft.medicalConditions - c else draft.medicalConditions + c
                                draft = draft.copy(medicalConditions = next)
                            },
                            label = { Text(c, fontSize = 11.sp) }
                        )
                    }
                }

                TextButton(onClick = {
                    onResetAll()
                    onDismiss()
                }) {
                    Text(if (lang == AppLanguage.NE) "सबै डेटा रिसेट गर्नुहोस्" else "Reset All Data", color = BrandColors.PeriodCrimson)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val ageGrp = CycleEngine.computeAgeGroup(draft.birthdayIso, BsCalendar.getTodayIso())
                    onUpdateProfile(draft.copy(ageGroup = ageGrp))
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandColors.DeepRose)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
