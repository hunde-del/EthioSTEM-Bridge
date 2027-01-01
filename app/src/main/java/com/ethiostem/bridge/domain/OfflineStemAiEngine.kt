package com.ethiostem.bridge.domain

import com.ethiostem.bridge.data.OfflineStemRepository
import java.util.UUID
import kotlin.math.pow

enum class ChatSender { USER, AI }

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val sender: ChatSender,
    val textEn: String,
    val textAm: String = "",
    val textOm: String = "",
    val title: String = "",
    val subject: String = "AI STEM Tutor",
    val isOfficialCurriculum: Boolean = false,
    val dataNoticeEn: String? = null,
    val dataNoticeAm: String? = null,
    val dataNoticeOm: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

data class AiExplanationResponse(
    val titleEn: String,
    val answerEn: String,
    val answerAm: String,
    val answerOm: String,
    val relatedSubject: String,
    val isOfficialCurriculum: Boolean = false,
    val dataNoticeEn: String? = null,
    val dataNoticeAm: String? = null,
    val dataNoticeOm: String? = null
)

object OfflineStemAiEngine {

    private const val OUT_OF_DATA_NOTICE_EN = "ℹ️ Not found in installed Grade 9-12 official textbook data. Answering using general STEM AI knowledge:"
    private const val OUT_OF_DATA_NOTICE_AM = "ℹ️ በተጫነው ኦፊሴላዊ የ9-12ኛ ክፍል መጽሐፍ መረጃ ውስጥ አልተገኘም። በአጠቃላይ የሳይንስ መርሆች ተመልሷል፦"
    private const val OUT_OF_DATA_NOTICE_OM = "ℹ️ Kuusaa kitaaba ofiisiyalaa keessatti hin argamne. Ibsa saayinsawaa waliigalaa:"

    private val stopWords = setOf(
        "the", "is", "are", "was", "were", "in", "on", "at", "to", "for",
        "of", "and", "or", "a", "an", "that", "this", "with", "as", "by",
        "from", "it", "its", "be", "have", "has", "when", "how", "what",
        "can", "you", "tell", "me", "about", "explain", "please", "give", "define",
        "show", "does", "do", "did", "why", "where", "who", "which", "would", "could"
    )

    private data class StemConceptKnowledge(
        val title: String,
        val subject: String,
        val keywords: List<String>,
        val synonyms: List<String> = emptyList(),
        val formula: String? = null,
        val defEn: String,
        val defAm: String,
        val defOm: String,
        val exampleEn: String,
        val exampleAm: String,
        val exampleOm: String
    )

    data class ChatContextState(
        val activeTopic: String = "",
        val activeSubject: String = "",
        val activeFormula: String = "",
        val activeVariables: Map<String, Double> = emptyMap(),
        val wasPreviousOfficialCurriculum: Boolean = false,
        val conversationTopics: List<Pair<String, Boolean>> = emptyList(), // Pair(TopicName, isOfficial)
        val lastAiResponseTitle: String = "",
        val lastAiResponseSummary: String = ""
    )

