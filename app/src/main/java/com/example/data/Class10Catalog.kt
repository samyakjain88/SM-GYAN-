package com.example.data

/**
 * Comprehensive MP Board / NCERT-based Class 10 bilingual study catalog
 * across all 6 core subjects: Mathematics, Science, Social Science,
 * Hindi, English, and Sanskrit.
 *
 * Existing IDs in EducationalCatalog (`sch_10_math_4`, `sch_10_sci_12`,
 * `pyq_mp10_math_2025`) are intentionally preserved without duplication
 * so Firestore progress records remain intact.
 */
object Class10Catalog {

    val chapters: List<ChapterNote> = listOf(
        // ============================================================
        // 1. MATHEMATICS (गणित)
        // ============================================================
        ChapterNote(
            id = "sch_10_math_1",
            track = MainTrack.SCHOOL,
            classLevel = 10,
            govtCategory = null,
            subject = BiText("Mathematics", "गणित"),
            chapterNumber = 1,
            title = BiText("Real Numbers", "वास्तविक संख्याएँ"),
            summary = BiText(
                "Learn the Fundamental Theorem of Arithmetic, prime factorization for HCF and LCM, and proofs of irrationality for numbers like √2, √3, and √5.",
                "अंकगणित की आधारभूत प्रमेय, अभाज्य गुणनखंड द्वारा HCF व LCM निकालना तथा √2, √3, √5 जैसी अपरिमेय संख्याओं की सिद्धि सीखें।"
            ),
            keyPoints = listOf(
                BiText("Every composite number can be expressed uniquely as a product of prime numbers.", "प्रत्येक भाज्य संख्या को अभाज्य संख्याओं के गुणनफल के रूप में अद्वितीय ढंग से लिखा जा सकता है।"),
                BiText("For any two positive integers a and b, HCF(a, b) × LCM(a, b) = a × b.", "किन्हीं दो धनात्मक पूर्णांकों a और b के लिए HCF(a, b) × LCM(a, b) = a × b होता है।"),
                BiText("If a prime p divides a², then p also divides a.", "यदि कोई अभाज्य संख्या p, a² को विभाजित करती है, तो p, a को भी विभाजित करेगी।")
            ),
            formulas = listOf(
                BiText("HCF(a, b) × LCM(a, b) = a × b", "HCF(a, b) × LCM(a, b) = a × b"),
                BiText("Prime power rule: HCF = lowest powers, LCM = highest powers", "HCF = न्यूनतम घात, LCM = अधिकतम घात")
            ),
            examTip = BiText("Proof that √2 or √5 is irrational is a recurring 3-mark MP Board question.", "√2 या √5 को अपरिमेय सिद्ध करना एमपी बोर्ड का बार-बार पूछा जाने वाला 3 अंक का प्रश्न है।"),
            estimatedMinutes = 25
        ),
        ChapterNote(
            id = "sch_10_math_2",
            track = MainTrack.SCHOOL,
            classLevel = 10,
            govtCategory = null,
            subject = BiText("Mathematics", "गणित"),
            chapterNumber = 2,
            title = BiText("Polynomials", "बहुपद"),
            summary = BiText(
                "Understand geometrical meaning of zeroes of a polynomial and the relationship between zeroes and coefficients of quadratic polynomials.",
                "बहुपद के शून्यकों का ज्यामितीय अर्थ और द्विघात बहुपद के शून्यकों व गुणांकों के बीच संबंध को समझें।"
            ),
            keyPoints = listOf(
                BiText("Number of zeroes equals the number of times the graph intersects the x-axis.", "शून्यकों की संख्या वह संख्या है जितनी बार ग्राफ x-अक्ष को काटता है।"),
                BiText("For quadratic p(x) = ax² + bx + c, sum of zeroes α + β = -b/a and product αβ = c/a.", "द्विघात बहुपद ax² + bx + c के लिए α + β = -b/a और αβ = c/a होता है।"),
                BiText("A quadratic polynomial can be formed from zeroes using k[x² - (α+β)x + αβ].", "शून्यकों से द्विघात बहुपद k[x² - (α+β)x + αβ] सूत्र द्वारा बनाया जा सकता है।")
            ),
            formulas = listOf(
                BiText("α + β = -b/a  |  αβ = c/a", "α + β = -b/a  |  αβ = c/a"),
                BiText("p(x) = x² - (Sum)x + (Product)", "p(x) = x² - (योग)x + (गुणनफल)")
            ),
            examTip = BiText("Always verify your zeroes by substituting sum and product back into the coefficient formulas.", "उत्तर की जाँच हमेशा योग और गुणनफल के सूत्रों में मान रखकर अवश्य करें।"),
            estimatedMinutes = 22
        ),
        ChapterNote(
            id = "sch_10_math_7",
            track = MainTrack.SCHOOL,
            classLevel = 10,
            govtCategory = null,
            subject = BiText("Mathematics", "गणित"),
            chapterNumber = 7,
            title = BiText("Coordinate Geometry", "निर्देशांक ज्यामिति"),
            summary = BiText(
                "Compute distances between points on the Cartesian plane, find section points dividing a line segment internally, and locate midpoints.",
                "कार्तीय तल पर दो बिंदुओं के बीच की दूरी, विभाजन सूत्र से आंतरिक विभाजन बिंदु तथा मध्य-बिंदु ज्ञात करना सीखें।"
            ),
            keyPoints = listOf(
                BiText("Distance from the origin (0, 0) to (x, y) simplifies to √(x² + y²).", "मूल बिंदु (0, 0) से बिंदु (x, y) की दूरी √(x² + y²) होती है।"),
                BiText("Three points are collinear if the sum of two smaller distances equals the largest distance.", "तीन बिंदु संरेख होते हैं यदि दो छोटी दूरियों का योग सबसे बड़ी दूरी के बराबर हो।"),
                BiText("Midpoint formula is the special case of the section formula when m₁ : m₂ = 1 : 1.", "मध्य-बिंदु सूत्र विभाजन सूत्र का विशेष रूप है जहाँ m₁ : m₂ = 1 : 1 होता है।")
            ),
            formulas = listOf(
                BiText("d = √[(x₂ - x₁)² + (y₂ - y₁)²]", "d = √[(x₂ - x₁)² + (y₂ - y₁)²]"),
                BiText("Midpoint M = ((x₁+x₂)/2, (y₁+y₂)/2)", "मध्य-बिंदु M = ((x₁+x₂)/2, (y₁+y₂)/2)"),
                BiText("Section: ((m₁x₂+m₂x₁)/(m₁+m₂), (m₁y₂+m₂y₁)/(m₁+m₂))", "विभाजन: ((m₁x₂+m₂x₁)/(m₁+m₂), (m₁y₂+m₂y₁)/(m₁+m₂))")
            ),
            examTip = BiText("Keep signs carefully inside parentheses when substituting negative coordinates.", "ऋणात्मक निर्देशांक रखते समय कोष्ठक और चिह्नों का विशेष ध्यान रखें।"),
            estimatedMinutes = 26
        ),
        ChapterNote(
            id = "sch_10_math_8",
            track = MainTrack.SCHOOL,
            classLevel = 10,
            govtCategory = null,
            subject = BiText("Mathematics", "गणित"),
            chapterNumber = 8,
            title = BiText("Introduction to Trigonometry", "त्रिकोणमिति का परिचय"),
            summary = BiText(
                "Master the six trigonometric ratios, standard values for 0°, 30°, 45°, 60°, 90°, and the three core Pythagorean trigonometric identities.",
                "छह त्रिकोणमितीय अनुपात, 0°, 30°, 45°, 60°, 90° के मानक मान तथा तीन प्रमुख त्रिकोणमितीय सर्वसमिकाएँ याद करें।"
            ),
            keyPoints = listOf(
                BiText("In a right triangle: sinθ = Perpendicular/Hypotenuse, cosθ = Base/Hypotenuse, tanθ = P/B.", "समकोण त्रिभुज में: sinθ = लंब/कर्ण, cosθ = आधार/कर्ण, tanθ = लंब/आधार।"),
                BiText("Reciprocal pairs: sinθ ↔ cosecθ, cosθ ↔ secθ, tanθ ↔ cotθ.", "व्युत्क्रम युग्म: sinθ ↔ cosecθ, cosθ ↔ secθ, tanθ ↔ cotθ।"),
                BiText("Convert complex LHS expressions into sinθ and cosθ when proving identities.", "सर्वसमिकाएँ सिद्ध करते समय LHS को sinθ और cosθ में बदलना सबसे आसान तरीका है।")
            ),
            formulas = listOf(
                BiText("sin²θ + cos²θ = 1", "sin²θ + cos²θ = 1"),
                BiText("1 + tan²θ = sec²θ  |  1 + cot²θ = cosec²θ", "1 + tan²θ = sec²θ  |  1 + cot²θ = cosec²θ"),
                BiText("tanθ = sinθ / cosθ", "tanθ = sinθ / cosθ")
            ),
            examTip = BiText("Memorize the standard trigonometric value table—it guarantees 4–6 easy marks in board MCQs.", "त्रिकोणमितीय मान सारणी याद रखने से बोर्ड के वस्तुनिष्ठ प्रश्नों में 4–6 अंक पक्के हो जाते हैं।"),
            estimatedMinutes = 35
        ),

        // ============================================================
        // 2. SCIENCE (विज्ञान)
        // ============================================================
        ChapterNote(
            id = "sch_10_sci_1",
            track = MainTrack.SCHOOL,
            classLevel = 10,
            govtCategory = null,
            subject = BiText("Science", "विज्ञान"),
            chapterNumber = 1,
            title = BiText("Chemical Reactions & Equations", "रासायनिक अभिक्रियाएँ एवं समीकरण"),
            summary = BiText(
                "Balance chemical equations and distinguish combination, decomposition, displacement, double displacement, oxidation-reduction, corrosion, and rancidity.",
                "रासायनिक समीकरणों को संतुलित करना तथा संयोजन, वियोजन, विस्थापन, द्वि-विस्थापन, उपचयन-अपचयन, संक्षारण और विकृतगंधिता को समझें।"
            ),
            keyPoints = listOf(
                BiText("A balanced chemical equation satisfies the Law of Conservation of Mass.", "संतुलित रासायनिक समीकरण द्रव्यमान संरक्षण नियम का पालन करता है।"),
                BiText("Exothermic reactions release heat (respiration); endothermic absorb heat (thermal decomposition).", "ऊष्माक्षेपी अभिक्रिया में ऊष्मा निकलती है (श्वसन); ऊष्माशोषी में ऊष्मा अवशोषित होती है।"),
                BiText("Oxidation is gain of O₂ or loss of H₂; reduction is loss of O₂ or gain of H₂.", "उपचयन में O₂ की वृद्धि या H₂ की कमी; अपचयन में O₂ की कमी या H₂ की वृद्धि होती है।")
            ),
            formulas = listOf(
                BiText("2Mg + O₂ → 2MgO  (Combination)", "2Mg + O₂ → 2MgO  (संयोजन)"),
                BiText("CaCO₃(s) —Δ→ CaO(s) + CO₂(g)  (Decomposition)", "CaCO₃(s) —Δ→ CaO(s) + CO₂(g)  (वियोजन)")
            ),
            examTip = BiText("Write physical states (s, l, g, aq) when writing chemical equations in long answers.", "दीर्घ उत्तरों में रासायनिक समीकरण के साथ भौतिक अवस्था (s, l, g, aq) जरूर लिखें।"),
            estimatedMinutes = 28
        ),
        ChapterNote(
            id = "sch_10_sci_2",
            track = MainTrack.SCHOOL,
            classLevel = 10,
            govtCategory = null,
            subject = BiText("Science", "विज्ञान"),
            chapterNumber = 2,
            title = BiText("Acids, Bases and Salts", "अम्ल, क्षारक एवं लवण"),
            summary = BiText(
                "Explore chemical properties of acids and bases, pH scale applications in daily life, and preparation/uses of key industrial salts.",
                "अम्ल व क्षारक के गुण, दैनिक जीवन में pH का महत्व और प्रमुख लवणों (विरंजक चूर्ण, बेकिंग सोडा, धोने का सोडा, POP) के उपयोग सीखें।"
            ),
            keyPoints = listOf(
                BiText("Acids give H⁺ ions in water (pH < 7); bases give OH⁻ ions (pH > 7); neutral is pH 7.", "अम्ल जल में H⁺ आयन (pH < 7) और क्षारक OH⁻ आयन (pH > 7) देते हैं; उदासीन pH = 7 है।"),
                BiText("Tooth decay begins when mouth pH falls below 5.5; acid rain has pH less than 5.6.", "मुँह का pH 5.5 से कम होने पर दंत क्षय और वर्षा का pH 5.6 से कम होने पर अम्लीय वर्षा होती है।"),
                BiText("Always add acid slowly to water with stirring, never water to concentrated acid.", "अम्ल को सदैव धीरे-धीरे जल में मिलाना चाहिए, जल को सांद्र अम्ल में कभी नहीं।")
            ),
            formulas = listOf(
                BiText("Bleaching Powder: CaOCl₂  |  Baking Soda: NaHCO₃", "विरंजक चूर्ण: CaOCl₂  |  बेकिंग सोडा: NaHCO₃"),
                BiText("Washing Soda: Na₂CO₃·10H₂O  |  POP: CaSO₄·½H₂O", "धोने का सोडा: Na₂CO₃·10H₂O  |  POP: CaSO₄·½H₂O")
            ),
            examTip = BiText("Chemical formulas and two daily uses of POP, Baking Soda, and Bleaching Powder are board favorites.", "POP, बेकिंग सोडा और विरंजक चूर्ण के सूत्र व दो उपयोग बोर्ड में अक्सर पूछे जाते हैं।"),
            estimatedMinutes = 26
        ),
        ChapterNote(
            id = "sch_10_sci_6",
            track = MainTrack.SCHOOL,
            classLevel = 10,
            govtCategory = null,
            subject = BiText("Science", "विज्ञान"),
            chapterNumber = 6,
            title = BiText("Life Processes", "जैव प्रक्रम"),
            summary = BiText(
                "Understand nutrition (photosynthesis & human digestion), aerobic vs anaerobic respiration, blood circulation, xylem/phloem transport, and nephron excretion.",
                "पोषण (प्रकाश संश्लेषण व मानव पाचन), वायवीय/अवायवीय श्वसन, रक्त परिसंचरण, जाइलम-फ्लोएम परिवहन तथा उत्सर्जन तंत्र को समझें।"
            ),
            keyPoints = listOf(
                BiText("Human heart has 4 chambers ensuring oxygenated and deoxygenated blood do not mix.", "मानव हृदय में 4 कोष्ठ होते हैं जिससे शुद्ध व अशुद्ध रक्त आपस में नहीं मिलते।"),
                BiText("Xylem transports water & minerals upward; phloem translocates food in both directions.", "जाइलम जल व खनिज का ऊपर परिवहन करता है; फ्लोएम भोजन का दोनों दिशाओं में स्थानांतरण करता है।"),
                BiText("Nephron is the structural and functional filtration unit of the human kidney.", "नेफ्रॉन मानव वृक्क (किडनी) की संरचनात्मक एवं क्रियात्मक इकाई है।")
            ),
            formulas = listOf(
                BiText("6CO₂ + 12H₂O —Sunlight/Chlorophyll→ C₆H₁₂O₆ + 6O₂ + 6H₂O", "6CO₂ + 12H₂O —सूर्यप्रकाश/क्लोरोफिल→ C₆H₁₂O₆ + 6O₂ + 6H₂O"),
                BiText("Aerobic vs Anaerobic: 38 ATP (mitochondria) vs 2 ATP", "वायवीय: अधिक ऊर्जा (माइटोकॉन्ड्रिया) | अवायवीय: कम ऊर्जा")
            ),
            examTip = BiText("Practice labelled diagrams of stomata, human digestive system, heart, and nephron.", "रंध्र, मानव पाचन तंत्र, हृदय और नेफ्रॉन के नामांकित चित्र का अभ्यास अवश्य करें।"),
            estimatedMinutes = 34
        ),
        ChapterNote(
            id = "sch_10_sci_10",
            track = MainTrack.SCHOOL,
            classLevel = 10,
            govtCategory = null,
            subject = BiText("Science", "विज्ञान"),
            chapterNumber = 10,
            title = BiText("Light: Reflection & Refraction", "प्रकाश: परावर्तन तथा अपवर्तन"),
            summary = BiText(
                "Learn spherical mirror and lens ray diagrams, New Cartesian sign convention, Snell's law of refraction, refractive index, and power of a lens.",
                "गोलीय दर्पण व लेंस के किरण आरेख, चिह्न परिपाटी, स्नेल का नियम, अपवर्तनांक तथा लेंस की क्षमता (डाइऑप्टर) समझें।"
            ),
            keyPoints = listOf(
                BiText("Convex mirror always forms virtual, erect, diminished images—used as rear-view mirror.", "उत्तल दर्पण सदैव आभासी, सीधा व छोटा प्रतिबिंब बनाता है, अतः पश्च-दृश्य दर्पण में प्रयुक्त होता है।"),
                BiText("Concave mirror is used in headlights, torches, and by dentists for enlarged erect views.", "अवतल दर्पण का उपयोग टॉर्च, हेडलाइट तथा दंत चिकित्सकों द्वारा बड़ा प्रतिबिंब देखने में होता है।"),
                BiText("Power of convex lens is positive (+D) and concave lens is negative (-D).", "उत्तल लेंस की क्षमता धनात्मक (+D) और अवतल लेंस की ऋणात्मक (-D) होती है।")
            ),
            formulas = listOf(
                BiText("Mirror: 1/f = 1/v + 1/u  |  Lens: 1/f = 1/v - 1/u", "दर्पण: 1/f = 1/v + 1/u  |  लेंस: 1/f = 1/v - 1/u"),
                BiText("Snell's Law: n = sin i / sin r  |  Power P = 1 / f(m)", "स्नेल नियम: n = sin i / sin r  |  क्षमता P = 1 / f(मी.)")
            ),
            examTip = BiText("Always convert focal length from cm to meters before computing Power P = 100/f(cm).", "क्षमता निकालते समय फोकस दूरी को मीटर में बदलें या सीधे P = 100 / f(cm) लगाएँ।"),
            estimatedMinutes = 32
        ),

        // ============================================================
        // 3. SOCIAL SCIENCE (सामाजिक विज्ञान)
        // ============================================================
        ChapterNote(
            id = "sch_10_sst_his_2",
            track = MainTrack.SCHOOL,
            classLevel = 10,
            govtCategory = null,
            subject = BiText("Social Science", "सामाजिक विज्ञान"),
            chapterNumber = 2,
            title = BiText("Nationalism in India (History)", "भारत में राष्ट्रवाद (इतिहास)"),
            summary = BiText(
                "Trace India's freedom struggle from Satyagraha, Rowlatt Act, and Jallianwala Bagh to the Non-Cooperation and Civil Disobedience Movements.",
                "सत्याग्रह, रॉलेट एक्ट, जलियांवाला बाग हत्याकांड से लेकर असहयोग और सविनय अवज्ञा आंदोलन तक भारतीय स्वतंत्रता संग्राम को समझें।"
            ),
            keyPoints = listOf(
                BiText("Mahatma Gandhi led early Satyagrahas at Champaran (1917), Kheda (1917), and Ahmedabad (1918).", "गांधीजी के प्रारंभिक सत्याग्रह: चंपारण (1917), खेड़ा (1917) और अहमदाबाद (1918)।"),
                BiText("Non-Cooperation Movement (1920) was withdrawn in Feb 1922 after the Chauri Chaura incident.", "चौरी-चौरा घटना (फरवरी 1922) के बाद गांधीजी ने असहयोग आंदोलन वापस ले लिया।"),
                BiText("Dandi March began on 12 March 1930 (78 volunteers, 240 miles) launching Civil Disobedience.", "दांडी यात्रा 12 मार्च 1930 को शुरू हुई और नमक कानून तोड़कर सविनय अवज्ञा आंदोलन प्रारंभ हुआ।")
            ),
            formulas = listOf(
                BiText("1919: Rowlatt Act & Jallianwala Bagh | 1928: Simon Commission", "1919: रॉलेट एक्ट व जलियांवाला बाग | 1928: साइमन कमीशन"),
                BiText("1929: Purna Swaraj (Lahore) | 1930: Dandi March", "1929: पूर्ण स्वराज (लाहौर) | 1930: दांडी मार्च")
            ),
            examTip = BiText("Locate Champaran, Amritsar, Dandi, Nagpur, and Chauri Chaura on India's outline map.", "भारत के मानचित्र पर चंपारण, अमृतसर, दांडी, नागपुर और चौरी-चौरा का अभ्यास करें।"),
            estimatedMinutes = 25
        ),
        ChapterNote(
            id = "sch_10_sst_geo_1",
            track = MainTrack.SCHOOL,
            classLevel = 10,
            govtCategory = null,
            subject = BiText("Social Science", "सामाजिक विज्ञान"),
            chapterNumber = 1,
            title = BiText("Resources & Development (Geography)", "संसाधन एवं विकास (भूगोल)"),
            summary = BiText(
                "Classify resources, understand sustainable development and Agenda 21, and compare India's major soil types and soil conservation methods.",
                "संसाधनों का वर्गीकरण, सतत पोषणीय विकास, एजेंडा-21 तथा भारत की प्रमुख मृदाओं और मृदा संरक्षण के उपाय जानें।"
            ),
            keyPoints = listOf(
                BiText("Alluvial soil is the most fertile and widespread soil in the Northern Plains of India.", "जलोढ़ मृदा भारत के उत्तरी मैदानों में सबसे उपजाऊ और विस्तृत मृदा है।"),
                BiText("Black (Regur) soil holds moisture well and is ideal for cotton cultivation (Deccan/MP).", "काली (रेगुर) मृदा नमी धारण करने में उत्तम है और कपास की खेती के लिए सर्वश्रेष्ठ है।"),
                BiText("Soil conservation methods include contour ploughing, terrace farming, and shelter belts.", "मृदा संरक्षण विधियाँ: समोच्च जुताई, सीढ़ीदार कृषि और रक्षक मेखलाएँ।")
            ),
            formulas = listOf(
                BiText("Bhangar = Old alluvial | Khadar = New fertile alluvial", "बांगर = पुरानी जलोढ़ | खादर = नई उपजाऊ जलोढ़"),
                BiText("Rio Earth Summit = 1992 (Agenda 21)", "रियो पृथ्वी सम्मेलन = 1992 (एजेंडा-21)")
            ),
            examTip = BiText("Difference between Khadar & Bhangar and features of Black soil appear frequently in MP Board.", "खादर-बांगर में अंतर और काली मृदा की विशेषताएँ एमपी बोर्ड में नियमित रूप से पूछी जाती हैं।"),
            estimatedMinutes = 22
        ),
        ChapterNote(
            id = "sch_10_sst_pol_1",
            track = MainTrack.SCHOOL,
            classLevel = 10,
            govtCategory = null,
            subject = BiText("Social Science", "सामाजिक विज्ञान"),
            chapterNumber = 1,
            title = BiText("Power Sharing (Civics)", "सत्ता की साझेदारी (राजनीति)"),
            summary = BiText(
                "Learn why power sharing keeps democracies stable through the contrasting examples of Belgium and Sri Lanka and the four forms of power sharing.",
                "बेल्जियम और श्रीलंका के उदाहरणों से लोकतंत्र में सत्ता की साझेदारी का महत्व तथा इसके चारों रूपों को समझें।"
            ),
            keyPoints = listOf(
                BiText("Belgium accommodated ethnic diversity via community government and equal cabinet representation.", "बेल्जियम ने समान प्रतिनिधित्व और सामुदायिक सरकार द्वारा विविधता का सम्मान किया।"),
                BiText("Sri Lanka adopted majoritarianism (1956 Sinhala Act), which resulted in civil conflict.", "श्रीलंका में बहुसंख्यकवाद (1956 सिंहली कानून) अपनाने से गृहयुद्ध की स्थिति उत्पन्न हुई।"),
                BiText("Horizontal sharing splits power among Legislature, Executive, and Judiciary (checks & balances).", "क्षैतिज वितरण: विधायिका, कार्यपालिका और न्यायपालिका के बीच शक्तियों का संतुलन।")
            ),
            formulas = listOf(
                BiText("Prudential reason: Reduces conflict | Moral reason: Spirit of democracy", "युक्तिपरक तर्क: टकराव कम करता है | नैतिक तर्क: लोकतंत्र की आत्मा")
            ),
            examTip = BiText("Prepare a crisp 4-point answer differentiating horizontal and vertical power sharing.", "सत्ता के क्षैतिज और ऊर्ध्वाधर वितरण में अंतर के 4 स्पष्ट बिंदु तैयार रखें।"),
            estimatedMinutes = 18
        ),
        ChapterNote(
            id = "sch_10_sst_eco_1",
            track = MainTrack.SCHOOL,
            classLevel = 10,
            govtCategory = null,
            subject = BiText("Social Science", "सामाजिक विज्ञान"),
            chapterNumber = 1,
            title = BiText("Development (Economics)", "विकास (अर्थशास्त्र)"),
            summary = BiText(
                "Compare countries using Per Capita Income (World Bank) and Human Development Index (UNDP), BMI calculation, and sustainable development.",
                "प्रति व्यक्ति आय (विश्व बैंक), मानव विकास सूचकांक (UNDP), BMI गणना और सतत विकास के आधार पर देशों की तुलना सीखें।"
            ),
            keyPoints = listOf(
                BiText("People seek mixed goals: higher income plus equality, freedom, security, and clean air.", "विकास के लिए लोग आय के साथ समानता, सुरक्षा, स्वतंत्रता और स्वच्छ वातावरण भी चाहते हैं।"),
                BiText("World Bank uses only Per Capita Income; UNDP HDI adds Literacy/Schooling & Life Expectancy.", "विश्व बैंक केवल प्रति व्यक्ति आय देखता है, जबकि UNDP स्वास्थ्य और शिक्षा भी जोड़ता है।"),
                BiText("BMI below 18.5 indicates undernourishment; above 25 indicates overweight.", "18.5 से कम BMI कुपोषण और 25 से अधिक अधिक वजन दर्शाता है।")
            ),
            formulas = listOf(
                BiText("Per Capita Income = Total National Income / Total Population", "प्रति व्यक्ति आय = कुल राष्ट्रीय आय / कुल जनसंख्या"),
                BiText("BMI = Weight (kg) / [Height (m)]²", "BMI = वजन (किग्रा) / [ऊँचाई (मीटर)]²")
            ),
            examTip = BiText("Highlight the difference between World Bank and UNDP development criteria in 3-mark answers.", "3 अंक के उत्तर में विश्व बैंक और UNDP के विकास मानदंडों का अंतर अवश्य लिखें।"),
            estimatedMinutes = 20
        ),

        // ============================================================
        // 4. HINDI (हिंदी - क्षितिज व व्याकरण)
        // ============================================================
        ChapterNote(
            id = "sch_10_hin_1",
            track = MainTrack.SCHOOL,
            classLevel = 10,
            govtCategory = null,
            subject = BiText("Hindi", "हिंदी"),
            chapterNumber = 1,
            title = BiText("Surdas Ke Pad (Kshitij)", "सूरदास के पद (क्षितिज भाग-2)"),
            summary = BiText(
                "Explore the emotional devotion (Bhakti) of the Gopis toward Shri Krishna from Sur Sagar's Bhramargeet in Braj Bhasha.",
                "सूरसागर के भ्रमरगीत से लिए गए पदों में गोपियों के कृष्ण प्रेम, उद्धव पर व्यंग्य और ब्रजभाषा की कोमलता को समझें।"
            ),
            keyPoints = listOf(
                BiText("Gopis call Uddhav 'Bhadbhagi' ironically because he stays untouched by Krishna's love.", "गोपियाँ उद्धव को व्यंग्य में 'बड़भागी' कहती हैं क्योंकि वे कृष्ण प्रेम के बंधन से अछूते हैं।"),
                BiText("Metaphors used: lotus leaf in water, oil pot in water, and ants stuck to jaggery.", "उपमाएँ: जल में कमल का पत्ता, तेल की गागर और गुड़ से चिपटी चींटी।"),
                BiText("Language is sweet Braj Bhasha with Viyog Shringar Ras and Anupras/Upama Alankar.", "भाषा मधुर ब्रजभाषा है तथा वियोग शृंगार रस व अनुप्रास, उपमा और दृष्टांत अलंकार प्रयुक्त हैं।")
            ),
            formulas = listOf(
                BiText("Poet: Mahakavi Surdas | Source: Sur Sagar (Bhramargeet)", "कवि: महाकवि सूरदास | ग्रंथ: सूरसागर (भ्रमरगीत)")
            ),
            examTip = BiText("Practice Sandarbh–Prasang–Vyakhya (Reference, Context, Meaning) with one neat line on Vishesh.", "संदर्भ-प्रसंग-व्याख्या लिखते समय अंत में 'विशेष' (भाषा, रस, अलंकार) अवश्य लिखें।"),
            estimatedMinutes = 20
        ),
        ChapterNote(
            id = "sch_10_hin_2",
            track = MainTrack.SCHOOL,
            classLevel = 10,
            govtCategory = null,
            subject = BiText("Hindi", "हिंदी"),
            chapterNumber = 2,
            title = BiText("Ram-Lakshman-Parashuram Samvad", "राम-लक्ष्मण-परशुराम संवाद"),
            summary = BiText(
                "Study Tulsidas's Ramcharitmanas dialogue during Sita Swayamvar showcasing Ram's humility, Lakshman's sharp wit, and Parashuram's anger.",
                "तुलसीदास कृत रामचरितमानस के इस प्रसंग में श्रीराम की विनम्रता, लक्ष्मण का व्यंग्य और परशुराम के क्रोध का काव्य सौंदर्य जानें।"
            ),
            keyPoints = listOf(
                BiText("Lord Ram calmly pacifies Parashuram by humbly claiming the breaker of Shiva's bow is his servant.", "श्रीराम विनम्रता से कहते हैं कि शिव-धनुष तोड़ने वाला उनका ही कोई सेवक होगा।"),
                BiText("Lakshman responds fearlessly with humour and logic, citing courage of the Raghukul lineage.", "लक्ष्मण निडरता और तर्कपूर्ण व्यंग्य से रघुकुल की वीरता का परिचय देते हैं।"),
                BiText("Composed in Awadhi language using Chaupai and Doha meters with Vir and Raudra Ras.", "अवधी भाषा में चौपाई व दोहा छंद तथा वीर एवं रौद्र रस का सुंदर प्रयोग है।")
            ),
            formulas = listOf(
                BiText("Poet: Goswami Tulsidas | Language: Awadhi | Meter: Chaupai-Doha", "कवि: गोस्वामी तुलसीदास | भाषा: अवधी | छंद: चौपाई-दोहा")
            ),
            examTip = BiText("Remember Lakshman's key argument contrasting brave warriors and boasting cowards.", "सच्चे वीर और कायर के बीच लक्ष्मण द्वारा बताए गए अंतर का प्रश्न बोर्ड में अत्यंत महत्वपूर्ण है।"),
            estimatedMinutes = 22
        ),
        ChapterNote(
            id = "sch_10_hin_3",
            track = MainTrack.SCHOOL,
            classLevel = 10,
            govtCategory = null,
            subject = BiText("Hindi", "हिंदी"),
            chapterNumber = 10,
            title = BiText("Netaji Ka Chashma (Gadya)", "नेताजी का चश्मा (गद्य खंड)"),
            summary = BiText(
                "Read Swayam Prakash's touching story proving true patriotism lives in ordinary citizens like Captain Chashmewala and village children.",
                "स्वयं प्रकाश की यह कहानी बताती है कि देशभक्ति केवल सीमा पर नहीं, बल्कि कैप्टन चश्मेवाले और बच्चों जैसे आम नागरिकों में भी जीवित रहती है।"
            ),
            keyPoints = listOf(
                BiText("Haldaar Saheb notices a real spectacle changing periodically on Subhas Chandra Bose's stone statue.", "हालदार साहब देखते हैं कि नेताजी की संगमरमर की मूर्ति पर हर बार असली चश्मा बदला रहता है।"),
                BiText("Captain Chashmewala honours Netaji by fitting spectacles on the eyeless statue from his own stock.", "कैप्टन चश्मेवाला नेताजी के प्रति सम्मान दिखाने हेतु मूर्ति पर चश्मा लगाता था।"),
                BiText("At the end, children putting a sarkanda (reed) spectacle on the statue restores hope in youth.", "अंत में बच्चों द्वारा सरकंडे का चश्मा लगाना नई पीढ़ी में देशभक्ति की आशा जगाता है।")
            ),
            formulas = listOf(
                BiText("Author: Swayam Prakash | Theme: Everyday Patriotism", "लेखक: स्वयं प्रकाश | मूल भाव: आम नागरिक की देशभक्ति")
            ),
            examTip = BiText("Prepare character sketches of Haldaar Saheb, Paanwala, and Captain Chashmewala.", "हालदार साहब, पानवाला और कैप्टन चश्मेवाले का चरित्र-चित्रण अवश्य याद रखें।"),
            estimatedMinutes = 18
        ),
        ChapterNote(
            id = "sch_10_hin_4",
            track = MainTrack.SCHOOL,
            classLevel = 10,
            govtCategory = null,
            subject = BiText("Hindi", "हिंदी"),
            chapterNumber = 14,
            title = BiText("Hindi Grammar: Sandhi, Samas & Ras", "हिंदी व्याकरण: संधि, समास एवं रस"),
            summary = BiText(
                "Quick revision of MP Board Class 10 high-scoring grammar: Sandhi, 6 types of Samas, major Ras with Sthayi Bhav, and Alankar.",
                "एमपी बोर्ड कक्षा 10 की उच्च अंक देने वाली हिंदी व्याकरण: संधि, समास के 6 भेद, प्रमुख रस व स्थायी भाव तथा अलंकार।"
            ),
            keyPoints = listOf(
                BiText("6 Samas types: Avyayibhav, Tatpurush, Karmadharaya, Dvigu, Dvandva, and Bahuvrihi.", "समास के 6 भेद: अव्ययीभाव, तत्पुरुष, कर्मधारय, द्विगु, द्वंद्व और बहुव्रीहि।"),
                BiText("Key Sthayi Bhav: Shringar (Rati), Vir (Utsah), Karun (Shok), Hasya (Has), Raudra (Krodh).", "प्रमुख स्थायी भाव: शृंगार (रति), वीर (उत्साह), करुण (शोक), हास्य (हास), रौद्र (क्रोध)।"),
                BiText("Key Alankar: Anupras (sound repetition), Upama (sa-si-sam), Utpreksha (manu-mano), Rupak.", "अलंकार: अनुप्रास (वर्ण आवृत्ति), उपमा (सा-सी-सम), उत्प्रेक्षा (मनु-मानो), रूपक।")
            ),
            formulas = listOf(
                BiText("रस सूत्र (भरतमुनि): विभावानुभावव्यभिचारिसंयोगाद् रसनिष्पत्तिः", "रस सूत्र: विभाव, अनुभाव और संचारी भाव के संयोग से रस उत्पन्न होता है।"),
                BiText("उदाहरण: चौराहा (द्विगु) | माता-पिता (द्वंद्व) | दशानन (बहुव्रीहि)", "उदाहरण: चौराहा (द्विगु) | माता-पिता (द्वंद्व) | दशानन (बहुव्रीहि)")
            ),
            examTip = BiText("Grammar accounts for 16–20 crisp marks in MP Board; revise Sthayi Bhav & Sandhi pairs daily.", "व्याकरण से बोर्ड में लगभग 16–20 अंक के सीधे प्रश्न आते हैं, इसे रोज़ दोहराएँ।"),
            estimatedMinutes = 24
        ),

        // ============================================================
        // 5. ENGLISH (अंग्रेज़ी - First Flight & Grammar)
        // ============================================================
        ChapterNote(
            id = "sch_10_eng_1",
            track = MainTrack.SCHOOL,
            classLevel = 10,
            govtCategory = null,
            subject = BiText("English", "अंग्रेज़ी"),
            chapterNumber = 1,
            title = BiText("A Letter to God", "अ लेटर टू गॉड (ईश्वर को पत्र)"),
            summary = BiText(
                "Read G.L. Fuentes's classic story about Lencho, a hardworking farmer whose unwavering faith in God leads to an ironic twist.",
                "जी.एल. फ्यूएंटेस की यह कहानी किसान लेंचो के अटूट ईश्वर-विश्वास और डाकघर कर्मचारियों की मानवीय दयालुता को दर्शाती है।"
            ),
            keyPoints = listOf(
                BiText("Hailstones completely destroyed Lencho's cornfield, leaving him desperate for help.", "ओलावृष्टि ने लेंचो की मक्के की फसल को पूरी तरह नष्ट कर दिया।"),
                BiText("He wrote a letter asking God for 100 pesos; the postmaster kindly collected 70 pesos.", "उसने ईश्वर से 100 पेसो माँगे; पोस्टमास्टर ने कर्मचारियों की मदद से 70 पेसो इकट्ठा कर भेजे।"),
                BiText("Irony: Lencho thanked God yet called the generous post office staff 'a bunch of crooks'.", "व्यंग्य: लेंचो ने मदद करने वाले डाक कर्मचारियों को ही 'ठगों का समूह' समझ लिया।")
            ),
            formulas = listOf(
                BiText("Author: G.L. Fuentes | Metaphor: Raindrops compared to new coins", "लेखक: जी.एल. फ्यूएंटेस | रूपक: वर्षा की बूँदों की तुलना सिक्कों से")
            ),
            examTip = BiText("Prepare the 2-part question: 'Why did the postmaster send money?' and 'Why did Lencho get angry?'", "दोनों प्रश्न तैयार रखें: पोस्टमास्टर ने पैसे क्यों भेजे और लेंचो नाराज़ क्यों हुआ?"),
            estimatedMinutes = 18
        ),
        ChapterNote(
            id = "sch_10_eng_2",
            track = MainTrack.SCHOOL,
            classLevel = 10,
            govtCategory = null,
            subject = BiText("English", "अंग्रेज़ी"),
            chapterNumber = 2,
            title = BiText("Nelson Mandela: Long Walk to Freedom", "नेल्सन मंडेला: स्वतंत्रता की लंबी यात्रा"),
            summary = BiText(
                "Learn from Nelson Mandela's historic 1994 inauguration speech ending apartheid in South Africa and his message on courage and twin obligations.",
                "दक्षिण अफ्रीका में रंगभेद समाप्ति पर नेल्सन मंडेला के 1994 के ऐतिहासिक भाषण से साहस, स्वतंत्रता और दोहरे कर्तव्यों को समझें।"
            ),
            keyPoints = listOf(
                BiText("Inauguration occurred on 10 May 1994 at the Union Buildings amphitheatre in Pretoria.", "शपथ समारोह 10 मई 1994 को प्रिटोरिया की यूनियन बिल्डिंग में आयोजित हुआ।"),
                BiText("Courage is not the absence of fear, but the triumph over it.", "साहस का अर्थ भय का अभाव नहीं, बल्कि भय पर विजय प्राप्त करना है।"),
                BiText("Every person has twin obligations: one to family, and one to community and country.", "प्रत्येक व्यक्ति के दो कर्तव्य हैं: पहला परिवार के प्रति और दूसरा समाज व देश के प्रति।")
            ),
            formulas = listOf(
                BiText("Theme: Freedom is indivisible | Both oppressor & oppressed need liberation", "मूल विचार: स्वतंत्रता अविभाज्य है; शोषक व शोषित दोनों को मुक्ति चाहिए।")
            ),
            examTip = BiText("Quote Mandela's exact line on courage in 3-mark answers to impress examiners.", "3 अंक के उत्तर में साहस पर मंडेला का सटीक वाक्य लिखने से अच्छे अंक मिलते हैं।"),
            estimatedMinutes = 20
        ),
        ChapterNote(
            id = "sch_10_eng_3",
            track = MainTrack.SCHOOL,
            classLevel = 10,
            govtCategory = null,
            subject = BiText("English", "अंग्रेज़ी"),
            chapterNumber = 3,
            title = BiText("Two Stories About Flying", "उड़ान के बारे में दो कहानियाँ"),
            summary = BiText(
                "Compare 'His First Flight' (a young seagull overcoming fear) and 'Black Aeroplane' (a mysterious pilot guiding a storm-lost flyer safely).",
                "'हिज फर्स्ट फ्लाइट' (छोटे सीगल द्वारा भय पर जीत) और 'ब्लैक एरोप्लेन' (तूफान में रहस्यमयी मदद) का सार समझें।"
            ),
            keyPoints = listOf(
                BiText("The young seagull's hunger drove him to dive at his mother's fish, sparking his first flight.", "भूख के कारण छोटा सीगल मछली की ओर झपटा और अपनी पहली उड़ान भरी।"),
                BiText("In 'Black Aeroplane', the narrator risks flying his Dakota into storm clouds to reach England.", "'ब्लैक एरोप्लेन' में पायलट अपने डकोटा विमान को तूफानी बादलों के बीच ले जाता है।"),
                BiText("A ghostly black aeroplane with no lights guides him down safely; radar shows no other plane.", "बिना रोशनी वाला काला विमान उसे सुरक्षित उतारता है, जबकि रडार पर कोई दूसरा विमान नहीं था।")
            ),
            formulas = listOf(
                BiText("Authors: Liam O'Flaherty (I) | Frederick Forsyth (II)", "लेखक: लियाम ओ'फ्लैहर्टी (I) | फ्रेडरिक फोर्सिथ (II)")
            ),
            examTip = BiText("Highlight how family motivation and self-belief overcome hesitation in both stories.", "दोनों कहानियों में आत्मविश्वास और धैर्य से कठिन स्थिति पार करने का संदेश लिखें।"),
            estimatedMinutes = 20
        ),
        ChapterNote(
            id = "sch_10_eng_4",
            track = MainTrack.SCHOOL,
            classLevel = 10,
            govtCategory = null,
            subject = BiText("English", "अंग्रेज़ी"),
            chapterNumber = 12,
            title = BiText("English Grammar: Tenses & Voice", "अंग्रेज़ी व्याकरण: काल एवं वाच्य"),
            summary = BiText(
                "Master MP Board 'Do as directed' essentials: Tense structures, Active-to-Passive Voice conversion, Modals, and Determiners.",
                "एमपी बोर्ड के 'Do as directed' प्रश्न हेतु Tense संरचना, Active-Passive Voice, Modals और Determiners की त्वरित पुनरावृत्ति।"
            ),
            keyPoints = listOf(
                BiText("In Passive Voice, the verb always uses a 'be' form + Past Participle (V3).", "Passive Voice में हमेशा 'be' रूप के साथ क्रिया का तीसरा रूप (V3) आता है।"),
                BiText("Use 'since' for a point of time (since 2020) and 'for' for duration (for 3 hours).", "निश्चित समय के लिए 'since' और अवधि के लिए 'for' का प्रयोग करें।"),
                BiText("Simple Present third-person singular subjects take -s/-es (He writes, She goes).", "Simple Present में एकवचन कर्ता (He/She/It) के साथ क्रिया में -s/-es लगता है।")
            ),
            formulas = listOf(
                BiText("Active: Sub + V2 + Obj  →  Passive: Obj + was/were + V3 + by Sub", "Active: Sub + V2 + Obj  →  Passive: Obj + was/were + V3 + by Sub"),
                BiText("Unless = If ... not  |  Too ... to = So ... that ... cannot", "Unless = If ... not  |  Too ... to = So ... that ... cannot")
            ),
            examTip = BiText("Practice converting 'So...that' ↔ 'Too...to' and 'If...not' ↔ 'Unless' every week.", "'So...that' ↔ 'Too...to' तथा 'If...not' ↔ 'Unless' के नियम हर सप्ताह दोहराएँ।"),
            estimatedMinutes = 25
        ),

        // ============================================================
        // 6. SANSKRIT (संस्कृत - शेमुषी भाग-2 एवं व्याकरण)
        // ============================================================
        ChapterNote(
            id = "sch_10_san_1",
            track = MainTrack.SCHOOL,
            classLevel = 10,
            govtCategory = null,
            subject = BiText("Sanskrit", "संस्कृत"),
            chapterNumber = 1,
            title = BiText("Shuchiparyavaranam (Shemushi)", "शुचिपर्यावरणम् (शेमुषी भाग-2)"),
            summary = BiText(
                "Learn Prof. Haridatta Sharma's ecological poem highlighting urban pollution and the urgent need to protect clean nature.",
                "प्रो. हरिदत्त शर्मा रचित इस पाठ में महानगरीय प्रदूषण की चिंता और शुद्ध पर्यावरण (प्रकृति की शरण) का महत्व बताया गया है।"
            ),
            keyPoints = listOf(
                BiText("Iron wheels (vehicles) run day and night in cities, crushing body and mind.", "महानगरों में दिन-रात चलता लोहे का चक्र (वाहन) शरीर और मन को सुखा रहा है।"),
                BiText("Pure air, clean water, and fresh food are polluted by smoke and noise.", "धुएँ और शोर के कारण वायुमंडल, जल, भक्ष्य पदार्थ और धरातल दूषित हो चुके हैं।"),
                BiText("The poet wishes to go to serene forests where birds chirp and rivers flow cleanly.", "कवि पक्षियों की ध्वनि और स्वच्छ जल से युक्त प्राकृतिक वन में शांति की कामना करता है।")
            ),
            formulas = listOf(
                BiText("पर्याय: अनलम् = अग्निः | सलिलम् = जलम् | दुर्वहम् = कठिनम्", "पर्याय: अनलम् = अग्निः | सलिलम् = जलम् | दुर्वहम् = कठिनम्"),
                BiText("संधि: प्रकृतिरेव = प्रकृतिः + एव | स्यान्नैव = स्यात् + न + एव", "संधि: प्रकृतिरेव = प्रकृतिः + एव | स्यान्नैव = स्यात् + न + एव")
            ),
            examTip = BiText("Memorize one-word answers (एकपदेन उत्तरत) and Sandhi splits from this first chapter.", "प्रथम पाठ से एकपदेन उत्तर और संधि-विच्छेद बोर्ड में लगभग हर वर्ष पूछे जाते हैं।"),
            estimatedMinutes = 20
        ),
        ChapterNote(
            id = "sch_10_san_2",
            track = MainTrack.SCHOOL,
            classLevel = 10,
            govtCategory = null,
            subject = BiText("Sanskrit", "संस्कृत"),
            chapterNumber = 2,
            title = BiText("Budhirbalavati Sada", "बुद्धिर्बलवती सदा (पाठ-2)"),
            summary = BiText(
                "Adapted from Shukasaptati, this lively story shows how clever Buddhimati outsmarts a fierce tiger using presence of mind.",
                "शुकसप्तति से ली गई इस कथा में चतुर स्त्री बुद्धिमती अपनी बुद्धि से भयंकर बाघ को डराकर बच्चों की रक्षा करती है।"
            ),
            keyPoints = listOf(
                BiText("Buddhimati walked to her father's house with two sons through a dense forest.", "बुद्धिमती अपने दो पुत्रों के साथ घने जंगल से होकर पिता के घर जा रही थी।"),
                BiText("Seeing a tiger, she scolded her sons loudly for fighting over who gets to eat the tiger.", "बाघ को देखकर उसने बेटों को चपत लगाकर कहा—अभी एक बाघ बाँटकर खा लो, बाद में दूसरा।"),
                BiText("Believing her to be 'Vyaghramari' (tiger-killer), the terrified tiger fled.", "उसे 'व्याघ्रमारी' मानकर डरा हुआ बाघ जंगल की ओर भाग गया।")
            ),
            formulas = listOf(
                BiText("संधि: बुद्धिर्बलवती = बुद्धिः + बलवती | व्याघ्रोऽपि = व्याघ्रः + अपि", "संधि: बुद्धिर्बलवती = बुद्धिः + बलवती | व्याघ्रोऽपि = व्याघ्रः + अपि")
            ),
            examTip = BiText("Prepare the moral: 'बुद्धिर्बलवती तन्वि सर्वकार्येषु सर्वदा' (Wisdom is always stronger).", "कथा की शिक्षा और प्रमुख विलोम/पर्याय शब्द (बुद्धिमती, भयाकुलः, शृगालः) अवश्य तैयार करें।"),
            estimatedMinutes = 18
        ),
        ChapterNote(
            id = "sch_10_san_3",
            track = MainTrack.SCHOOL,
            classLevel = 10,
            govtCategory = null,
            subject = BiText("Sanskrit", "संस्कृत"),
            chapterNumber = 6,
            title = BiText("Subhashitani (Golden Verses)", "सुभाषितानि (पाठ-6)"),
            summary = BiText(
                "Understand timeless Sanskrit shlokas on hard work, avoiding laziness, valuing virtue, patience in adversity, and wise speech.",
                "आलस्य त्याग, परिश्रम, गुणों के महत्व, क्रोध से हानि और मधुर वचन पर आधारित अनमोल संस्कृत श्लोकों का अर्थ समझें।"
            ),
            keyPoints = listOf(
                BiText("Laziness (आलस्यम्) is the greatest enemy dwelling inside the human body.", "आलस्य मनुष्य के शरीर में स्थित सबसे बड़ा शत्रु है।"),
                BiText("Hard work (उद्यमः) is the true friend; nobody who works sincerely ever suffers ruin.", "परिश्रम जैसा कोई मित्र नहीं, जिसे करके मनुष्य कभी दुःखी नहीं होता।"),
                BiText("True greatness stays calm in both prosperity and adversity, like the rising and setting sun.", "महान व्यक्ति संपत्ति और विपत्ति दोनों में सूर्य की भाँति एकसमान रहते हैं।")
            ),
            formulas = listOf(
                BiText("श्लोक: आलस्यं हि मनुष्याणां शरीरस्थो महान् रिपुः।", "श्लोक: आलस्यं हि मनुष्याणां शरीरस्थो महान् रिपुः।")
            ),
            examTip = BiText("Memorize any two Subhashitani shlokas neatly—writing two shlokas gives 4 guaranteed marks.", "दो श्लोक शुद्ध रूप से कंठस्थ रखें; एमपी बोर्ड प्रश्न-पत्र में इसके 4 अंक निश्चित होते हैं।"),
            estimatedMinutes = 20
        ),
        ChapterNote(
            id = "sch_10_san_4",
            track = MainTrack.SCHOOL,
            classLevel = 10,
            govtCategory = null,
            subject = BiText("Sanskrit", "संस्कृत"),
            chapterNumber = 12,
            title = BiText("Sanskrit Grammar: Sandhi, Samas & Pratyaya", "संस्कृत व्याकरण: संधि, समास व प्रत्यय"),
            summary = BiText(
                "Essential MP Board Class 10 Sanskrit grammar rules: Swar/Vyanjan/Visarga Sandhi, Samas vigraha, Ktvā/Tumun/Lyap/Ktā Pratyaya, and Avyaya.",
                "एमपी बोर्ड संस्कृत हेतु स्वर-व्यंजन-विसर्ग संधि, समास विग्रह, प्रमुख प्रत्यय (क्त्वा, तुमुन्, ल्यप्, क्त) और अव्यय शब्दों का अभ्यास।"
            ),
            keyPoints = listOf(
                BiText("Ktvā (-त्वा) and Lyap (-य) mean 'having done' (e.g., पठित्वा = having read, आगत्य = having come).", "क्त्वा (-त्वा) तथा ल्यप् (-य) का अर्थ 'करके' होता है (जैसे पठित्वा, आगत्य)।"),
                BiText("Tumun (-तुम्) expresses purpose 'to do' (e.g., गन्तुम् = to go, पठितुम् = to read).", "तुमुन् (-तुम्) उद्देश्य दर्शाता है (जैसे गन्तुम् = जाने के लिए, पठितुम् = पढ़ने के लिए)।"),
                BiText("Key Dhatu/Shabda Roop: पठ्, गम्, अस् in Lat/Lrit/Lang Lakar and राम/लता/फल.", "प्रमुख शब्द रूप (राम, लता, फल) व धातु रूप (पठ्, गम्, अस्) की लट्-लृट्-लङ् लकार।")
            ),
            formulas = listOf(
                BiText("यथाशक्ति = शक्तिम् अनतिक्रम्य (अव्ययीभाव) | त्रिभुवनम् (द्विगु)", "यथाशक्ति = शक्तिम् अनतिक्रम्य (अव्ययीभाव) | त्रिभुवनम् (द्विगु)"),
                BiText("पठ् + क्त्वा = पठित्वा | गम् + तुमुन् = गन्तुम् | आ + गम् + ल्यप् = आगत्य", "पठ् + क्त्वा = पठित्वा | गम् + तुमुन् = गन्तुम् | आ + गम् + ल्यप् = आगत्य")
            ),
            examTip = BiText("Always include the correct Visarga (ः) and Halant (्) in Sanskrit grammar and application answers.", "संस्कृत के उत्तरों में विसर्ग (ः) और हलन्त (्) का सही प्रयोग करने से पूर्ण अंक मिलते हैं।"),
            estimatedMinutes = 25
        )
    )

