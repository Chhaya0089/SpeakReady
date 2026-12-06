package com.example.models

import kotlinx.serialization.Serializable

enum class SupportStatus(val label: String) {
    VERIFIED("Verified"),
    PARTIAL("Partial"),
    DEVICE_DEPENDENT("Device Dependent"),
    REQUIRES_MODEL_DOWNLOAD("Model Download Needed"),
    REQUIRES_NETWORK("Network Required"),
    UNSUPPORTED("Not Supported")
}

enum class WritingDirection {
    LTR,
    RTL
}

enum class CurriculumCoverageLevel(val badge: String, val honestSummary: String) {
    FULL_A0_C2(
        badge = "Full Course (Pre-A1–C2)",
        honestSummary = "65 micro-lessons, 312 spaced-review words, 52 interview Qs, 9 grammar modules, 30-day plan, 5 checkpoints + 4 studios"
    ),
    STARTER_PACK(
        badge = "Starter Studio Pack",
        honestSummary = "Starter Reading, Writing, Listening, Speaking prompts & AI tutor context; optional ML Kit offline translation/ink packs"
    )
}

data class LanguageDescriptor(
    val id: String,
    val displayName: String,
    val nativeName: String,
    val bcp47Tag: String,
    val baseLanguageCode: String,
    val regionCode: String,
    val scriptCode: String,
    val writingDirection: WritingDirection = WritingDirection.LTR,
    val speechRecognitionSupported: Boolean = true,
    val onDeviceSpeechSupported: Boolean = false,
    val textToSpeechSupported: Boolean = true,
    val offlineTranslationSupported: Boolean = false,
    val handwritingRecognitionSupported: Boolean = false,
    val aiTutoringSupported: Boolean = true,
    val pronunciationAssessmentSupported: Boolean = false,
    val supportedLearningLevels: List<CefrLevel> = listOf(CefrLevel.PRE_A1, CefrLevel.A1, CefrLevel.A2, CefrLevel.B1),
    val downloadableLanguagePack: Boolean = true,
    val mlKitTranslateCode: String? = null,
    val mlKitInkLanguageTag: String? = null,
    val samplePhrase: String,
    val romanizationHint: String = "",
    val ttsStatus: SupportStatus = SupportStatus.DEVICE_DEPENDENT,
    val sttStatus: SupportStatus = SupportStatus.DEVICE_DEPENDENT,
    val translationStatus: SupportStatus = SupportStatus.REQUIRES_MODEL_DOWNLOAD,
    val handwritingStatus: SupportStatus = SupportStatus.REQUIRES_MODEL_DOWNLOAD,
    val pronunciationStatus: SupportStatus = SupportStatus.UNSUPPORTED,
    val curriculumCoverage: CurriculumCoverageLevel = CurriculumCoverageLevel.STARTER_PACK,
    val curriculumCoverageNote: String = curriculumCoverage.honestSummary,
    val speechCapabilityNote: String = "Device TTS & SpeechRecognizer depend on installed system voices; phoneme scoring is not assessed."
)

