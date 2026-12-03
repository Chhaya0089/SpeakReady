package com.example.data

import com.example.models.BossChallengeSpec
import com.example.models.BossQuestion

object BossChallengeData {

    fun getAllBossChallenges(): List<BossChallengeSpec> = listOf(
        BossChallengeSpec(
            id = "boss_basics_daily",
            title = "Everyday English Boss",
            subtitle = "Prove your command of greetings, polite requests & daily sentences.",
            trackId = "daily",
            xpReward = 60,
            passingPercent = 70,
            questions = listOf(
                BossQuestion(
                    id = "bd_1",
                    prompt = "Which sentence sounds most polite when asking a colleague for help?",
                    type = "quiz",
                    options = listOf(
                        "Send me this file now.",
                        "Could you please share this file when you have a moment?",
                        "Why you didn't send file?",
                        "Give me file please fast."
                    ),
                    correctOptionIndex = 1,
                    explanation = "'Could you please...' with 'when you have a moment' is polite and professional."
                ),
                BossQuestion(
                    id = "bd_2",
                    prompt = "Fix the common mistake: 'Yesterday I didn't knew the schedule.'",
                    type = "quiz",
                    options = listOf(
                        "Yesterday I didn't know the schedule.",
                        "Yesterday I wasn't know the schedule.",
                        "Yesterday I don't knew the schedule.",
                        "Yesterday I hadn't knew the schedule."
                    ),
                    correctOptionIndex = 0,
                    explanation = "After 'did / didn't', always use the base verb ('know', not 'knew')."
                ),
                BossQuestion(
                    id = "bd_3",
                    prompt = "Speaking Checkpoint: Read clearly aloud or type accurately.",
                    type = "speak",
                    expectedSentence = "Good morning, I would like to confirm our meeting for tomorrow afternoon.",
                    explanation = "Matches polite greeting, clear modal verb ('would like'), and full time expression."
                )
            )
        ),
        BossChallengeSpec(
            id = "boss_grammar_core",
            title = "Grammar Accuracy Boss",
            subtitle = "Master articles, prepositions, subject-verb agreement & tenses.",
            trackId = "basics",
            xpReward = 60,
            passingPercent = 70,
            questions = listOf(
                BossQuestion(
                    id = "bg_1",
                    prompt = "Choose the grammatically correct sentence:",
                    type = "quiz",
                    options = listOf(
                        "Each of the team members have a laptop.",
                        "Each of the team members has a laptop.",
                        "Each of the team member has a laptop.",
                        "Each team members has a laptop."
                    ),
                    correctOptionIndex = 1,
                    explanation = "'Each' is singular, so it takes the singular verb 'has'."
                ),
                BossQuestion(
                    id = "bg_2",
                    prompt = "Select the best replacement for 'Please revert back on the email':",
                    type = "quiz",
                    options = listOf(
                        "Please reply back on email.",
                        "Please revert to me soonest.",
                        "Please reply to my email by tomorrow.",
                        "Please answer back email."
                    ),
                    correctOptionIndex = 2,
                    explanation = "'Reply to my email' is globally natural and avoids the redundant 'revert back'."
                ),
                BossQuestion(
                    id = "bg_3",
                    prompt = "Speaking Checkpoint: Speak or type this tense-accurate sentence.",
                    type = "speak",
                    expectedSentence = "I have been working on this project since Monday morning.",
                    explanation = "Uses present perfect continuous ('have been working') with 'since' for ongoing duration."
                )
            )
        ),
        BossChallengeSpec(
            id = "boss_interview_star",
            title = "Interview Readiness Boss",
            subtitle = "Pass realistic HR phrasing, STAR framing & professional tone checks.",
            trackId = "interview",
            xpReward = 70,
            passingPercent = 70,
            questions = listOf(
                BossQuestion(
                    id = "bi_1",
                    prompt = "How should you begin a formal self-introduction in an interview?",
                    type = "quiz",
                    options = listOf(
                        "Myself Rohan from Ahmedabad.",
                        "Hello, I am Rohan, a recent graduate with internship experience in operations.",
                        "Hi guys, my name Rohan Patel.",
                        "You can call me Rohan bro."
                    ),
                    correctOptionIndex = 1,
                    explanation = "Use 'I am [Name]' or 'My name is [Name]' followed by your key background."
                ),
                BossQuestion(
                    id = "bi_2",
                    prompt = "In the STAR interview framework, what does the 'R' stand for?",
                    type = "quiz",
                    options = listOf(
                        "Repeat",
                        "Salary Range",
                        "Result or measurable outcome",
                        "Resume summary"
                    ),
                    correctOptionIndex = 2,
                    explanation = "STAR stands for Situation, Task, Action, Result."
                ),
                BossQuestion(
                    id = "bi_3",
                    prompt = "Speaking Checkpoint: Deliver this crisp interview statement.",
                    type = "speak",
                    expectedSentence = "My strength is staying organized under deadlines and collaborating clearly with my team.",
                    explanation = "Clear, confident, positive workplace phrasing."
                )
            )
        ),
        BossChallengeSpec(
            id = "boss_workplace_pro",
            title = "Workplace & Client Boss",
            subtitle = "Handle standups, polite disagreement, delays & customer reassurance.",
            trackId = "workplace",
            xpReward = 70,
            passingPercent = 70,
            questions = listOf(
                BossQuestion(
                    id = "bw_1",
                    prompt = "A client asks for a timeline update and there is a small delay. Best response?",
                    type = "quiz",
                    options = listOf(
                        "Wait, it is not ready yet.",
                        "Thank you for your patience. We are finalizing testing and will share an update by 4 PM.",
                        "Delay happened because team was busy.",
                        "Check again tomorrow maybe."
                    ),
                    correctOptionIndex = 1,
                    explanation = "Acknowledge politely, explain progress briefly, and give a clear next update time."
                ),
                BossQuestion(
                    id = "bw_2",
                    prompt = "How do you politely disagree in a team meeting?",
                    type = "quiz",
                    options = listOf(
                        "That idea makes no sense.",
                        "I see your point, and I would like to suggest another option we could consider.",
                        "No, you are wrong about that.",
                        "I disagree completely with everyone."
                    ),
                    correctOptionIndex = 1,
                    explanation = "Acknowledging the other person's perspective keeps collaboration respectful."
                ),
                BossQuestion(
                    id = "bw_3",
                    prompt = "Speaking Checkpoint: Deliver this workplace update clearly.",
                    type = "speak",
                    expectedSentence = "Thank you for raising this concern. I will coordinate with the team and update you shortly.",
                    explanation = "Warm, accountable customer and stakeholder English."
                )
            )
        ),
        BossChallengeSpec(
            id = "boss_speaking_confidence",
            title = "Speaking Clarity Boss",
            subtitle = "Test complete phrasing, polite follow-ups & pronunciation rhythm.",
            trackId = "customer",
            xpReward = 65,
            passingPercent = 70,
            questions = listOf(
                BossQuestion(
                    id = "bs_1",
                    prompt = "Which phrase helps you ask someone to slow down politely on a phone call?",
                    type = "quiz",
                    options = listOf(
                        "Speak slow, I can't understand.",
                        "Sorry, could you please speak a little more slowly so I get every detail?",
                        "What are you saying?",
                        "Repeat again fast."
                    ),
                    correctOptionIndex = 1,
                    explanation = "Softening with 'Sorry, could you please...' sounds calm and confident."
                ),
                BossQuestion(
                    id = "bs_2",
                    prompt = "Which closing works best at the end of a customer support call?",
                    type = "quiz",
                    options = listOf(
                        "Okay bye now.",
                        "Is there anything else I can assist you with today? Thank you for calling.",
                        "Call finished.",
                        "Nothing else right?"
                    ),
                    correctOptionIndex = 1,
                    explanation = "Checking for any remaining question before thanking the caller leaves a great impression."
                ),
                BossQuestion(
                    id = "bs_3",
                    prompt = "Speaking Checkpoint: Read smoothly with clear pauses.",
                    type = "speak",
                    expectedSentence = "I appreciate your feedback and will make sure we follow up on your request today.",
                    explanation = "Natural rhythm and clear consonant endings."
                )
            )
        )
    )
}
