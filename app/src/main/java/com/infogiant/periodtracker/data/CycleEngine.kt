package com.infogiant.periodtracker.data

import kotlin.math.max
import kotlin.math.roundToInt

object CycleEngine {

    fun computeAgeGroup(birthdayIso: String, refIso: String): AgeGroup {
        val days = BsCalendar.diffDaysIso(birthdayIso, refIso)
        val age = (days / 365.25).toInt()
        return when {
            age < 20 -> AgeGroup.UNDER_20
            age < 35 -> AgeGroup.AGE_20_34
            else -> AgeGroup.AGE_35_PLUS
        }
    }

    fun computeCycleMetrics(periods: List<PeriodEntry>, profile: UserProfile): CycleMetrics {
        val sorted = periods.sortedBy { it.startDate }
        val cycleLengths = mutableListOf<Int>()
        val periodLengths = mutableListOf<Int>()
        val warningsEn = mutableListOf<String>()
        val warningsNe = mutableListOf<String>()

        for (i in 1 until sorted.size) {
            val diff = BsCalendar.diffDaysIso(sorted[i - 1].startDate, sorted[i].startDate)
            if (diff in 12..90) cycleLengths.add(diff)
        }

        for (p in sorted) {
            if (!p.endDate.isNullOrBlank()) {
                val dur = BsCalendar.diffDaysIso(p.startDate, p.endDate) + 1
                if (dur in 1..20) periodLengths.add(dur)
            }
        }

        val avgCycle = if (cycleLengths.isNotEmpty()) cycleLengths.average().roundToInt() else 28
        val avgPeriod = if (periodLengths.isNotEmpty()) periodLengths.average().roundToInt() else 5

        val latestCycle = cycleLengths.lastOrNull()
        val latestBleed = periodLengths.lastOrNull()

        if (latestCycle != null && latestCycle < 21) {
            warningsEn.add("Recent cycle ($latestCycle days) is shorter than 21 days. Consult a gynecologist.")
            warningsNe.add("पछिल्लो चक्र ($latestCycle दिन) २१ दिनभन्दा छोटो छ। चिकित्सकको सल्लाह लिनुहोस्।")
        }
        if (latestCycle != null && latestCycle > 35) {
            warningsEn.add("Recent cycle ($latestCycle days) exceeds 35 days. Medical check recommended.")
            warningsNe.add("पछिल्लो चक्र ($latestCycle दिन) ३५ दिनभन्दा लामो छ। स्वास्थ्य जाँच गराउनुहोस्।")
        }
        if (latestBleed != null && latestBleed > 8) {
            warningsEn.add("Bleeding lasted $latestBleed days (>8 days). Check for anemia or hormonal balance.")
            warningsNe.add("रक्तस्राव $latestBleed दिन (>८ दिन) चल्यो। स्वास्थ्य जाँच गराउनुहोस्।")
        }

        if (!profile.lastPeriodStartIso.isNullOrBlank() && !profile.lastPeriodEndIso.isNullOrBlank() && warningsEn.isEmpty()) {
            val dur = BsCalendar.diffDaysIso(profile.lastPeriodStartIso, profile.lastPeriodEndIso) + 1
            if (dur > 8) {
                warningsEn.add("Bleeding lasted $dur days (>8 days). Seek clinical evaluation.")
                warningsNe.add("रक्तस्राव $dur दिन (>८ दिन) चल्यो। स्वास्थ्य जाँच गराउनुहोस्।")
            }
        }

        val ovulationOffset = max(10, avgCycle - 14)
        val fertileStart = max(avgPeriod + 1, ovulationOffset - 5)
        val fertileEnd = ovulationOffset + 1

        return CycleMetrics(
            averageCycleLength = avgCycle,
            averagePeriodLength = avgPeriod,
            ovulationDayOffset = ovulationOffset,
            fertileStartOffset = fertileStart,
            fertileEndOffset = fertileEnd,
            hasIrregularWarning = warningsEn.isNotEmpty(),
            warningMessagesEn = warningsEn,
            warningMessagesNe = warningsNe
        )
    }

    private fun getActiveAnchor(isoDate: String, periods: List<PeriodEntry>, profile: UserProfile): PeriodEntry? {
        val list = periods.toMutableList()
        if (!profile.lastPeriodStartIso.isNullOrBlank() && list.none { it.startDate == profile.lastPeriodStartIso }) {
            list.add(PeriodEntry("profile-anchor", profile.lastPeriodStartIso, profile.lastPeriodEndIso))
        }
        return list.filter { it.startDate <= isoDate }.maxByOrNull { it.startDate }
    }

