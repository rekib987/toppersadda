package com.example.ui.components

import android.net.Uri
import com.example.data.content.RevisionVideosCatalog

data class StudySubjectSyllabus(
    val subject: String,
    val chapters: List<String>,
)

object StudySyllabusCatalog {
    val googleResourceTypes = listOf(
        "Notes PDF",
        "Previous Year Papers",
        "NCERT Solutions",
        "Formula Sheet",
    )

    fun subjectsForClass(studentClass: String): List<StudySubjectSyllabus> {
        val normalized = RevisionVideosCatalog.normalizeStudentClass(studentClass)
        return when (normalized) {
            "Class 10" -> listOf(
                StudySubjectSyllabus("Science", listOf("Chemical Reactions", "Acids, Bases & Salts", "Metals & Non-Metals", "Life Processes", "Light: Reflection & Refraction", "Electricity", "Magnetic Effects")),
                StudySubjectSyllabus("Mathematics", listOf("Real Numbers", "Polynomials", "Quadratic Equations", "Arithmetic Progressions", "Triangles", "Trigonometry", "Statistics & Probability")),
                StudySubjectSyllabus("English", listOf("First Flight Prose & Poetry", "Footprints Without Feet", "Grammar & Tenses", "Letter & Analytical Paragraph")),
                StudySubjectSyllabus("Social Science", listOf("Rise of Nationalism", "Nationalism in India", "Resources & Development", "Power Sharing", "Sectors of Economy")),
            )
            "Class 9" -> listOf(
                StudySubjectSyllabus("Science", listOf("Matter in Our Surroundings", "Atoms & Molecules", "Cell: Fundamental Unit", "Motion", "Force & Laws of Motion", "Gravitation", "Work & Energy")),
                StudySubjectSyllabus("Mathematics", listOf("Number Systems", "Polynomials", "Linear Equations", "Lines & Angles", "Triangles", "Surface Areas & Volumes", "Statistics")),
                StudySubjectSyllabus("English", listOf("Beehive Prose & Poems", "Moments", "Grammar Essentials", "Writing Skills")),
            )
            "Class 6" -> listOf(
                StudySubjectSyllabus("Science", listOf("Components of Food", "Sorting Materials", "Separation of Substances", "Getting to Know Plants", "Body Movements", "Light, Shadows & Reflections", "Electricity & Circuits", "Fun with Magnets")),
                StudySubjectSyllabus("Mathematics", listOf("Knowing Our Numbers", "Whole Numbers", "Playing with Numbers", "Integers", "Fractions & Decimals", "Data Handling", "Mensuration", "Algebra Basics")),
                StudySubjectSyllabus("English", listOf("Grammar: Nouns, Pronouns & Verbs", "Tenses Basics", "Reading Comprehension", "Paragraph & Letter Writing")),
                StudySubjectSyllabus("Social Science", listOf("Early Humans & History", "The Earth in the Solar System", "Globe: Latitudes & Longitudes", "Understanding Diversity", "Panchayati Raj")),
            )
            "Class 7" -> listOf(
                StudySubjectSyllabus("Science", listOf("Nutrition in Plants & Animals", "Heat & Temperature", "Acids, Bases & Salts", "Physical & Chemical Changes", "Respiration in Organisms", "Motion & Time", "Electric Current & Effects", "Light")),
                StudySubjectSyllabus("Mathematics", listOf("Integers", "Fractions & Decimals", "Simple Equations", "Lines & Angles", "The Triangle & Properties", "Comparing Quantities", "Perimeter & Area", "Algebraic Expressions")),
                StudySubjectSyllabus("English", listOf("Grammar: Active/Passive Basics", "Reported Speech Basics", "Reading Comprehension", "Formal & Informal Letters")),
                StudySubjectSyllabus("Social Science", listOf("Medieval India", "Delhi Sultans & Mughals", "Environment & Inside Our Earth", "Air & Water", "Equality in Democracy")),
            )
            "Class 8" -> listOf(
                StudySubjectSyllabus("Science", listOf("Crop Production & Management", "Microorganisms: Friend & Foe", "Force & Pressure", "Friction", "Sound", "Chemical Effects of Current", "Light", "Coal & Petroleum")),
                StudySubjectSyllabus("Mathematics", listOf("Rational Numbers", "Linear Equations in One Variable", "Understanding Quadrilaterals", "Squares & Square Roots", "Comparing Quantities", "Algebraic Expressions & Identities", "Mensuration", "Exponents & Powers")),
                StudySubjectSyllabus("English", listOf("Grammar: Tenses, Voice & Narration", "Modals & Determiners", "Notice & Message Writing", "Reading Comprehension")),
                StudySubjectSyllabus("Social Science", listOf("From Trade to Territory", "The Revolt of 1857", "Resources & Agriculture", "The Indian Constitution", "Judiciary")),
            )
            "Class 11" -> listOf(
                StudySubjectSyllabus("Physics", listOf("Units & Measurements", "Motion in a Straight Line", "Laws of Motion", "Work, Energy & Power", "Rotational Motion", "Gravitation", "Thermodynamics", "Waves")),
                StudySubjectSyllabus("Chemistry", listOf("Some Basic Concepts", "Structure of Atom", "Chemical Bonding", "Thermodynamics", "Equilibrium", "Redox Reactions", "Hydrocarbons")),
                StudySubjectSyllabus("Mathematics", listOf("Sets & Relations", "Trigonometric Functions", "Complex Numbers", "Permutations & Combinations", "Straight Lines", "Limits & Derivatives", "Probability")),
                StudySubjectSyllabus("Biology", listOf("Cell: Unit of Life", "Biomolecules", "Cell Cycle & Division", "Photosynthesis", "Breathing & Exchange", "Neural Control")),
                StudySubjectSyllabus("English", listOf("Hornbill Prose & Poetry", "Snapshots", "Grammar & Determiners", "Notice & Report Writing")),
            )
            "NEET" -> listOf(
                StudySubjectSyllabus("Biology", listOf("Human Reproduction", "Principles of Inheritance", "Molecular Basis of Inheritance", "Biotechnology Principles", "Human Health & Disease", "Ecosystem & Ecology", "Cell Cycle & Division")),
                StudySubjectSyllabus("Physics", listOf("Electrostatics", "Current Electricity", "Moving Charges & Magnetism", "Ray & Wave Optics", "Dual Nature & Atoms", "Semiconductors")),
                StudySubjectSyllabus("Chemistry", listOf("Solutions", "Electrochemistry", "Chemical Kinetics", "Coordination Compounds", "Aldehydes & Ketones", "Biomolecules", "Equilibrium")),
            )
            "JEE" -> listOf(
                StudySubjectSyllabus("Physics", listOf("Kinematics & NLM", "Electrostatics & Gauss Law", "Current Electricity", "Magnetism & EMI", "Ray & Wave Optics", "Modern Physics")),
                StudySubjectSyllabus("Chemistry", listOf("Chemical Kinetics", "Electrochemistry", "Thermodynamics", "Coordination Compounds", "Organic Named Reactions", "Aldehydes, Ketones & Acids")),
                StudySubjectSyllabus("Mathematics", listOf("Matrices & Determinants", "Continuity & Differentiability", "Definite Integration", "Differential Equations", "Vectors & 3D Geometry", "Probability")),
            )
            "CUET" -> listOf(
                StudySubjectSyllabus("English", listOf("Reading Comprehension", "Verbal Ability", "Synonyms & Antonyms", "Idioms & Phrases", "Rearranging Parts")),
                StudySubjectSyllabus("General Test", listOf("Quantitative Reasoning", "Logical & Analytical Ability", "Current Affairs", "General Knowledge")),
                StudySubjectSyllabus("Physics", listOf("Electrostatics", "Current Electricity", "Optics", "Modern Physics")),
                StudySubjectSyllabus("Chemistry", listOf("Solutions", "Electrochemistry", "Organic Chemistry", "Coordination Compounds")),
                StudySubjectSyllabus("Mathematics", listOf("Matrices", "Calculus", "Probability", "Vectors & 3D")),
            )
            else -> listOf(
                // AHSEC Board (Class 12)
                StudySubjectSyllabus("Physics", listOf("Electric Charges & Fields", "Electrostatic Potential & Capacitance", "Current Electricity", "Moving Charges & Magnetism", "Electromagnetic Induction", "Ray Optics", "Wave Optics", "Dual Nature & Atoms", "Semiconductors")),
                StudySubjectSyllabus("Chemistry", listOf("Solutions", "Electrochemistry", "Chemical Kinetics", "d- and f-Block Elements", "Coordination Compounds", "Haloalkanes & Haloarenes", "Alcohols, Phenols & Ethers", "Aldehydes, Ketones & Acids", "Amines", "Biomolecules")),
                StudySubjectSyllabus("Mathematics", listOf("Relations & Functions", "Matrices & Determinants", "Continuity & Differentiability", "Integrals & Definite Integration", "Differential Equations", "Vectors", "3D Geometry", "Probability")),
                StudySubjectSyllabus("Biology", listOf("Sexual Reproduction in Flowering Plants", "Human Reproduction", "Principles of Inheritance", "Molecular Basis of Inheritance", "Human Health & Disease", "Biotechnology Principles", "Ecosystem & Biodiversity")),
                StudySubjectSyllabus("English", listOf("Flamingo Prose & Poetry", "Vistas", "Unseen Passage", "Notice, Report & Letter Writing", "Grammar: All Tenses", "Grammar: Voice & Narration", "Grammar: Modals & Determiners", "Grammar: Prepositions & Clauses")),
                StudySubjectSyllabus("Assamese", listOf("মোৰ মাতৃমুখ দৰ্শন (Mor Matrimukh Darshan)", "মগনিয়াৰ (Magoniyar)", "আনন্দৰাম বৰুৱা (Anundoram Borooah)", "হস্তিবিদ্যাৰ্ণৱ পুথি (Hastividyarnava)", "অসমীয়া চলচ্চিত্ৰৰ গতিধাৰা", "বৰগীত (Borgeet)", "বিশ্বখনিকৰ (Biswa Khanikar)", "অসমীয়া ব্যাকৰণ (Grammar)")),
            )
        }
    }

    fun buildYouTubeSearchUrl(
        studentClass: String,
        subject: String,
        chapter: String,
        lectureType: String = "one shot revision",
    ): String {
        val boardLabel = if (studentClass.contains("AHSEC", ignoreCase = true)) "AHSEC Class 12" else studentClass
        val query = "$boardLabel $subject $chapter $lectureType"
        return "https://m.youtube.com/results?search_query=${Uri.encode(query)}"
    }

    fun buildGoogleStudyMaterialUrl(
        studentClass: String,
        subject: String,
        chapter: String,
        resourceType: String,
    ): String {
        val boardLabel = if (studentClass.contains("AHSEC", ignoreCase = true)) "AHSEC Class 12" else studentClass
        val extraHint = if (resourceType.contains("PDF", ignoreCase = true)) "filetype:pdf" else ""
        val query = "$boardLabel $subject $chapter $resourceType $extraHint".trim()
        return "https://www.google.com/search?q=${Uri.encode(query)}"
    }
}