object LanguageCatalog {
    val languages: List<LanguageDescriptor> = listOf(
        LanguageDescriptor(
            id = "en-IN",
            displayName = "English (India)",
            nativeName = "English (IN)",
            bcp47Tag = "en-IN",
            baseLanguageCode = "en",
            regionCode = "IN",
            scriptCode = "Latn",
            writingDirection = WritingDirection.LTR,
            speechRecognitionSupported = true,
            onDeviceSpeechSupported = true,
            textToSpeechSupported = true,
            offlineTranslationSupported = true,
            handwritingRecognitionSupported = true,
            aiTutoringSupported = true,
            pronunciationAssessmentSupported = false,
            supportedLearningLevels = CefrLevel.entries.toList(),
            downloadableLanguagePack = true,
            mlKitTranslateCode = "en",
            mlKitInkLanguageTag = "en",
            samplePhrase = "Good morning, I am excited to share my update today.",
            ttsStatus = SupportStatus.DEVICE_DEPENDENT,
            sttStatus = SupportStatus.DEVICE_DEPENDENT,
            translationStatus = SupportStatus.VERIFIED,
            handwritingStatus = SupportStatus.REQUIRES_MODEL_DOWNLOAD,
            pronunciationStatus = SupportStatus.UNSUPPORTED,
            curriculumCoverage = CurriculumCoverageLevel.FULL_A0_C2,
            curriculumCoverageNote = CurriculumCoverageLevel.FULL_A0_C2.honestSummary
        ),
        LanguageDescriptor(
            id = "en-US",
            displayName = "English (US)",
            nativeName = "English (US)",
            bcp47Tag = "en-US",
            baseLanguageCode = "en",
            regionCode = "US",
            scriptCode = "Latn",
            writingDirection = WritingDirection.LTR,
            speechRecognitionSupported = true,
            onDeviceSpeechSupported = true,
            textToSpeechSupported = true,
            offlineTranslationSupported = true,
            handwritingRecognitionSupported = true,
            aiTutoringSupported = true,
            pronunciationAssessmentSupported = false,
            supportedLearningLevels = CefrLevel.entries.toList(),
            downloadableLanguagePack = true,
            mlKitTranslateCode = "en",
            mlKitInkLanguageTag = "en",
            samplePhrase = "Could you share the schedule for tomorrow morning?",
            ttsStatus = SupportStatus.DEVICE_DEPENDENT,
            sttStatus = SupportStatus.DEVICE_DEPENDENT,
            translationStatus = SupportStatus.VERIFIED,
            handwritingStatus = SupportStatus.REQUIRES_MODEL_DOWNLOAD,
            pronunciationStatus = SupportStatus.UNSUPPORTED,
            curriculumCoverage = CurriculumCoverageLevel.FULL_A0_C2,
            curriculumCoverageNote = CurriculumCoverageLevel.FULL_A0_C2.honestSummary
        ),
        LanguageDescriptor(
            id = "en-GB",
            displayName = "English (UK)",
            nativeName = "English (UK)",
            bcp47Tag = "en-GB",
            baseLanguageCode = "en",
            regionCode = "GB",
            scriptCode = "Latn",
            writingDirection = WritingDirection.LTR,
            speechRecognitionSupported = true,
            onDeviceSpeechSupported = true,
            textToSpeechSupported = true,
            offlineTranslationSupported = true,
            handwritingRecognitionSupported = true,
            aiTutoringSupported = true,
            pronunciationAssessmentSupported = false,
            supportedLearningLevels = CefrLevel.entries.toList(),
            downloadableLanguagePack = true,
            mlKitTranslateCode = "en",
            mlKitInkLanguageTag = "en",
            samplePhrase = "Shall we organise the meeting agenda before lunch?",
            ttsStatus = SupportStatus.DEVICE_DEPENDENT,
            sttStatus = SupportStatus.DEVICE_DEPENDENT,
            translationStatus = SupportStatus.VERIFIED,
            handwritingStatus = SupportStatus.REQUIRES_MODEL_DOWNLOAD,
            pronunciationStatus = SupportStatus.UNSUPPORTED,
            curriculumCoverage = CurriculumCoverageLevel.FULL_A0_C2,
            curriculumCoverageNote = CurriculumCoverageLevel.FULL_A0_C2.honestSummary
        ),
        LanguageDescriptor(
            id = "es-ES",
            displayName = "Spanish",
            nativeName = "Español",
            bcp47Tag = "es-ES",
            baseLanguageCode = "es",
            regionCode = "ES",
            scriptCode = "Latn",
            writingDirection = WritingDirection.LTR,
            speechRecognitionSupported = true,
            onDeviceSpeechSupported = true,
            textToSpeechSupported = true,
            offlineTranslationSupported = true,
            handwritingRecognitionSupported = true,
            aiTutoringSupported = true,
            pronunciationAssessmentSupported = false,
            supportedLearningLevels = listOf(CefrLevel.PRE_A1, CefrLevel.A1, CefrLevel.A2, CefrLevel.B1),
            downloadableLanguagePack = true,
            mlKitTranslateCode = "es",
            mlKitInkLanguageTag = "es",
            samplePhrase = "Buenos días, me llamo Sofía y estoy aprendiendo español.",
            ttsStatus = SupportStatus.DEVICE_DEPENDENT,
            sttStatus = SupportStatus.DEVICE_DEPENDENT,
            translationStatus = SupportStatus.REQUIRES_MODEL_DOWNLOAD,
            handwritingStatus = SupportStatus.REQUIRES_MODEL_DOWNLOAD,
            pronunciationStatus = SupportStatus.UNSUPPORTED
        ),
        LanguageDescriptor(
            id = "ja-JP",
            displayName = "Japanese",
            nativeName = "日本語",
            bcp47Tag = "ja-JP",
            baseLanguageCode = "ja",
            regionCode = "JP",
            scriptCode = "Jpan",
            writingDirection = WritingDirection.LTR,
            speechRecognitionSupported = true,
            onDeviceSpeechSupported = true,
            textToSpeechSupported = true,
            offlineTranslationSupported = true,
            handwritingRecognitionSupported = true,
            aiTutoringSupported = true,
            pronunciationAssessmentSupported = false,
            supportedLearningLevels = listOf(CefrLevel.PRE_A1, CefrLevel.A1, CefrLevel.A2),
            downloadableLanguagePack = true,
            mlKitTranslateCode = "ja",
            mlKitInkLanguageTag = "ja",
            samplePhrase = "おはようございます。日本語を練習しています。",
            romanizationHint = "Ohayō gozaimasu. Nihongo o renshū shite imasu.",
            ttsStatus = SupportStatus.DEVICE_DEPENDENT,
            sttStatus = SupportStatus.DEVICE_DEPENDENT,
            translationStatus = SupportStatus.REQUIRES_MODEL_DOWNLOAD,
            handwritingStatus = SupportStatus.REQUIRES_MODEL_DOWNLOAD,
            pronunciationStatus = SupportStatus.UNSUPPORTED
        ),
        LanguageDescriptor(
            id = "fr-FR",
            displayName = "French",
            nativeName = "Français",
            bcp47Tag = "fr-FR",
            baseLanguageCode = "fr",
            regionCode = "FR",
            scriptCode = "Latn",
            writingDirection = WritingDirection.LTR,
            speechRecognitionSupported = true,
            onDeviceSpeechSupported = true,
            textToSpeechSupported = true,
            offlineTranslationSupported = true,
            handwritingRecognitionSupported = true,
            aiTutoringSupported = true,
            pronunciationAssessmentSupported = false,
            supportedLearningLevels = listOf(CefrLevel.PRE_A1, CefrLevel.A1, CefrLevel.A2, CefrLevel.B1),
            downloadableLanguagePack = true,
            mlKitTranslateCode = "fr",
            mlKitInkLanguageTag = "fr",
            samplePhrase = "Bonjour, je voudrais pratiquer une conversation simple.",
            ttsStatus = SupportStatus.DEVICE_DEPENDENT,
            sttStatus = SupportStatus.DEVICE_DEPENDENT,
            translationStatus = SupportStatus.REQUIRES_MODEL_DOWNLOAD,
            handwritingStatus = SupportStatus.REQUIRES_MODEL_DOWNLOAD,
            pronunciationStatus = SupportStatus.UNSUPPORTED
        ),
        LanguageDescriptor(
            id = "de-DE",
            displayName = "German",
            nativeName = "Deutsch",
            bcp47Tag = "de-DE",
            baseLanguageCode = "de",
            regionCode = "DE",
            scriptCode = "Latn",
            writingDirection = WritingDirection.LTR,
            speechRecognitionSupported = true,
            onDeviceSpeechSupported = true,
            textToSpeechSupported = true,
            offlineTranslationSupported = true,
            handwritingRecognitionSupported = true,
            aiTutoringSupported = true,
            pronunciationAssessmentSupported = false,
            supportedLearningLevels = listOf(CefrLevel.PRE_A1, CefrLevel.A1, CefrLevel.A2, CefrLevel.B1),
            downloadableLanguagePack = true,
            mlKitTranslateCode = "de",
            mlKitInkLanguageTag = "de",
            samplePhrase = "Guten Tag, ich lerne jeden Tag zehn Minuten Deutsch.",
            ttsStatus = SupportStatus.DEVICE_DEPENDENT,
            sttStatus = SupportStatus.DEVICE_DEPENDENT,
            translationStatus = SupportStatus.REQUIRES_MODEL_DOWNLOAD,
            handwritingStatus = SupportStatus.REQUIRES_MODEL_DOWNLOAD,
            pronunciationStatus = SupportStatus.UNSUPPORTED
        ),
        LanguageDescriptor(
            id = "hi-IN",
            displayName = "Hindi",
            nativeName = "हिन्दी",
            bcp47Tag = "hi-IN",
            baseLanguageCode = "hi",
            regionCode = "IN",
            scriptCode = "Deva",
            writingDirection = WritingDirection.LTR,
            speechRecognitionSupported = true,
            onDeviceSpeechSupported = true,
            textToSpeechSupported = true,
            offlineTranslationSupported = true,
            handwritingRecognitionSupported = true,
            aiTutoringSupported = true,
            pronunciationAssessmentSupported = false,
            supportedLearningLevels = listOf(CefrLevel.PRE_A1, CefrLevel.A1, CefrLevel.A2, CefrLevel.B1),
            downloadableLanguagePack = true,
            mlKitTranslateCode = "hi",
            mlKitInkLanguageTag = "hi",
            samplePhrase = "नमस्ते, आज मैं रोज़मर्रा के संवाद का अभ्यास कर रहा हूँ।",
            romanizationHint = "Namaste, aaj main rozmarra ke samvaad ka abhyaas kar raha hoon.",
            ttsStatus = SupportStatus.DEVICE_DEPENDENT,
            sttStatus = SupportStatus.DEVICE_DEPENDENT,
            translationStatus = SupportStatus.REQUIRES_MODEL_DOWNLOAD,
            handwritingStatus = SupportStatus.REQUIRES_MODEL_DOWNLOAD,
            pronunciationStatus = SupportStatus.UNSUPPORTED
        ),
        LanguageDescriptor(
            id = "gu-IN",
            displayName = "Gujarati",
            nativeName = "ગુજરાતી",
            bcp47Tag = "gu-IN",
            baseLanguageCode = "gu",
            regionCode = "IN",
            scriptCode = "Gujr",
            writingDirection = WritingDirection.LTR,
            speechRecognitionSupported = true,
            onDeviceSpeechSupported = false,
            textToSpeechSupported = true,
            offlineTranslationSupported = true,
            handwritingRecognitionSupported = true,
            aiTutoringSupported = true,
            pronunciationAssessmentSupported = false,
            supportedLearningLevels = listOf(CefrLevel.PRE_A1, CefrLevel.A1, CefrLevel.A2),
            downloadableLanguagePack = true,
            mlKitTranslateCode = "gu",
            mlKitInkLanguageTag = "gu",
            samplePhrase = "નમસ્તે, આજે આપણે સરળ વાતચીતનો અભ્યાસ કરીએ.",
            romanizationHint = "Namaste, aaje aapne saral vaatchitno abhyaas kariye.",
            ttsStatus = SupportStatus.DEVICE_DEPENDENT,
            sttStatus = SupportStatus.DEVICE_DEPENDENT,
            translationStatus = SupportStatus.REQUIRES_MODEL_DOWNLOAD,
            handwritingStatus = SupportStatus.REQUIRES_MODEL_DOWNLOAD,
            pronunciationStatus = SupportStatus.UNSUPPORTED
        ),
        LanguageDescriptor(
            id = "ar-SA",
            displayName = "Arabic",
            nativeName = "العربية",
            bcp47Tag = "ar-SA",
            baseLanguageCode = "ar",
            regionCode = "SA",
            scriptCode = "Arab",
            writingDirection = WritingDirection.RTL,
            speechRecognitionSupported = true,
            onDeviceSpeechSupported = false,
            textToSpeechSupported = true,
            offlineTranslationSupported = true,
            handwritingRecognitionSupported = true,
            aiTutoringSupported = true,
            pronunciationAssessmentSupported = false,
            supportedLearningLevels = listOf(CefrLevel.PRE_A1, CefrLevel.A1, CefrLevel.A2),
            downloadableLanguagePack = true,
            mlKitTranslateCode = "ar",
            mlKitInkLanguageTag = "ar",
            samplePhrase = "مرحباً، أنا أتعلّم اللغة العربية كل يوم.",
            romanizationHint = "Marhaban, ana ata'allam al-lughah al-'arabiyyah kulla yawm.",
            ttsStatus = SupportStatus.DEVICE_DEPENDENT,
            sttStatus = SupportStatus.DEVICE_DEPENDENT,
            translationStatus = SupportStatus.REQUIRES_MODEL_DOWNLOAD,
            handwritingStatus = SupportStatus.REQUIRES_MODEL_DOWNLOAD,
            pronunciationStatus = SupportStatus.UNSUPPORTED
        )
    )