    // Comprehensive multi-domain offline knowledge base for STEM concepts
    private val stemKnowledgeBase = listOf(
        StemConceptKnowledge(
            title = "Newton's Laws of Motion & Dynamics",
            subject = "Physics",
            keywords = listOf("newton", "motion", "force", "inertia", "acceleration", "action", "reaction", "f=ma"),
            synonyms = listOf("newton's laws", "second law of motion", "first law of motion", "third law of motion", "law of inertia"),
            formula = "F = m * a",
            defEn = "Newton's Three Laws govern classical mechanics: 1. Law of Inertia (objects stay at rest/motion unless acted upon by a net force). 2. Force F = m × a (acceleration is proportional to force and inversely to mass). 3. Action & Reaction (forces occur in equal and opposite pairs).",
            defAm = "የኒውተን ሦስቱ የእንቅስቃሴ ህጎች ክላሲካል ሜካኒክስን ይገዛሉ፦ 1. የእንቅስቃሴ አልባነት ህግ (ኢነርሺያ)። 2. ኃይል F = m × a (ፍጥነት ከኃይል ጋር የተመጣጠነ እና ከማስ ጋር የተገለበጠ ነው)። 3. ድርጊት እና መልሰ-ድርጊት እኩል እና ተቃራኒ ናቸው።",
            defOm = "Seերawwan sochii Newton sadan fiiziksii meekaaniiksii keessatti murteessoodha: 1. Seera Inertia. 2. Humna F = m × a. 3. Dalagaa fi Deebii-dalagaa wal-qixa fi faallaa ta'an.",
            exampleEn = "Formula: Net Force F = m × a. Example: Pushing a 10 kg box with 2 m/s² acceleration requires F = 10 × 2 = 20 N force.",
            exampleAm = "ፎርሙላ፦ ኃይል F = m × a። ምሳሌ፦ 10 kg የሆነ ሳጥን በ 2 m/s² ለማፋጠን F = 10 × 2 = 20 N ኃይል ያስፈልጋል።",
            exampleOm = "Foormulaa: Humna F = m × a. Fakkeenya: Saandoqa 10 kg saffisiisa 2 m/s² tiin dhiibuuf humna F = 10 × 2 = 20 N barbaachisa."
        ),
        StemConceptKnowledge(
            title = "Gravity & Gravitational Force",
            subject = "Physics",
            keywords = listOf("gravity", "gravitational", "weight", "mass", "attraction", "acceleration", "freefall"),
            synonyms = listOf("law of gravitation", "gravitational field", "universal gravity", "weight formula"),
            formula = "W = m * g",
            defEn = "Gravity is an attractive force pulling masses together. Near Earth's surface, acceleration due to gravity (g) is ~9.8 m/s².",
            defAm = "ግራቪቲ (የስበት ኃይል) አካላትን እርስ በርስ የሚስብ ኃይል ነው። በምድር ላይ የግራቪቲ ፍጥነት (g) 9.8 m/s² አካባቢ ነው።",
            defOm = "Humni Harkisaa (Gravity) qaamota walitti harkisa. Arfiin harkisa lafaa (g) naannoo 9.8 m/s² ti.",
            exampleEn = "Formula: Weight W = m × g. An object with mass 10 kg weighs W = 10 × 9.8 = 98 N on Earth.",
            exampleAm = "ፎርሙላ፦ ክብደት W = m × g። 10 kg የሆነ ቁስ በምድር ላይ W = 10 × 9.8 = 98 N ያህላል።",
            exampleOm = "Foormulaa: Ulfaata W = m × g. Qaamni 10 kg ulfaatu lafa irratti W = 10 × 9.8 = 98 N ta'a."
        ),
        StemConceptKnowledge(
            title = "Speed, Velocity & Acceleration",
            subject = "Physics",
            keywords = listOf("speed", "velocity", "acceleration", "distance", "displacement", "time", "motion"),
            synonyms = listOf("kinematics", "rate of motion", "average velocity", "speed formula"),
            formula = "v = d / t",
            defEn = "Speed is scalar distance over time (d/t). Velocity is vector displacement over time with direction. Acceleration (a) is rate of change of velocity over time: a = (v - u)/t.",
            defAm = "ስፒድ (ፈጣንነት) ርቀት በጊዜ (d/t) ሲሆን፣ ቪሎሲቲ ከነአቅጣጫው የተሸፈነ ቦታ በጊዜ ነው። አክሰሌሬሽን በጊዜ ውስጥ የቪሎሲቲ ለውጥ ነው፦ a = (v - u)/t።",
            defOm = "Speed (Saffisa) fageenya yeroon qoodame (d/t) ti. Velocity n kallattii qaba. Acceleration (a) jijjiirama saffisaa yeroon qoodame: a = (v - u)/t.",
            exampleEn = "Formula: v = d / t, a = (v - u) / t. A car travelling 100 meters in 5 seconds has a velocity of 20 m/s.",
            exampleAm = "ፎርሙላ፦ v = d / t። 100 ሜትር በ 5 ሰከንድ የተጓዘ መኪና ቪሎሲቲው 20 m/s ነው።",
            exampleOm = "Foormulaa: v = d / t. Konkolaataan meetra 100 sakondii 5 keessatti deeme v = 20 m/s qaba."
        ),
        StemConceptKnowledge(
            title = "Work, Energy & Power",
            subject = "Physics",
            keywords = listOf("work", "energy", "power", "kinetic", "potential", "joule", "watt"),
            synonyms = listOf("work energy theorem", "kinetic energy", "potential energy", "power formula"),
            formula = "W = F * d",
            defEn = "Work is done when force moves an object: W = F × d (Joules). Kinetic Energy KE = ½ m v². Potential Energy PE = m g h. Power is work per unit time: P = W / t (Watts).",
            defAm = "ሥራ (Work) የሚሠራው ኃይል አካልን ሲያንቀሳቅስ ነው፦ W = F × d (Joules)። ካይኔቲክ ኤነርጂ KE = ½ m v²። ፖቴንሺያል ኤነርጂ PE = m g h። ፓወር P = W / t (Watts) ነው።",
            defOm = "Hojiin (Work) kan raawwatamu humni qaama tokko yoo sossosee dha: W = F × d (Joule). Kinetic Energy KE = ½ m v². Potential Energy PE = m g h. Power P = W / t (Watt).",
            exampleEn = "Formula: W = F × d, P = W / t, KE = ½ m v². Applying 50 N over 10 m does W = 500 J of work.",
            exampleAm = "ፎርሙላ፦ W = F × d። 50 N ኃይል ለ 10 ሜትር ሲተገበር W = 500 J ሥራ ይሠራል።",
            exampleOm = "Foormulaa: W = F × d. Humna 50 N fageenya meetra 10 irratti hojiin 500 J raawwatama."
        ),
        StemConceptKnowledge(
            title = "Ohm's Law & Electric Circuits",
            subject = "Physics",
            keywords = listOf("ohm", "voltage", "current", "resistance", "circuit", "amperes", "volts", "resistance"),
            synonyms = listOf("ohm's law", "electric current", "potential difference", "resistor"),
            formula = "V = I * R",
            defEn = "Ohm's Law states that electric current (I) through a conductor between two points is directly proportional to voltage (V) and inversely to resistance (R): V = I × R.",
            defAm = "የኦህም ህግ እንደሚያስረዳው በኮንዳክተር ውስጥ የሚያልፈው ኤሌክትሪክ ከቮልቴጅ (V) ጋር ቀጥተኛ እና ከሬሲስታንስ (R) ጋር ተቃራኒ ዝምድና አለው፦ V = I × R።",
            defOm = "Seerri Ohm akka agarsiisutti dambaliin electrikii (I) voltage (V) wajjin kallattiin, resistance (R) wajjin immoo faallaan wal-qabata: V = I × R.",
            exampleEn = "Formula: Voltage V = I × R (Volts). If current I = 2 A and resistance R = 5 Ω, Voltage V = 2 × 5 = 10 V.",
            exampleAm = "ፎርሙላ፦ ቮልቴጅ V = I × R። கரண்ட் I = 2 A እና ሬሲስታንስ R = 5 Ω ከሆነ ቮልቴጅ V = 10 V ይሆናል።",
            exampleOm = "Foormulaa: Voltage V = I × R. Yos I = 2 A fi R = 5 Ω ta'e, V = 10 V ta'a."
        ),
        StemConceptKnowledge(
            title = "Photosynthesis & Plant Energetics",
            subject = "Biology",
            keywords = listOf("photosynthesis", "chlorophyll", "chloroplast", "glucose", "light", "carbon", "oxygen", "calvin"),
            synonyms = listOf("light reactions", "dark reactions", "calvin cycle", "plant synthesis"),
            formula = "6CO₂ + 6H₂O + Light → C₆H₁₂O₆ + 6O₂",
            defEn = "Photosynthesis is the process where green plants use sunlight, carbon dioxide (CO₂), and water (H₂O) in chloroplasts to produce glucose (C₆H₁₂O₆) and release oxygen (O₂).",
            defAm = "ፎቶሲንቴሲስ አረንጓዴ እፅዋት የፀሐይ ብርሃንን፣ ካርቦን ዳይኦክሳይድ (CO₂) እና ውኃን በክሎሮፕላስት ውስጥ በመጠቀም ግሉኮስ እና ኦክስጅን የሚያመርቱበት ሂደት ነው።",
            defOm = "Photosynthesis adeemsa biqiltoonni magariisaa anniisaa ifaa, kaarboon daayi-oksaayidii fi bishaan fayyadamanii gulukoosii fi oksijiinii oomishanidha.",
            exampleEn = "Equation: 6CO₂ + 6H₂O + Light → C₆H₁₂O₆ + 6O₂. Occurs in two stages: Light-dependent reactions and Light-independent (Calvin) Cycle.",
            exampleAm = "ኢኩዌዥን፦ 6CO₂ + 6H₂O + ብርሃን → C₆H₁₂O₆ + 6O₂። በሁለት ደረጃዎች ይከናወናል፦ የብርሃን ምላሽ እና የካልቪን ሳይክል (Calvin Cycle)።",
            exampleOm = "Seera: 6CO₂ + 6H₂O + Ifa → C₆H₁₂O₆ + 6O₂. Sadarkaa lamatti raawwatama: Light reactions fi Calvin cycle."
        ),
        StemConceptKnowledge(
            title = "Cellular Respiration & ATP",
            subject = "Biology",
            keywords = listOf("respiration", "atp", "mitochondria", "glycolysis", "krebs", "aerobic", "anaerobic", "glucose"),
            synonyms = listOf("cellular respiration", "atp synthesis", "krebs cycle", "mitochondrial respiration"),
            formula = "C₆H₁₂O₆ + 6O₂ → 6CO₂ + 6H₂O + 36-38 ATP",
            defEn = "Cellular respiration breaks down glucose in cells to produce ATP energy. Aerobic respiration occurs in mitochondria in 3 stages: Glycolysis, Krebs Cycle, and Electron Transport Chain.",
            defAm = "ሴሉላር ሬስፒሬሽን በሴሎች ውስጥ ግሉኮስን በመሰበር የኤቲፒ (ATP) ኤነርጂ የሚያመርትበት ሂደት ነው። ኤሮቢክ ሬስፒሬሽን በሜቶኮንድሪያ ውስጥ በ3 ደረጃዎች ይከናወናል።",
            defOm = "Cellular respiration adeemsa seelonni gulukoosii caccabsuun anniisaa ATP oomishanidha. Mitochondria keessatti sadarkaa 3n raawwatama.",
            exampleEn = "Equation: C₆H₁₂O₆ + 6O₂ → 6CO₂ + 6H₂O + 36-38 ATP. Yields up to 38 ATP molecules per glucose molecule under aerobic conditions.",
            exampleAm = "ኢኩዌዥን፦ C₆H₁₂O₆ + 6O₂ → 6CO₂ + 6H₂O + 36-38 ATP። በአንድ ግሉኮስ እስከ 38 ኤቲፒ ያመጫል።",
            exampleOm = "Seera: C₆H₁₂O₆ + 6O₂ → 6CO₂ + 6H₂O + 36-38 ATP. Molekiyuulii gulukoosii tokko irraa hanga 38 ATP oomisha."
        ),
        StemConceptKnowledge(
            title = "DNA, RNA & Genetic Code",
            subject = "Biology",
            keywords = listOf("dna", "rna", "gene", "chromosome", "helix", "adenine", "thymine", "cytosine", "guanine", "replication"),
            synonyms = listOf("double helix", "genetic code", "nucleic acid", "dna replication"),
            defEn = "DNA (Deoxyribonucleic Acid) is a double-helix molecule carrying genetic code. Its nitrogenous bases are Adenine (A), Thymine (T), Cytosine (C), and Guanine (G). RNA is single-stranded with Uracil (U) replacing Thymine.",
            defAm = "ዲኤንኤ (DNA) የሕይወት ዘረ-መል መመሪያዎችን የሚይዝ ድብል-ሄሊክስ ሞለኪውል ሲሆን፣ ቤዞቹ A-T እና C-G ናቸው። አርኤንኤ (RNA) ነጠላ ዘንግ ሲሆን በቲሚን ምትክ ዩራሲል (U) ይይዛል።",
            defOm = "DNA'n moolekiyuulii seera dhalootaa (genetic code) bifa double-helix tiin baatu dha. Beezonni isaa A-T fi C-G ti. RNA'n waan tokkoon (single strand) ijaarama.",
            exampleEn = "Base-Pairing Rule: Adenine pairs with Thymine (A-T) via 2 hydrogen bonds; Cytosine pairs with Guanine (C-G) via 3 hydrogen bonds.",
            exampleAm = "የቤዝ ጥንድ ህግ፦ አዴኒን ከታይሚን (A-T)፣ ሳይቶሲን ከጉዋኒን (C-G) ጋር ይጣመራሉ።",
            exampleOm = "Seera Wal-qabatsu Beezii: Adenine, Thymine (A-T) wajjin, Cytosine immoo Guanine (C-G) wajjin wal-qabata."
        ),
        StemConceptKnowledge(
            title = "Cell Structure & Organelles",
            subject = "Biology",
            keywords = listOf("cell", "organelle", "nucleus", "ribosome", "mitochondria", "membrane", "cytoplasm", "endoplasmic"),
            synonyms = listOf("eukaryote", "prokaryote", "plant cell", "animal cell", "cell organelles"),
            defEn = "Cells are basic structural units of life. Eukaryotic cells contain membrane-bound organelles: Nucleus (DNA control center), Mitochondria (powerhouse ATP), Ribosomes (protein synthesis), Cell Membrane (boundary).",
            defAm = "ሴሎች የሕይወት መሠረታዊ ግንባታ ክፍሎች ናቸው። ኒውክሊየስ (የዲኤንኤ መቆጣጠሪያ)፣ ሚቶኮንድሪያ (ኤነርጂ አምራች)፣ ሪቦሶም (ፕሮቲን አምራች) እና ሴል ሜምብሬን ይይዛሉ።",
            defOm = "Seelonni caasaa bu'uuraa lubbuu qabaniiti. Yuukiliyaasii (to'ataa DNA), Mitochondria (oomishtuu anniisaa ATP), fi Ribosome qabu.",
            exampleEn = "Plant vs Animal Cells: Plant cells have a rigid cell wall, chloroplasts, and a large central vacuole; animal cells lack cell walls and chloroplasts.",
            exampleAm = "የእፅዋት እና እንስሳት ሴል፦ የእፅዋት ሴል የሴል ዎል (cell wall)፣ ክሎሮፕላስት እና ትልቅ ቫኪዩል አለው።",
            exampleOm = "Seelii Biqiltuu fi Beeyladaa: Seelii biqiltuu cell wall fi chloroplast qaba; seelii beeyladaa immoo hin qabu."
        ),
        StemConceptKnowledge(
            title = "Mitosis vs Meiosis & Cell Division",
            subject = "Biology",
            keywords = listOf("mitosis", "meiosis", "division", "chromosome", "diploid", "haploid", "daughter", "gamete"),
            synonyms = listOf("cell division", "somatic division", "reduction division", "chromosomes"),
            defEn = "Mitosis is somatic cell division producing 2 identical diploid (2n) daughter cells for growth and repair. Meiosis is germ cell division producing 4 genetically unique haploid (1n) gametes (sperm/egg).",
            defAm = "ሚቶሲስ (Mitosis) 2 እኩል ዲፕሎይድ (2n) ሴሎችን ለእድገት የሚያመርት ሲሆን፣ ሜዮሲስ (Meiosis) 4 ሃፕሎይድ (1n) ጋሜቶችን (ስፐርም/እንቁላል) ያመጫል።",
            defOm = "Mitosis'n seelota wal-fakkaatan 2 (diploid 2n) oomisha. Meiosis'n immoo seelota wal-qixxeessaa 4 (haploid 1n) oomisha.",
            exampleEn = "Human Chromosomes: Mitosis maintains 46 chromosomes (23 pairs); Meiosis reduces chromosome number to 23 in gametes.",
            exampleAm = "የሰው ክሮሞሶም፦ ሚቶሲስ 46 ክሮሞሶሞችን ሲጠብቅ፤ ሜዮሲስ ቁጥሩን ወደ 23 ይቀንሳል።",
            exampleOm = "Chromosomii Namaa: Mitosis'n 46 qabata; Meiosis'n garuu gara 23tti hir'isa."
        ),
        StemConceptKnowledge(
            title = "Atom & Atomic Structure",
            subject = "Chemistry",
            keywords = listOf("atom", "proton", "neutron", "electron", "nucleus", "atomic", "isotope", "element"),
            synonyms = listOf("subatomic particles", "atomic number", "mass number", "isotopes"),
            formula = "Mass Number A = Protons + Neutrons",
            defEn = "An atom is the basic unit of matter consisting of a dense central nucleus of protons (+) and neutrons (0), surrounded by electrons (-) in energy shells.",
            defAm = "አተም የነገሮች መሠረታዊ ግንባታ ክፍል ሲሆን፣ ፕሮቶን (+) እና ኒውትሮን በያዘ ኒውክሊየስ እና ዙሪያውን በሚዞሩ ኤሌክትሮኖች (-) የተዋቀረ ነው።",
            defOm = "Aatomiin caasaa bu'uuraa wantootaa yoo ta'u, yuukiliyaasii puyrootoonii (+) fi niwutroonii qabu fi ellectrooniin (-) irra naanna'uun ijaarama.",
            exampleEn = "Atomic Number Z = number of protons. Mass Number A = Protons + Neutrons. Carbon-12 has 6 protons, 6 neutrons, and 6 electrons.",
            exampleAm = "አቶሚክ ቁጥር Z = የፕሮቶን ብዛት። ማስ ቁጥር A = ፕሮቶን + ኒውትሮን። ካርቦን-12 6 ፕሮቶን እና 6 ኒውትሮን አለው።",
            exampleOm = "Lakkoofsa Aatomikii Z = baay'ina pirootoonii. Lakkoofsa Ulfaatinaa A = Pirootoonii + Niwutroonii."
        ),
        StemConceptKnowledge(
            title = "Acids, Bases & pH Scale",
            subject = "Chemistry",
            keywords = listOf("acid", "base", "ph", "alkali", "neutralization", "hydrogen", "hydroxide", "litmus"),
            synonyms = listOf("ph scale", "acid base reaction", "neutralization reaction", "h+ ions"),
            formula = "pH = -log10[H+]",
            defEn = "Acids release H⁺ ions in aqueous solution (pH < 7). Bases release OH⁻ ions (pH > 7). Neutral solutions have pH = 7. Acid + Base → Salt + Water (Neutralization).",
            defAm = "አሲዶች በውኃ ውስጥ H⁺ አዮኖችን ያመጫሉ (pH < 7)፣ ቤዞች OH⁻ አዮኖችን ያመጫሉ (pH > 7)። ንጹህ ውኃ ኒውትራል ነው (pH = 7)። አሲድ + ቤዝ → ጨው + ውኃ።",
            defOm = "Asiidonni bishaan keessatti ayoonota H⁺ uumu (pH < 7), beezonni ayoonota OH⁻ uumu (pH > 7). Asiidii + Beezii → Soogidda + Bishaan.",
            exampleEn = "Neutralization Reaction: Hydrochloric Acid + Sodium Hydroxide → Sodium Chloride + Water (HCl + NaOH → NaCl + H₂O).",
            exampleAm = "ኒውትራላይዜሽን፦ HCl + NaOH → NaCl + H₂O (ጨው እና ውኃ ይፈጠራል)።",
            exampleOm = "Makarama Neutralization: HCl + NaOH → NaCl + H₂O (Soogidda fi bishaan)."
        ),
        StemConceptKnowledge(
            title = "Periodic Table & Chemical Bonding",
            subject = "Chemistry",
            keywords = listOf("periodic", "bonding", "ionic", "covalent", "valence", "element", "electron", "electronegativity"),
            synonyms = listOf("chemical bond", "covalent bond", "ionic bond", "periodic trends"),
            defEn = "The Periodic Table organizes elements by atomic number Z. Chemical bonding involves valence electrons: Ionic (electron transfer between metal & non-metal) or Covalent (electron sharing between non-metals).",
            defAm = "የፔሪዮዲክ ቴብል ኤለመንቶችን በአቶሚክ ቁጥራቸው ያደራጃል። ኬሚካል ቦንዲንግ፦ አዮኒክ ቦንድ (የኤሌክትሮን ስጦታ) እና ኮቫለንት ቦንድ (የኤሌክትሮን ተካፋይነት) ናቸው።",
            defOm = "Gabateen Piriyeodiikii aatomota lakkoofsa aatomikiin qindeessa. Wal-qabateen keemikaalaa: Ionic (darbiinsa ellectroonii) fi Covalent (qoodinsa ellectroonii).",
            exampleEn = "Example: NaCl is Ionic (Na transfers 1 e⁻ to Cl). H₂O is Covalent (Oxygen shares electrons with 2 Hydrogen atoms).",
            exampleAm = "ምሳሌ፦ NaCl አዮኒክ ቦንድ ሲሆን፣ H₂O ደግሞ ኮቫለንት ቦንድ ነው።",
            exampleOm = "Fakkeenya: NaCl'n Ionic bond ta'a; H₂O'n immoo Covalent bond ta'a."
        ),
        StemConceptKnowledge(
            title = "Calculus & Derivatives",
            subject = "Mathematics",
            keywords = listOf("calculus", "derivative", "integral", "rate", "slope", "tangent", "limit", "dx"),
            synonyms = listOf("differential calculus", "power rule", "rate of change", "differentiation"),
            formula = "d/dx [x^n] = n * x^(n-1)",
            defEn = "Calculus studies continuous change. Derivatives f'(x) or dy/dx measure instant rate of change or tangent slope. Integrals measure accumulated area under curves.",
            defAm = "ካልኩለስ ተከታታይ ለውጦችን ያጠናል። ዴሪቫቲቭ (dy/dx) የአንድን ፋንክሽን ፈጣን የለውጥ መጠን ያሳያል። ኢንቴግራል የከፋፈል ስፋትን ይለካል።",
            defOm = "Calculus jechuun qo'annoo jijjiirama itti fufu ti. Derivative (dy/dx) safara saffisa jijjiirama faankshinii tokkoo agarsiisa.",
            exampleEn = "Power Rule: d/dx [xⁿ] = n × xⁿ⁻¹. For f(x) = x³, derivative f'(x) = 3x².",
            exampleAm = "የፓወር ህግ፦ d/dx [xⁿ] = n × xⁿ⁻¹። ለ f(x) = x³ ዴሪቫቲቭ f'(x) = 3x² ነው።",
            exampleOm = "Seera Power: d/dx [xⁿ] = n × xⁿ⁻¹. f(x) = x³ yoo ta'e, f'(x) = 3x² ta'a."
        ),
        StemConceptKnowledge(
            title = "Quadratic Equations & Quadratic Formula",
            subject = "Mathematics",
            keywords = listOf("quadratic", "equation", "parabola", "root", "discriminant", "algebra", "formula"),
            synonyms = listOf("quadratic formula", "second degree equation", "solving quadratic", "discriminant b2-4ac"),
            formula = "x = (-b ± √(b² - 4ac)) / (2a)",
            defEn = "A quadratic equation is in the form ax² + bx + c = 0. Its roots are solved using the Quadratic Formula: x = (-b ± √(b² - 4ac)) / (2a). The discriminant Δ = b² - 4ac determines root types.",
            defAm = "ኳድራቲክ ኢኩዌዥን ax² + bx + c = 0 ቅርፅ አለው። ሥሮቹ በፎርሙላው x = (-b ± √(b² - 4ac)) / (2a) ይገኛሉ። ዲ스크ሪሚናንት Δ = b² - 4ac የሥሮችን አይነት ይወስናል።",
            defOm = "Hundeen kuwaadraatiikii ax² + bx + c = 0 foormulaa x = (-b ± √(b² - 4ac)) / (2a) tiin argama.",
            exampleEn = "Example: For x² - 5x + 6 = 0 (a=1, b=-5, c=6), Δ = 25 - 24 = 1. Roots are x = (5 ± 1)/2 → x = 3 and x = 2.",
            exampleAm = "ምሳሌ፦ ለ x² - 5x + 6 = 0 ሥሮቹ x = 3 እና x = 2 ናቸው።",
            exampleOm = "Fakkeenya: x² - 5x + 6 = 0 tiif hundotonni x = 3 fi x = 2 ta'an."
        ),
        StemConceptKnowledge(
            title = "Pythagorean Theorem & Geometry",
            subject = "Mathematics",
            keywords = listOf("pythagoras", "pythagorean", "triangle", "hypotenuse", "right", "geometry", "angle"),
            synonyms = listOf("pythagorean theorem", "right triangle", "hypotenuse formula", "triangle side"),
            formula = "a² + b² = c²",
            defEn = "The Pythagorean Theorem states that in any right-angled triangle, the square of the hypotenuse side (c) equals the sum of squares of the other two sides (a and b): a² + b² = c².",
            defAm = "የፓይታጎረስ ቴዎረም እንደሚለው በማንኛውም ማዕዘናዊ ሶስት ማዕዘን (right triangle) ውስጥ የሃይፖቴኑስ ካሬ ከቀሪዎቹ ሁለት ጎኖች ካሬ ድምር ጋር እኩል ነው፦ a² + b² = c²።",
            defOm = "Seerri Pythagoras akka agarsiisutti triyaangilii sarara sirrii keessatti a² + b² = c² ta'a.",
            exampleEn = "Formula: c = √(a² + b²). If side a = 3 cm and side b = 4 cm, Hypotenuse c = √(3² + 4²) = √(9 + 16) = √25 = 5 cm.",
            exampleAm = "ፎርሙላ፦ c = √(a² + b²)። ጎን a = 3 cm እና b = 4 cm ከሆነ c = 5 cm ይሆናል።",
            exampleOm = "Foormulaa: c = √(a² + b²). Yos a = 3 cm fi b = 4 cm ta'e, c = 5 cm ta'a."
        ),
        StemConceptKnowledge(
            title = "Vectors & Scalars",
            subject = "Mathematics / Physics",
            keywords = listOf("vector", "scalar", "magnitude", "direction", "displacement", "force", "velocity", "component"),
            synonyms = listOf("vector quantity", "scalar quantity", "vector addition", "resultant vector"),
            defEn = "A Scalar quantity has magnitude only (e.g., mass, time, temperature, distance). A Vector quantity has both magnitude and direction (e.g., displacement, velocity, force, acceleration).",
            defAm = "ስካላር (Scalar) መጠን ብቻ ያለው ሲሆን (ለምሳሌ፡ ማስ፣ ጊዜ፣ ርቀት)፤ ቬክተር (Vector) ደግሞ መጠን እና አቅጣጫ አለው (ለምሳሌ፡ ቪሎሲቲ፣ ኃይል፣ አክሰሌሬሽን)።",
            defOm = "Hamma (Scalar) guddistuu qofa qaba (ulfaatina, yeroo). Vector immoo guddistuu fi kallattii qaba (saffisa kallattii, humna).",
            exampleEn = "Example: 50 km/h is speed (Scalar). 50 km/h North is velocity (Vector). Vectors add using tip-to-tail or component methods.",
            exampleAm = "ምሳሌ፦ 50 km/h ስፒድ (ስካላር) ሲሆን፤ 50 km/h ወደ ሰሜን ቪሎሲቲ (ቬክተር) ነው።",
            exampleOm = "Fakkeenya: 50 km/h saffisa (Scalar). 50 km/h gara Kaabaa velocity (Vector)."
        ),
        StemConceptKnowledge(
            title = "Algorithms & Computing Principles",
            subject = "Technology & CS",
            keywords = listOf("algorithm", "code", "programming", "binary", "complexity", "search", "sort", "data"),
            synonyms = listOf("computer algorithm", "binary search", "time complexity", "big o notation"),
            defEn = "An algorithm is a step-by-step sequence of unambiguous instructions to solve a problem. Efficiency is analyzed using Big-O notation (e.g., Binary Search runs in O(log n) time).",
            defAm = "አልጎሪዝም (Algorithm) አንድን ችግር ለመፍታት ደረጃ በደረጃ የተቀመጠ አመክንዮአዊ መመሪያ ነው። የጊዜ ፍጥነቱ በ Big-O notation ይለካል (ለምሳሌ ባይነሪ ሰርች O(log n) ነው።)",
            defOm = "Algorithmiin adeemsa tartiiba tarkaanfiiwwan sammuu kompiyuutaraan rakkina tokko furuuf barreeffamu dha. Saffisni isaa Big-O tiin safarama.",
            exampleEn = "Binary Search: Repeatedly divides a sorted search list in half, achieving O(log n) time complexity.",
            exampleAm = "ባይነሪ ሰርች፦ የፍለጋ ቦታውን በግማሽ በመክፈል በ O(log n) ፍጥነት ይፈልጋል።",
            exampleOm = "Binary Search: Iddoo barbaacha bakka lamatti qooduun saffisa O(log n) tin barbaada."
        )
    )

