package com.example.data.content

object ChemistryRevisionNotesPart {
    val notes: List<ChapterRevisionNote> = listOf(
        ChapterRevisionNote(
            id = "rn_chem_1",
            subject = "Chemistry",
            chapterNumber = 1,
            chapterTitle = "Solutions",
            weightage = "High",
            revisionSummary = listOf(
                "Molality (m), mole fraction (χ), and % w/w are temperature-independent; Molarity (M) varies with T.",
                "Raoult's law predicts vapor pressure of ideal solutions; positive/negative deviations yield minimum/maximum boiling azeotropes.",
                "Colligative properties depend solely on particle count — always multiply by van 't Hoff factor i for electrolytes.",
                "Henry's law states gas solubility increases with pressure and decreases as temperature rises.",
            ),
            formulas = listOf(
                FormulaItem("Molarity / Molality", "M = n/V(L) | m = n/W_solvent(kg)", "M₁V₁ = M₂V₂"),
                FormulaItem("Henry's Law", "p = K_H · χ", "Higher K_H ⇒ lower solubility"),
                FormulaItem("Raoult's Law", "p = p₁°χ₁ + p₂°χ₂", "RLVP: (p°−p)/p° = i·χ_solute"),
                FormulaItem("Boiling Point Elevation", "ΔT_b = i · K_b · m", "T_b = T_b° + ΔT_b"),
                FormulaItem("Freezing Point Depression", "ΔT_f = i · K_f · m", "T_f = T_f° − ΔT_f"),
                FormulaItem("Osmotic Pressure", "π = i · C · R · T", "Best for macromolecules"),
                FormulaItem("van 't Hoff Factor", "i = M_normal / M_abnormal", "Dissoc: i = 1 + (n−1)α"),
            ),
            keyTermsOrLaws = listOf(
                "Positive dev (ΔH>0, ΔV>0): ethanol + acetone. Negative dev (ΔH<0, ΔV<0): CHCl₃ + acetone.",
                "Isotonic solutions have equal osmotic pressure π₁ = π₂.",
            ),
            examTraps = listOf(
                "Forgetting van 't Hoff factor i (NaCl = 2, BaCl₂ = 3, K₄[Fe(CN)₆] = 5).",
                "Using solution mass instead of SOLVENT mass in kg for molality.",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_chem_2",
            subject = "Chemistry",
            chapterNumber = 2,
            chapterTitle = "Electrochemistry",
            weightage = "High",
            revisionSummary = listOf(
                "Galvanic cell: Anode is oxidation (−ve), Cathode is reduction (+ve). Always E°_cell = E°_cathode − E°_anode.",
                "Nernst equation computes cell potential at non-standard concentrations and temperature.",
                "Molar conductivity Λₘ increases on dilution for both strong and weak electrolytes (sharply for weak).",
                "Kohlrausch's Law calculates Λₘ° of weak electrolytes by summing independent ionic contributions.",
            ),
            formulas = listOf(
                FormulaItem("Standard Cell EMF", "E°_cell = E°_cathode − E°_anode", "Both as reduction potentials"),
                FormulaItem("Nernst Equation (298 K)", "E = E° − (0.0591 / n) log Q", "Pure solid/liq = 1 in Q"),
                FormulaItem("Gibbs & Equilibrium", "ΔG° = −nFE° = −2.303 RT log K", "F = 96500 C/mol"),
                FormulaItem("Molar Conductivity", "Λₘ = (κ × 1000) / M", "Unit: S·cm²·mol⁻¹"),
                FormulaItem("Debye-Hückel & Kohlrausch", "Λₘ = Λₘ° − A√c | α = Λₘ/Λₘ°", "Kₐ = cα²/(1−α)"),
                FormulaItem("Faraday's First Law", "w = Z·I·t = (M·I·t) / (n·F)", "1 F deposits 1 eq. weight"),
            ),
            keyTermsOrLaws = listOf(
                "Specific conductivity κ decreases on dilution while Λₘ increases.",
                "Lead-acid battery discharges forming PbSO₄ at both electrodes.",
            ),
            examTraps = listOf(
                "Using n = 1 when balancing Zn + 2Ag⁺ (correct n = 2!).",
                "Including solid metals or pure H₂O inside reaction quotient Q.",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_chem_3",
            subject = "Chemistry",
            chapterNumber = 3,
            chapterTitle = "Chemical Kinetics",
            weightage = "High",
            revisionSummary = listOf(
                "Order of reaction is experimental (can be 0, fraction, negative); molecularity is theoretical (positive integer ≤ 3).",
                "Zero-order half-life depends on [A]₀; first-order half-life is strictly CONSTANT.",
                "Catalyst lowers activation energy Eₐ providing an alternate pathway without changing ΔH or equilibrium constant.",
            ),
            formulas = listOf(
                FormulaItem("Rate Law & Unit of k", "Rate = k[A]ˣ[B]ʸ", "Unit: (mol/L)^(1−n)·s⁻¹"),
                FormulaItem("Zero-Order Integrated", "k = ([A]₀ − [A]) / t", "t₁/₂ = [A]₀ / (2k)"),
                FormulaItem("First-Order Integrated", "k = (2.303/t) log([A]₀/[A])", "t₁/₂ = 0.693 / k"),
                FormulaItem("First-Order Shortcuts", "t₉₉.₉% ≈ 10·t₁/₂ | t₇₅% = 2·t₁/₂", "t₉₀% = 3.32·t₁/₂"),
                FormulaItem("Arrhenius Equation", "ln(k₂/k₁) = (Eₐ/R)(1/T₁ − 1/T₂)", "log form uses 2.303R"),
                FormulaItem("Slope of ln k vs 1/T", "Slope = −Eₐ / R", "Intercept = ln A"),
            ),
            keyTermsOrLaws = listOf(
                "Pseudo-first-order example: acid hydrolysis of ester in excess water.",
                "Gas-phase 1st-order: replace [A]₀/[A] with Pᵢ / (2Pᵢ − P_total).",
            ),
            examTraps = listOf(
                "Mixing up Eₐ in kJ/mol with R = 8.314 J/mol·K (always multiply kJ by 10³).",
                "Confusing molecularity with overall reaction order for multi-step mechanisms.",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_chem_4",
            subject = "Chemistry",
            chapterNumber = 4,
            chapterTitle = "d- and f-Block Elements",
            weightage = "High",
            revisionSummary = listOf(
                "Transition metals form colored ions (d–d transitions), variable oxidation states, alloys, and good catalysts.",
                "Lanthanoid contraction (poor 4f shielding) makes 4d and 5d pairs (Zr/Hf, Nb/Ta) nearly identical in size.",
                "KMnO₄ is a strong purple oxidizer; K₂Cr₂O₇ is orange in acid and turns yellow chromate (CrO₄²⁻) in base.",
            ),
            formulas = listOf(
                FormulaItem("Spin-Only Magnetic Moment", "μ = √[n(n + 2)]  BM", "n = unpaired d-electrons"),
                FormulaItem("Cr / Cu Exceptions", "Cr: [Ar] 3d⁵ 4s¹ | Cu: [Ar] 3d¹⁰ 4s¹", "Half/full-filled stability"),
                FormulaItem("KMnO₄ (Acid / Neutral / Base)", "Mn²⁺ | MnO₂ | MnO₄²⁻", "n-factor: 5 | 3 | 1"),
                FormulaItem("K₂Cr₂O₇ (Acidic)", "Cr₂O₇²⁻ + 14H⁺ + 6e⁻ → 2Cr³⁺ + 7H₂O", "n-factor = 6"),
            ),
            keyTermsOrLaws = listOf(
                "Zn, Cd, Hg are d-block elements but NOT transition elements (filled d¹⁰ in ground & common +2 state).",
                "Chromate ⇌ Dichromate equilibrium shifts orange in H⁺ and yellow in OH⁻.",
            ),
            examTraps = listOf(
                "Remove 4s electrons BEFORE 3d electrons when writing cation configurations (e.g., Fe²⁺ = 3d⁶).",
                "Sc³⁺, Ti⁴⁺, Zn²⁺, Cu⁺ are colorless/diamagnetic because n = 0 unpaired electrons.",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_chem_5",
            subject = "Chemistry",
            chapterNumber = 5,
            chapterTitle = "Coordination Compounds",
            weightage = "High",
            revisionSummary = listOf(
                "Werner's theory: primary valency = oxidation state (ionizable); secondary valency = coordination number (directional).",
                "Spectrochemical series ranks ligands from weak-field (high spin) to strong-field (low spin, forces pairing).",
                "Metal carbonyls show synergic bonding (σ donation + π back-donation), strengthening M–C and weakening C–O.",
            ),
            formulas = listOf(
                FormulaItem("Spectrochemical Series", "I⁻<Br⁻<Cl⁻<F⁻<OH⁻<H₂O<NH₃<en<CN⁻<CO", "Weak → Strong field"),
                FormulaItem("Octahedral CFSE", "CFSE = (−0.4·t₂g + 0.6·e_g)Δ₀", "+ n_p·P (pairing)"),
                FormulaItem("Tetrahedral Splitting", "Δₜ ≈ (4/9)·Δ₀", "Always high spin"),
                FormulaItem("Magnetic Moment", "μ = √[n(n + 2)] BM", "e.g., n=4 ⇒ 4.90 BM"),
                FormulaItem("Common Geometries (CN 4 / 6)", "sp³ (tet) / dsp² (sq. planar)", "CN 6: d²sp³ / sp³d²"),
            ),
            keyTermsOrLaws = listOf(
                "Bidentate ligands: en, ox²⁻ (count 2 toward CN); hexadentate: EDTA⁴⁻ (CN = 6).",
                "Optical isomerism occurs in [M(en)₃]³⁺ and cis-[M(en)₂Cl₂]⁺ (trans is optically inactive).",
            ),
            examTraps = listOf(
                "Alphabetize ligands ignoring di-, tri-, bis-, tris- prefixes in IUPAC names.",
                "Count 'en' as coordination number 2 per ligand, NOT 1.",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_chem_6",
            subject = "Chemistry",
            chapterNumber = 6,
            chapterTitle = "Haloalkanes & Haloarenes",
            weightage = "High",
            revisionSummary = listOf(
                "SN2: single-step, concerted backside attack, Walden inversion, rate = k[RX][Nu⁻], favored by 1° RX & polar aprotic.",
                "SN1: two-step via planar carbocation, racemization, rate = k[RX], favored by 3° RX & polar protic.",
                "Aryl halides resist nucleophilic substitution due to C–X partial double bond (resonance) & sp² carbon.",
            ),
            formulas = listOf(
                FormulaItem("SN1 Reactivity", "3° > 2° > 1° > CH₃X", "RI > RBr > RCl > RF"),
                FormulaItem("SN2 Reactivity", "CH₃X > 1° > 2° > 3°", "Less steric hindrance"),
                FormulaItem("Wurtz / Fittig", "2RX + 2Na → R–R (dry ether)", "Wurtz-Fittig gives Ar–R"),
                FormulaItem("Finkelstein / Swarts", "RCl + NaI → RI | RBr + AgF → RF", "Halogen exchange"),
                FormulaItem("Zaitsev (Saytzeff) Rule", "Alc. KOH → more substituted alkene", "Dehydrohalogenation"),
            ),
            keyTermsOrLaws = listOf(
                "KCN gives cyanides (R–CN); AgCN gives isocyanides (R–NC). KNO₂ → R–ONO; AgNO₂ → R–NO₂.",
                "Grignard reagent RMgX must be kept strictly anhydrous (reacts violently with H₂O).",
            ),
            examTraps = listOf(
                "Aq. KOH causes SUBSTITUTION (alcohol), while Alc. KOH causes ELIMINATION (alkene).",
                "Anti-Markovnikov peroxide effect works strictly for HBr, NOT HCl or HI.",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_chem_7",
            subject = "Chemistry",
            chapterNumber = 7,
            chapterTitle = "Alcohols, Phenols & Ethers",
            weightage = "High",
            revisionSummary = listOf(
                "Phenols are stronger acids than alcohols because phenoxide ion is resonance-stabilized; electron-withdrawing groups boost acidity.",
                "Lucas test (conc. HCl + anhy. ZnCl₂): 3° immediate turbidity, 2° ~5 min, 1° only on heating.",
                "Williamson synthesis makes ethers via SN2 of alkoxide + 1° alkyl halide (never use 3° halide).",
            ),
            formulas = listOf(
                FormulaItem("Acidity Order", "p-nitrophenol > phenol > H₂O > ROH", "EDG lowers acidity"),
                FormulaItem("Kolbe's Reaction", "Phenol + NaOH + CO₂ + H⁺ → Salicylic acid", "Precursor to aspirin"),
                FormulaItem("Reimer-Tiemann", "Phenol + CHCl₃ + aq. NaOH → Salicylaldehyde", "Electrophile: :CCl₂"),
                FormulaItem("Williamson Synthesis", "R–ONa + R'–X → R–O–R' + NaX", "Use 1° R'–X"),
                FormulaItem("HI Cleavage of Ether", "R–O–R' + HI → R'–I + R–OH", "SN1 if 3° carbocation"),
            ),
            keyTermsOrLaws = listOf(
                "PCC oxidizes 1° alcohol gently to aldehyde; KMnO₄/Jones oxidizes all the way to carboxylic acid.",
                "Br₂/H₂O turns phenol into white ppt of 2,4,6-tribromophenol.",
            ),
            examTraps = listOf(
                "Do not synthesize tert-butyl methyl ether from tert-butyl bromide + NaOCH₃ (gives alkene via elimination!).",
                "Anisole + HI gives PHENOL + CH₃I (never iodobenzene — C(sp²)–O bond resists cleavage).",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_chem_8",
            subject = "Chemistry",
            chapterNumber = 8,
            chapterTitle = "Aldehydes, Ketones & Carboxylic Acids",
            weightage = "High",
            revisionSummary = listOf(
                "Aldehydes are more reactive than ketones toward nucleophilic addition (less steric + less +I effect).",
                "Aldol condensation requires α-hydrogen; Cannizzaro occurs with NO α-hydrogen (disproportionation).",
                "Carboxylic acids are far more acidic than phenols because carboxylate ion has two equivalent resonance structures.",
            ),
            formulas = listOf(
                FormulaItem("Aldol / Cannizzaro", "α-H + dil. NaOH → β-hydroxy carbonyl", "No α-H + conc. NaOH → Alc+Salt"),
                FormulaItem("Clemmensen / Wolff-Kishner", "Zn-Hg/HCl | NH₂NH₂/KOH → −CH₂−", "Reduces C=O to CH₂"),
                FormulaItem("Tollens / Fehling", "Silver mirror (RCHO) | Red Cu₂O ppt", "Aromatic RCHO fails Fehling"),
                FormulaItem("Iodoform Test (CHI₃)", "Needs CH₃–CO– or CH₃–CH(OH)–", "Yellow ppt with I₂/NaOH"),
                FormulaItem("HVZ Reaction", "RCH₂COOH + X₂/Red P → α-halo acid", "Needs α-H"),
            ),
            keyTermsOrLaws = listOf(
                "Rosenmund (Pd-BaSO₄): RCOCl → RCHO. Stephen (SnCl₂/HCl): RCN → RCHO.",
                "Etard reaction (CrO₂Cl₂): toluene → benzaldehyde.",
            ),
            examTraps = listOf(
                "Benzaldehyde gives a POSITIVE Tollens test but NEGATIVE Fehling test!",
                "Formic acid (HCOOH) uniquely reduces Tollens reagent unlike higher carboxylic acids.",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_chem_9",
            subject = "Chemistry",
            chapterNumber = 9,
            chapterTitle = "Amines",
            weightage = "High",
            revisionSummary = listOf(
                "In gas phase basicity is 3° > 2° > 1°; in aqueous solution hydration + steric effects give 2° > 1° > 3° (Et) or 2° > 3° > 1° (Me).",
                "Aniline is a weak base because lone pair delocalizes into benzene ring; ortho-substituents further alter basicity.",
                "Hinsberg test (PhSO₂Cl) distinguishes 1°, 2°, and 3° amines cleanly.",
            ),
            formulas = listOf(
                FormulaItem("Basicity (Aqueous)", "Et: 2° > 3° > 1° > NH₃", "Me: 2° > 1° > 3° > NH₃"),
                FormulaItem("Hoffmann Bromamide", "RCONH₂ + Br₂ + 4NaOH → RNH₂", "1 carbon LESS!"),
                FormulaItem("Carbylamine Test (1° only)", "RNH₂ + CHCl₃ + 3KOH → RNC (foul)", "Works for aliph. & arom. 1°"),
                FormulaItem("Diazotization (0–5°C)", "PhNH₂ + NaNO₂ + 2HCl → PhN₂⁺Cl⁻", "Sandmeyer: CuCl/CuBr/CuCN"),
                FormulaItem("Hinsberg Solubility", "1°: soluble in KOH | 2°: insoluble", "3°: no reaction"),
            ),
            keyTermsOrLaws = listOf(
                "Gabriel phthalimide synthesis produces ONLY pure 1° aliphatic amines (never aniline!).",
                "Aniline does not undergo Friedel-Crafts reaction (forms complex with AlCl₃).",
            ),
            examTraps = listOf(
                "Direct nitration of aniline gives ~47% meta product via anilinium ion — protect −NH₂ by acetylation first!",
                "Remember Hoffmann bromamide always drops 1 carbon atom from the chain.",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_chem_10",
            subject = "Chemistry",
            chapterNumber = 10,
            chapterTitle = "Biomolecules",
            weightage = "Medium",
            revisionSummary = listOf(
                "Reducing sugars (glucose, fructose, maltose, lactose) have free aldehyde/ketone hemiacetal group; sucrose is NON-reducing.",
                "Proteins link α-amino acids via peptide bonds (−CONH−); denaturation destroys 2°/3° structure keeping 1° intact.",
                "DNA contains deoxyribose + A, T, G, C (double helix); RNA contains ribose + A, U, G, C (usually single strand).",
            ),
            formulas = listOf(
                FormulaItem("Disaccharide Hydrolysis", "Sucrose → Glu + Fru | Lactose → Glu + Gal", "Maltose → 2 Glucose"),
                FormulaItem("DNA Base Pairing", "A = T (2 H-bonds) | G ≡ C (3 H-bonds)", "Chargaff: A+G = T+C"),
                FormulaItem("Essential Amino Acids", "Val, Leu, Ile, Thr, Lys, Met, Phe, Trp, His, Arg", "Must come from diet"),
                FormulaItem("Vitamin Types", "Fat-sol: A, D, E, K | Water-sol: B, C", "B₁₂ stored in liver"),
            ),
            keyTermsOrLaws = listOf(
                "Zwitterion exists at isoelectric point (NH₃⁺–CHR–COO⁻), overall neutral.",
                "Fibrous proteins (keratin, myosin) are insoluble; globular (insulin, albumin) are soluble.",
            ),
            examTraps = listOf(
                "Sucrose is a NON-reducing sugar because both C1 (glucose) and C2 (fructose) are locked in glycosidic linkage.",
                "Fructose is a ketose yet reduces Tollens & Fehling in basic medium via lobry de Bruyn rearrangement.",
            ),
        ),
    )
}