    fun byId(id: String): LanguageDescriptor =
        languages.firstOrNull { it.id.equals(id, ignoreCase = true) }
            ?: languages.firstOrNull { it.bcp47Tag.equals(id, ignoreCase = true) }
            ?: languages.first()

    fun byBaseCode(code: String): LanguageDescriptor =
        languages.firstOrNull { it.baseLanguageCode.equals(code, ignoreCase = true) } ?: languages.first()

    fun isEnglish(idOrTag: String): Boolean =
        idOrTag.lowercase().startsWith("en")

    fun forEnglishVariant(variant: EnglishVariant): LanguageDescriptor = byId(variant.bcp47Tag)
}

data class TtsEngineOption(
    val packageName: String,
    val label: String,
    val isDefault: Boolean
)

data class TtsVoiceOption(
    val name: String,
    val localeTag: String,
    val displayLabel: String,
    val quality: Int,
    val requiresNetwork: Boolean,
    val isMissingData: Boolean
)

data class TtsProviderState(
    val initialized: Boolean = false,
    val activeLocaleTag: String = "en-IN",
    val activeEnginePackage: String = "",
    val activeVoiceName: String = "",
    val availableEngines: List<TtsEngineOption> = emptyList(),
    val matchingVoices: List<TtsVoiceOption> = emptyList(),
    val localeStatus: SupportStatus = SupportStatus.DEVICE_DEPENDENT,
    val statusMessage: String = "Checking device Text-to-Speech voices...",
    val voiceMissingForTarget: Boolean = false
)

