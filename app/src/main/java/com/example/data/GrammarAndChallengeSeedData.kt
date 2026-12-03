package com.example.data

import com.example.database.ChallengeDayEntity
import com.example.database.GrammarLessonEntity
import com.example.database.GrammarQuizEntity
import com.example.models.QuizFormat
import com.example.models.RoleplayScenario
import com.example.models.RoleplayStep

object GrammarAndChallengeSeedData {

    fun getGrammarLessons(): List<GrammarLessonEntity> = listOf(
        GrammarLessonEntity(
            id = "gram_tenses",
            topicTitle = "Everyday Tenses (Present, Past & Future)",
            summaryEnglish = "Choose the right verb tense so listeners immediately know when an action happened.",
            summaryHindi = "सही काल (Tense) चुनें ताकि सुनने वाले को तुरंत पता चले कि काम कब हुआ।",
            summaryGujarati = "યોગ્ય કાળ (Tense) પસંદ કરો જેથી સાંભળનારને તરત સમજાય કે ક્રિયા ક્યારે થઈ.",
            keyRule = "Daily habits -> Simple Present ('I work'). Finished past -> Simple Past ('I worked'). Planned future -> 'I am going to work' / 'I will work'.",
            correctExample = "Yesterday I attended a meeting, today I practise English, and tomorrow I will present.",
            commonMistake = "Avoid: 'Yesterday I go to office.' -> Say: 'Yesterday I went to the office.'"
        ),
        GrammarLessonEntity(
            id = "gram_helping",
            topicTitle = "Helping Verbs (Is, Am, Are, Do, Does, Have)",
            summaryEnglish = "Helping verbs complete questions, negatives, and continuous actions cleanly.",
            summaryHindi = "सहायक क्रियाएँ (Helping Verbs) प्रश्न बनाने और नकारात्मक वाक्य बोलने में मदद करती हैं।",
            summaryGujarati = "સહાયક ક્રિયાપદો પ્રશ્નો અને નકારાત્મક વાક્યોને સાચા બનાવવામાં મદદ કરે છે.",
            keyRule = "Use 'Do' with I/you/we/they and 'Does' with he/she/it. After 'does/did', always use the base verb!",
            correctExample = "Does she work in Mumbai? Yes, she works in the finance team.",
            commonMistake = "Avoid: 'Does she works here?' -> Say: 'Does she work here?'"
        ),
        GrammarLessonEntity(
            id = "gram_articles",
            topicTitle = "Articles (A, An, The)",
            summaryEnglish = "Use 'a/an' for general singular nouns and 'the' for specific known items.",
            summaryHindi = "सामान्य एकवचन संज्ञा के लिए 'a/an' और किसी खास चीज़ के लिए 'the' का उपयोग करें।",
            summaryGujarati = "સામાન્ય એકવચન નામ માટે 'a/an' અને ચોક્કસ જાણીતી વસ્તુ માટે 'the' વાપરો.",
            keyRule = "Use 'an' before vowel SOUNDS ('an hour', 'an MBA', 'an honest answer') and 'a' before consonant sounds ('a university', 'a report').",
            correctExample = "I have an interview in an hour at the main office.",
            commonMistake = "Avoid: 'He is a honest person.' -> Say: 'He is an honest person.'"
        ),
        GrammarLessonEntity(
            id = "gram_prepositions",
            topicTitle = "Prepositions of Time & Place (In, On, At)",
            summaryEnglish = "Time and location prepositions follow simple size/precision patterns.",
            summaryHindi = "समय और स्थान के लिए In, On, At का उपयोग निश्चित नियमों से होता है।",
            summaryGujarati = "સમય અને સ્થળ માટે In, On, At નો ઉપયોગ સરળ નિયમો મુજબ થાય છે.",
            keyRule = "AT = exact clock/point ('at 9 AM', 'at reception'). ON = days/dates/surfaces ('on Monday', 'on 15 May'). IN = months/years/cities ('in June', 'in Pune').",
            correctExample = "Our meeting is on Friday at 10:30 AM in Conference Room B.",
            commonMistake = "Avoid: 'I will meet you in Monday.' -> Say: 'I will meet you on Monday.'"
        ),
        GrammarLessonEntity(
            id = "gram_structure",
            topicTitle = "Clear Sentence Structure",
            summaryEnglish = "Keep spoken English easy to follow with Subject + Verb + Object + Time/Place.",
            summaryHindi = "वाक्य को आसान बनाने के लिए Subject + Verb + Object क्रम अपनाएँ।",
            summaryGujarati = "વાક્ય સ્પષ્ટ બનાવવા માટે કર્તા + ક્રિયાપદ + કર્મ ક્રમ અપનાવો.",
            keyRule = "Put the doer first, action second, receiver third, and time/place at the end.",
            correctExample = "Our team shared the weekly summary with the client yesterday.",
            commonMistake = "Avoid: 'Yesterday shared our team summary.' -> Say: 'Our team shared the summary yesterday.'"
        ),
        GrammarLessonEntity(
            id = "gram_voice",
            topicTitle = "Active vs. Passive Voice",
            summaryEnglish = "Active voice sounds direct and confident; passive voice highlights the result or object.",
            summaryHindi = "Active Voice सीधा और आत्मविश्वासपूर्ण लगता है; Passive Voice परिणाम पर ज़ोर देता है।",
            summaryGujarati = "Active Voice સીધું અને આત્મવિશ્વાસપૂર્ણ લાગે છે; Passive Voice પરિણામ પર ભાર મૂકે છે.",
            keyRule = "In interviews, prefer Active Voice ('I led the project') over Passive ('The project was led by me') to sound proactive.",
            correctExample = "Active: I resolved fifteen customer tickets today. Passive: Fifteen tickets were resolved.",
            commonMistake = "Avoid overusing passive voice when describing your own achievements."
        ),
        GrammarLessonEntity(
            id = "gram_modals",
            topicTitle = "Polite Modal Verbs (Can, Could, Would, May, Should)",
            summaryEnglish = "Modals adjust your tone from direct to extra polite in workplaces.",
            summaryHindi = "Modal Verbs ऑफिस में आपकी भाषा को विनम्र और सम्मानजनक बनाते हैं।",
            summaryGujarati = "Modal Verbs ઓફિસમાં તમારી ભાષાને નમ્ર અને આદરપૂર્ણ બનાવે છે.",
            keyRule = "'Could you...' and 'Would you...' are softer and more professional than 'Can you...' or commands.",
            correctExample = "Could you please review this draft? I would appreciate your feedback.",
            commonMistake = "Avoid: 'You must send it fast.' -> Say: 'Could you please send it by 4 PM?'"
        ),
        GrammarLessonEntity(
            id = "gram_questions",
            topicTitle = "Question Formation",
            summaryEnglish = "Place the helping verb before the subject when forming direct questions.",
            summaryHindi = "सीधा प्रश्न बनाते समय सहायक क्रिया को कर्ता (Subject) से पहले रखें।",
            summaryGujarati = "સીધો પ્રશ્ન બનાવતી વખતે સહાયક ક્રિયાપદને કર્તાની પહેલા મૂકો.",
            keyRule = "Wh-word + Helping Verb + Subject + Main Verb: 'Where do you work?' NOT 'Where you work?'.",
            correctExample = "When does the next training batch begin?",
            commonMistake = "Avoid: 'Why you are late?' -> Say: 'Why are you late?'"
        ),
        GrammarLessonEntity(
            id = "gram_mistakes",
            topicTitle = "Common Indian English Speaking Fixes",
            summaryEnglish = "Quickly polish everyday phrases that often slip into workplace English.",
            summaryHindi = "रोज़ाना बोलचाल में होने वाली कुछ सामान्य गलतियों को आसानी से सुधारें।",
            summaryGujarati = "રોજિંદી બોલચાલમાં થતી સામાન્ય ભૂલોને સરળતાથી સુધારો.",
            keyRule = "Say 'I am Priya' (not 'Myself Priya'), 'reply to' (not 'revert back'), and 'did not know' (not 'didn't knew').",
            correctExample = "I did not receive the email yet. Please reply when convenient.",
            commonMistake = "Avoid: 'Please revert back fast' & 'I didn't knew'."
        )
    )

