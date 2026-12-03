package com.example.localization

import com.example.models.AppLanguage

data class UiStrings(
    val tabHome: String,
    val tabLearn: String,
    val tabSpeak: String,
    val tabProgress: String,
    val tabProfile: String,
    val greetingMorning: String,
    val greetingAfternoon: String,
    val greetingEvening: String,
    val dailyGoalTitle: String,
    val continueLearning: String,
    val dailyWordTitle: String,
    val dailyChallengeTitle: String,
    val interviewOfDayTitle: String,
    val recommendedTitle: String,
    val recentlyCompletedTitle: String,
    val streakLabel: String,
    val offlineReadyBadge: String,
    val translationLabel: String,
    val tapToSpeak: String,
    val typeInstead: String,
    val listenPronunciation: String,
    val nextBestActivityTitle: String,
    val dailyQuestsTitle: String,
    val aiCoachBadge: String
) {
    fun dailyGoalFor(minutes: Int): String = when {
        dailyGoalTitle.contains("{mins}") -> dailyGoalTitle.replace("{mins}", minutes.toString())
        else -> dailyGoalTitle
    }
}

object AppLocalizations {
    fun forLanguage(language: AppLanguage): UiStrings = when (language) {
        AppLanguage.ENGLISH -> UiStrings(
            tabHome = "Home",
            tabLearn = "Journey",
            tabSpeak = "Practice",
            tabProgress = "Progress",
            tabProfile = "Profile",
            greetingMorning = "Good morning",
            greetingAfternoon = "Good afternoon",
            greetingEvening = "Good evening",
            dailyGoalTitle = "Today's {mins}-Min Goal",
            continueLearning = "Continue Journey",
            dailyWordTitle = "Word of the Day",
            dailyChallengeTitle = "Daily Speaking Challenge",
            interviewOfDayTitle = "Interview Question of the Day",
            recommendedTitle = "Recommended for You",
            recentlyCompletedTitle = "Recently Completed",
            streakLabel = "Day Streak",
            offlineReadyBadge = "Offline Ready",
            translationLabel = "Explanation & Meaning",
            tapToSpeak = "Tap Microphone to Speak",
            typeInstead = "Type your answer instead",
            listenPronunciation = "Listen",
            nextBestActivityTitle = "Your Next Best Activity",
            dailyQuestsTitle = "Daily Quests",
            aiCoachBadge = "Optional AI Coach"
        )

        AppLanguage.HINDI -> UiStrings(
            tabHome = "होम",
            tabLearn = "यात्रा",
            tabSpeak = "अभ्यास",
            tabProgress = "प्रगति",
            tabProfile = "प्रोफ़ाइल",
            greetingMorning = "सुप्रभात",
            greetingAfternoon = "नमस्कार",
            greetingEvening = "शुभ संध्या",
            dailyGoalTitle = "आज का {mins} मिनट लक्ष्य",
            continueLearning = "सीखना जारी रखें",
            dailyWordTitle = "आज का शब्द",
            dailyChallengeTitle = "दैनिक बोलने की चुनौती",
            interviewOfDayTitle = "आज का इंटरव्यू प्रश्न",
            recommendedTitle = "आपके लिए अनुशंसित",
            recentlyCompletedTitle = "हाल ही में पूर्ण",
            streakLabel = "दिन की स्ट्रीक",
            offlineReadyBadge = "ऑफलाइन उपलब्ध",
            translationLabel = "हिन्दी अनुवाद और व्याख्या",
            tapToSpeak = "बोलने के लिए माइक दबाएँ",
            typeInstead = "या यहाँ टाइप करें",
            listenPronunciation = "सुनें",
            nextBestActivityTitle = "आपका अगला सर्वश्रेष्ठ अभ्यास",
            dailyQuestsTitle = "दैनिक लक्ष्य (Quests)",
            aiCoachBadge = "वैकल्पिक AI कोच"
        )

        AppLanguage.GUJARATI -> UiStrings(
            tabHome = "હોમ",
            tabLearn = "પ્રવાસ",
            tabSpeak = "અભ્યાસ",
            tabProgress = "પ્રગતિ",
            tabProfile = "પ્રોફાઇલ",
            greetingMorning = "શુભ સવાર",
            greetingAfternoon = "નમસ્તે",
            greetingEvening = "શુભ સાંજ",
            dailyGoalTitle = "આજનો {mins} મિનિટ લક્ષ્ય",
            continueLearning = "શીખવાનું ચાલુ રાખો",
            dailyWordTitle = "આજનો શબ્દ",
            dailyChallengeTitle = "દૈનિક બોલવાનો પડકાર",
            interviewOfDayTitle = "આજનો ઈન્ટરવ્યુ પ્રશ્ન",
            recommendedTitle = "તમારા માટે ભલામણ",
            recentlyCompletedTitle = "તાજેતરમાં પૂર્ણ",
            streakLabel = "દિવસની સ્ટ્રીક",
            offlineReadyBadge = "ઓફલાઇન ઉપલબ્ધ",
            translationLabel = "ગુજરાતી અર્થ અને સમજૂતી",
            tapToSpeak = "બોલવા માટે માઇક દબાવો",
            typeInstead = "અથવા અહીં ટાઇપ કરો",
            listenPronunciation = "સાંભળો",
            nextBestActivityTitle = "તમારી આગામી શ્રેષ્ઠ પ્રવૃત્તિ",
            dailyQuestsTitle = "દૈનિક ક્વેસ્ટ્સ",
            aiCoachBadge = "વૈકલ્પિક AI કોચ"
        )
    }
}