    fun evaluateCycleDay(
        isoDate: String,
        periods: List<PeriodEntry>,
        intimacyLogs: List<IntimacyLog>,
        profile: UserProfile,
        metrics: CycleMetrics
    ): CycleDayStatus {
        val dayLogs = intimacyLogs.filter { it.date == isoDate }
        val anchor = getActiveAnchor(isoDate, periods, profile)
            ?: return CycleDayStatus(
                isoDate = isoDate,
                cycleDay = null,
                phase = DayPhase.UNKNOWN,
                phaseLabelEn = "Waiting for Period Log",
                phaseLabelNe = "महिनावारी मिति दर्ता गर्न बाँकी",
                isPeriodDay = false,
                isFertileDay = false,
                isOvulationDay = false,
                isSafeDay = false,
                hasWarning = false,
                warningReasonEn = null,
                warningReasonNe = null,
                whatToDoEn = listOf(
                    "Tap 'Log Period Started Today' when bleeding starts.",
                    "Use barrier protection until your cycle pattern is recorded."
                ),
                whatToDoNe = listOf(
                    "महिनावारी सुरु हुनासाथ 'आज महिनावारी सुरु भयो' मा ट्याप गर्नुहोस्।",
                    "चक्र निश्चित नहुन्जेल कण्डम प्रयोग गर्नुहोस्।"
                ),
                whatToAvoidEn = listOf("Avoid relying on calendar estimates before logging a period."),
                whatToAvoidNe = listOf("महिनावारी दर्ता नगरी पात्रोको भर नपर्नुहोस्।"),
                intimacyLogs = dayLogs
            )

        val cycleDayRaw = BsCalendar.diffDaysIso(anchor.startDate, isoDate) + 1
        val explicitMatch = periods.find { p ->
            val end = p.endDate ?: BsCalendar.addDaysIso(p.startDate, metrics.averagePeriodLength - 1)
            isoDate >= p.startDate && isoDate <= end
        }

        val projectedDay = if (cycleDayRaw > metrics.averageCycleLength && isoDate > anchor.startDate) {
            ((cycleDayRaw - 1) % metrics.averageCycleLength) + 1
        } else {
            cycleDayRaw
        }

        val isPeriod = explicitMatch != null || (projectedDay in 1..metrics.averagePeriodLength)
        val isOvulation = projectedDay == metrics.ovulationDayOffset
        val isFertile = !isPeriod && projectedDay in metrics.fertileStartOffset..metrics.fertileEndOffset
        val isLate = cycleDayRaw > 35 && explicitMatch == null

        val phase = when {
            isPeriod -> DayPhase.MENSTRUAL
            isOvulation -> DayPhase.OVULATION
            isFertile -> DayPhase.FERTILE
            isLate -> DayPhase.IRREGULAR
            else -> DayPhase.SAFE
        }

        val (labelEn, labelNe) = when (phase) {
            DayPhase.MENSTRUAL -> "Period / Menstruation" to "महिनावारीको दिन"
            DayPhase.OVULATION -> "Peak Ovulation Day" to "अण्डा निस्कने मुख्य दिन"
            DayPhase.FERTILE -> "High Fertility Window" to "उच्च गर्भधारण सम्भावना"
            DayPhase.IRREGULAR -> "Extended Cycle (>35 Days)" to "ढिलो भएको चक्र (>३५ दिन)"
            DayPhase.SAFE -> "Lower Pregnancy Chance" to "गर्भ रहने कम सम्भावना"
            DayPhase.UNKNOWN -> "Waiting for Period Log" to "महिनावारी दर्ता बाँकी"
        }

        val bleedDays = if (explicitMatch?.endDate != null) {
            BsCalendar.diffDaysIso(explicitMatch.startDate, explicitMatch.endDate) + 1
        } else 0
        val hasWarn = isLate || bleedDays > 8 || metrics.hasIrregularWarning
        val warnEn = when {
            isLate -> "Day $cycleDayRaw exceeds 35 days. Consider a pregnancy test or doctor visit."
            bleedDays > 8 -> "Bleeding recorded for $bleedDays days (>8 days). Medical review advised."
            else -> metrics.warningMessagesEn.firstOrNull()
        }
        val warnNe = when {
            isLate -> "चक्र $cycleDayRaw दिन नाघेको छ। गर्भ परीक्षण वा स्वास्थ्य जाँच गराउनुहोस्।"
            bleedDays > 8 -> "$bleedDays दिन (>८ दिन) रक्तस्राव भएको छ। स्वास्थ्य जाँच गराउनुहोस्।"
            else -> metrics.warningMessagesNe.firstOrNull()
        }

        val doEn = mutableListOf<String>()
        val doNe = mutableListOf<String>()
        val avoidEn = mutableListOf<String>()
        val avoidNe = mutableListOf<String>()

        when (phase) {
            DayPhase.MENSTRUAL -> {
                doEn.add("Stay hydrated and eat iron-rich foods (saag, lentils, eggs) with vitamin C.")
                doEn.add("Change sanitary pads every 4-6 hours for hygiene.")
                doNe.add("प्रशस्त पानी र आइरनयुक्त खाना (साग, दाल, कागती) खानुहोस्।")
                doNe.add("हरेक ४-६ घण्टामा प्याड बदल्नुहोस्।")
                avoidEn.add("Avoid heavy lifting during strong cramps or heavy flow.")
                avoidNe.add("धेरै रगत बगेको वा पेट दुखेको बेला भारी नउचाल्नुहोस्।")
            }
            DayPhase.FERTILE, DayPhase.OVULATION -> {
                if (profile.goal == UserGoal.AVOID) {
                    doEn.add("Use a condom every time or verify daily pill/Sangini/IUD coverage.")
                    doNe.add("हरेकपटक कण्डम वा नियमित गर्भनिरोधक साधन प्रयोग गर्नुहोस्।")
                    avoidEn.add("Avoid unprotected sex today — highest fertility window.")
                    avoidNe.add("आज असुरक्षित यौन सम्पर्क नगर्नुहोस् — उच्च गर्भधारण समय हो।")
                } else {
                    doEn.add("Best days to try: intercourse every 1-2 days maximizes conception.")
                    doEn.add("Take 400 mcg folic acid daily and get restful sleep.")
                    doNe.add("गर्भधारणको उत्तम समय: १-२ दिनको फरकमा सम्पर्क राख्नुहोस्।")
                    doNe.add("दैनिक ४०० माइक्रोग्राम फोलिक एसिड खानुहोस्।")
                    avoidEn.add("Avoid alcohol, smoking, and harsh lubricants.")
                    avoidNe.add("मदिरा, धुम्रपान र केमिकल लुब्रिकेन्टबाट बच्नुहोस्।")
                }
            }
            DayPhase.IRREGULAR -> {
                doEn.add("Take a morning urine pregnancy test if sexually active.")
                doEn.add("Consult a clinician to evaluate PCOS, thyroid, or stress.")
                doNe.add("गर्भ परीक्षण गर्नुहोस् वा पिसिओएस/थाइरोइड जाँच गराउनुहोस्।")
                avoidEn.add("Avoid self-medicating with period-inducing tablets.")
                avoidNe.add("डाक्टरको सल्लाहबिना महिनावारी झार्ने औषधि नखानुहोस्।")
            }
            else -> {
                if (profile.goal == UserGoal.AVOID) {
                    doEn.add("Lower pregnancy chance phase, but keep your birth control active.")
                    doNe.add("कम उर्वर दिन भए पनि नियमित गर्भनिरोधक जारी राख्नुहोस्।")
                    avoidEn.add("Avoid skipping daily pills or delaying Sangini renewal.")
                    avoidNe.add("चक्की वा सङ्गिनी सुईको समय नछुटाउनुहोस्।")
                } else {
                    doEn.add("Maintain daily folic acid, iron-rich meals, and light walking.")
                    doNe.add("फोलिक एसिड, पोषिलो खाना र हल्का हिँडाइ जारी राख्नुहोस्।")
                    avoidEn.add("Avoid tobacco, alcohol, and unprescribed painkillers.")
                    avoidNe.add("चुरोट, मदिरा र जथाभावी औषधि नखानुहोस्।")
                }
            }
        }

        if (profile.birthControl == BirthControlMethod.PILL) {
            doEn.add("Take your daily pill at ${profile.pillReminderTime}.")
            doNe.add("दैनिक चक्की ${profile.pillReminderTime} बजे खानुहोस्।")
        } else if (profile.birthControl == BirthControlMethod.INJECTION) {
            doEn.add("Track your 90-day Sangini renewal date.")
            doNe.add("९० दिने सङ्गिनी सुई मिति जाँच गर्नुहोस्।")
        }

        return CycleDayStatus(
            isoDate = isoDate,
            cycleDay = cycleDayRaw,
            phase = phase,
            phaseLabelEn = labelEn,
            phaseLabelNe = labelNe,
            isPeriodDay = isPeriod,
            isFertileDay = isFertile,
            isOvulationDay = isOvulation,
            isSafeDay = phase == DayPhase.SAFE,
            hasWarning = hasWarn,
            warningReasonEn = warnEn,
            warningReasonNe = warnNe,
            whatToDoEn = doEn,
            whatToDoNe = doNe,
            whatToAvoidEn = avoidEn,
            whatToAvoidNe = avoidNe,
            intimacyLogs = dayLogs
        )
    }

