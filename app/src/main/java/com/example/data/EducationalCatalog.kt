package com.example.data

object EducationalCatalog {

    val chapters: List<ChapterNote> = listOf(
        // --- Class 9 ---
        ChapterNote(
            id = "sch_9_math_1",
            track = MainTrack.SCHOOL,
            classLevel = 9,
            govtCategory = null,
            subject = BiText("Mathematics", "गणित"),
            chapterNumber = 1,
            title = BiText("Number Systems", "संख्या पद्धति"),
            summary = BiText(
                "Understand natural, whole, integer, rational, and irrational numbers along with real number operations and laws of exponents.",
                "प्राकृतिक, पूर्ण, पूर्णांक, परिमेय और अपरिमेय संख्याओं के साथ वास्तविक संख्याओं पर संक्रियाएँ और घातांक नियम समझें।"
            ),
            keyPoints = listOf(
                BiText("Rational numbers can be expressed as p/q where q ≠ 0 and p, q are integers.", "परिमेय संख्याएँ p/q के रूप में लिखी जा सकती हैं जहाँ q ≠ 0 तथा p, q पूर्णांक हैं।"),
                BiText("Irrational numbers have non-terminating, non-repeating decimal expansions (e.g., √2, π).", "अपरिमेय संख्याओं का दशमलव प्रसार असांत और अनावर्ती होता है (जैसे √2, π)।"),
                BiText("Rationalising the denominator simplifies fractions containing square roots.", "हर का परिमेयकरण करने से वर्गमूल वाले भिन्न सरल हो जाते हैं।")
            ),
            formulas = listOf(
                BiText("a^m × a^n = a^(m+n)", "a^m × a^n = a^(m+n)"),
                BiText("(a + √b)(a - √b) = a² - b", "(a + √b)(a - √b) = a² - b")
            ),
            examTip = BiText("Practice proving decimal expansion conversion of repeating decimals into p/q form for 3-mark questions.", "3 अंक के प्रश्नों के लिए आवर्ती दशमलव को p/q रूप में बदलने का अभ्यास अवश्य करें।"),
            estimatedMinutes = 25
        ),
        ChapterNote(
            id = "sch_9_sci_1",
            track = MainTrack.SCHOOL,
            classLevel = 9,
            govtCategory = null,
            subject = BiText("Science", "विज्ञान"),
            chapterNumber = 8,
            title = BiText("Motion & Equations of Kinematics", "गति एवं गति के समीकरण"),
            summary = BiText(
                "Learn distance vs displacement, speed vs velocity, acceleration, graphical interpretation, and the three equations of uniformly accelerated motion.",
                "दूरी और विस्थापन, चाल और वेग, त्वरण, ग्राफीय निरूपण और एकसमान त्वरित गति के तीन समीकरणों का अध्ययन करें।"
            ),
            keyPoints = listOf(
                BiText("Distance is a scalar quantity; displacement is a vector pointing from start to end.", "दूरी अदिश राशि है जबकि विस्थापन प्रारंभिक से अंतिम बिंदु तक सदिश राशि है।"),
                BiText("Slope of a velocity-time graph gives acceleration; area under it gives displacement.", "वेग-समय ग्राफ की ढाल त्वरण और उसके नीचे का क्षेत्रफल विस्थापन देता है।")
            ),
            formulas = listOf(
                BiText("v = u + at", "v = u + at"),
                BiText("s = ut + ½at²", "s = ut + ½at²"),
                BiText("v² = u² + 2as", "v² = u² + 2as")
            ),
            examTip = BiText("Always convert km/h to m/s by multiplying with 5/18 before solving numericals.", "आंकिक प्रश्न हल करने से पहले km/h को 5/18 से गुणा करके m/s में बदलें।"),
            estimatedMinutes = 30
        ),

        // --- Class 10 ---
        ChapterNote(
            id = "sch_10_math_4",
            track = MainTrack.SCHOOL,
            classLevel = 10,
            govtCategory = null,
            subject = BiText("Mathematics", "गणित"),
            chapterNumber = 4,
            title = BiText("Quadratic Equations", "द्विघात समीकरण"),
            summary = BiText(
                "Solve quadratic equations using factorization, completing the square, and the quadratic formula, and classify roots using the discriminant.",
                "गुणनखंड, पूर्ण वर्ग विधि और द्विघात सूत्र द्वारा समीकरण हल करना और विविक्तकर (D) से मूलों की प्रकृति पहचानना।"
            ),
            keyPoints = listOf(
                BiText("Standard form: ax² + bx + c = 0 where a ≠ 0.", "मानक रूप: ax² + bx + c = 0 जहाँ a ≠ 0।"),
                BiText("If D > 0, two distinct real roots; if D = 0, two equal real roots; if D < 0, no real roots.", "यदि D > 0 दो भिन्न वास्तविक मूल; D = 0 दो समान वास्तविक मूल; D < 0 कोई वास्तविक मूल नहीं।")
            ),
            formulas = listOf(
                BiText("D = b² - 4ac", "D = b² - 4ac"),
                BiText("x = (-b ± √(b² - 4ac)) / 2a", "x = (-b ± √(b² - 4ac)) / 2a")
            ),
            examTip = BiText("Board exams frequently test nature of roots and train/age word problems from this chapter.", "बोर्ड परीक्षा में मूलों की प्रकृति और रेलगाड़ी/आयु वाले प्रश्न अक्सर पूछे जाते हैं।"),
            estimatedMinutes = 35
        ),
        ChapterNote(
            id = "sch_10_sci_12",
            track = MainTrack.SCHOOL,
            classLevel = 10,
            govtCategory = null,
            subject = BiText("Science", "विज्ञान"),
            chapterNumber = 12,
            title = BiText("Electricity & Ohm's Law", "विद्युत एवं ओम का नियम"),
            summary = BiText(
                "Master electric current, potential difference, Ohm's law, series vs parallel resistor combinations, Joule heating, and electric power.",
                "विद्युत धारा, विभवांतर, ओम का नियम, श्रेणी व समानांतर संयोजन, जूल का तापन नियम और विद्युत शक्ति को सरल ढंग से समझें।"
            ),
            keyPoints = listOf(
                BiText("Ohm's law states V is directly proportional to I at constant temperature.", "नियत ताप पर किसी चालक में प्रवाहित धारा (I) विभवांतर (V) के समानुपाती होती है।"),
                BiText("In parallel circuits, voltage stays equal across branches and total resistance drops.", "समानांतर क्रम में विभवांतर समान रहता है तथा तुल्य प्रतिरोध कम हो जाता है।")
            ),
            formulas = listOf(
                BiText("V = I × R", "V = I × R"),
                BiText("H = I²Rt  |  P = VI = I²R", "H = I²Rt  |  P = VI = I²R"),
                BiText("1/Rp = 1/R1 + 1/R2 + 1/R3", "1/Rp = 1/R1 + 1/R2 + 1/R3")
            ),
            examTip = BiText("Draw clean labelled circuit diagrams showing ammeter in series and voltmeter in parallel.", "परिपथ चित्र में अमीटर को श्रेणी क्रम में और वोल्टमीटर को समानांतर क्रम में स्पष्ट दिखाएँ।"),
            estimatedMinutes = 28
        ),

        // --- Class 11 ---
        ChapterNote(
            id = "sch_11_phy_5",
            track = MainTrack.SCHOOL,
            classLevel = 11,
            govtCategory = null,
            subject = BiText("Physics", "भौतिकी"),
            chapterNumber = 5,
            title = BiText("Laws of Motion", "गति के नियम"),
            summary = BiText(
                "Explore Newton's three laws, inertia, linear momentum conservation, impulse, friction, and banked road circular motion.",
                "न्यूटन के तीनों गति नियम, जड़त्व, संवेग संरक्षण, आवेग, घर्षण और बंकित सड़क पर वृत्तीय गति का अध्ययन करें।"
            ),
            keyPoints = listOf(
                BiText("Net external force equals the rate of change of linear momentum (F = dp/dt).", "बाह्य बल संवेग परिवर्तन की दर के बराबर होता है (F = dp/dt)।"),
                BiText("Static friction adjusts up to a maximum limiting value μs·N to prevent sliding.", "स्थैतिक घर्षण फिसलने से रोकने के लिए μs·N तक स्वयं को समायोजित करता है।")
            ),
            formulas = listOf(
                BiText("F = m × a  |  p = m × v", "F = m × a  |  p = m × v"),
                BiText("fs(max) = μs × N", "fs(max) = μs × N")
            ),
            examTip = BiText("Always draw a Free Body Diagram (FBD) resolving weight into mg·sinθ and mg·cosθ on inclines.", "नत तल के प्रश्नों में हमेशा मुक्त पिंड आरेख (FBD) बनाकर बल के घटक लिखें।"),
            estimatedMinutes = 40
        ),
        ChapterNote(
            id = "sch_11_chem_4",
            track = MainTrack.SCHOOL,
            classLevel = 11,
            govtCategory = null,
            subject = BiText("Chemistry", "रसायन विज्ञान"),
            chapterNumber = 4,
            title = BiText("Chemical Bonding & VSEPR", "रासायनिक आबंधन एवं VSEPR"),
            summary = BiText(
                "Understand ionic and covalent bonds, Lewis structures, VSEPR molecular shapes, hybridization, and hydrogen bonding.",
                "आयनिक व सहसंयोजक बंध, लुईस संरचनाएँ, VSEPR ज्यामिति, संकरण (sp, sp², sp³) और हाइड्रोजन आबंधन।"
            ),
            keyPoints = listOf(
                BiText("Lone pair–lone pair repulsion > lone pair–bond pair > bond pair–bond pair.", "एकाकी युग्म-एकाकी युग्म प्रतिकर्षण सबसे अधिक होता है।"),
                BiText("H2O has bent shape (104.5°) due to 2 lone pairs on oxygen with sp³ hybridization.", "ऑक्सीजन पर दो एकाकी युग्मों के कारण जल (H2O) का आकार मुड़ा हुआ (104.5°) होता है।")
            ),
            formulas = listOf(
                BiText("Bond Order = ½ (Nb - Na)", "बंध कोटि = ½ (Nb - Na)")
            ),
            examTip = BiText("Memorize shapes and bond angles of CH4, NH3, H2O, BF3, PCl5, and SF6.", "CH4, NH3, H2O, BF3, PCl5 और SF6 की ज्यामिति तथा बंध कोण जरूर याद रखें।"),
            estimatedMinutes = 32
        ),

        // --- Class 12 ---
        ChapterNote(
            id = "sch_12_math_7",
            track = MainTrack.SCHOOL,
            classLevel = 12,
            govtCategory = null,
            subject = BiText("Mathematics", "गणित"),
            chapterNumber = 7,
            title = BiText("Integrals & Applications", "समाकलन एवं अनुप्रयोग"),
            summary = BiText(
                "Revise standard indefinite integrals, substitution, integration by parts (ILATE), partial fractions, and definite integral properties.",
                "मानक अनिश्चित समाकलन, प्रतिस्थापन, खंडशः समाकलन (ILATE), आंशिक भिन्न और निश्चित समाकलन के गुणधर्म।"
            ),
            keyPoints = listOf(
                BiText("Use ILATE rule (Inverse, Log, Algebraic, Trig, Exponential) to choose the first function.", "प्रथम फलन चुनने के लिए ILATE नियम का पालन करें।"),
                BiText("King's property: ∫[a,b] f(x)dx = ∫[a,b] f(a+b-x)dx simplifies tricky definite integrals.", "किंग गुणधर्म से जटिल निश्चित समाकलन तुरंत सरल हो जाते हैं।")
            ),
            formulas = listOf(
                BiText("∫ u·v dx = u∫v dx - ∫(u'∫v dx) dx", "∫ u·v dx = u∫v dx - ∫(u'∫v dx) dx"),
                BiText("∫[0,a] f(x)dx = ∫[0,a] f(a-x)dx", "∫[0,a] f(x)dx = ∫[0,a] f(a-x)dx")
            ),
            examTip = BiText("Never forget the constant of integration (+C) in indefinite integral solutions.", "अनिश्चित समाकलन के प्रत्येक उत्तर में समाकलन अचर (+C) अवश्य लिखें।"),
            estimatedMinutes = 45
        ),
        ChapterNote(
            id = "sch_12_phy_1",
            track = MainTrack.SCHOOL,
            classLevel = 12,
            govtCategory = null,
            subject = BiText("Physics", "भौतिकी"),
            chapterNumber = 1,
            title = BiText("Electric Charges & Gauss's Law", "विद्युत आवेश एवं गॉस प्रमेय"),
            summary = BiText(
                "Learn Coulomb's law, electric field lines, electric dipole torque, electric flux, and Gauss's theorem derivations.",
                "कूलॉम का नियम, विद्युत क्षेत्र रेखाएँ, विद्युत द्विध्रुव आघूर्ण, विद्युत फ्लक्स और गॉस प्रमेय के अनुप्रयोग।"
            ),
            keyPoints = listOf(
                BiText("Total electric flux through any closed surface equals q(enclosed) / ε0.", "किसी बंद पृष्ठ से गुजरने वाला कुल विद्युत फ्लक्स q/ε0 के बराबर होता है।"),
                BiText("Electric field inside a hollow charged conductor is zero.", "खोखले आवेशित चालक के भीतर विद्युत क्षेत्र शून्य होता है।")
            ),
            formulas = listOf(
                BiText("F = k·(q1·q2)/r²  (k = 9×10⁹)", "F = k·(q1·q2)/r²  (k = 9×10⁹)"),
                BiText("Φ = ∮ E·dA = q / ε0", "Φ = ∮ E·dA = q / ε0")
            ),
            examTip = BiText("Derive Gauss's law for an infinite line charge and a thin spherical shell for 5-mark questions.", "5 अंक के प्रश्न के लिए अनंत लंबाई के तार और गोलीय कोष का व्यंजक तैयार रखें।"),
            estimatedMinutes = 38
        ),

        // --- MP Board Special Revision ---
        ChapterNote(
            id = "mp_10_sci_ref",
            track = MainTrack.MP_BOARD,
            classLevel = 10,
            govtCategory = null,
            subject = BiText("MP Board Class 10 Science", "एमपी बोर्ड कक्षा 10 विज्ञान"),
            chapterNumber = 10,
            title = BiText("Light: Reflection & Refraction", "प्रकाश: परावर्तन एवं अपवर्तन"),
            summary = BiText(
                "High-weightage MP Board unit covering mirror formula, lens power, ray diagrams, and Snell's law numericals.",
                "एमपी बोर्ड की उच्च अंक वाली इकाई: दर्पण सूत्र, लेंस क्षमता, किरण आरेख और स्नेल का नियम।"
            ),
            keyPoints = listOf(
                BiText("Concave mirror forms real & inverted images except when object is between P and F.", "अवतल दर्पण वास्तविक और उल्टे प्रतिबिंब बनाता है सिवाय जब वस्तु P और F के बीच हो।"),
                BiText("SI unit of lens power is Dioptre (D), with P = 1/f(m).", "लेंस की क्षमता का SI मात्रक डाइऑप्टर (D) है, P = 1/f(मीटर)।")
            ),
            formulas = listOf(
                BiText("1/f = 1/v + 1/u  (Mirror)", "1/f = 1/v + 1/u  (दर्पण)"),
                BiText("1/f = 1/v - 1/u  (Lens)", "1/f = 1/v - 1/u  (लेंस)")
            ),
            examTip = BiText("MP Board regularly awards 4 marks for ray diagrams of concave mirror and convex lens.", "अवतल दर्पण और उत्तल लेंस के किरण आरेख एमपी बोर्ड में नियमित रूप से 4 अंक में आते हैं।"),
            estimatedMinutes = 25
        ),
        ChapterNote(
            id = "mp_12_eng_notice",
            track = MainTrack.MP_BOARD,
            classLevel = 12,
            govtCategory = null,
            subject = BiText("MP Board Class 12 English", "एमपी बोर्ड कक्षा 12 अंग्रेज़ी"),
            chapterNumber = 3,
            title = BiText("Notice, Poster & Formal Letter", "नोटिस, पोस्टर एवं औपचारिक पत्र"),
            summary = BiText(
                "Score full marks in MP Board Section B writing tasks using clean formats, concise phrasing, and proper boxing.",
                "सटीक प्रारूप, संक्षिप्त भाषा और सही बॉक्सिंग के साथ एमपी बोर्ड सेक्शन-B लेखन में पूरे अंक प्राप्त करें।"
            ),
            keyPoints = listOf(
                BiText("Always enclose Notice and Poster inside a neat rectangular border.", "नोटिस और पोस्टर को हमेशा साफ आयताकार बॉक्स में लिखें।"),
                BiText("Include Date, Heading, Event Details, Venue, and Issuing Authority.", "तारीख, शीर्षक, कार्यक्रम विवरण, स्थान और जारीकर्ता का नाम जरूर लिखें।")
            ),
            formulas = listOf(
                BiText("Format: Box → Org Name → NOTICE → Date → Body → Sign", "प्रारूप: बॉक्स → संस्था → NOTICE → तिथि → विवरण → हस्ताक्षर")
            ),
            examTip = BiText("Keep notices around 50 words—short, crisp points fetch full 4/4 marks.", "नोटिस लगभग 50 शब्दों में रखें; स्पष्ट बिंदुओं से पूरे 4/4 अंक मिलते हैं।"),
            estimatedMinutes = 20
        ),

        // --- Govt Exam Topic Notes ---
        ChapterNote(
            id = "govt_ssc_quant",
            track = MainTrack.GOVT,
            classLevel = null,
            govtCategory = GovtExamCategory.SSC,
            subject = BiText("SSC Quantitative Aptitude", "एसएससी गणित"),
            chapterNumber = 1,
            title = BiText("Percentage, Profit & Loss Shortcuts", "प्रतिशत, लाभ एवं हानि शॉर्टकट"),
            summary = BiText(
                "Fast fraction-to-percentage conversions and successive change tricks for SSC CGL, CHSL, and MTS exams.",
                "एसएससी सीजीएल, सीएचएसएल और एमटीएस के लिए तेज भिन्न-प्रतिशत रूपांतरण और क्रमिक परिवर्तन ट्रिक्स।"
            ),
            keyPoints = listOf(
                BiText("Remember key fractions: 1/8 = 12.5%, 1/6 = 16.67%, 1/7 = 14.28%.", "महत्वपूर्ण भिन्न याद रखें: 1/8 = 12.5%, 1/6 = 16.67%, 1/7 = 14.28%।"),
                BiText("Successive change of +x% and +y% equals x + y + (xy/100)%.", "क्रमिक परिवर्तन (+x% और +y%) का सूत्र: x + y + (xy/100)%।")
            ),
            formulas = listOf(
                BiText("Profit % = (SP - CP) / CP × 100", "लाभ % = (विक्रय मूल्य - क्रय मूल्य) / क्रय मूल्य × 100"),
                BiText("Net Discount = d1 + d2 - (d1·d2)/100", "समतुल्य छूट = d1 + d2 - (d1·d2)/100")
            ),
            examTip = BiText("Solve ratio-based profit questions by assuming CP = 100 to save 30+ seconds per question.", "समय बचाने के लिए क्रय मूल्य (CP) = 100 मानकर अनुपात विधि से हल करें।"),
            estimatedMinutes = 22
        ),
        ChapterNote(
            id = "govt_rail_gs",
            track = MainTrack.GOVT,
            classLevel = null,
            govtCategory = GovtExamCategory.RAILWAY,
            subject = BiText("Railway General Science", "रेलवे सामान्य विज्ञान"),
            chapterNumber = 1,
            title = BiText("Units, SI Symbols & Vitamins", "मात्रक, SI प्रतीक एवं विटामिन"),
            summary = BiText(
                "High-frequency RRB NTPC and Group D revision notes on physical quantities, SI units, and deficiency diseases.",
                "आरआरबी एनटीपीसी और ग्रुप-D के लिए भौतिक राशियों के SI मात्रक तथा विटामिन की कमी से होने वाले रोग।"
            ),
            keyPoints = listOf(
                BiText("Power → Watt, Pressure → Pascal, Frequency → Hertz, Force → Newton.", "शक्ति → वाट, दाब → पास्कल, आवृत्ति → हर्ट्ज़, बल → न्यूटन।"),
                BiText("Vitamin A (Night Blindness), B1 (Beriberi), C (Scurvy), D (Rickets).", "विटामिन A (रतौंधी), B1 (बेरी-बेरी), C (स्कर्वी), D (रिकेट्स)।")
            ),
            formulas = listOf(
                BiText("1 kWh = 3.6 × 10⁶ Joules", "1 kWh = 3.6 × 10⁶ जूल")
            ),
            examTip = BiText("Water-soluble vitamins are B & C; fat-soluble vitamins are A, D, E, K.", "जल में घुलनशील विटामिन B व C हैं और वसा में घुलनशील A, D, E, K हैं।"),
            estimatedMinutes = 18
        ),
        ChapterNote(
            id = "govt_police_gk",
            track = MainTrack.GOVT,
            classLevel = null,
            govtCategory = GovtExamCategory.POLICE,
            subject = BiText("MP Police GK & Constitution", "मप्र पुलिस जीके एवं संविधान"),
            chapterNumber = 1,
            title = BiText("Fundamental Rights & MP Geography", "मौलिक अधिकार एवं मप्र का भूगोल"),
            summary = BiText(
                "Concise notes on Articles 12–35 of the Indian Constitution plus key MP rivers, national parks, and districts.",
                "भारतीय संविधान के अनुच्छेद 12–35 तथा मध्य प्रदेश की प्रमुख नदियाँ, राष्ट्रीय उद्यान और जिले।"
            ),
            keyPoints = listOf(
                BiText("Article 21 protects Right to Life & Personal Liberty; Article 32 enables writs.", "अनुच्छेद 21 जीवन और व्यक्तिगत स्वतंत्रता का अधिकार; अनुच्छेद 32 संवैधानिक उपचार।"),
                BiText("Narmada originates at Amarkantak and flows westward through Madhya Pradesh.", "नर्मदा नदी अमरकंटक से निकलकर पश्चिम की ओर बहती है।")
            ),
            formulas = listOf(
                BiText("Key Parks: Kanha, Bandhavgarh, Pench, Panna, Satpura", "प्रमुख उद्यान: कान्हा, बांधवगढ़, पेंच, पन्ना, सतपुड़ा")
            ),
            examTip = BiText("MP Police Constable tests 30–35 questions from Reasoning & MP Static GK.", "मप्र पुलिस कांस्टेबल में रीजनिंग और मप्र जीके से सर्वाधिक प्रश्न पूछे जाते हैं।"),
            estimatedMinutes = 20
        ),
        ChapterNote(
            id = "govt_patwari_hindi",
            track = MainTrack.GOVT,
            classLevel = null,
            govtCategory = GovtExamCategory.PATWARI,
            subject = BiText("MP Patwari Hindi & Rural Econ", "मप्र पटवारी हिंदी एवं कंप्यूटर"),
            chapterNumber = 1,
            title = BiText("Sandhi, Samas & Computer Basics", "संधि, समास एवं कंप्यूटर मूल बातें"),
            summary = BiText(
                "Quick scoring topics for MP Patwari covering Hindi grammar rules and essential CPU/memory concepts.",
                "मप्र पटवारी परीक्षा के लिए हिंदी व्याकरण (संधि, समास) और कंप्यूटर मेमोरी/शॉर्टकट की।"
            ),
            keyPoints = listOf(
                BiText("Swar Sandhi has 5 types: Dirgha, Guna, Vriddhi, Yan, and Ayadi.", "स्वर संधि के 5 भेद हैं: दीर्घ, गुण, वृद्धि, यण और अयादि।"),
                BiText("1 Byte = 8 Bits; RAM is volatile memory while ROM is non-volatile.", "1 बाइट = 8 बिट; RAM अस्थायी और ROM स्थायी मेमोरी है।")
            ),
            formulas = listOf(
                BiText("Ctrl+C (Copy) | Ctrl+V (Paste) | Ctrl+Z (Undo)", "Ctrl+C (कॉपी) | Ctrl+V (पेस्ट) | Ctrl+Z (अनडू)")
            ),
            examTip = BiText("Practice MS Excel formulas like SUM, AVERAGE, and IF for Patwari Computer section.", "पटवारी कंप्यूटर अनुभाग के लिए MS Excel के SUM, AVERAGE, IF सूत्र तैयार रखें।"),
            estimatedMinutes = 22
        ),
        ChapterNote(
            id = "govt_bank_reason",
            track = MainTrack.GOVT,
            classLevel = null,
            govtCategory = GovtExamCategory.BANKING,
            subject = BiText("Banking Reasoning & Speed Math", "बैंकिंग रीजनिंग एवं गति गणित"),
            chapterNumber = 1,
            title = BiText("Syllogism & Approximation Strategy", "न्याय निगमन एवं सन्निकटन रणनीति"),
            summary = BiText(
                "Master Venn diagram rules for IBPS/SBI PO & Clerk plus fast approximation methods for 35-question speed drills.",
                "आईबीपीएस/एसबीआई पीओ एवं क्लर्क के लिए वेन आरेख नियम और तेज सन्निकटन गणना तकनीक।"
            ),
            keyPoints = listOf(
                BiText("Always draw the minimum overlapping Venn diagram before checking conclusions.", "निष्कर्ष जाँचने से पहले न्यूनतम अतिव्यापी वेन आरेख बनाएँ।"),
                BiText("'Either-Or' applies when subject/predicate match, one is positive, one negative, and both are individually doubtful.", "जब दोनों निष्कर्ष अकेले असत्य/संदिग्ध हों और एक सकारात्मक व एक नकारात्मक हो, तो 'या तो' लगता है।")
            ),
            formulas = listOf(
                BiText("Target Speed: 20 min / 35 Qs → ~34 sec per question", "लक्ष्य गति: 20 मिनट / 35 प्रश्न → ~34 सेकंड प्रति प्रश्न")
            ),
            examTip = BiText("Attempt Simplification, Number Series, and Quadratic Equations first to maximize score.", "अधिक अंक के लिए पहले सरलीकरण, संख्या श्रेणी और द्विघात समीकरण हल करें।"),
            estimatedMinutes = 24
        )
    ) + Class10Catalog.chapters