    fun getGrammarQuizzes(): List<GrammarQuizEntity> = listOf(
        GrammarQuizEntity("gq_1", "gram_tenses", QuizFormat.MULTIPLE_CHOICE.name,
            "Choose the correct sentence for yesterday's action:",
            "Yesterday I submit the report.", "Yesterday I submitted the report.",
            "Yesterday I submitting the report.", "Yesterday I am submit the report.",
            "Yesterday I submitted the report.", "'Yesterday' requires simple past tense ('submitted')."),
        GrammarQuizEntity("gq_2", "gram_tenses", QuizFormat.FILL_BLANK.name,
            "Every morning, Priya ___ her emails at 9 AM.",
            "checks", "checked", "checking", "check",
            "checks", "With 'Priya' (singular third person) in daily routine, add -s: 'checks'."),
        GrammarQuizEntity("gq_3", "gram_helping", QuizFormat.CORRECT_MISTAKE.name,
            "Fix the mistake: 'Does he works in Bengaluru?'",
            "Does he working in Bengaluru?", "Do he works in Bengaluru?",
            "Does he work in Bengaluru?", "Is he work in Bengaluru?",
            "Does he work in Bengaluru?", "After 'Does', always use the base verb 'work' without -s."),
        GrammarQuizEntity("gq_4", "gram_helping", QuizFormat.FILL_BLANK.name,
            "___ you attend yesterday's client call?",
            "Did", "Does", "Was", "Have",
            "Did", "Use 'Did' + base verb ('attend') for simple past questions."),
        GrammarQuizEntity("gq_5", "gram_articles", QuizFormat.FILL_BLANK.name,
            "Wait here for ___ hour; the manager will arrive soon.",
            "an", "a", "the", "no article",
            "an", "'Hour' starts with a silent 'h' and a vowel sound, so use 'an'."),
        GrammarQuizEntity("gq_6", "gram_articles", QuizFormat.MULTIPLE_CHOICE.name,
            "Select the sentence with correct articles:",
            "She is an MBA graduate from a university in Pune.",
            "She is a MBA graduate from an university in Pune.",
            "She is the MBA graduate from an university in Pune.",
            "She is MBA graduate from university in Pune.",
            "She is an MBA graduate from a university in Pune.", "'MBA' sounds like 'em-bee-ay' (vowel -> an); 'university' starts with 'yu' sound (consonant -> a)."),
        GrammarQuizEntity("gq_7", "gram_prepositions", QuizFormat.FILL_BLANK.name,
            "Let us meet ___ Monday ___ 11:00 AM.",
            "on / at", "in / on", "at / in", "in / at",
            "on / at", "Use 'on' for days ('on Monday') and 'at' for clock time ('at 11:00 AM')."),
        GrammarQuizEntity("gq_8", "gram_prepositions", QuizFormat.BEST_RESPONSE.name,
            "Which phrase is accurate for a city and month?",
            "I joined on Mumbai at March.", "I joined in Mumbai in March.",
            "I joined at Mumbai on March.", "I joined in Mumbai on March.",
            "I joined in Mumbai in March.", "Use 'in' for both cities and months."),
        GrammarQuizEntity("gq_9", "gram_structure", QuizFormat.ARRANGE_SENTENCE.name,
            "Arrange into a natural sentence: [prepared / I / the slides / carefully]",
            "I carefully the slides prepared.", "Carefully the slides I prepared.",
            "I prepared the slides carefully.", "Prepared I the slides carefully.",
            "I prepared the slides carefully.", "Follow Subject (I) + Verb (prepared) + Object (the slides) + Manner (carefully)."),
        GrammarQuizEntity("gq_10", "gram_structure", QuizFormat.ARRANGE_SENTENCE.name,
            "Arrange: [every morning / practises / speaking / Aarav]",
            "Aarav practises speaking every morning.", "Every morning speaking practises Aarav.",
            "Speaking Aarav practises every morning.", "Practises Aarav speaking every morning.",
            "Aarav practises speaking every morning.", "Subject first, then verb, object, and time phrase at the end."),
        GrammarQuizEntity("gq_11", "gram_voice", QuizFormat.BEST_RESPONSE.name,
            "Which sounds stronger in a job interview?",
            "The client issue was solved by me.", "I solved the client issue within twenty minutes.",
            "By me solving happened.", "Client issue got solved somehow.",
            "I solved the client issue within twenty minutes.", "Active voice clearly shows your personal ownership and speed."),
        GrammarQuizEntity("gq_12", "gram_modals", QuizFormat.BEST_RESPONSE.name,
            "Choose the politest workplace request:",
            "Send the file now.", "Could you please share the file by 5 PM?",
            "Give me file fast.", "You should send file right now.",
            "Could you please share the file by 5 PM?", "'Could you please...' is courteous and sets a clear expectation."),
        GrammarQuizEntity("gq_13", "gram_questions", QuizFormat.CORRECT_MISTAKE.name,
            "Fix the question: 'Where you are going?'",
            "Where are you going?", "Where you going?",
            "Where is you going?", "Going where you are?",
            "Where are you going?", "Place 'are' before the subject 'you' in questions."),
        GrammarQuizEntity("gq_14", "gram_mistakes", QuizFormat.CORRECT_MISTAKE.name,
            "Fix the sentence: 'I didn't knew about the change.'",
            "I didn't knowing about the change.", "I didn't know about the change.",
            "I not knew about the change.", "I didn't known about the change.",
            "I didn't know about the change.", "Always use the base verb ('know') after 'didn't'."),
        GrammarQuizEntity("gq_15", "gram_mistakes", QuizFormat.BEST_RESPONSE.name,
            "Choose the best email closing:",
            "Kindly do the needful and revert back.", "Please let me know your thoughts by tomorrow.",
            "Reply fast immediately.", "Myself waiting for reply.",
            "Please let me know your thoughts by tomorrow.", "Modern business English prefers clear, direct, polite phrasing.")
    )