    fun extractConversationContext(history: List<ChatMessage>): ChatContextState {
        var activeTopic = ""
        var activeSubject = ""
        var activeFormula = ""
        var wasOfficial = false
        val topics = mutableListOf<Pair<String, Boolean>>()
        val variablesMap = mutableMapOf<String, Double>()
        var lastTitle = ""
        var lastSummary = ""

        val regexVarAssignment = Regex("(?:let|set|if|given)?\\s*([a-zA-Z]{1,3})\\s*=\\s*(\\d+(?:\\.\\d+)?)")

        for (msg in history.reversed()) {
            if (msg.sender == ChatSender.AI) {
                if (lastTitle.isBlank()) {
                    lastTitle = msg.title
                    lastSummary = msg.textEn.take(150)
                }
                if (activeTopic.isBlank() && msg.title.isNotBlank() && !msg.title.startsWith("EthioSTEM") && !msg.title.contains("Welcome")) {
                    activeTopic = msg.title
                    activeSubject = msg.subject
                    wasOfficial = msg.isOfficialCurriculum
                }
                if (activeFormula.isBlank()) {
                    val formulaMatch = Regex("[A-Z][a-z]?\\s*=\\s*[^\\n\\.#]+").find(msg.textEn)
                    if (formulaMatch != null) {
                        activeFormula = formulaMatch.value.trim()
                    }
                }
                if (msg.title.isNotBlank() && !msg.title.startsWith("EthioSTEM")) {
                    topics.add(Pair(msg.title, msg.isOfficialCurriculum))
                }
            } else if (msg.sender == ChatSender.USER) {
                val cleanText = msg.textEn.substringAfter(":\n\"").substringBefore("\"").trim()
                regexVarAssignment.findAll(cleanText).forEach { match ->
                    val varName = match.groupValues[1].lowercase()
                    val varVal = match.groupValues[2].toDoubleOrNull()
                    if (varVal != null) {
                        variablesMap[varName] = varVal
                    }
                }

                if (activeTopic.isBlank() && cleanText.length in 3..60 && !cleanText.contains("?") && !cleanText.lowercase().startsWith("what")) {
                    activeTopic = cleanText.replaceFirstChar { it.uppercase() }
                }
            }
        }

        return ChatContextState(
            activeTopic = activeTopic,
            activeSubject = if (activeSubject.isNotBlank()) activeSubject else "STEM Context",
            activeFormula = activeFormula,
            activeVariables = variablesMap,
            wasPreviousOfficialCurriculum = wasOfficial,
            conversationTopics = topics.distinctBy { it.first },
            lastAiResponseTitle = lastTitle,
            lastAiResponseSummary = lastSummary
        )
    }

