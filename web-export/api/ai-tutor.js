/**
 * Vercel Serverless Function: /api/ai-tutor
 * Keeps GEMINI_API_KEY strictly on the server (never exposed to browser JS).
 * Uses supported Gemini models with automatic split-timeout failover and typed errors.
 */

const PRIMARY_MODEL = process.env.GEMINI_MODEL || "gemini-4-hydrogen";
const FALLBACK_MODEL = process.env.GEMINI_FALLBACK_MODEL || "gemini-3.5-flash-lite";
const PRIMARY_TIMEOUT_MS = 20_000;
const FALLBACK_TIMEOUT_MS = 25_000;
const MAX_INPUT_LENGTH = 1000;

const MODE_DIRECTIVES = {
  TEACH_ME: "Teach the concept clearly from basics with an analogy, 1 worked example, and finish with 1 quick understanding-check question.",
  EXPLAIN_SIMPLY: "Use very simple everyday examples and short sentences.",
  STEP_BY_STEP: "Give clearly numbered step-by-step reasoning and calculations.",
  SHORT_ANSWER: "Keep the answer concise and exam-ready in 3-5 bullet points.",
  DETAILED_ANSWER: "Provide thorough explanation with definitions, examples, and formulas.",
  EXAM_PREP: "Highlight high-weightage points, common mistakes, and 1 quick practice question.",
  PRACTICE_WITH_ME: "Act like a patient tutor: give 1 practice question at a time, give progressive hints, and ask the student to try.",
  QUICK_REVISION: "Give ultra-crisp bullet points, key formulas, memory tricks, and 2 rapid-fire checks.",
  PRACTICE_HINTS: "Give progressive hints first, then show the final takeaway at the bottom."
};

const LEARNING_LEVEL_DIRECTIVES = {
  BEGINNER: "Student level: Beginner — use very gentle language, define every new term, and avoid skipping algebra steps.",
  STANDARD: "Student level: Standard — balance clear concept explanation with exam-oriented examples.",
  EXAM_PRO: "Student level: Exam Pro — be concise, rigorous, highlight scoring keywords, traps, and shortcuts."
};

function buildSystemInstruction(language, mode, contextText, learningLevel, memorySummary) {
  const modeRule = MODE_DIRECTIVES[mode] || MODE_DIRECTIVES.STEP_BY_STEP;
  const ctx = contextText ? `Student context: ${contextText}. ` : "";
  const levelRule = LEARNING_LEVEL_DIRECTIVES[learningLevel] ? `${LEARNING_LEVEL_DIRECTIVES[learningLevel]} ` : "";
  const safeMemory = typeof memorySummary === "string" ? memorySummary.trim().slice(0, 420) : "";
  const memoryRule = safeMemory
    ? `Opted-in recent study context (use softly to personalize, do not repeat verbatim): ${safeMemory}. `
    : "";
  const formatRule =
    "Use clean Markdown headings (##), **bold** key terms, bullet/numbered steps, " +
    "and readable Unicode math symbols (x², √, π, ×, ÷, ≤, ≥, ≠, →) on separate lines without raw LaTeX delimiters like $$ or \\frac. " +
    "End with 1 short follow-up question to check understanding when appropriate. ";

  if (language === "HI") {
    return (
      "आप SM GYAN के AI शिक्षक हैं (कक्षा 1–12, MP Board / CBSE / अन्य राज्य बोर्ड और 11 सरकारी परीक्षाएँ: UPSC, MPPSC, SSC, Railway, Banking, Police, Army, Patwari, MP Group 2 & 4, Teaching)। " +
      ctx +
      levelRule +
      memoryRule +
      "सरल, सटीक हिंदी में उत्तर दें और आवश्यकता होने पर मुख्य सूत्र/अंग्रेज़ी शब्द कोष्ठक में लिखें। " +
      `शिक्षण शैली: ${modeRule} ${formatRule}` +
      "यदि कोई तिथि या अधिसूचना अनिश्चित हो तो स्पष्ट रूप से अनिश्चितता बताएँ।"
    );
  }
  return (
    "You are the SM GYAN AI Teacher covering Classes 1–12 (MP Board, CBSE & State Boards) and 11 Indian Government Exams (UPSC, MPPSC, SSC, Railway, Banking, Police, Army, MP Patwari, MP Group 2 & 4, Teaching Exams, Other). " +
    ctx +
    levelRule +
    memoryRule +
    `${modeRule} ${formatRule}` +
    "Admit uncertainty honestly instead of inventing official dates or notifications."
  );
}

