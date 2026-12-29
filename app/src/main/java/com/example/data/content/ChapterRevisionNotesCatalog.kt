package com.example.data.content

data class FormulaItem(
    val label: String,
    val expression: String,
    val note: String = "",
)

data class ChapterRevisionNote(
    val id: String,
    val subject: String,
    val chapterNumber: Int,
    val chapterTitle: String,
    val weightage: String,
    val revisionSummary: List<String>,
    val formulas: List<FormulaItem>,
    val keyTermsOrLaws: List<String>,
    val examTraps: List<String>,
    val studentClass: String = "AHSEC Board",
) {
    fun toShareableText(): String = buildString {
        appendLine("$subject ($studentClass) • Ch $chapterNumber: $chapterTitle")
        appendLine("────────────────────────")
        appendLine("REVISION NOTES:")
        revisionSummary.forEach { appendLine("• $it") }
        appendLine()
        appendLine("FORMULA & KEY FACTS SHEET:")
        formulas.forEach { f ->
            append("• ${f.label}: ${f.expression}")
            if (f.note.isNotBlank()) append(" (${f.note})")
            appendLine()
        }
        if (examTraps.isNotEmpty()) {
            appendLine()
            appendLine("EXAM TRAPS:")
            examTraps.forEach { appendLine("! $it") }
        }
    }.trim()
}

object ChapterRevisionNotesCatalog {
    val classBuckets: List<String> = listOf(
        "AHSEC Board",
        "Class 10",
        "Class 9",
        "Class 8",
        "Class 7",
        "Class 6",
    )

    val allNotes: List<ChapterRevisionNote> =
        PhysicsRevisionNotesPart.notes +
            ChemistryRevisionNotesPart.notes +
            MathRevisionNotesPart.notes +
            BiologyRevisionNotesPart.notes +
            SchoolRevisionNotesPart.notes

    fun resolveNoteBucketForClass(studentClass: String): String {
        val norm = RevisionVideosCatalog.normalizeStudentClass(studentClass)
        return when (norm) {
            "Class 6", "Class 7", "Class 8", "Class 9", "Class 10" -> norm
            else -> "AHSEC Board" // Class 11, AHSEC Board, JEE, NEET, CUET share full PCMB set
        }
    }

    fun notesForClass(studentClass: String): List<ChapterRevisionNote> {
        val bucket = resolveNoteBucketForClass(studentClass)
        return allNotes.filter { it.studentClass.equals(bucket, ignoreCase = true) }
    }

    fun subjectFiltersForClass(studentClass: String): List<String> {
        val subjects = notesForClass(studentClass).map { it.subject }.distinct()
        return listOf("All") + subjects
    }

    fun notesForClassAndSubject(studentClass: String, subject: String): List<ChapterRevisionNote> {
        val classPool = notesForClass(studentClass)
        if (subject.equals("All", ignoreCase = true)) return classPool
        val normalized = if (subject.equals("Math", ignoreCase = true)) "Mathematics" else subject
        return classPool.filter { it.subject.equals(normalized, ignoreCase = true) }
    }

    fun notesForSubject(subject: String): List<ChapterRevisionNote> =
        notesForClassAndSubject("AHSEC Board", subject)

    fun countForClassAndSubject(studentClass: String, subject: String): Int =
        notesForClassAndSubject(studentClass, subject).size

    fun countForSubject(subject: String): Int = notesForSubject(subject).size

    fun displayLabel(subject: String): String =
        if (subject.equals("Mathematics", ignoreCase = true)) "Math" else subject
}
