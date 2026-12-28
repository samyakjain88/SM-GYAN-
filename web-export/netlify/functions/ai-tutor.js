/**
 * Netlify Serverless Function: /.netlify/functions/ai-tutor
 * Routed from /api/ai-tutor via netlify.toml.
 * Reuses the shared Gemini failover handler so Vercel & Netlify stay 100% consistent.
 */

const { handleAiTutorRequest } = require("../../api/ai-tutor");

exports.handler = async function handler(event) {
  const { status, payload } = await handleAiTutorRequest({
    method: event.httpMethod,
    rawBody: event.body
  });
  return {
    statusCode: status,
    headers: {
      "Content-Type": "application/json",
      "Cache-Control": "no-store"
    },
    body: JSON.stringify(payload)
  };
};
