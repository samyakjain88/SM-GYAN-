(() => {
  "use strict";

  const STORE_KEY = "sm_gyan_web_v2";
  const I18N = {
    EN: {
      tagline: "Learn Smart. Achieve More.",
      brandSub: "Learn Smart. Achieve More.",
      navHome: "Home",
      navLearn: "Learn",
      navAi: "AI Teacher",
      navTests: "Tests",
      navProfile: "Profile",
      heroBadge: "School • MP Board • Govt Exams",
      heroTitle: "SM GYAN Bilingual Study Hub",
      heroDesc: "Class 10 Syllabus Tracker, chapter notes, formulas, sample papers, timed quizzes, study planner, and 6-mode Gemini AI Teacher — in Hindi & English.",
      ctaLearn: "Open Learn Hub",
      ctaAi: "Ask AI Teacher",
      statChapters: "Chapters Done",
      statXp: "XP Points",
      statBest: "Best Accuracy",
      statStreak: "Study Streak",
      sectionsHeading: "Three Study Sections",
      tagSchool: "Classes 9–12",
      schoolTitle: "School Study",
      schoolSub: "Class 10 syllabus tracker, notes, formulas & bookmarks.",
      tagBoard: "MP Board Special",
      boardTitle: "Blueprint & Sample Papers",
      boardSub: "Sample question papers & chapter weightage overview.",
      tagSample: "Sample Guides",
      govtTitle: "Government Exams",
      govtSub: "SSC, Railway, Banking, Police, MP Patwari, MPPSC & Other.",
      subjectsHeading: "Class 10 Subjects",
      learnTitle: "Learn Hub",
      learnSub: "Syllabus tracker, sample notes, MP Board papers & Govt Exam guides",
      learnSyllabus: "Class 10 Syllabus",
      learnNotes: "Chapter Notes",
      learnPapers: "Sample Papers",
      learnGovt: "Govt Exams",
      aiTitle: "Gemini AI Teacher",
      aiSub: "Runs securely via /api/ai-tutor server proxy (Vercel / Netlify)",
      aiSafeBadge: "No API Key in Browser",
      sendBtn: "Send",
      testsQuiz: "Tests & Quizzes",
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
      planPreviewDesc: "No payments, subscriptions, or ads are active on this web app. All core study tools remain free until explicitly enabled by the owner."
    },
    HI: {
      tagline: "स्मार्ट सीखें। अधिक हासिल करें।",
      brandSub: "स्मार्ट सीखें। अधिक हासिल करें।",
      navHome: "होम",
      navLearn: "सीखें",
      navAi: "AI गुरु",
      navTests: "टेस्ट",
      navProfile: "प्रोफ़ाइल",
      heroBadge: "स्कूल • एमपी बोर्ड • सरकारी परीक्षा",
      heroTitle: "SM GYAN द्विभाषी अध्ययन केंद्र",
      heroDesc: "कक्षा 10 सिलेबस ट्रैकर, अध्याय नोट्स, सूत्र, सैंपल पेपर, टाइम्ड क्विज़, स्टडी प्लानर और 6-मोड Gemini AI गुरु — हिंदी व अंग्रेज़ी में।",
      ctaLearn: "अध्ययन केंद्र खोलें",
      ctaAi: "AI गुरु से पूछें",
      statChapters: "पूर्ण अध्याय",
      statXp: "XP अंक",
      statBest: "सर्वोच्च सटीकता",
      statStreak: "अध्ययन स्ट्रीक",
      sectionsHeading: "तीन प्रमुख अध्ययन सेक्शन",
      tagSchool: "कक्षा 9–12",
      schoolTitle: "स्कूल अध्ययन",
      schoolSub: "कक्षा 10 सिलेबस ट्रैकर, नोट्स, सूत्र और बुकमार्क।",
      tagBoard: "एमपी बोर्ड विशेष",
      boardTitle: "ब्लूप्रिंट व सैंपल पेपर",
      boardSub: "सैंपल प्रश्नपत्र और अध्याय अंक भार विवरण।",
      tagSample: "सैंपल गाइड",
      govtTitle: "सरकारी परीक्षाएँ",
      govtSub: "SSC, रेलवे, बैंकिंग, पुलिस, MP पटवारी, MPPSC व अन्य।",
      subjectsHeading: "कक्षा 10 विषय",
      learnTitle: "अध्ययन केंद्र",
      learnSub: "सिलेबस ट्रैकर, सैंपल नोट्स, एमपी बोर्ड पेपर व सरकारी परीक्षा गाइड",
      learnSyllabus: "कक्षा 10 सिलेबस",
      learnNotes: "अध्याय नोट्स",
      learnPapers: "सैंपल पेपर",
      learnGovt: "सरकारी परीक्षा",
      aiTitle: "Gemini AI गुरु",
      aiSub: "/api/ai-tutor सर्वर प्रॉक्सी से सुरक्षित संचालित (Vercel / Netlify)",
      aiSafeBadge: "ब्राउज़र में API कुंजी नहीं",
      sendBtn: "भेजें",
      testsQuiz: "टेस्ट व क्विज़",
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
      planPreviewDesc: "इस वेब ऐप में कोई भुगतान, सब्सक्रिप्शन या विज्ञापन सक्रिय नहीं है। सभी अध्ययन सुविधाएँ निशुल्क हैं।"
    }
  };

  const AI_MODES = [
    { id: "EXPLAIN_SIMPLY", en: "Explain Simply", hi: "सरल भाषा" },
    { id: "STEP_BY_STEP", en: "Step-by-Step", hi: "चरण-दर-चरण" },
    { id: "SHORT_ANSWER", en: "Short Answer", hi: "संक्षिप्त" },
    { id: "DETAILED_ANSWER", en: "Detailed", hi: "विस्तृत" },
    { id: "EXAM_PREP", en: "Exam Prep", hi: "परीक्षा टिप्स" },
    { id: "PRACTICE_HINTS", en: "With Hints", hi: "संकेत सहित" }
  ];

  const GOVT_GUIDES = [
    { name: { en: "SSC (CGL / CHSL / GD)", hi: "SSC (CGL / CHSL / GD)" }, stages: { en: "Tier 1 CBT → Tier 2 CBT", hi: "टियर 1 CBT → टियर 2 CBT" }, topics: { en: "Quant, Reasoning, English, GK & Computer", hi: "गणित, तर्कशक्ति, अंग्रेज़ी, GK व कंप्यूटर" } },
    { name: { en: "Railway (NTPC / Group D)", hi: "रेलवे (NTPC / ग्रुप D)" }, stages: { en: "CBT 1 → CBT 2 → Skill/PET", hi: "CBT 1 → CBT 2 → कौशल/PET" }, topics: { en: "Maths, General Intelligence, General Science & Current Affairs", hi: "गणित, तर्कशक्ति, विज्ञान व समसामयिकी" } },
    { name: { en: "Banking (IBPS / SBI)", hi: "बैंकिंग (IBPS / SBI)" }, stages: { en: "Prelims → Mains → Interview", hi: "प्रारंभिक → मुख्य → साक्षात्कार" }, topics: { en: "Quant Aptitude, Reasoning, English & Banking Awareness", hi: "संख्यात्मक योग्यता, तर्कशक्ति, अंग्रेज़ी व बैंकिंग जागरूकता" } },
    { name: { en: "MP Police Constable / SI", hi: "एमपी पुलिस आरक्षक / SI" }, stages: { en: "Written Exam → Physical Test", hi: "लिखित परीक्षा → शारीरिक दक्षता" }, topics: { en: "MP GK, Reasoning, Maths & General Science", hi: "म.प्र. GK, तर्कशक्ति, गणित व सामान्य विज्ञान" } },
    { name: { en: "MP Patwari & Group 2", hi: "एमपी पटवारी व ग्रुप 2" }, stages: { en: "Online Written CBT", hi: "ऑनलाइन लिखित परीक्षा" }, topics: { en: "Hindi, English, Maths, Computer, Science & Management", hi: "हिंदी, अंग्रेज़ी, गणित, कंप्यूटर व प्रबंधन" } },
    { name: { en: "MPPSC State Services", hi: "एमपीपीएससी राज्य सेवा" }, stages: { en: "Prelims (GS + CSAT) → Mains → Interview", hi: "प्रारंभिक → मुख्य → साक्षात्कार" }, topics: { en: "MP History/Geography, Polity, Economy & ICT", hi: "म.प्र. इतिहास/भूगोल, राजव्यवस्था व सूचना प्रौद्योगिकी" } },
    { name: { en: "Other State Exams (CPCT, TET, Forest Guard)", hi: "अन्य परीक्षाएँ (CPCT, TET, वन रक्षक)" }, stages: { en: "Written / Skill Test (Verify Official Notice)", hi: "लिखित / कौशल परीक्षा (आधिकारिक सूचना जाँचें)" }, topics: { en: "Hindi, English, Computer, GK & Aptitude", hi: "हिंदी, अंग्रेज़ी, कंप्यूटर, GK व गणित" } }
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
    chatHistory: []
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
  let quizSession = null;
  let timerHandle = null;
  let currentModalChapter = null;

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
    $("statChapters").textContent = `${done} / ${total}`;
    $("statXp").textContent = `${state.xp} XP`;
    $("statBest").textContent = `${state.bestAccuracy}%`;
    $("statStreak").textContent = `${state.streak}d`;
  }

  const chapterMatchesSubject = (ch, sId) =>
    ch.subjectId === sId || (ch.subject && (ch.subject.en === sId || ch.subject === sId));

  function renderHomeSubjects() {
    const grid = $("homeSubjectGrid");
    grid.replaceChildren();
    (notesData.meta.subjects || []).forEach((s) => {
      const chs = notesData.chapters.filter((c) => chapterMatchesSubject(c, s.id) || chapterMatchesSubject(c, s.en));
      const done = chs.filter((c) => state.completedIds.includes(c.id)).length;
      const pct = chs.length ? Math.round((done / chs.length) * 100) : 0;
      const card = el("div", { class: "card stack", style: "cursor:pointer" });
      card.append(
        el("div", { class: "row-between" }, ""),
      );
      const top = card.firstChild;
      top.append(el("strong", {}, state.lang === "HI" ? s.hi : s.en), el("span", { class: "pill-ai" }, `${pct}%`));
      card.append(el("span", { class: "muted" }, `${done} / ${chs.length} ${tr("chapters completed", "अध्याय पूर्ण")}`));
      const bar = el("div", { class: "progress-bar" });
      const fill = el("div", { class: "progress-fill", style: `width:${pct}%` });
      bar.append(fill);
      card.append(bar);
      card.addEventListener("click", () => {
        activeNoteSubject = s.id;
        switchTab("learn");
        switchLearnSub("notes");
        renderNotes();
      });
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
    root.append(el("div", { class: "banner info" }, tr("Sample exam guides. Verify latest eligibility, syllabus & dates from official commission websites.", "यह सैंपल गाइड है। नवीनतम योग्यता, सिलेबस व तिथियों हेतु आधिकारिक पोर्टल देखें।")));
    const grid = el("div", { class: "grid-2" });
    GOVT_GUIDES.forEach((g) => {
      const card = el("div", { class: "card stack" });
      const top = el("div", { class: "row-between" });
      top.append(el("strong", {}, bi(g.name)), el("span", { class: "pill-sample" }, tr("Sample", "सैंपल")));
      card.append(
        top,
        el("div", { class: "pill-blue", style: "align-self:flex-start;" }, bi(g.stages)),
        el("p", { class: "muted", style: "margin:0;" }, bi(g.topics))
      );
      grid.append(card);
    });
    root.append(grid);
  }

  function renderAiStudio() {
    const chips = $("aiModeChips");
    chips.replaceChildren();
    AI_MODES.forEach((m) => {
      const b = el("button", { class: `chip purple ${activeAiMode === m.id ? "active" : ""}`, type: "button" }, state.lang === "HI" ? m.hi : m.en);
      b.addEventListener("click", () => { activeAiMode = m.id; renderAiStudio(); });
      chips.append(b);
    });
    const box = $("aiChatBox");
    box.replaceChildren();
    if (!state.chatHistory.length) {
      box.append(el("div", { class: "muted", style: "text-align:center;padding:30px 12px;" }, tr("Choose a learning mode above and ask any doubt in Hindi or English!", "ऊपर शिक्षण मोड चुनें और हिंदी या अंग्रेज़ी में अपना प्रश्न पूछें!")));
    } else {
      state.chatHistory.forEach((m) => {
        box.append(el("div", { class: `bubble ${m.role === "user" ? "user" : "bot"}` }, m.text));
      });
      box.scrollTop = box.scrollHeight;
    }
  }

  async function sendAiPrompt(ev) {
    ev.preventDefault();
    const input = $("aiInput");
    const msg = input.value.trim();
    if (!msg) return;
    input.value = "";
    state.chatHistory.push({ role: "user", text: msg });
    saveState();
    renderAiStudio();

    const banner = $("aiStatusBanner");
    banner.classList.add("hidden");
    $("aiSendBtn").disabled = true;
    try {
      const res = await fetch("/api/ai-tutor", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ message: msg, language: state.lang, mode: activeAiMode })
      });
      const data = await res.json().catch(() => ({}));
      if (!res.ok || !data.reply) {
        banner.textContent = data.error || tr("Live AI requires deploying to Vercel/Netlify with GEMINI_API_KEY configured on the server.", "लाइव AI चलाने के लिए Vercel/Netlify पर GEMINI_API_KEY सर्वर पर सेट करें।");
        banner.classList.remove("hidden");
      } else {
        state.chatHistory.push({ role: "bot", text: data.reply });
        addXp(10);
      }
    } catch {
      banner.textContent = tr("Static preview (like GitHub Pages) cannot run serverless AI. Deploy on Vercel or Netlify with GEMINI_API_KEY.", "GitHub Pages जैसी स्टैटिक होस्टिंग पर सर्वरलेस AI नहीं चलता। लाइव AI हेतु Vercel या Netlify पर deploy करें।");
      banner.classList.remove("hidden");
    } finally {
      $("aiSendBtn").disabled = false;
      saveState();
      renderAiStudio();
    }
  }

  function startQuiz(subjectId = activeQuizSubject, customPool = null) {
    if (timerHandle) { clearInterval(timerHandle); timerHandle = null; }
    activeQuizSubject = subjectId;
    const pool = customPool || quizData.questions.filter((q) => subjectId === "ALL" || q.subjectId === subjectId).slice(0, 10);
    const timed = $("timedToggle").checked;
    quizSession = {
      questions: pool,
      idx: 0,
      picked: null,
      score: 0,
      done: false,
      timed,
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
    state.bestAccuracy = Math.max(state.bestAccuracy || 0, acc);
    const today = new Date().toISOString().slice(0, 10);
    if (state.lastQuizDate !== today) {
      state.streak = (state.streak || 0) + 1;
      state.lastQuizDate = today;
    }
    addXp(quizSession.score * 10 + 15);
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
      card.append(
        el("h2", { style: "margin:0;color:var(--primary);" }, `${quizSession.score} / ${total} (${pct}%)`),
        el("p", { class: "muted" }, tr("Great effort! Streak & XP updated.", "बहुत बढ़िया! स्ट्रीक और XP अपडेट हो गए।"))
      );
      const actions = el("div", { class: "row" });
      const restart = el("button", { class: "btn primary", type: "button" }, tr("Restart Quiz", "फिर से शुरू करें"));
      restart.addEventListener("click", () => startQuiz(activeQuizSubject));
      actions.append(restart);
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
      if (quizSession.timed) {
        const mm = String(Math.floor(quizSession.remaining / 60)).padStart(2, "0");
        const ss = String(quizSession.remaining % 60).padStart(2, "0");
        top.append(el("span", { class: "pill-ai" }, `${mm}:${ss}`));
      }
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
          } else if (!state.wrongIds.includes(q.id)) {
            state.wrongIds.push(q.id);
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
    renderHomeSubjects();
    renderSyllabus();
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
    $("globalSearch").addEventListener("input", renderSearch);
    $("aiForm").addEventListener("submit", sendAiPrompt);
    $("timedToggle").addEventListener("change", () => startQuiz(activeQuizSubject));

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
    });

    $("modalCloseBtn").addEventListener("click", () => $("noteModal").classList.add("hidden"));
    $("modalPrintBtn").addEventListener("click", () => window.print());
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

    applyLanguage();
    setTimeout(() => {
      $("splash").classList.add("hidden");
      $("app").classList.remove("hidden");
    }, 650);
  }

  document.addEventListener("DOMContentLoaded", init);
})();
