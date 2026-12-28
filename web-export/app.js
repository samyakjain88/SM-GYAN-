(() => {
  "use strict";

  const STORE_KEY = "sm_gyan_web_v2";
  const I18N = {
    EN: {
      tagline: "Learn Smart. Achieve More.",
      brandSub: "Learn Smart. Achieve More.",
      navHome: "Home",
      navLearn: "Subjects",
      navAi: "AI Teacher",
      navTests: "Tests",
      navProfile: "Profile",
      heroBadge: "Boards • Govt Exams",
      bannerGreeting: "Ready to learn with SM GYAN?",
      ctaAi: "✨ Ask AI Teacher",
      aiShowcaseTitle: "AI Teacher Studio",
      aiShowcaseDesc: "Ask any study question and get step-by-step explanations in Hindi & English.",
      aiChipAsk: "Ask Question",
      aiChipSteps: "Step-by-Step",
      aiChipPhoto: "Doubt Photo Tip",
      aiChipLang: "Hindi / English",
      continueHeading: "Continue Learning",
      dailyHeading: "Daily Learning",
      toolsHeading: "Premium Study Tools",
      viewAll: "All →",
      sectionsHeading: "Boards & Government Exams",
      tagSchool: "Classes 1–12",
      schoolTitle: "School Study",
      schoolSub: "Syllabus tracker, notes, formulas & bookmarks.",
      tagBoard: "MP Board Special",
      boardTitle: "Blueprint & Sample Papers",
      boardSub: "Sample question papers & chapter weightage overview.",
      tagSample: "11 Exam Hubs",
      govtTitle: "Government Exams",
      govtSub: "UPSC, MPPSC, SSC, Railway, Banking, Police, Army, Patwari, Group 2 & 4, Teaching & Other.",
      homeworkCta: "📘 Homework Help",
      referralTitle: "Invite Friends • Referral Code",
      referralSub: "Share your local SM GYAN study code and quiz score cards. No fake rankings — only your real XP & shares are tracked locally.",
      shareReferralBtn: "Share Invite Code",
      subjectsHeading: "Subject Library",
      learnTitle: "Subjects & Learn Hub",
      learnSub: "Syllabus tracker, sample notes, MP Board papers & Govt Exam guides",
      learnSyllabus: "Syllabus Tracker",
      learnNotes: "Chapter Notes",
      learnPapers: "Sample Papers & PDFs",
      learnGovt: "Govt Exams",
      aiTitle: "Gemini AI Teacher",
      aiSub: "Runs securely via /api/ai-tutor server proxy (Vercel / Netlify)",
      aiSafeBadge: "No API Key in Browser",
      sendBtn: "Send",
      testsQuiz: "Mock Tests & Quizzes",
      testsPlanner: "Smart Study Planner",
      timedMode: "Timed Mode",
      plannerAdd: "Add Study Slot",
      addBtn: "Add Task",
      profileTitle: "Student Profile",
      profileNote: "Local Guest Mode — progress is saved privately in this browser.",
      printBtn: "Print / Save Notes PDF",
      clearBtn: "Clear All Local Data",
      badgesTitle: "Badges & Milestones",
      planPreviewTitle: "Membership & Billing Preview",
      disabledBadge: "Disabled / Preview Only",
      planPreviewDesc: "No payments, subscriptions, or ads are active on this web app. All core study tools remain free until explicitly enabled by the owner.",
      missionHeading: "Today's Study Mission",
      myLibraryTitle: "My Learning Library",
      smartPathTitle: "Smart Learning Path",
      smartPathSub: "Soft-guided roadmap",
      learnRoadmap: "Smart Path",
      aiMemoryLabel: "Remember study sessions (opt-in)",
      clearMemory: "Clear Memory",
      autoRevPlanBtn: "✨ Build Pre-Exam Revision Plan",
      openLibraryBtn: "📚 Open My Learning Library"
    },
    HI: {
      tagline: "स्मार्ट सीखें। अधिक हासिल करें।",
      brandSub: "स्मार्ट सीखें। अधिक हासिल करें।",
      navHome: "होम",
      navLearn: "विषय",
      navAi: "AI गुरु",
      navTests: "टेस्ट",
      navProfile: "प्रोफ़ाइल",
      heroBadge: "बोर्ड • सरकारी परीक्षा",
      bannerGreeting: "SM GYAN के साथ पढ़ाई शुरू करें",
      ctaAi: "✨ AI गुरु से पूछें",
      aiShowcaseTitle: "AI गुरु स्टूडियो",
      aiShowcaseDesc: "कोई भी प्रश्न पूछें और हिंदी व अंग्रेज़ी में स्टेप-बाय-स्टेप समझें।",
      aiChipAsk: "प्रश्न पूछें",
      aiChipSteps: "स्टेप-बाय-स्टेप",
      aiChipPhoto: "फ़ोटो डाउट टिप",
      aiChipLang: "हिंदी / इंग्लिश",
      continueHeading: "पढ़ाई जारी रखें",
      dailyHeading: "दैनिक अभ्यास",
      toolsHeading: "प्रीमियम स्टडी टूल्स",
      viewAll: "सभी →",
      sectionsHeading: "बोर्ड व सरकारी परीक्षाएँ",
      tagSchool: "कक्षा 1–12",
      schoolTitle: "स्कूल अध्ययन",
      schoolSub: "सिलेबस ट्रैकर, नोट्स, सूत्र और बुकमार्क।",
      tagBoard: "एमपी बोर्ड विशेष",
      boardTitle: "ब्लूप्रिंट व सैंपल पेपर",
      boardSub: "सैंपल प्रश्नपत्र और अध्याय अंक भार विवरण।",
      tagSample: "11 परीक्षा केंद्र",
      govtTitle: "सरकारी परीक्षाएँ",
      govtSub: "UPSC, MPPSC, SSC, रेलवे, बैंकिंग, पुलिस, आर्मी, पटवारी, ग्रुप 2 व 4, टीचिंग व अन्य।",
      homeworkCta: "📘 होमवर्क सहायता",
      referralTitle: "दोस्तों को आमंत्रित करें • रेफ़रल कोड",
      referralSub: "अपना SM GYAN अध्ययन कोड और क्विज़ स्कोर कार्ड साझा करें। कोई नकली रैंकिंग नहीं — केवल आपका वास्तविक XP सहेजा जाता है।",
      shareReferralBtn: "कोड साझा करें",
      subjectsHeading: "विषय लाइब्रेरी",
      learnTitle: "विषय एवं अध्ययन केंद्र",
      learnSub: "सिलेबस ट्रैकर, सैंपल नोट्स, एमपी बोर्ड पेपर व सरकारी परीक्षा गाइड",
      learnSyllabus: "सिलेबस ट्रैकर",
      learnNotes: "अध्याय नोट्स",
      learnPapers: "सैंपल पेपर व PDF",
      learnGovt: "सरकारी परीक्षा",
      aiTitle: "Gemini AI गुरु",
      aiSub: "/api/ai-tutor सर्वर प्रॉक्सी से सुरक्षित संचालित (Vercel / Netlify)",
      aiSafeBadge: "ब्राउज़र में API कुंजी नहीं",
      sendBtn: "भेजें",
      testsQuiz: "मॉक टेस्ट व क्विज़",
      testsPlanner: "स्मार्ट स्टडी प्लानर",
      timedMode: "टाइम्ड मोड",
      plannerAdd: "अध्ययन समय जोड़ें",
      addBtn: "जोड़ें",
      profileTitle: "छात्र प्रोफ़ाइल",
      profileNote: "लोकल गेस्ट मोड — प्रगति सुरक्षित रूप से इस ब्राउज़र में सहेजी जाती है।",
      printBtn: "प्रिंट / PDF सहेजें",
      clearBtn: "सभी लोकल डेटा हटाएँ",
      badgesTitle: "बैज व उपलब्धियाँ",
      planPreviewTitle: "सदस्यता व बिलिंग प्रीव्यू",
      disabledBadge: "निष्क्रिय / केवल प्रीव्यू",
      planPreviewDesc: "इस वेब ऐप में कोई भुगतान, सब्सक्रिप्शन या विज्ञापन सक्रिय नहीं है। सभी अध्ययन सुविधाएँ निशुल्क हैं।",
      missionHeading: "आज का अध्ययन मिशन",
      myLibraryTitle: "मेरी लर्निंग लाइब्रेरी",
      smartPathTitle: "स्मार्ट लर्निंग पाथ",
      smartPathSub: "सुझावित अध्याय क्रम",
      learnRoadmap: "स्मार्ट पाथ",
      aiMemoryLabel: "पढ़ाई सत्र याद रखें (स्वैच्छिक)",
      clearMemory: "स्मृति साफ़ करें",
      autoRevPlanBtn: "✨ परीक्षा-पूर्व रिवीज़न प्लान बनाएँ",
      openLibraryBtn: "📚 मेरी लर्निंग लाइब्रेरी खोलें"
    }
  };

  const AI_MODES = [
    { id: "TEACH_ME", en: "Teach Me", hi: "मुझे सिखाएँ" },
    { id: "EXPLAIN_SIMPLY", en: "Explain Simply", hi: "सरल भाषा" },
    { id: "STEP_BY_STEP", en: "Solve Step by Step", hi: "चरण-दर-चरण" },
    { id: "EXAM_PREP", en: "Exam Preparation", hi: "परीक्षा तैयारी" },
    { id: "PRACTICE_WITH_ME", en: "Practice With Me", hi: "अभ्यास कराएँ" },
    { id: "QUICK_REVISION", en: "Quick Revision", hi: "त्वरित रिवीज़न" },
    { id: "ASK_FROM_PHOTO", en: "Ask From Photo", hi: "फ़ोटो से पूछें" }
  ];

  const GOVT_GUIDES = [
    { id: "UPSC", negMark: 0.33, name: { en: "UPSC Civil Services", hi: "UPSC सिविल सेवा" }, stages: { en: "Prelims → Mains → Interview", hi: "प्रारंभिक → मुख्य → साक्षात्कार" }, topics: { en: "Polity, History, Geography, Economy, Environment & CSAT", hi: "राजव्यवस्था, इतिहास, भूगोल, अर्थव्यवस्था व CSAT" } },
    { id: "MPPSC", negMark: 0.0, name: { en: "MPPSC State Services", hi: "MPPSC राज्य सेवा" }, stages: { en: "Prelims (GS + CSAT) → Mains → Interview", hi: "प्रारंभिक → मुख्य → साक्षात्कार" }, topics: { en: "MP History/Geography, Polity, Economy & ICT", hi: "म.प्र. इतिहास/भूगोल, राजव्यवस्था व सूचना प्रौद्योगिकी" } },
    { id: "SSC", negMark: 0.25, name: { en: "SSC (CGL / CHSL / GD)", hi: "SSC (CGL / CHSL / GD)" }, stages: { en: "Tier 1 CBT → Tier 2 CBT", hi: "टियर 1 CBT → टियर 2 CBT" }, topics: { en: "Quant, Reasoning, English, GK & Computer", hi: "गणित, तर्कशक्ति, अंग्रेज़ी, GK व कंप्यूटर" } },
    { id: "RAILWAY", negMark: 0.33, name: { en: "Railway (NTPC / Group D)", hi: "रेलवे (NTPC / ग्रुप D)" }, stages: { en: "CBT 1 → CBT 2 → Skill/PET", hi: "CBT 1 → CBT 2 → कौशल/PET" }, topics: { en: "Maths, General Intelligence, General Science & Current Affairs", hi: "गणित, तर्कशक्ति, विज्ञान व समसामयिकी" } },
    { id: "BANKING", negMark: 0.25, name: { en: "Banking (IBPS / SBI)", hi: "बैंकिंग (IBPS / SBI)" }, stages: { en: "Prelims → Mains → Interview", hi: "प्रारंभिक → मुख्य → साक्षात्कार" }, topics: { en: "Quant Aptitude, Reasoning, English & Banking Awareness", hi: "संख्यात्मक योग्यता, तर्कशक्ति, अंग्रेज़ी व बैंकिंग जागरूकता" } },
    { id: "POLICE", negMark: 0.0, name: { en: "MP Police Constable / SI", hi: "एमपी पुलिस आरक्षक / SI" }, stages: { en: "Written Exam → Physical Test", hi: "लिखित परीक्षा → शारीरिक दक्षता" }, topics: { en: "MP GK, Reasoning, Maths & General Science", hi: "म.प्र. GK, तर्कशक्ति, गणित व सामान्य विज्ञान" } },
    { id: "ARMY", negMark: 0.25, name: { en: "Indian Army (Agniveer / GD)", hi: "भारतीय सेना (अग्निवीर / GD)" }, stages: { en: "Online CEE → Physical Rally → Medical", hi: "ऑनलाइन CEE → शारीरिक रैली → मेडिकल" }, topics: { en: "General Knowledge, General Science, Maths & Logical Reasoning", hi: "सामान्य ज्ञान, विज्ञान, गणित व तर्कशक्ति" } },
    { id: "PATWARI", negMark: 0.0, name: { en: "MP Patwari", hi: "एमपी पटवारी" }, stages: { en: "Online Written CBT", hi: "ऑनलाइन लिखित परीक्षा" }, topics: { en: "Hindi, English, Maths, Computer, Science & Management", hi: "हिंदी, अंग्रेज़ी, गणित, कंप्यूटर व प्रबंधन" } },
    { id: "MP_GROUP_2_4", negMark: 0.0, name: { en: "MP Group 2 & Group 4", hi: "एमपी ग्रुप 2 व ग्रुप 4" }, stages: { en: "Online CBT → Document Verification", hi: "ऑनलाइन CBT → दस्तावेज़ सत्यापन" }, topics: { en: "General Hindi, English, Maths, Computer, Science & MP GK", hi: "हिंदी, अंग्रेज़ी, गणित, कंप्यूटर, विज्ञान व म.प्र. GK" } },
    { id: "TEACHING", negMark: 0.0, name: { en: "Teaching Exams (CTET / MPTET)", hi: "शिक्षक परीक्षाएँ (CTET / MPTET)" }, stages: { en: "Eligibility Test (Paper 1 / 2)", hi: "पात्रता परीक्षा (पेपर 1 / 2)" }, topics: { en: "Child Development & Pedagogy, Languages, Maths & EVS", hi: "बाल विकास, शिक्षाशास्त्र, भाषा, गणित व पर्यावरण" } },
    { id: "OTHER", negMark: 0.25, name: { en: "Other State Exams (CPCT, Forest Guard)", hi: "अन्य परीक्षाएँ (CPCT, वन रक्षक)" }, stages: { en: "Written / Skill Test (Verify Official Notice)", hi: "लिखित / कौशल परीक्षा (आधिकारिक सूचना जाँचें)" }, topics: { en: "Hindi, English, Computer, GK & Aptitude", hi: "हिंदी, अंग्रेज़ी, कंप्यूटर, GK व गणित" } }
  ];

  const DAYS = ["Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"];

  const defaultState = () => ({
    lang: "EN",
    theme: "light",
    completedIds: [],
    bookmarkedIds: [],
    xp: 0,
    streak: 0,
    bestAccuracy: 0,
    lastQuizDate: "",
    weakTopics: {},
    wrongIds: [],
    plannerSlots: [],
    chatHistory: [],
    lastStudiedChapterId: "",
    aiMemoryEnabled: false,
    aiMemorySummary: "",
    learningLevel: "AUTO",
    missionDateKey: "",
    missionChapterRevised: false,
    missionWeakPracticed: false,
    savedAiAnswers: [],
    savedNotes: [],
    quizAttempts: [],
    dailyDigest: null,
    referralCode: "",
    sharedResultsCount: 0
  });

  function loadState() {
    try {
      const raw = localStorage.getItem(STORE_KEY);
      if (!raw) return defaultState();
      return Object.assign(defaultState(), JSON.parse(raw));
    } catch {
      return defaultState();
    }
  }

  function saveState() {
    try {
      localStorage.setItem(STORE_KEY, JSON.stringify(state));
    } catch {}
  }

  let state = loadState();
  let notesData = { meta: { subjects: [] }, blueprints: [], chapters: [] };
  let quizData = { questions: [] };
  let pyqData = { papers: [] };

  let activeNoteSubject = "ALL";
  let activeQuizSubject = "ALL";
  let activeAiMode = "STEP_BY_STEP";
  let activeLibraryTab = "SAVED_AI";
  let quizSession = null;
  let timerHandle = null;
  let currentModalChapter = null;
  let aiLoading = false;
  let lastAiPrompt = "";
  let activeDigestTab = "AFFAIRS";
  let digestLoading = false;
  let digestError = "";
  let activeNegativeMark = 0;

  const $ = (id) => document.getElementById(id);
  const bi = (obj) => (obj ? (state.lang === "HI" ? obj.hi || obj.en : obj.en || obj.hi) : "");
  const tr = (en, hi) => (state.lang === "HI" ? hi : en);

  function el(tag, attrs = {}, text = "") {
    const node = document.createElement(tag);
    Object.entries(attrs).forEach(([k, v]) => {
      if (k === "class") node.className = v;
      else if (k === "style") node.setAttribute("style", v);
      else node.setAttribute(k, v);
    });
    if (text) node.textContent = text;
    return node;
  }

  function addXp(points) {
    state.xp = Math.max(0, (state.xp || 0) + points);
    saveState();
    renderStats();
    renderProfile();
  }

  function applyTheme() {
    document.documentElement.setAttribute("data-theme", state.theme);
    $("themeToggle").textContent = state.theme === "dark" ? "☀️" : "🌙";
  }

  function applyLanguage() {
    const dict = I18N[state.lang] || I18N.EN;
    document.querySelectorAll("[data-i18n]").forEach((node) => {
      const k = node.getAttribute("data-i18n");
      if (dict[k]) node.textContent = dict[k];
    });
    document.querySelectorAll(".lang-opt").forEach((n) => {
      n.classList.toggle("active", n.getAttribute("data-lang") === state.lang);
    });
    $("globalSearch").placeholder = tr("Search chapters, subjects, notes, exams...", "अध्याय, विषय, नोट्स या परीक्षा खोजें...");
    $("aiInput").placeholder = tr("Ask a question in Hindi or English...", "हिंदी या अंग्रेज़ी में प्रश्न लिखें...");
    renderAll();
  }

  function switchTab(tabId) {
    document.querySelectorAll(".tab-panel").forEach((p) => p.classList.toggle("active", p.id === `tab-${tabId}`));
    document.querySelectorAll(".nav-btn").forEach((b) => b.classList.toggle("active", b.getAttribute("data-tab") === tabId));
  }

  function switchLearnSub(mode) {
    document.querySelectorAll("[data-learn-mode]").forEach((b) => b.classList.toggle("active", b.getAttribute("data-learn-mode") === mode));
    $("learnSyllabusView").classList.toggle("hidden", mode !== "syllabus");
    $("learnRoadmapView").classList.toggle("hidden", mode !== "roadmap");
    $("learnNotesView").classList.toggle("hidden", mode !== "notes");
    $("learnPapersView").classList.toggle("hidden", mode !== "papers");
    $("learnGovtView").classList.toggle("hidden", mode !== "govt");
  }

  function switchTestsSub(mode) {
    document.querySelectorAll("[data-tests-mode]").forEach((b) => b.classList.toggle("active", b.getAttribute("data-tests-mode") === mode));
    $("testsQuizView").classList.toggle("hidden", mode !== "quiz");
    $("testsPlannerView").classList.toggle("hidden", mode !== "planner");
  }

  function renderStats() {
    const total = notesData.chapters.length;
    const done = state.completedIds.filter((id) => notesData.chapters.some((c) => c.id === id)).length;
    const pct = total ? Math.round((done / total) * 100) : 0;
    $("statChapters").textContent = `${done}/${total}`;
    $("statXp").textContent = `${state.xp} XP`;
    $("statBest").textContent = `${state.bestAccuracy}%`;
    $("statStreak").textContent = `${state.streak}d`;
    const sub = $("bannerProgressSub");
    if (sub) {
      sub.textContent = tr(
        `Classes 1–12 & 11 Exams • ${pct}% syllabus done (${done}/${total} chapters)`,
        `कक्षा 1–12 व 11 परीक्षाएँ • ${pct}% पाठ्यक्रम पूर्ण (${done}/${total} अध्याय)`
      );
    }
  }

  function ensureReferralCode() {
    if (!state.referralCode) {
      const rand = String(Math.floor(1000 + Math.random() * 9000));
      state.referralCode = `SMGYAN-${rand}`;
      saveState();
    }
    return state.referralCode;
  }

  async function shareTextWithFallback(text, successMsg) {
    try {
      if (navigator.share) {
        await navigator.share({ title: "SM GYAN", text });
        return true;
      }
    } catch {}
    try {
      if (navigator.clipboard?.writeText) {
        await navigator.clipboard.writeText(text);
        const b = $("globalBanner");
        if (b) {
          b.className = "banner info";
          b.textContent = successMsg || tr("Copied to clipboard!", "क्लिपबोर्ड पर कॉपी हो गया!");
          b.classList.remove("hidden");
          setTimeout(() => b.classList.add("hidden"), 3500);
        }
        return true;
      }
    } catch {}
    return false;
  }

  const SUBJECT_THEME = {
    math: { icon: "📐", grad: "linear-gradient(135deg,#2563eb,#1d4ed8)", color: "#2563eb", soft: "rgba(37,99,235,0.12)" },
    mathematics: { icon: "📐", grad: "linear-gradient(135deg,#2563eb,#1d4ed8)", color: "#2563eb", soft: "rgba(37,99,235,0.12)" },
    science: { icon: "🧪", grad: "linear-gradient(135deg,#0ea5e9,#0284c7)", color: "#0284c7", soft: "rgba(14,165,233,0.14)" },
    english: { icon: "📖", grad: "linear-gradient(135deg,#6d28d9,#7c3aed)", color: "#6d28d9", soft: "rgba(109,40,217,0.12)" },
    hindi: { icon: "✍️", grad: "linear-gradient(135deg,#d97706,#ea580c)", color: "#d97706", soft: "rgba(217,119,6,0.14)" },
    social: { icon: "🌍", grad: "linear-gradient(135deg,#0d9488,#059669)", color: "#0d9488", soft: "rgba(13,148,136,0.14)" },
    sanskrit: { icon: "🪔", grad: "linear-gradient(135deg,#e11d48,#be123c)", color: "#e11d48", soft: "rgba(225,29,72,0.12)" }
  };

  function subjectThemeFor(key) {
    const k = String(key || "").toLowerCase();
    for (const entry of Object.keys(SUBJECT_THEME)) {
      if (k.includes(entry)) return SUBJECT_THEME[entry];
    }
    return SUBJECT_THEME.math;
  }

  const chapterMatchesSubject = (ch, sId) =>
    ch.subjectId === sId || (ch.subject && (ch.subject.en === sId || ch.subject === sId));

  function updateAiContinueBtn() {
    const btn = $("aiContinueBtn");
    const lbl = $("aiContinueLabel");
    if (!btn || !lbl) return;
    if (Array.isArray(state.chatHistory) && state.chatHistory.length > 0) {
      const lastUser = [...state.chatHistory].reverse().find((m) => m.role === "user");
      const preview = lastUser ? `: "${String(lastUser.text).slice(0, 34)}${String(lastUser.text).length > 34 ? "…" : ""}"` : "";
      lbl.textContent = `💬 ${tr("Continue previous conversation", "पिछली बातचीत जारी रखें")}${preview}`;
      btn.classList.remove("hidden");
    } else {
      btn.classList.add("hidden");
    }
  }

  function todayKey() {
    return new Date().toISOString().slice(0, 10);
  }

  function effectiveLearningLevel() {
    if (state.learningLevel && state.learningLevel !== "AUTO") return state.learningLevel;
    if (!Array.isArray(state.quizAttempts) || !state.quizAttempts.length) return "STANDARD";
    const recent = state.quizAttempts.slice(-5);
    const avg = recent.reduce((acc, a) => acc + (Number(a.accuracy) || 0), 0) / recent.length;
    if (avg < 55) return "BEGINNER";
    if (avg >= 82) return "EXAM_PRO";
    return "STANDARD";
  }

  function updateMemorySummary(question, reply) {
    if (!state.aiMemoryEnabled) return;
    const topic = String(question || "").trim().slice(0, 60);
    if (!topic) return;
    const stamp = todayKey();
    const snippet = `${stamp}: ${topic}`;
    const existing = String(state.aiMemorySummary || "").trim();
    const combined = existing ? `${existing} | ${snippet}` : snippet;
    state.aiMemorySummary = combined.length > 420 ? combined.slice(-420) : combined;
  }

  function computeLibraryCount() {
    return (
      (state.savedAiAnswers || []).length +
      (state.savedNotes || []).length +
      (state.bookmarkedIds || []).length +
      notesData.chapters.filter((c) => Array.isArray(c.formulas) && c.formulas.length).length +
      (state.quizAttempts || []).length +
      (state.completedIds || []).length
    );
  }

  function getWeakSubjectKey() {
    const entries = Object.entries(state.weakTopics || {});
    if (!entries.length) return null;
    entries.sort((a, b) => (a[1].correct / Math.max(1, a[1].total)) - (b[1].correct / Math.max(1, b[1].total)));
    const [name, st] = entries[0];
    const pct = Math.round((st.correct / Math.max(1, st.total)) * 100);
    return pct < 70 ? { name, pct } : null;
  }

  function getNextRecommendedChapter() {
    return (
      notesData.chapters.find((c) => !state.completedIds.includes(c.id)) ||
      notesData.chapters[0] ||
      null
    );
  }

  function renderStudyMission() {
    const host = $("studyMissionCard");
    if (!host) return;
    host.replaceChildren();
    const today = todayKey();
    const targetDone = state.plannerSlots.some((s) => s.done) || state.missionChapterRevised;
    const quizDone = state.lastQuizDate === today;
    const chapterDone = state.missionDateKey === today && state.missionChapterRevised;
    const weakDone = state.missionDateKey === today && state.missionWeakPracticed;
    const weak = getWeakSubjectKey();

    const tasks = [
      {
        title: tr("Hit your daily learning target", "दैनिक अध्ययन लक्ष्य पूरा करें"),
        sub: state.plannerSlots.length ? `${state.plannerSlots.filter((s) => s.done).length}/${state.plannerSlots.length} ${tr("tasks done", "कार्य पूर्ण")}` : tr("Open planner to set goal", "लक्ष्य जोड़ने के लिए प्लानर खोलें"),
        done: targetDone,
        onClick: () => { switchTab("tests"); switchTestsSub("planner"); }
      },
      {
        title: tr("Practice 5 quiz questions", "5 क्विज़ प्रश्नों का अभ्यास करें"),
        sub: quizDone ? tr("Done today ✓", "आज पूर्ण ✓") : tr("Keep your streak alive", "अपनी स्ट्रीक बनाए रखें"),
        done: quizDone,
        onClick: () => { switchTab("tests"); switchTestsSub("quiz"); startQuiz("ALL", quizData.questions.slice(0, 5)); }
      },
      {
        title: tr("Revise 1 recommended chapter", "1 सुझाया अध्याय दोहराएँ"),
        sub: (() => { const rec = getNextRecommendedChapter(); return rec ? `Ch ${rec.chapterNumber || ""}: ${bi(rec.title)}` : tr("Pick a chapter", "अध्याय चुनें"); })(),
        done: chapterDone,
        onClick: () => { const rec = getNextRecommendedChapter(); if (rec) openChapterModal(rec); }
      },
      {
        title: tr("Practice 1 weak topic task", "1 कमज़ोर विषय अभ्यास करें"),
        sub: weak ? `${weak.name} (${weak.pct}%)` : (state.wrongIds.length ? `${state.wrongIds.length} ${tr("missed Qs", "गलत प्रश्न")}` : tr("Quick focus drill", "त्वरित अभ्यास")),
        done: weakDone,
        onClick: () => startWeakTopicPractice()
      }
    ];

    const doneCount = tasks.filter((t) => t.done).length;
    const pct = Math.round((doneCount / tasks.length) * 100);

    const head = el("div", { class: "row-between", style: "margin-bottom:8px;" });
    head.append(
      el("strong", { style: "font-size:15px;" }, `${doneCount}/4 ${tr("Completed Today", "आज पूर्ण")}`),
      el("span", { class: "pill-ai" }, `🔥 ${state.streak || 0}d ${tr("Streak", "स्ट्रीक")}`)
    );
    const bar = el("div", { class: "progress-bar", style: "margin-bottom:10px;" });
    bar.append(el("div", { class: "progress-fill", style: `width:${pct}%` }));
    host.append(head, bar);

    const list = el("div", { class: "stack", style: "gap:8px;" });
    tasks.forEach((t) => {
      const btn = el("button", { class: `mission-task ${t.done ? "done" : ""}`, type: "button" });
      const left = el("div", { style: "min-width:0;flex:1;" });
      left.append(
        el("div", { style: "font-weight:700;" }, `${t.done ? "✅" : "○"} ${t.title}`),
        el("div", { class: "muted", style: "font-size:12px;" }, t.sub)
      );
      btn.append(left, el("span", { style: "font-weight:800;color:var(--primary);" }, "→"));
      btn.addEventListener("click", t.onClick);
      list.append(btn);
    });
    host.append(list);

    const libCountNode = $("homeLibraryCount");
    if (libCountNode) {
      libCountNode.textContent = `${computeLibraryCount()} ${tr("saved items", "सहेजी सामग्री")}`;
    }
  }

  function startWeakTopicPractice() {
    state.missionDateKey = todayKey();
    state.missionWeakPracticed = true;
    saveState();
    renderStudyMission();
    switchTab("tests");
    switchTestsSub("quiz");
    if (state.wrongIds.length) {
      const pool = quizData.questions.filter((q) => state.wrongIds.includes(q.id));
      startQuiz("ALL", pool.length ? pool : null);
      return;
    }
    const weak = getWeakSubjectKey();
    if (weak) {
      const pool = quizData.questions.filter((q) => (q.subject?.en || "").toLowerCase().includes(weak.name.toLowerCase()));
      startQuiz("ALL", pool.length ? pool : null);
      return;
    }
    startQuiz("ALL");
  }

  function renderContinueLearning() {
    const host = $("continueLearningCard");
    if (!host) return;
    host.replaceChildren();
    const ch =
      notesData.chapters.find((c) => c.id === state.lastStudiedChapterId) ||
      notesData.chapters.find((c) => !state.completedIds.includes(c.id)) ||
      notesData.chapters[0];
    if (!ch) {
      host.append(el("span", { class: "muted" }, tr("Open Subjects to start your first chapter.", "अपना पहला अध्याय शुरू करने के लिए विषय खोलें।")));
      return;
    }
    const subjName = bi(ch.subject);
    const sameSubj = notesData.chapters.filter((c) => bi(c.subject) === subjName);
    const doneCount = sameSubj.filter((c) => state.completedIds.includes(c.id)).length;
    const pct = sameSubj.length ? Math.round((doneCount / sameSubj.length) * 100) : 0;

    const top = el("div", { class: "row-between", style: "gap:12px;margin-bottom:10px;" });
    const left = el("div", { style: "flex:1;min-width:180px;" });
    left.append(
      el("div", { style: "font-size:12px;font-weight:800;color:var(--purple);" }, subjName),
      el("div", { style: "font-size:16px;font-weight:800;margin-top:2px;" }, `Ch ${ch.chapterNumber || ""}: ${bi(ch.title)}`)
    );
    const resumeBtn = el("button", { class: "btn primary", type: "button" }, `▶ ${tr("Resume", "जारी रखें")}`);
    resumeBtn.addEventListener("click", () => openChapterModal(ch));
    top.append(left, resumeBtn);

    const meta = el("div", { class: "row-between", style: "margin-bottom:6px;font-size:12px;" });
    meta.append(
      el("span", { class: "muted" }, `${doneCount}/${sameSubj.length} ${tr("chapters completed", "अध्याय पूर्ण")}`),
      el("strong", { style: "color:var(--primary);" }, `${pct}%`)
    );
    const bar = el("div", { class: "progress-bar" });
    bar.append(el("div", { class: "progress-fill", style: `width:${pct}%` }));
    host.append(top, meta, bar);

    const nextCh = notesData.chapters.find((c) => c.id !== ch.id && !state.completedIds.includes(c.id));
    if (nextCh) {
      const nextRow = el("button", {
        type: "button",
        style: "margin-top:10px;width:100%;display:flex;justify-content:space-between;align-items:center;gap:8px;padding:10px 12px;border-radius:12px;border:1px solid var(--border);background:var(--surface-alt);color:var(--text);font:inherit;font-size:12.5px;cursor:pointer;min-height:44px;"
      });
      nextRow.append(
        el("span", { style: "font-weight:600;text-align:left;" }, `🧭 ${tr("Next Recommended", "अगला सुझाव")}: Ch ${nextCh.chapterNumber || ""} ${bi(nextCh.title)}`),
        el("strong", { style: "color:var(--purple);" }, "→")
      );
      nextRow.addEventListener("click", () => openChapterModal(nextCh));
      host.append(nextRow);
    }
  }

  function renderDailyLearning() {
    const grid = $("dailyLearningGrid");
    const tipHost = $("dailyRevisionTip");
    if (!grid || !tipHost) return;
    grid.replaceChildren();

    const slotsDone = state.plannerSlots.filter((s) => s.done).length;
    const targetTxt = state.plannerSlots.length
      ? `${slotsDone}/${state.plannerSlots.length} ${tr("tasks done", "कार्य पूर्ण")}`
      : tr("Set daily goal", "लक्ष्य जोड़ें");

    const weakEntries = Object.entries(state.weakTopics || {});
    let weakestLabel = tr("Practice & sharpen", "अभ्यास शुरू करें");
    if (weakEntries.length) {
      weakEntries.sort((a, b) => (a[1].correct / Math.max(1, a[1].total)) - (b[1].correct / Math.max(1, b[1].total)));
      const [sub, st] = weakEntries[0];
      const acc = Math.round((st.correct / Math.max(1, st.total)) * 100);
      weakestLabel = `${sub} (${acc}%)`;
    } else if (state.wrongIds.length) {
      weakestLabel = `${state.wrongIds.length} ${tr("to retry", "पुनः हल करें")}`;
    }

    const items = [
      {
        icon: "🔥",
        title: tr("Daily Quiz", "दैनिक क्विज़"),
        sub: state.lastQuizDate === new Date().toISOString().slice(0, 10) ? tr("Done today ✓", "आज पूर्ण ✓") : tr("Start 5-Q streak", "5-प्रश्न चैलेंज"),
        bg: "rgba(217,119,6,0.14)",
        onClick: () => { switchTab("tests"); switchTestsSub("quiz"); startQuiz("ALL"); }
      },
      {
        icon: "🎯",
        title: tr("Daily Target", "आज का लक्ष्य"),
        sub: targetTxt,
        bg: "rgba(37,99,235,0.13)",
        onClick: () => { switchTab("tests"); switchTestsSub("planner"); }
      },
      {
        icon: "📄",
        title: tr("Important Qs", "महत्वपूर्ण प्रश्न"),
        sub: tr("Board & sample sets", "बोर्ड के मुख्य प्रश्न"),
        bg: "rgba(109,40,217,0.13)",
        onClick: () => { switchTab("learn"); switchLearnSub("papers"); }
      },
      {
        icon: "⚠️",
        title: tr("Weak Topics", "कमज़ोर विषय"),
        sub: weakestLabel,
        bg: "rgba(225,29,72,0.13)",
        onClick: () => startWeakTopicPractice()
      }
    ];

    items.forEach((it) => {
      const btn = el("button", { class: "daily-card", type: "button" });
      const iconBox = el("div", { class: "tool-icon-box", style: `background:${it.bg};` }, it.icon);
      btn.append(
        iconBox,
        el("strong", { style: "font-size:14px;" }, it.title),
        el("span", { class: "muted", style: "font-size:12px;" }, it.sub)
      );
      btn.addEventListener("click", it.onClick);
      grid.append(btn);
    });

    tipHost.replaceChildren();
    let tipMsg = tr(
      "Complete one chapter and take a quick mock quiz to unlock personalized revision recommendations.",
      "व्यक्तिगत रिवीज़न सुझाव पाने हेतु एक अध्याय पढ़ें और मॉक क्विज़ दें।"
    );
    if (state.wrongIds.length > 0) {
      tipMsg = tr(
        `You have ${state.wrongIds.length} missed question(s) waiting for retry. Re-attempt them before your next mock test!`,
        `आपके ${state.wrongIds.length} गलत प्रश्न दोहराव हेतु तैयार हैं। अगले टेस्ट से पहले पुनः हल करें!`
      );
    } else if (weakEntries.length > 0) {
      const [sub, st] = weakEntries[0];
      const acc = Math.round((st.correct / Math.max(1, st.total)) * 100);
      tipMsg = tr(
        `Revision tip: Spend 15 minutes reviewing ${sub} notes (${acc}% quiz accuracy) and ask AI Teacher for examples.`,
        `रिवीज़न सुझाव: ${sub} (${acc}% सटीकता) के नोट्स 15 मिनट दोहराएँ और AI गुरु से उदाहरण पूछें।`
      );
    }
    const row = el("div", { class: "row", style: "flex-wrap:nowrap;align-items:flex-start;gap:10px;" });
    row.append(
      el("span", { style: "font-size:20px;" }, "💡"),
      el("div", {})
    );
    row.lastChild.append(
      el("strong", { style: "font-size:13px;display:block;margin-bottom:2px;" }, tr("Revision Recommendation", "रिवीज़न सुझाव")),
      el("span", { class: "muted", style: "font-size:12.5px;" }, tipMsg)
    );
    tipHost.append(row);
    renderDailyDigest();
  }

  async function generateDailyDigest(forceRefresh = false) {
    if (digestLoading) return;
    const today = todayKey();
    if (!forceRefresh && state.dailyDigest && state.dailyDigest.dateKey === today && state.dailyDigest.language === state.lang) {
      return;
    }
    digestLoading = true;
    digestError = "";
    renderDailyDigest();
    try {
      const res = await fetch("/api/ai-tutor", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          action: "daily_digest",
          language: state.lang,
          dateKey: today
        })
      });
      const data = await res.json().catch(() => ({}));
      if (!res.ok || !data.digest) {
        digestError = mapWebAiError(data, false);
      } else {
        state.dailyDigest = data.digest;
        digestError = "";
        saveState();
      }
    } catch {
      digestError = mapWebAiError(null, true);
    } finally {
      digestLoading = false;
      renderDailyDigest();
    }
  }

  function renderDailyDigest() {
    const host = $("dailyDigestCard");
    if (!host) return;
    host.replaceChildren();

    const head = el("div", { class: "row-between" });
    const titleBox = el("div", {});
    titleBox.append(
      el("h4", { style: "margin:0;" }, tr("Daily Affairs • GK • Vocabulary", "दैनिक समसामयिकी • GK • शब्दावली")),
      el("span", { class: "muted", style: "font-size:12px;" }, state.dailyDigest
        ? `${tr("Cached", "सहेजा")}: ${state.dailyDigest.dateKey}`
        : tr("Live Gemini AI digest saved locally", "Gemini AI दैनिक डायजेस्ट (लोकल कैश सहित)"))
    );
    const genBtn = el("button", { class: "btn purple", type: "button", style: "min-height:44px;padding:6px 14px;" },
      digestLoading ? tr("Loading…", "लोड हो रहा…") : (state.dailyDigest ? tr("Refresh", "रिफ़्रेश") : tr("Generate Today", "आज का बनाएँ"))
    );
    genBtn.disabled = digestLoading;
    genBtn.addEventListener("click", () => generateDailyDigest(true));
    head.append(titleBox, genBtn);
    host.append(head);

    if (digestError) {
      const errBox = el("div", { class: "banner error" });
      errBox.append(el("span", {}, digestError));
      const retry = el("button", { class: "btn retry", type: "button" }, tr("Retry", "पुनः प्रयास"));
      retry.addEventListener("click", () => generateDailyDigest(true));
      errBox.append(retry);
      host.append(errBox);
    }

    const tabs = el("div", { class: "chip-row", style: "margin:4px 0 0;" });
    [
      { id: "AFFAIRS", label: tr("Current Affairs", "समसामयिकी") },
      { id: "GK", label: tr("Daily GK", "दैनिक GK") },
      { id: "VOCAB", label: tr("Vocabulary", "शब्दावली") }
    ].forEach((t) => {
      const chip = el("button", { class: `chip ${activeDigestTab === t.id ? "active" : ""}`, type: "button" }, t.label);
      chip.addEventListener("click", () => { activeDigestTab = t.id; renderDailyDigest(); });
      tabs.append(chip);
    });
    host.append(tabs);

    const d = state.dailyDigest;
    if (!d) {
      host.append(el("p", { class: "muted", style: "margin:0;" }, tr(
        "Tap Generate Today to fetch real Gemini AI current affairs, GK & vocabulary (cached locally for offline reading).",
        "आज की समसामयिकी, GK व शब्दावली पाने हेतु 'आज का बनाएँ' दबाएँ (ऑफ़लाइन हेतु लोकल कैश होगा)।"
      )));
      return;
    }

    const list = el("div", { class: "stack", style: "gap:8px;" });
    if (activeDigestTab === "AFFAIRS") {
      (d.currentAffairs || []).forEach((it) => {
        const box = el("div", { class: "card", style: "padding:12px;box-shadow:none;background:var(--surface-alt);" });
        box.append(
          el("strong", { style: "display:block;font-size:13.5px;" }, it.title || ""),
          el("div", { class: "muted", style: "font-size:12.5px;margin-top:4px;" }, it.summary || ""),
          it.examRelevance ? el("span", { class: "pill-blue", style: "margin-top:6px;display:inline-flex;" }, it.examRelevance) : el("span", {})
        );
        list.append(box);
      });
    } else if (activeDigestTab === "GK") {
      (d.gkItems || []).forEach((it) => {
        const box = el("div", { class: "card", style: "padding:12px;box-shadow:none;background:var(--surface-alt);" });
        box.append(
          el("strong", { style: "display:block;font-size:13.5px;" }, `Q: ${it.question || ""}`),
          el("div", { style: "font-size:12.5px;color:var(--success);font-weight:600;margin-top:4px;" }, `Ans: ${it.answer || ""}`),
          it.category ? el("span", { class: "pill-sample", style: "margin-top:6px;display:inline-flex;" }, it.category) : el("span", {})
        );
        list.append(box);
      });
    } else {
      (d.vocabItems || []).forEach((it) => {
        const box = el("div", { class: "card", style: "padding:12px;box-shadow:none;background:var(--surface-alt);" });
        box.append(
          el("strong", { style: "display:block;font-size:13.5px;color:var(--purple);" }, it.word || ""),
          el("div", { style: "font-size:12.5px;margin-top:2px;" }, it.meaning || ""),
          it.usage ? el("div", { class: "muted", style: "font-size:12px;margin-top:3px;font-style:italic;" }, it.usage) : el("span", {})
        );
        list.append(box);
      });
    }
    host.append(list);
  }

  function renderHomeSubjects() {
    const grid = $("homeSubjectGrid");
    grid.replaceChildren();
    (notesData.meta.subjects || []).forEach((s) => {
      const chs = notesData.chapters.filter((c) => chapterMatchesSubject(c, s.id) || chapterMatchesSubject(c, s.en));
      const done = chs.filter((c) => state.completedIds.includes(c.id)).length;
      const pct = chs.length ? Math.round((done / chs.length) * 100) : 0;
      const th = subjectThemeFor(s.en || s.id);

      const card = el("div", { class: "subject-card" });
      const art = el("div", { class: "subject-art", style: `background:${th.grad};` });
      art.append(
        el("span", { "aria-hidden": "true" }, th.icon),
        el("span", { class: "subject-ch-badge" }, `${chs.length} ch`)
      );

      const body = el("div", { class: "subject-body" });
      body.append(el("strong", { style: "font-size:15px;" }, state.lang === "HI" ? s.hi : s.en));
      const statsRow = el("div", { class: "row-between", style: "font-size:12px;" });
      statsRow.append(
        el("span", { class: "muted" }, `${done}/${chs.length} done`),
        el("strong", { style: `color:${th.color};` }, `${pct}%`)
      );
      const bar = el("div", { class: "progress-bar" });
      bar.append(el("div", { class: "progress-fill", style: `width:${pct}%;background:${th.color};` }));

      const startBtn = el("button", { class: "subject-start-btn", type: "button", style: `background:${th.soft};color:${th.color};` }, `${tr("Start Studying", "पढ़ाई शुरू करें")} →`);
      startBtn.addEventListener("click", () => {
        activeNoteSubject = s.id;
        switchTab("learn");
        switchLearnSub("notes");
        renderNotes();
      });

      body.append(statsRow, bar, startBtn);
      card.append(art, body);
      grid.append(card);
    });
  }

  function renderStudyTools() {
    const grid = $("homeStudyToolsGrid");
    if (!grid) return;
    grid.replaceChildren();
    const tools = [
      { icon: "🗒️", title: tr("AI Notes Generator", "AI नोट्स मेकर"), sub: tr("Short & detailed notes", "संक्षिप्त व विस्तृत नोट्स"), bg: "rgba(37,99,235,0.12)", onClick: () => { switchTab("ai"); $("aiInput").value = tr("Create short revision notes on ", "संक्षिप्त रिवीज़न नोट्स बनाओ: "); $("aiInput").focus(); } },
      { icon: "📷", title: tr("Photo Doubt Solver", "फ़ोटो डाउट सॉल्वर"), sub: tr("Guided doubt solving", "स्टेप-बाय-स्टेप हल"), bg: "rgba(109,40,217,0.12)", onClick: () => { switchTab("ai"); $("aiInput").value = tr("Solve this question step-by-step: ", "इस प्रश्न को स्टेप-बाय-स्टेप हल करो: "); $("aiInput").focus(); } },
      { icon: "📝", title: tr("Mock Tests", "मॉक टेस्ट"), sub: tr("Timed exam practice", "टाइमर सहित अभ्यास"), bg: "rgba(5,150,105,0.12)", onClick: () => { switchTab("tests"); switchTestsSub("quiz"); } },
      { icon: "📕", title: tr("PDF Learning", "PDF सामग्री"), sub: tr("Papers & print export", "पेपर व PDF प्रिंट"), bg: "rgba(225,29,72,0.12)", onClick: () => { switchTab("learn"); switchLearnSub("papers"); } },
      { icon: "📅", title: tr("Study Planner", "स्टडी प्लानर"), sub: tr("Daily timetable & goals", "दैनिक टाइमटेबल व लक्ष्य"), bg: "rgba(13,148,136,0.12)", onClick: () => { switchTab("tests"); switchTestsSub("planner"); } },
      { icon: "∑", title: tr("Formula Sheets", "सूत्र शीट"), sub: tr("Quick key formulas", "त्वरित महत्वपूर्ण सूत्र"), bg: "rgba(2,132,199,0.12)", onClick: () => { activeNoteSubject = "ALL"; switchTab("learn"); switchLearnSub("notes"); renderNotes(); } },
      { icon: "🗂️", title: tr("Flashcards", "फ़्लैशकार्ड"), sub: tr("Fast active recall", "तेज़ दोहराव कार्ड"), bg: "rgba(217,119,6,0.13)", onClick: () => { switchTab("ai"); $("aiInput").value = tr("Make 5 Q&A flashcards for ", "5 प्रश्न-उत्तर फ़्लैशकार्ड बनाओ: "); $("aiInput").focus(); } },
      { icon: "⭐", title: tr("Important Questions", "महत्वपूर्ण प्रश्न"), sub: tr("Board & chapter sets", "अध्याय-वार प्रश्न बैंक"), bg: "rgba(124,58,237,0.12)", onClick: () => { switchTab("learn"); switchLearnSub("papers"); } }
    ];
    tools.forEach((t) => {
      const card = el("button", { class: "tool-card", type: "button" });
      card.append(
        el("div", { class: "tool-icon-box", style: `background:${t.bg};` }, t.icon),
        el("strong", { style: "font-size:13.5px;" }, t.title),
        el("span", { class: "muted", style: "font-size:12px;" }, t.sub)
      );
      card.addEventListener("click", t.onClick);
      grid.append(card);
    });
  }

  function renderSyllabus() {
    const root = $("learnSyllabusView");
    root.replaceChildren();
    const total = notesData.chapters.length || 1;
    const done = state.completedIds.filter((id) => notesData.chapters.some((c) => c.id === id)).length;
    const pct = Math.round((done / total) * 100);

    const summary = el("div", { class: "card stack" });
    const row = el("div", { class: "row-between" });
    row.append(
      el("h3", { style: "margin:0;" }, tr("Class 10 Syllabus Tracker (Sample Blueprint)", "कक्षा 10 सिलेबस ट्रैकर (सैंपल ब्लूप्रिंट)")),
      el("span", { class: "pill-ai" }, `${done} / ${total} (${pct}%)`)
    );
    const bar = el("div", { class: "progress-bar" });
    bar.append(el("div", { class: "progress-fill", style: `width:${pct}%` }));
    summary.append(row, bar);
    root.append(summary);

    (notesData.meta.subjects || []).forEach((s) => {
      const chs = notesData.chapters.filter((c) => c.subjectId === s.id || (c.subject && c.subject.en === s.en));
      const sDone = chs.filter((c) => state.completedIds.includes(c.id)).length;
      const card = el("div", { class: "card" });
      const head = el("button", { class: "syllabus-head", type: "button" });
      head.append(
        el("strong", {}, `${state.lang === "HI" ? s.hi : s.en} (${sDone}/${chs.length})`),
        el("span", { class: "pill-blue" }, tr("Toggle", "देखें"))
      );
      const body = el("div", { class: "stack", style: "margin-top:6px;" });
      chs.forEach((ch) => {
        const r = el("div", { class: "syllabus-row" });
        const cb = el("input", { type: "checkbox" });
        cb.checked = state.completedIds.includes(ch.id);
        cb.addEventListener("change", (ev) => {
          ev.stopPropagation();
          if (cb.checked) {
            if (!state.completedIds.includes(ch.id)) {
              state.completedIds.push(ch.id);
              addXp(25);
            }
          } else {
            state.completedIds = state.completedIds.filter((id) => id !== ch.id);
          }
          saveState();
          renderStats();
          renderHomeSubjects();
          renderSyllabus();
        });
        const label = el("div", { style: "flex:1;" });
        label.append(
          el("div", { style: "font-weight:600;font-size:14px;" }, `Ch ${ch.chapterNumber || ""}: ${bi(ch.title)}`),
          el("div", { class: "muted" }, bi(ch.summary).slice(0, 80) + "…")
        );
        r.addEventListener("click", (ev) => {
          if (ev.target !== cb) openChapterModal(ch);
        });
        r.append(cb, label);
        body.append(r);
      });
      head.addEventListener("click", () => body.classList.toggle("hidden"));
      card.append(head, body);
      root.append(card);
    });
  }

  function renderSmartRoadmap() {
    const root = $("learnRoadmapView");
    if (!root) return;
    root.replaceChildren();
    root.append(
      el("div", { class: "banner info" }, tr(
        "Soft-guided Smart Learning Path: chapters are ordered for best flow, and ALL chapters stay open anytime.",
        "सुझावित स्मार्ट लर्निंग पाथ: अध्याय बेहतर क्रम में हैं, और सभी अध्याय किसी भी समय खुले हैं।"
      ))
    );
    const weakSubj = getWeakSubjectKey();
    const sorted = [...notesData.chapters].sort((a, b) => {
      const sa = (a.subject?.en || "").localeCompare(b.subject?.en || "");
      return sa !== 0 ? sa : (Number(a.chapterNumber) || 0) - (Number(b.chapterNumber) || 0);
    });
    const rec = sorted.find((c) => !state.completedIds.includes(c.id)) || sorted[0];

    sorted.forEach((ch, i) => {
      const done = state.completedIds.includes(ch.id);
      const isNext = rec && rec.id === ch.id && !done;
      const isWeak = weakSubj && (ch.subject?.en || "").toLowerCase().includes(weakSubj.name.toLowerCase());
      const step = el("button", { class: `roadmap-step ${done ? "done" : isNext ? "next" : ""}`, type: "button" });
      step.append(el("div", { class: "roadmap-num" }, done ? "✓" : String(i + 1)));
      const mid = el("div", { style: "flex:1;min-width:0;" });
      const titleRow = el("div", { style: "font-weight:700;font-size:14px;" }, `${bi(ch.subject)} • Ch ${ch.chapterNumber || ""}: ${bi(ch.title)}`);
      const badges = el("div", { class: "row", style: "margin-top:4px;gap:6px;" });
      if (isNext) badges.append(el("span", { class: "pill-ai" }, tr("Recommended Next", "अगला सुझाव")));
      if (isWeak) badges.append(el("span", { class: "pill-sample" }, `${tr("Focus", "ध्यान दें")} ${weakSubj.pct}%`));
      if (done) badges.append(el("span", { class: "pill-blue" }, tr("Completed", "पूर्ण")));
      mid.append(titleRow, badges);
      step.append(mid, el("span", { style: "font-weight:800;color:var(--primary);" }, "→"));
      step.addEventListener("click", () => openChapterModal(ch));
      root.append(step);
    });
  }

  function renderNotes() {
    const chips = $("noteSubjectChips");
    chips.replaceChildren();
    const allChip = el("button", { class: `chip ${activeNoteSubject === "ALL" ? "active" : ""}`, type: "button" }, tr("All Subjects", "सभी विषय"));
    allChip.addEventListener("click", () => { activeNoteSubject = "ALL"; renderNotes(); });
    chips.append(allChip);
    (notesData.meta.subjects || []).forEach((s) => {
      const c = el("button", { class: `chip ${activeNoteSubject === s.id ? "active" : ""}`, type: "button" }, state.lang === "HI" ? s.hi : s.en);
      c.addEventListener("click", () => { activeNoteSubject = s.id; renderNotes(); });
      chips.append(c);
    });

    const list = $("notesList");
    list.replaceChildren();
    const filtered = notesData.chapters.filter((ch) =>
      activeNoteSubject === "ALL" || ch.subjectId === activeNoteSubject || (ch.subject && ch.subject.en === activeNoteSubject)
    );
    filtered.forEach((ch) => {
      const card = el("div", { class: "card stack", style: "cursor:pointer" });
      const top = el("div", { class: "row-between" });
      top.append(el("span", { class: "pill-blue" }, bi(ch.subject)), el("span", { class: "pill-sample" }, tr("Sample", "सैंपल")));
      card.append(
        top,
        el("h4", { style: "margin:0;" }, `Ch ${ch.chapterNumber || ""}: ${bi(ch.title)}`),
        el("p", { class: "muted", style: "margin:0;" }, bi(ch.summary))
      );
      card.addEventListener("click", () => openChapterModal(ch));
      list.append(card);
    });
  }

  function openChapterModal(ch) {
    currentModalChapter = ch;
    if (ch && ch.id) {
      state.lastStudiedChapterId = ch.id;
      state.missionDateKey = todayKey();
      state.missionChapterRevised = true;
      saveState();
      renderContinueLearning();
      renderStudyMission();
    }
    $("modalSubject").textContent = bi(ch.subject);
    $("modalTitle").textContent = `Ch ${ch.chapterNumber || ""}: ${bi(ch.title)}`;
    $("modalSummary").textContent = bi(ch.summary);
    const body = $("modalBody");
    body.replaceChildren();

    if (Array.isArray(ch.keyPoints) && ch.keyPoints.length) {
      const kpBox = el("div", { class: "card" });
      kpBox.append(el("strong", {}, tr("Key Points", "मुख्य बिंदु")));
      ch.keyPoints.forEach((p) => kpBox.append(el("p", { style: "margin:6px 0;" }, `• ${bi(p)}`)));
      body.append(kpBox);
    }
    if (Array.isArray(ch.formulas) && ch.formulas.length) {
      const fBox = el("div", { class: "card", style: "background:var(--purple-soft);" });
      fBox.append(el("strong", {}, tr("Formulas / Rules", "सूत्र एवं नियम")));
      ch.formulas.forEach((f) => fBox.append(el("p", { style: "margin:6px 0;font-weight:600;" }, `• ${bi(f)}`)));
      body.append(fBox);
    }
    if (ch.examTip) {
      const tBox = el("div", { class: "card" });
      tBox.append(el("strong", {}, tr("Exam Tip", "परीक्षा टिप")), el("p", { style: "margin:6px 0 0;" }, bi(ch.examTip)));
      body.append(tBox);
    }
    const isBm = state.bookmarkedIds.includes(ch.id);
    $("modalBookmarkBtn").textContent = isBm ? tr("Bookmarked ★", "बुकमार्क ★") : tr("Bookmark", "बुकमार्क");
    $("noteModal").classList.remove("hidden");
  }

  function renderPapers() {
    const root = $("learnPapersView");
    root.replaceChildren();
    root.append(el("div", { class: "banner info" }, tr("All blueprints & papers below are sample practice material (illustrative). Always verify official board notices.", "नीचे दिए गए सभी ब्लूप्रिंट व पेपर अभ्यास हेतु सैंपल हैं। कृपया आधिकारिक बोर्ड सूचना अवश्य जाँचें।")));
    if (Array.isArray(notesData.blueprints) && notesData.blueprints.length) {
      const bpCard = el("div", { class: "card stack" });
      bpCard.append(el("h3", { style: "margin:0;" }, tr("Sample Marks Blueprint", "सैंपल अंक ब्लूप्रिंट")));
      notesData.blueprints.forEach((bp) => {
        const r = el("div", { class: "row-between", style: "padding:6px 0;border-top:1px solid var(--border);gap:10px;" });
        const left = el("div", {});
        left.append(
          el("strong", { style: "font-size:14px;" }, `${bi(bp.subject)}: ${bi(bp.unitName)}`),
          el("div", { class: "muted" }, bi(bp.questionBreakdown))
        );
        r.append(left, el("span", { class: "pill-ai" }, `${bp.marks}M`));
        bpCard.append(r);
      });
      root.append(bpCard);
    }
    (pyqData.papers || []).forEach((p) => {
      const card = el("div", { class: "card stack" });
      const top = el("div", { class: "row-between" });
      top.append(el("strong", {}, bi(p.title)), el("span", { class: "pill-sample" }, `${p.year} • ${p.totalMarks}M`));
      card.append(top);
      (p.questions || []).forEach((q) => {
        const qb = el("div", { style: "padding:8px 0;border-top:1px solid var(--border);" });
        qb.append(
          el("div", { style: "font-weight:600;font-size:14px;" }, `Q${q.number} (${q.marks}M): ${bi(q.question)}`),
          el("div", { class: "muted", style: "margin-top:4px;" }, `Ans: ${bi(q.answer)}`)
        );
        card.append(qb);
      });
      root.append(card);
    });
  }

  function renderGovtGuides() {
    const root = $("learnGovtView");
    root.replaceChildren();
    root.append(el("div", { class: "banner info" }, tr(
      "All 11 Government Exam Hubs with negative-marking simulation & live readiness tracking. Verify latest dates from official commission websites.",
      "सभी 11 सरकारी परीक्षा केंद्र — नेगेटिव मार्किंग व लाइव तैयारी ट्रैकर सहित। नवीनतम तिथियाँ आधिकारिक वेबसाइट से सत्यापित करें।"
    )));
    const grid = el("div", { class: "grid-2" });
    GOVT_GUIDES.forEach((g) => {
      const attempts = (state.quizAttempts || []).filter((a) => String(a.subject || "").toUpperCase() === g.id);
      const bestPct = attempts.length ? Math.max(...attempts.map((a) => Number(a.accuracy) || 0)) : 0;
      const readiness = Math.min(100, Math.round((bestPct * 0.7) + Math.min(30, attempts.length * 10)));

      const card = el("div", { class: "card stack" });
      const top = el("div", { class: "row-between" });
      top.append(
        el("strong", {}, bi(g.name)),
        el("span", { class: g.negMark > 0 ? "pill-sample" : "pill-blue" }, g.negMark > 0 ? `−${g.negMark}/wrong` : tr("No Negative Mark", "नेगेटिव मार्क नहीं"))
      );
      const bar = el("div", { class: "progress-bar" });
      bar.append(el("div", { class: "progress-fill", style: `width:${readiness}%` }));
      const meta = el("div", { class: "row-between", style: "font-size:12px;" });
      meta.append(
        el("span", { class: "muted" }, tr("Exam Readiness", "परीक्षा तैयारी")),
        el("strong", { style: "color:var(--primary);" }, `${readiness}%`)
      );
      const startMock = el("button", { class: "btn primary", type: "button", style: "min-height:44px;" }, `⏱ ${tr("Timed Mock Test", "टाइम्ड मॉक टेस्ट")}`);
      startMock.addEventListener("click", () => {
        activeNegativeMark = g.negMark;
        const timedEl = $("timedToggle");
        if (timedEl) timedEl.checked = true;
        switchTab("tests");
        switchTestsSub("quiz");
        startQuiz(g.id, quizData.questions.slice(0, 10), g.negMark);
      });
      card.append(
        top,
        el("div", { class: "pill-ai", style: "align-self:flex-start;" }, bi(g.stages)),
        el("p", { class: "muted", style: "margin:0;" }, bi(g.topics)),
        meta,
        bar,
        startMock
      );
      grid.append(card);
    });
    root.append(grid);
  }

  function normalizeMathText(raw) {
    return String(raw || "")
      .replace(/\\frac\{([^{}]+)\}\{([^{}]+)\}/g, "($1)/($2)")
      .replace(/\\sqrt\{([^{}]+)\}/g, "√($1)")
      .replace(/\\times/g, "×")
      .replace(/\\div/g, "÷")
      .replace(/\\pm/g, "±")
      .replace(/\\leq?/g, "≤")
      .replace(/\\geq?/g, "≥")
      .replace(/\\neq|\\ne/g, "≠")
      .replace(/\\approx/g, "≈")
      .replace(/\\pi/g, "π")
      .replace(/\\theta/g, "θ")
      .replace(/\\rightarrow|\\to/g, "→")
      .replace(/\^2\b/g, "²")
      .replace(/\^3\b/g, "³")
      .replace(/\$\$/g, "")
      .replace(/\$/g, "");
  }

  function appendInlineNodes(parent, text) {
    const tokenRegex = /(\*\*[^*]+\*\*|`[^`]+`)/g;
    let last = 0;
    let m;
    while ((m = tokenRegex.exec(text)) !== null) {
      if (m.index > last) parent.append(document.createTextNode(text.slice(last, m.index)));
      const tok = m[0];
      if (tok.startsWith("**") && tok.endsWith("**")) {
        parent.append(el("strong", {}, tok.slice(2, -2)));
      } else if (tok.startsWith("`") && tok.endsWith("`")) {
        parent.append(el("code", {}, tok.slice(1, -1)));
      }
      last = tokenRegex.lastIndex;
    }
    if (last < text.length) parent.append(document.createTextNode(text.slice(last)));
  }

  function createFormattedBotBubble(rawText) {
    const bubble = el("div", { class: "bubble bot" });
    const lines = String(rawText || "").replace(/\r\n/g, "\n").split("\n");
    lines.forEach((rawLine) => {
      const trimmed = rawLine.trim();
      if (!trimmed) return;
      const hMatch = trimmed.match(/^#{1,3}\s+(.*)$/);
      if (hMatch) {
        const h = el("div", { class: "md-h" });
        appendInlineNodes(h, normalizeMathText(hMatch[1]));
        bubble.append(h);
        return;
      }
      const nMatch = trimmed.match(/^(\d+[.)])\s+(.*)$/);
      if (nMatch) {
        const li = el("div", { class: "md-li" });
        const body = el("div", {});
        appendInlineNodes(body, normalizeMathText(nMatch[2]));
        li.append(el("span", { class: "md-li-mark" }, nMatch[1]), body);
        bubble.append(li);
        return;
      }
      const bMatch = trimmed.match(/^[-*•]\s+(.*)$/);
      if (bMatch) {
        const li = el("div", { class: "md-li" });
        const body = el("div", {});
        appendInlineNodes(body, normalizeMathText(bMatch[1]));
        li.append(el("span", { class: "md-li-mark" }, "•"), body);
        bubble.append(li);
        return;
      }
      const clean = normalizeMathText(trimmed);
      const isEq = clean.length >= 5 && clean.length <= 96 && clean.includes("=") && /[+\-×÷²³√πθ≤≥≠≈/]/.test(clean) && !clean.includes(":");
      if (isEq) {
        bubble.append(el("div", { class: "math-box" }, clean));
      } else {
        const p = el("div", { class: "md-p" });
        appendInlineNodes(p, clean);
        bubble.append(p);
      }
    });
    return bubble;
  }

  function mapWebAiError(data, isNetworkCatch) {
    if (isNetworkCatch) {
      return tr(
        "Could not reach /api/ai-tutor. GitHub Pages cannot run serverless AI — deploy on Vercel or Netlify with GEMINI_API_KEY.",
        "/api/ai-tutor से संपर्क नहीं हो सका। GitHub Pages पर सर्वरलेस AI नहीं चलता — Vercel या Netlify पर GEMINI_API_KEY सेट करके deploy करें।"
      );
    }
    const code = data?.errorCode || "";
    if (code === "missing_key") return tr("Server is missing GEMINI_API_KEY. Add it in Vercel/Netlify Environment Variables.", "सर्वर में GEMINI_API_KEY सेट नहीं है। कृपया Vercel/Netlify Environment Variables में जोड़ें।");
    if (code === "quota") return tr("Rate limit / quota reached (429). Wait a moment and tap Retry.", "AI दर सीमा / कोटा (429) पूर्ण। थोड़ी देर बाद पुनः प्रयास करें।");
    if (code === "timeout") return tr("Request timed out. Check your internet and tap Retry.", "उत्तर बनने में अधिक समय लगा (Timeout)। कृपया पुनः प्रयास करें।");
    if (code === "auth") return tr("Server GEMINI_API_KEY is invalid or restricted.", "सर्वर की GEMINI_API_KEY अमान्य या सीमित है।");
    if (code === "safety") return tr("Response stopped by safety policy. Try rephrasing.", "सुरक्षा नीति के कारण उत्तर रोका गया। प्रश्न सरल रूप में पूछें।");
    if (code === "empty") return tr("Empty response received. Please tap Retry.", "खाली उत्तर मिला। कृपया पुनः प्रयास करें।");
    return data?.error || tr("Unable to reach Gemini AI right now. Please tap Retry.", "अभी Gemini AI से उत्तर नहीं मिला। कृपया पुनः प्रयास करें।");
  }

  function renderAiStudio() {
    const chips = $("aiModeChips");
    chips.replaceChildren();
    AI_MODES.forEach((m) => {
      const b = el("button", { class: `chip purple ${activeAiMode === m.id ? "active" : ""}`, type: "button" }, state.lang === "HI" ? m.hi : m.en);
      b.addEventListener("click", () => {
        const photoBanner = $("aiPhotoNoteBanner");
        if (m.id === "ASK_FROM_PHOTO") {
          if (photoBanner) {
            photoBanner.textContent = tr(
              "Live camera/photo OCR doubt solving runs inside the SM GYAN Android app. On Web, type or paste your question below and I will solve it step-by-step.",
              "कैमरा/फ़ोटो OCR डाउट सॉल्वर SM GYAN Android ऐप में उपलब्ध है। वेब पर प्रश्न नीचे टाइप/पेस्ट करें और मैं स्टेप-बाय-स्टेप हल दूँगा।"
            );
            photoBanner.classList.remove("hidden");
          }
          activeAiMode = "STEP_BY_STEP";
        } else {
          if (photoBanner) photoBanner.classList.add("hidden");
          activeAiMode = m.id;
        }
        renderAiStudio();
      });
      chips.append(b);
    });

    const memToggle = $("aiMemoryToggle");
    const profToggle = $("profileMemoryToggle");
    if (memToggle) memToggle.checked = !!state.aiMemoryEnabled;
    if (profToggle) profToggle.checked = !!state.aiMemoryEnabled;
    const clearMemBtn = $("aiClearMemoryBtn");
    if (clearMemBtn) clearMemBtn.classList.toggle("hidden", !state.aiMemorySummary);
    const memHint = $("aiMemoryHint");
    if (memHint) {
      memHint.textContent = state.aiMemoryEnabled
        ? (state.aiMemorySummary
          ? `${tr("Active context", "सक्रिय संदर्भ")}: ${state.aiMemorySummary}`
          : tr("Enabled — future study questions will help personalize explanations.", "चालू — आगे के प्रश्न उत्तरों को व्यक्तिगत बनाएँगे।"))
        : tr("Off by default — your chat context is not saved across sessions.", "डिफ़ॉल्ट रूप से बंद — चैट संदर्भ अगले सत्र में सहेजा नहीं जाता।");
    }
    const levelSel = $("aiLevelSelect");
    if (levelSel) levelSel.value = state.learningLevel || "AUTO";

    const box = $("aiChatBox");
    box.replaceChildren();
    if (!state.chatHistory.length && !aiLoading) {
      box.append(el("div", { class: "muted", style: "text-align:center;padding:30px 12px;" }, tr("Choose a class, teaching level & learning mode above and ask any doubt in Hindi or English!", "ऊपर कक्षा, स्तर व शिक्षण मोड चुनें और हिंदी या अंग्रेज़ी में अपना प्रश्न पूछें!")));
    } else {
      state.chatHistory.forEach((m, idx) => {
        if (m.role === "user") {
          box.append(el("div", { class: "bubble user" }, m.text));
        } else {
          const b = createFormattedBotBubble(m.text);
          const actions = el("div", { class: "bot-actions" });
          const saveBtn = el("button", { class: "mini-action-btn", type: "button" }, `🔖 ${tr("Save Answer", "उत्तर सहेजें")}`);
          saveBtn.addEventListener("click", () => {
            const prevUser = state.chatHistory.slice(0, idx).reverse().find((x) => x.role === "user");
            const title = prevUser ? String(prevUser.text).slice(0, 56) : tr("AI Explanation", "AI व्याख्या");
            state.savedAiAnswers = state.savedAiAnswers || [];
            state.savedAiAnswers.unshift({ id: `ans_${Date.now()}`, title, text: m.text, date: todayKey() });
            saveState();
            saveBtn.textContent = `✓ ${tr("Saved", "सहेजा गया")}`;
            renderStudyMission();
          });
          const fcBtn = el("button", { class: "mini-action-btn", type: "button" }, `🗂️ ${tr("Make Flashcards", "फ़्लैशकार्ड बनाएँ")}`);
          fcBtn.addEventListener("click", () => generateFlashcardsFromText(m.text));
          actions.append(saveBtn, fcBtn);
          b.append(actions);
          box.append(b);
        }
      });
      if (aiLoading) {
        const load = el("div", { class: "bubble bot loading" });
        load.append(el("span", { class: "spin-dot", "aria-hidden": "true" }), el("span", {}, tr("Thinking… connecting to Gemini AI", "सोच रहा हूँ… Gemini AI से जुड़ रहा है")));
        box.append(load);
      }
      box.scrollTop = box.scrollHeight;
    }
    const retryBtn = $("aiRetryBtn");
    if (retryBtn) retryBtn.textContent = tr("Retry", "पुनः प्रयास");
    const clearBtn = $("aiClearChatBtn");
    if (clearBtn) clearBtn.textContent = tr("Clear Chat", "चैट साफ करें");
  }

  async function generateFlashcardsFromText(sourceText) {
    const clean = String(sourceText || "").trim().slice(0, 500);
    if (!clean) return;
    const prompt = tr(
      `Create 4 concise Q&A revision flashcards from this study note:\n${clean}`,
      `इस नोट से 4 संक्षिप्त प्रश्न-उत्तर रिवीज़न फ़्लैशकार्ड बनाएँ:\n${clean}`
    );
    state.savedNotes = state.savedNotes || [];
    state.savedNotes.unshift({
      id: `note_${Date.now()}`,
      title: clean.slice(0, 48),
      content: clean,
      date: todayKey()
    });
    saveState();
    switchTab("ai");
    await executeAiRequest(prompt, true);
  }

  async function executeAiRequest(msg, appendUser) {
    if (aiLoading || !msg) return;
    lastAiPrompt = msg;
    const historySnapshot = appendUser
      ? state.chatHistory.slice(-10)
      : state.chatHistory.slice(0, -1).slice(-10);

    if (appendUser) {
      state.chatHistory.push({ role: "user", text: msg });
      saveState();
    }

    const banner = $("aiStatusBanner");
    const statusText = $("aiStatusText");
    const retryBtn = $("aiRetryBtn");
    banner.classList.add("hidden");
    retryBtn.classList.add("hidden");
    aiLoading = true;
    $("aiSendBtn").disabled = true;
    renderAiStudio();

    const cls = $("aiClassSelect")?.value || "Class 10 MP Board";
    const subj = $("aiSubjectInput")?.value.trim() || "";
    const context = subj ? `${cls} • ${subj}` : cls;

    try {
      const res = await fetch("/api/ai-tutor", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          message: msg,
          language: state.lang,
          mode: activeAiMode,
          context,
          learningLevel: effectiveLearningLevel(),
          memorySummary: state.aiMemoryEnabled ? (state.aiMemorySummary || "") : "",
          history: historySnapshot
        })
      });
      const data = await res.json().catch(() => ({}));
      if (!res.ok || !data.reply) {
        statusText.textContent = mapWebAiError(data, false);
        banner.classList.remove("hidden");
        if (data.retryable !== false) retryBtn.classList.remove("hidden");
      } else {
        state.chatHistory.push({ role: "bot", text: data.reply });
        updateMemorySummary(msg, data.reply);
        lastAiPrompt = "";
        addXp(10);
      }
    } catch {
      statusText.textContent = mapWebAiError(null, true);
      banner.classList.remove("hidden");
      retryBtn.classList.remove("hidden");
    } finally {
      aiLoading = false;
      $("aiSendBtn").disabled = false;
      saveState();
      renderAiStudio();
      updateAiContinueBtn();
    }
  }

  async function sendAiPrompt(ev) {
    ev.preventDefault();
    const input = $("aiInput");
    const msg = input.value.trim();
    if (!msg) return;
    input.value = "";
    await executeAiRequest(msg, true);
  }

  function startQuiz(subjectId = activeQuizSubject, customPool = null, negMark = 0) {
    if (timerHandle) { clearInterval(timerHandle); timerHandle = null; }
    activeQuizSubject = subjectId;
    activeNegativeMark = Number(negMark) || 0;
    const pool = customPool || quizData.questions.filter((q) => subjectId === "ALL" || q.subjectId === subjectId).slice(0, 10);
    const timed = $("timedToggle").checked;
    quizSession = {
      questions: pool,
      idx: 0,
      picked: null,
      score: 0,
      wrong: 0,
      done: false,
      timed,
      negMark: activeNegativeMark,
      remaining: timed ? pool.length * 45 : 0
    };
    if (timed && pool.length) {
      timerHandle = setInterval(() => {
        if (!quizSession || quizSession.done) { clearInterval(timerHandle); return; }
        quizSession.remaining--;
        if (quizSession.remaining <= 0) {
          finishQuiz();
        } else {
          renderQuiz();
        }
      }, 1000);
    }
    renderQuiz();
  }

  function finishQuiz() {
    if (!quizSession || quizSession.done) return;
    if (timerHandle) { clearInterval(timerHandle); timerHandle = null; }
    quizSession.done = true;
    const total = quizSession.questions.length || 1;
    const acc = Math.round((quizSession.score / total) * 100);
    const neg = Number(quizSession.negMark) || 0;
    const wrongCount = Number(quizSession.wrong) || 0;
    const penalty = Number((wrongCount * neg).toFixed(2));
    const netScore = Number((quizSession.score - penalty).toFixed(2));
    quizSession.penalty = penalty;
    quizSession.netScore = netScore;
    state.bestAccuracy = Math.max(state.bestAccuracy || 0, acc);
    const today = todayKey();
    if (state.lastQuizDate !== today) {
      state.streak = (state.streak || 0) + 1;
      state.lastQuizDate = today;
    }
    state.quizAttempts = state.quizAttempts || [];
    state.quizAttempts.unshift({
      id: `qa_${Date.now()}`,
      subject: activeQuizSubject,
      score: quizSession.score,
      total: quizSession.questions.length,
      accuracy: acc,
      netScore,
      penalty,
      date: today
    });
    state.quizAttempts = state.quizAttempts.slice(0, 40);
    addXp(quizSession.score * 10 + 15);
    renderStudyMission();
    renderGovtGuides();
    renderQuiz();
  }

  function renderQuiz() {
    const chips = $("quizSubjectChips");
    chips.replaceChildren();
    const allBtn = el("button", { class: `chip ${activeQuizSubject === "ALL" ? "active" : ""}`, type: "button" }, tr("All Subjects", "सभी विषय"));
    allBtn.addEventListener("click", () => startQuiz("ALL"));
    chips.append(allBtn);
    (notesData.meta.subjects || []).forEach((s) => {
      const b = el("button", { class: `chip ${activeQuizSubject === s.id ? "active" : ""}`, type: "button" }, state.lang === "HI" ? s.hi : s.en);
      b.addEventListener("click", () => startQuiz(s.id));
      chips.append(b);
    });

    const card = $("quizCard");
    card.replaceChildren();
    if (!quizSession || !quizSession.questions.length) {
      card.append(el("p", { class: "muted" }, tr("No questions available.", "कोई प्रश्न उपलब्ध नहीं।")));
      return;
    }
    if (quizSession.done) {
      const total = quizSession.questions.length;
      const pct = Math.round((quizSession.score / total) * 100);
      const neg = Number(quizSession.negMark) || 0;
      const penalty = Number(quizSession.penalty) || 0;
      const netScore = quizSession.netScore !== undefined ? quizSession.netScore : quizSession.score;
      card.append(
        el("h2", { style: "margin:0;color:var(--primary);" }, `${quizSession.score} / ${total} (${pct}%)`),
        el("p", { class: "muted" }, tr("Great effort! Streak & XP updated.", "बहुत बढ़िया! स्ट्रीक और XP अपडेट हो गए।"))
      );
      if (neg > 0) {
        const bd = el("div", { class: "grid-3", style: "margin:10px 0;" });
        [
          [tr("Raw Score", "कुल सही"), String(quizSession.score)],
          [tr("Negative Penalty", "नेगेटिव कटौती"), `−${penalty}`],
          [tr("Net Score", "शुद्ध स्कोर"), String(netScore)]
        ].forEach(([lbl, val]) => {
          const bx = el("div", { class: "card", style: "padding:10px;text-align:center;box-shadow:none;background:var(--surface-alt);" });
          bx.append(el("strong", { style: "font-size:17px;" }, val), el("div", { class: "muted", style: "font-size:11.5px;" }, lbl));
          bd.append(bx);
        });
        card.append(bd);
      }
      const actions = el("div", { class: "row" });
      const restart = el("button", { class: "btn primary", type: "button" }, tr("Restart Quiz", "फिर से शुरू करें"));
      restart.addEventListener("click", () => startQuiz(activeQuizSubject, null, neg));
      const shareBtn = el("button", { class: "btn outline", type: "button" }, `📤 ${tr("Share Score Card", "स्कोर कार्ड साझा करें")}`);
      shareBtn.addEventListener("click", async () => {
        const code = ensureReferralCode();
        const txt = `SM GYAN Quiz Score (${activeQuizSubject}): ${quizSession.score}/${total} (${pct}%)${neg > 0 ? ` | Net: ${netScore}` : ""} • Code: ${code}`;
        await shareTextWithFallback(txt, tr("Score card copied! +10 XP", "स्कोर कार्ड कॉपी हो गया! +10 XP"));
        state.sharedResultsCount = (state.sharedResultsCount || 0) + 1;
        addXp(10);
      });
      actions.append(restart, shareBtn);
      if (state.wrongIds.length) {
        const retry = el("button", { class: "btn purple", type: "button" }, tr(`Retry Wrong (${state.wrongIds.length})`, `गलत प्रश्न (${state.wrongIds.length})`));
        retry.addEventListener("click", () => {
          const wPool = quizData.questions.filter((q) => state.wrongIds.includes(q.id));
          startQuiz("ALL", wPool);
        });
        actions.append(retry);
      }
      card.append(actions);
    } else {
      const q = quizSession.questions[quizSession.idx];
      const top = el("div", { class: "row-between" });
      top.append(el("span", { class: "pill-blue" }, `Q${quizSession.idx + 1}/${quizSession.questions.length} • ${bi(q.subject)}`));
      const badges = el("div", { class: "row", style: "gap:6px;" });
      if (quizSession.negMark > 0) {
        badges.append(el("span", { class: "pill-sample" }, `−${quizSession.negMark}/wrong`));
      }
      if (quizSession.timed) {
        const mm = String(Math.floor(quizSession.remaining / 60)).padStart(2, "0");
        const ss = String(quizSession.remaining % 60).padStart(2, "0");
        badges.append(el("span", { class: "pill-ai" }, `${mm}:${ss}`));
      }
      top.append(badges);
      card.append(top, el("h3", { style: "margin:12px 0;" }, bi(q.prompt)));

      q.options.forEach((opt, idx) => {
        let cls = "quiz-opt";
        if (quizSession.picked !== null) {
          if (idx === q.correctIndex) cls += " correct";
          else if (idx === quizSession.picked) cls += " wrong";
        }
        const btn = el("button", { class: cls, type: "button" }, bi(opt));
        btn.disabled = quizSession.picked !== null;
        btn.addEventListener("click", () => {
          quizSession.picked = idx;
          const ok = idx === q.correctIndex;
          const key = q.subject ? q.subject.en : "General";
          state.weakTopics[key] = state.weakTopics[key] || { total: 0, correct: 0 };
          state.weakTopics[key].total++;
          if (ok) {
            quizSession.score++;
            state.weakTopics[key].correct++;
            state.wrongIds = state.wrongIds.filter((id) => id !== q.id);
          } else {
            quizSession.wrong = (quizSession.wrong || 0) + 1;
            if (!state.wrongIds.includes(q.id)) state.wrongIds.push(q.id);
          }
          saveState();
          renderQuiz();
        });
        card.append(btn);
      });

      if (quizSession.picked !== null) {
        card.append(el("div", { class: "banner info", style: "margin-top:8px;" }, `${tr("Explanation: ", "व्याख्या: ")}${bi(q.explanation)}`));
        const nextBtn = el("button", { class: "btn primary", type: "button" }, quizSession.idx + 1 === quizSession.questions.length ? tr("Finish Test", "टेस्ट समाप्त करें") : tr("Next Question →", "अगला प्रश्न →"));
        nextBtn.addEventListener("click", () => {
          if (quizSession.idx + 1 < quizSession.questions.length) {
            quizSession.idx++;
            quizSession.picked = null;
            renderQuiz();
          } else finishQuiz();
        });
        card.append(nextBtn);
      }
    }

    const weakCard = $("weakTopicsCard");
    const keys = Object.keys(state.weakTopics);
    if (!keys.length) {
      weakCard.classList.add("hidden");
    } else {
      weakCard.classList.remove("hidden");
      weakCard.replaceChildren(el("h3", { style: "margin:0 0 8px;" }, tr("Weak Topic Analysis", "कमज़ोर विषय विश्लेषण")));
      keys.forEach((k) => {
        const w = state.weakTopics[k];
        const pct = Math.round((w.correct / Math.max(1, w.total)) * 100);
        const r = el("div", { class: "row-between", style: "padding:4px 0;" });
        r.append(el("span", {}, k), el("strong", { style: `color:${pct < 60 ? "var(--danger)" : "var(--success)"}` }, `${pct}% (${w.correct}/${w.total})`));
        weakCard.append(r);
      });
    }
  }

  function renderPlanner() {
    const list = $("plannerList");
    list.replaceChildren();
    if (!state.plannerSlots.length) {
      list.append(el("div", { class: "card muted" }, tr("No study tasks yet. Add your daily goal above!", "अभी कोई कार्य नहीं है। ऊपर से अपना अध्ययन लक्ष्य जोड़ें।")));
      return;
    }
    state.plannerSlots.forEach((slot) => {
      const card = el("div", { class: "card row-between" });
      const left = el("label", { class: "row", style: "cursor:pointer;" });
      const cb = el("input", { type: "checkbox" });
      cb.checked = !!slot.done;
      cb.addEventListener("change", () => {
        slot.done = cb.checked;
        if (slot.done) addXp(15);
        saveState();
        renderPlanner();
      });
      const txt = el("div", {});
      txt.append(
        el("strong", { style: slot.done ? "text-decoration:line-through;" : "" }, slot.title),
        el("div", { class: "muted" }, `${slot.subject} • ${DAYS[slot.day] || "Mon"} • ${slot.time}`)
      );
      left.append(cb, txt);
      const del = el("button", { class: "btn danger", type: "button" }, tr("Delete", "हटाएँ"));
      del.addEventListener("click", () => {
        state.plannerSlots = state.plannerSlots.filter((s) => s.id !== slot.id);
        saveState();
        renderPlanner();
      });
      card.append(left, del);
      list.append(card);
    });
  }

  function renderProfile() {
    const level = Math.floor((state.xp || 0) / 250) + 1;
    $("profileLevelPill").textContent = `Level ${level} • ${state.xp || 0} XP`;
    $("profileStreakPill").textContent = `${state.streak || 0}d Streak`;
    const badges = [
      { ok: state.completedIds.length >= 1, label: tr("First Chapter Completed", "पहला अध्याय पूर्ण") },
      { ok: state.bestAccuracy > 0, label: tr("Quiz Starter", "क्विज़ शुरुआत") },
      { ok: (state.streak || 0) >= 3, label: tr("3-Day Study Streak", "3-दिन अध्ययन स्ट्रीक") },
      { ok: (state.xp || 0) >= 250, label: tr("Level 2 Rising Scholar", "लेवल 2 उभरता छात्र") }
    ];
    const list = $("badgesList");
    list.replaceChildren();
    badges.forEach((b) => {
      const r = el("div", { class: "row-between", style: "padding:6px 0;border-bottom:1px solid var(--border);" });
      r.append(el("span", {}, b.label), el("span", { class: b.ok ? "pill-ai" : "pill-blue" }, b.ok ? tr("Unlocked", "प्राप्त") : tr("Locked", "लॉक")));
      list.append(r);
    });
    const code = ensureReferralCode();
    const codeNode = $("referralCodeValue");
    if (codeNode) codeNode.textContent = code;
    const sharedNode = $("sharedCountText");
    if (sharedNode) {
      sharedNode.textContent = `${state.sharedResultsCount || 0} ${tr("results shared", "साझा परिणाम")}`;
    }
    renderStudentReport();
  }

  function renderStudentReport() {
    const card = $("studentReportCard");
    if (!card) return;
    card.replaceChildren();
    const totalAttempts = (state.quizAttempts || []).length;
    const avgAcc = totalAttempts
      ? Math.round(state.quizAttempts.reduce((a, b) => a + (Number(b.accuracy) || 0), 0) / totalAttempts)
      : 0;
    const completedCount = state.completedIds.filter((id) => notesData.chapters.some((c) => c.id === id)).length;
    const entries = Object.entries(state.weakTopics || {});
    const strong = entries.filter(([, st]) => Math.round((st.correct / Math.max(1, st.total)) * 100) >= 70);
    const weak = entries.filter(([, st]) => Math.round((st.correct / Math.max(1, st.total)) * 100) < 70);

    card.append(el("h3", { style: "margin:0;" }, tr("Student Performance Report (Real Activity)", "छात्र प्रदर्शन रिपोर्ट (वास्तविक गतिविधि)")));
    const statsRow = el("div", { class: "grid-3" });
    [
      [tr("Quizzes Taken", "दिए गए क्विज़"), String(totalAttempts)],
      [tr("Avg Accuracy", "औसत सटीकता"), `${avgAcc}%`],
      [tr("Chapters Done", "पूर्ण अध्याय"), String(completedCount)]
    ].forEach(([lbl, val]) => {
      const box = el("div", { class: "card", style: "padding:12px;text-align:center;box-shadow:none;" });
      box.append(el("div", { style: "font-size:20px;font-weight:800;color:var(--primary);" }, val), el("div", { class: "muted", style: "font-size:12px;" }, lbl));
      statsRow.append(box);
    });
    card.append(statsRow);

    if (!entries.length) {
      card.append(el("p", { class: "muted", style: "margin:0;" }, tr("Take a quiz to populate your real strong vs weak subject breakdown.", "अपने मज़बूत व कमज़ोर विषय देखने के लिए एक क्विज़ दें।")));
      return;
    }
    if (weak.length) {
      card.append(el("strong", { style: "color:var(--danger);font-size:13px;" }, tr("Needs Practice (< 70%)", "अभ्यास आवश्यक (< 70%)")));
      weak.forEach(([sub, st]) => {
        const pct = Math.round((st.correct / Math.max(1, st.total)) * 100);
        const r = el("div", { class: "row-between", style: "font-size:13px;" });
        r.append(el("span", {}, sub), el("strong", { style: "color:var(--danger);" }, `${pct}% (${st.correct}/${st.total})`));
        card.append(r);
      });
    }
    if (strong.length) {
      card.append(el("strong", { style: "color:var(--success);font-size:13px;" }, tr("Strong Topics (≥ 70%)", "मज़बूत विषय (≥ 70%)")));
      strong.forEach(([sub, st]) => {
        const pct = Math.round((st.correct / Math.max(1, st.total)) * 100);
        const r = el("div", { class: "row-between", style: "font-size:13px;" });
        r.append(el("span", {}, sub), el("strong", { style: "color:var(--success);" }, `${pct}% (${st.correct}/${st.total})`));
        card.append(r);
      });
    }
  }

  function openLibraryModal() {
    $("libraryModal").classList.remove("hidden");
    renderLibraryModal();
  }

  function renderLibraryModal() {
    const tabsHost = $("libraryTabs");
    const body = $("libraryBody");
    if (!tabsHost || !body) return;
    const tabs = [
      { id: "SAVED_AI", en: "Saved AI", hi: "सहेजे उत्तर" },
      { id: "NOTES", en: "Notes", hi: "नोट्स" },
      { id: "BOOKMARKS", en: "Bookmarks", hi: "बुकमार्क" },
      { id: "FORMULAS", en: "Formulas", hi: "सूत्र" },
      { id: "TESTS", en: "Tests", hi: "टेस्ट" },
      { id: "OFFLINE", en: "Completed", hi: "पूर्ण अध्याय" }
    ];
    tabsHost.replaceChildren();
    tabs.forEach((t) => {
      const chip = el("button", { class: `chip ${activeLibraryTab === t.id ? "active" : ""}`, type: "button" }, state.lang === "HI" ? t.hi : t.en);
      chip.addEventListener("click", () => { activeLibraryTab = t.id; renderLibraryModal(); });
      tabsHost.append(chip);
    });

    const q = ($("librarySearchInput")?.value || "").trim().toLowerCase();
    body.replaceChildren();

    if (activeLibraryTab === "SAVED_AI") {
      const items = (state.savedAiAnswers || []).filter((x) => !q || `${x.title} ${x.text}`.toLowerCase().includes(q));
      if (!items.length) return body.append(el("p", { class: "muted" }, tr("No saved AI answers yet. Tap Save Answer under any AI Teacher reply.", "अभी कोई सहेजा उत्तर नहीं है। किसी भी AI उत्तर के नीचे Save Answer दबाएँ।")));
      items.forEach((item) => {
        const card = el("div", { class: "card stack", style: "padding:12px;" });
        const top = el("div", { class: "row-between" });
        top.append(el("strong", {}, item.title), el("span", { class: "muted", style: "font-size:11px;" }, item.date || ""));
        const del = el("button", { class: "mini-action-btn", type: "button" }, tr("Delete", "हटाएँ"));
        del.addEventListener("click", () => {
          state.savedAiAnswers = state.savedAiAnswers.filter((x) => x.id !== item.id);
          saveState();
          renderLibraryModal();
          renderStudyMission();
        });
        card.append(top, el("div", { style: "font-size:13px;white-space:pre-wrap;" }, item.text), del);
        body.append(card);
      });
    } else if (activeLibraryTab === "NOTES") {
      const items = (state.savedNotes || []).filter((x) => !q || `${x.title} ${x.content}`.toLowerCase().includes(q));
      if (!items.length) return body.append(el("p", { class: "muted" }, tr("No personal notes yet. Use Make Flashcards on any AI reply to save notes here.", "अभी कोई व्यक्तिगत नोट्स नहीं हैं।")));
      items.forEach((n) => {
        const card = el("div", { class: "card stack", style: "padding:12px;" });
        card.append(el("strong", {}, n.title), el("div", { class: "muted", style: "font-size:12.5px;" }, n.content));
        const actions = el("div", { class: "row" });
        const fc = el("button", { class: "mini-action-btn", type: "button" }, `🗂️ ${tr("Make Flashcards", "फ़्लैशकार्ड बनाएँ")}`);
        fc.addEventListener("click", () => { $("libraryModal").classList.add("hidden"); generateFlashcardsFromText(n.content); });
        const del = el("button", { class: "mini-action-btn", type: "button" }, tr("Delete", "हटाएँ"));
        del.addEventListener("click", () => {
          state.savedNotes = state.savedNotes.filter((x) => x.id !== n.id);
          saveState();
          renderLibraryModal();
        });
        actions.append(fc, del);
        card.append(actions);
        body.append(card);
      });
    } else if (activeLibraryTab === "BOOKMARKS") {
      const chs = notesData.chapters.filter((c) => state.bookmarkedIds.includes(c.id) && (!q || `${bi(c.title)} ${bi(c.subject)}`.toLowerCase().includes(q)));
      if (!chs.length) return body.append(el("p", { class: "muted" }, tr("No bookmarked chapters yet.", "अभी कोई बुकमार्क अध्याय नहीं है।")));
      chs.forEach((ch) => {
        const btn = el("button", { class: "roadmap-step", type: "button" });
        btn.append(el("strong", { style: "flex:1;" }, `${bi(ch.subject)} • ${bi(ch.title)}`), el("span", {}, "→"));
        btn.addEventListener("click", () => { $("libraryModal").classList.add("hidden"); openChapterModal(ch); });
        body.append(btn);
      });
    } else if (activeLibraryTab === "FORMULAS") {
      const chs = notesData.chapters.filter((c) => Array.isArray(c.formulas) && c.formulas.length && (!q || `${bi(c.title)} ${bi(c.subject)}`.toLowerCase().includes(q)));
      if (!chs.length) return body.append(el("p", { class: "muted" }, tr("No formula sheets matched your search.", "कोई सूत्र शीट नहीं मिली।")));
      chs.forEach((ch) => {
        const card = el("div", { class: "card stack", style: "padding:12px;" });
        card.append(el("strong", {}, `${bi(ch.subject)} — ${bi(ch.title)}`));
        ch.formulas.forEach((f) => card.append(el("div", { class: "flashcard-box" }, bi(f))));
        body.append(card);
      });
    } else if (activeLibraryTab === "TESTS") {
      const items = state.quizAttempts || [];
      if (!items.length) return body.append(el("p", { class: "muted" }, tr("No previous tests recorded yet.", "अभी कोई पिछला टेस्ट नहीं है।")));
      items.forEach((a) => {
        const row = el("div", { class: "card row-between", style: "padding:12px;" });
        row.append(
          el("div", {}, `${a.subject || "ALL"} • ${a.date || ""}`),
          el("strong", { style: `color:${a.accuracy >= 70 ? "var(--success)" : "var(--danger)"}` }, `${a.score}/${a.total} (${a.accuracy}%)`)
        );
        body.append(row);
      });
    } else {
      const chs = notesData.chapters.filter((c) => state.completedIds.includes(c.id));
      if (!chs.length) return body.append(el("p", { class: "muted" }, tr("No completed chapters yet.", "अभी कोई पूर्ण अध्याय नहीं है।")));
      chs.forEach((ch) => {
        const btn = el("button", { class: "roadmap-step done", type: "button" });
        btn.append(el("strong", { style: "flex:1;" }, `✓ ${bi(ch.subject)} • ${bi(ch.title)}`), el("span", {}, "→"));
        btn.addEventListener("click", () => { $("libraryModal").classList.add("hidden"); openChapterModal(ch); });
        body.append(btn);
      });
    }
  }

  function buildPreExamRevisionPlan() {
    const weak = getWeakSubjectKey();
    const subjects = weak
      ? [weak.name, "Mathematics", "Science", "English", "Social Science"]
      : ["Mathematics", "Science", "English", "Hindi", "Social Science"];
    const baseDay = new Date().getDay() === 0 ? 6 : new Date().getDay() - 1;
    let added = 0;
    for (let i = 0; i < 5; i++) {
      const day = (baseDay + i) % 7;
      const subj = subjects[i % subjects.length];
      const title = `Revision: ${subj} Key Concepts`;
      if (!state.plannerSlots.some((s) => s.title === title && s.day === day)) {
        state.plannerSlots.push({
          id: `rev_${Date.now()}_${i}`,
          title,
          subject: subj,
          day,
          time: "06:30 - 07:30 PM",
          done: false
        });
        added++;
      }
    }
    saveState();
    renderPlanner();
    renderStudyMission();
    const b = $("globalBanner");
    if (b) {
      b.className = "banner info";
      b.textContent = added > 0
        ? tr(`Added ${added} focused revision slots to your planner!`, `आपके प्लानर में ${added} रिवीज़न सत्र जोड़े गए!`)
        : tr("Your revision plan already covers the next 5 days.", "अगले 5 दिनों का रिवीज़न प्लान पहले से मौजूद है।");
      b.classList.remove("hidden");
      setTimeout(() => b.classList.add("hidden"), 4000);
    }
  }

  function renderSearch() {
    const q = $("globalSearch").value.trim().toLowerCase();
    const box = $("searchResults");
    if (!q) { box.classList.add("hidden"); return; }
    const hits = notesData.chapters.filter((ch) =>
      `${ch.title?.en || ""} ${ch.title?.hi || ""} ${ch.subject?.en || ""} ${ch.subject?.hi || ""} ${ch.summary?.en || ""}`.toLowerCase().includes(q)
    ).slice(0, 6);
    box.replaceChildren();
    box.classList.remove("hidden");
    if (!hits.length) {
      box.append(el("div", { class: "muted" }, tr("No matching chapters found.", "कोई मेल खाता अध्याय नहीं मिला।")));
      return;
    }
    hits.forEach((ch) => {
      const item = el("button", { class: "quiz-opt", type: "button", style: "margin:0;" }, `${bi(ch.subject)} — ${bi(ch.title)}`);
      item.addEventListener("click", () => openChapterModal(ch));
      box.append(item);
    });
  }

  function renderAll() {
    renderStats();
    updateAiContinueBtn();
    renderStudyMission();
    renderContinueLearning();
    renderDailyLearning();
    renderHomeSubjects();
    renderStudyTools();
    renderSyllabus();
    renderSmartRoadmap();
    renderNotes();
    renderPapers();
    renderGovtGuides();
    renderAiStudio();
    if (!quizSession) startQuiz("ALL");
    else renderQuiz();
    renderPlanner();
    renderProfile();
  }

  async function init() {
    applyTheme();
    try {
      const [nRes, qRes, pRes] = await Promise.all([
        fetch("./data/class10-notes.json"),
        fetch("./data/class10-quizzes.json"),
        fetch("./data/class10-pyqs.json")
      ]);
      notesData = await nRes.json();
      quizData = await qRes.json();
      pyqData = await pRes.json();
    } catch {
      const b = $("globalBanner");
      b.textContent = "Could not load JSON data. Run this folder through a local HTTP server (e.g. npx serve .) or deploy to GitHub Pages / Vercel / Netlify.";
      b.classList.remove("hidden");
    }

    // Listeners
    document.querySelectorAll(".nav-btn").forEach((b) => b.addEventListener("click", () => switchTab(b.getAttribute("data-tab"))));
    document.querySelectorAll("[data-goto]").forEach((b) => b.addEventListener("click", () => switchTab(b.getAttribute("data-goto"))));
    document.querySelectorAll("[data-goto-sub]").forEach((b) => {
      b.addEventListener("click", () => {
        const sub = b.getAttribute("data-goto-sub");
        switchTab("learn");
        switchLearnSub(sub === "mpboard" ? "papers" : sub === "govt" ? "govt" : "syllabus");
      });
    });
    document.querySelectorAll("[data-learn-mode]").forEach((b) => b.addEventListener("click", () => switchLearnSub(b.getAttribute("data-learn-mode"))));
    document.querySelectorAll("[data-tests-mode]").forEach((b) => b.addEventListener("click", () => switchTestsSub(b.getAttribute("data-tests-mode"))));

    $("themeToggle").addEventListener("click", () => {
      state.theme = state.theme === "dark" ? "light" : "dark";
      saveState();
      applyTheme();
    });
    $("langToggle").addEventListener("click", () => {
      state.lang = state.lang === "EN" ? "HI" : "EN";
      saveState();
      applyLanguage();
    });
    if ($("profileAvatarBtn")) {
      $("profileAvatarBtn").addEventListener("click", () => switchTab("profile"));
    }
    if ($("notifBtn")) {
      $("notifBtn").addEventListener("click", () => {
        const b = $("globalBanner");
        b.className = "banner info";
        b.textContent = tr(
          "All caught up! Use Smart Study Planner inside Tests to track daily goals.",
          "सभी अपडेट पढ़ लिए गए। दैनिक लक्ष्य जोड़ने हेतु टेस्ट → स्टडी प्लानर खोलें।"
        );
        setTimeout(() => b.classList.add("hidden"), 4200);
      });
    }
    if ($("aiContinueBtn")) {
      $("aiContinueBtn").addEventListener("click", () => switchTab("ai"));
    }
    document.querySelectorAll("[data-search]").forEach((btn) => {
      btn.addEventListener("click", () => {
        $("globalSearch").value = btn.getAttribute("data-search") || "";
        renderSearch();
      });
    });
    document.querySelectorAll("[data-ai-quick]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const kind = btn.getAttribute("data-ai-quick");
        if (kind === "lang") {
          state.lang = state.lang === "EN" ? "HI" : "EN";
          saveState();
          applyLanguage();
          return;
        }
        if (kind === "steps") activeAiMode = "STEP_BY_STEP";
        switchTab("ai");
        renderAiStudio();
        if (kind === "photo") {
          $("aiInput").value = tr("Describe your photo question here to solve step-by-step: ", "अपने फ़ोटो प्रश्न को यहाँ लिखें: ");
        }
        $("aiInput").focus();
      });
    });
    $("globalSearch").addEventListener("input", renderSearch);
    $("aiForm").addEventListener("submit", sendAiPrompt);
    $("aiRetryBtn").addEventListener("click", () => {
      if (lastAiPrompt) executeAiRequest(lastAiPrompt, false);
    });
    $("aiClearChatBtn").addEventListener("click", () => {
      state.chatHistory = [];
      lastAiPrompt = "";
      $("aiStatusBanner").classList.add("hidden");
      saveState();
      renderAiStudio();
    });
    $("timedToggle").addEventListener("change", () => startQuiz(activeQuizSubject));

    if ($("homeOpenLibraryBtn")) $("homeOpenLibraryBtn").addEventListener("click", openLibraryModal);
    if ($("profileOpenLibraryBtn")) $("profileOpenLibraryBtn").addEventListener("click", openLibraryModal);
    if ($("homeOpenPathBtn")) {
      $("homeOpenPathBtn").addEventListener("click", () => {
        switchTab("learn");
        switchLearnSub("roadmap");
        renderSmartRoadmap();
      });
    }
    if ($("libraryCloseBtn")) $("libraryCloseBtn").addEventListener("click", () => $("libraryModal").classList.add("hidden"));
    if ($("librarySearchInput")) $("librarySearchInput").addEventListener("input", renderLibraryModal);
    if ($("autoRevisionPlanBtn")) $("autoRevisionPlanBtn").addEventListener("click", buildPreExamRevisionPlan);
    if ($("aiLevelSelect")) {
      $("aiLevelSelect").addEventListener("change", (ev) => {
        state.learningLevel = ev.target.value || "AUTO";
        saveState();
      });
    }
    const onMemoryToggle = (checked) => {
      state.aiMemoryEnabled = !!checked;
      saveState();
      renderAiStudio();
    };
    if ($("aiMemoryToggle")) $("aiMemoryToggle").addEventListener("change", (ev) => onMemoryToggle(ev.target.checked));
    if ($("profileMemoryToggle")) $("profileMemoryToggle").addEventListener("change", (ev) => onMemoryToggle(ev.target.checked));
    if ($("aiClearMemoryBtn")) {
      $("aiClearMemoryBtn").addEventListener("click", () => {
        state.aiMemorySummary = "";
        saveState();
        renderAiStudio();
      });
    }

    $("addSlotBtn").addEventListener("click", () => {
      const title = $("slotTitle").value.trim();
      if (!title) return;
      state.plannerSlots.push({
        id: `s_${Date.now()}`,
        title,
        subject: $("slotSubject").value.trim() || "General",
        day: Number($("slotDay").value || 0),
        time: $("slotTime").value.trim() || "06:00 - 07:00 PM",
        done: false
      });
      $("slotTitle").value = "";
      saveState();
      renderPlanner();
      renderStudyMission();
    });

    $("modalCloseBtn").addEventListener("click", () => $("noteModal").classList.add("hidden"));
    $("modalPrintBtn").addEventListener("click", () => window.print());
    if ($("modalShareBtn")) {
      $("modalShareBtn").addEventListener("click", async () => {
        if (!currentModalChapter) return;
        const txt = `SM GYAN Study Note — ${bi(currentModalChapter.subject)}: ${bi(currentModalChapter.title)}\n${bi(currentModalChapter.summary)}\nCode: ${ensureReferralCode()}`;
        await shareTextWithFallback(txt, tr("Study note copied!", "स्टडी नोट कॉपी हो गया!"));
      });
    }
    if ($("homeHomeworkBtn")) {
      $("homeHomeworkBtn").addEventListener("click", () => {
        activeAiMode = "STEP_BY_STEP";
        switchTab("ai");
        renderAiStudio();
        const cls = $("aiClassSelect")?.value || "Class 10 MP Board";
        $("aiInput").value = tr(
          `Help me solve my ${cls} homework step-by-step: `,
          `मेरा ${cls} होमवर्क स्टेप-बाय-स्टेप हल करने में मदद करें: `
        );
        $("aiInput").focus();
      });
    }
    if ($("shareReferralBtn")) {
      $("shareReferralBtn").addEventListener("click", async () => {
        const code = ensureReferralCode();
        const msg = tr(
          `Join me on SM GYAN — free Classes 1–12 & 11 Govt Exams AI study app! Invite Code: ${code}`,
          `SM GYAN के साथ जुड़ें — कक्षा 1–12 व 11 सरकारी परीक्षाओं का AI अध्ययन ऐप! कोड: ${code}`
        );
        await shareTextWithFallback(msg, tr("Invite code copied!", "रेफ़रल कोड कॉपी हो गया!"));
      });
    }
    $("modalBookmarkBtn").addEventListener("click", () => {
      if (!currentModalChapter) return;
      const id = currentModalChapter.id;
      if (state.bookmarkedIds.includes(id)) state.bookmarkedIds = state.bookmarkedIds.filter((x) => x !== id);
      else state.bookmarkedIds.push(id);
      saveState();
      openChapterModal(currentModalChapter);
    });
    $("printSummaryBtn").addEventListener("click", () => window.print());
    $("clearDataBtn").addEventListener("click", () => {
      if (confirm(tr("Clear all local SM GYAN progress in this browser?", "इस ब्राउज़र का सारा SM GYAN डेटा हटाएँ?"))) {
        localStorage.removeItem(STORE_KEY);
        state = defaultState();
        applyTheme();
        applyLanguage();
      }
    });

    setupPwa();
    applyLanguage();
    setTimeout(() => {
      $("splash").classList.add("hidden");
      $("app").classList.remove("hidden");
    }, 650);
  }

  function setupPwa() {
    const offlineBanner = $("offlineBanner");
    const installBtn = $("installAppBtn");
    let deferredPrompt = null;

    const updateOnlineUi = () => {
      if (!offlineBanner) return;
      if (navigator.onLine === false) {
        offlineBanner.textContent = tr(
          "Offline mode: Cached lessons, notes & quizzes still work. Live AI requires internet.",
          "ऑफ़लाइन मोड: कैश्ड पाठ, नोट्स व क्विज़ उपलब्ध हैं। लाइव AI के लिए इंटरनेट ज़रूरी है।"
        );
        offlineBanner.classList.remove("hidden");
      } else {
        offlineBanner.classList.add("hidden");
      }
    };
    window.addEventListener("online", updateOnlineUi);
    window.addEventListener("offline", updateOnlineUi);
    updateOnlineUi();

    window.addEventListener("beforeinstallprompt", (ev) => {
      ev.preventDefault();
      deferredPrompt = ev;
      if (installBtn) {
        installBtn.textContent = tr("⬇ Install", "⬇ इंस्टॉल");
        installBtn.classList.remove("hidden");
      }
    });

    if (installBtn) {
      installBtn.addEventListener("click", async () => {
        if (!deferredPrompt) return;
        deferredPrompt.prompt();
        await deferredPrompt.userChoice.catch(() => null);
        deferredPrompt = null;
        installBtn.classList.add("hidden");
      });
    }

    window.addEventListener("appinstalled", () => {
      deferredPrompt = null;
      if (installBtn) installBtn.classList.add("hidden");
    });

    if ("serviceWorker" in navigator && (location.protocol === "https:" || location.hostname === "localhost" || location.hostname === "127.0.0.1")) {
      navigator.serviceWorker.register("./sw.js", { scope: "./" }).catch(() => {});
    }
  }

  document.addEventListener("DOMContentLoaded", init);
})();
