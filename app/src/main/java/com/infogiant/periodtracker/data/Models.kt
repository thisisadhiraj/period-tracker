package com.infogiant.periodtracker.data

enum class CalendarSystem { BS, AD }
enum class AppLanguage { EN, NE }
enum class UserGoal { AVOID, CONCEIVE }

enum class BirthControlMethod(val labelEn: String, val labelNe: String) {
    NONE("None", "कुनै पनि होइन"),
    PILL("Daily Pill", "दैनिक खाने चक्की"),
    INJECTION("3-Month Injection (Sangini)", "३ महिने सङ्गिनी सुई"),
    IUD("IUD (Copper-T)", "कपर-टी / आईयूडी"),
    IMPLANT("Implant", "इम्प्लान्ट"),
    CONDOM("Condom", "कण्डम")
}

enum class ExerciseFrequency(val labelEn: String) {
    SEDENTARY("Rarely / Sedentary"),
    LIGHT("Light (1-2x / week)"),
    MODERATE("Moderate (3-4x / week)"),
    ACTIVE("Active (5+ days / week)")
}

enum class WorkStatus(val labelEn: String) {
    WORKING("Working Outside / Office"),
    STAY_AT_HOME("Stay-at-Home")
}

enum class AgeGroup(val dbTag: String, val label: String) {
    UNDER_20("under_20", "<20 yrs"),
    AGE_20_34("20_to_34", "20-34 yrs"),
    AGE_35_PLUS("35_plus", "35+ yrs")
}

data class UserProfile(
    val name: String = "",
    val birthdayIso: String = "1998-05-15",
    val ageGroup: AgeGroup = AgeGroup.AGE_20_34,
    val lastPeriodStartIso: String? = null,
    val lastPeriodEndIso: String? = null,
    val unknownLastPeriod: Boolean = false,
    val goal: UserGoal = UserGoal.AVOID,
    val birthControl: BirthControlMethod = BirthControlMethod.NONE,
    val medicalConditions: List<String> = emptyList(),
    val customCondition: String = "",
    val exerciseFrequency: ExerciseFrequency = ExerciseFrequency.LIGHT,
    val workStatus: WorkStatus = WorkStatus.WORKING,
    val dailyWalkingKm: Float = 2.5f,
    val pillReminderTime: String = "21:00",
    val pillTakenDates: List<String> = emptyList(),
    val lastInjectionDateIso: String? = null,
    val onboardingComplete: Boolean = false
)

data class PeriodEntry(
    val id: String,
    val startDate: String,
    val endDate: String? = null
)

data class IntimacyLog(
    val id: String,
    val date: String,
    val time: String,
    val isProtected: Boolean
)

enum class DayPhase {
    MENSTRUAL,
    FERTILE,
    OVULATION,
    SAFE,
    IRREGULAR,
    UNKNOWN
}

data class CycleMetrics(
    val averageCycleLength: Int,
    val averagePeriodLength: Int,
    val ovulationDayOffset: Int,
    val fertileStartOffset: Int,
    val fertileEndOffset: Int,
    val hasIrregularWarning: Boolean,
    val warningMessagesEn: List<String>,
    val warningMessagesNe: List<String>
)

data class CycleDayStatus(
    val isoDate: String,
    val cycleDay: Int?,
    val phase: DayPhase,
    val phaseLabelEn: String,
    val phaseLabelNe: String,
    val isPeriodDay: Boolean,
    val isFertileDay: Boolean,
    val isOvulationDay: Boolean,
    val isSafeDay: Boolean,
    val hasWarning: Boolean,
    val warningReasonEn: String?,
    val warningReasonNe: String?,
    val whatToDoEn: List<String>,
    val whatToDoNe: List<String>,
    val whatToAvoidEn: List<String>,
    val whatToAvoidNe: List<String>,
    val intimacyLogs: List<IntimacyLog>
)

data class PostSexGuidance(
    val hoursElapsed: Int,
    val isUrgentEcWindow: Boolean,
    val headlineEn: String,
    val headlineNe: String,
    val doNowEn: List<String>,
    val doNowNe: List<String>,
    val avoidNowEn: List<String>,
    val avoidNowNe: List<String>
)

data class HealthArticle(
    val id: String = "",
    val category: String = "",
    val age_groups: List<String> = emptyList(),
    val conditions: List<String> = emptyList(),
    val trimester: List<String>? = null,
    val goal: List<String>? = null,
    val sex_frequency: List<String>? = null,
    val title_en: String = "",
    val summary_en: String = "",
    val do_list_en: List<String>? = null,
    val avoid_list_en: List<String>? = null,
    val title_ne: String = "",
    val summary_ne: String = "",
    val do_list_ne: List<String>? = null,
    val avoid_list_ne: List<String>? = null,
    val citation: String = ""
)

data class FAQItem(
    val id: String,
    val questionEn: String,
    val questionNe: String,
    val answerEn: String,
    val answerNe: String,
    val source: String
)