    val blueprints: List<MpBoardBlueprintItem> = listOf(
        MpBoardBlueprintItem("mp_b_10_5", 10, BiText("Social Science", "सामाजिक विज्ञान"), BiText("History, Geo, Civics & Eco", "इतिहास, भूगोल, राजनीति व अर्थशास्त्र"), 75, BiText("30 MCQ + 12 Short + Map Work", "30 वस्तुनिष्ठ + 12 लघु + मानचित्र कार्य")),
        MpBoardBlueprintItem("mp_b_10_6", 10, BiText("Hindi", "हिंदी"), BiText("Kshitij, Kritika & Grammar", "क्षितिज, कृतिका, व्याकरण व निबंध"), 75, BiText("30 MCQ + Prose/Poetry + Essay/Letter", "30 वस्तुनिष्ठ + गद्य/पद्य + पत्र/निबंध")),
        MpBoardBlueprintItem("mp_b_10_7", 10, BiText("English", "अंग्रेज़ी"), BiText("Reading, Grammar, First Flight", "पठन, व्याकरण, लेखन व पाठ्यपुस्तक"), 75, BiText("Unseen Passage + Grammar + Writing + Text", "अपठित गद्यांश + व्याकरण + पत्र + प्रश्नोत्तर")),
        MpBoardBlueprintItem("mp_b_10_8", 10, BiText("Sanskrit", "संस्कृत"), BiText("Shemushi, Grammar & Shlokas", "शेमुषी, व्याकरण, श्लोक व निबंध"), 75, BiText("30 MCQ + Shloka + Translation + Essay", "30 वस्तुनिष्ठ + श्लोक + अनुवाद + निबंध"))
    )

