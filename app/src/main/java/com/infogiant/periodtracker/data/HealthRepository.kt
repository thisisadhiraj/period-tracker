package com.infogiant.periodtracker.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class HealthRepository(context: Context) {
    private val prefs = context.getSharedPreferences("period_tracker_offline_v1", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val appContext = context.applicationContext

    fun loadProfile(): UserProfile {
        val raw = prefs.getString("profile", null) ?: return UserProfile()
        return runCatching { gson.fromJson(raw, UserProfile::class.java) }.getOrDefault(UserProfile())
    }

    fun saveProfile(profile: UserProfile) {
        prefs.edit().putString("profile", gson.toJson(profile)).apply()
    }

    fun loadPeriods(): List<PeriodEntry> {
        val raw = prefs.getString("periods", null) ?: return emptyList()
        val type = object : TypeToken<List<PeriodEntry>>() {}.type
        return runCatching { gson.fromJson<List<PeriodEntry>>(raw, type) }.getOrDefault(emptyList())
    }

    fun savePeriods(list: List<PeriodEntry>) {
        prefs.edit().putString("periods", gson.toJson(list)).apply()
    }

    fun loadIntimacyLogs(): List<IntimacyLog> {
        val raw = prefs.getString("intimacy", null) ?: return emptyList()
        val type = object : TypeToken<List<IntimacyLog>>() {}.type
        return runCatching { gson.fromJson<List<IntimacyLog>>(raw, type) }.getOrDefault(emptyList())
    }

    fun saveIntimacyLogs(list: List<IntimacyLog>) {
        prefs.edit().putString("intimacy", gson.toJson(list)).apply()
    }

    fun loadCalendarSystem(): CalendarSystem {
        val name = prefs.getString("calendar", CalendarSystem.BS.name)
        return runCatching { CalendarSystem.valueOf(name ?: "BS") }.getOrDefault(CalendarSystem.BS)
    }

    fun saveCalendarSystem(cal: CalendarSystem) {
        prefs.edit().putString("calendar", cal.name).apply()
    }

    fun loadLanguage(): AppLanguage {
        val name = prefs.getString("language", AppLanguage.EN.name)
        return runCatching { AppLanguage.valueOf(name ?: "EN") }.getOrDefault(AppLanguage.EN)
    }

    fun saveLanguage(lang: AppLanguage) {
        prefs.edit().putString("language", lang.name).apply()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }

    fun loadAllHealthArticles(): List<HealthArticle> {
        val type = object : TypeToken<List<HealthArticle>>() {}.type
        val list1 = runCatching {
            appContext.assets.open("nepal_womens_health_starter_db.json").bufferedReader().use {
                gson.fromJson<List<HealthArticle>>(it.readText(), type)
            }
        }.getOrDefault(emptyList())

        val list2 = runCatching {
            appContext.assets.open("basic_app_womens_health_db.json").bufferedReader().use {
                gson.fromJson<List<HealthArticle>>(it.readText(), type)
            }
        }.getOrDefault(emptyList())

        return list1 + list2
    }

    companion object {
        val VERIFIED_FAQS = listOf(
            FAQItem(
                id = "late_early",
                questionEn = "Why is my period late or arriving earlier than usual?",
                questionNe = "मेरो महिनावारी किन ढिलो वा छिटो हुन्छ?",
                answerEn = "Normal cycles range between 21 and 35 days. Stress, travel, illness, or weight changes can shift ovulation by a few days. Take a pregnancy test if sexually active. Consistently <21 days, >35 days, or bleeding >8 days warrants medical checkup.",
                answerNe = "सामान्य चक्र २१ देखि ३५ दिनको हुन्छ। तनाव, यात्रा वा तौल परिवर्तनले केहि दिन फरक पर्न सक्छ। २१ दिनभन्दा कम, ३५ दिनभन्दा बढी वा ८ दिनभन्दा बढी रक्तस्राव भएमा चिकित्सकलाई देखाउनुहोस्।",
                source = "ACOG & WHO"
            ),
            FAQItem(
                id = "safe_fertile",
                questionEn = "How do Safe Days vs. Fertile Days work?",
                questionNe = "सुरक्षित दिन र उर्वर दिन कसरी काम गर्छन्?",
                answerEn = "Ovulation occurs ~14 days before your next period. Sperm live up to 5 days and the egg ~24 hours, creating a 6-day fertile window. Calendar estimates help planning but are not 100% contraception.",
                answerNe = "अर्को महिनावारीभन्दा करिब १४ दिनअघि अण्डा निस्कन्छ। शुक्रकीट ५ दिनसम्म बाँच्ने भएकाले ६ दिन उच्च उर्वर समय हुन्छ।",
                source = "WHO Family Planning"
            ),
            FAQItem(
                id = "missed_pill",
                questionEn = "What should I do if I miss a daily birth control pill?",
                questionNe = "दैनिक गर्भनिरोधक चक्की छुटेमा के गर्ने?",
                answerEn = "1 pill missed: take it immediately and continue next pill on schedule. 2+ active pills missed: take the most recent missed pill now, discard older missed pills, and use condoms for 7 days.",
                answerNe = "१ चक्की छुटेमा सम्झनासाथ खानुहोस्। २ वा बढी छुटेमा पछिल्लो चक्की तुरुन्त खाई आगामी ७ दिन कण्डम प्रयोग गर्नुहोस्।",
                source = "WHO & Mayo Clinic"
            ),
            FAQItem(
                id = "sangini",
                questionEn = "What are normal side effects of the 3-Month Injection (Sangini)?",
                questionNe = "३ महिने सङ्गिनी सुईका सामान्य असरहरू के हुन्?",
                answerEn = "Irregular spotting at first and stopped periods after 6-12 months are common and medically safe. Renew every 12 weeks (90 days). If >2 weeks late, use condoms and rule out pregnancy first.",
                answerNe = "सुरुमा हल्का रगत देखिने र पछि महिनावारी रोकिनु सामान्य र सुरक्षित हो। हरेक ९० दिनमा सुई लगाउनुहोस्।",
                source = "Nepal MoHP & WHO"
            ),
            FAQItem(
                id = "emergency_ec",
                questionEn = "How quickly does Emergency Contraception work after unprotected sex?",
                questionNe = "असुरक्षित सम्पर्कपछि आकस्मिक चक्की कति समयमा खाने?",
                answerEn = "Levonorgestrel 1.5 mg (i-Pill/E-con) works best within 24 hours and up to 72 hours. A Copper IUD inserted by a clinician works up to 120 hours (5 days). It does not cause abortion.",
                answerNe = "आकस्मिक चक्की २४-७२ घण्टाभित्र र कपर-टी १२० घण्टा (५ दिन) भित्र प्रयोग गर्न सकिन्छ।",
                source = "WHO & ACOG"
            ),
            FAQItem(
                id = "early_pregnancy",
                questionEn = "What are the first steps if I think I might be pregnant?",
                questionNe = "गर्भ रहेको शंका लागेमा सुरुमा के गर्ने?",
                answerEn = "Take a morning urine test after a missed period, start 400 mcg folic acid immediately, avoid alcohol/tobacco/unprescribed pills, and book your first ANC checkup by 8-12 weeks.",
                answerNe = "बिहानको पिसाबबाट परीक्षण गर्नुहोस्, तुरुन्त फोलिक एसिड सुरु गर्नुहोस् र स्वास्थ्य संस्थामा गर्भ जाँच (ANC) गराउनुहोस्।",
                source = "Nepal MoHP & ACOG"
            )
        )
    }
}
