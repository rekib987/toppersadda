package com.example.data.content

data class StudyChapter(
    val id: String,
    val subject: String,
    val track: String, // "Class 12 / JEE / NEET", "Class 11", "Class 10 Boards"
    val title: String,
    val weightage: String, // "High", "Core", "Medium"
    val estimatedHours: Int,
    val keyConcepts: List<String>,
    val formulasAndFacts: List<String>,
    val commonMistakes: List<String>,
    val revisionChecklist: List<String>,
    val recommendedChannelId: String,
)

object StudyMaterialCatalog {
    val tracks = listOf("All", "Class 12 / JEE / NEET", "Class 11", "Class 10 Boards")
    val subjects = listOf("All", "Physics", "Chemistry", "Mathematics", "Biology", "Science", "English")

    val chapters: List<StudyChapter> = listOf(
        // PHYSICS — Class 12 / JEE / NEET
        StudyChapter(
            id = "phy12_electrostatics",
            subject = "Physics",
            track = "Class 12 / JEE / NEET",
            title = "Electrostatics & Gauss's Law",
            weightage = "High",
            estimatedHours = 10,
            keyConcepts = listOf(
                "Coulomb's law gives vector force along the line joining two point charges; superposition applies strictly to forces and fields.",
                "Electric field lines never intersect, start at positive charges, end at negative charges, and stay perpendicular to conductor surfaces.",
                "Gauss's Law connects net outward flux through a closed Gaussian surface strictly to enclosed charge q_in / ε₀.",
                "Inside a solid conductor in electrostatic equilibrium, E = 0 and potential V is constant everywhere including the surface.",
            ),
            formulasAndFacts = listOf(
                "F = k·|q₁q₂| / r²   (k = 9 × 10⁹ N·m²/C²)",
                "Φ = ∮ E · dA = q_enclosed / ε₀",
                "E_dipole (axial) = 2kp / r³   |   E_dipole (equatorial) = kp / r³",
                "U = k·q₁q₂ / r   |   V = k·q / r   |   E = -dV / dr",
                "Capacitor Energy: U = ½CV² = Q² / (2C) = ½QV",
            ),
            commonMistakes = listOf(
                "Forgetting sign of charges when computing scalar potential V or potential energy U.",
                "Using Gauss's law to assume E depends only on q_enclosed (outside charges affect E, not net flux).",
                "Mixing up series and parallel capacitor formulas with resistor formulas.",
            ),
            revisionChecklist = listOf(
                "Derive E due to infinite line, plane sheet, and spherical shell using Gauss's Law.",
                "Practice 15 capacitor network and dielectric insertion problems.",
                "Revise equipotential surface sketches for dipoles and point charges.",
            ),
            recommendedChannelId = "pw_jee_wallah",
        ),
        StudyChapter(
            id = "phy12_current_mag",
            subject = "Physics",
            track = "Class 12 / JEE / NEET",
            title = "Current Electricity & Magnetism",
            weightage = "High",
            estimatedHours = 12,
            keyConcepts = listOf(
                "Drift velocity causes current in conductors; resistivity depends on material and temperature, not shape.",
                "Kirchhoff's Junction Rule (charge conservation) and Loop Rule (energy conservation) solve any resistor network.",
                "Moving charges create magnetic fields (Biot-Savart & Ampere's Law) and experience Lorentz force perpendicular to velocity.",
                "Faraday's law relates induced EMF to rate of change of magnetic flux; Lenz's law enforces energy conservation.",
            ),
            formulasAndFacts = listOf(
                "I = n·e·A·v_d   |   R = ρL / A   |   P = V² / R = I²R",
                "B (long straight wire) = μ₀I / (2πr)",
                "B (solenoid interior) = μ₀nI",
                "F = q(E + v × B)   |   r_circular = mv / (qB)",
                "ε = -N · (dΦ_B / dt)   |   ε_motional = B·l·v",
            ),
            commonMistakes = listOf(
                "Confusing terminal voltage (V = E - Ir during discharging) with charging (V = E + Ir).",
                "Forgetting right-hand rule direction flip for negatively charged particles like electrons.",
                "Ignoring internal resistance when reading voltmeter across a battery.",
            ),
            revisionChecklist = listOf(
                "Solve Wheatstone bridge and meter bridge numericals cleanly.",
                "Memorize galvanometer-to-ammeter (shunt) and voltmeter conversions.",
                "Trace Lenz's law direction for 10 coil-magnet cases.",
            ),
            recommendedChannelId = "pw_alakh_pandey",
        ),
        StudyChapter(
            id = "phy12_optics_modern",
            subject = "Physics",
            track = "Class 12 / JEE / NEET",
            title = "Optics & Modern Physics",
            weightage = "High",
            estimatedHours = 11,
            keyConcepts = listOf(
                "Modern Physics is the highest ROI unit for JEE & NEET — fast formulas, minimal trap math, guaranteed questions.",
                "Photoelectric effect proves particle nature of light: K_max depends on frequency, photocurrent depends on intensity.",
                "Bohr model quantizes angular momentum L = nh / (2π) and gives discrete hydrogen emission spectra.",
                "Young's Double Slit Experiment (YDSE) produces interference fringes with equal width β = λD / d.",
            ),
            formulasAndFacts = listOf(
                "1/f = 1/v - 1/u (lens)   |   1/f = 1/v + 1/u (mirror)",
                "Lens Maker: 1/f = (n - 1)(1/R₁ - 1/R₂)",
                "Einstein Photoelectric: hν = Φ₀ + K_max = Φ₀ + eV₀",
                "de Broglie: λ = h / p = h / √(2mK) ≈ 12.27 / √V  Å (electrons)",
                "E_n (Hydrogen) = -13.6 / n² eV   |   N = N₀ · e^(-λt)",
            ),
            commonMistakes = listOf(
                "Applying New Cartesian sign convention inconsistently for u, v, and f.",
                "Using Joules instead of eV (remember 1 eV = 1.6 × 10⁻¹⁹ J, hc ≈ 12400 eV·Å).",
                "Mixing up thin-lens magnification sign (+v/u) with mirror magnification (-v/u).",
            ),
            revisionChecklist = listOf(
                "Draw ray diagrams for compound microscope & astronomical telescope.",
                "Practice 20 photoelectric & Bohr spectrum energy-transition problems.",
                "Revise nuclear binding energy curve and logic gates truth tables.",
            ),
            recommendedChannelId = "rwa_cbse_11_12",
        ),

        // PHYSICS — Class 11
        StudyChapter(
            id = "phy11_mechanics",
            subject = "Physics",
            track = "Class 11",
            title = "Kinematics, Laws of Motion & Work-Energy",
            weightage = "High",
            estimatedHours = 12,
            keyConcepts = listOf(
                "Separate horizontal and vertical axes in projectile motion: a_x = 0, a_y = -g.",
                "Always draw Free Body Diagrams (FBDs) isolating one body at a time before writing ΣF = ma.",
                "Work-Energy Theorem (W_all = ΔK) solves variable-force and curved-path questions much faster than kinematics.",
                "Conserve linear momentum whenever net external force along that axis is zero (collisions, recoil).",
            ),
            formulasAndFacts = listOf(
                "v = u + at   |   s = ut + ½at²   |   v² = u² + 2as",
                "Projectile: R = u²sin(2θ)/g   |   H = u²sin²θ/(2g)",
                "Static Friction: f_s ≤ μ_s·N   |   Kinetic: f_k = μ_k·N",
                "W_net = ΔK = ½mv² - ½mu²   |   Power P = F · v",
                "Circular motion: a_c = v²/r = ω²r",
            ),
            commonMistakes = listOf(
                "Using static friction formula f = μ_s N when the body is actually stationary below max limit.",
                "Forgetting normal force changes on inclined planes (N = mg cosθ) or inside accelerating lifts.",
                "Applying momentum conservation in only one dimension without resolving components.",
            ),
            revisionChecklist = listOf(
                "Practice 10 pulley-block and wedge-friction FBD setups.",
                "Solve vertical circular motion critical speed at bottom (√5gR) and top (√gR).",
                "Master elastic vs inelastic collision velocity shortcuts.",
            ),
            recommendedChannelId = "pw_uday_11",
        ),
        StudyChapter(
            id = "phy11_rotation_thermo",
            subject = "Physics",
            track = "Class 11",
            title = "Rotational Motion & Thermodynamics",
            weightage = "High",
            estimatedHours = 11,
            keyConcepts = listOf(
                "Parallel and perpendicular axis theorems let you compute moment of inertia rapidly.",
                "If net external torque about an axis is zero, angular momentum L = Iω stays strictly conserved.",
                "First Law of Thermodynamics tracks heat Q, work W, and internal energy ΔU (which depends ONLY on temperature for ideal gas).",
                "Isothermal (T const), Adiabatic (Q = 0), Isobaric (P const), Isochoric (V const) each have clean PV curves.",
            ),
            formulasAndFacts = listOf(
                "τ = r × F = Iα   |   L = r × p = Iω   |   K_rot = ½Iω²",
                "I_rod(center) = ML²/12   |   I_disc = MR²/2   |   I_sphere = 2MR²/5",
                "First Law: Q = ΔU + W   (Physics convention: W by gas)",
                "ΔU = nC_vΔT   |   C_p - C_v = R   |   PV^γ = constant (adiabatic)",
                "Carnot Efficiency: η = 1 - T_cold / T_hot  (Kelvin!)",
            ),
            commonMistakes = listOf(
                "Mixing up Chemistry (W on gas) and Physics (W by gas) sign conventions in Q = ΔU + W.",
                "Plugging Celsius instead of Kelvin into Carnot efficiency or PV = nRT.",
                "Using I_sphere = MR²/2 instead of 2MR²/5 (solid) or 2MR²/3 (hollow).",
            ),
            revisionChecklist = listOf(
                "Compare rolling acceleration down an incline for ring, disc, and sphere.",
                "Sketch all 4 thermodynamic processes on a single P-V graph.",
                "Revise degrees of freedom (f = 3, 5, 6) for monoatomic & diatomic gases.",
            ),
            recommendedChannelId = "pw_ncert_wallah",
        ),

        // CHEMISTRY — Class 12 / JEE / NEET
        StudyChapter(
            id = "chem12_physical",
            subject = "Chemistry",
            track = "Class 12 / JEE / NEET",
            title = "Solutions, Electrochemistry & Kinetics",
            weightage = "High",
            estimatedHours = 10,
            keyConcepts = listOf(
                "Colligative properties depend solely on the number of solute particles — always multiply by van 't Hoff factor i for electrolytes!",
                "Nernst equation predicts cell EMF under non-standard concentrations and links directly to ΔG and equilibrium constant K.",
                "First-order reactions have a constant half-life independent of initial concentration — a top exam favorite.",
            ),
            formulasAndFacts = listOf(
                "ΔT_b = i·K_b·m   |   ΔT_f = i·K_f·m   |   π = i·C·R·T",
                "E_cell = E°_cell - (0.0591 / n) · log Q   (at 298 K)",
                "ΔG° = -nFE°_cell = -2.303·RT·log K",
                "First Order: k = (2.303 / t) · log([A]₀ / [A])   |   t₁/₂ = 0.693 / k",
                "Arrhenius: ln(k₂ / k₁) = (E_a / R) · (1/T₁ - 1/T₂)",
            ),
            commonMistakes = listOf(
                "Forgetting van 't Hoff factor i (e.g., i = 2 for NaCl, i = 3 for BaCl₂, i = 4 for K₃[Fe(CN)₆]).",
                "Mismatching units of R (8.314 J/mol·K vs 0.0821 L·atm/mol·K) and activation energy (kJ vs J).",
                "Mixing up anode (oxidation, negative in galvanic) and cathode (reduction).",
            ),
            revisionChecklist = listOf(
                "Solve 15 Nernst + Faraday's law electrolysis problems.",
                "Memorize zero-order and first-order graph slopes and intercepts.",
                "Revise positive vs negative deviations from Raoult's law with examples.",
            ),
            recommendedChannelId = "pw_ncert_wallah",
        ),
        StudyChapter(
            id = "chem12_organic",
            subject = "Chemistry",
            track = "Class 12 / JEE / NEET",
            title = "Named Reactions & Organic Mechanisms",
            weightage = "High",
            estimatedHours = 12,
            keyConcepts = listOf(
                "Stability of carbocations (3° > 2° > 1° > methyl; resonance > hyperconjugation > inductive) drives most SN1/E1 reactions.",
                "Always read NCERT reagents carefully — one reagent change flips oxidation, reduction, or stereochemistry.",
                "Group named reactions by conversion type (Carbonyls, Amines, Phenols, Haloalkanes) using one single wall chart.",
            ),
            formulasAndFacts = listOf(
                "Aldol: Aldehyde/ketone with α-H + dil. NaOH → β-hydroxy carbonyl",
                "Cannizzaro: No α-H + conc. NaOH → alcohol + carboxylate salt",
                "Reimer-Tiemann: Phenol + CHCl₃ + aq. NaOH → salicylaldehyde",
                "Hoffmann Bromamide: R-CONH₂ + Br₂ + 4NaOH → R-NH₂ (one C less!)",
                "Distinguishing Tests: Tollens, Fehling, Iodoform, Lucas, Hinsberg",
            ),
            commonMistakes = listOf(
                "Forgetting Hoffmann bromamide drops one carbon atom from the chain.",
                "Confusing Markownikoff vs anti-Markownikoff (peroxide effect works strictly for HBr!).",
                "Ignoring resonance and ortho-effect when ranking acidity/basicity of aromatic compounds.",
            ),
            revisionChecklist = listOf(
                "Create a 2-page flash sheet of all 25 NCERT named reactions + reagents.",
                "Practice 10 multi-step road-map conversions (A → B → C).",
                "Drill distinguishing chemical tests for aldehydes, ketones, alcohols, and amines.",
            ),
            recommendedChannelId = "next_toppers_12_sci",
        ),
        StudyChapter(
            id = "chem12_coordination",
            subject = "Chemistry",
            track = "Class 12 / JEE / NEET",
            title = "Coordination Compounds & d/f Block",
            weightage = "High",
            estimatedHours = 8,
            keyConcepts = listOf(
                "Crystal Field Theory (CFT) explains color, magnetic moment, and inner vs outer orbital hybridization via ligand strength.",
                "Strong field ligands (CN⁻, CO, NH₃ in Co³⁺) force pairing (low spin); weak field ligands (F⁻, Cl⁻, H₂O) usually stay high spin.",
                "Lanthanoid contraction causes 4d and 5d transition series (e.g., Zr & Hf) to share nearly identical radii.",
            ),
            formulasAndFacts = listOf(
                "Spin-only Magnetic Moment: μ = √(n(n + 2))  BM",
                "Spectrochemical order: I⁻ < Br⁻ < Cl⁻ < F⁻ < OH⁻ < H₂O < NH₃ < en < CN⁻ < CO",
                "CFSE (octahedral) = (-0.4·t₂g + 0.6·e_g)Δ_o",
                "KMnO₄ oxidizes in acidic (Mn²⁺), neutral (MnO₂), alkaline (MnO₄²⁻) media",
            ),
            commonMistakes = listOf(
                "Counting bidentate ligands like 'en' as coordination number 1 instead of 2.",
                "Forgetting IUPAC alphabetical ordering of ligands ignores prefixes like di-, tri-.",
                "Forgetting s-electrons are removed BEFORE d-electrons when forming transition metal cations.",
            ),
            revisionChecklist = listOf(
                "Calculate hybridization, geometry, and BM moment for 12 classic complexes.",
                "Revise all geometrical & optical isomerism cases (Ma₂b₂, M(AA)₂b₂).",
                "Read NCERT d- & f-block trends and K₂Cr₂O₇/KMnO₄ reactions verbatim.",
            ),
            recommendedChannelId = "pw_neet_wallah",
        ),

        // MATHEMATICS — Class 12 / JEE
        StudyChapter(
            id = "math12_calculus",
            subject = "Mathematics",
            track = "Class 12 / JEE / NEET",
            title = "Calculus: Limits, Derivatives & Integrals",
            weightage = "High",
            estimatedHours = 16,
            keyConcepts = listOf(
                "Calculus contributes ~35–40% of Class 12 Boards & JEE Mathematics — daily timed practice is non-negotiable.",
                "King's Property ∫₀ᵃ f(x)dx = ∫₀ᵃ f(a-x)dx breaks almost half of JEE definite integration problems instantly.",
                "For Applications of Derivatives, check both critical points (f'(x)=0) AND boundary endpoints for global extrema.",
            ),
            formulasAndFacts = listOf(
                "lim (x→0) (sin x)/x = 1   |   lim (x→0) (eˣ - 1)/x = 1",
                "Product: (uv)' = u'v + uv'   |   Quotient: (u/v)' = (u'v - uv')/v²",
                "∫ u·v dx = u∫v dx - ∫(u'∫v dx) dx   (ILATE rule)",
                "Linear DE: dy/dx + Py = Q  ⇒  IF = e^(∫P dx),  y·IF = ∫(Q·IF) dx",
                "King's Rule: ∫ₐᵇ f(x) dx = ∫ₐᵇ f(a + b - x) dx",
            ),
            commonMistakes = listOf(
                "Forgetting '+ C' in indefinite integration board answers (costs easy half-marks!).",
                "Skipping absolute value bars around log|x| or area below the x-axis.",
                "Applying L'Hôpital's rule without verifying 0/0 or ∞/∞ indeterminate form first.",
            ),
            revisionChecklist = listOf(
                "Memorize every standard integral and trig substitution pattern.",
                "Solve 10 definite integral King's rule & Leibniz rule questions.",
                "Master all 3 Differential Equation types: variable separable, homogeneous, linear.",
            ),
            recommendedChannelId = "pw_jee_wallah",
        ),
        StudyChapter(
            id = "math12_vectors_3d",
            subject = "Mathematics",
            track = "Class 12 / JEE / NEET",
            title = "Matrices, Determinants, Vectors & 3D",
            weightage = "High",
            estimatedHours = 10,
            keyConcepts = listOf(
                "Vectors & 3D Geometry are high-scoring visual chapters with predictable step-by-step templates.",
                "Dot product gives angle & projection; Cross product gives perpendicular normal vector & triangle/parallelogram area.",
                "Consistent matrix row operations and adjoint properties crack board 5-mark questions cleanly.",
            ),
            formulasAndFacts = listOf(
                "A⁻¹ = adj(A) / |A|   |   |adj(A)| = |A|^(n-1)",
                "a · b = |a||b|cosθ   |   |a × b| = |a||b|sinθ",
                "Projection of a on b = (a · b) / |b|",
                "Shortest Distance (skew lines) = |(a₂-a₁) · (b₁×b₂)| / |b₁×b₂|",
                "P(A|B) = P(A∩B) / P(B)   |   Bayes' Theorem for reverse probability",
            ),
            commonMistakes = listOf(
                "Swapping direction vectors (b) and position vectors (a) in skew-line shortest distance.",
                "Forgetting k-scaling rule |kA| = kⁿ|A| (where n is matrix order).",
                "Mixing up mutually exclusive events (P(A∩B)=0) vs independent events (P(A∩B)=P(A)P(B)).",
            ),
            revisionChecklist = listOf(
                "Practice 5 system-of-linear-equations matrix method questions.",
                "Revise Bayes' theorem tree-diagram approach for full clarity.",
                "Solve 10 skew-line distance and image-of-point 3D problems.",
            ),
            recommendedChannelId = "rwa_tuition",
        ),

        // BIOLOGY — NEET & Class 12
        StudyChapter(
            id = "bio12_genetics",
            subject = "Biology",
            track = "Class 12 / JEE / NEET",
            title = "Genetics & Molecular Basis of Inheritance",
            weightage = "High",
            estimatedHours = 11,
            keyConcepts = listOf(
                "NEET Biology rewards 100% NCERT mastery — every diagram caption, table, and bolded exception matters.",
                "Semi-conservative DNA replication runs strictly 5' → 3'; leading strand is continuous, lagging strand uses Okazaki fragments.",
                "Lac operon stays OFF by default (repressor bound to operator) and switches ON when lactose/allolactose induces it.",
            ),
            formulasAndFacts = listOf(
                "Chargaff's Rule: A = T,  G = C   ⇒   (A + G) / (T + C) = 1",
                "Central Dogma: DNA →(transcription)→ mRNA →(translation)→ Protein",
                "Monohybrid F₂ ratio = 3:1 (geno 1:2:1)   |   Dihybrid = 9:3:3:1",
                "Hardy-Weinberg: p² + 2pq + q² = 1   |   p + q = 1",
                "Start codon: AUG (Met)   |   Stop codons: UAA, UAG, UGA",
            ),
            commonMistakes = listOf(
                "Mixing up coding strand sequence with template strand when writing mRNA (mRNA matches coding strand with U replacing T!).",
                "Confusing autosomal vs X-linked pedigree inheritance patterns.",
                "Forgetting linkage reduces recombination frequency below 50%.",
            ),
            revisionChecklist = listOf(
                "Re-read both Genetics NCERT chapters highlighting every scientist & year.",
                "Practice 20 pedigree chart & Punnett ratio MCQs.",
                "Review biotechnology steps (PCR, restriction enzymes, pBR322 vector).",
            ),
            recommendedChannelId = "pw_neet_wallah",
        ),
        StudyChapter(
            id = "bio11_physiology",
            subject = "Biology",
            track = "Class 11",
            title = "Cell Biology & Human Physiology",
            weightage = "High",
            estimatedHours = 12,
            keyConcepts = listOf(
                "Meiosis I is reductional (2n → n) with crossing over in Pachytene; Meiosis II is equational like mitosis.",
                "Cardiac cycle lasts 0.8 seconds; SA node acts as pacemaker sending impulses to AV node → Bundle of His → Purkinje fibers.",
                "Nephron counter-current mechanism concentrates urine via Henle's loop and vasa recta osmotic gradient.",
            ),
            formulasAndFacts = listOf(
                "Cardiac Output = Stroke Volume (70 mL) × Heart Rate (72/min) ≈ 5 L/min",
                "Vital Capacity (VC) = ERV + TV + IRV",
                "Normal GFR = 125 mL/min  (180 L/day, 99% reabsorbed!)",
                "Prophase I order: Leptotene → Zygotene → Pachytene → Diplotene → Diakinesis",
            ),
            commonMistakes = listOf(
                "Confusing Mitosis (equational) with Meiosis I phases and chiasmata vs crossing-over stages.",
                "Mixing up hormone source vs target organ (e.g., ADH produced in hypothalamus, released by posterior pituitary).",
                "Forgetting right shift of O₂-Hb dissociation curve (high CO₂, H⁺, temperature, low pH).",
            ),
            revisionChecklist = listOf(
                "Sketch labeled nephron, heart conduction, and sarcomere diagrams.",
                "Create a one-page endocrine gland → hormone → disorder chart.",
                "Review NCERT summary lines for every physiology chapter.",
            ),
            recommendedChannelId = "ncert_official",
        ),

        // CLASS 10 BOARDS
        StudyChapter(
            id = "c10_science_core",
            subject = "Science",
            track = "Class 10 Boards",
            title = "Light, Electricity & Chemical Reactions",
            weightage = "High",
            estimatedHours = 10,
            keyConcepts = listOf(
                "Always balance chemical equations with state symbols (s), (l), (g), (aq) for full CBSE board marks.",
                "Practice ray diagrams with a sharp pencil & ruler — mark arrow directions and focal lengths neatly.",
                "In Electricity, state formulas first, substitute with SI units, and box the final answer with its unit.",
            ),
            formulasAndFacts = listOf(
                "Mirror: 1/f = 1/v + 1/u   |   Lens: 1/f = 1/v - 1/u   |   P = 1/f(m)",
                "Ohm's Law: V = IR   |   Series: R_s = R₁ + R₂   |   Parallel: 1/R_p = 1/R₁ + 1/R₂",
                "Joule Heating: H = I²Rt   |   Commercial Unit: 1 kWh = 3.6 × 10⁶ J",
                "pH Scale: < 7 acidic, = 7 neutral, > 7 basic (baking soda, washing soda, POP)",
            ),
            commonMistakes = listOf(
                "Forgetting arrows on incident/reflected light rays in board ray diagrams.",
                "Writing power of lens in diopters using focal length in cm instead of meters!",
                "Confusing oxidation (gain O / lose H / lose e⁻) and reduction.",
            ),
            revisionChecklist = listOf(
                "Revise all 5 types of chemical reactions with one textbook example each.",
                "Practice 10 Life Processes & Human Eye labeled diagrams.",
                "Solve last 5 years of CBSE Electricity & Light numericals.",
            ),
            recommendedChannelId = "next_toppers_main",
        ),
        StudyChapter(
            id = "c10_maths_core",
            subject = "Mathematics",
            track = "Class 10 Boards",
            title = "Trigonometry, Quadratics & Triangles",
            weightage = "High",
            estimatedHours = 9,
            keyConcepts = listOf(
                "Memorize exact trig values for 0°, 30°, 45°, 60°, 90° and all 3 Pythagorean identities.",
                "For Quadratic word problems, define 'x' explicitly, form the equation, verify roots reject negative length/time.",
                "BPT (Thales' Theorem) and AA/SAS/SSS similarity rules unlock almost every proof question.",
            ),
            formulasAndFacts = listOf(
                "sin²θ + cos²θ = 1   |   1 + tan²θ = sec²θ   |   1 + cot²θ = cosec²θ",
                "Quadratic Formula: x = (-b ± √(b² - 4ac)) / (2a)",
                "Discriminant D = b² - 4ac  (>0 real distinct, =0 equal, <0 no real)",
                "AP: a_n = a + (n - 1)d   |   S_n = (n/2)[2a + (n - 1)d]",
                "Surface Area & Volume: keep π = 22/7 or 3.14 exactly as stated in question",
            ),
            commonMistakes = listOf(
                "Not showing 'Given / To Prove / Construction / Proof' structure in geometry theorems.",
                "Rounding intermediate decimal steps too early in Surface Area & Volume.",
                "Forgetting to check both positive and negative roots in quadratic equations.",
            ),
            revisionChecklist = listOf(
                "Prove √2 is irrational and BPT theorem cleanly from memory.",
                "Practice 12 Heights & Distances angle of elevation/depression problems.",
                "Drill Mean (assumed/step-deviation), Median, and Mode tables.",
            ),
            recommendedChannelId = "pw_foundation",
        ),

        // ENGLISH & PRESENTATION
        StudyChapter(
            id = "eng_scoring",
            subject = "English",
            track = "Class 12 / JEE / NEET",
            title = "Reading, Writing Formats & Answer Presentation",
            weightage = "Core",
            estimatedHours = 6,
            keyConcepts = listOf(
                "English boosts your overall board percentage effortlessly when writing formats and word limits are crisp.",
                "Always enclose Notice, Invitation, and Classified Ads inside neat ruled boxes drawn with a ruler.",
                "For literature long answers: Opening thesis line → 2–3 textual evidences with keywords underlined → concluding insight.",
            ),
            formulasAndFacts = listOf(
                "Notice Limit: ~50 words (Name of org, NOTICE, Date, Heading, Body, Signature)",
                "Letter to Editor: Sender → Date → Receiver → Subject → Salutation → 3 Paras → Close",
                "Reading Passage Hack: Skim questions first, then scan passage paragraphs systematically",
            ),
            commonMistakes = listOf(
                "Exceeding the word limit (hurts presentation and eats reading/literature time).",
                "Mixing informal tone into formal letters, notices, or analytical reports.",
                "Skipping character names, poet names, or poetic devices in extract answers.",
            ),
            revisionChecklist = listOf(
                "Memorize exact formats for Notice, Letter, Article, and Report writing.",
                "List literary devices (metaphor, alliteration, irony, personification) for every poem.",
                "Attempt 2 full timed 3-hour English sample papers before boards.",
            ),
            recommendedChannelId = "science_and_fun_edu",
        ),
    )
}
