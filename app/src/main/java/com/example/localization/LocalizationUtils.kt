package com.example.localization

import com.example.models.AppLanguage
import java.text.DateFormat
import java.text.NumberFormat
import java.util.Date
import java.util.Locale

data class PlannedLanguageSupport(
    val bcp47: String,
    val englishName: String,
    val nativeName: String,
    val isRtl: Boolean,
    val uiStringsStatus: String,
    val curriculumStatus: String
)

object LocalizationUtils {

    fun localeFor(language: AppLanguage): Locale = Locale.forLanguageTag(language.bcp47Tag)

    fun formatNumber(value: Int, language: AppLanguage): String =
        NumberFormat.getIntegerInstance(localeFor(language)).format(value)

    fun formatPercent(percent: Int, language: AppLanguage): String =
        NumberFormat.getPercentInstance(localeFor(language)).format(percent.coerceIn(0, 100) / 100.0)

    fun formatShortDate(millis: Long, language: AppLanguage): String =
        DateFormat.getDateInstance(DateFormat.MEDIUM, localeFor(language)).format(Date(millis))

    fun globalRoadmap(): List<PlannedLanguageSupport> = listOf(
        PlannedLanguageSupport("en", "English", "English", false, "Complete", "Complete"),
        PlannedLanguageSupport("hi", "Hindi", "हिन्दी", false, "Complete (XML + UI)", "Bilingual lessons/vocab"),
        PlannedLanguageSupport("gu", "Gujarati", "ગુજરાતી", false, "Complete (XML + UI)", "Bilingual lessons/vocab"),
        PlannedLanguageSupport("ar", "Arabic", "العربية", true, "RTL XML Scaffold Only (Not Selectable)", "Pending human translation"),
        PlannedLanguageSupport("es", "Spanish", "Español", false, "BCP 47 Scaffold", "Pending human translation"),
        PlannedLanguageSupport("fr", "French", "Français", false, "BCP 47 Scaffold", "Pending human translation"),
        PlannedLanguageSupport("de", "German", "Deutsch", false, "BCP 47 Scaffold", "Pending human translation"),
        PlannedLanguageSupport("pt", "Portuguese", "Português", false, "BCP 47 Scaffold", "Pending human translation"),
        PlannedLanguageSupport("ja", "Japanese", "日本語", false, "BCP 47 Scaffold", "Pending human translation"),
        PlannedLanguageSupport("ko", "Korean", "한국어", false, "BCP 47 Scaffold", "Pending human translation")
    )
}