    private fun enrichQueryWithContext(rawQuery: String, context: ChatContextState): String {
        if (context.activeTopic.isBlank()) return rawQuery

        val lower = rawQuery.lowercase().trim()
        val queryWords = lower.split(Regex("\\s+")).filter { it.isNotBlank() }

        // Pronoun / Anaphora resolution
        val hasPronoun = queryWords.any { it in setOf("it", "its", "this", "that", "they", "them", "these", "those") }
        val topicLower = context.activeTopic.lowercase()

        val isFormulaRequest = lower.contains("formula") || lower.contains("equation") || lower.contains("how to calculate")
        val isExampleRequest = lower.contains("example") || lower.contains("sample problem") || lower.contains("practical")
        val isExplainRequest = lower.contains("explain simply") || lower.contains("what is it") || lower.contains("how does it work") || lower.contains("why")
        val isTypesRequest = lower.contains("types") || lower.contains("kinds") || lower.contains("components") || lower.contains("steps") || lower.contains("parts")

        if (!lower.contains(topicLower)) {
            when {
                isFormulaRequest -> return "What is the formula for ${context.activeTopic}?"
                isExampleRequest -> return "Give an example and problem for ${context.activeTopic}"
                isTypesRequest -> return "What are the types, components, or steps of ${context.activeTopic}?"
                isExplainRequest || hasPronoun || queryWords.size <= 4 -> return "$rawQuery regarding ${context.activeTopic}"
            }
        }

        return rawQuery
    }

