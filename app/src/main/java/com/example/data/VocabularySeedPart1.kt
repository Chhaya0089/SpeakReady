package com.example.data

import com.example.database.VocabularyEntity
import com.example.models.CefrLevel
import com.example.models.SkillFocus

object VocabularySeedPart1 {
    data class SeedWord(
        val word: String,
        val phonetic: String,
        val pos: String,
        val meaning: String,
        val hindi: String,
        val gujarati: String,
        val example: String,
        val synonyms: String,
        val related: String,
        val cat: String,
        val explicitId: String? = null
    )

    private val reviewedCefrByWord: Map<String, CefrLevel> = mapOf(
        // Pre-A1 Starter
        "Hello" to CefrLevel.PRE_A1, "Thank you" to CefrLevel.PRE_A1, "Please" to CefrLevel.PRE_A1,
        "Name" to CefrLevel.PRE_A1, "Water" to CefrLevel.PRE_A1, "Sorry" to CefrLevel.PRE_A1,
        // Everyday A1-B1
        "Calm" to CefrLevel.A1, "Common" to CefrLevel.A1, "Decide" to CefrLevel.A1,
        "Example" to CefrLevel.A1, "Excited" to CefrLevel.A1, "Excuse" to CefrLevel.A1,
        "Explain" to CefrLevel.A1, "Focus" to CefrLevel.A1, "Friendly" to CefrLevel.A1,
        "Habit" to CefrLevel.A1, "Honest" to CefrLevel.A1, "Improve" to CefrLevel.A1,
        "Listen" to CefrLevel.A1, "Manage" to CefrLevel.A1, "Polite" to CefrLevel.A1,
        "Practise" to CefrLevel.A1,
        "Arrange" to CefrLevel.A2, "Available" to CefrLevel.A2, "Avoid" to CefrLevel.A2,
        "Bargain" to CefrLevel.A2, "Brief" to CefrLevel.A2, "Comfortable" to CefrLevel.A2,
        "Compare" to CefrLevel.A2, "Complain" to CefrLevel.A2, "Confirm" to CefrLevel.A2,
        "Consider" to CefrLevel.A2, "Convenient" to CefrLevel.A2, "Delay" to CefrLevel.A2,
        "Describe" to CefrLevel.A2, "Difference" to CefrLevel.A2, "Difficult" to CefrLevel.A2,
        "Discuss" to CefrLevel.A2, "Effort" to CefrLevel.A2, "Encourage" to CefrLevel.A2,
        "Everyday" to CefrLevel.A2, "Expect" to CefrLevel.A2, "Familiar" to CefrLevel.A2,
        "Grateful" to CefrLevel.A2, "Include" to CefrLevel.A2, "Inform" to CefrLevel.A2,
        "Notice" to CefrLevel.A2, "Patient" to CefrLevel.A2,
        "Acknowledge" to CefrLevel.B1, "Apparent" to CefrLevel.B1, "Appreciate" to CefrLevel.B1,
        "Assure" to CefrLevel.B1, "Clarify" to CefrLevel.B1, "Concern" to CefrLevel.B1,
        "Courteous" to CefrLevel.B1, "Curious" to CefrLevel.B1, "Dependable" to CefrLevel.B1,
        "Determine" to CefrLevel.B1, "Eager" to CefrLevel.B1, "Effective" to CefrLevel.B1,
        "Essential" to CefrLevel.B1, "Flexible" to CefrLevel.B1, "Fluent" to CefrLevel.B1,
        "Genuine" to CefrLevel.B1, "Gradual" to CefrLevel.B1, "Hesitate" to CefrLevel.B1,
        // Business B1-C1
        "Budget" to CefrLevel.B1, "Client" to CefrLevel.B1, "Demand" to CefrLevel.B1,
        "Feedback" to CefrLevel.B1, "Goal" to CefrLevel.B1, "Growth" to CefrLevel.B1,
        "Impact" to CefrLevel.B1, "Policy" to CefrLevel.B1, "Priority" to CefrLevel.B1,
        "Quality" to CefrLevel.B1, "Risk" to CefrLevel.B1, "Target" to CefrLevel.B1,
        "Compliance" to CefrLevel.C1, "Consensus" to CefrLevel.C1, "Cost-effective" to CefrLevel.C1,
        // Interview B1-C1
        "Background" to CefrLevel.B1, "Candidate" to CefrLevel.B1, "Career" to CefrLevel.B1,
        "Challenge" to CefrLevel.B1, "Confident" to CefrLevel.B1, "Experience" to CefrLevel.B1,
        "Fresher" to CefrLevel.B1, "Opportunity" to CefrLevel.B1, "Preparation" to CefrLevel.B1,
        "Qualification" to CefrLevel.B1, "Reliable" to CefrLevel.B1, "Responsibility" to CefrLevel.B1,
        "Resume" to CefrLevel.B1, "Role" to CefrLevel.B1, "Strength" to CefrLevel.B1,
        "Teamwork" to CefrLevel.B1, "Weakness" to CefrLevel.B1,
        "Articulate" to CefrLevel.C1, "Aspire" to CefrLevel.C1, "Composure" to CefrLevel.C1,
        "Perseverance" to CefrLevel.C1, "Poise" to CefrLevel.C1, "Potential" to CefrLevel.C1,
        "Resilience" to CefrLevel.C1,
        // Office A2-B2
        "Calendar" to CefrLevel.A2, "Colleague" to CefrLevel.A2, "Desk" to CefrLevel.A2,
        "Inbox" to CefrLevel.A2, "Leave" to CefrLevel.A2, "Meeting" to CefrLevel.A2,
        "Mute" to CefrLevel.A2, "Printer" to CefrLevel.A2, "Reminder" to CefrLevel.A2,
        "Report" to CefrLevel.A2, "Schedule" to CefrLevel.A2,
        "Correspondence" to CefrLevel.B2, "Etiquette" to CefrLevel.B2, "Extension" to CefrLevel.B2,
        "Notice period" to CefrLevel.B2, "Resolution" to CefrLevel.B2, "Turnaround" to CefrLevel.B2,
        // Professional B2-C2
        "Accuracy" to CefrLevel.B2, "Clarity" to CefrLevel.B2, "Constructive" to CefrLevel.B2,
        "Inclusive" to CefrLevel.B2, "Transparent" to CefrLevel.B2, "Validate" to CefrLevel.B2,
        "Empirical" to CefrLevel.C2, "Nuance" to CefrLevel.C2, "Paradigm" to CefrLevel.C2,
        "Precedent" to CefrLevel.C2, "Substantiate" to CefrLevel.C2, "Synergy" to CefrLevel.C2,
        "Equivocal" to CefrLevel.C2, "Cogent" to CefrLevel.C2, "Unprecedented" to CefrLevel.C2,
        "Disseminate" to CefrLevel.C2, "Eloquence" to CefrLevel.C2, "Circumspect" to CefrLevel.C2
    )