data class SpeechProviderStatus(
    val recognitionAvailable: Boolean = false,
    val onDeviceRecognitionAvailable: Boolean = false,
    val activeBcp47Tag: String = "en-IN",
    val supportedOnDeviceLocales: List<String> = emptyList(),
    val capabilityMessage: String = "Checking device speech service..."
)

data class PronunciationAssessmentCapability(
    val targetBcp47Tag: String,
    val transcriptComparisonSupported: Boolean = true,
    val phoneticPronunciationSupported: Boolean = false,
    val status: SupportStatus = SupportStatus.UNSUPPORTED,
    val disclosure: String =
        "Pronunciation scoring: Not assessed by device SpeechRecognizer. Ordered word coverage compares recognised transcript text only."
)

enum class TeacherMode(
    val id: String,
    val label: String,
    val hint: String
) {
    CONVERSATION_PARTNER("conversation", "Conversation Partner", "Natural turn-by-turn conversation with gentle recasting."),
    GRAMMAR_TEACHER("grammar", "Grammar Teacher", "Explains sentence rules, verb endings, and word order clearly."),
    PRONUNCIATION_COACH("pronunciation", "Speaking & Stress Tips", "Gives articulatory guidance in text (no fake audio scoring)."),
    WRITING_REVIEWER("writing", "Writing Reviewer", "Reviews written drafts, spelling, tone, and clarity."),
    READING_COMPREHENSION("reading", "Reading Tutor", "Breaks down reading passages and checks comprehension."),
    VOCABULARY_BUILDER("vocabulary", "Vocabulary Builder", "Teaches collocations, nuances, and everyday usage."),
    ROLEPLAY("roleplay", "Roleplay Mentor", "Plays realistic customer, travel, or workplace roles."),
    PLACEMENT_CHECK("placement", "Level Check Tutor", "Asks graduated questions to suggest your comfort band."),
    MISTAKE_EXPLAINER("mistake", "Mistake Explainer", "Highlights why a phrasing feels awkward and how natives say it."),
    TRANSLATION_HELPER("translation", "Translation Helper", "Explains literal vs natural meaning in your native language.")
}