    private fun isNonStemQuery(tokens: Set<String>, lowerQuery: String): Boolean {
        val nonStemTokens = setOf(
            "recipe", "cook", "pizza", "food", "movie", "song", "music", "game",
            "football", "soccer", "match", "worldcup", "president", "capital",
            "fashion", "clothes", "shopping", "price", "hotel", "travel", "celebrity"
        )
        return tokens.any { it in nonStemTokens } ||
                lowerQuery.contains("how to make pizza") ||
                lowerQuery.contains("who won") ||
                lowerQuery.contains("capital of")
    }

    private fun handleNonStemQuery(): AiExplanationResponse {
        return AiExplanationResponse(
            titleEn = "Non-STEM Topic Notice",
            answerEn = "This topic is outside STEM (Science, Technology, Engineering & Math) subjects. As your EthioSTEM AI Tutor, I specialize in Physics, Chemistry, Biology, Mathematics, Computer Science, and reading your textbook pages!",
            answerAm = "ይህ ጥያቄ ከሳይንስ እና ሒሳብ (STEM) ትምህርቶች ውጭ ነው። እንደ EthioSTEM AI አጋዥዎ በፊዚክስ፣ ኬሚስትሪ፣ ባዮሎጂ እና ሒሳብ ወይም የትምህርት መጽሐፍትን በማንበብ ልረዳዎ እችላለሁ!",
            answerOm = "Gaaffiin kun saayinsii fi herregaa (STEM) ala dha. Akka barsiisaa AI EthioSTEM tiin fiiziksii, keemistrii, baayoloojii fi herregaan si gargaaruu nan danda'a!",
            relatedSubject = "NON-STEM NOTICE",
            isOfficialCurriculum = false,
            dataNoticeEn = "ℹ️ Question is outside STEM subjects.",
            dataNoticeAm = "ℹ️ ጥያቄው ከSTEM ትምህርቶች ውጭ ነው።",
            dataNoticeOm = "ℹ️ Gaaffiin kun saayinsii fi herregaa ala dha."
        )
    }

    private fun isHistoryMetaQuery(lowerQuery: String): Boolean {
        return lowerQuery.contains("what did we talk") ||
                lowerQuery.contains("what have we discussed") ||
                lowerQuery.contains("topics covered") ||
                lowerQuery.contains("summarize our chat") ||
                lowerQuery.contains("summarize conversation") ||
                lowerQuery.contains("chat history") ||
                lowerQuery.contains("what was my question")
    }

