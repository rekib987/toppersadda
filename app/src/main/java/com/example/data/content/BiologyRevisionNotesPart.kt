package com.example.data.content

object BiologyRevisionNotesPart {
    val notes: List<ChapterRevisionNote> = listOf(
        ChapterRevisionNote(
            id = "rn_bio_1",
            subject = "Biology",
            chapterNumber = 1,
            chapterTitle = "Sexual Reproduction in Flowering Plants",
            weightage = "High",
            revisionSummary = listOf(
                "Pollen grain (male gametophyte) has tough sporopollenin exine + cellulosic intine; 60% shed at 2-celled stage.",
                "Typical angiosperm embryo sac (Polygonum type) is 7-celled, 8-nucleate (1 egg, 2 synergids, 3 antipodals, 2 polar nuclei).",
                "Double fertilization = Syngamy (egg + male gamete → 2n zygote) + Triple fusion (polar nuclei + male gamete → 3n PEN).",
            ),
            formulas = listOf(
                FormulaItem("Meiosis for N Pollen Grains", "N / 4 meiotic divisions", "1 MMC → 4 pollen"),
                FormulaItem("Meiosis for N Embryo Sacs", "N meiotic divisions", "3 megaspores degenerate"),
                FormulaItem("Total Divisions for N Seeds", "N + (N / 4) = 5N / 4", "Super common NEET/Board MCQ"),
                FormulaItem("Ploidy Levels", "Zygote: 2n | PEN: 3n | Nucellus: 2n", "Synergids/Egg: n"),
            ),
            keyTermsOrLaws = listOf(
                "Tapetum nourishes developing microspores; filiform apparatus guides pollen tube into synergid.",
                "Apomixis = seed without fertilization; Parthenocarpy = fruit without fertilization (banana).",
            ),
            examTraps = listOf(
                "Do NOT say embryo sac is 8-celled — it is 7-CELLED, 8-NUCLEATE!",
                "Endosperm is triploid (3n) in angiosperms but haploid (n) in gymnosperms.",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_bio_2",
            subject = "Biology",
            chapterNumber = 2,
            chapterTitle = "Human Reproduction",
            weightage = "High",
            revisionSummary = listOf(
                "Spermatogenesis yields 4 equal haploid sperms; Oogenesis yields 1 ovum + polar bodies (arrested at Metaphase II until sperm entry).",
                "LH surge on day 14 triggers ovulation; Corpus luteum secretes Progesterone maintaining endometrium.",
                "Fertilization occurs in the ampullary region of fallopian tube; implantation occurs at blastocyst stage (trophoblast + inner cell mass).",
            ),
            formulas = listOf(
                FormulaItem("Menstrual Phases (28 days)", "Mens (1–5) → Follicular (6–13) → Ovulation (14)", "Luteal (15–28)"),
                FormulaItem("Placenta Hormones", "hCG, hPL, Estrogen, Progesterone", "Relaxin (late pregnancy)"),
                FormulaItem("Germ Layers", "Ectoderm • Mesoderm • Endoderm", "Inner cell mass"),
                FormulaItem("Ploidy Quick Table", "Spermatogonia: 2n | 1°: 2n | 2°: n | Sperm: n", "Same for oogenesis"),
            ),
            keyTermsOrLaws = listOf(
                "Acrosome contains hydrolytic enzymes; mitochondria spiral in middle piece for sperm motility.",
                "Leydig cells → Androgens (Testosterone); Sertoli cells → nourishment + Inhibin.",
            ),
            examTraps = listOf(
                "Primary oocyte arrests in Prophase I (Diplotene); secondary oocyte arrests in Metaphase II.",
                "Mammary gland oxytocin causes milk EJECTION, while prolactin drives milk PRODUCTION.",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_bio_3",
            subject = "Biology",
            chapterNumber = 3,
            chapterTitle = "Reproductive Health",
            weightage = "Medium",
            revisionSummary = listOf(
                "Contraceptive types: Natural (periodic abstinence, lactational amenorrhea), Barrier (condoms), IUDs, Pills, Surgical.",
                "Cu-releasing IUDs (CuT, Multiload 375) suppress sperm motility; hormone IUDs (LNG-20) make uterus hostile.",
                "ART options: IVF-ET (ZIFT ≤8 blastomeres; IUT >8), GIFT (ovum transfer to fallopian tube), ICSI, AI.",
            ),
            formulas = listOf(
                FormulaItem("Saheli Oral Pill", "Non-steroidal, 'once-a-week'", "Developed at CDRI Lucknow"),
                FormulaItem("Surgical Sterilization", "Vasectomy (vas deferens) | Tubectomy (oviduct)", "Poor reversibility"),
                FormulaItem("Safe MTP Window", "Best in 1st trimester (≤ 12 weeks)", "Amended Act regulates up to 24w"),
            ),
            keyTermsOrLaws = listOf(
                "Amniocentesis detects chromosomal disorders (Down's, Turner's) — banned for sex determination.",
                "Curable STIs: Gonorrhoea, Syphilis, Chlamydia; Non-curable: HIV, Genital Herpes, Hepatitis-B.",
            ),
            examTraps = listOf(
                "ZIFT puts embryos (≤8 cells) in FALLOPIAN TUBE; IUT puts (>8 cells) in UTERUS.",
                "Condoms protect against STIs AND pregnancy; oral pills & IUDs do NOT block STIs.",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_bio_4",
            subject = "Biology",
            chapterNumber = 4,
            chapterTitle = "Principles of Inheritance & Variation",
            weightage = "High",
            revisionSummary = listOf(
                "Mendel studied 7 traits in Pisum sativum: Laws of Dominance, Segregation, and Independent Assortment.",
                "Exceptions: Incomplete dominance (Snapdragon 1:2:1), Codominance (ABO blood group), Pleiotropy (PKU).",
                "Linkage reduces recombination; Morgan mapped genes on Drosophila chromosomes via crossing-over %.",
            ),
            formulas = listOf(
                FormulaItem("Monohybrid F₂ Ratio", "Phenotype 3:1 | Genotype 1:2:1", "Test cross: 1:1"),
                FormulaItem("Dihybrid F₂ Ratio", "9:3:3:1 (Test cross 1:1:1:1)", "Gametes = 2ⁿ (n = hetero pairs)"),
                FormulaItem("Incomplete Dominance", "Phenotype = Genotype = 1:2:1", "Red : Pink : White"),
                FormulaItem("Recombination Limit", "1% crossing over = 1 map unit (cM)", "Max RF = 50%"),
                FormulaItem("Chromosomal Disorders", "Down: 47 (+21) | Klinefelter: 47 (XXY)", "Turner: 45 (XO)"),
            ),
            keyTermsOrLaws = listOf(
                "Sex determination: Humans/Drosophila (XX–XY), Birds (ZZ–ZW, female heterogametic), Grasshopper (XX–XO).",
                "Mendelian disorders: Haemophilia & Color blindness (X-linked rec.), Sickle-cell & PKU (Autosomal rec.).",
            ),
            examTraps = listOf(
                "In birds, the FEMALE decides offspring sex (ZW), unlike humans where the MALE (XY) decides!",
                "ABO blood group displays codominance (IᴬIᴮ) AND multiple allelism (Iᴬ, Iᴮ, i).",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_bio_5",
            subject = "Biology",
            chapterNumber = 5,
            chapterTitle = "Molecular Basis of Inheritance",
            weightage = "High",
            revisionSummary = listOf(
                "DNA is double-helical, antiparallel (5'→3' and 3'→5'), semi-conservative (Meselson & Stahl, ¹⁵N/¹⁴N).",
                "Replication runs strictly 5'→3': leading strand continuous, lagging strand uses Okazaki fragments joined by DNA ligase.",
                "Lac operon is an inducible negative system: repressor blocks operator when lactose is absent; allolactose switches it ON.",
            ),
            formulas = listOf(
                FormulaItem("Chargaff's Rule", "A = T | G = C | (A+G)/(T+C) = 1", "e.g. A=20% ⇒ G=30%"),
                FormulaItem("DNA Helix Pitch", "3.4 nm/turn (10 bp) | 0.34 nm/bp", "Total len = bp × 0.34 nm"),
                FormulaItem("Central Dogma", "DNA →(Pol)→ mRNA →(Ribosome)→ Protein", "Retrovirus: Reverse transcr."),
                FormulaItem("Genetic Code", "64 codons (61 sense, 3 stop)", "Start: AUG | Stop: UAA,UAG,UGA"),
                FormulaItem("Lac Operon Structural Genes", "z: β-gal | y: permease | a: transacetylase", "i gene = repressor"),
            ),
            keyTermsOrLaws = listOf(
                "Eukaryotic RNA processing: Capping (5' mGppp), Tailing (3' poly-A), Splicing (remove introns, keep exons).",
                "Human genome has ~3.16 × 10⁹ bp and ~20,000–25,000 genes; <2% codes for proteins.",
            ),
            examTraps = listOf(
                "mRNA sequence matches the CODING strand (just swap T → U), NOT the template strand!",
                "AUG codes for Methionine in eukaryotes and formyl-Met in prokaryotes.",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_bio_6",
            subject = "Biology",
            chapterNumber = 6,
            chapterTitle = "Evolution",
            weightage = "Core",
            revisionSummary = listOf(
                "Miller-Urey proved chemical origin of amino acids using CH₄, NH₃, H₂, and H₂O vapor at 800°C with electric spark.",
                "Homologous organs (same origin, diff function) = Divergent evolution; Analogous = Convergent evolution.",
                "Hardy-Weinberg equilibrium holds only without mutation, gene flow, genetic drift, recombination, or natural selection.",
            ),
            formulas = listOf(
                FormulaItem("Hardy-Weinberg Equilibrium", "p + q = 1 | p² + 2pq + q² = 1", "p²=AA, 2pq=Aa, q²=aa"),
                FormulaItem("Earth / Life Timeline", "Earth: 4.5 BYA | First life: 4 BYA", "Human modern: ~75k yrs"),
                FormulaItem("Human Brain Capacities", "Homo habilis: 650–800 cc", "erectus: 900 | Neanderthal: 1400"),
            ),
            keyTermsOrLaws = listOf(
                "Founder effect & bottleneck effect are forms of Genetic Drift (chance change in small populations).",
                "Darwinian fitness means reproductive fitness; De Vries proposed sudden large mutations (saltation).",
            ),
            examTraps = listOf(
                "Always extract q = √(q²) from recessive phenotype frequency FIRST before solving for 2pq!",
                "Sweet potato (root) and potato (stem) are ANALOGOUS (convergent evolution), not homologous.",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_bio_7",
            subject = "Biology",
            chapterNumber = 7,
            chapterTitle = "Human Health & Disease",
            weightage = "High",
            revisionSummary = listOf(
                "Innate immunity (4 barriers: physical, physiological, cellular, cytokine/interferons) is non-specific; Acquired is specific.",
                "Antibody (IgG, IgA in colostrum, IgE in allergy) has Y-shape H₂L₂ structure with 2 antigen-binding sites.",
                "HIV (retrovirus) destroys helper T-cells (T_H); diagnostic test = ELISA, confirmatory = Western Blot.",
            ),
            formulas = listOf(
                FormulaItem("Antibody Structure", "H₂L₂ (2 Heavy + 2 Light chains)", "Joined by disulfide bonds"),
                FormulaItem("Key Pathogens", "Typhoid: Salmonella | Malaria: Plasmodium", "Ascariasis: roundworm"),
                FormulaItem("Immunoglobulin Roles", "IgA: Colostrum | IgE: Allergy | IgG: Placenta", "IgM: First response"),
            ),
            keyTermsOrLaws = listOf(
                "Widal test confirms Typhoid; Biopsy/CT/MRI detect Cancer; benign stays localized, malignant metastasizes.",
                "Active immunity = body makes antibodies (vaccines, infection); Passive = ready-made antibodies (antivenom, colostrum).",
            ),
            examTraps = listOf(
                "Malaria fever spikes when RBCs burst releasing toxic HAEMOZOIN (not directly from sporozoites).",
                "Cannabinoids affect cardiovascular system; opioids (heroin) act as CNS depressants.",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_bio_8",
            subject = "Biology",
            chapterNumber = 8,
            chapterTitle = "Microbes in Human Welfare",
            weightage = "Medium",
            revisionSummary = listOf(
                "LAB converts milk → curd boosting Vitamin B₁₂; Saccharomyces cerevisiae (baker's yeast) makes bread & ethanol.",
                "Secondary sewage treatment lowers BOD using aerobic 'flocs'; anaerobic sludge digesters release biogas (mostly CH₄).",
                "Biofertilizers (Rhizobium, Azotobacter, Anabaena, Nostoc, Mycorrhiza/Glomus) replace chemical fertilizers safely.",
            ),
            formulas = listOf(
                FormulaItem("Organic Acid Producers", "Citric: Aspergillus | Acetic: Acetobacter", "Butyric: Clostridium | Lactic: LAB"),
                FormulaItem("Key Bioactive Molecules", "Cyclosporin A: Trichoderma (immunosupp.)", "Statins: Monascus (cholesterol↓)"),
                FormulaItem("Biogas Composition", "CH₄ (major) + CO₂ + H₂S", "Produced by Methanogens"),
            ),
            keyTermsOrLaws = listOf(
                "BOD (Biochemical Oxygen Demand) measures polluting organic load — HIGHER BOD = MORE polluted water.",
                "Streptokinase (from Streptococcus) works as 'clot buster' after myocardial infarction.",
            ),
            examTraps = listOf(
                "Higher BOD means dirtier water (NOT cleaner!).",
                "Trichoderma polysporum makes Cyclosporin A (drug), whereas Trichoderma species also act as root biocontrol fungi.",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_bio_9",
            subject = "Biology",
            chapterNumber = 9,
            chapterTitle = "Biotechnology: Principles & Processes",
            weightage = "High",
            revisionSummary = listOf(
                "Restriction endonucleases cut DNA at palindromic sequences (e.g., EcoRI: 5'-GAATTC-3') leaving sticky ends.",
                "Gel electrophoresis separates DNA fragments by size: SMALLEST fragments travel farthest toward anode (+ve).",
                "PCR amplifies DNA exponentially in 3 repeating steps: Denaturation (94°C) → Annealing → Extension (Taq polymerase).",
            ),
            formulas = listOf(
                FormulaItem("PCR DNA Amplification", "2ⁿ copies after n cycles", "e.g., 30 cycles ≈ 10⁹"),
                FormulaItem("pBR322 Markers", "ampᴿ (PstI, PvuI) | tetᴿ (BamHI, SalI)", "ori + rop regions"),
                FormulaItem("EcoRI Recognition Site", "5'-G↓AATTC-3' / 3'-CTTAA↑G-5'", "Sticky ends"),
            ),
            keyTermsOrLaws = listOf(
                "Insertional inactivation of β-galactosidase turns recombinant colonies WHITE (non-recombinant stay BLUE).",
                "DNA precipitation step uses chilled Ethanol; staining uses Ethidium bromide under UV light (bright orange).",
            ),
            examTraps = listOf(
                "DNA is NEGATIVELY charged so it moves toward the POSITIVE anode during gel electrophoresis.",
                "Taq polymerase comes from Thermus aquaticus so it survives 94°C denaturation without denaturing.",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_bio_10",
            subject = "Biology",
            chapterNumber = 10,
            chapterTitle = "Biotechnology & Its Applications",
            weightage = "High",
            revisionSummary = listOf(
                "Bt cotton carries cryIAc & cryIIAb genes (kill bollworms) and cryIAb (corn borer); protoxin activates in alkaline insect gut.",
                "RNAi (RNA interference) uses dsRNA to silence nematode Meloidegyne incognitia mRNA inside tobacco roots.",
                "Eli Lilly synthesized recombinant human insulin (Humulin) by producing A and B chains separately in E. coli and joining via S–S bonds.",
            ),
            formulas = listOf(
                FormulaItem("Pro-insulin → Insulin", "A-chain + B-chain + C-peptide", "Mature insulin lacks C-peptide!"),
                FormulaItem("Cry Genes Target Match", "cryIAc & cryIIAb → Cotton bollworm", "cryIAb → Corn borer"),
                FormulaItem("First Gene Therapy (1990)", "ADA deficiency in 4-year-old girl", "Retroviral vector in lymphocytes"),
            ),
            keyTermsOrLaws = listOf(
                "Rosie (first transgenic cow, 1997) produced human alpha-lactalbumin enriched milk (2.4 g/L).",
                "Biopiracy = unauthorized use of bio-resources (e.g., Basmati rice, turmeric, neem patent disputes).",
            ),
            examTraps = listOf(
                "Bt toxin stays INACTIVE inside Bacillus thuringiensis and turns active ONLY in the alkaline gut pH of insects.",
                "Mature functional insulin contains ONLY A and B chains — the C-peptide is cleaved off!",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_bio_11",
            subject = "Biology",
            chapterNumber = 11,
            chapterTitle = "Organisms & Populations",
            weightage = "High",
            revisionSummary = listOf(
                "Population density changes via 4 factors: Natality (+), Immigration (+), Mortality (−), Emigration (−).",
                "Exponential growth (J-curve) happens with unlimited resources; Logistic growth (S-curve) accounts for carrying capacity K.",
                "Interactions: Mutualism (+/+), Commensalism (+/0), Amensalism (−/0), Competition (−/−), Parasitism/Predation (+/−).",
            ),
            formulas = listOf(
                FormulaItem("Density Change", "N_(t+1) = N_t + [(B + I) − (D + E)]", "B=births, D=deaths"),
                FormulaItem("Exponential Growth", "dN/dt = rN | N_t = N₀ · e^(rt)", "J-shaped curve"),
                FormulaItem("Logistic Growth (Verhulst)", "dN/dt = rN · [(K − N) / K]", "S-shaped sigmoid curve"),
            ),
            keyTermsOrLaws = listOf(
                "Gause's Competitive Exclusion Principle: two competing species cannot coexist indefinitely for the same limiting resource.",
                "Brood parasitism: cuckoo (koel) lays eggs in crow's nest; Orchid-bee shows sexual deceit mutualism.",
            ),
            examTraps = listOf(
                "Remember Amensalism is (−, 0) (e.g., Penicillium killing bacteria), while Commensalism is (+, 0).",
                "At N = K, logistic growth rate dN/dt becomes ZERO (asymptote).",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_bio_12",
            subject = "Biology",
            chapterNumber = 12,
            chapterTitle = "Ecosystem",
            weightage = "Core",
            revisionSummary = listOf(
                "GPP − R = NPP (Net Primary Productivity is the biomass actually available to herbivores).",
                "Decomposition sequence: Fragmentation → Leaching → Catabolism → Humification → Mineralization.",
                "Energy pyramids are ALWAYS upright (10% law); marine biomass pyramid is inverted (phytoplankton < zooplankton).",
            ),
            formulas = listOf(
                FormulaItem("Productivity Relation", "NPP = GPP − R", "R = respiratory losses"),
                FormulaItem("Lindeman's 10% Law", "E_next = 0.10 × E_prev", "90% lost as heat"),
                FormulaItem("PAR Captured by Plants", "2–10% of PAR (1–5% total sunlight)", "PAR ≈ 50% of solar radiation"),
            ),
            keyTermsOrLaws = listOf(
                "Warm, moist, oxygen-rich conditions speed decomposition; lignin/chitin & low temperature slow it down.",
                "Detritus food chain (DFC) moves more energy than grazing food chain (GFC) in terrestrial ecosystems.",
            ),
            examTraps = listOf(
                "Plants capture 2–10% of PAR — NOT 50% (50% is the portion of sunlight that IS PAR).",
                "Pyramid of energy can NEVER be inverted in any natural ecosystem.",
            ),
        ),
        ChapterRevisionNote(
            id = "rn_bio_13",
            subject = "Biology",
            chapterNumber = 13,
            chapterTitle = "Biodiversity & Conservation",
            weightage = "Medium",
            revisionSummary = listOf(
                "Biodiversity follows 3 levels: Genetic (Rauwolfia vomitoria reserpine), Species (Western Ghats amphibians), Ecological.",
                "Evil Quartet causes loss: Habitat loss & fragmentation (biggest!), Over-exploitation, Alien species invasions, Co-extinction.",
                "In-situ conservation protects inside natural habitat (National Parks, Biosphere Reserves, Hotspots); Ex-situ outside (Zoos, Cryopreservation).",
            ),
            formulas = listOf(
                FormulaItem("Species-Area Relationship", "S = C·A^Z", "log S = log C + Z log A"),
                FormulaItem("Slope Z Values", "0.1–0.2 (normal) | 0.6–1.2 (continents)", "Frugivorous birds: 1.15"),
                FormulaItem("Hotspots Count", "34 global (3 in India)", "W. Ghats, Indo-Burma, Himalaya"),
            ),
            keyTermsOrLaws = listOf(
                "Rivet Popper Hypothesis (Paul Ehrlich) links key species loss to weakening ecosystem stability.",
                "Alien invaders: Nile perch (Lake Victoria), Water hyacinth (Eichhornia), Lantana, Parthenium, Clarias gariepinus.",
            ),
            examTraps = listOf(
                "Sacred groves (Meghalaya Khasi/Jaintia hills, Rajasthan Aravalli) are IN-SITU conservation, NOT ex-situ.",
                "Cryopreservation at −196°C in liquid N₂ preserves gametes/seeds (EX-SITU).",
            ),
        ),
    )
}