    fun cefrForWord(word: String, categoryId: String): CefrLevel =
        reviewedCefrByWord[word] ?: when (categoryId) {
            "everyday" -> CefrLevel.A2
            "office" -> CefrLevel.B1
            "business", "interview" -> CefrLevel.B2
            "professional" -> CefrLevel.C1
            else -> CefrLevel.B1
        }

    fun toEntities(list: List<SeedWord>, offset: Int): List<VocabularyEntity> =
        list.mapIndexed { idx, w ->
            VocabularyEntity(
                id = w.explicitId ?: "voc_${offset + idx + 1}",
                word = w.word,
                phonetic = w.phonetic,
                partOfSpeech = w.pos,
                meaning = w.meaning,
                hindiTranslation = w.hindi,
                gujaratiTranslation = w.gujarati,
                exampleSentence = w.example,
                synonyms = w.synonyms,
                relatedWords = w.related,
                categoryId = w.cat,
                cefrLevel = cefrForWord(w.word, w.cat).code,
                skillFocus = SkillFocus.VOCABULARY.id
            )
        }

    fun getWords(): List<VocabularyEntity> = toEntities(rawWords, 0) + toEntities(preA1StarterWords, 900)

    fun curriculumMetadata(): Map<String, Pair<String, String>> =
        (getWords() + VocabularySeedPart2.getWords()).associate { it.id to (it.cefrLevel to it.skillFocus) }

    private val preA1StarterWords = listOf(
        SeedWord("Hello", "/həˈləʊ/", "interj", "A simple polite greeting when meeting someone.", "नमस्ते", "નમસ્તે", "Hello! Nice to meet you.", "hi, greetings", "welcome, morning", "everyday", explicitId = "voc_pre_1"),
        SeedWord("Thank you", "/ˈθæŋk juː/", "phrase", "Words used to show gratitude politely.", "धन्यवाद", "આભાર", "Thank you for your help today.", "thanks, grateful", "please, welcome", "everyday", explicitId = "voc_pre_2"),
        SeedWord("Please", "/pliːz/", "adverb", "A polite word used when asking for something.", "कृपया", "કૃપા કરીને", "One glass of water, please.", "kindly", "thank you, polite", "everyday", explicitId = "voc_pre_3"),
        SeedWord("Name", "/neɪm/", "noun", "The word someone or something is called by.", "नाम", "નામ", "My name is Meera.", "title, identity", "introduce, spell", "everyday", explicitId = "voc_pre_4"),
        SeedWord("Water", "/ˈwɔːtər/", "noun", "Clean liquid we drink every day.", "पानी", "પાણી", "Could I have a glass of water, please?", "drink", "bottle, glass", "everyday", explicitId = "voc_pre_5"),
        SeedWord("Sorry", "/ˈsɒri/", "adj", "A polite word said when apologizing or asking to repeat.", "माफ़ कीजिए", "માફ કરશો", "Sorry, could you say that again?", "apology, excuse me", "pardon, mistake", "everyday", explicitId = "voc_pre_6")
    )

