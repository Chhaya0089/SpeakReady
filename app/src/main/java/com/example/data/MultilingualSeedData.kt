package com.example.data

import com.example.models.CefrLevel
import com.example.models.LanguageCatalog
import com.example.models.ListeningExercise
import com.example.models.ListeningExerciseType
import com.example.models.ReadingGlossaryEntry
import com.example.models.ReadingPassage
import com.example.models.ReadingQuestion
import com.example.models.WritingExercise
import com.example.models.WritingExerciseType

data class MultilingualSpeakingPrompt(
    val id: String,
    val title: String,
    val promptText: String,
    val romanization: String = "",
    val meaningHint: String,
    val cefrLevel: CefrLevel
)

object MultilingualSeedData {

    private fun familyKey(targetLanguageId: String): String {
        val desc = LanguageCatalog.byId(targetLanguageId)
        return when (desc.baseLanguageCode.lowercase()) {
            "en" -> "en"
            "es" -> "es-ES"
            "ja" -> "ja-JP"
            "fr" -> "fr-FR"
            "de" -> "de-DE"
            "hi" -> "hi-IN"
            "gu" -> "gu-IN"
            "ar" -> "ar-SA"
            else -> "en"
        }
    }

    fun readingPassages(targetLanguageId: String): List<ReadingPassage> =
        allReadingPassages.filter { it.targetLanguageId == familyKey(targetLanguageId) }

    fun writingExercises(targetLanguageId: String): List<WritingExercise> =
        allWritingExercises.filter { it.targetLanguageId == familyKey(targetLanguageId) }

    fun listeningExercises(targetLanguageId: String): List<ListeningExercise> =
        allListeningExercises.filter { it.targetLanguageId == familyKey(targetLanguageId) }

    fun speakingPrompts(targetLanguageId: String): List<MultilingualSpeakingPrompt> =
        speakingPromptsMap[familyKey(targetLanguageId)].orEmpty()

