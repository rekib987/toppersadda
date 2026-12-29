package com.example.data.content

data class RoadmapPhase(
    val number: Int,
    val title: String,
    val windowLabel: String,
    val goal: String,
    val tactics: List<String>,
)

data class SubjectStrategy(
    val subject: String,
    val headline: String,
    val goldenRules: List<String>,
    val timeSplit: String,
)

data class RoutineItem(
    val id: String,
    val timeSlot: String,
    val title: String,
    val description: String,
)

data class DailyPlanAdvice(
    val phaseTitle: String,
    val urgencyTag: String,
    val summary: String,
    val recommendedHours: String,
    val priorities: List<String>,
)

object StrategyCatalog {
    val motivationQuotes = listOf(
        "Small focused blocks every single day beat midnight panic before exams.",
        "Clarity comes from solving problems, not just highlighting notes.",
        "Protect your attention like your rank depends on it — because it does.",
        "Every mock test mistake you fix today is a mark saved on exam day.",
        "Consistency beats intensity. Show up, start the timer, conquer one chapter.",
        "Distraction steals hours; disciplined focus builds futures.",
    )

    val roadmapPhases = listOf(
        RoadmapPhase(
            number = 1,
            title = "Foundation & Concept Clarity",
            windowLabel = "90+ Days Out",
            goal = "Finish core NCERT reading & understand every concept from first principles.",
            tactics = listOf(
                "Watch one structured lecture per topic (no binge-watching across 5 channels!).",
                "Maintain a crisp 2-page Formula & Mistake Notebook per subject.",
                "Solve all in-text NCERT examples immediately after learning a concept.",
            ),
        ),
        RoadmapPhase(
            number = 2,
            title = "Problem Mastery & PYQ Drills",
            windowLabel = "30–90 Days Out",
            goal = "Turn passive understanding into fast, accurate exam execution.",
            tactics = listOf(
                "Solve the last 5–7 years of chapter-wise Previous Year Questions (PYQs).",
                "Follow the 80/20 rule: prioritize High-Weightage chapters first.",
                "Take one timed chapter mock test every weekend and review every wrong answer.",
            ),
        ),
        RoadmapPhase(
            number = 3,
            title = "Mock Simulation & Error Elimination",
            windowLabel = "7–30 Days Out",
            goal = "Build 3-hour exam stamina, speed, and zero silly mistakes.",
            tactics = listOf(
                "Attempt full syllabus tests strictly during your real exam time slot.",
                "Classify errors: Concept Gap, Silly Calculation, Misread Question, or Time Pressure.",
                "Use spaced repetition (Day 1 → Day 3 → Day 7) for formulas & organic reagents.",
            ),
        ),
        RoadmapPhase(
            number = 4,
            title = "Final 7-Day Power Revision",
            windowLabel = "Last 7 Days",
            goal = "Lock in high-yield facts, keep mind fresh, and build calm confidence.",
            tactics = listOf(
                "Stop picking up brand-new thick reference books — revise ONLY your short notes.",
                "Revise diagrams, derivations, named reactions, and NCERT summary tables daily.",
                "Fix your sleep cycle to wake up alert 2.5 hours before exam time.",
            ),
        ),
        RoadmapPhase(
            number = 5,
            title = "Exam Day Execution",
            windowLabel = "Day Zero",
            goal = "Convert preparation cleanly into maximum marks with calm focus.",
            tactics = listOf(
                "Use the 3-Pass Strategy: Round 1 (sure-shot easy), Round 2 (moderate), Round 3 (tricky).",
                "Keep 10–15 minutes at the end to verify units, signs, diagram labels, and bubbles.",
                "Never panic over one tough question — skip, mark, breathe, and collect easy marks first.",
            ),
        ),
    )

    val subjectStrategies = listOf(
        SubjectStrategy(
            subject = "Physics",
            headline = "Visualize first, draw FBD/diagram, then compute.",
            goldenRules = listOf(
                "Never memorize formulas blindly — derive each once to know exact conditions.",
                "Check dimensions and units of your answer in MCQs to eliminate wrong options fast.",
                "Drill Modern Physics, Electrostatics, Current, and Optics for highest marks-per-hour ROI.",
            ),
            timeSplit = "30% Theory · 70% Numericals",
        ),
        SubjectStrategy(
            subject = "Chemistry",
            headline = "Master NCERT line-by-line + reaction flowcharts.",
            goldenRules = listOf(
                "Read Inorganic & Organic NCERT directly — tables and exceptions appear verbatim.",
                "Write named reactions with reagents & catalysts on sticky cards and quiz yourself daily.",
                "In Physical Chemistry, practice log calculations and unit conversions without a calculator.",
            ),
            timeSplit = "50% NCERT Recall · 50% Drills",
        ),
        SubjectStrategy(
            subject = "Mathematics",
            headline = "Zero shortcut — solve with pen on paper daily.",
            goldenRules = listOf(
                "Never 'read' math solutions; hide the answer and wrestle for 5 minutes first.",
                "Do 20–25 mixed timed problems every day to keep speed sharp.",
                "Maintain an error log of recurring algebra, sign, and boundary-case slips.",
            ),
            timeSplit = "15% Formulas · 85% Solving",
        ),
        SubjectStrategy(
            subject = "Biology",
            headline = "Active recall from NCERT diagrams, tables & assertions.",
            goldenRules = listOf(
                "Cover diagram labels and recall them from memory every 3 days.",
                "Highlight every 'always', 'only', 'except', and numerical stat in NCERT.",
                "Practice Assertion-Reason questions carefully by testing the 'because' link.",
            ),
            timeSplit = "60% Active Recall · 40% MCQs",
        ),
        SubjectStrategy(
            subject = "English",
            headline = "Structure, neat formatting & crisp word limits.",
            goldenRules = listOf(
                "Learn exact box formats for Notice, Invitation, Letter, Report & Article.",
                "Underline key textual phrases and poetic devices so examiners spot them instantly.",
                "Practice full writing speed so you finish 15 minutes early for proofreading.",
            ),
            timeSplit = "40% Formats · 60% Timed Writing",
        ),
    )