    val papers: List<PreviousYearPaper> = listOf(
        PreviousYearPaper(
            id = "pyq_mp10_sci_2025",
            track = MainTrack.MP_BOARD,
            categoryLabel = BiText("MP Board 10th", "एमपी बोर्ड 10वीं"),
            classLevel = 10,
            govtCategory = null,
            year = 2025,
            durationMinutes = 180,
            totalMarks = 75,
            title = BiText("MP Board Class 10 Science (Solved PYQ)", "एमपी बोर्ड कक्षा 10 विज्ञान (हल प्रश्नपत्र)"),
            questions = listOf(
                PaperQuestion(1, 2, BiText("Write the chemical formula and two uses of Plaster of Paris (POP).", "प्लास्टर ऑफ पेरिस (POP) का रासायनिक सूत्र तथा दो उपयोग लिखिए।"), BiText("Formula: CaSO₄·½H₂O. Uses: (1) Setting fractured bones, (2) Making toys, statues, and decorative ceilings.", "सूत्र: CaSO₄·½H₂O। उपयोग: (1) टूटी हड्डियों को जोड़ने में, (2) खिलौने व मूर्तियाँ बनाने में।")),
                PaperQuestion(2, 3, BiText("State Ohm's Law and calculate current when 12 V is applied across a 4 Ω resistor.", "ओम का नियम लिखिए तथा 4 Ω प्रतिरोध पर 12 V लगाने पर धारा ज्ञात कीजिए।"), BiText("At constant temperature, V ∝ I (V = IR). Given V = 12 V, R = 4 Ω → I = V/R = 12/4 = 3 A.", "नियत ताप पर V ∝ I (V = IR)। दिया है V = 12 V, R = 4 Ω → I = V/R = 12/4 = 3 A।")),
                PaperQuestion(3, 4, BiText("Write four differences between aerobic and anaerobic respiration.", "वायवीय और अवायवीय श्वसन में चार अंतर लिखिए।"), BiText("Aerobic needs O₂, occurs in mitochondria, yields high energy (38 ATP), forms CO₂ + H₂O. Anaerobic needs no O₂, occurs in cytoplasm, yields low energy (2 ATP), forms lactic acid/ethanol.", "वायवीय O₂ में, माइटोकॉन्ड्रिया में, अधिक ऊर्जा (38 ATP), CO₂+H₂O बनता है। अवायवीय बिना O₂ के, कोशिकाद्रव्य में, कम ऊर्जा (2 ATP), लैक्टिक अम्ल/एथेनॉल बनता है।"))
            )
        ),
        PreviousYearPaper(
            id = "pyq_mp10_sst_2024",
            track = MainTrack.MP_BOARD,
            categoryLabel = BiText("MP Board 10th", "एमपी बोर्ड 10वीं"),
            classLevel = 10,
            govtCategory = null,
            year = 2024,
            durationMinutes = 180,
            totalMarks = 75,
            title = BiText("MP Board Class 10 Social Science (Solved PYQ)", "एमपी बोर्ड कक्षा 10 सामाजिक विज्ञान (हल प्रश्नपत्र)"),
            questions = listOf(
                PaperQuestion(1, 2, BiText("Write any two differences between Khadar and Bhangar alluvial soils.", "खादर और बांगर जलोढ़ मृदा में कोई दो अंतर लिखिए।"), BiText("Khadar is new, fine, and very fertile alluvial soil. Bhangar is older alluvial soil with higher 'kankar' nodules and lower fertility.", "खादर नई, महीन और अधिक उपजाऊ जलोढ़ मिट्टी है। बांगर पुरानी जलोढ़ मिट्टी है जिसमें कंकड़ अधिक व उपजाऊपन कम होता है।")),
                PaperQuestion(2, 3, BiText("Why did Gandhiji withdraw the Non-Cooperation Movement in 1922?", "गांधीजी ने 1922 में असहयोग आंदोलन क्यों वापस ले लिया था?"), BiText("Because in February 1922 at Chauri Chaura (Gorakhpur), a peaceful procession turned violent and set a police station ablaze. Gandhiji felt satyagrahis needed proper non-violent training.", "फरवरी 1922 में चौरी-चौरा (गोरखपुर) में हिंसक घटना हुई जिसमें एक पुलिस थाना जला दिया गया। अहिंसा के सिद्धांत की रक्षा हेतु गांधीजी ने आंदोलन स्थगित किया।")),
                PaperQuestion(3, 4, BiText("Explain horizontal and vertical power sharing in democracy.", "लोकतंत्र में सत्ता के क्षैतिज और ऊर्ध्वाधर वितरण को समझाइए।"), BiText("Horizontal: Power shared among Legislature, Executive, and Judiciary at the same level. Vertical: Power shared across Central, State, and Local governments.", "क्षैतिज: एक ही स्तर पर विधायिका, कार्यपालिका और न्यायपालिका में शक्ति विभाजन। ऊर्ध्वाधर: केंद्र, राज्य और स्थानीय सरकारों के बीच शक्ति विभाजन।"))
            )
        ),
        PreviousYearPaper(
            id = "pyq_mp10_hin_2024",
            track = MainTrack.MP_BOARD,
            categoryLabel = BiText("MP Board 10th", "एमपी बोर्ड 10वीं"),
            classLevel = 10,
            govtCategory = null,
            year = 2024,
            durationMinutes = 180,
            totalMarks = 75,
            title = BiText("MP Board Class 10 Hindi (Solved PYQ)", "एमपी बोर्ड कक्षा 10 हिंदी (हल प्रश्नपत्र)"),
            questions = listOf(
                PaperQuestion(1, 2, BiText("गोपियों ने उद्धव को 'बड़भागी' क्यों कहा है?", "गोपियों ने उद्धव को 'बड़भागी' क्यों कहा है?"), BiText("Gopis used 'Bhadbhagi' ironically because Uddhav remained untouched by Krishna's love despite living close to him.", "गोपियों ने उद्धव को व्यंग्य में 'बड़भागी' (भाग्यशाली) कहा है क्योंकि कृष्ण के पास रहकर भी वे उनके प्रेम बंधन से अछूते रहे।")),
                PaperQuestion(2, 3, BiText("समास की परिभाषा लिखकर द्वंद्व और द्विगु समास के उदाहरण दीजिए।", "समास की परिभाषा लिखकर द्वंद्व और द्विगु समास के उदाहरण दीजिए।"), BiText("Joining two or more words into a concise word is Samas. Dvandva: माता-पिता. Dvigu: चौराहा (चार राहों का समूह).", "दो या अधिक शब्दों के मेल से नया संक्षिप्त शब्द बनाना समास है। द्वंद्व: माता-पिता, दिन-रात। द्विगु: चौराहा, पंचवटी।")),
                PaperQuestion(3, 4, BiText("रस के चार अंग लिखिए तथा वीर रस का एक उदाहरण दीजिए।", "रस के चार अंग लिखिए तथा वीर रस का एक उदाहरण दीजिए।"), BiText("Four limbs: स्थायी भाव, विभाव, अनुभाव, संचारी भाव. Vir Ras example: 'बुंदेले हरबोलों के मुँह हमने सुनी कहानी थी, खूब लड़ी मर्दानी वह तो झाँसी वाली रानी थी।'", "रस के 4 अंग: स्थायी भाव, विभाव, अनुभाव, संचारी भाव। वीर रस (उत्साह): 'बुंदेले हरबोलों के मुँह हमने सुनी कहानी थी, खूब लड़ी मर्दानी वह तो झाँसी वाली रानी थी।'"))
            )
        ),
        PreviousYearPaper(
            id = "pyq_mp10_eng_2024",
            track = MainTrack.MP_BOARD,
            categoryLabel = BiText("MP Board 10th", "एमपी बोर्ड 10वीं"),
            classLevel = 10,
            govtCategory = null,
            year = 2024,
            durationMinutes = 180,
            totalMarks = 75,
            title = BiText("MP Board Class 10 English (Solved PYQ)", "एमपी बोर्ड कक्षा 10 अंग्रेज़ी (हल प्रश्नपत्र)"),
            questions = listOf(
                PaperQuestion(1, 2, BiText("What made Lencho angry when he counted the money in the envelope?", "लिफाफे में पैसे गिनकर लेंचो क्यों नाराज़ हो गया?"), BiText("Lencho had asked God for 100 pesos but received only 70 pesos. He believed God never makes a mistake, so the post office staff must have stolen 30 pesos.", "लेंचो ने ईश्वर से 100 पेसो माँगे थे पर केवल 70 पेसो मिले। उसने सोचा कि डाकघर कर्मचारियों ने बाकी 30 पेसो चुरा लिए हैं।")),
                PaperQuestion(2, 2, BiText("Do as directed: (a) He writes a letter. (Change to Passive)  (b) He is too weak to walk. (Use 'so...that')", "निर्देशानुसार बदलें: (a) He writes a letter. (Passive)  (b) He is too weak to walk. ('so...that')"), BiText("(a) A letter is written by him.  (b) He is so weak that he cannot walk.", "(a) A letter is written by him.  (b) He is so weak that he cannot walk.")),
                PaperQuestion(3, 3, BiText("According to Nelson Mandela, what are the 'twin obligations' of every man?", "नेल्सन मंडेला के अनुसार प्रत्येक व्यक्ति के 'दोहरे कर्तव्य' क्या हैं?"), BiText("First obligation is to his family, parents, wife, and children. Second obligation is to his people, community, and country.", "पहला कर्तव्य अपने परिवार, माता-पिता, पत्नी और बच्चों के प्रति है। दूसरा कर्तव्य अपने समाज, समुदाय और देश के प्रति है।"))
            )
        ),
        PreviousYearPaper(
            id = "pyq_mp10_san_2023",
            track = MainTrack.MP_BOARD,
            categoryLabel = BiText("MP Board 10th", "एमपी बोर्ड 10वीं"),
            classLevel = 10,
            govtCategory = null,
            year = 2023,
            durationMinutes = 180,
            totalMarks = 75,
            title = BiText("MP Board Class 10 Sanskrit (Solved PYQ)", "एमपी बोर्ड कक्षा 10 संस्कृत (हल प्रश्नपत्र)"),
            questions = listOf(
                PaperQuestion(1, 2, BiText("एकपदेन उत्तरत: (क) अस्माकं पर्यावरणस्य किं दूषितम् अस्ति? (ख) बुद्धिमती कुत्र व्याघ्रं ददर्श?", "एकपदेन उत्तरत: (क) अस्माकं पर्यावरणस्य किं दूषितम् अस्ति? (ख) बुद्धिमती कुत्र व्याघ्रं ददर्श?"), BiText("(क) वायुमण्डलम् / जलम्।  (ख) गहनकानने (घने जंगल में)।", "(क) वायुमण्डलम् / जलम्।  (ख) गहनकानने (घने जंगल में)।")),
                PaperQuestion(2, 2, BiText("संधि-विच्छेदं कुरुत: प्रकृतिरेव, बुद्धिर्बलवती, सूर्योदयः।", "संधि-विच्छेदं कुरुत: प्रकृतिरेव, बुद्धिर्बलवती, सूर्योदयः।"), BiText("प्रकृतिः + एव (विसर्ग), बुद्धिः + बलवती (विसर्ग), सूर्य + उदयः (गुण स्वर संधि)।", "प्रकृतिः + एव (विसर्ग), बुद्धिः + बलवती (विसर्ग), सूर्य + उदयः (गुण स्वर संधि)।")),
                PaperQuestion(3, 4, BiText("स्वपाठ्यपुस्तकात् एकं सुभाषितं श्लोकं लिखत यः प्रश्नपत्रे न समागतः।", "स्वपाठ्यपुस्तकात् एकं सुभाषितं श्लोकं लिखत यः प्रश्नपत्रे न समागतः।"), BiText("आलस्यं हि मनुष्याणां शरीरस्थो महान् रिपुः। नास्त्युद्यमसमो बन्धुः कृत्वा यं नावसीदति॥", "आलस्यं हि मनुष्याणां शरीरस्थो महान् रिपुः। नास्त्युद्यमसमो बन्धुः कृत्वा यं नावसीदति॥"))
            )
        ),
        PreviousYearPaper(
            id = "pyq_mp10_math_2024",
            track = MainTrack.MP_BOARD,
            categoryLabel = BiText("MP Board 10th", "एमपी बोर्ड 10वीं"),
            classLevel = 10,
            govtCategory = null,
            year = 2024,
            durationMinutes = 180,
            totalMarks = 75,
            title = BiText("MP Board Class 10 Mathematics (2024 Solved)", "एमपी बोर्ड कक्षा 10 गणित (2024 हल पेपर)"),
            questions = listOf(
                PaperQuestion(1, 2, BiText("Find the zeroes of quadratic polynomial x² - 3.", "द्विघात बहुपद x² - 3 के शून्यक ज्ञात कीजिए।"), BiText("x² - 3 = 0 → x² = 3 → x = +√3 and x = -√3.", "x² - 3 = 0 → x² = 3 → शून्यक: +√3 और -√3।")),
                PaperQuestion(2, 3, BiText("Find the distance between points A(2, 3) and B(4, 1).", "बिंदु A(2, 3) और B(4, 1) के बीच की दूरी ज्ञात कीजिए।"), BiText("AB = √[(4-2)² + (1-3)²] = √(4 + 4) = √8 = 2√2 units.", "AB = √[(4-2)² + (1-3)²] = √(4 + 4) = √8 = 2√2 मात्रक।")),
                PaperQuestion(3, 3, BiText("If sin A = 3/5, calculate cos A and tan A.", "यदि sin A = 3/5 हो, तो cos A और tan A का मान ज्ञात कीजिए।"), BiText("Base = √(5² - 3²) = √16 = 4. Thus cos A = 4/5 and tan A = 3/4.", "आधार = √(5² - 3²) = 4। अतः cos A = 4/5 तथा tan A = 3/4।"))
            )
        )
    )