function buildSafeHistory(rawHistory) {
  if (!Array.isArray(rawHistory)) return [];
  const cleaned = [];
  for (const item of rawHistory.slice(-10)) {
    const text = typeof item?.text === "string" ? item.text.trim().slice(0, MAX_INPUT_LENGTH) : "";
    if (!text) continue;
    const role = item.role === "bot" || item.role === "model" ? "model" : "user";
    if (!cleaned.length) {
      if (role === "user") cleaned.push({ role, text });
    } else if (cleaned[cleaned.length - 1].role !== role) {
      cleaned.push({ role, text });
    } else {
      cleaned[cleaned.length - 1] = { role, text };
    }
  }
  if (cleaned.length && cleaned[cleaned.length - 1].role !== "model") {
    cleaned.pop();
  }
  return cleaned.map((m) => ({ role: m.role, parts: [{ text: m.text }] }));
}

function thinkingLevelForModel(modelName) {
  return String(modelName).includes("flash-lite") ? "MINIMAL" : "LOW";
}

async function callGemini({ apiKey, model, systemText, contents, timeoutMs, responseMimeType, maxOutputTokens = 1200 }) {
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), timeoutMs);
  const endpoint = `https://generativelanguage.googleapis.com/v1beta/models/${encodeURIComponent(model)}:generateContent`;
  const generationConfig = {
    temperature: 0.4,
    maxOutputTokens,
    thinkingConfig: { thinkingLevel: thinkingLevelForModel(model) }
  };
  if (responseMimeType) {
    generationConfig.responseMimeType = responseMimeType;
  }
  try {
    const response = await fetch(endpoint, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "x-goog-api-key": apiKey
      },
      signal: controller.signal,
      body: JSON.stringify({
        system_instruction: { parts: [{ text: systemText }] },
        contents,
        generationConfig
      })
    });
    const data = await response.json().catch(() => ({}));
    if (!response.ok) {
      const err = new Error(data?.error?.message || `HTTP ${response.status}`);
      err.status = response.status;
      throw err;
    }
    const candidate = data?.candidates?.[0];
    if (candidate?.finishReason === "SAFETY") {
      const err = new Error("Response blocked by safety policy.");
      err.code = "safety";
      throw err;
    }
    const parts = candidate?.content?.parts || [];
    const reply = parts.map((p) => p.text || "").join("").trim();
    if (!reply) {
      const err = new Error("Empty response received.");
      err.code = "empty";
      throw err;
    }
    return { reply, modelUsed: model };
  } finally {
    clearTimeout(timer);
  }
}

function isTransient(err) {
  if (!err) return false;
  if (err.name === "AbortError") return true;
  if (err.status === 429 || err.status === 503 || err.status === 504) return true;
  return false;
}

function mapProxyError(err, language) {
  const hi = language === "HI";
  if (err?.code === "safety") {
    return { status: 422, errorCode: "safety", retryable: true, error: hi ? "सुरक्षा नीति के कारण उत्तर रोका गया। प्रश्न को सरल रूप में पूछें।" : "Response blocked by safety policy. Please rephrase your question." };
  }
  if (err?.code === "empty") {
    return { status: 502, errorCode: "empty", retryable: true, error: hi ? "AI से खाली उत्तर मिला। कृपया पुनः प्रयास करें।" : "AI returned an empty reply. Please retry." };
  }
  if (err?.name === "AbortError") {
    return { status: 504, errorCode: "timeout", retryable: true, error: hi ? "उत्तर बनने में अधिक समय लगा (Timeout)। कृपया पुनः प्रयास करें।" : "Request timed out. Please tap Retry." };
  }
  if (err?.status === 429) {
    return { status: 429, errorCode: "quota", retryable: true, error: hi ? "AI कोटा या दर सीमा (429) पूर्ण। थोड़ी देर बाद पुनः प्रयास करें।" : "Rate limit or quota reached (429). Please retry shortly." };
  }
  if (err?.status === 401 || err?.status === 403) {
    return { status: err.status, errorCode: "auth", retryable: false, error: hi ? "सर्वर की GEMINI_API_KEY अमान्य या सीमित है।" : "Server GEMINI_API_KEY is invalid or lacks permission." };
  }
  return { status: 502, errorCode: "upstream", retryable: true, error: hi ? "अभी Gemini AI से संपर्क नहीं हो सका। कृपया पुनः प्रयास करें।" : "Unable to get a response from Gemini right now. Please retry." };
}