    private fun handleHistoryMetaQuery(context: ChatContextState): AiExplanationResponse {
        val topics = context.conversationTopics
        if (topics.isEmpty()) {
            return AiExplanationResponse(
                titleEn = "Conversation Summary",
                answerEn = "We just started our conversation! Ask me any STEM question, physics formula, chemistry concept, or biology term to get started.",
                answerAm = "ውይይታችንን ገና ጀምረናል! ማንኛውንም የፊዚክስ፣ ኬሚስትሪ፣ ባዮሎጂ ወይም ሒሳብ ጥያቄ ይጠይቁኝ።",
                answerOm = "Marii keenya ammaduma eegalle! Gaaffii fiiziksii, keemistrii, baayoloojii ykn herregaa kamiyyuu gaafadhu.",
                relatedSubject = "Chat Context",
                isOfficialCurriculum = false
            )
        }

        val topicListEn = topics.mapIndexed { idx, (t, isOfficial) ->
            val tag = if (isOfficial) "[Official Curriculum]" else "[Out of Curriculum Data]"
            "${idx + 1}. $t $tag"
        }.joinToString("\n")

        val topicListAm = topics.mapIndexed { idx, (t, isOfficial) ->
            val tag = if (isOfficial) "[ኦፊሴላዊ መጽሐፍ]" else "[ከመጽሐፍ ውጭ]"
            "${idx + 1}. $t $tag"
        }.joinToString("\n")

        val topicListOm = topics.mapIndexed { idx, (t, isOfficial) ->
            val tag = if (isOfficial) "[Kitaaba Ofiisiyalaa]" else "[Kuusaa Ala]"
            "${idx + 1}. $t $tag"
        }.joinToString("\n")

        return AiExplanationResponse(
            titleEn = "Conversation Summary (${topics.size} Topics Covered)",
            answerEn = "Here are the topics we have discussed in this chat session:\n\n$topicListEn\n\nFeel free to ask a follow-up question about any of these concepts!",
            answerAm = "በዚህ የውይይት ክፍለ-ጊዜ የተወያየንባቸው ርዕሶች፦\n\n$topicListAm\n\nከእነዚህ ርዕሶች ስለማንኛውም ተጨማሪ ጥያቄ መጠየቅ ይችላሉ!",
            answerOm = "Mata-duureewwan marii kana keessatti kaasne:\n\n$topicListOm\n\nGaaffii dabalataa mata-dureewwan kana irratti gaafachuu dandeessa!",
            relatedSubject = "Chat Memory Summary",
            isOfficialCurriculum = false
        )
    }

    fun askQuestion(rawQuery: String, history: List<ChatMessage> = emptyList()): AiExplanationResponse {
        val query = rawQuery.trim()
        if (query.isBlank()) {
            return AiExplanationResponse(
                titleEn = "Ask Anything or Scan Textbook",
                answerEn = "Type any science, math or formula question (e.g., 'What is gravity?', 'Explain photosynthesis', 'v = 50/2'), or scan a page with your camera.",
                answerAm = "ማንኛውንም የሳይንስ/ሒሳብ ጥያቄ ይጻፉ (ለምሳሌ፡ 'ግራቪቲ ምንድን ነው?', 'Photosynthesis') ወይም ካሜራውን ይጠቀሙ።",
                answerOm = "Gaaffii saayinsii ykn herregaa kamiyyuu barreessi (fakkeenyaaf: 'Gravityn maali?', 'Photosynthesis') ykn kaameeraa fayyadami.",
                relatedSubject = "Interactive AI Tutor"
            )
        }

        val lowerQuery = query.lowercase()

        // 1. Context Extraction from Full Chat History
        val chatContext = extractConversationContext(history)

        // 2. Meta-Query Handler (Queries about the chat conversation itself)
        if (isHistoryMetaQuery(lowerQuery)) {
            return handleHistoryMetaQuery(chatContext)
        }

        // 3. Handle Greetings & General Conversational Intent
        if (lowerQuery in setOf("hi", "hello", "hey", "selam", "ሰላም", "akkam", "who are you", "help", "what can you do")) {
            return AiExplanationResponse(
                titleEn = "EthioSTEM Interactive AI Tutor",
                answerEn = "Hello! I am your AI STEM Tutor. I remember our chat context and distinguish between official installed textbook data vs out-of-curriculum AI knowledge.",
                answerAm = "ሰላም! እኔ የEthioSTEM AI አጋዥ ነኝ። የውይይት ይዘታችንን እያስታወስኩ በኦፊሴላዊ መጽሐፍ እና ከመጽሐፍ ውጭ መረጃዎችን በመለየት እመልሳለሁ።",
                answerOm = "Akkam! Ani barsiisaa AI EthioSTEM keeti. Seenaa marii keenyaa yaadachuun deebii ofiisiyalaa fi kan ala ta'e addaan baaseen deebisa.",
                relatedSubject = "Interactive Tutor",
                isOfficialCurriculum = false
            )
        }

        // 4. Enrich query with Context (Anaphora & Pronoun Resolution)
        val enrichedQuery = enrichQueryWithContext(query, chatContext)
        val lowerEnriched = enrichedQuery.lowercase()

        val queryTokens = lowerEnriched
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length > 2 && it !in stopWords }
            .toSet()

        // 5. Non-STEM Filter
        if (isNonStemQuery(queryTokens, lowerQuery)) {
            return handleNonStemQuery()
        }

        // 6. Context-Aware Math & Scientific Calculation Resolver
        val calcResult = evaluateContextualCalculation(enrichedQuery, chatContext)
        if (calcResult != null) {
            return calcResult
        }

        val chapters = OfflineStemRepository.getChapters()

        // 7. Official Asset Curriculum Search (Textbook matching)
        val matchedTerms = mutableListOf<Triple<String, String, String>>()
        var detectedSubject = ""
        var isCurriculumMatch = false

        for (chapter in chapters) {
            for (term in chapter.glossary) {
                val coreTerm = term.termEn.lowercase().substringBefore("(").trim()
                val termWords = coreTerm.split(" ").filter { it.length > 3 }
                if (lowerEnriched.contains(coreTerm) || termWords.any { it in queryTokens }) {
                    matchedTerms.add(
                        Triple(
                            "${term.termEn}: ${term.definitionEn}",
                            "${term.termAm}፦ ${term.definitionAm}",
                            "${term.termOm}: ${term.definitionOm}"
                        )
                    )
                    detectedSubject = "Grade ${chapter.grade} ${chapter.subject}"
                    isCurriculumMatch = true
                }
            }
        }

        var bestSectionScore = 0
        var bestSectionTitle = ""
        var bestSectionEn = ""
        var bestSectionAm = ""
        var bestSectionOm = ""

        for (chapter in chapters) {
            for (section in chapter.sections) {
                val sectionText = "${section.headingEn} ${section.bodyEn} ${section.keyTakeawayEn}".lowercase()
                val overlapScore = queryTokens.count { token -> sectionText.contains(token) }
                if (overlapScore > bestSectionScore) {
                    bestSectionScore = overlapScore
                    bestSectionTitle = section.headingEn
                    bestSectionEn = "${section.bodyEn}\n\n💡 Key Idea: ${section.keyTakeawayEn}"
                    bestSectionAm = section.explanationAm
                    bestSectionOm = section.explanationOm
                    detectedSubject = "Grade ${chapter.grade} ${chapter.subject}"
                    isCurriculumMatch = true
                }
            }
        }

        if (isCurriculumMatch && (bestSectionScore >= 1 || matchedTerms.isNotEmpty())) {
            val enBuilder = StringBuilder()
            val amBuilder = StringBuilder()
            val omBuilder = StringBuilder()

            if (bestSectionScore >= 1) {
                enBuilder.append(bestSectionEn)
                amBuilder.append(bestSectionAm)
                omBuilder.append(bestSectionOm)
            }

            if (matchedTerms.isNotEmpty()) {
                if (enBuilder.isNotEmpty()) {
                    enBuilder.append("\n\n📌 Official Textbook Terms:\n")
                    amBuilder.append("\n\n📌 ኦፊሴላዊ የመጽሐፍ ቃላት፦\n")
                    omBuilder.append("\n\n📌 Jechoota Kitaaba Ofiisiyalaa:\n")
                }
                matchedTerms.distinct().forEach { (en, am, om) ->
                    enBuilder.append("• $en\n")
                    amBuilder.append("• $am\n")
                    omBuilder.append("• $om\n")
                }
            }

            return AiExplanationResponse(
                titleEn = if (bestSectionTitle.isNotEmpty()) bestSectionTitle else if (chatContext.activeTopic.isNotBlank()) "Topic: ${chatContext.activeTopic}" else "Official Curriculum Match",
                answerEn = enBuilder.toString().trim(),
                answerAm = amBuilder.toString().trim(),
                answerOm = omBuilder.toString().trim(),
                relatedSubject = "OFFICIAL CURRICULUM • $detectedSubject",
                isOfficialCurriculum = true,
                dataNoticeEn = null,
                dataNoticeAm = null,
                dataNoticeOm = null
            )
        }