@Serializable
data class ReadingGlossaryEntry(
    val word: String,
    val readingHint: String = "",
    val meaning: String
)

@Serializable
data class ReadingQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class ReadingPassage(
    val id: String,
    val targetLanguageId: String,
    val title: String,
    val cefrLevel: CefrLevel,
    val bodyOriginal: String,
    val romanization: String = "",
    val nativeTranslationHint: String,
    val glossary: List<ReadingGlossaryEntry>,
    val questions: List<ReadingQuestion>
)

enum class WritingExerciseType(val label: String) {
    CHARACTER_TRACE("Character Trace & Ink"),
    WORD_COPY("Word Copy"),
    SENTENCE_BUILDER("Sentence Builder"),
    PARAGRAPH_PROMPT("Guided Paragraph")
}

data class WritingExercise(
    val id: String,
    val targetLanguageId: String,
    val type: WritingExerciseType,
    val cefrLevel: CefrLevel,
    val title: String,
    val promptInstruction: String,
    val modelText: String,
    val romanization: String = "",
    val meaningHint: String,
    val inkLanguageTag: String
)

enum class ListeningExerciseType(val label: String) {
    LISTEN_AND_SELECT("Listen & Choose"),
    FILL_MISSING_WORD("Missing Word"),
    ARRANGE_WORDS("Word Order"),
    DICTATION("Listen & Type"),
    LISTEN_AND_REPEAT("Listen & Repeat")
}

data class ListeningExercise(
    val id: String,
    val targetLanguageId: String,
    val type: ListeningExerciseType,
    val cefrLevel: CefrLevel,
    val title: String,
    val audioPromptText: String,
    val meaningHint: String,
    val questionPrompt: String,
    val options: List<String> = emptyList(),
    val correctAnswer: String,
    val scrambledTokens: List<String> = emptyList()
)

data class ModelDownloadState(
    val modelKey: String,
    val displayName: String,
    val modelType: String, // "TRANSLATION" | "DIGITAL_INK"
    val bcp47Tag: String,
    val isDownloaded: Boolean = false,
    val isDownloading: Boolean = false,
    val sizeMbHint: Int = 30,
    val errorMessage: String? = null
)

data class HandwritingCandidate(
    val text: String,
    val score: Float? = null
)