    fun getChallengeDays(): List<ChallengeDayEntity> {
        val topics = listOf(
            Triple("Confident Greetings", "Good morning! It is great to connect with you today.", "Courteous"),
            Triple("Crisp Introduction", "Hello, I am Rohan, a recent graduate passionate about customer success.", "Articulate"),
            Triple("Daily Routine Clarity", "I review my top three priorities every morning before checking messages.", "Prioritize"),
            Triple("Polite Requests", "Could you please share the updated schedule when you have a moment?", "Convenient"),
            Triple("Active Listening", "Just to make sure I understood correctly, you need the draft by Friday?", "Clarify"),
            Triple("Telephone Confidence", "Hello, this is Meera speaking. May I speak with Mr. Patel, please?", "Prompt"),
            Triple("Weekend Small Talk", "It feels much cooler today! How was your weekend?", "Rapport"),
            Triple("Talking About Yesterday", "Yesterday I completed my practice module and noted five useful phrases.", "Accomplish"),
            Triple("Future Intentions", "I am going to practise spoken English for ten minutes every evening.", "Commit"),
            Triple("Handling Delays Calmly", "I apologize for the delay; let us start right away.", "Composure"),
            Triple("Elevator Pitch", "I combine analytical accuracy with clear, empathetic communication.", "Concise"),
            Triple("Explaining Strengths", "One of my key strengths is staying organized under tight deadlines.", "Dependable"),
            Triple("Framing Weaknesses", "I used to hesitate in meetings, so I now prepare two points beforehand.", "Resilience"),
            Triple("Office Status Update", "Yesterday I finished testing, and today I am preparing the handover notes.", "Milestone"),
            Triple("Asking for Help", "Whenever you have five minutes, could you walk me through this step?", "Collaborate"),
            Triple("Meeting Opinions", "If I may add a point here, splitting this into two steps saves time.", "Align"),
            Triple("Respectful Disagreement", "I see your point; however, piloting with one group first reduces risk.", "Diplomatic"),
            Triple("Customer Empathy", "I understand your frustration, and I will help resolve this right away.", "Empathy"),
            Triple("Positive Alternatives", "That option is out of stock, though we have the navy edition ready.", "Alternative"),
            Triple("Value Over Price", "Let us look at the long-term savings and support included in this plan.", "Benefit"),
            Triple("Email Precision", "I am writing to confirm our Thursday meeting at 11:00 AM.", "Confirm"),
            Triple("Gentle Follow-Up", "Just following up gently on the proposal we shared on Tuesday.", "Follow-up"),
            Triple("Leave Request", "I would like to request casual leave on Friday with full task handover.", "Handover"),
            Triple("STAR Story Practice", "When orders spiked, I built a checklist that cut errors by half.", "Outcome"),
            Triple("Salary Flexibility", "I am open to a fair package aligned with industry standards and role scope.", "Benchmark"),
            Triple("Presentation Opening", "Today we will cover three simple ways to improve response speed.", "Signpost"),
            Triple("Pacing & Pauses", "Pausing briefly between thoughts makes every sentence sound clearer.", "Poise"),
            Triple("Handling Tough Q&A", "That is a great question; let me verify the exact figure and follow up.", "Credibility"),
            Triple("Team Appreciation", "Thank you for staying flexible and helping us finish ahead of schedule.", "Gratitude"),
            Triple("30-Day Fluency Pledge", "Small daily practice creates confident English for work and life.", "Perseverance")
        )

        val badges = listOf(
            "Day 1 Starter", "Warm Speaker", "Routine Builder", "Polite Pro", "Active Listener",
            "Call Ready", "Rapport Spark", "Past Tense Ace", "Planner Badge", "Calm Communicator",
            "Pitch Star", "Strength Finder", "Growth Mindset", "Stand-up Pro", "Team Helper",
            "Meeting Voice", "Tactful Thinker", "Empathy Hero", "Solution Seeker", "Value Speaker",
            "Inbox Crisp", "Follow-Up Ace", "Leave Pro", "STAR Storyteller", "Smart Negotiator",
            "Stage Ready", "Steady Pace", "Q&A Composure", "Appreciator", "30-Day Champion"
        )

        return topics.mapIndexed { idx, (title, sentence, word) ->
            val day = idx + 1
            ChallengeDayEntity(
                dayNumber = day,
                title = title,
                lessonTopic = "Day $day: $title",
                lessonSentence = sentence,
                vocabWord = word,
                vocabMeaning = "Key communication word for $title",
                speakingPrompt = sentence,
                grammarTip = if (day % 2 == 0) "Speak slowly and pause cleanly after commas." else "Use Subject + Verb + Object for crisp clarity.",
                quizQuestion = "Which tone works best for '$title'?",
                quizOptionA = "Clear, polite, and structured phrasing",
                quizOptionB = "Rushed incomplete fragments",
                quizOptionC = "Overly aggressive commands",
                quizCorrectIndex = 0,
                quizExplanation = "Clear, polite, and structured English builds immediate confidence and trust.",
                rewardBadge = badges[idx]
            )
        }
    }