        // 8. STEM Knowledge Base Search with Synonym & Keyword Score
        var bestKbMatch: StemConceptKnowledge? = null
        var maxKbScore = 0

        for (concept in stemKnowledgeBase) {
            var score = 0
            val titleLower = concept.title.lowercase()
            if (lowerEnriched.contains(titleLower)) score += 10
            for (syn in concept.synonyms) {
                if (lowerEnriched.contains(syn.lowercase())) score += 8
            }
            for (kw in concept.keywords) {
                if (lowerEnriched.contains(kw.lowercase())) score += 3
                if (queryTokens.contains(kw.lowercase())) score += 2
            }
            if (score > maxKbScore) {
                maxKbScore = score
                bestKbMatch = concept
            }
        }

        if (bestKbMatch != null && maxKbScore >= 2) {
            val isFollowUp = chatContext.activeTopic.isNotBlank() && (lowerQuery.split(" ").size <= 5 || lowerQuery.contains("it") || lowerQuery.contains("example"))
            val noticeEn = if (isFollowUp) "ℹ️ Continuing follow-up context (${chatContext.activeTopic}):" else OUT_OF_DATA_NOTICE_EN
            val noticeAm = if (isFollowUp) "ℹ️ የቀጠለ የውይይት ይዘት፦ (${chatContext.activeTopic})" else OUT_OF_DATA_NOTICE_AM
            val noticeOm = if (isFollowUp) "ℹ️ Marii kan fufiinsaan deebi'e: (${chatContext.activeTopic})" else OUT_OF_DATA_NOTICE_OM

            val formulaTextEn = if (bestKbMatch.formula != null) "\n\n📐 Key Formula:\n${bestKbMatch.formula}" else ""
            val formulaTextAm = if (bestKbMatch.formula != null) "\n\n📐 ዋና ፎርሙላ፦\n${bestKbMatch.formula}" else ""
            val formulaTextOm = if (bestKbMatch.formula != null) "\n\n📐 Foormulaa Ijoo:\n${bestKbMatch.formula}" else ""

            return AiExplanationResponse(
                titleEn = bestKbMatch.title,
                answerEn = "${bestKbMatch.defEn}$formulaTextEn\n\n📌 Example / Problem:\n${bestKbMatch.exampleEn}",
                answerAm = "${bestKbMatch.defAm}$formulaTextAm\n\n📌 ምሳሌ / ስሌት፦\n${bestKbMatch.exampleAm}",
                answerOm = "${bestKbMatch.defOm}$formulaTextOm\n\n📌 Fakkeenya / Yaali:\n${bestKbMatch.exampleOm}",
                relatedSubject = "OUT OF CURRICULUM • ${bestKbMatch.subject}",
                isOfficialCurriculum = false,
                dataNoticeEn = noticeEn,
                dataNoticeAm = noticeAm,
                dataNoticeOm = noticeOm
            )
        }

