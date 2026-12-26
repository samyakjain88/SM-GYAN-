package com.example.data

object Class10SyllabusData {
    val subjects: List<Class10SyllabusSubject> = listOf(
        Class10SyllabusSubject(
            key = "Mathematics",
            name = BiText("Mathematics", "गणित"),
            totalMarks = 75,
            examPattern = BiText(
                "Sample Blueprint: Objectives + 2, 3 & 4-mark numericals",
                "सैंपल ब्लूप्रिंट: वस्तुनिष्ठ + 2, 3 व 4 अंक के प्रश्न"
            ),
            chapters = listOf(
                Class10SyllabusChapter("sch_10_math_1", 1, BiText("Unit 1", "इकाई 1"), BiText("Real Numbers", "वास्तविक संख्याएँ"), "6 Marks"),
                Class10SyllabusChapter("sch_10_math_2", 2, BiText("Unit 2", "इकाई 2"), BiText("Polynomials", "बहुपद"), "5 Marks"),
                Class10SyllabusChapter("sch_10_math_4", 4, BiText("Unit 3", "इकाई 3"), BiText("Quadratic Equations", "द्विघात समीकरण"), "6 Marks"),
                Class10SyllabusChapter("sch_10_math_7", 7, BiText("Unit 4", "इकाई 4"), BiText("Coordinate Geometry", "निर्देशांक ज्यामिति"), "6 Marks"),
                Class10SyllabusChapter("sch_10_math_8", 8, BiText("Unit 5", "इकाई 5"), BiText("Introduction to Trigonometry", "त्रिकोणमिति का परिचय"), "8 Marks")
            )
        ),
        Class10SyllabusSubject(
            key = "Science",
            name = BiText("Science", "विज्ञान"),
            totalMarks = 75,
            examPattern = BiText(
                "Sample Blueprint: Chemistry, Biology & Physics theory + practical",
                "सैंपल ब्लूप्रिंट: रसायन, जीव व भौतिकी सिद्धांत + प्रायोगिक"
            ),
            chapters = listOf(
                Class10SyllabusChapter("sch_10_sci_1", 1, BiText("Chemistry", "रसायन"), BiText("Chemical Reactions & Equations", "रासायनिक अभिक्रियाएँ"), "7 Marks"),
                Class10SyllabusChapter("sch_10_sci_2", 2, BiText("Chemistry", "रसायन"), BiText("Acids, Bases and Salts", "अम्ल, क्षारक एवं लवण"), "6 Marks"),
                Class10SyllabusChapter("sch_10_sci_6", 6, BiText("Biology", "जीव विज्ञान"), BiText("Life Processes", "जैव प्रक्रम"), "8 Marks"),
                Class10SyllabusChapter("sch_10_sci_10", 10, BiText("Physics", "भौतिकी"), BiText("Light — Reflection & Refraction", "प्रकाश — परावर्तन एवं अपवर्तन"), "8 Marks"),
                Class10SyllabusChapter("sch_10_sci_12", 12, BiText("Physics", "भौतिकी"), BiText("Electricity & Ohm's Law", "विद्युत एवं ओम का नियम"), "8 Marks")
            )
        ),
        Class10SyllabusSubject(
            key = "Social Science",
            name = BiText("Social Science", "सामाजिक विज्ञान"),
            totalMarks = 75,
            examPattern = BiText(
                "Sample Blueprint: History, Geography, Civics & Economics",
                "सैंपल ब्लूप्रिंट: इतिहास, भूगोल, राजनीति व अर्थशास्त्र"
            ),
            chapters = listOf(
                Class10SyllabusChapter("sch_10_sst_his_2", 2, BiText("History", "इतिहास"), BiText("Nationalism in India", "भारत में राष्ट्रवाद"), "6 Marks"),
                Class10SyllabusChapter("sch_10_sst_geo_1", 1, BiText("Geography", "भूगोल"), BiText("Resources and Development", "संसाधन एवं विकास"), "5 Marks"),
                Class10SyllabusChapter("sch_10_sst_pol_1", 1, BiText("Civics", "राजनीति"), BiText("Power Sharing", "सत्ता की साझेदारी"), "4 Marks"),
                Class10SyllabusChapter("sch_10_sst_eco_1", 1, BiText("Economics", "अर्थशास्त्र"), BiText("Development", "विकास"), "4 Marks")
            )
        ),
        Class10SyllabusSubject(
            key = "Hindi",
            name = BiText("Hindi", "हिंदी"),
            totalMarks = 75,
            examPattern = BiText(
                "Sample Blueprint: Kshitij, Kritika, Grammar & Writing",
                "सैंपल ब्लूप्रिंट: क्षितिज, कृतिका, व्याकरण व लेखन"
            ),
            chapters = listOf(
                Class10SyllabusChapter("sch_10_hin_1", 1, BiText("Poetry", "काव्य खंड"), BiText("Surdas Ke Pad", "सूरदास के पद"), "5 Marks"),
                Class10SyllabusChapter("sch_10_hin_2", 2, BiText("Poetry", "काव्य खंड"), BiText("Ram-Lakshman-Parashuram Samvad", "राम-लक्ष्मण-परशुराम संवाद"), "5 Marks"),
                Class10SyllabusChapter("sch_10_hin_3", 3, BiText("Prose", "गद्य खंड"), BiText("Netaji Ka Chashma", "नेताजी का चश्मा"), "5 Marks"),
                Class10SyllabusChapter("sch_10_hin_4", 4, BiText("Grammar", "व्याकरण"), BiText("Hindi Vyakaran: Ras, Chhand & Alankar", "रस, छंद एवं अलंकार"), "8 Marks")
            )
        ),
        Class10SyllabusSubject(
            key = "English",
            name = BiText("English", "अंग्रेज़ी"),
            totalMarks = 75,
            examPattern = BiText(
                "Sample Blueprint: Reading, Writing, Grammar & First Flight",
                "सैंपल ब्लूप्रिंट: पठन, लेखन, व्याकरण व पाठ्यपुस्तक"
            ),
            chapters = listOf(
                Class10SyllabusChapter("sch_10_eng_1", 1, BiText("Prose", "गद्य"), BiText("A Letter to God", "ए लेटर टू गॉड"), "5 Marks"),
                Class10SyllabusChapter("sch_10_eng_2", 2, BiText("Prose", "गद्य"), BiText("Nelson Mandela: Long Walk", "नेल्सन मंडेला"), "5 Marks"),
                Class10SyllabusChapter("sch_10_eng_3", 3, BiText("Grammar", "व्याकरण"), BiText("Tenses, Modals & Voice", "काल, मॉडल व वाच्य"), "10 Marks"),
                Class10SyllabusChapter("sch_10_eng_4", 4, BiText("Writing", "लेखन"), BiText("Formal & Informal Letter Writing", "पत्र लेखन"), "5 Marks")
            )
        ),
        Class10SyllabusSubject(
            key = "Sanskrit",
            name = BiText("Sanskrit", "संस्कृत"),
            totalMarks = 75,
            examPattern = BiText(
                "Sample Blueprint: Shemushi, Grammar, Sandhi & Shloka",
                "सैंपल ब्लूप्रिंट: शेमुषी, व्याकरण, संधि व श्लोक"
            ),
            chapters = listOf(
                Class10SyllabusChapter("sch_10_san_1", 1, BiText("Lesson 1", "पाठ 1"), BiText("Shuchiparyavaranam", "शुचिपर्यावरणम्"), "4 Marks"),
                Class10SyllabusChapter("sch_10_san_2", 2, BiText("Lesson 2", "पाठ 2"), BiText("Buddhirbalavati Sada", "बुद्धिर्बलवती सदा"), "4 Marks"),
                Class10SyllabusChapter("sch_10_san_3", 3, BiText("Grammar", "व्याकरण"), BiText("Sandhi & Samas", "संधि एवं समास"), "8 Marks"),
                Class10SyllabusChapter("sch_10_san_4", 4, BiText("Writing", "लेखन"), BiText("Subhashitani & Prarthana Patra", "सुभाषितानि व प्रार्थना पत्र"), "6 Marks")
            )
        )
    )

    val allChapterIds: List<String> = subjects.flatMap { s -> s.chapters.map { it.chapterId } }
}
