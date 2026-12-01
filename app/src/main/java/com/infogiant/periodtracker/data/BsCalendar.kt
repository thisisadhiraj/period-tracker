package com.infogiant.periodtracker.data

import java.util.Calendar
import java.util.Locale

data class BsDate(val year: Int, val month: Int, val day: Int)
data class AdDate(val year: Int, val month: Int, val day: Int)

data class CalendarCell(
    val isoDate: String,
    val displayDay: Int,
    val secondaryDay: String,
    val isToday: Boolean
)

data class MonthGrid(
    val leadingEmpty: Int,
    val cells: List<CalendarCell>,
    val titleEn: String,
    val titleNe: String
)

object BsCalendar {
    const val MIN_BS_YEAR = 2000
    const val MAX_BS_YEAR = 2095

    // Verified Bikram Sambat month lengths 2000 B.S. (1943-04-14) to 2095 B.S. (2038)
    private val bsMonthDays: Map<Int, IntArray> = mapOf(
        2000 to intArrayOf(30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
        2001 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2002 to intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        2003 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        2004 to intArrayOf(30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
        2005 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2006 to intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        2007 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        2008 to intArrayOf(31, 31, 31, 32, 31, 31, 29, 30, 30, 29, 29, 31),
        2009 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2010 to intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        2011 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        2012 to intArrayOf(31, 31, 31, 32, 31, 31, 29, 30, 30, 29, 30, 30),
        2013 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2014 to intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        2015 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        2016 to intArrayOf(31, 31, 31, 32, 31, 31, 29, 30, 30, 29, 30, 30),
        2017 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2018 to intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        2019 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        2020 to intArrayOf(31, 31, 31, 32, 31, 31, 29, 30, 30, 29, 30, 30),
        2021 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2022 to intArrayOf(30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
        2023 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2024 to intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        2025 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        2026 to intArrayOf(30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
        2027 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2028 to intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        2029 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        2030 to intArrayOf(30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
        2031 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2032 to intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        2033 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        2034 to intArrayOf(30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
        2035 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2036 to intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        2037 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        2038 to intArrayOf(30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
        2039 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2040 to intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        2041 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        2042 to intArrayOf(30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
        2043 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2044 to intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        2045 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        2046 to intArrayOf(30, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
        2047 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2048 to intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        2049 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        2050 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
        2051 to intArrayOf(31, 31, 31, 32, 31, 31, 30, 29, 30, 29, 30, 30),
        2052 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2053 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        2054 to intArrayOf(31, 31, 31, 32, 31, 31, 30, 29, 30, 29, 30, 30),
        2055 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2056 to intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        2057 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        2058 to intArrayOf(31, 31, 31, 32, 31, 31, 30, 29, 30, 29, 30, 30),
        2059 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2060 to intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        2061 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        2062 to intArrayOf(30, 32, 31, 32, 31, 31, 29, 30, 29, 30, 29, 31),
        2063 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2064 to intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        2065 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        2066 to intArrayOf(31, 31, 31, 32, 31, 31, 29, 30, 30, 29, 30, 30),
        2067 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2068 to intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        2069 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        2070 to intArrayOf(31, 31, 31, 32, 31, 31, 29, 30, 30, 29, 30, 30),
        2071 to intArrayOf(31, 31, 32, 31, 31, 30, 30, 29, 30, 29, 30, 31),
        2072 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        2073 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 31),
        2074 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2075 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2076 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 30),
        2077 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
        2078 to intArrayOf(31, 31, 31, 32, 31, 31, 30, 29, 30, 29, 30, 30),
        2079 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2080 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 30),
        2081 to intArrayOf(31, 31, 32, 32, 31, 30, 30, 30, 29, 30, 29, 31),
        2082 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2083 to intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        2084 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 30),
        2085 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
        2086 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2087 to intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        2088 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 30),
        2089 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
        2090 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2091 to intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30),
        2092 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 29, 30, 30),
        2093 to intArrayOf(31, 32, 31, 32, 31, 30, 30, 30, 29, 30, 29, 31),
        2094 to intArrayOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        2095 to intArrayOf(31, 31, 32, 32, 31, 30, 30, 29, 30, 29, 30, 30)
    )

    val bsMonthsEn = listOf(
        "Baisakh", "Jestha", "Ashadh", "Shrawan", "Bhadra", "Ashwin",
        "Kartik", "Mangsir", "Poush", "Magh", "Falgun", "Chaitra"
    )
    val bsMonthsNe = listOf(
        "वैशाख", "जेठ", "असार", "साउन", "भदौ", "असोज",
        "कात्तिक", "मंसिर", "पुस", "माघ", "फागुन", "चैत"
    )
    val adMonthsEn = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    val adMonthsNe = listOf(
        "जनवरी", "फेब्रुअरी", "मार्च", "अप्रिल", "मे", "जुन",
        "जुलाई", "अगस्ट", "सेप्टेम्बर", "अक्टोबर", "नोभेम्बर", "डिसेम्बर"
    )
    val weekdaysEn = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    val weekdaysNe = listOf("आइत", "सोम", "मंगल", "बुध", "बिही", "शुक्र", "शनि")

    private val nepaliDigits = charArrayOf('०', '१', '२', '३', '४', '५', '६', '७', '८', '९')
    private val anchorEpochDay = daysFromCivil(1943, 4, 14) // 2000-01-01 B.S.

    fun formatNum(value: Int, lang: AppLanguage): String {
        val raw = value.toString()
        if (lang == AppLanguage.EN) return raw
        val sb = StringBuilder(raw.length)
        for (ch in raw) {
            if (ch in '0'..'9') sb.append(nepaliDigits[ch - '0']) else sb.append(ch)
        }
        return sb.toString()
    }

    // Pure arithmetic civil-date <-> epoch-day (Howard Hinnant algorithm, works on API 24+)
    fun daysFromCivil(year: Int, month: Int, day: Int): Long {
        val y = if (month <= 2) year - 1L else year.toLong()
        val era = (if (y >= 0) y else y - 399) / 400
        val yoe = y - era * 400
        val doy = (153 * (month + (if (month > 2) -3 else 9)) + 2) / 5 + day - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146097 + doe - 719468
    }

    fun civilFromDays(zInput: Long): AdDate {
        val z = zInput + 719468
        val era = (if (z >= 0) z else z - 146096) / 146097
        val doe = z - era * 146097
        val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
        val y = yoe + era * 400
        val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
        val mp = (5 * doy + 2) / 153
        val d = (doy - (153 * mp + 2) / 5 + 1).toInt()
        val m = (mp + (if (mp < 10) 3 else -9)).toInt()
        val finalY = (y + (if (m <= 2) 1 else 0)).toInt()
        return AdDate(finalY, m, d)
    }

    fun parseIso(iso: String): AdDate {
        val parts = iso.split("-")
        return AdDate(
            parts.getOrNull(0)?.toIntOrNull() ?: 2026,
            parts.getOrNull(1)?.toIntOrNull() ?: 1,
            parts.getOrNull(2)?.toIntOrNull() ?: 1
        )
    }

    fun toIso(ad: AdDate): String =
        String.format(Locale.US, "%04d-%02d-%02d", ad.year, ad.month, ad.day)

    fun getTodayIso(): String {
        val cal = Calendar.getInstance()
        return toIso(
            AdDate(
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
            )
        )
    }

    fun getCurrentTimeHhMm(): String {
        val cal = Calendar.getInstance()
        return String.format(
            Locale.US,
            "%02d:%02d",
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE)
        )
    }

    fun diffDaysIso(fromIso: String, toIso: String): Int {
        val a = parseIso(fromIso)
        val b = parseIso(toIso)
        return (daysFromCivil(b.year, b.month, b.day) - daysFromCivil(a.year, a.month, a.day)).toInt()
    }

    fun addDaysIso(iso: String, days: Int): String {
        val a = parseIso(iso)
        val next = civilFromDays(daysFromCivil(a.year, a.month, a.day) + days)
        return toIso(next)
    }

    fun getDaysInBsMonth(year: Int, month: Int): Int {
        val arr = bsMonthDays[year] ?: return 30
        return if (month in 1..12) arr[month - 1] else 30
    }

    fun getDaysInAdMonth(year: Int, month: Int): Int {
        return when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if ((year % 4 == 0 && year % 100 != 0) || year % 400 == 0) 29 else 28
            else -> 30
        }
    }

