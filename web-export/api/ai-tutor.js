/**
 * Vercel Serverless Function: /api/ai-tutor
 * Keeps GEMINI_API_KEY strictly on the server (never exposed to browser JS).
 */

const DEFAULT_MODEL = "gemini-2.5-flash";
const MAX_INPUT_LENGTH = 800;

const MODE_DIRECTIVES = {
  EXPLAIN_SIMPLY: "Use very simple everyday examples and short sentences.",
  STEP_BY_STEP: "Give clearly numbered step-by-step reasoning and calculations.",
  SHORT_ANSWER: "Keep the answer concise and exam-ready in 3-5 bullet points.",
  DETAILED_ANSWER: "Provide thorough explanation with definitions, examples, and formulas.",
  EXAM_PREP: "Highlight high-weightage points, common mistakes, and 1 quick practice question.",
  PRACTICE_HINTS: "Give progressive hints first, then show the final takeaway at the bottom."
};

function buildSystemInstruction(language, mode) {
  const modeRule = MODE_DIRECTIVES[mode] || MODE_DIRECTIVES.STEP_BY_STEP;
  if (language === "HI") {
    return (
      "आप SM GYAN के AI शिक्षक हैं (कक्षा 9–12, MP Board / CBSE और सरकारी परीक्षाएँ)। " +
      "सरल, सटीक हिंदी में उत्तर दें और आवश्यकता होने पर मुख्य सूत्र/अंग्रेज़ी शब्द कोष्ठक में लिखें। " +
      `शिक्षण शैली: ${modeRule} यदि कोई तिथि या अधिसूचना अनिश्चित हो तो स्पष्ट रूप से अनिश्चितता बताएँ।`
    );
  }
  return (
    "You are the SM GYAN AI Teacher covering Classes 9–12 (MP Board & CBSE) and Indian Government Exams. " +
    `${modeRule} Admit uncertainty honestly instead of inventing official dates or notifications.`
  );
}

module.exports = async function handler(req, res) {
  res.setHeader("Cache-Control", "no-store");

  if (req.method !== "POST") {
    res.setHeader("Allow", "POST");
    return res.status(405).json({ error: "Method not allowed. Use POST." });
  }

  const apiKey = process.env.GEMINI_API_KEY;
  if (!apiKey) {
    return res.status(503).json({
      error: "Server is missing GEMINI_API_KEY. Set it in your Vercel Environment Variables."
    });
  }

  const body = typeof req.body === "string" ? safeJsonParse(req.body) : (req.body || {});
  const message = typeof body.message === "string" ? body.message.trim() : "";
  const language = body.language === "HI" ? "HI" : "EN";
  const mode = typeof body.mode === "string" ? body.mode : "STEP_BY_STEP";

  if (!message) return res.status(400).json({ error: "Please enter a question." });
  if (message.length > MAX_INPUT_LENGTH) {
    return res.status(400).json({ error: `Question must be under ${MAX_INPUT_LENGTH} characters.` });
  }

  const model = process.env.GEMINI_MODEL || DEFAULT_MODEL;
  const endpoint = `https://generativelanguage.googleapis.com/v1beta/models/${encodeURIComponent(model)}:generateContent`;

  try {
    const response = await fetch(endpoint, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "x-goog-api-key": apiKey
      },
      body: JSON.stringify({
        system_instruction: { parts: [{ text: buildSystemInstruction(language, mode) }] },
        contents: [{ role: "user", parts: [{ text: message }] }],
        generationConfig: { temperature: 0.4, maxOutputTokens: 700 }
      })
    });

    const data = await response.json().catch(() => ({}));
    if (!response.ok) {
      return res.status(502).json({ error: "Unable to get a response from Gemini right now." });
    }
    const parts = data?.candidates?.[0]?.content?.parts || [];
    const reply = parts.map((p) => p.text || "").join("").trim();
    if (!reply) return res.status(502).json({ error: "Empty response received." });
    return res.status(200).json({ reply });
  } catch {
    return res.status(502).json({ error: "Network error while contacting Gemini API." });
  }
};

function safeJsonParse(raw) {
  try { return JSON.parse(raw); } catch { return {}; }
}
