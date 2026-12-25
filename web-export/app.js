(() => {
  "use strict";

  const STORAGE_KEY = "sm_gyan_class10_state_v1";
  const AI_ENDPOINT = "/api/ai-tutor";

  const I18N = {
    EN: {
      splashSubtitle: "Class 10 MP Board & NCERT Bilingual Learning",
      brandSub: "Class 10 • MP Board",
      navHome: "Home",
      navNotes: "Notes",
      navQuizzes: "Quizzes",
      navPyqs: "PYQs",
      navTimetable: "Timetable",
      navAi: "AI Teacher",
      heroBadge: "MP Board & NCERT • 2025",
      heroTitle: "Class 10 Complete Study Hub",
      heroDesc: "All 6 core subjects with chapter notes, formulas, 30 bilingual MCQs, solved PYQs (2023–2025), study timetable, and Gemini AI Teacher.",
      ctaNotes: "Start Notes",
      ctaAi: "Ask AI Teacher",
      statChapters: "Chapters Done",
      statBookmarks: "Bookmarked",
      statBestScore: "Best Quiz Score",
      statStreak: "Quiz Streak",
      subjectsHeading: "All 6 Class 10 Subjects",
      tapToOpen: "Tap a subject to filter notes",
      blueprintHeading: "MP Board Class 10 Blueprint",
      notesTitle: "Chapter-wise Notes",
      notesSub: "Summaries, key points, formulas & MP Board exam tips",
      quizTitle: "Class 10 Bilingual Quiz",
      quizSub: "Instant explanations after every answer",
      quizReady: "Ready to test your preparation?",
      quizReadyDesc: "Pick a subject above or attempt a mixed practice quiz.",
      startQuiz: "Start Quiz",
      exitQuiz: "Exit",
      nextQuestion: "Next Question",
      retryQuiz: "Try Again",
      pyqTitle: "MP Board Solved PYQs (2023–2025)",
      pyqSub: "Tap any question to reveal its bilingual model answer",
      timetableTitle: "Study Timetable",
      timetableSub: "Saved locally on your device",
      addSlot: "Add Slot",
      aiTitle: "SM GYAN AI Teacher",
      aiSub: "Powered securely by Gemini serverless API (/api/ai-tutor)",
      aiNotice: "Set GEMINI_API_KEY in your Vercel or Netlify environment variables to enable live Gemini responses. Never put your key in frontend JS.",
      qpOhm: "Explain Ohm's Law",
      qpSurdas: "Surdas Ke Pad Summary",
      qpTrig: "Trigonometry Tips",
      sendBtn: "Send",
      allSubjects: "All Subjects",
      chaptersLabel: "chapters",
      marksLabel: "Marks",
      minLabel: "min",
      keyPoints: "Key Points",
      formulasRules: "Formulas / Key Rules",
      examTip: "MP Board Exam Tip",
      bookmark: "Bookmark",
      bookmarked: "Bookmarked",
      markComplete: "Mark Completed",
      completed: "Completed",
      noResults: "No chapters match your search.",
      noSlots: "No study slots yet. Add your first daily slot above.",
      modelAnswer: "Model Answer",
      aiWelcome: "Namaste! I am your SM GYAN Class 10 AI Teacher. Ask any Math, Science, Social Science, Hindi, English, or Sanskrit question.",
      aiThinking: "Thinking...",
      aiConfigErr: "AI server endpoint is not configured yet. Deploy this folder to Vercel or Netlify and set GEMINI_API_KEY in Environment Variables (see README.md).",
      searchPlaceholder: "Search chapters...",
      chatPlaceholder: "Ask any Class 10 doubt..."
    },
    HI: {
      splashSubtitle: "कक्षा 10 एमपी बोर्ड एवं एनसीईआरटी द्विभाषी अध्ययन",
      brandSub: "कक्षा 10 • एमपी बोर्ड",
      navHome: "होम",
      navNotes: "नोट्स",
      navQuizzes: "क्विज़",
      navPyqs: "PYQs",
      navTimetable: "समय-सारणी",
      navAi: "AI शिक्षक",
      heroBadge: "एमपी बोर्ड व एनसीईआरटी • 2025",
      heroTitle: "कक्षा 10 संपूर्ण अध्ययन केंद्र",
      heroDesc: "सभी 6 मुख्य विषयों के चैप्टर नोट्स, सूत्र, 30 द्विभाषी MCQ, हल PYQ पेपर (2023–2025), समय-सारणी और Gemini AI शिक्षक।",
      ctaNotes: "नोट्स पढ़ें",
      ctaAi: "AI शिक्षक से पूछें",
      statChapters: "पूर्ण अध्याय",
      statBookmarks: "बुकमार्क",
      statBestScore: "सर्वश्रेष्ठ स्कोर",
      statStreak: "क्विज़ स्ट्रीक",
      subjectsHeading: "कक्षा 10 के सभी 6 विषय",
      tapToOpen: "नोट्स देखने के लिए विषय चुनें",
      blueprintHeading: "एमपी बोर्ड कक्षा 10 ब्लूप्रिंट",
      notesTitle: "अध्यायवार नोट्स",
      notesSub: "सार, मुख्य बिंदु, सूत्र एवं एमपी बोर्ड परीक्षा टिप्स",
      quizTitle: "कक्षा 10 द्विभाषी क्विज़",
      quizSub: "हर उत्तर के तुरंत बाद सरल व्याख्या",
      quizReady: "क्या आप अपनी तैयारी जाँचने के लिए तैयार हैं?",
      quizReadyDesc: "ऊपर कोई विषय चुनें या मिश्रित अभ्यास क्विज़ शुरू करें।",
      startQuiz: "क्विज़ शुरू करें",
      exitQuiz: "बाहर निकलें",
      nextQuestion: "अगला प्रश्न",
      retryQuiz: "फिर प्रयास करें",
      pyqTitle: "एमपी बोर्ड हल PYQs (2023–2025)",
      pyqSub: "मॉडल उत्तर देखने के लिए किसी भी प्रश्न पर टैप करें",
      timetableTitle: "अध्ययन समय-सारणी",
      timetableSub: "आपके ब्राउज़र में सुरक्षित रूप से सहेजा गया",
      addSlot: "स्लॉट जोड़ें",
      aiTitle: "SM GYAN AI शिक्षक",
      aiSub: "सुरक्षित Gemini सर्वरलेस API (/api/ai-tutor) द्वारा संचालित",
      aiNotice: "लाइव Gemini उत्तर के लिए Vercel या Netlify के Environment Variables में GEMINI_API_KEY जोड़ें। अपनी कुंजी कभी भी फ्रंटएंड JS में न लिखें।",
      qpOhm: "ओम का नियम समझें",
      qpSurdas: "सूरदास के पद का सार",
      qpTrig: "त्रिकोणमिति टिप्स",
      sendBtn: "भेजें",
      allSubjects: "सभी विषय",
      chaptersLabel: "अध्याय",
      marksLabel: "अंक",
      minLabel: "मिनट",
      keyPoints: "मुख्य बिंदु",
      formulasRules: "सूत्र / मुख्य नियम",
      examTip: "एमपी बोर्ड परीक्षा टिप",
      bookmark: "बुकमार्क करें",
      bookmarked: "बुकमार्क किया गया",
      markComplete: "पूर्ण चिह्नित करें",
      completed: "पूर्ण",
      noResults: "आपकी खोज के अनुरूप कोई अध्याय नहीं मिला।",
      noSlots: "अभी कोई स्लॉट नहीं है। ऊपर से अपना पहला अध्ययन स्लॉट जोड़ें।",
      modelAnswer: "मॉडल उत्तर",
      aiWelcome: "नमस्ते! मैं आपका SM GYAN कक्षा 10 AI शिक्षक हूँ। गणित, विज्ञान, सामाजिक विज्ञान, हिंदी, अंग्रेज़ी या संस्कृत से जुड़ा कोई भी प्रश्न पूछें।",
      aiThinking: "उत्तर तैयार हो रहा है...",
      aiConfigErr: "AI सर्वर अभी सेटअप नहीं हुआ है। इस फ़ोल्डर को Vercel या Netlify पर डिप्लॉय करके Environment Variables में GEMINI_API_KEY जोड़ें (README.md देखें)।",
      searchPlaceholder: "अध्याय खोजें...",
      chatPlaceholder: "कक्षा 10 का कोई भी प्रश्न लिखें..."
    }
  };

  const SUBJECT_ICONS = {
    Mathematics: "📐",
    Science: "⚗️",
    "Social Science": "🌍",
    Hindi: "📜",
    English: "📖",
    Sanskrit: "🪔"
  };

  const DAYS = [
    { en: "Mon", hi: "सोम" },
    { en: "Tue", hi: "मंगल" },
    { en: "Wed", hi: "बुध" },
    { en: "Thu", hi: "गुरु" },
    { en: "Fri", hi: "शुक्र" },
    { en: "Sat", hi: "शनि" },
    { en: "Sun", hi: "रवि" }
  ];

  const defaultState = {
    lang: "EN",
    completedIds: [],
    bookmarkIds: [],
    bestQuizPercent: 0,
    streak: 0,
    slots: [
      { id: "slot_1", title: "Trigonometry Identities", subject: "Mathematics", day: 0, time: "17:30", done: false },
      { id: "slot_2", title: "Chemical Reactions Revision", subject: "Science", day: 1, time: "18:30", done: false }
    ]
  };

  let state = loadState();
  let data = { notes: null, quizzes: null, pyqs: null };
  let activeTab = "home";
  let noteSubject = "ALL";
  let quizSubject = "ALL";
  let pyqSubject = "ALL";
  let openChapterId = null;

  let quizSession = null;
  let chatHistory = [];

  function loadState() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (!raw) return { ...defaultState };
      const parsed = JSON.parse(raw);
      return {
        ...defaultState,
        ...parsed,
        completedIds: Array.isArray(parsed.completedIds) ? parsed.completedIds : [],
        bookmarkIds: Array.isArray(parsed.bookmarkIds) ? parsed.bookmarkIds : [],
        slots: Array.isArray(parsed.slots) ? parsed.slots : defaultState.slots
      };
    } catch {
      return { ...defaultState };
    }
  }

  function saveState() {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    } catch {
      // Ignore storage quota errors cleanly
    }
  }

  function t(key) {
    return (I18N[state.lang] && I18N[state.lang][key]) || I18N.EN[key] || key;
  }

  function bi(obj) {
    if (!obj) return "";
    return state.lang === "HI" ? (obj.hi || obj.en || "") : (obj.en || obj.hi || "");
  }

  function el(tag, className, text) {
    const node = document.createElement(tag);
    if (className) node.className = className;
    if (text !== undefined && text !== null) node.textContent = String(text);
    return node;
  }

  function clear(node) {
    while (node.firstChild) node.removeChild(node.firstChild);
  }

  function applyI18n() {
    document.querySelectorAll("[data-i18n]").forEach((node) => {
      node.textContent = t(node.dataset.i18n);
    });
    document.getElementById("noteSearch").placeholder = t("searchPlaceholder");
    document.getElementById("chatInput").placeholder = t("chatPlaceholder");
    document.querySelectorAll("#langToggle .lang-opt").forEach((span) => {
      span.classList.toggle("active", span.dataset.lang === state.lang);
    });
    document.documentElement.lang = state.lang === "HI" ? "hi" : "en";
  }

  function setTab(tab) {
    activeTab = tab;
    document.querySelectorAll(".tab-panel").forEach((sec) => {
      sec.classList.toggle("active", sec.id === `tab-${tab}`);
    });
    document.querySelectorAll("[data-tab]").forEach((btn) => {
      btn.classList.toggle("active", btn.dataset.tab === tab);
    });
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  function getSubjects() {
    return (data.notes && data.notes.meta && data.notes.meta.subjects) || [];
  }

  function renderStats() {
    const total = (data.notes && data.notes.chapters.length) || 0;
    document.getElementById("statCompleted").textContent = `${state.completedIds.length} / ${total}`;
    document.getElementById("statBookmarks").textContent = String(state.bookmarkIds.length);
    document.getElementById("statQuizBest").textContent = `${state.bestQuizPercent}%`;
    document.getElementById("statStreak").textContent = String(state.streak);
  }

  function renderHome() {
    renderStats();
    const subjectWrap = document.getElementById("subjectCards");
    clear(subjectWrap);
    const chapters = (data.notes && data.notes.chapters) || [];

    getSubjects().forEach((subj) => {
      const count = chapters.filter((c) => c.subject.en === subj.id).length;
      const card = el("button", "subject-card");
      card.type = "button";
      card.appendChild(el("div", "subject-icon", SUBJECT_ICONS[subj.id] || "📘"));
      card.appendChild(el("div", "subject-name", state.lang === "HI" ? subj.hi : subj.en));
      card.appendChild(el("div", "subject-meta", `${count} ${t("chaptersLabel")}`));
      card.addEventListener("click", () => {
        noteSubject = subj.id;
        renderNotes();
        setTab("notes");
      });
      subjectWrap.appendChild(card);
    });

    const bpWrap = document.getElementById("blueprintList");
    clear(bpWrap);
    ((data.notes && data.notes.blueprints) || []).forEach((bp) => {
      const card = el("div", "surface-card");
      const top = el("div", "card-top");
      top.appendChild(el("span", "badge-soft", bi(bp.subject)));
      top.appendChild(el("span", "badge-outline", `${bp.marks} ${t("marksLabel")}`));
      card.appendChild(top);
      card.appendChild(el("h4", "note-title", bi(bp.unitName)));
      card.appendChild(el("p", "muted", bi(bp.questionBreakdown)));
      bpWrap.appendChild(card);
    });
  }

  function renderSubjectChips(containerId, current, onSelect) {
    const wrap = document.getElementById(containerId);
    clear(wrap);
    const items = [{ id: "ALL", en: t("allSubjects"), hi: t("allSubjects") }, ...getSubjects()];
    items.forEach((subj) => {
      const btn = el("button", `chip${current === subj.id ? " active" : ""}`, state.lang === "HI" ? subj.hi : subj.en);
      btn.type = "button";
      btn.setAttribute("role", "tab");
      btn.setAttribute("aria-selected", String(current === subj.id));
      btn.addEventListener("click", () => onSelect(subj.id));
      wrap.appendChild(btn);
    });
  }

  function renderNotes() {
    renderSubjectChips("notesSubjectChips", noteSubject, (id) => {
      noteSubject = id;
      renderNotes();
    });
    const list = document.getElementById("notesList");
    clear(list);
    const q = (document.getElementById("noteSearch").value || "").trim().toLowerCase();
    const chapters = ((data.notes && data.notes.chapters) || []).filter((ch) => {
      const matchSubj = noteSubject === "ALL" || ch.subject.en === noteSubject;
      const hay = `${ch.title.en} ${ch.title.hi} ${ch.summary.en} ${ch.summary.hi} ${ch.subject.en} ${ch.subject.hi}`.toLowerCase();
      return matchSubj && (!q || hay.includes(q));
    });

    if (!chapters.length) {
      list.appendChild(el("div", "surface-card muted", t("noResults")));
      return;
    }

    chapters.forEach((ch) => {
      const isDone = state.completedIds.includes(ch.id);
      const isFav = state.bookmarkIds.includes(ch.id);
      const card = el("article", "surface-card note-card");
      const top = el("div", "card-top");
      top.appendChild(el("span", `badge-soft${isDone ? " badge-done" : ""}`, `${bi(ch.subject)} • Ch ${ch.chapterNumber}`));
      top.appendChild(el("span", "badge-outline", `${isFav ? "★ " : ""}${ch.estimatedMinutes} ${t("minLabel")}`));
      card.appendChild(top);
      card.appendChild(el("h3", "note-title", bi(ch.title)));
      card.appendChild(el("p", "note-summary", bi(ch.summary)));
      card.addEventListener("click", () => openChapter(ch.id));
      list.appendChild(card);
    });
  }

  function openChapter(id) {
    const ch = ((data.notes && data.notes.chapters) || []).find((c) => c.id === id);
    if (!ch) return;
    openChapterId = id;
    document.getElementById("modalMeta").textContent = `${bi(ch.subject)} • Ch ${ch.chapterNumber} • ${ch.estimatedMinutes} ${t("minLabel")}`;
    document.getElementById("modalTitle").textContent = bi(ch.title);

    const body = document.getElementById("modalBody");
    clear(body);
    body.appendChild(el("p", "", bi(ch.summary)));

    const kpBlock = el("div", "detail-block");
    kpBlock.appendChild(el("h4", "", t("keyPoints")));
    const ul = el("ul");
    ch.keyPoints.forEach((pt) => ul.appendChild(el("li", "", bi(pt))));
    kpBlock.appendChild(ul);
    body.appendChild(kpBlock);

    if (ch.formulas && ch.formulas.length) {
      const fBlock = el("div", "detail-block");
      fBlock.appendChild(el("h4", "", t("formulasRules")));
      const ful = el("ul");
      ch.formulas.forEach((fm) => ful.appendChild(el("li", "", bi(fm))));
      fBlock.appendChild(ful);
      body.appendChild(fBlock);
    }

    const tip = el("div", "tip-block", `💡 ${t("examTip")}: ${bi(ch.examTip)}`);
    body.appendChild(tip);

    syncModalButtons();
    document.getElementById("chapterModal").classList.remove("hidden");
  }

  function syncModalButtons() {
    if (!openChapterId) return;
    const isFav = state.bookmarkIds.includes(openChapterId);
    const isDone = state.completedIds.includes(openChapterId);
    document.getElementById("modalBookmarkBtn").textContent = isFav ? `★ ${t("bookmarked")}` : `☆ ${t("bookmark")}`;
    document.getElementById("modalCompleteBtn").textContent = isDone ? `✓ ${t("completed")}` : t("markComplete");
  }

  function closeModal() {
    document.getElementById("chapterModal").classList.add("hidden");
    openChapterId = null;
  }

  function toggleListItem(list, id) {
    const idx = list.indexOf(id);
    if (idx >= 0) list.splice(idx, 1);
    else list.push(id);
  }

  /* Quiz */
  function getFilteredQuestions() {
    const all = (data.quizzes && data.quizzes.questions) || [];
    return quizSubject === "ALL" ? all : all.filter((q) => q.subjectId === quizSubject);
  }

  function renderQuizPanel() {
    renderSubjectChips("quizSubjectChips", quizSubject, (id) => {
      quizSubject = id;
      quizSession = null;
      renderQuizPanel();
    });
    const pool = getFilteredQuestions();
    document.getElementById("quizCountBadge").textContent = `${pool.length} MCQs`;
    if (!quizSession) {
      document.getElementById("quizSetupCard").classList.remove("hidden");
      document.getElementById("quizActiveCard").classList.add("hidden");
      document.getElementById("quizResultCard").classList.add("hidden");
    } else if (quizSession.finished) {
      document.getElementById("quizSetupCard").classList.add("hidden");
      document.getElementById("quizActiveCard").classList.add("hidden");
      document.getElementById("quizResultCard").classList.remove("hidden");
      const pct = Math.round((quizSession.score / quizSession.questions.length) * 100);
      document.getElementById("quizScoreText").textContent = `${quizSession.score} / ${quizSession.questions.length} (${pct}%)`;
      document.getElementById("quizResultTitle").textContent = state.lang === "HI"
        ? (pct >= 70 ? "शानदार प्रदर्शन!" : "अच्छा प्रयास! फिर अभ्यास करें")
        : (pct >= 70 ? "Excellent Work!" : "Good Effort! Keep Practicing");
      document.getElementById("quizResultSub").textContent = state.lang === "HI"
        ? `सर्वश्रेष्ठ स्कोर: ${state.bestQuizPercent}% • स्ट्रीक: ${state.streak}`
        : `Best Score: ${state.bestQuizPercent}% • Streak: ${state.streak}`;
    } else {
      renderActiveQuestion();
    }
  }

  function startQuiz() {
    const pool = [...getFilteredQuestions()].sort(() => Math.random() - 0.5);
    if (!pool.length) return;
    quizSession = { questions: pool.slice(0, Math.min(10, pool.length)), index: 0, score: 0, answered: false, finished: false };
    renderActiveQuestion();
  }

  function renderActiveQuestion() {
    document.getElementById("quizSetupCard").classList.add("hidden");
    document.getElementById("quizResultCard").classList.add("hidden");
    document.getElementById("quizActiveCard").classList.remove("hidden");

    const q = quizSession.questions[quizSession.index];
    const total = quizSession.questions.length;
    document.getElementById("quizProgressText").textContent = `Q ${quizSession.index + 1} / ${total}`;
    document.getElementById("quizSubjectTag").textContent = bi(q.subject);
    document.getElementById("quizProgressFill").style.width = `${((quizSession.index + 1) / total) * 100}%`;
    document.getElementById("quizPrompt").textContent = bi(q.prompt);

    const optWrap = document.getElementById("quizOptions");
    clear(optWrap);
    const explain = document.getElementById("quizExplanation");
    explain.classList.add("hidden");
    document.getElementById("nextQuizBtn").classList.add("hidden");

    q.options.forEach((opt, i) => {
      const btn = el("button", "opt-btn", `${String.fromCharCode(65 + i)}. ${bi(opt)}`);
      btn.type = "button";
      btn.addEventListener("click", () => {
        if (quizSession.answered) return;
        quizSession.answered = true;
        if (i === q.correctIndex) quizSession.score += 1;
        optWrap.querySelectorAll(".opt-btn").forEach((b, idx) => {
          b.disabled = true;
          if (idx === q.correctIndex) b.classList.add("correct");
          else if (idx === i) b.classList.add("wrong");
        });
        explain.textContent = bi(q.explanation);
        explain.classList.remove("hidden");
        document.getElementById("nextQuizBtn").classList.remove("hidden");
      });
      optWrap.appendChild(btn);
    });
  }

  function nextQuestion() {
    if (!quizSession) return;
    if (quizSession.index + 1 < quizSession.questions.length) {
      quizSession.index += 1;
      quizSession.answered = false;
      renderActiveQuestion();
    } else {
      quizSession.finished = true;
      const pct = Math.round((quizSession.score / quizSession.questions.length) * 100);
      if (pct > state.bestQuizPercent) state.bestQuizPercent = pct;
      state.streak += 1;
      saveState();
      renderStats();
      renderQuizPanel();
    }
  }

  /* PYQs */
  function renderPyqs() {
    renderSubjectChips("pyqSubjectChips", pyqSubject, (id) => {
      pyqSubject = id;
      renderPyqs();
    });
    const list = document.getElementById("pyqList");
    clear(list);
    const papers = ((data.pyqs && data.pyqs.papers) || []).filter((p) => pyqSubject === "ALL" || p.subjectId === pyqSubject);

    papers.forEach((paper) => {
      const card = el("div", "surface-card");
      const top = el("div", "card-top");
      top.appendChild(el("span", "badge-soft", `${bi(paper.categoryLabel)} • ${paper.year}`));
      top.appendChild(el("span", "badge-outline", `${paper.totalMarks} ${t("marksLabel")} • ${paper.durationMinutes} ${t("minLabel")}`));
      card.appendChild(top);
      card.appendChild(el("h3", "note-title", bi(paper.title)));

      paper.questions.forEach((pq) => {
        const det = el("details", "pyq-q");
        const sum = el("summary");
        sum.appendChild(el("span", "", `Q${pq.number}. ${bi(pq.question)}`));
        sum.appendChild(el("span", "badge-outline", `${pq.marks}M`));
        det.appendChild(sum);
        det.appendChild(el("div", "pyq-answer", `${t("modelAnswer")}: ${bi(pq.answer)}`));
        card.appendChild(det);
      });

      list.appendChild(card);
    });
  }

  /* Timetable */
  function renderTimetable() {
    const list = document.getElementById("timetableList");
    clear(list);
    if (!state.slots.length) {
      list.appendChild(el("div", "surface-card muted", t("noSlots")));
      return;
    }
    const sorted = [...state.slots].sort((a, b) => a.day - b.day || a.time.localeCompare(b.time));
    sorted.forEach((slot) => {
      const card = el("div", "surface-card slot-row");
      const info = el("div", `slot-info${slot.done ? " done" : ""}`);
      info.appendChild(el("strong", "", slot.title));
      const dayLabel = bi(DAYS[slot.day] || DAYS[0]);
      info.appendChild(el("div", "muted", `${dayLabel} • ${slot.time} • ${slot.subject}`));
      card.appendChild(info);

      const actions = el("div", "");
      actions.style.display = "flex";
      actions.style.gap = "6px";

      const doneBtn = el("button", "icon-btn", slot.done ? "✓" : "○");
      doneBtn.type = "button";
      doneBtn.setAttribute("aria-label", "Toggle completed");
      doneBtn.addEventListener("click", () => {
        slot.done = !slot.done;
        saveState();
        renderTimetable();
      });

      const delBtn = el("button", "icon-btn", "✕");
      delBtn.type = "button";
      delBtn.setAttribute("aria-label", "Delete slot");
      delBtn.addEventListener("click", () => {
        state.slots = state.slots.filter((s) => s.id !== slot.id);
        saveState();
        renderTimetable();
      });

      actions.appendChild(doneBtn);
      actions.appendChild(delBtn);
      card.appendChild(actions);
      list.appendChild(card);
    });
  }

  /* AI Teacher */
  function renderChat() {
    const wrap = document.getElementById("chatMessages");
    clear(wrap);
    if (!chatHistory.length) {
      wrap.appendChild(el("div", "msg model", t("aiWelcome")));
      return;
    }
    chatHistory.forEach((m) => {
      wrap.appendChild(el("div", `msg ${m.role === "user" ? "user" : "model"}`, m.text));
    });
    wrap.scrollTop = wrap.scrollHeight;
  }

  async function sendAiPrompt(promptText) {
    const clean = (promptText || "").trim();
    if (!clean) return;
    chatHistory.push({ role: "user", text: clean });
    chatHistory.push({ role: "model", text: t("aiThinking") });
    renderChat();

    const sendBtn = document.getElementById("chatSendBtn");
    sendBtn.disabled = true;

    try {
      const res = await fetch(AI_ENDPOINT, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ message: clean, language: state.lang })
      });
      const payload = await res.json().catch(() => ({}));
      chatHistory.pop();
      if (!res.ok || !payload.reply) {
        chatHistory.push({ role: "model", text: payload.error || t("aiConfigErr") });
      } else {
        chatHistory.push({ role: "model", text: String(payload.reply) });
      }
    } catch {
      chatHistory.pop();
      chatHistory.push({ role: "model", text: t("aiConfigErr") });
    } finally {
      sendBtn.disabled = false;
      renderChat();
    }
  }

  function renderAll() {
    applyI18n();
    renderHome();
    renderNotes();
    renderQuizPanel();
    renderPyqs();
    renderTimetable();
    renderChat();
    if (openChapterId) openChapter(openChapterId);
  }

  function wireEvents() {
    document.querySelectorAll("[data-tab]").forEach((btn) => {
      btn.addEventListener("click", () => setTab(btn.dataset.tab));
    });
    document.querySelectorAll("[data-goto]").forEach((btn) => {
      btn.addEventListener("click", () => setTab(btn.dataset.goto));
    });
    document.getElementById("langToggle").addEventListener("click", () => {
      state.lang = state.lang === "EN" ? "HI" : "EN";
      saveState();
      renderAll();
    });
    document.getElementById("noteSearch").addEventListener("input", renderNotes);
    document.getElementById("modalBackdrop").addEventListener("click", closeModal);
    document.getElementById("modalCloseBtn").addEventListener("click", closeModal);
    document.getElementById("modalBookmarkBtn").addEventListener("click", () => {
      if (!openChapterId) return;
      toggleListItem(state.bookmarkIds, openChapterId);
      saveState();
      syncModalButtons();
      renderNotes();
      renderStats();
    });
    document.getElementById("modalCompleteBtn").addEventListener("click", () => {
      if (!openChapterId) return;
      toggleListItem(state.completedIds, openChapterId);
      saveState();
      syncModalButtons();
      renderNotes();
      renderStats();
    });

    document.getElementById("startQuizBtn").addEventListener("click", startQuiz);
    document.getElementById("retryQuizBtn").addEventListener("click", startQuiz);
    document.getElementById("nextQuizBtn").addEventListener("click", nextQuestion);
    document.getElementById("quitQuizBtn").addEventListener("click", () => {
      quizSession = null;
      renderQuizPanel();
    });

    document.getElementById("slotForm").addEventListener("submit", (e) => {
      e.preventDefault();
      const title = document.getElementById("slotTitle").value.trim();
      if (!title) return;
      state.slots.push({
        id: `slot_${Date.now()}`,
        title,
        subject: document.getElementById("slotSubject").value,
        day: Number(document.getElementById("slotDay").value) || 0,
        time: document.getElementById("slotTime").value || "18:00",
        done: false
      });
      saveState();
      e.target.reset();
      document.getElementById("slotTime").value = "18:00";
      renderTimetable();
    });

    document.getElementById("chatForm").addEventListener("submit", (e) => {
      e.preventDefault();
      const input = document.getElementById("chatInput");
      const val = input.value;
      input.value = "";
      sendAiPrompt(val);
    });

    document.querySelectorAll("[data-prompt-en]").forEach((chip) => {
      chip.addEventListener("click", () => {
        sendAiPrompt(state.lang === "HI" ? chip.dataset.promptHi : chip.dataset.promptEn);
      });
    });
  }

  async function init() {
    wireEvents();
    applyI18n();

    try {
      const [notesRes, quizRes, pyqRes] = await Promise.all([
        fetch("./data/class10-notes.json"),
        fetch("./data/class10-quizzes.json"),
        fetch("./data/class10-pyqs.json")
      ]);
      if (!notesRes.ok || !quizRes.ok || !pyqRes.ok) {
        throw new Error("Failed to load Class 10 JSON datasets");
      }
      data.notes = await notesRes.json();
      data.quizzes = await quizRes.json();
      data.pyqs = await pyqRes.json();
      renderAll();
    } catch {
      const err = document.getElementById("loadError");
      err.textContent = "Unable to load study data files. Please serve this folder via HTTP (e.g., Vercel, Netlify, or `npx serve`).";
      err.classList.remove("hidden");
    } finally {
      setTimeout(() => {
        document.getElementById("splash").classList.add("hidden");
        document.getElementById("app").classList.remove("hidden");
      }, 650);
    }
  }

  document.addEventListener("DOMContentLoaded", init);
})();
