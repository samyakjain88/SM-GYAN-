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

function buildSystemInstruction(language) {
  if (language === "HI") {
    return (
      "आप SM GYAN के कक्षा 10 (MP Board / NCERT) AI शिक्षक हैं। " +
      "गणित, विज्ञान, सामाजिक विज्ञान, हिंदी, अंग्रेज़ी और संस्कृत के प्रश्नों का स्पष्ट, " +
      "सरल, चरणबद्ध और परीक्षा-उपयोगी उत्तर शुद्ध हिंदी में दें।"
    );
  }
  return (
    "You are the SM GYAN Class 10 (MP Board / NCERT) AI Teacher. " +
    "Answer student doubts clearly and step-by-step for Mathematics, Science, " +
    "Social Science, Hindi, English, and Sanskrit in simple English."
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
