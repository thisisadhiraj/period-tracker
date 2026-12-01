package com.infogiant.periodtracker.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.infogiant.periodtracker.data.AdDate
import com.infogiant.periodtracker.data.AppLanguage
import com.infogiant.periodtracker.data.BsCalendar
import com.infogiant.periodtracker.data.BsDate
import com.infogiant.periodtracker.data.CalendarSystem

object BrandColors {
    val BlushBg = Color(0xFFFFF5F7)
    val BlushSoft = Color(0xFFFFE8EF)
    val CardWhite = Color(0xFFFFFFFF)
    val RoseBorder = Color(0xFFFCE4EC)
    val DeepRose = Color(0xFFD81B60)
    val PinkGradientStart = Color(0xFFF8BBD0)
    val PinkGradientMid = Color(0xFFEC407A)
    val PinkGradientEnd = Color(0xFFAD1457)
    val TextPrimary = Color(0xFF2D1421)
    val TextSecondary = Color(0xFF5A2D42)
    val TextMuted = Color(0xFF9C5C77)
    val PeriodCrimson = Color(0xFFE11D48)
    val FertileBerry = Color(0xFF8E24AA)
    val SafeMintFill = Color(0xFFE8F5E9)
    val SafeMintText = Color(0xFF2E7D32)
    val AmberWarn = Color(0xFFF57C00)
    val AmberBg = Color(0xFFFFF8E1)
    val WhatsAppGreen = Color(0xFF25D366)
}

private val LightColorScheme = lightColorScheme(
    primary = BrandColors.DeepRose,
    onPrimary = Color.White,
    secondary = BrandColors.PinkGradientMid,
    background = BrandColors.BlushBg,
    surface = BrandColors.CardWhite,
    onBackground = BrandColors.TextPrimary,
    onSurface = BrandColors.TextPrimary,
    outline = BrandColors.RoseBorder
)

@Composable
fun PeriodTrackerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content
    )
}

@Composable
fun DualDatePickerField(
    label: String,
    valueIso: String,
    calendar: CalendarSystem,
    lang: AppLanguage,
    onChangeIso: (String) -> Unit
) {
    val bs = remember(valueIso) { BsCalendar.adToBs(valueIso) }
    val ad = remember(valueIso) { BsCalendar.parseIso(valueIso) }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = BrandColors.TextSecondary)
            Text(
                text = if (calendar == CalendarSystem.BS) BsCalendar.formatAdDate(valueIso, lang) else BsCalendar.formatBsDate(bs, lang),
                fontSize = 11.sp,
                color = BrandColors.TextMuted
            )
        }

        if (calendar == CalendarSystem.BS) {
            val years = remember { (BsCalendar.MAX_BS_YEAR downTo BsCalendar.MIN_BS_YEAR).toList() }
            val monthNames = if (lang == AppLanguage.NE) BsCalendar.bsMonthsNe else BsCalendar.bsMonthsEn
            val maxDays = BsCalendar.getDaysInBsMonth(bs.year, bs.month)
            val days = remember(maxDays) { (1..maxDays).toList() }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SimpleDropdown(
                    selectedText = BsCalendar.formatNum(bs.year, lang),
                    items = years.map { it to BsCalendar.formatNum(it, lang) },
                    modifier = Modifier.weight(1f),
                    onSelect = { y ->
                        val clamped = bs.day.coerceAtMost(BsCalendar.getDaysInBsMonth(y, bs.month))
                        onChangeIso(BsCalendar.bsToIso(BsDate(y, bs.month, clamped)))
                    }
                )
                SimpleDropdown(
                    selectedText = monthNames[bs.month - 1],
                    items = monthNames.mapIndexed { idx, s -> (idx + 1) to s },
                    modifier = Modifier.weight(1.2f),
                    onSelect = { m ->
                        val clamped = bs.day.coerceAtMost(BsCalendar.getDaysInBsMonth(bs.year, m))
                        onChangeIso(BsCalendar.bsToIso(BsDate(bs.year, m, clamped)))
                    }
                )
                SimpleDropdown(
                    selectedText = BsCalendar.formatNum(bs.day, lang),
                    items = days.map { it to BsCalendar.formatNum(it, lang) },
                    modifier = Modifier.weight(0.8f),
                    onSelect = { d ->
                        onChangeIso(BsCalendar.bsToIso(BsDate(bs.year, bs.month, d)))
                    }
                )
            }
        } else {
            val years = remember { (2038 downTo 1943).toList() }
            val monthNames = if (lang == AppLanguage.NE) BsCalendar.adMonthsNe else BsCalendar.adMonthsEn
            val maxDays = BsCalendar.getDaysInAdMonth(ad.year, ad.month)
            val days = remember(maxDays) { (1..maxDays).toList() }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SimpleDropdown(
                    selectedText = BsCalendar.formatNum(ad.year, lang),
                    items = years.map { it to BsCalendar.formatNum(it, lang) },
                    modifier = Modifier.weight(1f),
                    onSelect = { y ->
                        val clamped = ad.day.coerceAtMost(BsCalendar.getDaysInAdMonth(y, ad.month))
                        onChangeIso(BsCalendar.toIso(AdDate(y, ad.month, clamped)))
                    }
                )
                SimpleDropdown(
                    selectedText = monthNames[ad.month - 1].take(3),
                    items = monthNames.mapIndexed { idx, s -> (idx + 1) to s },
                    modifier = Modifier.weight(1.1f),
                    onSelect = { m ->
                        val clamped = ad.day.coerceAtMost(BsCalendar.getDaysInAdMonth(ad.year, m))
                        onChangeIso(BsCalendar.toIso(AdDate(ad.year, m, clamped)))
                    }
                )
                SimpleDropdown(
                    selectedText = BsCalendar.formatNum(ad.day, lang),
                    items = days.map { it to BsCalendar.formatNum(it, lang) },
                    modifier = Modifier.weight(0.8f),
                    onSelect = { d ->
                        onChangeIso(BsCalendar.toIso(AdDate(ad.year, ad.month, d)))
                    }
                )
            }
        }
    }
}

@Composable
private fun <T> SimpleDropdown(
    selectedText: String,
    items: List<Pair<T, String>>,
    modifier: Modifier = Modifier,
    onSelect: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, BrandColors.RoseBorder),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = BrandColors.TextPrimary
            ),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
            modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)
        ) {
            Text(selectedText, fontSize = 13.sp, maxLines = 1)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.heightIn(max = 280.dp)
        ) {
            items.forEach { (value, label) ->
                DropdownMenuItem(
                    text = { Text(label, fontSize = 14.sp) },
                    onClick = {
                        expanded = false
                        onSelect(value)
                    }
                )
            }
        }
    }
}