    fun getWeekdayFromIso(iso: String): Int {
        val a = parseIso(iso)
        val z = daysFromCivil(a.year, a.month, a.day)
        // 1970-01-01 (epochDay 0) was Thursday (4)
        val mod = ((z + 4) % 7 + 7) % 7
        return mod.toInt() // 0 = Sun .. 6 = Sat
    }

    fun adToBs(isoDate: String): BsDate {
        val ad = parseIso(isoDate)
        var remaining = (daysFromCivil(ad.year, ad.month, ad.day) - anchorEpochDay).toInt()
        if (remaining < 0) return BsDate(MIN_BS_YEAR, 1, 1)

        var bsYear = MIN_BS_YEAR
        while (bsYear <= MAX_BS_YEAR) {
            val yearDays = bsMonthDays[bsYear]?.sum() ?: break
            if (remaining >= yearDays) {
                remaining -= yearDays
                bsYear++
            } else {
                break
            }
        }
        if (bsYear > MAX_BS_YEAR) {
            val last = bsMonthDays[MAX_BS_YEAR]!![11]
            return BsDate(MAX_BS_YEAR, 12, last)
        }

        val months = bsMonthDays[bsYear]!!
        var bsMonth = 1
        for (i in 0 until 12) {
            if (remaining < months[i]) {
                bsMonth = i + 1
                break
            }
            remaining -= months[i]
        }
        return BsDate(bsYear, bsMonth, remaining + 1)
    }