    val mpBoardBlueprints: List<MpBoardBlueprintItem> = listOf(
        MpBoardBlueprintItem("mp_b_10_1", 10, BiText("Mathematics", "गणित"), BiText("Real Numbers & Polynomials", "वास्तविक संख्याएँ व बहुपद"), 11, BiText("4 MCQ + 2 Short + 1 Long", "4 वस्तुनिष्ठ + 2 लघु + 1 दीर्घ")),
        MpBoardBlueprintItem("mp_b_10_2", 10, BiText("Mathematics", "गणित"), BiText("Trigonometry & Heights", "त्रिकोणमिति एवं अनुप्रयोग"), 12, BiText("5 MCQ + 1 Short + 1 Long", "5 वस्तुनिष्ठ + 1 लघु + 1 दीर्घ")),
        MpBoardBlueprintItem("mp_b_10_3", 10, BiText("Science", "विज्ञान"), BiText("Chemical Reactions & Acids", "रासायनिक अभिक्रियाएँ व अम्ल"), 13, BiText("5 MCQ + 2 Short + 1 Analytical", "5 वस्तुनिष्ठ + 2 लघु + 1 विश्लेषणात्मक")),
        MpBoardBlueprintItem("mp_b_10_4", 10, BiText("Science", "विज्ञान"), BiText("Electricity & Light", "विद्युत एवं प्रकाश"), 18, BiText("6 MCQ + 2 Short + 2 Long", "6 वस्तुनिष्ठ + 2 लघु + 2 दीर्घ")),
        MpBoardBlueprintItem("mp_b_12_1", 12, BiText("Physics", "भौतिकी"), BiText("Electrostatics & Current", "स्थिरवैद्युतिकी एवं धारा"), 16, BiText("6 MCQ + 2 Short + 1 Derivation", "6 वस्तुनिष्ठ + 2 लघु + 1 व्यंजक")),
        MpBoardBlueprintItem("mp_b_12_2", 12, BiText("Physics", "भौतिकी"), BiText("Optics & Modern Physics", "प्रकाशिकी एवं आधुनिक भौतिकी"), 18, BiText("6 MCQ + 3 Short + 1 Long", "6 वस्तुनिष्ठ + 3 लघु + 1 दीर्घ")),
        MpBoardBlueprintItem("mp_b_12_3", 12, BiText("Mathematics", "गणित"), BiText("Calculus (Diff + Integral)", "कलन (अवकलन + समाकलन)"), 35, BiText("8 MCQ + 4 Short + 3 Long", "8 वस्तुनिष्ठ + 4 लघु + 3 दीर्घ"))
    ) + Class10Catalog.blueprints

