# SM GYAN — Class 10 Bilingual Web App & GitHub Setup Guide

Yeh **`web-export/`** folder **SM GYAN** ka complete bilingual (**Hindi + English**) **Class 10 (MP Board / NCERT)** web app hai. Isme sabhi 6 subjects (**Mathematics, Science, Social Science, Hindi, English, Sanskrit**) ke chapter notes, formulas, 30 bilingual MCQs, 7 solved PYQ papers (2023–2025 pattern), study timetable, aur secure **Gemini AI Teacher** proxy shamil hai.

---

## Folder Structure

```text
web-export/
├── index.html                    # Main responsive UI (Royal Blue & White)
├── styles.css                    # Mobile-first CSS + Devanagari typography
├── app.js                        # App logic (notes, quiz, PYQ, timetable, AI chat)
├── data/
│   ├── class10-notes.json        # 26 chapters + MP Board blueprints (6 subjects)
│   ├── class10-quizzes.json      # 30 bilingual MCQs with explanations
│   └── class10-pyqs.json         # 7 solved MP Board PYQ papers (2023–2025)
├── api/
│   └── ai-tutor.js               # Vercel serverless Gemini API proxy
├── netlify/
│   └── functions/ai-tutor.js     # Netlify serverless Gemini API proxy
├── netlify.toml                  # Auto-routes /api/ai-tutor on Netlify
├── vercel.json                   # Vercel headers config
└── .env.example                  # Required server env variables (never commit secrets)
```

---

## सुरक्षा नियम / Security Note (IMPORTANT)

- **अपनी `GEMINI_API_KEY` कभी भी `app.js`, `index.html`, या GitHub में सीधे न लिखें।**
- यह ऐप `/api/ai-tutor` सर्वरलेस प्रॉक्सी का उपयोग करता है, जो `process.env.GEMINI_API_KEY` को केवल सर्वर पर सुरक्षित रूप से पढ़ता है।
- Note: **GitHub Pages** केवल static files चलाता है, इसलिए Gemini AI Teacher चालू करने के लिए **Vercel** या **Netlify** पर deploy करें (दोनों GitHub से मुफ्त और आसान हैं)।

---

## GitHub पर Push करके Live Website कैसे बनाएँ

### Option A: Vercel (Recommended)
1. Is `web-export/` folder की सभी files को अपने GitHub repository के root में push करें (या `Root Directory` को `web-export` सेट करें)।
2. [Vercel](https://vercel.com) पर **Add New → Project** चुनकर अपनी GitHub repo import करें।
3. **Settings → Environment Variables** में जोड़ें:
   - `GEMINI_API_KEY` = आपकी Google AI Studio Gemini API Key
   - `GEMINI_MODEL` = `gemini-2.5-flash` (optional)
4. **Deploy** पर क्लिक करें — आपकी वेबसाइट और `/api/ai-tutor` दोनों तैयार!

### Option B: Netlify
1. GitHub repository को [Netlify](https://www.netlify.com) से connect करें।
2. Base directory `web-export` (यदि root में push किया हो तो blank रखें)। `netlify.toml` अपने आप `/api/ai-tutor` को route कर देगा।
3. **Site configuration → Environment variables** में `GEMINI_API_KEY` जोड़ें और redeploy करें।

---

## Local Test (बिना GitHub के चेक करने के लिए)

`fetch("./data/...")` के लिए किसी local HTTP server से चलाएँ (`file://` पर नहीं):

```bash
cd web-export
npx serve .
```

## नया स्टडी डेटा कैसे जोड़ें / How to Update Content

- **नए नोट्स जोड़ने के लिए:** `data/class10-notes.json` के `chapters` array में नया bilingual object (`en` + `hi`) जोड़ें।
- **नए क्विज़ प्रश्न जोड़ने के लिए:** `data/class10-quizzes.json` के `questions` array में जोड़ें।
- **नए PYQ पेपर जोड़ने के लिए:** `data/class10-pyqs.json` के `papers` array में जोड़ें।
- GitHub में commit & push करते ही Vercel/Netlify आपकी वेबसाइट को अपने आप अपडेट कर देगा।