    private val allReadingPassages: List<ReadingPassage> = listOf(
        // ENGLISH
        ReadingPassage(
            id = "read_en_1",
            targetLanguageId = "en",
            title = "Morning Team Stand-up",
            cefrLevel = CefrLevel.A1,
            bodyOriginal = "Good morning everyone. Yesterday I finished the customer checklist and shared the summary with Priya. Today I will confirm two pending delivery slots before noon.",
            nativeTranslationHint = "A polite workplace update covering yesterday's completed work and today's priority.",
            glossary = listOf(
                ReadingGlossaryEntry("summary", "", "a short overview of main points"),
                ReadingGlossaryEntry("confirm", "", "to verify and make sure"),
                ReadingGlossaryEntry("pending", "", "waiting to be finished")
            ),
            questions = listOf(
                ReadingQuestion(
                    id = "read_en_1_q1",
                    prompt = "What will the speaker do before noon?",
                    options = listOf("Confirm two pending delivery slots", "Start a new checklist", "Take a day off"),
                    correctIndex = 0,
                    explanation = "The passage states: 'Today I will confirm two pending delivery slots before noon.'"
                ),
                ReadingQuestion(
                    id = "read_en_1_q2",
                    prompt = "Who received the summary yesterday?",
                    options = listOf("The delivery driver", "Priya", "The manager in London"),
                    correctIndex = 1,
                    explanation = "The speaker shared the summary with Priya."
                )
            )
        ),
        ReadingPassage(
            id = "read_en_2",
            targetLanguageId = "en",
            title = "Handling a Polite Disagreement",
            cefrLevel = CefrLevel.B1,
            bodyOriginal = "I appreciate the speed of this proposal; however, running a two-day trial first could reduce errors for new staff.",
            nativeTranslationHint = "Shows how to respect a colleague's idea while suggesting a safer pilot step.",
            glossary = listOf(
                ReadingGlossaryEntry("appreciate", "", "to value or recognise something good"),
                ReadingGlossaryEntry("however", "", "on the other hand; polite contrast"),
                ReadingGlossaryEntry("trial", "", "a short test before full launch")
            ),
            questions = listOf(
                ReadingQuestion(
                    id = "read_en_2_q1",
                    prompt = "Why does the speaker suggest a two-day trial?",
                    options = listOf("To cancel the project", "To reduce errors for new staff", "To delay payment"),
                    correctIndex = 1,
                    explanation = "The sentence explicitly mentions reducing errors for new staff."
                )
            )
        ),

        // SPANISH
        ReadingPassage(
            id = "read_es_1",
            targetLanguageId = "es-ES",
            title = "En la cafetería por la mañana",
            cefrLevel = CefrLevel.PRE_A1,
            bodyOriginal = "¡Buenos días! Quiero un café con leche y una tostada, por favor. ¿Cuánto cuesta todo?",
            nativeTranslationHint = "Good morning! I would like a coffee with milk and toast, please. How much does it all cost?",
            glossary = listOf(
                ReadingGlossaryEntry("Quiero", "kye-ro", "I want / I would like"),
                ReadingGlossaryEntry("café con leche", "ka-fe kon le-che", "coffee with milk"),
                ReadingGlossaryEntry("¿Cuánto cuesta?", "kwan-to kwes-ta", "How much does it cost?")
            ),
            questions = listOf(
                ReadingQuestion(
                    id = "read_es_1_q1",
                    prompt = "What does the customer order besides coffee?",
                    options = listOf("Toast (una tostada)", "Orange juice", "Soup"),
                    correctIndex = 0,
                    explanation = "The customer asks for 'una tostada' (toast)."
                )
            )
        ),
        ReadingPassage(
            id = "read_es_2",
            targetLanguageId = "es-ES",
            title = "Presentación breve en clase",
            cefrLevel = CefrLevel.A1,
            bodyOriginal = "Hola, me llamo Mateo. Vivo en Madrid y trabajo en una biblioteca. Practico español veinte minutos cada tarde.",
            nativeTranslationHint = "Hello, my name is Mateo. I live in Madrid and work in a library. I practice Spanish twenty minutes every afternoon.",
            glossary = listOf(
                ReadingGlossaryEntry("me llamo", "me ya-mo", "my name is"),
                ReadingGlossaryEntry("biblioteca", "bi-blio-te-ka", "library"),
                ReadingGlossaryEntry("cada tarde", "ka-da tar-de", "every afternoon")
            ),
            questions = listOf(
                ReadingQuestion(
                    id = "read_es_2_q1",
                    prompt = "Where does Mateo work?",
                    options = listOf("In a hospital", "In a library", "In a restaurant"),
                    correctIndex = 1,
                    explanation = "Mateo says 'trabajo en una biblioteca' (I work in a library)."
                )
            )
        ),

        // JAPANESE
        ReadingPassage(
            id = "read_ja_1",
            targetLanguageId = "ja-JP",
            title = "はじめてのあいさつ (First Greeting)",
            cefrLevel = CefrLevel.PRE_A1,
            bodyOriginal = "おはようございます。わたしはさくらです。まいにちにほんごをべんきょうします。",
            romanization = "Ohayō gozaimasu. Watashi wa Sakura desu. Mainichi Nihongo o benkyō shimasu.",
            nativeTranslationHint = "Good morning. I am Sakura. I study Japanese every day.",
            glossary = listOf(
                ReadingGlossaryEntry("おはようございます", "ohayō gozaimasu", "Good morning (polite)"),
                ReadingGlossaryEntry("わたし", "watashi", "I / me"),
                ReadingGlossaryEntry("べんきょうします", "benkyō shimasu", "study")
            ),
            questions = listOf(
                ReadingQuestion(
                    id = "read_ja_1_q1",
                    prompt = "What does Sakura do every day (まいにち)?",
                    options = listOf("Studies Japanese", "Cooks dinner", "Takes a train"),
                    correctIndex = 0,
                    explanation = "「にほんごをべんきょうします」 means 'studies Japanese'."
                )
            )
        ),
        ReadingPassage(
            id = "read_ja_2",
            targetLanguageId = "ja-JP",
            title = "えきのみち案内 (At the Station)",
            cefrLevel = CefrLevel.A1,
            bodyOriginal = "すみません、えきはどこですか。まっすぐいって、みぎにまがってください。ありがとうございます。",
            romanization = "Sumimasen, eki wa doko desu ka. Massugu itte, migi ni magatte kudasai. Arigatō gozaimasu.",
            nativeTranslationHint = "Excuse me, where is the station? Go straight and please turn right. Thank you very much.",
            glossary = listOf(
                ReadingGlossaryEntry("すみません", "sumimasen", "Excuse me"),
                ReadingGlossaryEntry("えき", "eki", "train station"),
                ReadingGlossaryEntry("みぎ", "migi", "right side")
            ),
            questions = listOf(
                ReadingQuestion(
                    id = "read_ja_2_q1",
                    prompt = "Which direction should you turn after going straight?",
                    options = listOf("Left", "Right (みぎ)", "Backwards"),
                    correctIndex = 1,
                    explanation = "「みぎにまがってください」 means 'please turn right'."
                )
            )
        ),

        // FRENCH
        ReadingPassage(
            id = "read_fr_1",
            targetLanguageId = "fr-FR",
            title = "À la boulangerie",
            cefrLevel = CefrLevel.PRE_A1,
            bodyOriginal = "Bonjour Madame, je voudrais une baguette et deux croissants, s'il vous plaît. Merci beaucoup et bonne journée !",
            nativeTranslationHint = "Hello Madam, I would like one baguette and two croissants, please. Thank you very much and have a nice day!",
            glossary = listOf(
                ReadingGlossaryEntry("je voudrais", "zhuh voo-dreh", "I would like (polite)"),
                ReadingGlossaryEntry("s'il vous plaît", "seel voo pleh", "please"),
                ReadingGlossaryEntry("bonne journée", "bon zhoor-nay", "have a good day")
            ),
            questions = listOf(
                ReadingQuestion(
                    id = "read_fr_1_q1",
                    prompt = "How many croissants does the speaker ask for?",
                    options = listOf("One", "Two (deux)", "Three"),
                    correctIndex = 1,
                    explanation = "The dialogue mentions 'deux croissants'."
                )
            )
        ),

        // GERMAN
        ReadingPassage(
            id = "read_de_1",
            targetLanguageId = "de-DE",
            title = "Am Bahnhof",
            cefrLevel = CefrLevel.A1,
            bodyOriginal = "Guten Tag! Entschuldigung, wann fährt der nächste Zug nach Berlin? Um zehn Uhr auf Gleis vier. Danke schön!",
            nativeTranslationHint = "Hello! Excuse me, when does the next train to Berlin leave? At ten o'clock on platform four. Thank you!",
            glossary = listOf(
                ReadingGlossaryEntry("Entschuldigung", "ent-shul-di-gung", "Excuse me"),
                ReadingGlossaryEntry("der Zug", "der tsook", "the train"),
                ReadingGlossaryEntry("Gleis vier", "glais feer", "platform four")
            ),
            questions = listOf(
                ReadingQuestion(
                    id = "read_de_1_q1",
                    prompt = "Which platform does the Berlin train depart from?",
                    options = listOf("Platform 2", "Platform 4 (Gleis vier)", "Platform 10"),
                    correctIndex = 1,
                    explanation = "The reply gives 'auf Gleis vier' (on platform four)."
                )
            )
        ),

        // HINDI
        ReadingPassage(
            id = "read_hi_1",
            targetLanguageId = "hi-IN",
            title = "बाज़ार में बातचीत (At the Market)",
            cefrLevel = CefrLevel.A1,
            bodyOriginal = "नमस्ते भैया, ताज़ा सेब कितने रुपये किलो हैं? कृपया एक किलो दे दीजिए। धन्यवाद!",
            romanization = "Namaste bhaiya, taaza seb kitne rupaye kilo hain? Kripaya ek kilo de dijiye. Dhanyavaad!",
            nativeTranslationHint = "Hello brother, how much per kilo are the fresh apples? Please give me one kilo. Thank you!",
            glossary = listOf(
                ReadingGlossaryEntry("ताज़ा", "taaza", "fresh"),
                ReadingGlossaryEntry("कृपया", "kripaya", "please (polite)"),
                ReadingGlossaryEntry("धन्यवाद", "dhanyavaad", "thank you")
            ),
            questions = listOf(
                ReadingQuestion(
                    id = "read_hi_1_q1",
                    prompt = "What item is the shopper buying?",
                    options = listOf("Fresh apples (ताज़ा सेब)", "Potatoes", "Rice"),
                    correctIndex = 0,
                    explanation = "The speaker asks for 'ताज़ा सेब' (fresh apples)."
                )
            )
        ),

        // GUJARATI
        ReadingPassage(
            id = "read_gu_1",
            targetLanguageId = "gu-IN",
            title = "સવારની મુલાકાત (Morning Visit)",
            cefrLevel = CefrLevel.A1,
            bodyOriginal = "નમસ્તે, કેમ છો? હું મજામાં છું. આજે સાંજે આપણે ચા પીવા મળીશું.",
            romanization = "Namaste, kem chho? Hun majama chhun. Aaje saanje aapne cha piva malishun.",
            nativeTranslationHint = "Hello, how are you? I am fine. This evening we will meet for tea.",
            glossary = listOf(
                ReadingGlossaryEntry("કેમ છો", "kem chho", "How are you?"),
                ReadingGlossaryEntry("મજામાં", "majama", "fine / well"),
                ReadingGlossaryEntry("આજે સાંજે", "aaje saanje", "this evening")
            ),
            questions = listOf(
                ReadingQuestion(
                    id = "read_gu_1_q1",
                    prompt = "When will the friends meet for tea?",
                    options = listOf("This evening (આજે સાંજે)", "Tomorrow morning", "Next week"),
                    correctIndex = 0,
                    explanation = "The passage says 'આજે સાંજે' (this evening)."
                )
            )
        ),

        // ARABIC (RTL)
        ReadingPassage(
            id = "read_ar_1",
            targetLanguageId = "ar-SA",
            title = "التعارف الصباحي (Morning Introduction)",
            cefrLevel = CefrLevel.PRE_A1,
            bodyOriginal = "مرحباً! اسمي ليلى. أنا من القاهرة وأتعلّم اللغة العربية كل صباح.",
            romanization = "Marhaban! Ismi Layla. Ana min al-Qahirah wa ata'allam al-lughah al-'arabiyyah kulla sabah.",
            nativeTranslationHint = "Hello! My name is Layla. I am from Cairo and I learn the Arabic language every morning.",
            glossary = listOf(
                ReadingGlossaryEntry("مرحباً", "marhaban", "Hello"),
                ReadingGlossaryEntry("اسمي", "ismi", "My name is"),
                ReadingGlossaryEntry("كل صباح", "kulla sabah", "every morning")
            ),
            questions = listOf(
                ReadingQuestion(
                    id = "read_ar_1_q1",
                    prompt = "When does Layla practice Arabic?",
                    options = listOf("Every morning (كل صباح)", "Only on Fridays", "At midnight"),
                    correctIndex = 0,
                    explanation = "The sentence ends with 'كل صباح' (every morning)."
                )
            )
        )
    )