    fun getImmediatePostSexGuidance(
        log: IntimacyLog,
        dayStatus: CycleDayStatus,
        profile: UserProfile
    ): PostSexGuidance {
        val today = BsCalendar.getTodayIso()
        val diffDays = BsCalendar.diffDaysIso(log.date, today)
        val hours = (diffDays * 24).coerceAtLeast(0)

        val hormonalActive = profile.birthControl in setOf(
            BirthControlMethod.PILL,
            BirthControlMethod.INJECTION,
            BirthControlMethod.IUD,
            BirthControlMethod.IMPLANT
        )

        if (profile.goal == UserGoal.AVOID) {
            val highRisk = !log.isProtected && !hormonalActive &&
                (dayStatus.isFertileDay || dayStatus.isOvulationDay || dayStatus.phase == DayPhase.UNKNOWN || dayStatus.phase == DayPhase.IRREGULAR)

            if (highRisk) {
                return PostSexGuidance(
                    hoursElapsed = hours,
                    isUrgentEcWindow = hours <= 120,
                    headlineEn = if (hours <= 72) "Unprotected Sex — Act Within 72 Hours" else "Unprotected Sex on Fertile/Uncertain Day",
                    headlineNe = if (hours <= 72) "असुरक्षित सम्पर्क — ७२ घण्टाभित्र कदम चाल्नुहोस्" else "उर्वर दिनमा असुरक्षित सम्पर्क",
                    doNowEn = listOf(
                        "Consider Emergency Contraceptive Pill (Levonorgestrel 1.5 mg / i-Pill) within 24-72 hours, or Copper IUD within 120 hours.",
                        "Urinate shortly after sex and wash gently externally with warm water.",
                        "Use condoms for all remaining encounters in this cycle."
                    ),
                    doNowNe = listOf(
                        "२४-७२ घण्टाभित्र आकस्मिक गर्भनिरोधक चक्की (i-Pill / E-Con) वा १२० घण्टाभित्र कपर-टी विचार गर्नुहोस्।",
                        "पिसाब संक्रमणबाट बच्न तुरुन्त पिसाब फेर्नुहोस् र सफा पानीले बाहिरी भाग पखाल्नुहोस्।",
                        "यो चक्रभरि कण्डम प्रयोग गर्नुहोस्।"
                    ),
                    avoidNowEn = listOf(
                        "Do NOT douche inside the vagina — it does not prevent pregnancy.",
                        "Do NOT delay if still inside the 72-120 hour emergency window."
                    ),
                    avoidNowNe = listOf(
                        "योनिभित्र डूश (पखाल्ने) नगर्नुहोस् — यसले गर्भ रोक्दैन।",
                        "आकस्मिक समय बाँकी छँदै ढिला नगर्नुहोस्।"
                    )
                )
            }

            return PostSexGuidance(
                hoursElapsed = hours,
                isUrgentEcWindow = false,
                headlineEn = if (log.isProtected) "Protected Sex Logged — Immediate Care" else "Sex Logged (Active Contraception / Lower Chance)",
                headlineNe = if (log.isProtected) "सुरक्षित सम्पर्क दर्ता — तत्काल हेरचाह" else "सम्पर्क दर्ता (नियमित साधन / कम उर्वर)",
                doNowEn = listOf(
                    "Urinate soon after sex and rinse externally with clean water to prevent UTIs.",
                    "Confirm condom did not slip or tear; continue daily pills or injection schedule."
                ),
                doNowNe = listOf(
                    "सम्पर्कपछि पिसाब फेर्नुहोस् र बाहिरी भाग सफा पानीले धुनुहोस्।",
                    "कण्डम नच्यातिएको सुनिश्चित गर्नुहोस् र नियमित साधन जारी राख्नुहोस्।"
                ),
                avoidNowEn = listOf("Avoid vaginal douching or scented soaps."),
                avoidNowNe = listOf("सुगन्धित साबुन वा भित्री योनि सफाइ नगर्नुहोस्।")
            )
        }

        return PostSexGuidance(
            hoursElapsed = hours,
            isUrgentEcWindow = false,
            headlineEn = "Conception Care — Immediate Post-Sex Guidance",
            headlineNe = "गर्भधारण हेरचाह — सम्पर्कपछिको सल्लाह",
            doNowEn = listOf(
                "Rest comfortably lying down for 10-15 minutes after sex.",
                "Continue daily 400 mcg folic acid and stay well-hydrated."
            ),
            doNowNe = listOf(
                "सम्पर्कपछि १०-१५ मिनेट आरामले पल्टिनुहोस्।",
                "दैनिक ४०० माइक्रोग्राम फोलिक एसिड र पानी निरन्तर लिनुहोस्।"
            ),
            avoidNowEn = listOf(
                "Do NOT douche or wash inside the vagina immediately after sex.",
                "Avoid NSAIDs (ibuprofen) around ovulation."
            ),
            avoidNowNe = listOf(
                "सम्पर्कपछि तुरुन्त योनिभित्र नपखाल्नुहोस्।",
                "ओभुलेसनमा इबुप्रोफेन जस्ता औषधि नखानुहोस्।"
            )
        )
    }
}