    val dailyRoutineTemplate = listOf(
        RoutineItem("r_morning_recall", "06:00 AM", "Morning Memory Recall (45m)", "Revise formulas, reactions, or Biology facts when your brain is freshest."),
        RoutineItem("r_deep_block_1", "07:00 AM", "Deep Focus Block 1 (90m)", "Tackle your hardest subject or core chapter with phone in another room."),
        RoutineItem("r_lecture_slot", "04:00 PM", "Single Curated Lecture (60m)", "Watch one focused class from your saved YouTube channel & take active notes."),
        RoutineItem("r_pyq_practice", "05:30 PM", "Timed Practice & PYQs (75m)", "Solve exam-level questions without peeking at solutions until the end."),
        RoutineItem("r_mock_quiz", "08:00 PM", "Quick Mock Test + Review (30m)", "Run one test inside EasyPass and log every mistake in your notebook."),
        RoutineItem("r_night_plan", "09:30 PM", "Tomorrow's 3 Goals + Sleep (10m)", "Write down tomorrow's 3 exact chapters and sleep 7–8 hours for memory consolidation."),
    )

    fun adviceForDaysRemaining(daysLeft: Long?): DailyPlanAdvice = when {
        daysLeft == null -> DailyPlanAdvice(
            phaseTitle = "Set Your Target Date First",
            urgencyTag = "Step 1",
            summary = "Build steady daily study sessions with EasyPass Focus Timer, mock tests, and smart reminders.",
            recommendedHours = "4–6 hrs/day",
            priorities = listOf(
                "Pick your primary exam date & time from the Home tab.",
                "Bookmark 2–3 trusted YouTube channels to eliminate browsing distraction.",
                "Run one 25-minute Pomodoro session right away to build momentum.",
            ),
        )
        daysLeft <= 0 -> DailyPlanAdvice(
            phaseTitle = "Exam Day — Stay Calm & Shine",
            urgencyTag = "Today",
            summary = "You have prepared for this moment. Keep your mind quiet, breathe slowly, and execute the 3-Pass Strategy.",
            recommendedHours = "Light skim only",
            priorities = listOf(
                "Pack admit card, ID, pens, water bottle, and reach early.",
                "Solve easy confident questions first to build rhythm.",
                "Avoid panic discussions outside the exam hall.",
            ),
        )
        daysLeft <= 7 -> DailyPlanAdvice(
            phaseTitle = "Final 7-Day Power Sprint",
            urgencyTag = "Final Week",
            summary = "High-yield revision ONLY. Protect sleep, skip bulky new chapters, and sharpen your formula recall & confidence.",
            recommendedHours = "6–7 focused hrs/day",
            priorities = listOf(
                "Revise your formula sheets, named reactions & diagrams every morning.",
                "Review your saved mistake log from past mock tests.",
                "Take at most 1 light confidence mock and sleep 7.5+ hours nightly.",
            ),
        )
        daysLeft <= 30 -> DailyPlanAdvice(
            phaseTitle = "Mock Drill & Speed Phase",
            urgencyTag = "Crucial Month",
            summary = "Shift 60% of your time to timed mocks, sample papers, and closing recurring error gaps.",
            recommendedHours = "6–8 focused hrs/day",
            priorities = listOf(
                "Complete 3–4 full timed tests per week with full error analysis.",
                "Hammer high-weightage chapters you can convert fastest.",
                "Use the Focus Timer in 60/10 Exam Sprint blocks.",
            ),
        )
        daysLeft <= 90 -> DailyPlanAdvice(
            phaseTitle = "PYQ & Concept Mastery Phase",
            urgencyTag = "Momentum Mode",
            summary = "Bridge remaining syllabus gaps quickly while locking in strong chapters with chapter-wise PYQs.",
            recommendedHours = "5–7 focused hrs/day",
            priorities = listOf(
                "Finish high-weightage chapters from Study Material and check them off.",
                "Solve 5 years of PYQs immediately after completing each chapter.",
                "Dedicate Sunday strictly to revision + one timed mock test.",
            ),
        )
        else -> DailyPlanAdvice(
            phaseTitle = "Deep Foundation Phase",
            urgencyTag = "Head Start",
            summary = "You have the golden advantage of time. Build rock-solid understanding now so revision feels effortless later.",
            recommendedHours = "4–5 focused hrs/day",
            priorities = listOf(
                "Follow NCERT systematically and build clean short notes as you go.",
                "Practice numericals and proofs right after every concept lecture.",
                "Keep a steady daily focus streak — consistency wins long races.",
            ),
        )
    }
}