    fun getRoleplayScenarios(): List<RoleplayScenario> = listOf(
        RoleplayScenario(
            id = "rp_manager_intro",
            title = "Introducing Yourself to a Manager",
            roleContext = "First week at your new office meeting your reporting manager.",
            difficulty = "Beginner",
            hindiSummary = "नए ऑफिस में अपने मैनेजर से पहली बार पेशेवर परिचय करना।",
            gujaratiSummary = "નવી ઓફિસમાં તમારા મેનેજર સાથે પ્રથમ વ્યાવસાયિક પરિચય કરવો.",
            steps = listOf(
                RoleplayStep(0, "Manager (Anita)",
                    "Welcome to the team! I am Anita, your manager. Tell me a bit about yourself.",
                    "टीम में स्वागत है! मैं अनीता हूँ, आपकी मैनेजर। अपने बारे में थोड़ा बताइए।",
                    "ટીમમાં સ્વાગત છે! હું અનિતા છું, તમારી મેનેજર. તમારા વિશે થોડું જણાવો.",
                    listOf(
                        "Thank you, Anita! I am glad to join. I recently completed my degree and interned in customer operations.",
                        "Hello ma'am, myself very happy to come here today."
                    ),
                    "Thank you, Anita! I am excited to join the team. I bring strong organizational skills and look forward to learning quickly.",
                    "Glad / Excited to join = shows warm professionalism."),
                RoleplayStep(1, "Manager (Anita)",
                    "Great! Is there anything you need help getting set up with this week?",
                    "बढ़िया! क्या इस हफ्ते सेटअप में आपको किसी मदद की ज़रूरत है?",
                    "સરસ! આ અઠવાડિયે સેટઅપમાં તમને કોઈ મદદની જરૂર છે?",
                    listOf(
                        "Could you please let me know who I should shadow for daily reporting workflows?",
                        "Give me work right now, no need anything."
                    ),
                    "Everything is smooth so far! Could you please share which tools or documents I should review first?",
                    "Shadow = observe an experienced teammate to learn the workflow.")
            )
        ),
        RoleplayScenario(
            id = "rp_ask_leave",
            title = "Asking for Planned Leave",
            roleContext = "Requesting two days off while ensuring smooth task coverage.",
            difficulty = "Beginner",
            hindiSummary = "काम की जिम्मेदारी सौंपते हुए छुट्टी का अनुरोध करना।",
            gujaratiSummary = "કામની જવાબદારી સોંપીને રજાની વિનંતી કરવી.",
            steps = listOf(
                RoleplayStep(0, "Team Lead (Vikram)",
                    "Hi! You mentioned you wanted to discuss next week's schedule?",
                    "हाय! आपने कहा था कि आप अगले हफ्ते के शेड्यूल पर बात करना चाहते हैं?",
                    "હાય! તમે કહ્યું હતું કે તમારે આવતા અઠવાડિયાના શેડ્યૂલ વિશે વાત કરવી છે?",
                    listOf(
                        "Yes, I would like to request leave on Thursday and Friday for a family wedding.",
                        "I am not coming Thursday Friday, bye."
                    ),
                    "Yes, Vikram. I would like to apply for two days of planned leave next Thursday and Friday for a family function.",
                    "Planned leave = advance notice leave."),
                RoleplayStep(1, "Team Lead (Vikram)",
                    "Sure, who will cover your daily client check-ins while you are away?",
                    "ज़रूर, आपकी अनुपस्थिति में रोज़ाना क्लाइंट चेक-इन कौन संभालेगा?",
                    "ચોક્કસ, તમારી ગેરહાજરીમાં દૈનિક ક્લાયન્ટ ચેક-ઇન કોણ સંભાળશે?",
                    listOf(
                        "I have already briefed Pooja, and I will finish all pending updates by Wednesday evening.",
                        "Someone else will do it, I don't know."
                    ),
                    "I have coordinated with Pooja to cover urgent items, and I will share a detailed handover sheet on Wednesday.",
                    "Handover sheet = clear list of active tasks for backup.")
            )
        ),
        RoleplayScenario(
            id = "rp_meeting_update",
            title = "Attending a Team Meeting",
            roleContext = "Sharing your weekly update and contributing one suggestion.",
            difficulty = "Intermediate",
            hindiSummary = "टीम मीटिंग में अपना अपडेट देना और एक सुझाव साझा करना।",
            gujaratiSummary = "ટીમ મીટિંગમાં તમારું અપડેટ આપવું અને એક સૂચન શેર કરવું.",
            steps = listOf(
                RoleplayStep(0, "Moderator (Sana)",
                    "Let us hear from your side—how are the onboarding guides progressing?",
                    "आइए आपकी तरफ से सुनते हैं—ऑनबोर्डिंग गाइड का काम कैसा चल रहा है?",
                    "ચાલો તમારી બાજુથી જાણીએ—ઓનબોર્ડિંગ ગાઇડનું કામ કેવું ચાલી રહ્યું છે?",
                    listOf(
                        "We completed four of the five guides, and the final section will be ready by tomorrow noon.",
                        "Still doing, maybe finish someday."
                    ),
                    "We have finalized 80% of the guides with zero blockers, and we are on track to share the complete set tomorrow.",
                    "On track = progressing according to schedule."),
                RoleplayStep(1, "Moderator (Sana)",
                    "Thanks! Any suggestions before we roll them out to new hires?",
                    "धन्यवाद! नए कर्मचारियों को देने से पहले कोई सुझाव?",
                    "આભાર! નવા કર્મચારીઓને આપતા પહેલા કોઈ સૂચન?",
                    listOf(
                        "If I may add a point, including a two-minute checklist at the top will help freshers scan faster.",
                        "Nothing, just send it."
                    ),
                    "If I may add a suggestion, adding three quick examples at the end could reduce common questions.",
                    "If I may add... = polite meeting entry phrase.")
            )
        ),
        RoleplayScenario(
            id = "rp_customer_complaint",
            title = "Handling a Customer Complaint",
            roleContext = "De-escalating a caller upset about a delayed delivery.",
            difficulty = "Intermediate",
            hindiSummary = "डिलीवरी में देरी से नाराज़ ग्राहक को शांत कर समाधान देना।",
            gujaratiSummary = "ડિલિવરીમાં વિલંબથી નારાજ ગ્રાહકને શાંત કરીને ઉકેલ આપવો.",
            steps = listOf(
                RoleplayStep(0, "Customer (Mr. Verma)",
                    "My parcel was supposed to arrive yesterday, and nobody has updated me!",
                    "मेरा पार्सल कल आना था, और किसी ने मुझे कोई अपडेट नहीं दिया!",
                    "મારું પાર્સલ ગઈકાલે આવવાનું હતું, અને કોઈએ મને કોઈ અપડેટ આપ્યું નથી!",
                    listOf(
                        "I sincerely apologize for the delay and inconvenience, Mr. Verma. Let me check your tracking status right away.",
                        "Sir it is courier fault, not ours."
                    ),
                    "I completely understand your frustration, Mr. Verma, and I apologize for the lack of updates. Let me verify your order immediately.",
                    "Sincere apology + immediate action calms callers fast."),
                RoleplayStep(1, "Customer (Mr. Verma)",
                    "Okay, when will I actually receive it?",
                    "ठीक है, मुझे यह असल में कब मिलेगा?",
                    "બરાબર, મને તે ખરેખર ક્યારે મળશે?",
                    listOf(
                        "I have marked it for priority delivery tomorrow morning, and you will receive an SMS alert tonight.",
                        "Wait two or three days maybe."
                    ),
                    "Your package is scheduled for priority delivery tomorrow between 10 AM and 1 PM, and I will send your tracking link via SMS.",
                    "Priority delivery = specific time window builds renewed trust.")
            )
        ),
        RoleplayScenario(
            id = "rp_project_progress",
            title = "Discussing Project Progress",
            roleContext = "Reviewing a milestone delay with your project lead.",
            difficulty = "Intermediate",
            hindiSummary = "प्रोजेक्ट लीड के साथ काम की प्रगति और छोटे विलंब पर चर्चा करना।",
            gujaratiSummary = "પ્રોજેક્ટ લીડ સાથે કામની પ્રગતિ અને નાના વિલંબ વિશે ચર્ચા કરવી.",
            steps = listOf(
                RoleplayStep(0, "Project Lead (Neha)",
                    "How are we looking on the quarterly data sheet due at five?",
                    "शाम पाँच बजे वाली तिमाही डेटा शीट की क्या स्थिति है?",
                    "સાંજે પાંચ વાગ્યે આપવાની ત્રિમાસિક ડેટા શીટની શું સ્થિતિ છે?",
                    listOf(
                        "Ninety percent is verified; we noticed two missing vendor rows and have already requested them.",
                        "Not ready because vendor didn't send."
                    ),
                    "Nine out of ten sections are complete. Two vendor totals were missing, so I called their desk and expect them by three PM.",
                    "Pair any issue with the action already taken."),
                RoleplayStep(1, "Project Lead (Neha)",
                    "Good catch. What if they send it after four?",
                    "अच्छा किया। अगर वे चार बजे के बाद भेजें तो?",
                    "સારું કર્યું. જો તેઓ ચાર વાગ્યા પછી મોકલે તો?",
                    listOf(
                        "In that case, I will share the verified draft at four and add an addendum once confirmed.",
                        "Then we miss deadline."
                    ),
                    "If it arrives past four, I will submit the complete draft with a clear note on those two rows so review is not blocked.",
                    "Contingency plan = proactive fallback option.")
            )
        ),
        RoleplayScenario(
            id = "rp_colleague_help",
            title = "Asking a Colleague for Help",
            roleContext = "Requesting quick guidance on a new spreadsheet formula.",
            difficulty = "Beginner",
            hindiSummary = "सहकर्मी से किसी नई चीज़ को समझने के लिए विनम्र मदद माँगना।",
            gujaratiSummary = "સહકર્મી પાસેથી નવી બાબત સમજવા માટે નમ્ર મદદ માંગવી.",
            steps = listOf(
                RoleplayStep(0, "Colleague (Arjun)",
                    "Hey! Everything going smoothly with the monthly tracker?",
                    "हे! मंथली ट्रैकर के साथ सब ठीक चल रहा है?",
                    "હે! મંથલી ટ્રેકર સાથે બધું બરાબર ચાલી રહ્યું છે?",
                    listOf(
                        "Mostly yes! Whenever you have three minutes, could you help me check one lookup formula?",
                        "Come here fast and fix my Excel."
                    ),
                    "Almost done! Whenever you have five free minutes, could you walk me through how you set up the summary tab?",
                    "Walk me through = explain step by step."),
                RoleplayStep(1, "Colleague (Arjun)",
                    "Sure, let us look at it right after this call.",
                    "ज़रूर, इस कॉल के तुरंत बाद देखते हैं।",
                    "ચોક્કસ, આ કૉલ પછી તરત જ જોઈએ.",
                    listOf(
                        "Thank you so much, Arjun! I really appreciate your time.",
                        "Okay come fast."
                    ),
                    "Thanks a lot, Arjun! Ping me whenever you are free.",
                    "Appreciating peers strengthens daily teamwork.")
            )
        ),
        RoleplayScenario(
            id = "rp_explain_problem",
            title = "Explaining a Workplace Problem",
            roleContext = "Reporting a recurring billing mismatch constructively.",
            difficulty = "Advanced",
            hindiSummary = "कार्यस्थल की समस्या को तथ्यों और सुझाव के साथ प्रस्तुत करना।",
            gujaratiSummary = "કામકાજની સમસ્યાને હકીકતો અને ઉકેલના સૂચન સાથે રજૂ કરવી.",
            steps = listOf(
                RoleplayStep(0, "Operations Manager (Dev)",
                    "I heard there were repeat mismatches in this week's invoices. What happened?",
                    "मैंने सुना इस हफ्ते के चालान में बार-बार गड़बड़ी हुई। क्या हुआ?",
                    "મેં સાંભળ્યું કે આ અઠવાડિયાના બિલમાં વારંવાર ભૂલો આવી. શું થયું?",
                    listOf(
                        "We found that two branches used an older tax template. I have already shared the updated sheet with them.",
                        "Branches don't listen to anyone."
                    ),
                    "Two regional branches accidentally used last quarter's template. We corrected the five affected invoices and sent the updated format.",
                    "State facts neutrally without blaming colleagues."),
                RoleplayStep(1, "Operations Manager (Dev)",
                    "How do we prevent this next month?",
                    "अगले महीने इसे रोकने के लिए हम क्या करें?",
                    "આવતા મહિને આ ન થાય તે માટે આપણે શું કરીએ?",
                    listOf(
                        "I suggest locking the shared template link and adding a quick Friday checklist.",
                        "Just tell them be careful."
                    ),
                    "Locking one central master template and running a five-minute check before dispatch should prevent repeat errors.",
                    "Preventive fix = solves root cause permanently.")
            )
        )
    )
}