    private val rawWords = listOf(
        // EVERYDAY ENGLISH (60)
        SeedWord("Acknowledge", "/əkˈnɒlɪdʒ/", "verb", "To accept or show that you noticed something.", "स्वीकार करना / ध्यान देना", "સ્વીકારવું / નોંધ લેવી", "Please acknowledge receipt of this message.", "admit, recognize", "acknowledgement, aware", "everyday"),
        SeedWord("Apparent", "/əˈpærənt/", "adj", "Clear and easy to see or understand.", "स्पष्ट", "સ્પષ્ટ", "It became apparent that we needed more time.", "obvious, clear", "apparently, visible", "everyday"),
        SeedWord("Appreciate", "/əˈpriːʃieɪt/", "verb", "To feel grateful for or value something.", "सराहना करना", "કદર કરવી", "I really appreciate your timely help.", "value, thank", "appreciation, grateful", "everyday"),
        SeedWord("Arrange", "/əˈreɪndʒ/", "verb", "To organize or plan in order.", "व्यवस्थित करना", "ગોઠવવું", "Let us arrange a call for tomorrow morning.", "organize, schedule", "arrangement, plan", "everyday"),
        SeedWord("Assure", "/əˈʃʊər/", "verb", "To tell someone positively so they feel confident.", "आश्वस्त करना", "ખાતરી આપવી", "I assure you the package will arrive safely.", "reassure, promise", "assurance, confident", "everyday"),
        SeedWord("Available", "/əˈveɪləbəl/", "adj", "Ready to use or free to talk.", "उपलब्ध", "ઉપલબ્ધ", "Are you available at four PM today?", "free, accessible", "availability, ready", "everyday"),
        SeedWord("Avoid", "/əˈvɔɪd/", "verb", "To stay away from or prevent something.", "टालना / बचना", "ટાળવું", "Leave early to avoid heavy evening traffic.", "prevent, skip", "avoidance, careful", "everyday"),
        SeedWord("Bargain", "/ˈbɑːɡɪn/", "noun", "Something bought at a good lower price.", "सस्ता सौदा", "સસ્તો સોદો", "This jacket was a real bargain at half price.", "deal, discount", "negotiate, affordable", "everyday"),
        SeedWord("Brief", "/briːf/", "adj", "Short in time or using few words.", "संक्षिप्त", "ટૂંકું", "Let us have a brief chat after lunch.", "short, concise", "briefly, summary", "everyday"),
        SeedWord("Calm", "/kɑːm/", "adj", "Peaceful and not nervous or angry.", "शांत", "શાંત", "Stay calm and speak slowly during questions.", "composed, relaxed", "calmly, composure", "everyday"),
        SeedWord("Clarify", "/ˈklærɪfaɪ/", "verb", "To make something clearer and easier to understand.", "स्पष्ट करना", "સ્પષ્ટતા કરવી", "Could you clarify the second point, please?", "explain, simplify", "clarification, clear", "everyday"),
        SeedWord("Comfortable", "/ˈkʌmftəbəl/", "adj", "Feeling relaxed and at ease.", "आरामदायक / सहज", "આરામદાયક / સહજ", "I feel comfortable speaking in small groups now.", "at ease, relaxed", "comfort, confident", "everyday"),
        SeedWord("Common", "/ˈkɒmən/", "adj", "Happening often or shared by many people.", "सामान्य / आम", "સામાન્ય", "Traffic delays are common during monsoon.", "usual, frequent", "commonly, ordinary", "everyday"),
        SeedWord("Compare", "/kəmˈpeər/", "verb", "To look at similarities and differences.", "तुलना करना", "સરખામણી કરવી", "Compare both plans before choosing one.", "contrast, evaluate", "comparison, similar", "everyday"),
        SeedWord("Complain", "/kəmˈpleɪn/", "verb", "To express dissatisfaction about a problem.", "शिकायत करना", "ફરિયાદ કરવી", "Customers rarely complain when updates are timely.", "object, protest", "complaint, feedback", "everyday"),
        SeedWord("Concern", "/kənˈsɜːn/", "noun", "A worry or matter of importance.", "चिंता / विषय", "ચિંતા / બાબત", "Thank you for sharing your concern with us.", "worry, issue", "concerned, care", "everyday"),
        SeedWord("Confirm", "/kənˈfɜːm/", "verb", "To make sure something is true or fixed.", "पुष्टि करना", "ખાતરી કરવી", "Please confirm your seat by Friday.", "verify, approve", "confirmation, certain", "everyday"),
        SeedWord("Consider", "/kənˈsɪdər/", "verb", "To think carefully before deciding.", "विचार करना", "વિચારવું", "Please consider joining our study group.", "think about, weigh", "consideration, thoughtful", "everyday"),
        SeedWord("Convenient", "/kənˈviːniənt/", "adj", "Easy and fitting well into your schedule.", "सुविधाजनक", "સુવિધાજનક", "What time is most convenient for you?", "handy, suitable", "convenience, practical", "everyday"),
        SeedWord("Courteous", "/ˈkɜːtiəs/", "adj", "Polite and respectful toward others.", "विनम्र", "નમ્ર / વિવેકી", "The staff remained courteous throughout the rush.", "polite, respectful", "courtesy, kind", "everyday"),
        SeedWord("Curious", "/ˈkjʊəriəs/", "adj", "Eager to know or learn more.", "जिज्ञासु", "જિજ્ઞાસુ", "Stay curious and ask thoughtful questions.", "inquisitive, eager", "curiosity, interested", "everyday"),
        SeedWord("Decide", "/dɪˈsaɪd/", "verb", "To choose after thinking.", "निर्णय लेना", "નિર્ણય લેવો", "We will decide the date this evening.", "choose, settle", "decision, decisive", "everyday"),
        SeedWord("Delay", "/dɪˈleɪ/", "noun", "A period of waiting longer than planned.", "देरी", "વિલંબ", "Apologies for the slight delay in replying.", "postponement, wait", "delayed, punctual", "everyday"),
        SeedWord("Dependable", "/dɪˈpendəbəl/", "adj", "Reliable and trustworthy.", "भरोसेमंद", "ભરોસાપાત્ર", "She is a dependable friend and teammate.", "reliable, steady", "depend, trust", "everyday"),
        SeedWord("Describe", "/dɪˈskraɪb/", "verb", "To explain what something is like in words.", "वर्णन करना", "વર્ણન કરવું", "Describe your daily routine in five sentences.", "explain, detail", "description, clear", "everyday"),
        SeedWord("Determine", "/dɪˈtɜːmɪn/", "verb", "To decide firmly or find out accurately.", "निर्धारित करना", "નક્કી કરવું", "Daily effort determines long-term fluency.", "decide, establish", "determined, resolve", "everyday"),
        SeedWord("Difference", "/ˈdɪfrəns/", "noun", "A way in which two things are not the same.", "अंतर", "તફાવત", "Practising ten minutes daily makes a big difference.", "contrast, gap", "different, distinct", "everyday"),
        SeedWord("Difficult", "/ˈdɪfɪkəlt/", "adj", "Hard to do or understand.", "कठिन", "અઘરું", "Pronouncing long words felt difficult at first.", "challenging, hard", "difficulty, effortless", "everyday"),
        SeedWord("Discuss", "/dɪˈskʌs/", "verb", "To talk about something with others.", "चर्चा करना", "ચર્ચા કરવી", "Let us discuss the travel plan over tea.", "talk over, review", "discussion, dialogue", "everyday"),
        SeedWord("Eager", "/ˈiːɡər/", "adj", "Very keen and excited to do something.", "उत्सुक", "ઉત્સુક", "I am eager to practise English every morning.", "keen, enthusiastic", "eagerly, excited", "everyday"),
        SeedWord("Effective", "/ɪˈfektɪv/", "adj", "Producing the desired positive result.", "प्रभावी", "અસરકારક", "Reading aloud is an effective speaking habit.", "successful, useful", "effectively, impact", "everyday"),
        SeedWord("Effort", "/ˈefət/", "noun", "Physical or mental energy used to achieve something.", "प्रयास", "પ્રયત્ન", "Consistent effort builds real confidence.", "attempt, exertion", "effortless, try", "everyday"),
        SeedWord("Encourage", "/ɪnˈkʌrɪdʒ/", "verb", "To give someone support and confidence.", "प्रोत्साहित करना", "પ્રોત્સાહિત કરવું", "Good mentors encourage learners to speak up.", "motivate, support", "encouragement, inspire", "everyday"),
        SeedWord("Essential", "/ɪˈsenʃəl/", "adj", "Completely necessary and important.", "आवश्यक", "અત્યંત જરૂરી", "Clear communication is essential in daily life.", "vital, necessary", "essentially, core", "everyday"),
        SeedWord("Everyday", "/ˈevrideɪ/", "adj", "Happening or used regularly each day.", "रोज़मर्रा का", "રોજિંદુ", "Master everyday expressions before rare words.", "daily, routine", "regular, common", "everyday"),
        SeedWord("Example", "/ɪɡˈzɑːmpəl/", "noun", "A specific case that shows how something works.", "उदाहरण", "ઉદાહરણ", "Can you give me one simple example?", "instance, sample", "exemplify, model", "everyday"),
        SeedWord("Excited", "/ɪkˈsaɪtɪd/", "adj", "Feeling happy and enthusiastic.", "उत्साहित", "ઉત્સાહિત", "I am excited to start my new role.", "thrilled, eager", "exciting, enthusiasm", "everyday"),
        SeedWord("Excuse", "/ɪkˈskjuːs/", "verb", "To politely ask forgiveness or attention.", "माफ़ करना", "માફ કરવું", "Excuse me, is this seat taken?", "pardon, forgive", "apology, polite", "everyday"),
        SeedWord("Expect", "/ɪkˈspekt/", "verb", "To think or believe something will happen.", "अपेक्षा करना", "અપેક્ષા રાખવી", "We expect the guests to arrive by seven.", "anticipate, await", "expectation, likely", "everyday"),
        SeedWord("Explain", "/ɪkˈspleɪn/", "verb", "To make an idea clear to someone.", "समझाना", "સમજાવવું", "Please explain how the ticket machine works.", "clarify, describe", "explanation, clear", "everyday"),
        SeedWord("Familiar", "/fəˈmɪliər/", "adj", "Well known from experience.", "परिचित", "પરિચિત", "This greeting sounds very familiar.", "known, recognizable", "familiarity, common", "everyday"),
        SeedWord("Flexible", "/ˈfleksəbəl/", "adj", "Able to change or adapt easily.", "लचीला", "લવચીક", "Keep a flexible plan during busy weeks.", "adaptable, open", "flexibility, adjust", "everyday"),
        SeedWord("Fluent", "/ˈfluːənt/", "adj", "Able to speak a language smoothly and easily.", "धाराप्रवाह", "પ્રવાહી / સરળતાથી બોલનાર", "Daily practice makes your speech more fluent.", "smooth, articulate", "fluency, flow", "everyday"),
        SeedWord("Focus", "/ˈfəʊkəs/", "verb", "To direct attention onto one task.", "ध्यान केंद्रित करना", "ધ્યાન કેન્દ્રિત કરવું", "Focus on speaking clearly rather than fast.", "concentrate, aim", "focused, attention", "everyday"),
        SeedWord("Friendly", "/ˈfrendli/", "adj", "Warm, kind, and pleasant.", "मिलनसार", "મિત્રતાપૂર્ણ", "A friendly smile makes introductions easier.", "warm, welcoming", "friend, cordial", "everyday"),
        SeedWord("Genuine", "/ˈdʒenjuɪn/", "adj", "Real, honest, and sincere.", "सच्चा / वास्तविक", "સાચું / પ્રામાણિક", "People respond well to genuine interest.", "sincere, authentic", "genuinely, honest", "everyday"),
        SeedWord("Gradual", "/ˈɡrædʒuəl/", "adj", "Happening slowly step by step.", "क्रमिक / धीरे-धीरे", "ધીમે ધીમે થતું", "Confidence grows through gradual daily steps.", "steady, progressive", "gradually, steady", "everyday"),
        SeedWord("Grateful", "/ˈɡreɪtfəl/", "adj", "Feeling thankful for kindness or help.", "आभारी", "આભારી", "I am grateful for your patient guidance.", "thankful, appreciative", "gratitude, thanks", "everyday"),
        SeedWord("Habit", "/ˈhæbɪt/", "noun", "Something you do regularly without much effort.", "आदत", "ટેવ", "Make English listening a morning habit.", "routine, custom", "habitual, practice", "everyday"),
        SeedWord("Hesitate", "/ˈhezɪteɪt/", "verb", "To pause before speaking or acting due to doubt.", "हिचकिचाना", "ખચકાવું", "Do not hesitate to ask if anything is unclear.", "pause, waver", "hesitation, confident", "everyday"),
        SeedWord("Honest", "/ˈɒnɪst/", "adj", "Truthful and sincere.", "ईमानदार", "પ્રામાણિક", "Give an honest answer in every conversation.", "truthful, candid", "honesty, sincere", "everyday"),
        SeedWord("Improve", "/ɪmˈpruːv/", "verb", "To become better than before.", "सुधारना", "સુધારવું", "Recordings help you improve sentence clarity.", "enhance, progress", "improvement, better", "everyday"),
        SeedWord("Include", "/ɪnˈkluːd/", "verb", "To make something part of a group or whole.", "शामिल करना", "સામેલ કરવું", "Please include your phone number in the form.", "contain, add", "inclusion, complete", "everyday"),
        SeedWord("Inform", "/ɪnˈfɔːm/", "verb", "To give someone facts or news.", "सूचित करना", "જાણ કરવી", "Inform me if the meeting time changes.", "notify, tell", "information, update", "everyday"),
        SeedWord("Listen", "/ˈlɪsən/", "verb", "To pay close attention to sounds or words.", "ध्यान से सुनना", "ધ્યાનથી સાંભળવું", "Listen carefully before replying.", "hear, attend", "listener, attentive", "everyday"),
        SeedWord("Manage", "/ˈmænɪdʒ/", "verb", "To handle or succeed in doing something.", "संभालना / प्रबंध करना", "સંભાળવું", "How do you manage study and work together?", "handle, organize", "management, capable", "everyday"),
        SeedWord("Notice", "/ˈnəʊtɪs/", "verb", "To see or become aware of something.", "ध्यान देना", "ધ્યાનમાં લેવું", "Did you notice the new sign at the entrance?", "observe, spot", "noticeable, aware", "everyday"),
        SeedWord("Patient", "/ˈpeɪʃənt/", "adj", "Able to wait or handle trouble calmly.", "धैर्यवान", "ધીરજવાળું", "Be patient with yourself while learning.", "calm, tolerant", "patience, steady", "everyday"),
        SeedWord("Polite", "/pəˈlaɪt/", "adj", "Showing good manners and respect.", "विनम्र", "નમ્ર", "Polite words open doors in every workplace.", "courteous, respectful", "politeness, manner", "everyday"),
        SeedWord("Practise", "/ˈpræktɪs/", "verb", "To repeat an activity to get better at it.", "अभ्यास करना", "પ્રેક્ટિસ કરવી", "Practise two sentences aloud every morning.", "rehearse, train", "practice, skill", "everyday"),

        // BUSINESS ENGLISH (60)
        SeedWord("Agenda", "/əˈdʒendə/", "noun", "A list of topics to discuss in a meeting.", "कार्यसूची", "કાર્યસૂચિ", "Let us share the meeting agenda beforehand.", "schedule, plan", "topics, meeting", "business"),
        SeedWord("Agreement", "/əˈɡriːmənt/", "noun", "A shared decision or contract between parties.", "समझौता", "કરાર / સહમતિ", "Both teams reached an agreement on delivery dates.", "accord, deal", "agree, terms", "business"),
        SeedWord("Align", "/əˈlaɪn/", "verb", "To bring plans or teams into agreement.", "तालमेल बिठाना", "એકમત થવું", "Let us align on priorities before Monday.", "coordinate, match", "alignment, unified", "business"),
        SeedWord("Allocate", "/ˈæləkeɪt/", "verb", "To assign money, time, or resources.", "आवंटित करना", "ફાળવવું", "We will allocate two hours for testing.", "assign, distribute", "allocation, budget", "business"),
        SeedWord("Analysis", "/əˈnæləsɪs/", "noun", "Careful study of details or data.", "विश्लेषण", "વિશ્લેષણ", "The sales analysis showed strong festive demand.", "review, examination", "analyze, insight", "business"),
        SeedWord("Approve", "/əˈpruːv/", "verb", "To officially accept a plan or request.", "मंज़ूरी देना", "મંજૂરી આપવી", "My manager approved the travel budget today.", "authorize, endorse", "approval, consent", "business"),
        SeedWord("Asset", "/ˈæset/", "noun", "A valuable skill, item, or resource.", "संपत्ति / पूँजी", "મૂડી / સંપત્તિ", "Strong communication is a major career asset.", "strength, resource", "valuable, advantage", "business"),
        SeedWord("Benchmark", "/ˈbentʃmɑːk/", "noun", "A standard used to measure performance.", "मानक", "માપદંડ", "We compare response times against industry benchmarks.", "standard, yardstick", "measure, target", "business"),
        SeedWord("Benefit", "/ˈbenɪfɪt/", "noun", "An advantage gained from something.", "लाभ", "ફાયદો", "Explain the main customer benefit clearly.", "advantage, gain", "beneficial, value", "business"),
        SeedWord("Budget", "/ˈbʌdʒɪt/", "noun", "A plan for how money will be spent.", "बजट", "બજેટ", "We completed the campaign within budget.", "spending plan, funds", "cost, financial", "business"),
        SeedWord("Capacity", "/kəˈpæsəti/", "noun", "The maximum amount someone or a system can handle.", "क्षमता", "ક્ષમતા", "Does the team have capacity for another project?", "capability, limit", "capable, bandwidth", "business"),
        SeedWord("Client", "/ˈklaɪənt/", "noun", "A customer who uses professional services.", "ग्राहक / क्लाइंट", "ગ્રાહક / ક્લાયન્ટ", "We send weekly updates to every client.", "customer, buyer", "account, service", "business"),
        SeedWord("Collaborate", "/kəˈlæbəreɪt/", "verb", "To work jointly with others toward a goal.", "मिलकर काम करना", "સાથે મળીને કામ કરવું", "Sales and support teams collaborate closely.", "cooperate, partner", "collaboration, team", "business"),
        SeedWord("Commit", "/kəˈmɪt/", "verb", "To promise seriously to do something.", "प्रतिबद्ध होना", "પ્રતિબદ્ધ થવું", "Only commit to deadlines you can keep.", "pledge, dedicate", "commitment, promise", "business"),
        SeedWord("Competitive", "/kəmˈpetətɪv/", "adj", "As good as or better than others in a market.", "प्रतिस्पर्धी", "સ્પર્ધાત્મક", "We offer competitive pricing and fast support.", "strong, market-ready", "compete, edge", "business"),
        SeedWord("Compliance", "/kəmˈplaɪəns/", "noun", "Following rules, laws, or standards.", "अनुपालन", "નિયમોનું પાલન", "Data privacy compliance builds user trust.", "adherence, conformity", "comply, policy", "business"),
        SeedWord("Concise", "/kənˈsaɪs/", "adj", "Short, clear, and without extra words.", "संक्षिप्त और स्पष्ट", "ટૂંકું અને સ્પષ્ટ", "Write concise emails that respect readers' time.", "brief, succinct", "concisely, crisp", "business"),
        SeedWord("Consensus", "/kənˈsensəs/", "noun", "General agreement among a group.", "सर्वसम्मति", "સર્વસંમતિ", "The committee reached a consensus on pricing.", "agreement, accord", "unanimous, align", "business"),
        SeedWord("Contract", "/ˈkɒntrækt/", "noun", "A formal written legal agreement.", "अनुबंध", "કરાર", "Read every clause before signing a contract.", "agreement, deal", "terms, legal", "business"),
        SeedWord("Cost-effective", "/ˌkɒst ɪˈfektɪv/", "adj", "Giving good value for the money spent.", "किफ़ायती और असरदार", "ઓછા ખર્ચે અસરકારક", "Online training is a cost-effective solution.", "economical, efficient", "value, budget", "business"),
        SeedWord("Deadline", "/ˈdedlaɪn/", "noun", "The latest time by which work must finish.", "अंतिम समयसीमा", "અંતિમ સમયમર્યાદા", "We submitted the proposal before the deadline.", "due date, cutoff", "timely, schedule", "business"),
        SeedWord("Deliverable", "/dɪˈlɪvərəbəl/", "noun", "A finished item or result promised to a client.", "सौंपा जाने वाला कार्य", "સોંપવાનું પરિણામ", "Each weekly deliverable is tracked in the sheet.", "output, milestone", "deliver, result", "business"),
        SeedWord("Demand", "/dɪˈmɑːnd/", "noun", "Customer desire and need for a product.", "माँग", "માંગ", "There is high demand for fluent communicators.", "need, market pull", "supply, trend", "business"),
        SeedWord("Efficient", "/ɪˈfɪʃənt/", "adj", "Working well without wasting time or effort.", "कुशल", "કાર્યક્ષમ", "Templates make daily replies much more efficient.", "productive, streamlined", "efficiency, fast", "business"),
        SeedWord("Estimate", "/ˈestɪmeɪt/", "verb", "To roughly calculate cost, time, or quantity.", "अनुमान लगाना", "અંદાજ લગાવવો", "Can you estimate how long testing will take?", "project, gauge", "estimation, rough", "business"),
        SeedWord("Evaluate", "/ɪˈvæljueɪt/", "verb", "To judge quality, value, or results carefully.", "मूल्यांकन करना", "મૂલ્યાંકન કરવું", "Let us evaluate both vendors objectively.", "assess, review", "evaluation, audit", "business"),
        SeedWord("Execute", "/ˈeksɪkjuːt/", "verb", "To carry out a plan or task.", "क्रियान्वित करना", "અમલમાં મૂકવું", "Good ideas matter only when we execute them.", "implement, perform", "execution, action", "business"),
        SeedWord("Expand", "/ɪkˈspænd/", "verb", "To grow larger or enter new areas.", "विस्तार करना", "વિસ્તાર કરવો", "The company plans to expand into Gujarat next year.", "grow, scale", "expansion, growth", "business"),
        SeedWord("Expense", "/ɪkˈspens/", "noun", "Money spent on doing something.", "खर्च", "ખર્ચ", "Track every travel expense with receipts.", "cost, outlay", "budget, spend", "business"),
        SeedWord("Feedback", "/ˈfiːdbæk/", "noun", "Helpful comments about performance or quality.", "प्रतिक्रिया", "પ્રતિસાદ", "Customer feedback shapes our product updates.", "review, input", "improve, response", "business"),
        SeedWord("Forecast", "/ˈfɔːkɑːst/", "noun", "A prediction of future sales or trends.", "पूर्वानुमान", "પૂર્વાનુમાન", "The Q4 forecast looks encouraging.", "projection, outlook", "predict, trend", "business"),
        SeedWord("Goal", "/ɡəʊl/", "noun", "A target you aim to achieve.", "लक्ष्य", "ધ્યેય", "Set a realistic daily learning goal.", "target, objective", "aim, milestone", "business"),
        SeedWord("Growth", "/ɡrəʊθ/", "noun", "Increase in size, skill, or business value.", "विकास / वृद्धि", "વૃદ્ધિ / વિકાસ", "Continuous learning drives career growth.", "expansion, progress", "grow, upward", "business"),
        SeedWord("Impact", "/ˈɪmpækt/", "noun", "A strong effect or influence.", "प्रभाव", "પ્રભાવ", "Focus on tasks with the highest customer impact.", "effect, influence", "impactful, result", "business"),
        SeedWord("Implement", "/ˈɪmplɪment/", "verb", "To put a decision or plan into practice.", "लागू करना", "અમલ કરવો", "We will implement the new checklist Monday.", "apply, deploy", "implementation, action", "business"),
        SeedWord("Incentive", "/ɪnˈsentɪv/", "noun", "Something that motivates better performance.", "प्रोत्साहन", "પ્રોત્સાહન", "Monthly bonuses serve as a sales incentive.", "reward, motivation", "motivate, bonus", "business"),
        SeedWord("Initiative", "/ɪˈnɪʃətɪv/", "noun", "Taking action independently without being asked.", "पहल", "પહેલ", "Managers value employees who show initiative.", "drive, enterprise", "proactive, lead", "business"),
        SeedWord("Insight", "/ˈɪnsaɪt/", "noun", "A clear, deep understanding of a situation.", "गहरी समझ", "ઊંડી સમજ", "Her user research provided valuable insights.", "understanding, takeaway", "insightful, analysis", "business"),
        SeedWord("Invoice", "/ˈɪnvɔɪs/", "noun", "An itemized bill requesting payment.", "बिल / चालान", "બિલ / ઈન્વોઈસ", "Please share the updated invoice by Friday.", "bill, statement", "billing, payment", "business"),
        SeedWord("Launch", "/lɔːntʃ/", "verb", "To introduce a new product or service.", "शुरू करना / लॉन्च करना", "શરૂ કરવું / લોન્ચ કરવું", "We plan to launch the mobile feature in July.", "release, roll out", "debut, rollout", "business"),
        SeedWord("Margin", "/ˈmɑːdʒɪn/", "noun", "The difference between cost and selling price.", "मुनाफा अंतर", "નફાનો ગાળો", "Higher efficiency improved our profit margin.", "profit gap, buffer", "revenue, cost", "business"),
        SeedWord("Milestone", "/ˈmaɪlstəʊn/", "noun", "An important stage or checkpoint in a project.", "मील का पत्थर / पड़ाव", "મહત્વનો તબક્કો", "Completing testing is a major project milestone.", "checkpoint, stage", "progress, goal", "business"),
        SeedWord("Negotiate", "/nɪˈɡəʊʃieɪt/", "verb", "To discuss terms to reach a fair agreement.", "बातचीत करना / मोलभाव करना", "વાટાઘાટ કરવી", "Learn to negotiate terms politely and calmly.", "bargain, confer", "negotiation, deal", "business"),
        SeedWord("Objective", "/əbˈdʒektɪv/", "noun", "A clear specific result you aim to reach.", "उद्देश्य", "હેતુ", "Our primary objective is faster customer resolution.", "goal, aim", "target, focus", "business"),
        SeedWord("Outcome", "/ˈaʊtkʌm/", "noun", "The final result of an activity.", "परिणाम", "પરિણામ", "Focus on customer outcomes rather than hours.", "result, consequence", "output, impact", "business"),
        SeedWord("Partnership", "/ˈpɑːtnəʃɪp/", "noun", "A cooperative relationship between groups.", "साझेदारी", "ભાગીદારી", "The partnership expanded our regional reach.", "alliance, collaboration", "partner, joint", "business"),
        SeedWord("Pitch", "/pɪtʃ/", "noun", "A short persuasive presentation of an idea.", "प्रस्तुति / पिच", "રજૂઆત / પિચ", "Keep your product pitch under two minutes.", "proposal, presentation", "persuade, present", "business"),
        SeedWord("Policy", "/ˈpɒlɪsi/", "noun", "An official rule or guideline of an organization.", "नीति", "નીતિ", "Always check the refund policy before promising.", "rule, guideline", "procedure, standard", "business"),
        SeedWord("Priority", "/praɪˈɒrəti/", "noun", "Something treated as more important than others.", "प्राथमिकता", "પ્રાથમિકતા", "Customer safety is always our top priority.", "main focus, urgency", "prioritize, urgent", "business"),
        SeedWord("Productivity", "/ˌprɒdʌkˈtɪvəti/", "noun", "The rate at which useful work is completed.", "उत्पादकता", "ઉત્પાદકતા", "Fewer unnecessary meetings boost productivity.", "output, efficiency", "productive, effective", "business"),
        SeedWord("Profitable", "/ˈprɒfɪtəbəl/", "adj", "Generating financial gain after costs.", "लाभदायक", "નફાકારક", "Repeat customers make the business profitable.", "lucrative, rewarding", "profit, revenue", "business"),
        SeedWord("Proposal", "/prəˈpəʊzəl/", "noun", "A formal written plan offered for approval.", "प्रस्ताव", "દરખાસ્ત", "We sent a clear proposal to the client.", "offer, plan", "propose, pitch", "business"),
        SeedWord("Prospect", "/ˈprɒspekt/", "noun", "A potential customer or future opportunity.", "संभावित ग्राहक", "સંભવિત ગ્રાહક", "Follow up warmly with every interested prospect.", "lead, potential buyer", "opportunity, sales", "business"),
        SeedWord("Quality", "/ˈkwɒləti/", "noun", "How good or reliable something is.", "गुणवत्ता", "ગુણવત્તા", "Never rush a report at the cost of quality.", "standard, excellence", "reliable, accurate", "business"),
        SeedWord("Revenue", "/ˈrevənjuː/", "noun", "Total income earned from sales or services.", "राजस्व / आय", "આવક", "Subscription renewals stabilized monthly revenue.", "income, earnings", "sales, profit", "business"),
        SeedWord("Risk", "/rɪsk/", "noun", "The possibility that something bad might happen.", "जोख़िम", "જોખમ", "Testing early reduces launch risk.", "hazard, uncertainty", "mitigate, safe", "business"),
        SeedWord("Scale", "/skeɪl/", "verb", "To grow or expand smoothly to larger demand.", "बड़े स्तर पर बढ़ाना", "મોટા પાયે વધારવું", "Clear processes help a small team scale.", "expand, grow", "scalable, growth", "business"),
        SeedWord("Stakeholder", "/ˈsteɪkhəʊldər/", "noun", "Anyone affected by or interested in a project.", "हितधारक", "હિતધારક", "Keep key stakeholders updated every Friday.", "partner, participant", "team, client", "business"),
        SeedWord("Strategy", "/ˈstrætədʒi/", "noun", "A long-term plan to achieve major goals.", "रणनीति", "વ્યૂહરચના", "Our strategy focuses on mobile-first learners.", "plan, roadmap", "strategic, goal", "business"),
        SeedWord("Target", "/ˈtɑːɡɪt/", "noun", "A specific measurable goal to reach.", "लक्ष्य", "લક્ષ્ય", "We achieved 100% of our monthly target.", "goal, quota", "aim, milestone", "business"),

        // INTERVIEW ENGLISH (30 here, 30 in Part 2)
        SeedWord("Accomplishment", "/əˈkʌmplɪʃmənt/", "noun", "Something impressive achieved through effort.", "उपलब्धि", "સિદ્ધિ", "Reducing errors by 30% was my top accomplishment.", "achievement, success", "accomplish, milestone", "interview"),
        SeedWord("Accountable", "/əˈkaʊntəbəl/", "adj", "Willing to take responsibility for results.", "जवाबदेह", "જવાબદાર", "I remain accountable for every task I accept.", "responsible, answerable", "accountability, ownership", "interview"),
        SeedWord("Adaptable", "/əˈdæptəbəl/", "adj", "Able to adjust easily to new situations.", "अनुकूलनशील", "અનુકૂળ થઈ શકનાર", "Working with diverse clients made me adaptable.", "flexible, versatile", "adapt, adjust", "interview"),
        SeedWord("Ambitious", "/æmˈbɪʃəs/", "adj", "Having a strong desire to achieve success.", "महत्वाकांक्षी", "મહત્વાકાંક્ષી", "I am ambitious about mastering team leadership.", "driven, aspiring", "ambition, goal", "interview"),
        SeedWord("Analytical", "/ˌænəˈlɪtɪkəl/", "adj", "Using logical thinking to examine information.", "विश्लेषणात्मक", "વિશ્લેષણાત્મક", "My analytical approach helps spot errors quickly.", "logical, systematic", "analyze, data", "interview"),
        SeedWord("Articulate", "/ɑːˈtɪkjələt/", "adj", "Able to express thoughts clearly in speech.", "स्पष्ट वक्ता", "સ્પષ્ટ વક્તા", "Practising aloud makes you more articulate.", "eloquent, clear", "articulation, fluent", "interview"),
        SeedWord("Aspire", "/əˈspaɪər/", "verb", "To hope and work toward achieving something high.", "आकांक्षा रखना", "આકાંક્ષા રાખવી", "I aspire to lead a customer success team.", "aim, strive", "aspiration, goal", "interview"),
        SeedWord("Background", "/ˈbækɡraʊnd/", "noun", "Your past education, training, and experience.", "पृष्ठभूमि", "પૃષ્ઠભૂમિ", "Let me briefly share my academic background.", "history, experience", "qualification, profile", "interview"),
        SeedWord("Candidate", "/ˈkændɪdət/", "noun", "A person applying for a job or role.", "उम्मीदवार", "ઉમેદવાર", "Strong candidates prepare real examples.", "applicant, contender", "interview, role", "interview"),
        SeedWord("Capability", "/ˌkeɪpəˈbɪləti/", "noun", "The power or skill to do something well.", "क्षमता / योग्यता", "ક્ષમતા / લાયકાત", "This internship expanded my problem-solving capability.", "ability, competence", "capable, skill", "interview"),
        SeedWord("Career", "/kəˈrɪər/", "noun", "Your long-term professional journey.", "करियर / पेशा", "કારકિર્દી", "I want to build a stable career in operations.", "profession, vocation", "growth, role", "interview"),
        SeedWord("Certification", "/ˌsɜːtɪfɪˈkeɪʃən/", "noun", "An official credential showing completed training.", "प्रमाणपत्र", "પ્રમાણપત્ર", "I earned an Excel certification last month.", "credential, diploma", "certify, course", "interview"),
        SeedWord("Challenge", "/ˈtʃælɪndʒ/", "noun", "A difficult task that tests your ability.", "चुनौती", "પડકાર", "Handling peak season rush was a great challenge.", "test, hurdle", "challenging, overcome", "interview"),
        SeedWord("Commitment", "/kəˈmɪtmənt/", "noun", "A firm dedication to your work or promise.", "प्रतिबद्धता", "પ્રતિબદ્ધતા", "My attendance record reflects my commitment.", "dedication, loyalty", "commit, reliable", "interview"),
        SeedWord("Competence", "/ˈkɒmpɪtəns/", "noun", "The ability to do a job properly.", "दक्षता", "નિપુણતા", "Demonstrate your competence through examples.", "skill, proficiency", "competent, capable", "interview"),
        SeedWord("Composure", "/kəmˈpəʊʒər/", "noun", "Calmness of mind and manner under stress.", "धैर्य / संयम", "સંયમ / શાંતિ", "He answered tricky HR questions with composure.", "calmness, poise", "calm, steady", "interview"),
        SeedWord("Confident", "/ˈkɒnfɪdənt/", "adj", "Sure of your abilities without being arrogant.", "आत्मविश्वासी", "આત્મવિશ્વાસી", "Speak at a steady pace to sound confident.", "assured, poised", "confidence, calm", "interview"),
        SeedWord("Contribute", "/kənˈtrɪbjuːt/", "verb", "To give effort or ideas to achieve a result.", "योगदान देना", "યોગદાન આપવું", "I am eager to contribute from my first week.", "add, support", "contribution, value", "interview"),
        SeedWord("Coordinate", "/kəʊˈɔːdɪneɪt/", "verb", "To organize people or tasks smoothly together.", "समन्वय करना", "સંકલન કરવું", "I coordinated schedules for twelve volunteers.", "organize, align", "coordination, team", "interview"),
        SeedWord("Credential", "/krɪˈdenʃəl/", "noun", "A qualification or proof of ability.", "योग्यता प्रमाण", "લાયકાત પ્રમાણ", "Keep your academic credentials neatly organized.", "qualification, certificate", "degree, record", "interview"),
        SeedWord("Dedicated", "/ˈdedɪkeɪtɪd/", "adj", "Giving full energy and time to something.", "समर्पित", "સમર્પિત", "I am a dedicated learner who welcomes feedback.", "committed, devoted", "dedication, loyal", "interview"),
        SeedWord("Demonstrate", "/ˈdemənstreɪt/", "verb", "To clearly show a skill through action.", "प्रदर्शित करना", "દર્શાવવું", "Stories demonstrate your teamwork better than claims.", "show, prove", "demonstration, example", "interview"),
        SeedWord("Detail-oriented", "/ˈdiːteɪl ˌɔːrientɪd/", "adj", "Paying close attention to accuracy and small parts.", "बारीकी से ध्यान देने वाला", "ઝીણવટભર્યું ધ્યાન આપનાર", "Being detail-oriented prevents billing mistakes.", "thorough, meticulous", "accurate, careful", "interview"),
        SeedWord("Discipline", "/ˈdɪsəplɪn/", "noun", "Consistent self-control and good work habits.", "अनुशासन", "શિસ્ત", "Daily practice requires simple self-discipline.", "self-control, rigor", "disciplined, steady", "interview"),
        SeedWord("Domain", "/dəʊˈmeɪn/", "noun", "A specific area of knowledge or industry.", "कार्यक्षेत्र", "ક્ષેત્ર", "I want to deepen my expertise in the fintech domain.", "field, sector", "industry, area", "interview"),
        SeedWord("Enthusiasm", "/ɪnˈθjuːziæzəm/", "noun", "Strong excitement and positive energy.", "उत्साह", "ઉત્સાહ", "Show genuine enthusiasm for learning the role.", "passion, energy", "enthusiastic, eager", "interview"),
        SeedWord("Experience", "/ɪkˈspɪəriəns/", "noun", "Knowledge and skill gained by doing work.", "अनुभव", "અનુભવ", "Even internship experience counts in interviews.", "practice, exposure", "experienced, hands-on", "interview"),
        SeedWord("Expertise", "/ˌekspɜːˈtiːz/", "noun", "High level of skill in a particular area.", "विशेषज्ञता", "નિપુણતા", "She built expertise in customer onboarding.", "mastery, proficiency", "expert, skilled", "interview"),
        SeedWord("Fresher", "/ˈfreʃər/", "noun", "A recent graduate starting their first job.", "नया स्नातक / फ्रेशर", "નવો સ્નાतक / ફ્રેશર", "As a fresher, highlight internships and projects.", "entry-level graduate", "beginner, graduate", "interview"),
        SeedWord("Highlight", "/ˈhaɪlaɪt/", "verb", "To emphasize an important point or strength.", "प्रमुखता से दिखाना", "મુખ્યત્વે દર્શાવવું", "Highlight two relevant achievements in your intro.", "emphasize, spotlight", "focus, showcase", "interview")
    )
}