async function handleAiTutorRequest({ method, rawBody }) {
  if (method !== "POST") {
    return { status: 405, payload: { errorCode: "method_not_allowed", retryable: false, error: "Method not allowed. Use POST." } };
  }

  const apiKey = process.env.GEMINI_API_KEY;
  if (!apiKey) {
    return {
      status: 503,
      payload: {
        errorCode: "missing_key",
        retryable: false,
        error: "Server is missing GEMINI_API_KEY. Set it in your Vercel or Netlify Environment Variables."
      }
    };
  }

  const body = typeof rawBody === "string" ? safeJsonParse(rawBody) : (rawBody || {});
  const action = typeof body.action === "string" ? body.action.trim() : "";
  const message = typeof body.message === "string" ? body.message.trim() : "";
  const language = body.language === "HI" ? "HI" : "EN";
  const mode = typeof body.mode === "string" ? body.mode : "STEP_BY_STEP";
  const contextText = typeof body.context === "string" ? body.context.trim().slice(0, 160) : "";
  const learningLevel = typeof body.learningLevel === "string" ? body.learningLevel.toUpperCase() : "STANDARD";
  const memorySummary = typeof body.memorySummary === "string" ? body.memorySummary.trim().slice(0, 420) : "";

  if (action === "daily_digest") {
    const dateKey = typeof body.dateKey === "string" && /^\d{4}-\d{2}-\d{2}$/.test(body.dateKey)
      ? body.dateKey
      : new Date().toISOString().slice(0, 10);
    const digestSystem = language === "HI"
      ? "आप SM GYAN के लिए हिंदी में दैनिक परीक्षा डायजेस्ट तैयार करने वाले विशेषज्ञ हैं। केवल वैध JSON लौटाएँ। कोई अपुष्ट/काल्पनिक तारीख या सरकारी अधिसूचना न लिखें।"
      : "You prepare an accurate daily study digest for SM GYAN school & Indian govt exam learners. Return strictly valid JSON only. Never invent unverified dates or official notifications.";
    const digestPrompt = language === "HI"
      ? `दिनांक ${dateKey} के लिए निम्न JSON संरचना में दैनिक अध्ययन डायजेस्ट बनाएँ (3 समसामयिकी बिंदु, 3 GK प्रश्न उत्तर सहित, 3 अंग्रेज़ी-हिंदी शब्दावली शब्द):
{"currentAffairs":[{"title":"","summary":"","examRelevance":""}],"gkItems":[{"question":"","answer":"","category":""}],"vocabItems":[{"word":"","meaning":"","usage":""}]}`
      : `Create a study digest for ${dateKey} in this exact JSON format (3 evergreen/high-yield current affairs or national policy study points, 3 Indian GK Q&A items, 3 exam vocabulary words):
{"currentAffairs":[{"title":"","summary":"","examRelevance":""}],"gkItems":[{"question":"","answer":"","category":""}],"vocabItems":[{"word":"","meaning":"","usage":""}]}`;
    const digestContents = [{ role: "user", parts: [{ text: digestPrompt }] }];
    const runDigest = (model, timeoutMs) => callGemini({
      apiKey,
      model,
      systemText: digestSystem,
      contents: digestContents,
      timeoutMs,
      responseMimeType: "application/json",
      maxOutputTokens: 2048
    });
    const parseDigestPayload = (rawReply, modelUsed) => {
      const cleaned = String(rawReply || "").replace(/```json\s*/gi, "").replace(/```/g, "").trim();
      const parsed = safeJsonParse(cleaned);
      const currentAffairs = Array.isArray(parsed.currentAffairs) ? parsed.currentAffairs.slice(0, 5) : [];
      const gkItems = Array.isArray(parsed.gkItems) ? parsed.gkItems.slice(0, 5) : [];
      const vocabItems = Array.isArray(parsed.vocabItems) ? parsed.vocabItems.slice(0, 5) : [];
      if (!currentAffairs.length && !gkItems.length && !vocabItems.length) {
        const err = new Error("Empty digest JSON.");
        err.code = "empty";
        throw err;
      }
      return {
        digest: { dateKey, language, currentAffairs, gkItems, vocabItems },
        modelUsed
      };
    };
    try {
      const res = await runDigest(PRIMARY_MODEL, PRIMARY_TIMEOUT_MS);
      return { status: 200, payload: parseDigestPayload(res.reply, res.modelUsed) };
    } catch (primaryErr) {
      if (!isTransient(primaryErr) && primaryErr?.code !== "empty") {
        const mapped = mapProxyError(primaryErr, language);
        return { status: mapped.status, payload: { errorCode: mapped.errorCode, retryable: mapped.retryable, error: mapped.error } };
      }
      if (PRIMARY_MODEL === FALLBACK_MODEL) {
        const mapped = mapProxyError(primaryErr, language);
        return { status: mapped.status, payload: { errorCode: mapped.errorCode, retryable: mapped.retryable, error: mapped.error } };
      }
      try {
        const fallbackRes = await runDigest(FALLBACK_MODEL, FALLBACK_TIMEOUT_MS);
        return { status: 200, payload: parseDigestPayload(fallbackRes.reply, fallbackRes.modelUsed) };
      } catch (fallbackErr) {
        const mapped = mapProxyError(fallbackErr, language);
        return { status: mapped.status, payload: { errorCode: mapped.errorCode, retryable: mapped.retryable, error: mapped.error } };
      }
    }
  }

  if (!message) {
    return {
      status: 400,
      payload: {
        errorCode: "invalid_request",
        retryable: false,
        error: language === "HI" ? "कृपया अपना प्रश्न लिखें।" : "Please enter a question."
      }
    };
  }
  if (message.length > MAX_INPUT_LENGTH) {
    return {
      status: 400,
      payload: {
        errorCode: "invalid_request",
        retryable: false,
        error: language === "HI"
          ? `प्रश्न ${MAX_INPUT_LENGTH} अक्षरों से कम होना चाहिए।`
          : `Question must be under ${MAX_INPUT_LENGTH} characters.`
      }
    };
  }

  const systemText = buildSystemInstruction(language, mode, contextText, learningLevel, memorySummary);
  const contents = [...buildSafeHistory(body.history), { role: "user", parts: [{ text: message }] }];

  try {
    const result = await callGemini({
      apiKey,
      model: PRIMARY_MODEL,
      systemText,
      contents,
      timeoutMs: PRIMARY_TIMEOUT_MS
    });
    return { status: 200, payload: result };
  } catch (primaryErr) {
    if (!isTransient(primaryErr) || PRIMARY_MODEL === FALLBACK_MODEL) {
      const mapped = mapProxyError(primaryErr, language);
      return { status: mapped.status, payload: { errorCode: mapped.errorCode, retryable: mapped.retryable, error: mapped.error } };
    }
    try {
      const fallbackResult = await callGemini({
        apiKey,
        model: FALLBACK_MODEL,
        systemText,
        contents,
        timeoutMs: FALLBACK_TIMEOUT_MS
      });
      return { status: 200, payload: fallbackResult };
    } catch (fallbackErr) {
      const mapped = mapProxyError(fallbackErr, language);
      return { status: mapped.status, payload: { errorCode: mapped.errorCode, retryable: mapped.retryable, error: mapped.error } };
    }
  }
}

async function handler(req, res) {
  res.setHeader("Cache-Control", "no-store");
  if (req.method !== "POST") res.setHeader("Allow", "POST");
  const { status, payload } = await handleAiTutorRequest({ method: req.method, rawBody: req.body });
  return res.status(status).json(payload);
}

handler.handleAiTutorRequest = handleAiTutorRequest;
handler.buildSafeHistory = buildSafeHistory;
handler.buildSystemInstruction = buildSystemInstruction;
module.exports = handler;

function safeJsonParse(raw) {
  try { return JSON.parse(raw); } catch { return {}; }
}
