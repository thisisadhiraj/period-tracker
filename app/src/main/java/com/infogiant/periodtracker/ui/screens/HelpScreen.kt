package com.infogiant.periodtracker.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.infogiant.periodtracker.data.*
import com.infogiant.periodtracker.ui.theme.BrandColors

@Composable
fun HelpScreen(
    profile: UserProfile,
    periods: List<PeriodEntry>,
    calendar: CalendarSystem,
    lang: AppLanguage,
    selectedDateIso: String
) {
    val context = LocalContext.current
    val metrics = remember(periods, profile) { CycleEngine.computeCycleMetrics(periods, profile) }
    val status = remember(selectedDateIso, periods, profile, metrics) {
        CycleEngine.evaluateCycleDay(selectedDateIso, periods, emptyList(), profile, metrics)
    }

    val defaultMsg = remember(profile, selectedDateIso, calendar, status) {
        val dateText = if (calendar == CalendarSystem.BS) BsCalendar.formatBsDate(BsCalendar.adToBs(selectedDateIso), lang)
        else BsCalendar.formatAdDate(selectedDateIso, lang)
        val dayText = status.cycleDay?.let { "Day $it" } ?: "Not logged yet"
        val userName = profile.name.ifBlank { "User" }
        "Hello, I am using Period Tracker ($userName).\n" +
            "- Date: $dateText\n" +
            "- Cycle: $dayText (${status.phaseLabelEn})\n" +
            "- Goal: ${profile.goal.name}\n" +
            "- Birth Control: ${profile.birthControl.labelEn}\n\nMy question: "
    }

    var message by remember(defaultMsg) { mutableStateOf(defaultMsg) }
    var search by remember { mutableStateOf("") }
    var openFaqId by remember { mutableStateOf<String?>(HealthRepository.VERIFIED_FAQS.first().id) }

    val faqs = remember(search) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) HealthRepository.VERIFIED_FAQS
        else HealthRepository.VERIFIED_FAQS.filter {
            it.questionEn.lowercase().contains(q) || it.answerEn.lowercase().contains(q) ||
                it.questionNe.lowercase().contains(q) || it.answerNe.lowercase().contains(q)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Direct WhatsApp Consultation Card
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, BrandColors.RoseBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (lang == AppLanguage.NE) "ह्वाट्सएपमा प्रत्यक्ष परामर्श" else "Direct WhatsApp Consultation",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    minLines = 5,
                    label = { Text(if (lang == AppLanguage.NE) "सन्देश (सम्पादन योग्य)" else "Editable Message") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        val url = "https://wa.me/9779843447633?text=" + Uri.encode(message)
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandColors.WhatsAppGreen),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Chat on WhatsApp (+977 9843447633)", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Searchable FAQ Accordion
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, BrandColors.RoseBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (lang == AppLanguage.NE) "प्रमाणित स्वास्थ्य प्रश्नोत्तर" else "Verified Health FAQs",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    placeholder = { Text(if (lang == AppLanguage.NE) "प्रश्न खोज्नुहोस्..." else "Search late period, missed pill, Sangini...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                faqs.forEach { faq ->
                    val expanded = openFaqId == faq.id
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { openFaqId = if (expanded) null else faq.id }
                            .padding(vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (lang == AppLanguage.NE) faq.questionNe else faq.questionEn,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = BrandColors.DeepRose
                            )
                        }
                        if (expanded) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (lang == AppLanguage.NE) faq.answerNe else faq.answerEn,
                                fontSize = 13.sp,
                                color = BrandColors.TextSecondary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(faq.source, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = BrandColors.DeepRose)
                        }
                        Spacer(Modifier.height(6.dp))
                        HorizontalDivider(color = BrandColors.RoseBorder)
                    }
                }
            }
        }
    }
}