    private val allWritingExercises: List<WritingExercise> = listOf(
        // ENGLISH
        WritingExercise("write_en_1", "en", WritingExerciseType.CHARACTER_TRACE, CefrLevel.PRE_A1, "Clear Script Flow", "Write the word cleanly on the pad or type it below:", "Hello", "", "Standard greeting", "en"),
        WritingExercise("write_en_2", "en", WritingExerciseType.SENTENCE_BUILDER, CefrLevel.A1, "Polite Request", "Build or write a polite request sentence:", "Could you please share the schedule?", "", "Ask a colleague politely", "en"),
        WritingExercise("write_en_3", "en", WritingExerciseType.PARAGRAPH_PROMPT, CefrLevel.B1, "Daily Status Update", "Write 2 short sentences summarizing today's goal:", "Today I finished the report and will review feedback.", "", "Concise workplace summary", "en"),

        // SPANISH
        WritingExercise("write_es_1", "es-ES", WritingExerciseType.CHARACTER_TRACE, CefrLevel.PRE_A1, "Accents & Tilde (ñ)", "Practice writing 'mañana' with the ñ mark:", "mañana", "ma-nya-na", "tomorrow", "es"),
        WritingExercise("write_es_2", "es-ES", WritingExerciseType.WORD_COPY, CefrLevel.A1, "Everyday Courtesy", "Write the polite greeting clearly:", "Buenos días", "bwe-nos dee-as", "Good morning", "es"),
        WritingExercise("write_es_3", "es-ES", WritingExerciseType.SENTENCE_BUILDER, CefrLevel.A1, "Self Introduction", "Write your Spanish intro sentence:", "Me llamo Ana y vivo en Valencia.", "me ya-mo...", "My name is Ana and I live in Valencia.", "es"),

        // JAPANESE
        WritingExercise("write_ja_1", "ja-JP", WritingExerciseType.CHARACTER_TRACE, CefrLevel.PRE_A1, "Hiragana Vowel あ", "Draw the three strokes of hiragana あ (a):", "あ", "a", "First hiragana vowel", "ja"),
        WritingExercise("write_ja_2", "ja-JP", WritingExerciseType.WORD_COPY, CefrLevel.A1, "Thank You (ありがとう)", "Practice writing 'ありがとう' on the canvas:", "ありがとう", "arigatō", "Thank you", "ja"),
        WritingExercise("write_ja_3", "ja-JP", WritingExerciseType.SENTENCE_BUILDER, CefrLevel.A1, "Polite Statement", "Write or type the Japanese greeting:", "おはようございます", "ohayō gozaimasu", "Good morning", "ja"),

        // FRENCH
        WritingExercise("write_fr_1", "fr-FR", WritingExerciseType.CHARACTER_TRACE, CefrLevel.PRE_A1, "Cedilla & Accent", "Practice writing 'Français' with ç:", "Français", "frahn-seh", "French", "fr"),
        WritingExercise("write_fr_2", "fr-FR", WritingExerciseType.SENTENCE_BUILDER, CefrLevel.A1, "Polite Café Order", "Write a polite French order:", "Je voudrais un thé, s'il vous plaît.", "zhuh voo-dreh...", "I would like a tea, please.", "fr"),

        // GERMAN
        WritingExercise("write_de_1", "de-DE", WritingExerciseType.CHARACTER_TRACE, CefrLevel.PRE_A1, "Umlaut & Sharp S (ß)", "Practice writing 'Straße' or 'schön':", "schön", "shoen", "nice / beautiful", "de"),
        WritingExercise("write_de_2", "de-DE", WritingExerciseType.WORD_COPY, CefrLevel.A1, "Polite Greeting", "Write 'Guten Morgen' cleanly:", "Guten Morgen", "goo-ten mor-gen", "Good morning", "de"),

        // HINDI
        WritingExercise("write_hi_1", "hi-IN", WritingExerciseType.CHARACTER_TRACE, CefrLevel.PRE_A1, "Devanagari नमस्ते", "Draw 'नमस्ते' with the top shirorekha bar:", "नमस्ते", "namaste", "Hello / Greetings", "hi"),
        WritingExercise("write_hi_2", "hi-IN", WritingExerciseType.WORD_COPY, CefrLevel.A1, "Thank You (धन्यवाद)", "Practice writing 'धन्यवाद':", "धन्यवाद", "dhanyavaad", "Thank you", "hi"),

        // GUJARATI
        WritingExercise("write_gu_1", "gu-IN", WritingExerciseType.CHARACTER_TRACE, CefrLevel.PRE_A1, "Gujarati નમસ્તે", "Draw 'નમસ્તે' cleanly without top bar:", "નમસ્તે", "namaste", "Hello / Greetings", "gu"),
        WritingExercise("write_gu_2", "gu-IN", WritingExerciseType.WORD_COPY, CefrLevel.A1, "Gujarati આભાર", "Practice writing 'આભાર':", "આભાર", "aabhar", "Thank you", "gu"),

        // ARABIC (RTL)
        WritingExercise("write_ar_1", "ar-SA", WritingExerciseType.CHARACTER_TRACE, CefrLevel.PRE_A1, "Arabic Greeting مرحبا", "Write right-to-left: مرحبا", "مرحبا", "marhaban", "Hello", "ar"),
        WritingExercise("write_ar_2", "ar-SA", WritingExerciseType.WORD_COPY, CefrLevel.A1, "Thank You شكراً", "Write right-to-left: شكراً", "شكراً", "shukran", "Thank you", "ar")
    )

