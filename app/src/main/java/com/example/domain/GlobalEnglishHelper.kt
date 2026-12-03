package com.example.domain

/**
 * Curated Global English comparisons highlighting US, UK, and Indian English
 * spelling and pronunciation variations without framing any accent as "wrong".
 */
data class EnglishVariantNote(
    val keyword: String,
    val usForm: String,
    val ukForm: String,
    val usPronunciation: String,
    val ukPronunciation: String,
    val tip: String
)

object GlobalEnglishHelper {
    private val catalog = listOf(
        EnglishVariantNote(
            keyword = "schedule",
            usForm = "schedule",
            ukForm = "schedule / timetable",
            usPronunciation = "/ˈskɛdʒuːl/",
            ukPronunciation = "/ˈʃɛdjuːl/",
            tip = "US starts with 'sk-', UK often starts with 'sh-'. Both are understood globally."
        ),
        EnglishVariantNote(
            keyword = "color",
            usForm = "color",
            ukForm = "colour",
            usPronunciation = "/ˈkʌlər/",
            ukPronunciation = "/ˈkʌlə/",
            tip = "US drops the 'u' (-or), while UK & Indian English keep '-our' (colour, favour)."
        ),
        EnglishVariantNote(
            keyword = "organize",
            usForm = "organize / prioritize",
            ukForm = "organise / prioritise",
            usPronunciation = "/ˈɔːrɡənaɪz/",
            ukPronunciation = "/ˈɔːɡənaɪz/",
            tip = "US uses '-ize' consistently; UK accepts both '-ise' and '-ize' (stick to one per document)."
        ),
        EnglishVariantNote(
            keyword = "center",
            usForm = "center / theater",
            ukForm = "centre / theatre",
            usPronunciation = "/ˈsɛntər/",
            ukPronunciation = "/ˈsɛntə/",
            tip = "US ends in '-er' and pronounces the final 'r' clearly; UK uses '-re'."
        ),
        EnglishVariantNote(
            keyword = "resume",
            usForm = "résumé / resume",
            ukForm = "CV (Curriculum Vitae)",
            usPronunciation = "/ˈrɛzəmeɪ/",
            ukPronunciation = "/ˌsiːˈviː/",
            tip = "In job applications, 'resume' is standard in US/India and 'CV' is common in UK/Europe."
        ),
        EnglishVariantNote(
            keyword = "collaborate",
            usForm = "collaborate",
            ukForm = "collaborate",
            usPronunciation = "/kəˈlæbəreɪt/",
            ukPronunciation = "/kəˈlæbəreɪt/",
            tip = "US stresses the 'r' at syllable ends (rhotic); UK keeps the vowel softer."
        ),
        EnglishVariantNote(
            keyword = "practice",
            usForm = "practice (noun & verb)",
            ukForm = "practice (noun) / practise (verb)",
            usPronunciation = "/ˈpræktɪs/",
            ukPronunciation = "/ˈpræktɪs/",
            tip = "UK & Indian English distinguish noun 'practice' vs verb 'practise'; US uses 'practice' for both."
        ),
        EnglishVariantNote(
            keyword = "program",
            usForm = "program",
            ukForm = "programme (software = program)",
            usPronunciation = "/ˈproʊɡræm/",
            ukPronunciation = "/ˈprəʊɡræm/",
            tip = "Software uses 'program' everywhere; UK uses 'programme' for events & training."
        ),
        EnglishVariantNote(
            keyword = "analyze",
            usForm = "analyze",
            ukForm = "analyse",
            usPronunciation = "/ˈænəlaɪz/",
            ukPronunciation = "/ˈænəlaɪz/",
            tip = "US spells with '-yze'; UK & Indian formal writing prefer '-yse'."
        ),
        EnglishVariantNote(
            keyword = "travel",
            usForm = "traveled / canceled",
            ukForm = "travelled / cancelled",
            usPronunciation = "/ˈtrævəld/",
            ukPronunciation = "/ˈtrævəld/",
            tip = "UK doubles the final 'l' before '-ed' and '-ing'; US keeps a single 'l'."
        )
    )

    fun allNotes(): List<EnglishVariantNote> = catalog

    fun findForText(text: String): EnglishVariantNote? {
        val lower = text.lowercase()
        return catalog.firstOrNull { lower.contains(it.keyword) || lower.contains(it.ukForm.substringBefore(" ").lowercase()) }
    }
}