    val govtExamOverviews: List<GovtExamOverview> = listOf(
        GovtExamOverview(
            category = GovtExamCategory.SSC,
            title = BiText("SSC (CGL / CHSL / MTS)", "एसएससी (CGL / CHSL / MTS)"),
            subtitle = BiText("Central Staff Selection Commission", "कर्मचारी चयन आयोग परीक्षाएँ"),
            stages = BiText("Tier 1 (CBT) → Tier 2 → Typing/Skill", "टियर 1 (CBT) → टियर 2 → कौशल परीक्षा"),
            syllabusTopics = listOf(
                BiText("Quantitative Aptitude", "संख्यात्मक अभियोग्यता"),
                BiText("General Intelligence & Reasoning", "तर्कशक्ति"),
                BiText("English Comprehension", "अंग्रेज़ी समझ"),
                BiText("General Awareness", "सामान्य जागरूकता")
            )
        ),
        GovtExamOverview(
            category = GovtExamCategory.RAILWAY,
            title = BiText("Railway (RRB NTPC / Group D)", "रेलवे (NTPC / ग्रुप D)"),
            subtitle = BiText("Indian Railways Recruitment", "भारतीय रेलवे भर्ती बोर्ड"),
            stages = BiText("CBT-1 → CBT-2 → Medical/DV", "CBT-1 → CBT-2 → दस्तावेज़ सत्यापन"),
            syllabusTopics = listOf(
                BiText("General Science (Phy/Chem/Bio)", "सामान्य विज्ञान"),
                BiText("Mathematics & Data", "गणित"),
                BiText("Reasoning & Puzzles", "तर्कशक्ति"),
                BiText("Current Affairs", "समसामयिकी")
            )
        ),
        GovtExamOverview(
            category = GovtExamCategory.POLICE,
            title = BiText("Police (MP Constable / SI)", "पुलिस (मप्र कांस्टेबल / SI)"),
            subtitle = BiText("State Police Recruitment", "राज्य पुलिस भर्ती परीक्षा"),
            stages = BiText("Written Exam → Physical Test → Merit", "लिखित परीक्षा → शारीरिक परीक्षा → मेरिट"),
            syllabusTopics = listOf(
                BiText("MP Static GK & History", "मध्य प्रदेश सामान्य ज्ञान"),
                BiText("Reasoning & Mental Ability", "तर्कशक्ति एवं मानसिक क्षमता"),
                BiText("Basic Arithmetic & Science", "अंकगणित व विज्ञान"),
                BiText("Polity & Constitution", "संविधान व राजव्यवस्था")
            )
        ),
        GovtExamOverview(
            category = GovtExamCategory.PATWARI,
            title = BiText("Patwari (MP Group-2 Sub-4)", "पटवारी (मप्र ग्रुप-2 सब-ग्रुप-4)"),
            subtitle = BiText("Revenue Department Examination", "राजस्व विभाग भर्ती परीक्षा"),
            stages = BiText("Single CBT (200 Marks) → Counselling", "एकल CBT (200 अंक) → काउंसलिंग"),
            syllabusTopics = listOf(
                BiText("General Hindi", "सामान्य हिंदी"),
                BiText("Computer Proficiency", "कंप्यूटर ज्ञान"),
                BiText("General Management", "सामान्य प्रबंधन"),
                BiText("GK, Math, Reasoning & English", "जीके, गणित, रीजनिंग व अंग्रेज़ी")
            )
        ),
        GovtExamOverview(
            category = GovtExamCategory.BANKING,
            title = BiText("Banking (IBPS / SBI PO & Clerk)", "बैंकिंग (IBPS / SBI PO एवं क्लर्क)"),
            subtitle = BiText("Public Sector Bank Exams", "बैंकिंग कार्मिक चयन संस्थान"),
            stages = BiText("Prelims → Mains → Interview (PO)", "प्रारंभिक → मुख्य → साक्षात्कार (PO)"),
            syllabusTopics = listOf(
                BiText("Puzzles & Syllogism", "पहेली व न्याय निगमन"),
                BiText("Data Interpretation", "डेटा व्याख्या"),
                BiText("Banking & Economy Awareness", "बैंकिंग एवं अर्थव्यवस्था"),
                BiText("English Grammar & RC", "अंग्रेज़ी व्याकरण")
            )
        )
    )

