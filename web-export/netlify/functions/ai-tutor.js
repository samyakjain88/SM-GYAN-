/**
 * Netlify Serverless Function: /.netlify/functions/ai-tutor
 * Routed from /api/ai-tutor via netlify.toml.
 *
 * Configure in Netlify Site Settings -> Environment Variables:
 *   GEMINI_API_KEY=<your key>
 *   GEMINI_MODEL=gemini-2.5-flash (optional)
 */

const DEFAULT_MODEL = "gemini-2.5-flash";
const MAX_INPUT_LENGTH = 800;

function json(statusCode, payload) {
  return {
    statusCode,
    headers: {
      "Content-Type": "application/json",
      "Cache-Control": "no-store"
    },
    body: JSON.stringify(payload)
  };
}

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

exports.handler = async function handler(event) {
  if (event.httpMethod !== "POST") {
    return json(405, { error: "Method not allowed. Use POST." });
  }

  const apiKey = process.env.GEMINI_API_KEY;
  if (!apiKey) {
    return json(503, {
      error: "Server is missing GEMINI_API_KEY. Set it in your Netlify Environment Variables."
    });
  }

  let body = {};
  try {
    body = event.body ? JSON.parse(event.body) : {};
  } catch {
    return json(400, { error: "Invalid JSON payload." });
  }

  const message = typeof body.message === "string" ? body.message.trim() : "";
  const language = body.language === "HI" ? "HI" : "EN";
  const mode = typeof body.mode === "string" ? body.mode : "STEP_BY_STEP";

  if (!message) {
    return json(400, { error: "Please enter a question." });
  }
  if (message.length > MAX_INPUT_LENGTH) {
    return json(400, { error: `Question must be under ${MAX_INPUT_LENGTH} characters.` });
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
          parts: [{ text: buildSystemInstruction(language, mode) }]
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
      return json(502, { error: "Unable to get a response from Gemini right now. Please try again." });
    }

    const parts = data?.candidates?.[0]?.content?.parts || [];
    const reply = parts.map((p) => p.text || "").join("").trim();
    if (!reply) {
      return json(502, { error: "Empty response received. Please rephrase your question." });
    }

    return json(200, { reply });
  } catch {
    return json(502, { error: "Network error while contacting Gemini API." });
  }
};