    val quizQuestions: List<QuizQuestion> = listOf(
        // --- Mathematics (5) ---
        QuizQuestion(
            id = "q_c10_math_1", track = MainTrack.SCHOOL, filter = QuizFilter.SCHOOL,
            subject = BiText("Class 10 Math", "कक्षा 10 गणित"),
            prompt = BiText("If HCF(a, b) = 9 and a×b = 306×657, what is LCM(306, 657)?", "यदि HCF(306, 657) = 9 हो, तो LCM(306, 657) क्या होगा?"),
            options = listOf(BiText("22338", "22338"), BiText("22348", "22348"), BiText("23338", "23338"), BiText("21338", "21338")),
            correctIndex = 0,
            explanation = BiText("LCM = (306 × 657) / 9 = 34 × 657 = 22338.", "LCM = (306 × 657) / 9 = 34 × 657 = 22338।")
        ),
        QuizQuestion(
            id = "q_c10_math_2", track = MainTrack.MP_BOARD, filter = QuizFilter.MP_BOARD,
            subject = BiText("Class 10 Math", "कक्षा 10 गणित"),
            prompt = BiText("The sum of zeroes of polynomial x² - 7x + 12 is:", "बहुपद x² - 7x + 12 के शून्यकों का योग है:"),
            options = listOf(BiText("-7", "-7"), BiText("7", "7"), BiText("12", "12"), BiText("-12", "-12")),
            correctIndex = 1,
            explanation = BiText("Sum α + β = -b/a = -(-7)/1 = 7.", "शून्यकों का योग α + β = -b/a = -(-7)/1 = 7।")
        ),
        QuizQuestion(
            id = "q_c10_math_3", track = MainTrack.SCHOOL, filter = QuizFilter.SCHOOL,
            subject = BiText("Class 10 Math", "कक्षा 10 गणित"),
            prompt = BiText("What is the distance of point (3, 4) from the origin (0, 0)?", "मूल बिंदु (0, 0) से बिंदु (3, 4) की दूरी है:"),
            options = listOf(BiText("7 units", "7 मात्रक"), BiText("5 units", "5 मात्रक"), BiText("1 unit", "1 मात्रक"), BiText("√7 units", "√7 मात्रक")),
            correctIndex = 1,
            explanation = BiText("d = √(3² + 4²) = √(9 + 16) = √25 = 5 units.", "d = √(3² + 4²) = √25 = 5 मात्रक।")
        ),
        QuizQuestion(
            id = "q_c10_math_4", track = MainTrack.MP_BOARD, filter = QuizFilter.MP_BOARD,
            subject = BiText("Class 10 Math", "कक्षा 10 गणित"),
            prompt = BiText("The value of 1 + tan²θ is equal to:", "1 + tan²θ का मान बराबर होता है:"),
            options = listOf(BiText("cosec²θ", "cosec²θ"), BiText("sec²θ", "sec²θ"), BiText("cot²θ", "cot²θ"), BiText("sin²θ", "sin²θ")),
            correctIndex = 1,
            explanation = BiText("Core trigonometric identity: 1 + tan²θ = sec²θ.", "प्रमुख त्रिकोणमितीय सर्वसमिका: 1 + tan²θ = sec²θ।")
        ),
        QuizQuestion(
            id = "q_c10_math_5", track = MainTrack.MP_BOARD, filter = QuizFilter.MP_BOARD,
            subject = BiText("Class 10 Math", "कक्षा 10 गणित"),
            prompt = BiText("What is the value of sin 30° + cos 60°?", "sin 30° + cos 60° का मान कितना है?"),
            options = listOf(BiText("0", "0"), BiText("1/2", "1/2"), BiText("1", "1"), BiText("√3", "√3")),
            correctIndex = 2,
            explanation = BiText("sin 30° = 1/2 and cos 60° = 1/2, so 1/2 + 1/2 = 1.", "sin 30° = 1/2 तथा cos 60° = 1/2, अतः योग = 1।")
        ),

        // --- Science (5) ---
        QuizQuestion(
            id = "q_c10_sci_1", track = MainTrack.SCHOOL, filter = QuizFilter.SCHOOL,
            subject = BiText("Class 10 Science", "कक्षा 10 विज्ञान"),
            prompt = BiText("What is the chemical formula of Plaster of Paris?", "प्लास्टर ऑफ पेरिस का रासायनिक सूत्र क्या है?"),
            options = listOf(BiText("CaSO₄·2H₂O", "CaSO₄·2H₂O"), BiText("CaSO₄·½H₂O", "CaSO₄·½H₂O"), BiText("CaOCl₂", "CaOCl₂"), BiText("NaHCO₃", "NaHCO₃")),
            correctIndex = 1,
            explanation = BiText("Plaster of Paris is calcium sulphate hemihydrate: CaSO₄·½H₂O.", "POP कैल्सियम सल्फेट हेमीहाइड्रेट (CaSO₄·½H₂O) है।")
        ),
        QuizQuestion(
            id = "q_c10_sci_2", track = MainTrack.MP_BOARD, filter = QuizFilter.MP_BOARD,
            subject = BiText("Class 10 Science", "कक्षा 10 विज्ञान"),
            prompt = BiText("What is the pH value of a neutral aqueous solution at 25°C?", "उदासीन विलयन का pH मान कितना होता है?"),
            options = listOf(BiText("0", "0"), BiText("5.5", "5.5"), BiText("7", "7"), BiText("14", "14")),
            correctIndex = 2,
            explanation = BiText("pH < 7 is acidic, pH = 7 is neutral, and pH > 7 is basic.", "pH = 7 उदासीन, < 7 अम्लीय तथा > 7 क्षारीय होता है।")
        ),
        QuizQuestion(
            id = "q_c10_sci_3", track = MainTrack.SCHOOL, filter = QuizFilter.SCHOOL,
            subject = BiText("Class 10 Science", "कक्षा 10 विज्ञान"),
            prompt = BiText("Which tissue transports water and minerals in plants?", "पौधों में जल एवं खनिज का वहन कौन सा ऊतक करता है?"),
            options = listOf(BiText("Phloem", "फ्लोएम"), BiText("Xylem", "जाइलम"), BiText("Epidermis", "एपिडर्मिस"), BiText("Stomata", "रंध्र")),
            correctIndex = 1,
            explanation = BiText("Xylem transports water & minerals; phloem transports food.", "जाइलम जल व खनिज तथा फ्लोएम भोजन का परिवहन करता है।")
        ),
        QuizQuestion(
            id = "q_c10_sci_4", track = MainTrack.MP_BOARD, filter = QuizFilter.MP_BOARD,
            subject = BiText("Class 10 Science", "कक्षा 10 विज्ञान"),
            prompt = BiText("Which mirror is used as a rear-view mirror in vehicles?", "वाहनों के पश्च-दृश्य दर्पण में किस दर्पण का उपयोग होता है?"),
            options = listOf(BiText("Concave mirror", "अवतल दर्पण"), BiText("Convex mirror", "उत्तल दर्पण"), BiText("Plane mirror", "समतल दर्पण"), BiText("Cylindrical mirror", "बेलनाकार दर्पण")),
            correctIndex = 1,
            explanation = BiText("Convex mirrors always give an erect image and a wider field of view.", "उत्तल दर्पण सदैव सीधा प्रतिबिंब व विस्तृत दृष्टि क्षेत्र देता है।")
        ),
        QuizQuestion(
            id = "q_c10_sci_5", track = MainTrack.SCHOOL, filter = QuizFilter.SCHOOL,
            subject = BiText("Class 10 Science", "कक्षा 10 विज्ञान"),
            prompt = BiText("Respiration is classified as which type of chemical reaction?", "श्वसन किस प्रकार की रासायनिक अभिक्रिया है?"),
            options = listOf(BiText("Endothermic", "ऊष्माशोषी"), BiText("Exothermic", "ऊष्माक्षेपी"), BiText("Decomposition", "वियोजन"), BiText("Displacement", "विस्थापन")),
            correctIndex = 1,
            explanation = BiText("Glucose breaks down releasing energy (ATP), making respiration exothermic.", "ग्लूकोज के टूटने से ऊर्जा मुक्त होती है, अतः यह ऊष्माक्षेपी है।")
        ),

        // --- Social Science (5) ---
        QuizQuestion(
            id = "q_c10_sst_1", track = MainTrack.MP_BOARD, filter = QuizFilter.MP_BOARD,
            subject = BiText("Class 10 Social Science", "कक्षा 10 सा. विज्ञान"),
            prompt = BiText("In which year did the Jallianwala Bagh massacre take place?", "जलियांवाला बाग हत्याकांड किस वर्ष हुआ था?"),
            options = listOf(BiText("1917", "1917"), BiText("1919", "1919"), BiText("1922", "1922"), BiText("1930", "1930")),
            correctIndex = 1,
            explanation = BiText("It happened on 13 April 1919 in Amritsar during Baisakhi.", "यह 13 अप्रैल 1919 को अमृतसर में वैशाखी के दिन हुआ था।")
        ),
        QuizQuestion(
            id = "q_c10_sst_2", track = MainTrack.SCHOOL, filter = QuizFilter.SCHOOL,
            subject = BiText("Class 10 Social Science", "कक्षा 10 सा. विज्ञान"),
            prompt = BiText("Which soil is best suited for cotton cultivation in India?", "भारत में कपास की खेती के लिए कौन सी मिट्टी सर्वाधिक उपयुक्त है?"),
            options = listOf(BiText("Red soil", "लाल मिट्टी"), BiText("Black (Regur) soil", "काली (रेगुर) मिट्टी"), BiText("Desert soil", "मरुस्थलीय मिट्टी"), BiText("Laterite soil", "लेटराइट मिट्टी")),
            correctIndex = 1,
            explanation = BiText("Black soil retains moisture well and is ideal for growing cotton.", "काली मिट्टी में नमी धारण करने की उच्च क्षमता होती है।")
        ),
        QuizQuestion(
            id = "q_c10_sst_3", track = MainTrack.MP_BOARD, filter = QuizFilter.MP_BOARD,
            subject = BiText("Class 10 Social Science", "कक्षा 10 सा. विज्ञान"),
            prompt = BiText("Which organization publishes the Human Development Report (HDI)?", "मानव विकास रिपोर्ट (HDI) कौन सा संस्थान जारी करता है?"),
            options = listOf(BiText("World Bank", "विश्व बैंक"), BiText("UNDP", "UNDP"), BiText("IMF", "IMF"), BiText("WHO", "WHO")),
            correctIndex = 1,
            explanation = BiText("UNDP measures development using health, education, and income.", "UNDP स्वास्थ्य, शिक्षा और आय के आधार पर HDI जारी करता है।")
        ),
        QuizQuestion(
            id = "q_c10_sst_4", track = MainTrack.SCHOOL, filter = QuizFilter.SCHOOL,
            subject = BiText("Class 10 Social Science", "कक्षा 10 सा. विज्ञान"),
            prompt = BiText("In Belgium, which community makes up around 59% in the Flemish region?", "बेल्जियम के फ्लेमिश क्षेत्र में लगभग 59% कौन सी भाषा बोलते हैं?"),
            options = listOf(BiText("French", "फ्रेंच"), BiText("Dutch", "डच"), BiText("German", "जर्मन"), BiText("English", "अंग्रेज़ी")),
            correctIndex = 1,
            explanation = BiText("59% speak Dutch in Flemish region; 40% speak French in Wallonia.", "59% लोग डच और 40% लोग फ्रेंच बोलते हैं।")
        ),
        QuizQuestion(
            id = "q_c10_sst_5", track = MainTrack.MP_BOARD, filter = QuizFilter.MP_BOARD,
            subject = BiText("Class 10 Social Science", "कक्षा 10 सा. विज्ञान"),
            prompt = BiText("When did Mahatma Gandhi launch the historic Dandi March?", "महात्मा गांधी ने ऐतिहासिक दांडी मार्च कब शुरू किया था?"),
            options = listOf(BiText("12 March 1930", "12 मार्च 1930"), BiText("26 January 1930", "26 जनवरी 1930"), BiText("15 August 1942", "15 अगस्त 1942"), BiText("5 February 1922", "5 फरवरी 1922")),
            correctIndex = 0,
            explanation = BiText("Gandhiji started the Salt March from Sabarmati Ashram on 12 March 1930.", "गांधीजी ने 12 मार्च 1930 को साबरमती आश्रम से दांडी यात्रा शुरू की थी।")
        ),

        // --- Hindi (5) ---
        QuizQuestion(
            id = "q_c10_hin_1", track = MainTrack.MP_BOARD, filter = QuizFilter.MP_BOARD,
            subject = BiText("Class 10 Hindi", "कक्षा 10 हिंदी"),
            prompt = BiText("'सूरदास के पद' किस भाषा में लिखे गए हैं?", "'सूरदास के पद' किस भाषा में लिखे गए हैं?"),
            options = listOf(BiText("अवधी", "अवधी"), BiText("ब्रजभाषा", "ब्रजभाषा"), BiText("खड़ी बोली", "खड़ी बोली"), BiText("मैथिली", "मैथिली")),
            correctIndex = 1,
            explanation = BiText("Surdas composed Sur Sagar's Bhramargeet verses in sweet Braj Bhasha.", "सूरदास ने सूरसागर के पद मधुर ब्रजभाषा में रचे हैं।")
        ),
        QuizQuestion(
            id = "q_c10_hin_2", track = MainTrack.SCHOOL, filter = QuizFilter.SCHOOL,
            subject = BiText("Class 10 Hindi", "कक्षा 10 हिंदी"),
            prompt = BiText("'राम-लक्ष्मण-परशुराम संवाद' किस ग्रंथ से लिया गया है?", "'राम-लक्ष्मण-परशुराम संवाद' किस ग्रंथ से लिया गया है?"),
            options = listOf(BiText("गीतावली", "गीतावली"), BiText("रामचरितमानस", "रामचरितमानस"), BiText("कवितावली", "कवितावली"), BiText("सूरसागर", "सूरसागर")),
            correctIndex = 1,
            explanation = BiText("This excerpt is taken from Bal Kand of Tulsidas's Ramcharitmanas.", "यह अंश तुलसीदास कृत रामचरितमानस के बालकांड से लिया गया है।")
        ),
        QuizQuestion(
            id = "q_c10_hin_3", track = MainTrack.MP_BOARD, filter = QuizFilter.MP_BOARD,
            subject = BiText("Class 10 Hindi", "कक्षा 10 हिंदी"),
            prompt = BiText("वीर रस का स्थायी भाव क्या होता है?", "वीर रस का स्थायी भाव क्या होता है?"),
            options = listOf(BiText("रति", "रति"), BiText("उत्साह", "उत्साह"), BiText("शोक", "शोक"), BiText("क्रोध", "क्रोध")),
            correctIndex = 1,
            explanation = BiText("The Sthayi Bhav of Vir Ras is Utsah (enthusiasm/courage).", "वीर रस का स्थायी भाव उत्साह होता है।")
        ),
        QuizQuestion(
            id = "q_c10_hin_4", track = MainTrack.SCHOOL, filter = QuizFilter.SCHOOL,
            subject = BiText("Class 10 Hindi", "कक्षा 10 हिंदी"),
            prompt = BiText("'चौराहा' शब्द में कौन सा समास है?", "'चौराहा' शब्द में कौन सा समास है?"),
            options = listOf(BiText("द्वंद्व समास", "द्वंद्व समास"), BiText("द्विगु समास", "द्विगु समास"), BiText("तत्पुरुष समास", "तत्पुरुष समास"), BiText("अव्ययीभाव समास", "अव्ययीभाव समास")),
            correctIndex = 1,
            explanation = BiText("When the first word indicates a number (चार राहें), it is Dvigu Samas.", "जहाँ प्रथम पद संख्यावाची हो, वहाँ द्विगु समास होता है।")
        ),
        QuizQuestion(
            id = "q_c10_hin_5", track = MainTrack.MP_BOARD, filter = QuizFilter.MP_BOARD,
            subject = BiText("Class 10 Hindi", "कक्षा 10 हिंदी"),
            prompt = BiText("'नेताजी का चश्मा' पाठ के लेखक कौन हैं?", "'नेताजी का चश्मा' पाठ के लेखक कौन हैं?"),
            options = listOf(BiText("रामवृक्ष बेनीपुरी", "रामवृक्ष बेनीपुरी"), BiText("स्वयं प्रकाश", "स्वयं प्रकाश"), BiText("यशपाल", "यशपाल"), BiText("मन्नू भंडारी", "मन्नू भंडारी")),
            correctIndex = 1,
            explanation = BiText("Netaji Ka Chashma was authored by Swayam Prakash.", "'नेताजी का चश्मा' कहानी के लेखक स्वयं प्रकाश हैं।")
        ),

        // --- English (5) ---
        QuizQuestion(
            id = "q_c10_eng_1", track = MainTrack.SCHOOL, filter = QuizFilter.SCHOOL,
            subject = BiText("Class 10 English", "कक्षा 10 अंग्रेज़ी"),
            prompt = BiText("How many pesos did Lencho ask God for in his first letter?", "लेंचो ने अपने पहले पत्र में ईश्वर से कितने पेसो माँगे थे?"),
            options = listOf(BiText("70 pesos", "70 पेसो"), BiText("100 pesos", "100 पेसो"), BiText("30 pesos", "30 पेसो"), BiText("50 pesos", "50 पेसो")),
            correctIndex = 1,
            explanation = BiText("Lencho requested 100 pesos to sow his field again and survive until harvest.", "लेंचो ने नई फसल बोने के लिए 100 पेसो माँगे थे।")
        ),
        QuizQuestion(
            id = "q_c10_eng_2", track = MainTrack.MP_BOARD, filter = QuizFilter.MP_BOARD,
            subject = BiText("Class 10 English", "कक्षा 10 अंग्रेज़ी"),
            prompt = BiText("According to Nelson Mandela, courage means:", "नेल्सन मंडेला के अनुसार साहस का अर्थ है:"),
            options = listOf(BiText("Absence of fear", "भय का न होना"), BiText("Triumph over fear", "भय पर विजय"), BiText("Running from danger", "खतरे से भागना"), BiText("Holding weapons", "हथियार रखना")),
            correctIndex = 1,
            explanation = BiText("Mandela famously stated courage is not the absence of fear, but the triumph over it.", "मंडेला ने कहा: साहस भय की अनुपस्थिति नहीं, बल्कि भय पर विजय है।")
        ),
        QuizQuestion(
            id = "q_c10_eng_3", track = MainTrack.SCHOOL, filter = QuizFilter.SCHOOL,
            subject = BiText("Class 10 English", "कक्षा 10 अंग्रेज़ी"),
            prompt = BiText("Choose the correct Passive Voice of: 'She sings a song.'", "'She sings a song.' का सही Passive Voice चुनें:"),
            options = listOf(BiText("A song was sung by her.", "A song was sung by her."), BiText("A song is sung by her.", "A song is sung by her."), BiText("A song is singing by her.", "A song is singing by her."), BiText("A song sung by her.", "A song sung by her.")),
            correctIndex = 1,
            explanation = BiText("Simple Present Passive uses: is/am/are + V3 + by agent.", "Simple Present Passive: Object + is/am/are + V3 + by + Subject।")
        ),
        QuizQuestion(
            id = "q_c10_eng_4", track = MainTrack.MP_BOARD, filter = QuizFilter.MP_BOARD,
            subject = BiText("Class 10 English", "कक्षा 10 अंग्रेज़ी"),
            prompt = BiText("He has been studying here ___ 2021. (Choose correct preposition)", "He has been studying here ___ 2021. (सही विकल्प चुनें)"),
            options = listOf(BiText("for", "for"), BiText("since", "since"), BiText("from", "from"), BiText("by", "by")),
            correctIndex = 1,
            explanation = BiText("Use 'since' for a specific starting point in time (2021).", "निश्चित प्रारंभिक समय (2021) के लिए 'since' का प्रयोग होता है।")
        ),
        QuizQuestion(
            id = "q_c10_eng_5", track = MainTrack.SCHOOL, filter = QuizFilter.SCHOOL,
            subject = BiText("Class 10 English", "कक्षा 10 अंग्रेज़ी"),
            prompt = BiText("What motivated the young seagull to make his first flight?", "छोटे सीगल को उसकी पहली उड़ान के लिए किस चीज़ ने प्रेरित किया?"),
            options = listOf(BiText("A loud storm", "तेज़ तूफान"), BiText("Extreme hunger & sight of fish", "तेज़ भूख और मछली"), BiText("A hunter", "एक शिकारी"), BiText("His friends", "उसके मित्र")),
            correctIndex = 1,
            explanation = BiText("Driven mad by hunger, he dived at the piece of fish held by his mother.", "तेज़ भूख से व्याकुल होकर वह अपनी माँ की चोंच में मछली की ओर झपटा।")
        ),

        // --- Sanskrit (5) ---
        QuizQuestion(
            id = "q_c10_san_1", track = MainTrack.MP_BOARD, filter = QuizFilter.MP_BOARD,
            subject = BiText("Class 10 Sanskrit", "कक्षा 10 संस्कृत"),
            prompt = BiText("'प्रकृतिरेव' पदस्य संधि-विच्छेदः अस्ति:", "'प्रकृतिरेव' पद का संधि-विच्छेद है:"),
            options = listOf(BiText("प्रकृति + रेव", "प्रकृति + रेव"), BiText("प्रकृतिः + एव", "प्रकृतिः + एव"), BiText("प्रकृ + तिरैव", "प्रकृ + तिरैव"), BiText("प्रकृतिर् + वे", "प्रकृतिर् + वे")),
            correctIndex = 1,
            explanation = BiText("प्रकृतिः + एव = प्रकृतिरेव (विसर्ग ऋत्व संधि).", "प्रकृतिः + एव = प्रकृतिरेव (विसर्ग संधि)।")
        ),
        QuizQuestion(
            id = "q_c10_san_2", track = MainTrack.SCHOOL, filter = QuizFilter.SCHOOL,
            subject = BiText("Class 10 Sanskrit", "कक्षा 10 संस्कृत"),
            prompt = BiText("मनुष्याणां शरीरस्थः महान् रिपुः कः?", "मनुष्यों के शरीर में स्थित सबसे बड़ा शत्रु कौन है?"),
            options = listOf(BiText("उद्यमः", "उद्यमः"), BiText("आलस्यम्", "आलस्यम्"), BiText("विद्या", "विद्या"), BiText("क्षमा", "क्षमा")),
            correctIndex = 1,
            explanation = BiText("From Subhashitani: आलस्यं हि मनुष्याणां शरीरस्थो महान् रिपुः।", "सुभाषितानि के अनुसार आलस्य ही सबसे बड़ा शत्रु है।")
        ),
        QuizQuestion(
            id = "q_c10_san_3", track = MainTrack.MP_BOARD, filter = QuizFilter.MP_BOARD,
            subject = BiText("Class 10 Sanskrit", "कक्षा 10 संस्कृत"),
            prompt = BiText("'पठित्वा' इत्यस्मिन् पदे कः प्रत्ययः अस्ति?", "'पठित्वा' पद में कौन सा प्रत्यय है?"),
            options = listOf(BiText("तुमुन्", "तुमुन्"), BiText("क्त्वा", "क्त्वा"), BiText("ल्यप्", "ल्यप्"), BiText("क्त", "क्त")),
            correctIndex = 1,
            explanation = BiText("पठ् + क्त्वा = पठित्वा (having read).", "पठ् + क्त्वा = पठित्वा (पढ़कर)।")
        ),
        QuizQuestion(
            id = "q_c10_san_4", track = MainTrack.SCHOOL, filter = QuizFilter.SCHOOL,
            subject = BiText("Class 10 Sanskrit", "कक्षा 10 संस्कृत"),
            prompt = BiText("'बुद्धिर्बलवती सदा' कथा कस्मात् ग्रन्थात् संगृहीता?", "'बुद्धिर्बलवती सदा' कथा किस ग्रंथ से ली गई है?"),
            options = listOf(BiText("हितोपदेशात्", "हितोपदेशात्"), BiText("शुकसप्ततेः", "शुकसप्ततेः"), BiText("पञ्चतन्त्रात्", "पञ्चतन्त्रात्"), BiText("रामायणात्", "रामायणात्")),
            correctIndex = 1,
            explanation = BiText("This story is adapted from Shukasaptati.", "यह कथा प्रसिद्ध ग्रंथ 'शुकसप्तति' से ली गई है।")
        ),
        QuizQuestion(
            id = "q_c10_san_5", track = MainTrack.MP_BOARD, filter = QuizFilter.MP_BOARD,
            subject = BiText("Class 10 Sanskrit", "कक्षा 10 संस्कृत"),
            prompt = BiText("'सलिलम्' इत्यस्य पर्यायपदं किम्?", "'सलिलम्' का पर्यायवाची शब्द क्या है?"),
            options = listOf(BiText("अग्निः", "अग्निः"), BiText("जलम्", "जलम्"), BiText("वायुः", "वायुः"), BiText("वृक्षः", "वृक्षः")),
            correctIndex = 1,
            explanation = BiText("सलिलम् means water (जलम् / नीरम्).", "सलिलम् का अर्थ जल (जलम् / नीरम्) होता है।")
        )
    )
}