    val previousYearPapers: List<PreviousYearPaper> = listOf(
        PreviousYearPaper(
            id = "pyq_mp10_math_2025",
            track = MainTrack.MP_BOARD,
            categoryLabel = BiText("MP Board 10th", "एमपी बोर्ड 10वीं"),
            classLevel = 10,
            govtCategory = null,
            year = 2025,
            durationMinutes = 180,
            totalMarks = 75,
            title = BiText("MP Board Class 10 Mathematics (Sample PYQ)", "एमपी बोर्ड कक्षा 10 गणित (मॉडल पेपर)"),
            questions = listOf(
                PaperQuestion(1, 2, BiText("Find the HCF of 96 and 404 by prime factorization.", "अभाज्य गुणनखंड विधि से 96 और 404 का HCF ज्ञात कीजिए।"), BiText("96 = 2⁵ × 3, 404 = 2² × 101 → HCF = 2² = 4.", "96 = 2⁵ × 3, 404 = 2² × 101 → HCF = 2² = 4।")),
                PaperQuestion(2, 3, BiText("Find the discriminant of 2x² - 4x + 3 = 0 and state the nature of roots.", "समीकरण 2x² - 4x + 3 = 0 का विविक्तकर ज्ञात करें और मूलों की प्रकृति बताइए।"), BiText("D = (-4)² - 4(2)(3) = 16 - 24 = -8 < 0 → No real roots.", "D = (-4)² - 4(2)(3) = 16 - 24 = -8 < 0 → कोई वास्तविक मूल नहीं।")),
                PaperQuestion(3, 4, BiText("State and prove Pythagoras converse / basic proportionality idea briefly.", "आधारभूत समानुपातिकता प्रमेय (थेल्स प्रमेय) का कथन लिखिए और उपयोग बताइए।"), BiText("A line drawn parallel to one side of a triangle divides the other two sides in the same ratio (AD/DB = AE/EC).", "किसी त्रिभुज की एक भुजा के समांतर खींची गई रेखा अन्य दो भुजाओं को समान अनुपात में विभाजित करती है (AD/DB = AE/EC)।"))
            )
        ),
        PreviousYearPaper(
            id = "pyq_mp12_phy_2024",
            track = MainTrack.MP_BOARD,
            categoryLabel = BiText("MP Board 12th", "एमपी बोर्ड 12वीं"),
            classLevel = 12,
            govtCategory = null,
            year = 2024,
            durationMinutes = 180,
            totalMarks = 70,
            title = BiText("MP Board Class 12 Physics (Sample PYQ)", "एमपी बोर्ड कक्षा 12 भौतिकी (मॉडल पेपर)"),
            questions = listOf(
                PaperQuestion(1, 2, BiText("Define electric dipole moment and write its SI unit.", "विद्युत द्विध्रुव आघूर्ण को परिभाषित कीजिए और SI मात्रक लिखिए।"), BiText("p = q × 2a; product of one charge and distance between charges. SI unit: Coulomb-metre (C·m).", "p = q × 2a; एक आवेश व दूरी का गुणनफल। SI मात्रक: कूलॉम-मीटर (C·m)।")),
                PaperQuestion(2, 4, BiText("Write Kirchhoff's current law and voltage law.", "किरचॉफ का धारा नियम और वोल्टता नियम लिखिए।"), BiText("KCL: Algebraic sum of currents at a junction is zero (charge conservation). KVL: Sum of EMFs equals sum of IR drops in a closed loop (energy conservation).", "KCL: संधि पर धाराओं का बीजगणितीय योग शून्य (आवेश संरक्षण)। KVL: बंद लूप में विभव परिवर्तनों का योग शून्य (ऊर्जा संरक्षण)।"))
            )
        ),
        PreviousYearPaper(
            id = "pyq_ssc_cgl_2024",
            track = MainTrack.GOVT,
            categoryLabel = BiText("SSC CGL", "एसएससी सीजीएल"),
            classLevel = null,
            govtCategory = GovtExamCategory.SSC,
            year = 2024,
            durationMinutes = 60,
            totalMarks = 200,
            title = BiText("SSC CGL Tier-1 Practice Set", "एसएससी सीजीएल टियर-1 प्रश्नपत्र"),
            questions = listOf(
                PaperQuestion(1, 2, BiText("If x + 1/x = 5, find x² + 1/x².", "यदि x + 1/x = 5 हो, तो x² + 1/x² का मान क्या होगा?"), BiText("x² + 1/x² = 5² - 2 = 25 - 2 = 23.", "x² + 1/x² = 5² - 2 = 25 - 2 = 23।")),
                PaperQuestion(2, 2, BiText("Which Article of the Indian Constitution abolishes Untouchability?", "भारतीय संविधान का कौन सा अनुच्छेद अस्पृश्यता को समाप्त करता है?"), BiText("Article 17 abolishes Untouchability.", "अनुच्छेद 17 अस्पृश्यता का उन्मूलन करता है।"))
            )
        ),
        PreviousYearPaper(
            id = "pyq_rrb_2024",
            track = MainTrack.GOVT,
            categoryLabel = BiText("Railway RRB", "रेलवे आरआरबी"),
            classLevel = null,
            govtCategory = GovtExamCategory.RAILWAY,
            year = 2024,
            durationMinutes = 90,
            totalMarks = 100,
            title = BiText("RRB NTPC General Science & Math PYQ", "आरआरबी एनटीपीसी सामान्य विज्ञान एवं गणित"),
            questions = listOf(
                PaperQuestion(1, 1, BiText("A train 150 m long passes a pole in 15 s. What is its speed in km/h?", "150 मी लंबी ट्रेन एक खंभे को 15 सेकंड में पार करती है। गति km/h में क्या है?"), BiText("Speed = 150/15 = 10 m/s = 10 × 18/5 = 36 km/h.", "गति = 150/15 = 10 m/s = 10 × 18/5 = 36 km/h।")),
                PaperQuestion(2, 1, BiText("What is the chemical name of Baking Soda?", "बेकिंग सोडा का रासायनिक नाम क्या है?"), BiText("Sodium Bicarbonate (NaHCO3).", "सोडियम बाइकार्बोनेट (NaHCO3)।"))
            )
        ),
        PreviousYearPaper(
            id = "pyq_police_2023",
            track = MainTrack.GOVT,
            categoryLabel = BiText("MP Police", "मप्र पुलिस"),
            classLevel = null,
            govtCategory = GovtExamCategory.POLICE,
            year = 2023,
            durationMinutes = 120,
            totalMarks = 100,
            title = BiText("MP Police Constable Practice Paper", "मप्र पुलिस कांस्टेबल मॉडल पेपर"),
            questions = listOf(
                PaperQuestion(1, 1, BiText("Where is the headquarters of Madhya Pradesh High Court located?", "मध्य प्रदेश उच्च न्यायालय का मुख्यालय कहाँ स्थित है?"), BiText("Jabalpur (benches at Indore and Gwalior).", "जबलपुर (खंडपीठ इंदौर एवं ग्वालियर में)।")),
                PaperQuestion(2, 1, BiText("Complete the series: 3, 7, 15, 31, ?", "श्रृंखला पूरी करें: 3, 7, 15, 31, ?"), BiText("Each term = prev × 2 + 1 → 31 × 2 + 1 = 63.", "प्रत्येक पद = पिछला × 2 + 1 → 31 × 2 + 1 = 63।"))
            )
        ),
        PreviousYearPaper(
            id = "pyq_patwari_2023",
            track = MainTrack.GOVT,
            categoryLabel = BiText("MP Patwari", "मप्र पटवारी"),
            classLevel = null,
            govtCategory = GovtExamCategory.PATWARI,
            year = 2023,
            durationMinutes = 180,
            totalMarks = 200,
            title = BiText("MP Patwari Bilingual Solved Paper", "मप्र पटवारी द्विभाषी हल प्रश्नपत्र"),
            questions = listOf(
                PaperQuestion(1, 1, BiText("What is the sandhi of 'विद्यालय'?", "'विद्यालय' शब्द का संधि-विच्छेद क्या है?"), BiText("विद्या + आलय (दीर्घ स्वर संधि).", "विद्या + आलय (दीर्घ स्वर संधि)।")),
                PaperQuestion(2, 1, BiText("Which shortcut key opens the Print dialog in MS Word?", "MS Word में प्रिंट डायलॉग खोलने की शॉर्टकट कुंजी क्या है?"), BiText("Ctrl + P.", "Ctrl + P।"))
            )
        ),
        PreviousYearPaper(
            id = "pyq_banking_2024",
            track = MainTrack.GOVT,
            categoryLabel = BiText("Banking", "बैंकिंग"),
            classLevel = null,
            govtCategory = GovtExamCategory.BANKING,
            year = 2024,
            durationMinutes = 60,
            totalMarks = 100,
            title = BiText("IBPS / SBI Clerk Prelims Practice Set", "IBPS / SBI क्लर्क प्रारंभिक पेपर"),
            questions = listOf(
                PaperQuestion(1, 1, BiText("What does SLR stand for in Indian Banking?", "भारतीय बैंकिंग में SLR का पूर्ण रूप क्या है?"), BiText("Statutory Liquidity Ratio (वैधानिक तरलता अनुपात).", "वैधानिक तरलता अनुपात (Statutory Liquidity Ratio)।")),
                PaperQuestion(2, 1, BiText("Find simple interest on ₹4,000 at 7.5% p.a. for 2 years.", "₹4,000 पर 7.5% वार्षिक दर से 2 वर्ष का साधारण ब्याज ज्ञात करें।"), BiText("SI = (4000 × 7.5 × 2) / 100 = ₹600.", "SI = (4000 × 7.5 × 2) / 100 = ₹600।"))
            )
        )
    ) + Class10Catalog.papers