    private val allListeningExercises: List<ListeningExercise> = listOf(
        // ENGLISH
        ListeningExercise("list_en_1", "en", ListeningExerciseType.LISTEN_AND_SELECT, CefrLevel.A1, "Delivery Time", "Please send the updated invoice by five p.m.", "A polite deadline request", "When is the invoice due?", listOf("By 5:00 PM", "Next Monday", "Before 8:00 AM"), "By 5:00 PM"),
        ListeningExercise("list_en_2", "en", ListeningExerciseType.FILL_MISSING_WORD, CefrLevel.A1, "Polite Follow-up", "Could you confirm our meeting time?", "Asking for confirmation", "Tap the missing word: Could you ___ our meeting time?", listOf("confirm", "forget", "ignore"), "confirm"),
        ListeningExercise("list_en_3", "en", ListeningExerciseType.ARRANGE_WORDS, CefrLevel.A1, "Sentence Order", "I appreciate your quick help.", "Expressing thanks", "Arrange the spoken words in order:", correctAnswer = "I appreciate your quick help", scrambledTokens = listOf("help", "I", "quick", "appreciate", "your")),
        ListeningExercise("list_en_4", "en", ListeningExerciseType.DICTATION, CefrLevel.A2, "Short Dictation", "Let us schedule a brief call tomorrow.", "Scheduling a meeting", "Type exactly what you hear:", correctAnswer = "Let us schedule a brief call tomorrow."),

        // SPANISH
        ListeningExercise("list_es_1", "es-ES", ListeningExerciseType.LISTEN_AND_SELECT, CefrLevel.PRE_A1, "Greeting Choice", "Buenos días, ¿cómo está usted?", "Good morning, how are you?", "What time of day is the speaker greeting?", listOf("Morning (Buenos días)", "Midnight", "Late evening"), "Morning (Buenos días)"),
        ListeningExercise("list_es_2", "es-ES", ListeningExerciseType.FILL_MISSING_WORD, CefrLevel.A1, "Missing Word", "Muchas gracias por tu ayuda.", "Thank you very much for your help.", "Choose the missing word: Muchas ___ por tu ayuda.", listOf("gracias", "noches", "agua"), "gracias"),
        ListeningExercise("list_es_3", "es-ES", ListeningExerciseType.ARRANGE_WORDS, CefrLevel.A1, "Word Order", "Me llamo Carlos y estudio español.", "My name is Carlos and I study Spanish.", "Arrange the tokens in order:", correctAnswer = "Me llamo Carlos y estudio español", scrambledTokens = listOf("estudio", "Me", "español", "Carlos", "llamo", "y")),
        ListeningExercise("list_es_4", "es-ES", ListeningExerciseType.DICTATION, CefrLevel.A1, "Dictation", "Quiero un café por favor.", "I want a coffee please.", "Type the Spanish sentence you hear:", correctAnswer = "Quiero un café por favor."),

        // JAPANESE
        ListeningExercise("list_ja_1", "ja-JP", ListeningExerciseType.LISTEN_AND_SELECT, CefrLevel.PRE_A1, "Polite Morning Greeting", "おはようございます", "Ohayō gozaimasu — Good morning", "What does this phrase mean?", listOf("Good morning", "Good night", "Excuse me"), "Good morning"),
        ListeningExercise("list_ja_2", "ja-JP", ListeningExerciseType.FILL_MISSING_WORD, CefrLevel.A1, "Missing Particle", "えきはどこですか", "Where is the station?", "Complete: えきは ___ ですか", listOf("どこ", "だれ", "いつ"), "どこ"),
        ListeningExercise("list_ja_3", "ja-JP", ListeningExerciseType.DICTATION, CefrLevel.A1, "Short Dictation", "ありがとうございます", "Thank you very much", "Type what you hear in hiragana:", correctAnswer = "ありがとうございます"),

        // FRENCH
        ListeningExercise("list_fr_1", "fr-FR", ListeningExerciseType.LISTEN_AND_SELECT, CefrLevel.PRE_A1, "Café Request", "Je voudrais un café, s'il vous plaît.", "I would like a coffee, please.", "What is the customer ordering?", listOf("A coffee", "A train ticket", "A book"), "A coffee"),
        ListeningExercise("list_fr_2", "fr-FR", ListeningExerciseType.DICTATION, CefrLevel.A1, "Dictation", "Bonjour, comment allez-vous ?", "Hello, how are you?", "Type what you hear:", correctAnswer = "Bonjour, comment allez-vous ?"),

        // GERMAN
        ListeningExercise("list_de_1", "de-DE", ListeningExerciseType.LISTEN_AND_SELECT, CefrLevel.PRE_A1, "Greeting", "Guten Tag, wie geht es Ihnen?", "Hello, how are you?", "What is the speaker saying?", listOf("Hello, how are you?", "Where is the exit?", "Goodbye until Monday"), "Hello, how are you?"),
        ListeningExercise("list_de_2", "de-DE", ListeningExerciseType.DICTATION, CefrLevel.A1, "Dictation", "Danke schön für Ihre Hilfe.", "Thank you very much for your help.", "Type what you hear:", correctAnswer = "Danke schön für Ihre Hilfe."),

        // HINDI
        ListeningExercise("list_hi_1", "hi-IN", ListeningExerciseType.LISTEN_AND_SELECT, CefrLevel.PRE_A1, "Polite Greeting", "नमस्ते, आप कैसे हैं?", "Hello, how are you?", "Choose the matching meaning:", listOf("Hello, how are you?", "I am late", "Turn left"), "Hello, how are you?"),
        ListeningExercise("list_hi_2", "hi-IN", ListeningExerciseType.DICTATION, CefrLevel.A1, "Dictation", "कृपया धीरे बोलिए।", "Please speak slowly.", "Type the Hindi sentence:", correctAnswer = "कृपया धीरे बोलिए।"),

        // GUJARATI
        ListeningExercise("list_gu_1", "gu-IN", ListeningExerciseType.LISTEN_AND_SELECT, CefrLevel.PRE_A1, "Greeting", "નમસ્તે, તમે કેમ છો?", "Hello, how are you?", "Choose the matching meaning:", listOf("Hello, how are you?", "Good night", "See you next year"), "Hello, how are you?"),

        // ARABIC
        ListeningExercise("list_ar_1", "ar-SA", ListeningExerciseType.LISTEN_AND_SELECT, CefrLevel.PRE_A1, "Greeting", "مرحباً، كيف حالك؟", "Hello, how are you?", "Choose the matching meaning:", listOf("Hello, how are you?", "Where is the hotel?", "I forgot my key"), "Hello, how are you?")
    )

