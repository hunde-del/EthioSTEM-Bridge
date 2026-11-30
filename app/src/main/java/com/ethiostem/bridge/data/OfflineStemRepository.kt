package com.ethiostem.bridge.data

object OfflineStemRepository {

    fun getChapters(): List<StemChapter> = listOf(
        StemChapter(
            id = "phys_g9_ch2",
            subject = "Physics",
            grade = 9,
            titleEn = "Motion in a Straight Line",
            titleAm = "ቀጥተኛ መስመር እንቅስቃሴ",
            titleOm = "Sochii Sarara Qajeelaa",
            sections = listOf(
                BilingualSection(
                    sectionId = "sec_1",
                    headingEn = "Distance vs. Displacement",
                    bodyEn = "Distance is a scalar quantity that refers to how much ground an object has covered during its motion. Displacement is a vector quantity that refers to how far out of place an object is; it is the object's overall change in position.",
                    explanationAm = "ርቀት (Distance) አንድ አካል በእንቅስቃሴው ወቅት የሸፈነውን አጠቃላይ መንገድ የሚለካ ሲሆን አቅጣጫ የለውም። መፈናቀል (Displacement) ግን ከመነሻው ነጥብ እስከ መድረሻው ያለውን አጭሩን ቀጥተኛ ርቀት ከአቅጣጫ ጋር የሚገልጽ ነው።",
                    explanationOm = "Fageenyi (Distance) hammi lafa qaamni tokko yeroo socho'u uwwise yoo ta'u kallattii hin qabu. Qaxxaamurri (Displacement) garuu jijjiirama iddoo waliigalaa qaamichaa kan kallattii qabuudha.",
                    keyTakeawayEn = "Distance = Total path (No direction). Displacement = Shortest straight path + Direction."
                ),
                BilingualSection(
                    sectionId = "sec_2",
                    headingEn = "Speed vs. Velocity",
                    bodyEn = "Speed is the rate at which an object covers distance. Velocity is the rate at which an object changes its position in a specific direction.",
                    explanationAm = "ፍጥነት (Speed) አንድ አካል በተወሰነ ጊዜ ውስጥ ምን ያህል ርቀት እንደተጓዘ ያሳያል። ቬሎሲቲ (Velocity) ደግሞ ፍጥነትን ከተወሰነ አቅጣጫ ጋር አጣምሮ የሚገልጽ ነው።",
                    explanationOm = "Saffisni (Speed) hammamtaa fageenyaa qaamni tokko yeroo murtaa'e keessatti uwwisuudha. Veeloositiin (Velocity) immoo saffisa kallattii murtaa'e qabuudha.",
                    keyTakeawayEn = "Velocity is simply speed with a specific direction."
                )
            ),
            glossary = listOf(
                GlossaryTerm(
                    termEn = "Scalar Quantity",
                    termAm = "ስካላር መጠን",
                    termOm = "Hamma Iskilaarii",
                    definitionEn = "A physical quantity described completely by magnitude (size) alone.",
                    definitionAm = "በመጠን ብቻ የሚገለጽ አካላዊ ልኬት (ለምሳሌ፡ ርቀት፣ ጊዜ፣ ፍጥነት)።",
                    definitionOm = "Hamma fiizikaalaa hanga qofaan ibsamu (fakkeenyaaf: fageenya, yeroo)."
                ),
                GlossaryTerm(
                    termEn = "Vector Quantity",
                    termAm = "ቬክተር መጠን",
                    termOm = "Hamma Veektarii",
                    definitionEn = "A physical quantity that has both magnitude and direction.",
                    definitionAm = "መጠንም አቅጣጫም ያለው አካላዊ ልኬት (ለምሳሌ፡ መፈናቀል፣ ኃይል)።",
                    definitionOm = "Hamma fiizikaalaa hangaas ta'e kallattii qabu (fakkeenyaaf: qaxxaamura, humna)."
                )
            )
        ),
        StemChapter(
            id = "bio_g9_ch2",
            subject = "Biology",
            grade = 9,
            titleEn = "Cell Biology & Organelles",
            titleAm = "የህዋስ ስነ-ህይወት እና ክፍሎች",
            titleOm = "Baayoloojii Seelii fi Qaamolee Seelii",
            sections = listOf(
                BilingualSection(
                    sectionId = "bio_sec_1",
                    headingEn = "The Mitochondrion: Powerhouse of the Cell",
                    bodyEn = "Mitochondria are double-membrane-bound organelles found in most eukaryotic organisms. They generate most of the chemical energy needed to power the cell's biochemical reactions in the form of ATP.",
                    explanationAm = "ማይቶኮንድሪያ (Mitochondria) በህዋስ ውስጥ የሚገኝ የኃይል ማመንጫ ክፍል ነው። ምግብን ወደ ኬሚካላዊ ኃይል (ATP) በመቀየር ህዋሱ ስራውን እንዲያከናውን ጉልበት ይሰጣል።",
                    explanationOm = "Maayitookondoriyaan qaama seelii keessatti argamu ta'ee madda anniisaa seeliiti. Nyaata gara anniisaa keemikaalaa (ATP) jijjiiruun hojii seeliif humna kenna.",
                    keyTakeawayEn = "Mitochondria convert nutrients into usable cellular energy (ATP)."
                )
            ),
            glossary = listOf(
                GlossaryTerm(
                    termEn = "ATP (Adenosine Triphosphate)",
                    termAm = "ኤቲፒ (የህዋስ ኃይል)",
                    termOm = "ATP (Anniisaa Seelii)",
                    definitionEn = "The primary energy-carrying molecule used by living cells.",
                    definitionAm = "ህዋሳት ለተለያዩ ተግባራት የሚጠቀሙበት ዋና የኃይል ተሸካሚ ሞለኪውል ነው።",
                    definitionOm = "Molakiyuulii anniisaa baatu kan seelonni lubbuu qabeeyyii itti fayyadaman."
                )
            )
        )
    )
}
