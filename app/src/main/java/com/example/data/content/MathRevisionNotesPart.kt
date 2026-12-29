package com.example.data.content

object MathRevisionNotesPart {
    val notes: List<ChapterRevisionNote> = listOf(
        ChapterRevisionNote(
            id = "rn_math_1",
            subject = "Mathematics",
            chapterNumber = 1,
            chapterTitle = "Relations & Functions",
            weightage = "Core",
            revisionSummary = listOf(
                "A relation R on set A is an Equivalence Relation if it is reflexive, symmetric, AND transitive.",
                "A function f: A → B is bijective when it is both injective (one-one) and surjective (onto).",
                "For finite sets |A| = n, |B| = m: total functions = mⁿ; total one-one = mPₙ (when m ≥ n).",
            ),
            formulas = listOf(
                FormulaItem("Reflexive / Symmetric / Transitive", "(a,a)∈R | (a,b)⇒(b,a) | (a,b),(b,c)⇒(a,c)", "All 3 ⇒ Equivalence"),
                FormulaItem("Total Relations on A", "2^(n²)", "n = |A|"),
                FormulaItem("Reflexive / Symmetric Relations", "2^(n²−n) | 2^[n(n+1)/2]", "Board MCQ favorite"),
                FormulaItem("One-One Test", "f(x₁) = f(x₂) ⇒ x₁ = x₂", "Or strictly monotonic"),
                FormulaItem("Onto Condition", "Range(f) = Codomain(f)", "f: A → B"),
                FormulaItem("Composition", "(g ∘ f)(x) = g(f(x))", "f is invertible ⇔ bijective"),
            ),
            keyTermsOrLaws = listOf(
                "Equivalence classes partition the set into mutually disjoint non-empty subsets.",
                "Horizontal line test checks injectivity visually.",
            ),
            examTraps = listOf(
                "Remember f(x) = x² is neither one-one nor onto from ℝ → ℝ, yet bijective from ℝ⁺ → ℝ⁺.",
                "Check codomain carefully before concluding a function is onto.",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_math_2",
            subject = "Mathematics",
            chapterNumber = 2,
            chapterTitle = "Inverse Trigonometric Functions",
            weightage = "Core",
            revisionSummary = listOf(
                "Inverse trig functions are defined only on restricted principal value branches to stay bijective.",
                "sin⁻¹(−x), tan⁻¹(−x), cosec⁻¹(−x) pull the minus straight out; cos⁻¹(−x), sec⁻¹(−x), cot⁻¹(−x) subtract from π.",
                "Always reduce inner angles into the principal range before cancelling f⁻¹(f(θ)).",
            ),
            formulas = listOf(
                FormulaItem("Principal Ranges", "sin⁻¹:[−π/2,π/2] | cos⁻¹:[0,π]", "tan⁻¹:(−π/2,π/2)"),
                FormulaItem("Negative Arguments", "sin⁻¹(−x) = −sin⁻¹x", "cos⁻¹(−x) = π − cos⁻¹x"),
                FormulaItem("Co-Function Identities", "sin⁻¹x + cos⁻¹x = π/2", "tan⁻¹x + cot⁻¹x = π/2"),
                FormulaItem("Reciprocal Identities", "sin⁻¹(1/x) = cosec⁻¹x", "|x| ≥ 1"),
                FormulaItem("Addition Formula", "tan⁻¹x + tan⁻¹y = tan⁻¹[(x+y)/(1−xy)]", "Valid when xy < 1"),
            ),
            keyTermsOrLaws = listOf(
                "Domain of sin⁻¹x and cos⁻¹x is [−1, 1]; domain of tan⁻¹x and cot⁻¹x is all ℝ.",
                "2 tan⁻¹x = sin⁻¹[2x/(1+x²)] = cos⁻¹[(1−x²)/(1+x²)] = tan⁻¹[2x/(1−x²)].",
            ),
            examTraps = listOf(
                "NEVER write sin⁻¹(sin(2π/3)) = 2π/3! Correct answer is π − 2π/3 = π/3.",
                "Check xy < 1 vs xy > 1 when adding tan⁻¹x + tan⁻¹y.",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_math_3",
            subject = "Mathematics",
            chapterNumber = 3,
            chapterTitle = "Matrices",
            weightage = "High",
            revisionSummary = listOf(
                "Matrix multiplication is associative and distributive, NOT commutative in general (AB ≠ BA).",
                "Every square matrix A splits uniquely into Symmetric (½(A + A')) + Skew-Symmetric (½(A − A')).",
                "Skew-symmetric matrices always have zero diagonal elements and satisfy A' = −A.",
            ),
            formulas = listOf(
                FormulaItem("Transpose Properties", "(AB)' = B'A' | (A')' = A", "(kA)' = kA'"),
                FormulaItem("Symmetric / Skew-Symmetric", "S = ½(A + A') | K = ½(A − A')", "A = S + K"),
                FormulaItem("Inverse Property", "AA⁻¹ = A⁻¹A = I", "(AB)⁻¹ = B⁻¹A⁻¹"),
                FormulaItem("Matrix Compatibility", "(m×n)(n×p) → (m×p)", "Inner dims must match"),
                FormulaItem("Orthogonal Matrix", "AA' = A'A = I", "A⁻¹ = A'"),
            ),
            keyTermsOrLaws = listOf(
                "AB = 0 does NOT imply A = 0 or B = 0 for matrices.",
                "For symmetric matrices, Aᵀ = A; for skew-symmetric of odd order, |A| = 0.",
            ),
            examTraps = listOf(
                "Reverse order when taking transpose or inverse of a product: (AB)' = B'A'!",
                "Do not expand (A + B)² as A² + 2AB + B² — write A² + AB + BA + B².",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_math_4",
            subject = "Mathematics",
            chapterNumber = 4,
            chapterTitle = "Determinants",
            weightage = "High",
            revisionSummary = listOf(
                "Determinant exists strictly for square matrices; swapping two rows flips the sign.",
                "Singular matrix has |A| = 0 (non-invertible); non-singular has |A| ≠ 0 (unique inverse).",
                "Matrix method AX = B ⇒ X = A⁻¹B solves linear equations reliably for 5-mark board problems.",
            ),
            formulas = listOf(
                FormulaItem("Scaling Rule (order n)", "|kA| = kⁿ |A|", "Careful with kⁿ!"),
                FormulaItem("Adjoint Identities", "A·adj(A) = |A|I", "|adj(A)| = |A|^(n−1)"),
                FormulaItem("Inverse Formula", "A⁻¹ = adj(A) / |A|", "|A⁻¹| = 1 / |A|"),
                FormulaItem("Triangle Area", "Δ = ½ |det[xᵢ, yᵢ, 1]|", "Collinear if Δ = 0"),
                FormulaItem("System Consistency", "|A|≠0: Unique | |A|=0, (adjA)B=0: Infinite", "(adjA)B≠0: No sol."),
            ),
            keyTermsOrLaws = listOf(
                "|AB| = |A|·|B| and |A'| = |A|.",
                "Cofactor Cᵢⱼ = (−1)^(i+j)·Mᵢⱼ; remember to TRANSPOSE the cofactor matrix for adj(A).",
            ),
            examTraps = listOf(
                "Forgetting to take the TRANSPOSE of the cofactor matrix when forming adj(A).",
                "Writing |2A| = 2|A| instead of 2³|A| = 8|A| for a 3×3 matrix.",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_math_5",
            subject = "Mathematics",
            chapterNumber = 5,
            chapterTitle = "Continuity & Differentiability",
            weightage = "High",
            revisionSummary = listOf(
                "A function is continuous at x = c when LHL = RHL = f(c).",
                "Differentiability implies continuity, NOT vice versa (e.g., |x| is continuous but not differentiable at 0).",
                "Use logarithmic differentiation for variable powers f(x)^g(x) and chain rule for nested functions.",
            ),
            formulas = listOf(
                FormulaItem("Product / Quotient Rule", "(uv)' = u'v + uv'", "(u/v)' = (u'v − uv')/v²"),
                FormulaItem("Parametric Derivative", "dy/dx = (dy/dt) / (dx/dt)", "d²y/dx² = [d(dy/dx)/dt]/(dx/dt)"),
                FormulaItem("Standard Trig Derivatives", "(sin x)'=cos x | (cos x)'=−sin x", "(tan x)'=sec²x"),
                FormulaItem("Inverse Trig Derivatives", "(sin⁻¹x)' = 1/√(1−x²)", "(tan⁻¹x)' = 1/(1+x²)"),
                FormulaItem("Exp / Log Derivatives", "(eˣ)' = eˣ | (aˣ)' = aˣ ln a", "(ln x)' = 1 / x"),
                FormulaItem("Standard Limits", "lim(sin x)/x = 1 | lim(eˣ−1)/x = 1", "x → 0"),
            ),
            keyTermsOrLaws = listOf(
                "Rolle's & Mean Value Theorem require continuity on [a, b] and differentiability on (a, b).",
                "Differentiate |x| piecewise rather than applying a blind formula.",
            ),
            examTraps = listOf(
                "When finding d²y/dx² parametrically, do NOT just compute (d²y/dt²)/(d²x/dt²) — divide d(y')/dt by dx/dt!",
                "Never drop the chain-rule inner derivative for functions like sin(3x²).",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_math_6",
            subject = "Mathematics",
            chapterNumber = 6,
            chapterTitle = "Application of Derivatives",
            weightage = "High",
            revisionSummary = listOf(
                "Rate of change interprets dy/dx as instant change of y per unit change in x (related rates use chain rule).",
                "f'(x) > 0 ⇒ strictly increasing; f'(x) < 0 ⇒ strictly decreasing.",
                "Second derivative test: f'(c) = 0 with f''(c) < 0 gives local MAX; f''(c) > 0 gives local MIN.",
            ),
            formulas = listOf(
                FormulaItem("Increasing / Decreasing", "f'(x) > 0 (Inc) | f'(x) < 0 (Dec)", "Find critical pts first"),
                FormulaItem("Local Extrema (2nd Deriv.)", "f''(c) < 0 ⇒ Max | f''(c) > 0 ⇒ Min", "f''=0 ⇒ use 1st deriv."),
                FormulaItem("Global Extrema on [a, b]", "Compare f(a), f(b), & f(critical)", "Don't skip endpoints!"),
                FormulaItem("Common Mensuration", "Sphere V=4/3πr³ | Cone V=1/3πr²h", "Cylinder S=2πrh+2πr²"),
            ),
            keyTermsOrLaws = listOf(
                "Sign change of f'(x) from + to − means local maximum; − to + means local minimum.",
                "Write word problems in ONE variable before differentiating.",
            ),
            examTraps = listOf(
                "Forgetting boundary endpoints a and b when asked for ABSOLUTE max/min on [a, b].",
                "Neglecting units like cm³/s or m²/min in rate-of-change board answers.",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_math_7",
            subject = "Mathematics",
            chapterNumber = 7,
            chapterTitle = "Integrals",
            weightage = "High",
            revisionSummary = listOf(
                "Indefinite integration is the anti-derivative family — always add arbitrary constant + C.",
                "Choose method systematically: Substitution → Partial Fractions → Integration by Parts (ILATE).",
                "King's Property ∫ₐᵇ f(x)dx = ∫ₐᵇ f(a+b−x)dx solves most board definite integral proofs in 4 lines.",
            ),
            formulas = listOf(
                FormulaItem("Power & Log", "∫xⁿ dx = xⁿ⁺¹/(n+1)+C (n≠−1)", "∫(1/x) dx = ln|x| + C"),
                FormulaItem("Trig Integrals", "∫tan x = ln|sec x| | ∫sec x = ln|sec x+tan x|", "∫sin²x = x/2 − sin2x/4"),
                FormulaItem("Special Quadratic Forms", "∫dx/(x²+a²) = (1/a)tan⁻¹(x/a)", "∫dx/√(a²−x²) = sin⁻¹(x/a)"),
                FormulaItem("By Parts (ILATE)", "∫u·v dx = u∫v dx − ∫(u'∫v dx)dx", "Inv, Log, Alg, Trig, Exp"),
                FormulaItem("Exponential Shortcut", "∫eˣ[f(x) + f'(x)] dx = eˣ·f(x) + C", "Huge time-saver"),
                FormulaItem("King's Property", "∫ₐᵇ f(x)dx = ∫ₐᵇ f(a + b − x)dx", "Even: 2∫₀ᵃ | Odd: 0"),
            ),
            keyTermsOrLaws = listOf(
                "Split modulus integrals |x − c| right at the zero x = c.",
                "For improper rational fractions (deg N ≥ deg D), perform polynomial long division first.",
            ),
            examTraps = listOf(
                "Omitting '+ C' in indefinite integrals costs half a mark per question.",
                "Forgetting absolute value bars inside ln|x|.",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_math_8",
            subject = "Mathematics",
            chapterNumber = 8,
            chapterTitle = "Application of Integrals",
            weightage = "Core",
            revisionSummary = listOf(
                "Always sketch a clean rough graph showing curve intersections and shaded region first.",
                "Area below the x-axis gives a negative definite integral — take absolute value |∫ y dx|.",
                "For area between two curves, integrate (Upper − Lower) dx or (Right − Left) dy.",
            ),
            formulas = listOf(
                FormulaItem("Area Under Curve", "A = ∫ₐᵇ |y| dx", "Use dy if x = g(y)"),
                FormulaItem("Between Two Curves", "A = ∫ₐᵇ [f(x) − g(x)] dx", "f(x) ≥ g(x) on [a,b]"),
                FormulaItem("Circle & Ellipse Areas", "Circle: πr² | Ellipse: πab", "Use symmetry × 4"),
            ),
            keyTermsOrLaws = listOf(
                "Symmetric shapes (circle x²+y²=a², ellipse x²/a²+y²/b²=1) simplify cleanly to 4 × first-quadrant area.",
                "Always express final answer in 'sq. units'.",
            ),
            examTraps = listOf(
                "Adding signed areas directly when curve crosses the x-axis — negative and positive parts cancel wrongly!",
                "Forgetting to double/quadruple when symmetry was used to pick limits from 0.",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_math_9",
            subject = "Mathematics",
            chapterNumber = 9,
            chapterTitle = "Differential Equations",
            weightage = "High",
            revisionSummary = listOf(
                "Order = highest derivative order; Degree = power of highest derivative AFTER removing radicals/fractions.",
                "Recognize 3 board methods: Variable Separable → Homogeneous (y = vx) → Linear (IF = e^∫P dx).",
                "General solution contains arbitrary constants equal to the order; particular solution substitutes given initial values.",
            ),
            formulas = listOf(
                FormulaItem("Variable Separable", "∫f(y) dy = ∫g(x) dx + C", "Separate cleanly first"),
                FormulaItem("Homogeneous DE", "Put y = vx ⇒ dy/dx = v + x(dv/dx)", "Or x = vy if easier"),
                FormulaItem("Linear DE (in y)", "dy/dx + Py = Q | IF = e^(∫P dx)", "y·IF = ∫(Q·IF) dx + C"),
                FormulaItem("Linear DE (in x)", "dx/dy + P₁x = Q₁ | IF = e^(∫P₁ dy)", "x·IF = ∫(Q₁·IF) dy + C"),
            ),
            keyTermsOrLaws = listOf(
                "Degree is NOT defined when a derivative sits inside sin(dy/dx), e^(y'), or ln(y').",
                "Watch sign of P when P has a minus sign (e.g., dy/dx − y tan x ⇒ P = −tan x).",
            ),
            examTraps = listOf(
                "Writing e^(−ln x) = −x instead of 1/x when simplifying Integrating Factor!",
                "Forgetting to substitute back v = y/x at the end of a homogeneous DE.",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_math_10",
            subject = "Mathematics",
            chapterNumber = 10,
            chapterTitle = "Vector Algebra",
            weightage = "High",
            revisionSummary = listOf(
                "Dot product gives a SCALAR (angle, projection, orthogonality check a·b = 0).",
                "Cross product gives a VECTOR perpendicular to both (area of triangle & parallelogram).",
                "Unit vector along a is â = a / |a|; vector of magnitude k along a is k·â.",
            ),
            formulas = listOf(
                FormulaItem("Magnitude & Unit Vector", "|a| = √(x²+y²+z²) | â = a / |a|", "Σl² = cos²α+cos²β+cos²γ = 1"),
                FormulaItem("Dot Product & Angle", "a·b = |a||b| cos θ", "a ⊥ b ⇔ a·b = 0"),
                FormulaItem("Projection of a on b", "Proj = (a · b) / |b|", "Vector proj: [(a·b)/|b|²]b"),
                FormulaItem("Cross Product & Areas", "|a × b| = |a||b| sin θ", "Δ = ½|a×b| | ||gm = |a×b|"),
                FormulaItem("Section Formula", "r = (mb + na) / (m + n)", "External: use minus"),
                FormulaItem("Lagrange Identity", "|a × b|² + (a · b)² = |a|²|b|²", "Fast MCQ identity"),
            ),
            keyTermsOrLaws = listOf(
                "Cross product is anti-commutative: a × b = −(b × a).",
                "If a + b + c = 0, use squaring trick |a + b + c|² = |a|² + |b|² + |c|² + 2(a·b + b·c + c·a).",
            ),
            examTraps = listOf(
                "Dividing by |a| instead of |b| when computing projection of a ON b.",
                "Forgetting the ½ factor in triangle area (½|AB × AC|).",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_math_11",
            subject = "Mathematics",
            chapterNumber = 11,
            chapterTitle = "Three-Dimensional Geometry",
            weightage = "High",
            revisionSummary = listOf(
                "Direction cosines satisfy l² + m² + n² = 1; direction ratios (a, b, c) are simply proportional to them.",
                "A line in 3D needs a point (a) and a direction vector (b): r = a + λb.",
                "Skew lines neither intersect nor run parallel — compute shortest distance using triple scalar formula.",
            ),
            formulas = listOf(
                FormulaItem("Direction Cosines", "l = a/√(a²+b²+c²)", "l² + m² + n² = 1"),
                FormulaItem("Line (Vector / Cartesian)", "r = a + λb | (x−x₁)/a = (y−y₁)/b = (z−z₁)/c", "Through 2 pts: b = a₂−a₁"),
                FormulaItem("Angle Between Lines", "cos θ = |b₁·b₂| / (|b₁||b₂|)", "⊥ if b₁·b₂ = 0"),
                FormulaItem("Shortest Dist. (Skew Lines)", "d = |(a₂−a₁)·(b₁×b₂)| / |b₁×b₂|", "d = 0 ⇒ intersecting"),
                FormulaItem("Dist. Between Parallel Lines", "d = |b × (a₂ − a₁)| / |b|", "Same direction vector b"),
            ),
            keyTermsOrLaws = listOf(
                "Convert non-standard equations like 2x − 1 = 3 − y into standard (x − 1/2)/(1/2) = (y − 3)/(−1) before reading DRs.",
                "Angle between x/y/z axes: DC of x-axis = (1, 0, 0).",
            ),
            examTraps = listOf(
                "Reading wrong sign for x₁, y₁, z₁ or forgetting coefficient of x must be +1 in Cartesian line form.",
                "Mixing up position vectors (a) and direction vectors (b) in skew-line shortest distance.",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_math_12",
            subject = "Mathematics",
            chapterNumber = 12,
            chapterTitle = "Linear Programming",
            weightage = "Core",
            revisionSummary = listOf(
                "Every LPP has linear objective function Z = ax + by subject to linear inequality constraints.",
                "Feasible region is ALWAYS convex; optimal value (max or min) lies at one of its corner points.",
                "For unbounded regions, draw open half-plane Z > M (for max) or Z < m (for min) to verify no common points exist.",
            ),
            formulas = listOf(
                FormulaItem("Objective Function", "Z = ax + by", "Evaluate at every corner"),
                FormulaItem("Unbounded Check (Max M)", "Check ax + by > M", "Overlap ⇒ NO maximum"),
                FormulaItem("Unbounded Check (Min m)", "Check ax + by < m", "Overlap ⇒ NO minimum"),
                FormulaItem("Non-Negative Constraints", "x ≥ 0,  y ≥ 0", "Restricts to Quadrant I"),
            ),
            keyTermsOrLaws = listOf(
                "If two adjacent corner points give the same optimal value, EVERY point on that segment is optimal.",
                "Test origin (0, 0) quickly to shade the correct half-plane side.",
            ),
            examTraps = listOf(
                "Assuming corner point value is always max/min for UNBOUNDED regions without verifying the half-plane test!",
                "Forgetting to draw solid vs dashed boundary lines for ≥ vs > inequalities.",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_math_13",
            subject = "Mathematics",
            chapterNumber = 13,
            chapterTitle = "Probability",
            weightage = "High",
            revisionSummary = listOf(
                "Conditional probability P(A|B) shrinks the sample space strictly to event B.",
                "Independent events satisfy P(A ∩ B) = P(A)·P(B); mutually exclusive events satisfy P(A ∩ B) = 0.",
                "Bayes' Theorem reverses conditional probability using Total Probability in the denominator.",
            ),
            formulas = listOf(
                FormulaItem("Conditional Probability", "P(A|B) = P(A ∩ B) / P(B)", "P(B) > 0"),
                FormulaItem("Multiplication Rule", "P(A ∩ B) = P(A)·P(B|A)", "Indep: P(A)·P(B)"),
                FormulaItem("Addition Rule", "P(A ∪ B) = P(A) + P(B) − P(A ∩ B)", "Complement: 1 − P(A)"),
                FormulaItem("Total Probability", "P(E) = Σ P(Aᵢ)·P(E|Aᵢ)", "Partition {Aᵢ}"),
                FormulaItem("Bayes' Theorem", "P(Aᵢ|E) = [P(Aᵢ)P(E|Aᵢ)] / ΣP(Aⱼ)P(E|Aⱼ)", "Draw a tree diagram!"),
                FormulaItem("Mean & Variance (RV)", "μ = Σxᵢpᵢ | σ² = Σxᵢ²pᵢ − μ²", "Σpᵢ = 1 always"),
            ),
            keyTermsOrLaws = listOf(
                "If A and B are independent, so are A' and B', A and B', and A' and B.",
                "'At least one' shortcut = 1 − P(none).",
            ),
            examTraps = listOf(
                "Confusing 'Mutually Exclusive' with 'Independent' — two positive-probability disjoint events are NEVER independent!",
                "Putting the wrong event in the denominator of P(A|B) — 'given that' always goes downstairs.",
            ),
        ),
    )
}