    fun bsToIso(bs: BsDate): String {
        val year = bs.year.coerceIn(MIN_BS_YEAR, MAX_BS_YEAR)
        val month = bs.month.coerceIn(1, 12)
        val day = bs.day.coerceIn(1, getDaysInBsMonth(year, month))

        var totalDays = 0L
        for (y in MIN_BS_YEAR until year) {
            totalDays += (bsMonthDays[y]?.sum() ?: 365)
        }
        val curr = bsMonthDays[year]!!
        for (m in 0 until (month - 1)) {
            totalDays += curr[m]
        }
        totalDays += (day - 1)
        return toIso(civilFromDays(anchorEpochDay + totalDays))
    }

    fun formatBsDate(bs: BsDate, lang: AppLanguage): String {
        val mName = if (lang == AppLanguage.NE) bsMonthsNe[bs.month - 1] else bsMonthsEn[bs.month - 1]
        val dStr = formatNum(bs.day, lang)
        val yStr = formatNum(bs.year, lang)
        return if (lang == AppLanguage.NE) "$yStr $mName $dStr" else "$mName $dStr, $yStr B.S."
    }

    fun formatAdDate(iso: String, lang: AppLanguage): String {
        val ad = parseIso(iso)
        val mName = if (lang == AppLanguage.NE) adMonthsNe[ad.month - 1] else adMonthsEn[ad.month - 1]
        val dStr = formatNum(ad.day, lang)
        val yStr = formatNum(ad.year, lang)
        return if (lang == AppLanguage.NE) "$yStr $mName $dStr" else "$mName $dStr, $yStr"
    }

    fun buildMonthGrid(
        calendar: CalendarSystem,
        year: Int,
        month: Int,
        todayIso: String
    ): MonthGrid {
        if (calendar == CalendarSystem.BS) {
            val daysCount = getDaysInBsMonth(year, month)
            val firstIso = bsToIso(BsDate(year, month, 1))
            val leading = getWeekdayFromIso(firstIso)
            val cells = (1..daysCount).map { d ->
                val iso = bsToIso(BsDate(year, month, d))
                val ad = parseIso(iso)
                CalendarCell(
                    isoDate = iso,
                    displayDay = d,
                    secondaryDay = "${adMonthsEn[ad.month - 1].take(3)} ${ad.day}",
                    isToday = iso == todayIso
                )
            }
            return MonthGrid(
                leadingEmpty = leading,
                cells = cells,
                titleEn = "${bsMonthsEn[month - 1]} $year B.S.",
                titleNe = "${bsMonthsNe[month - 1]} ${formatNum(year, AppLanguage.NE)}"
            )
        } else {
            val daysCount = getDaysInAdMonth(year, month)
            val firstIso = toIso(AdDate(year, month, 1))
            val leading = getWeekdayFromIso(firstIso)
            val cells = (1..daysCount).map { d ->
                val iso = toIso(AdDate(year, month, d))
                val bs = adToBs(iso)
                CalendarCell(
                    isoDate = iso,
                    displayDay = d,
                    secondaryDay = "${bsMonthsEn[bs.month - 1].take(3)} ${bs.day}",
                    isToday = iso == todayIso
                )
            }
            return MonthGrid(
                leadingEmpty = leading,
                cells = cells,
                titleEn = "${adMonthsEn[month - 1]} $year A.D.",
                titleNe = "${adMonthsNe[month - 1]} ${formatNum(year, AppLanguage.NE)}"
            )
        }
    }
}