        // 9. Out-Of-Curriculum Context-Aware Multilingual Synthesizer
        return synthesizeSensibleReply(query, queryTokens, chatContext)
    }

    private fun evaluateContextualCalculation(
        enrichedQuery: String,
        context: ChatContextState
    ): AiExplanationResponse? {
        val clean = enrichedQuery.lowercase().trim()

        // 1. Force (F = m * a) solver
        val forceMatch = Regex("(?:force|f)\\s*=\\s*(\\d+\\.?\\d*)\\s*[*x×]?\\s*(\\d+\\.?\\d*)").find(clean)
        if (forceMatch != null) {
            val m = forceMatch.groupValues[1].toDoubleOrNull() ?: 0.0
            val a = forceMatch.groupValues[2].toDoubleOrNull() ?: 0.0
            val f = m * a
            return AiExplanationResponse(
                titleEn = "Newton's 2nd Law Force Solver (F = m × a)",
                answerEn = "Given: Mass m = $m kg, Acceleration a = $a m/s².\nFormula: F = m × a = $m × $a = $f N (Newtons).",
                answerAm = "የተሰጠ፦ ማስ m = $m kg፣ አክሰሌሬሽን a = $a m/s²።\nፎርሙላ፦ F = m × a = $m × $a = $f N (ኒውተን)።",
                answerOm = "Kennamaa: Ulfaata m = $m kg, Saffisiisa a = $a m/s².\nFoormulaa: F = m × a = $m × $a = $f N.",
                relatedSubject = "PHYSICS SOLVER",
                isOfficialCurriculum = true
            )
        }

        // 2. Velocity (v = d / t) solver
        val velocityMatch = Regex("(?:v|speed|velocity)\\s*=\\s*(\\d+\\.?\\d*)\\s*/\\s*(\\d+\\.?\\d*)").find(clean)
        if (velocityMatch != null) {
            val d = velocityMatch.groupValues[1].toDoubleOrNull() ?: 0.0
            val t = velocityMatch.groupValues[2].toDoubleOrNull() ?: 1.0
            val v = if (t != 0.0) d / t else 0.0
            return AiExplanationResponse(
                titleEn = "Velocity Calculation (v = d / t)",
                answerEn = "Given: Distance d = $d m, Time t = $t s.\nFormula: v = d / t = $d / $t = $v m/s.",
                answerAm = "የተሰጠ፦ ርቀት d = $d m፣ ጊዜ t = $t s።\nፎርሙላ፦ v = d / t = $d / $t = $v m/s።",
                answerOm = "Kennamaa: Fageenya d = $d m, Yeroo t = $t s.\nFoormulaa: v = d / t = $d / $t = $v m/s.",
                relatedSubject = "PHYSICS SOLVER",
                isOfficialCurriculum = true
            )
        }

        // 3. Ohm's Law (V = I * R) solver
        val ohmMatch = Regex("(?:voltage|v)\\s*=\\s*(\\d+\\.?\\d*)\\s*[*x×]?\\s*(\\d+\\.?\\d*)").find(clean)
        if (ohmMatch != null && (clean.contains("ohm") || clean.contains("current") || clean.contains("resistance") || clean.contains("amp") || clean.contains("volt"))) {
            val i = ohmMatch.groupValues[1].toDoubleOrNull() ?: 0.0
            val r = ohmMatch.groupValues[2].toDoubleOrNull() ?: 0.0
            val v = i * r
            return AiExplanationResponse(
                titleEn = "Ohm's Law Solver (V = I × R)",
                answerEn = "Given: Current I = $i A, Resistance R = $r Ω.\nFormula: Voltage V = I × R = $i × $r = $v V (Volts).",
                answerAm = "የተሰጠ፦ கரንድ I = $i A፣ ሬሲስታንስ R = $r Ω።\nፎርሙላ፦ V = I × R = $i × $r = $v V (ቮልት)።",
                answerOm = "Kennamaa: Dambalii I = $i A, Resistance R = $r Ω.\nFoormulaa: Voltage V = I × R = $i × $r = $v V.",
                relatedSubject = "PHYSICS SOLVER",
                isOfficialCurriculum = true
            )
        }

        // 4. Work (W = F * d) solver
        val workMatch = Regex("(?:work|w)\\s*=\\s*(\\d+\\.?\\d*)\\s*[*x×]?\\s*(\\d+\\.?\\d*)").find(clean)
        if (workMatch != null && (clean.contains("joule") || clean.contains("force") || clean.contains("distance") || clean.contains("work"))) {
            val f = workMatch.groupValues[1].toDoubleOrNull() ?: 0.0
            val d = workMatch.groupValues[2].toDoubleOrNull() ?: 0.0
            val w = f * d
            return AiExplanationResponse(
                titleEn = "Work Calculation (W = F × d)",
                answerEn = "Given: Force F = $f N, Distance d = $d m.\nFormula: Work W = F × d = $f × $d = $w J (Joules).",
                answerAm = "የተሰጠ፦ ኃይል F = $f N፣ ርቀት d = $d m።\nፎርሙላ፦ W = F × d = $f × $d = $w J (ጁል)።",
                answerOm = "Kennamaa: Humna F = $f N, Fageenya d = $d m.\nFoormulaa: W = F × d = $f × $d = $w J.",
                relatedSubject = "PHYSICS SOLVER",
                isOfficialCurriculum = true
            )
        }

        // 5. Implicit Context-Driven Variable Solver (e.g. user says "m=10, a=3" after Newton topic)
        if (context.activeTopic.lowercase().contains("newton") || context.activeTopic.lowercase().contains("force")) {
            val mVal = context.activeVariables["m"] ?: Regex("m\\s*=\\s*(\\d+\\.?\\d*)").find(clean)?.groupValues?.get(1)?.toDoubleOrNull()
            val aVal = context.activeVariables["a"] ?: Regex("a\\s*=\\s*(\\d+\\.?\\d*)").find(clean)?.groupValues?.get(1)?.toDoubleOrNull()
            if (mVal != null && aVal != null) {
                val fVal = mVal * aVal
                return AiExplanationResponse(
                    titleEn = "Contextual Force Calculation (F = m × a)",
                    answerEn = "Context: ${context.activeTopic}\nInputs: Mass m = $mVal kg, Acceleration a = $aVal m/s².\nFormula: Force F = m × a = $mVal × $aVal = $fVal N.",
                    answerAm = "ይዘት፦ ${context.activeTopic}\nየተሰጠ፦ m = $mVal kg, a = $aVal m/s²።\nፎርሙላ፦ F = m × a = $mVal × $aVal = $fVal N።",
                    answerOm = "Marii: ${context.activeTopic}\nKennamaa: m = $mVal kg, a = $aVal m/s².\nFoormulaa: F = m × a = $mVal × $aVal = $fVal N.",
                    relatedSubject = "CONTEXTUAL PHYSICS SOLVER",
                    isOfficialCurriculum = true
                )
            }
        }

        // 6. Direct Math Arithmetic Resolver
        val mathMatch = Regex("^(\\d+\\.?\\d*)\\s*([+\\-*/x×÷^])\\s*(\\d+\\.?\\d*)$").find(clean)
        if (mathMatch != null) {
            val a = mathMatch.groupValues[1].toDoubleOrNull() ?: 0.0
            val op = mathMatch.groupValues[2]
            val b = mathMatch.groupValues[3].toDoubleOrNull() ?: 0.0
            val result = when (op) {
                "+", "plus" -> a + b
                "-", "minus" -> a - b
                "*", "x", "×" -> a * b
                "/", "÷" -> if (b != 0.0) a / b else Double.NaN
                "^" -> a.pow(b)
                else -> 0.0
            }

            val formatted = if (result % 1.0 == 0.0) result.toLong().toString() else "%.2f".format(result)
            return AiExplanationResponse(
                titleEn = "Mathematics Computation",
                answerEn = "Calculation: $a $op $b = $formatted",
                answerAm = "ስሌት፦ $a $op $b = $formatted",
                answerOm = "Shalama: $a $op $b = $formatted",
                relatedSubject = "MATH SOLVER",
                isOfficialCurriculum = true
            )
        }

        return null
    }

    private fun synthesizeSensibleReply(
        query: String,
        tokens: Set<String>,
        context: ChatContextState
    ): AiExplanationResponse {
        val topicTitle = if (context.activeTopic.isNotBlank() && (query.split(" ").size <= 5 || query.contains("it") || query.contains("this"))) {
            "${context.activeTopic}: ${query.replaceFirstChar { it.uppercase() }}"
        } else {
            query.trim().split(" ").take(6).joinToString(" ").replaceFirstChar { it.uppercase() }
        }

        val keywordList = tokens.take(4).joinToString(", ")
        val domain = when {
            tokens.any { it in setOf("force", "speed", "motion", "light", "wave", "mass", "energy", "circuit", "volt", "ray", "spectrum", "gravity", "ohm", "ampere") } -> "Physics"
            tokens.any { it in setOf("acid", "base", "atom", "bond", "reaction", "element", "gas", "solution", "mol", "compound", "ph", "alkali", "ion") } -> "Chemistry"
            tokens.any { it in setOf("cell", "plant", "gene", "blood", "organ", "body", "specie", "leaf", "heart", "tissue", "photosynthesis", "dna", "mitosis") } -> "Biology"
            tokens.any { it in setOf("number", "equation", "angle", "line", "ratio", "graph", "triangle", "percent", "sum", "derivative", "calculus", "vector") } -> "Mathematics"
            context.activeSubject.isNotBlank() && !context.activeSubject.contains("STEM") -> context.activeSubject
            else -> "General STEM Science"
        }

        val contextNoteEn = if (context.activeTopic.isNotBlank()) "\n(Context: Continuing from ${context.activeTopic})" else ""
        val contextNoteAm = if (context.activeTopic.isNotBlank()) "\n(በውይይታችን ርዕስ ${context.activeTopic} መሠረት)" else ""
        val contextNoteOm = if (context.activeTopic.isNotBlank()) "\n(Marii keenya ${context.activeTopic} irratti hundaa'uun)" else ""

        val answerEn = """
            Scientific Explanation for "$topicTitle":$contextNoteEn
            
            1. Core Principle:
            This inquiry relates to fundamental principles in Grade 9-12 $domain. It focuses on how physical quantities, mathematical models, or biological systems behave under specific principles.
            
            2. Detailed Insight:
            When examining this topic, key variables to analyze include: ${if (keywordList.isNotBlank()) keywordList else "primary system factors"}. Changes in one parameter directly affect the system's equilibrium or output.
            
            3. Educational Guidance:
            Review related Grade 9-12 $domain textbook chapters or test interactive calculations in the Virtual Lab to deepen your understanding!
        """.trimIndent()

        val answerAm = """
            ለ "$topicTitle" የተዘጋጀ ሳይንሳዊ ትንተና፦$contextNoteAm
            
            1. መሠረታዊ መርህ፦
            ይህ ጥያቄ ከ 9-12ኛ ክፍል የ $domain ትምህርት መሠረታዊ ህጎች ጋር የተያያዘ ነው።
            
            2. ዝርዝር ትንተና፦
            ይህንን ትምህርታዊ ርዕስ ሲያጠኑ ዋና ዋናዎቹን ተለዋዋጮች (${if (keywordList.isNotBlank()) keywordList else "የስርዓቱ ዋና ክፍሎች"}) ግምት ውስጥ ማስገባት ያስፈልጋል።
            
            3. የማጠናከሪያ ምክር፦
            ተዛማጅ የ9-12ኛ ክፍል የ $domain ትምህርቶችን ያንብቡ፤ ወይም በVirtual Lab ውስጥ ያሉትን ስሌቶች ይሞክሩ!
        """.trimIndent()

        val answerOm = """
            Tahlila Saayinsawaa "$topicTitle" irratti:$contextNoteOm
            
            1. Seera Bu'uuraa:
            Gaaffiin kun seera bu'uuraa kutaa 9-12 $domain wajjin wal-qabata.
            
            2. Jijjiiramoota Ijoo fi Ibsa Bal'aa:
            Yeroo mata-duree kana qorattu, jijjiiramoota ijoo (${if (keywordList.isNotBlank()) keywordList else "qaamota ijoo"}) xiinxali.
            
            3. Gorsa Barnootaa:
            Kutaa 9-12 $domain keessatti barreeffamoota wal-fakkaatan ykn Virtual Lab keessatti yaali!
        """.trimIndent()

        return AiExplanationResponse(
            titleEn = topicTitle,
            answerEn = answerEn,
            answerAm = answerAm,
            answerOm = answerOm,
            relatedSubject = "OUT OF CURRICULUM • $domain",
            isOfficialCurriculum = false,
            dataNoticeEn = OUT_OF_DATA_NOTICE_EN,
            dataNoticeAm = OUT_OF_DATA_NOTICE_AM,
            dataNoticeOm = OUT_OF_DATA_NOTICE_OM
        )
    }
}