    private val speakingPromptsMap: Map<String, List<MultilingualSpeakingPrompt>> = mapOf(
        "es-ES" to listOf(
            MultilingualSpeakingPrompt("spk_es_1", "Morning Greeting", "Buenos días, ¿cómo estás hoy?", "bwe-nos dee-as, ko-mo es-tas oy", "Good morning, how are you today?", CefrLevel.PRE_A1),
            MultilingualSpeakingPrompt("spk_es_2", "Polite Café Order", "Quiero un café con leche, por favor.", "kye-ro un ka-fe kon le-che, por fa-vor", "I would like a coffee with milk, please.", CefrLevel.A1),
            MultilingualSpeakingPrompt("spk_es_3", "Ask to Repeat", "¿Puedes repetir eso más despacio, por favor?", "", "Can you repeat that more slowly, please?", CefrLevel.A1)
        ),
        "ja-JP" to listOf(
            MultilingualSpeakingPrompt("spk_ja_1", "Morning Greeting", "おはようございます", "Ohayō gozaimasu", "Good morning (polite)", CefrLevel.PRE_A1),
            MultilingualSpeakingPrompt("spk_ja_2", "Self Introduction", "はじめまして。よろしくお願いします。", "Hajimemashite. Yoroshiku onegaishimasu.", "Nice to meet you.", CefrLevel.A1),
            MultilingualSpeakingPrompt("spk_ja_3", "Ask for Help", "すみません、もういちどおねがいします。", "Sumimasen, mō ichido onegaishimasu.", "Excuse me, one more time please.", CefrLevel.A1)
        ),
        "fr-FR" to listOf(
            MultilingualSpeakingPrompt("spk_fr_1", "Polite Greeting", "Bonjour, comment allez-vous aujourd'hui ?", "bon-zhoor, ko-mahn ta-lay voo...", "Hello, how are you today?", CefrLevel.PRE_A1),
            MultilingualSpeakingPrompt("spk_fr_2", "Café Request", "Je voudrais un croissant et un café, s'il vous plaît.", "", "I would like a croissant and a coffee, please.", CefrLevel.A1)
        ),
        "de-DE" to listOf(
            MultilingualSpeakingPrompt("spk_de_1", "Daily Greeting", "Guten Tag, wie geht es Ihnen?", "goo-ten tahk, vee gayt es ee-nen", "Hello, how are you?", CefrLevel.PRE_A1),
            MultilingualSpeakingPrompt("spk_de_2", "Polite Clarification", "Könnten Sie das bitte wiederholen?", "", "Could you please repeat that?", CefrLevel.A1)
        ),
        "hi-IN" to listOf(
            MultilingualSpeakingPrompt("spk_hi_1", "Polite Greeting", "नमस्ते, आज आपका दिन कैसा है?", "Namaste, aaj aapka din kaisa hai?", "Hello, how is your day today?", CefrLevel.PRE_A1),
            MultilingualSpeakingPrompt("spk_hi_2", "Slow Down Request", "कृपया थोड़ा धीरे बोलिए।", "Kripaya thoda dheere boliye.", "Please speak a little slowly.", CefrLevel.A1)
        ),
        "gu-IN" to listOf(
            MultilingualSpeakingPrompt("spk_gu_1", "Everyday Greeting", "નમસ્તે, તમે કેમ છો?", "Namaste, tame kem chho?", "Hello, how are you?", CefrLevel.PRE_A1),
            MultilingualSpeakingPrompt("spk_gu_2", "Polite Thanks", "મદદ માટે ખૂબ ખૂબ આભાર.", "Madad maate khub khub aabhar.", "Thank you very much for your help.", CefrLevel.A1)
        ),
        "ar-SA" to listOf(
            MultilingualSpeakingPrompt("spk_ar_1", "Polite Greeting", "مرحباً، كيف حالك اليوم؟", "Marhaban, kayfa haluka al-yawm?", "Hello, how are you today?", CefrLevel.PRE_A1),
            MultilingualSpeakingPrompt("spk_ar_2", "Polite Request", "من فضلك، تكلّم ببطء.", "Min fadlika, takallam bi-but'.", "Please speak slowly.", CefrLevel.A1)
        )
    )
}
