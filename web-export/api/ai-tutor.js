/**
 * Vercel Serverless Function: /api/ai-tutor
 * Keeps GEMINI_API_KEY strictly on the server (never exposed to browser JS).
 *
 * Configure in Vercel Project Settings -> Environment Variables:
 *   GEMINI_API_KEY=<your key>
 *   GEMINI_MODEL=gemini-2.5-flash (optional)
 */

const DEFAULT_MODEL = "gemini-2.5-flash";
const MAX_INPUT_LENGTH = 800;

function buildSystemInstruction(language) {
  if (language === "HI") {
    return (
      "आप SM GYAN के कक्षा 10 (MP Board / NCERT) AI शिक्षक हैं। " +
      "गणित, विज्ञान, सामाजिक विज्ञान, हिंदी, अंग्रेज़ी और संस्कृत के प्रश्नों का स्पष्ट, " +
      "सरल, चरणबद्ध और परीक्षा-उपयोगी उत्तर शुद्ध हिंदी में दें। " +
      "ज़रूरत होने पर सूत्र और छोटा उदाहरण शामिल करें।"
    );
  }
  return (
    "You are the SM GYAN Class 10 (MP Board / NCERT) AI Teacher. " +
    "Answer student doubts clearly and step-by-step for Mathematics, Science, " +
    "Social Science, Hindi, English, and Sanskrit in simple English. " +
    "Include formulas and a short exam-ready example when helpful."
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

  if (!message) {
    return res.status(400).json({ error: "Please enter a question." });
  }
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
        system_instruction: {
          parts: [{ text: buildSystemInstruction(language) }]
        },
        contents: [
          {
            role: "user",
            parts: [{ text: message }]
          }
        ],
        generationConfig: {
          temperature: 0.4,
          maxOutputTokens: 700
        }
      })
    });

    const data = await response.json().catch(() => ({}));
    if (!response.ok) {
      return res.status(502).json({
        error: "Unable to get a response from Gemini right now. Please try again."
      });
    }

    const parts = data?.candidates?.[0]?.content?.parts || [];
    const reply = parts.map((p) => p.text || "").join("").trim();
    if (!reply) {
      return res.status(502).json({ error: "Empty response received. Please rephrase your question." });
    }

    return res.status(200).json({ reply });
  } catch {
    return res.status(502).json({ error: "Network error while contacting Gemini API." });
  }
};

function safeJsonParse(raw) {
  try {
    return JSON.parse(raw);
  } catch {
    return {};
  }
}