    val quizQuestions: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "q_sch_1", track = MainTrack.SCHOOL, filter = QuizFilter.SCHOOL,
            subject = BiText("Science", "विज्ञान"),
            prompt = BiText("What is the SI unit of electrical resistance?", "विद्युत प्रतिरोध का SI मात्रक क्या है?"),
            options = listOf(BiText("Watt", "वाट"), BiText("Ohm (Ω)", "ओम (Ω)"), BiText("Ampere", "एम्पीयर"), BiText("Volt", "वोल्ट")),
            correctIndex = 1,
            explanation = BiText("By Ohm's Law R = V/I, resistance is measured in Ohms (Ω).", "ओम के नियम R = V/I के अनुसार प्रतिरोध का मात्रक ओम (Ω) है।")
        ),
        QuizQuestion(
            id = "q_sch_2", track = MainTrack.SCHOOL, filter = QuizFilter.SCHOOL,
            subject = BiText("Mathematics", "गणित"),
            prompt = BiText("If discriminant D = 0 for a quadratic equation, its roots are:", "यदि द्विघात समीकरण का विविक्तकर D = 0 है, तो उसके मूल होंगे:"),
            options = listOf(BiText("No real roots", "कोई वास्तविक मूल नहीं"), BiText("Real & equal", "वास्तविक व समान"), BiText("Imaginary", "काल्पनिक"), BiText("Always negative", "सदैव ऋणात्मक")),
            correctIndex = 1,
            explanation = BiText("When b² - 4ac = 0, both roots equal -b/(2a).", "जब b² - 4ac = 0 होता है, तो दोनों मूल समान होते हैं।")
        ),
        QuizQuestion(
            id = "q_mp_1", track = MainTrack.MP_BOARD, filter = QuizFilter.MP_BOARD,
            subject = BiText("MP Board Physics", "एमपी बोर्ड भौतिकी"),
            prompt = BiText("What is the SI unit of lens power?", "लेंस की क्षमता का SI मात्रक क्या है?"),
            options = listOf(BiText("Meter", "मीटर"), BiText("Dioptre", "डाइऑप्टर"), BiText("Tesla", "टेस्ला"), BiText("Joule", "जूल")),
            correctIndex = 1,
            explanation = BiText("Power P = 1/f(in meters), measured in Dioptre (D).", "क्षमता P = 1/f (मीटर में) को डाइऑप्टर (D) में मापा जाता है।")
        ),
        QuizQuestion(
            id = "q_mp_2", track = MainTrack.MP_BOARD, filter = QuizFilter.MP_BOARD,
            subject = BiText("MP Board Science", "एमपी बोर्ड विज्ञान"),
            prompt = BiText("Which formula represents Gauss's Law for electric flux?", "विद्युत फ्लक्स के लिए गॉस का नियम कौन सा है?"),
            options = listOf(BiText("Φ = q / ε0", "Φ = q / ε0"), BiText("Φ = q × ε0", "Φ = q × ε0"), BiText("Φ = ε0 / q", "Φ = ε0 / q"), BiText("Φ = q² / ε0", "Φ = q² / ε0")),
            correctIndex = 0,
            explanation = BiText("Total flux through a closed surface is enclosed charge divided by ε0.", "बंद पृष्ठ से गुजरने वाला कुल फ्लक्स बंद आवेश और ε0 का अनुपात है।")
        ),
        QuizQuestion(
            id = "q_ssc_1", track = MainTrack.GOVT, filter = QuizFilter.SSC,
            subject = BiText("SSC Quant", "एसएससी गणित"),
            prompt = BiText("If x + 1/x = 4, what is the value of x² + 1/x²?", "यदि x + 1/x = 4 हो, तो x² + 1/x² का मान क्या होगा?"),
            options = listOf(BiText("16", "16"), BiText("14", "14"), BiText("12", "12"), BiText("18", "18")),
            correctIndex = 1,
            explanation = BiText("Square both sides: x² + 1/x² + 2 = 16 → x² + 1/x² = 14.", "दोनों पक्षों का वर्ग करें: 4² - 2 = 14।")
        ),
        QuizQuestion(
            id = "q_ssc_2", track = MainTrack.GOVT, filter = QuizFilter.SSC,
            subject = BiText("SSC Polity", "एसएससी राजव्यवस्था"),
            prompt = BiText("Which Article abolishes Untouchability in India?", "भारत में अस्पृश्यता को किस अनुच्छेद द्वारा समाप्त किया गया?"),
            options = listOf(BiText("Article 14", "अनुच्छेद 14"), BiText("Article 17", "अनुच्छेद 17"), BiText("Article 19", "अनुच्छेद 19"), BiText("Article 21", "अनुच्छेद 21")),
            correctIndex = 1,
            explanation = BiText("Article 17 under Right to Equality abolishes untouchability.", "समानता के अधिकार के अंतर्गत अनुच्छेद 17 अस्पृश्यता का अंत करता है।")
        ),
        QuizQuestion(
            id = "q_rail_1", track = MainTrack.GOVT, filter = QuizFilter.RAILWAY,
            subject = BiText("Railway Science", "रेलवे विज्ञान"),
            prompt = BiText("Which vitamin deficiency causes Scurvy?", "किस विटामिन की कमी से स्कर्वी रोग होता है?"),
            options = listOf(BiText("Vitamin A", "विटामिन A"), BiText("Vitamin B1", "विटामिन B1"), BiText("Vitamin C", "विटामिन C"), BiText("Vitamin D", "विटामिन D")),
            correctIndex = 2,
            explanation = BiText("Vitamin C (Ascorbic acid) deficiency leads to Scurvy.", "विटामिन C (एस्कॉर्बिक अम्ल) की कमी से स्कर्वी रोग होता है।")
        ),
        QuizQuestion(
            id = "q_rail_2", track = MainTrack.GOVT, filter = QuizFilter.RAILWAY,
            subject = BiText("Railway Quant", "रेलवे गणित"),
            prompt = BiText("Convert 72 km/h into m/s.", "72 km/h को m/s में बदलें।"),
            options = listOf(BiText("15 m/s", "15 m/s"), BiText("20 m/s", "20 m/s"), BiText("25 m/s", "25 m/s"), BiText("18 m/s", "18 m/s")),
            correctIndex = 1,
            explanation = BiText("72 × (5/18) = 4 × 5 = 20 m/s.", "72 × (5/18) = 20 m/s।")
        ),
        QuizQuestion(
            id = "q_pol_1", track = MainTrack.GOVT, filter = QuizFilter.POLICE,
            subject = BiText("MP Police GK", "मप्र पुलिस जीके"),
            prompt = BiText("From which place does the Narmada River originate?", "नर्मदा नदी का उद्गम स्थल कहाँ है?"),
            options = listOf(BiText("Bhopal", "भोपाल"), BiText("Amarkantak", "अमरकंटक"), BiText("Ujjain", "उज्जैन"), BiText("Indore", "इंदौर")),
            correctIndex = 1,
            explanation = BiText("Narmada originates from Amarkantak plateau in Anuppur district, MP.", "नर्मदा अनूपपुर जिले के अमरकंटक पठार से निकलती है।")
        ),
        QuizQuestion(
            id = "q_pat_1", track = MainTrack.GOVT, filter = QuizFilter.PATWARI,
            subject = BiText("Patwari Computer", "पटवारी कंप्यूटर"),
            prompt = BiText("1 Byte is equal to how many Bits?", "1 बाइट कितने बिट के बराबर होता है?"),
            options = listOf(BiText("4 Bits", "4 बिट"), BiText("8 Bits", "8 बिट"), BiText("16 Bits", "16 बिट"), BiText("32 Bits", "32 बिट")),
            correctIndex = 1,
            explanation = BiText("One standard byte consists of 8 binary bits.", "एक मानक बाइट में 8 बाइनरी बिट होते हैं।")
        ),
        QuizQuestion(
            id = "q_pat_2", track = MainTrack.GOVT, filter = QuizFilter.PATWARI,
            subject = BiText("Patwari Hindi", "पटवारी हिंदी"),
            prompt = BiText("'सूर्योदय' किस संधि का उदाहरण है?", "'सूर्योदय' किस संधि का उदाहरण है?"),
            options = listOf(BiText("दीर्घ संधि", "दीर्घ संधि"), BiText("गुण संधि", "गुण संधि"), BiText("वृद्धि संधि", "वृद्धि संधि"), BiText("यण संधि", "यण संधि")),
            correctIndex = 1,
            explanation = BiText("सूर्य + उदय = सूर्योदय (अ + उ → ओ), यह गुण स्वर संधि है।", "सूर्य + उदय = सूर्योदय (अ + उ → ओ), यह गुण स्वर संधि है।")
        ),
        QuizQuestion(
            id = "q_bank_1", track = MainTrack.GOVT, filter = QuizFilter.BANKING,
            subject = BiText("Banking Awareness", "बैंकिंग जागरूकता"),
            prompt = BiText("Which institution acts as the Central Bank of India?", "भारत का केंद्रीय बैंक कौन सा है?"),
            options = listOf(BiText("SBI", "एसबीआई"), BiText("NABARD", "नाबार्ड"), BiText("RBI", "आरबीआई"), BiText("SEBI", "सेबी")),
            correctIndex = 2,
            explanation = BiText("The Reserve Bank of India (RBI), established in 1935, is India's central bank.", "भारतीय रिजर्व बैंक (RBI) भारत का केंद्रीय बैंक है।")
        ),
        QuizQuestion(
            id = "q_bank_2", track = MainTrack.GOVT, filter = QuizFilter.BANKING,
            subject = BiText("Banking Math", "बैंकिंग गणित"),
            prompt = BiText("Simple Interest on ₹2,000 at 10% p.a. for 3 years is:", "₹2,000 पर 10% वार्षिक दर से 3 वर्ष का साधारण ब्याज होगा:"),
            options = listOf(BiText("₹400", "₹400"), BiText("₹500", "₹500"), BiText("₹600", "₹600"), BiText("₹662", "₹662")),
            correctIndex = 2,
            explanation = BiText("SI = (P × R × T) / 100 = (2000 × 10 × 3) / 100 = ₹600.", "SI = (2000 × 10 × 3) / 100 = ₹600।")
        )
    ) + Class10Catalog.quizQuestions
}
