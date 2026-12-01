package com.infogiant.periodtracker.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.infogiant.periodtracker.data.*
import com.infogiant.periodtracker.ui.theme.BrandColors

@Composable
fun PregnancyScreen(
    profile: UserProfile,
    articles: List<HealthArticle>,
    lang: AppLanguage
) {
    val filters = listOf(
        "eat" to (if (lang == AppLanguage.NE) "के खाने" else "What to Eat"),
        "avoid" to (if (lang == AppLanguage.NE) "के नखाने" else "What to Avoid"),
        "exercise" to (if (lang == AppLanguage.NE) "सुरक्षित व्यायाम" else "Safe Exercises"),
        "warning" to (if (lang == AppLanguage.NE) "खतराका संकेत" else "Warning Signs"),
        "care" to (if (lang == AppLanguage.NE) "गर्भ हेरचाह" else "Pregnancy Care"),
        "bc" to (if (lang == AppLanguage.NE) "परिवार नियोजन" else "Birth Control")
    )
    var activeFilter by remember { mutableStateOf("eat") }

    val filtered = remember(articles, activeFilter, profile) {
        val conds = profile.medicalConditions.map { it.lowercase() }.toSet()
        articles.filter { a ->
            when (activeFilter) {
                "eat" -> a.category == "Nutrition"
                "avoid" -> a.category == "How_To_Avoid_Pregnancy" || a.id == "nutr_003" || a.id == "nutr_004"
                "exercise" -> a.category == "Exercise"
                "warning" -> a.category == "Red_Flags"
                "care" -> a.category == "Pregnancy_Care" || a.category == "How_To_Get_Pregnant" || a.category == "Cycle_Daily_Care"
                else -> a.category in setOf("Birth_Control", "Contraception_By_Frequency", "Contraception_By_Age", "Emergency_Contraception")
            }
        }.sortedByDescending { a ->
            val cMatch = a.conditions.count { it.lowercase() != "all" && conds.contains(it.lowercase()) }
            val aMatch = if (a.age_groups.contains(profile.ageGroup.dbTag)) 1 else 0
            cMatch * 10 + aMatch
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, BrandColors.RoseBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (lang == AppLanguage.NE) "अफलाइन महिला तथा गर्भावस्था निर्देशिका" else "Pregnancy Care & Women's Health Guide",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${profile.ageGroup.label} · ${profile.dailyWalkingKm} km/day" +
                        if (profile.medicalConditions.isNotEmpty()) " · ${profile.medicalConditions.joinToString()}" else "",
                    fontSize = 12.sp,
                    color = BrandColors.DeepRose,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    filters.forEach { (id, label) ->
                        val selected = activeFilter == id
                        FilterChip(
                            selected = selected,
                            onClick = { activeFilter = id },
                            label = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                        )
                    }
                }
            }
        }

        filtered.forEach { item ->
            val userConds = profile.medicalConditions.map { it.lowercase() }.toSet()
            val matchedConds = item.conditions.filter { it.lowercase() != "all" && userConds.contains(it.lowercase()) }
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(if (matchedConds.isNotEmpty()) 1.5.dp else 1.dp, if (matchedConds.isNotEmpty()) BrandColors.DeepRose else BrandColors.RoseBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(item.citation, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = BrandColors.PinkGradientEnd, modifier = Modifier.weight(1f))
                        if (matchedConds.isNotEmpty()) {
                            Text("Matches: ${matchedConds.joinToString()}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandColors.DeepRose)
                        }
                    }

                    Text(
                        text = if (lang == AppLanguage.NE && item.title_ne.isNotBlank()) item.title_ne else item.title_en,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandColors.TextPrimary
                    )

                    Text(
                        text = if (lang == AppLanguage.NE && item.summary_ne.isNotBlank()) item.summary_ne else item.summary_en,
                        fontSize = 13.sp,
                        color = BrandColors.TextSecondary
                    )

                    val doList = if (lang == AppLanguage.NE && !item.do_list_ne.isNullOrEmpty()) item.do_list_ne else item.do_list_en.orEmpty()
                    if (doList.isNotEmpty()) {
                        Surface(color = BrandColors.SafeMintFill.copy(alpha = 0.7f), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(if (lang == AppLanguage.NE) "के गर्ने" else "What to Do", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandColors.SafeMintText)
                                doList.forEach { d ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = BrandColors.SafeMintText, modifier = Modifier.size(14.dp))
                                        Text(d, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }

                    val avoidList = if (lang == AppLanguage.NE && !item.avoid_list_ne.isNullOrEmpty()) item.avoid_list_ne else item.avoid_list_en.orEmpty()
                    if (avoidList.isNotEmpty()) {
                        Surface(color = BrandColors.BlushBg, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(if (lang == AppLanguage.NE) "के नगर्ने" else "What to Avoid", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                                avoidList.forEach { a ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Rounded.Cancel, contentDescription = null, tint = Color(0xFFC62828), modifier = Modifier.size(14.dp))
                                        Text(a, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
