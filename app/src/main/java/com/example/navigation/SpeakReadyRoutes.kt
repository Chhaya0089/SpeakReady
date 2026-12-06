package com.example.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface SpeakReadyRoute {
    @Serializable data object Onboarding : SpeakReadyRoute
    @Serializable data object Home : SpeakReadyRoute
    @Serializable data object Learn : SpeakReadyRoute
    @Serializable data object Speak : SpeakReadyRoute
    @Serializable data object Progress : SpeakReadyRoute
    @Serializable data object Profile : SpeakReadyRoute

    @Serializable data class LessonDetail(val lessonId: String) : SpeakReadyRoute
    @Serializable data object Vocabulary : SpeakReadyRoute
    @Serializable data object Grammar : SpeakReadyRoute
    @Serializable data object Interview : SpeakReadyRoute
    @Serializable data object Roleplay : SpeakReadyRoute
    @Serializable data object Challenge30Day : SpeakReadyRoute
    @Serializable data object AiCompanion : SpeakReadyRoute
    @Serializable data class BossChallenge(val bossId: String = "") : SpeakReadyRoute
    @Serializable data object AvatarStudio : SpeakReadyRoute
    @Serializable data object Settings : SpeakReadyRoute
    @Serializable data class InfoPage(val section: String) : SpeakReadyRoute

    @Serializable data object Reading : SpeakReadyRoute
    @Serializable data object Writing : SpeakReadyRoute
    @Serializable data object Listening : SpeakReadyRoute
    @Serializable data object LanguagePacks : SpeakReadyRoute
    @Serializable data object LiveTranslator : SpeakReadyRoute
    @Serializable data object ArcadeGame : SpeakReadyRoute
}
