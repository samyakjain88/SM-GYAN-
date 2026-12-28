# SM GYAN — Learn Smart. Achieve More.

**SM GYAN** is a bilingual (**Hindi & English**) AI-powered educational platform designed for **Indian school students (Classes 1–12, MP Board, CBSE & State Boards)** and **11 Government Exam hubs (UPSC, MPPSC, SSC, Railway, Banking, Police, Army, MP Patwari, MP Group 2 & 4, Teaching & Other Exams)**.

यह रिपॉजिटरी **SM GYAN** के दोनों संस्करणों को एक साथ रखती है:
1. **Native Android App (`app/`)** — Kotlin + Jetpack Compose + Material 3 (Blue, White & Purple theme, Light/Dark mode, Guest-first + optional Google Sign-In cloud sync, Firebase AI Logic Gemini Teacher, Photo Question Solver, Voice Teacher, Notes Maker + PDF Export, Timed Quizzes, Smart Study Planner, Allowlist-gated Admin Panel, and Disabled-by-default Monetization Preview).
2. **Responsive Web App (`web-export/`)** — Mobile-first bilingual HTML/CSS/JS companion synced with the same Blue, White & Purple Light/Dark theme, Class 10 Syllabus Tracker, Notes & Sample Papers, Timed Quizzes with Weak-Topic Analysis, Smart Study Planner, XP/Badges, and Serverless Gemini AI Proxy.

---

## Repository Structure

```text
.
├── app/                     # Native Android app (Kotlin, Jetpack Compose, Material 3)
├── gradle/                  # Gradle wrapper & dependency version catalog
├── firestore.rules          # Zero-trust per-user Firestore security rules
├── firebase.json            # Firebase config
├── web-export/              # Synced Blue-White-Purple bilingual Web app
│   ├── index.html           # 5-tab responsive shell (Home, Learn, AI Teacher, Tests, Profile)
│   ├── styles.css           # Light (default) & Dark mode tokens + Print/PDF styles
│   ├── app.js               # Safe DOM rendering, syllabus, quizzes, planner, XP, AI chat
│   ├── data/                # Class 10 notes, blueprints, MCQs & sample papers (JSON)
│   ├── api/ai-tutor.js      # Vercel serverless Gemini AI proxy
│   └── netlify/functions/   # Netlify serverless Gemini AI proxy
├── index.html               # Zero-404 redirect page for GitHub Pages
├── vercel.json              # Vercel deployment config (publishes web-export/)
├── netlify.toml             # Netlify deployment config (publishes web-export/)
├── .env.example             # Safe placeholder env file (never commit real keys!)
└── .gitignore               # Protects keystores, APKs, .env, and build caches
```

---

## Security First (सुरक्षा नियम)

- **Never commit real API keys, `.env` files, `*.jks` / `*.keystore` files, or `debug.keystore.base64` to GitHub.** The included `.gitignore` blocks all of them automatically.
- **Android App:** Uses **Firebase AI Logic** with App Check — **no Gemini API key is bundled in the APK**.
- **Web App:** Uses a server-side proxy (`/api/ai-tutor`) that reads `process.env.GEMINI_API_KEY` only on Vercel/Netlify servers — never in browser JS.
- **Monetization:** Billing, subscriptions, and ads are **strictly disabled** by default until explicitly approved and configured by the owner.

---

## 1. GitHub पर कोड कैसे अपलोड करें (Push to GitHub)

### Option A — AI Studio से सीधे
AI Studio चैट में दिए गए **GitHub** बटन पर क्लिक करें और अपनी रिपॉजिटरी चुनकर push करें।

### Option B — Command Line से
```bash
git init
git add .
git commit -m "Initial commit: SM GYAN Android + Web app"
git branch -M main
git remote add origin https://github.com/<YOUR_USERNAME>/<YOUR_REPO_NAME>.git
git push -u origin main
```

---

## 2. Web App Live कैसे करें (Zero 404 Hosting)

### Option A — Vercel (Recommended — AI Teacher सहित)
1. [Vercel](https://vercel.com) पर **Add New → Project** चुनकर इस GitHub repo को import करें (`vercel.json` अपने आप `web-export/` publish करेगा)।
2. **Settings → Environment Variables** में जोड़ें:
   - `GEMINI_API_KEY` = आपकी Google AI Studio Gemini API Key
   - `GEMINI_MODEL` = `gemini-4-hydrogen` (optional)
   - `GEMINI_FALLBACK_MODEL` = `gemini-3.5-flash-lite` (optional)
3. **Deploy** दबाएँ।

### Option B — Netlify (AI Teacher सहित)
1. [Netlify](https://www.netlify.com) पर repo connect करें (`netlify.toml` अपने आप publish + functions route करेगा)।
2. **Environment variables** में `GEMINI_API_KEY` जोड़ें और redeploy करें।

### Option C — GitHub Pages (Static — बिना AI Server Key के)
1. GitHub Repo → **Settings → Pages → Build and deployment → Source: Deploy from a branch (`main`, `/ (root)`)**।
2. रूट `index.html` बिना `404` के सीधे `./web-export/` खोल देगा। नोट्स, सिलेबस, क्विज़, सैंपल पेपर और प्लानर पूरी तरह चलेंगे। लाइव Gemini AI के लिए Vercel या Netlify इस्तेमाल करें।

---

## 3. Android App कैसे चलाएँ (Android Studio)

1. Android Studio (latest) में इस रिपॉजिटरी का root folder खोलें।
2. Gradle sync होने दें।
3. **Firebase Setup:** अपना `app/google-services.json` और Firebase Console में Debug/Release **SHA-1 / SHA-256** जोड़ें ताकि Google Sign-In और Cloud Sync चल सके।
4. Real device या emulator पर **Run** करें।
5. Play Store के लिए अपना Upload Keystore बनाकर **Build → Generate Signed Bundle (AAB)** तैयार करें और Firebase में Release SHA-1/SHA-256 जोड़ें।

---

## 4. Direct APK & AAB Download Link कैसे बनाएँ (GitHub Actions)

यह रिपॉजिटरी `.github/workflows/android-apk.yml` के साथ तैयार है। कोड GitHub पर push होते ही यह अपने-आप installable **Debug APK** बना देगा।

### A. Instant Debug APK Download Link (बिना किसी Secret के)
1. नीचे चैट में दिए गए **GitHub** बटन से यह प्रोजेक्ट अपने GitHub repo में push करें।
2. GitHub repo में **Actions → Build SM GYAN APK & AAB** खोलें।
3. Build पूरा होने पर **Artifacts → `SM-GYAN-debug-apk`** से सीधे `.apk` डाउनलोड करें।
4. **Permanent shareable link** के लिए `v1.0.0` जैसा tag push करें (`git tag v1.0.0 && git push --tags`) या **Run workflow → `publish_release = true`** चुनें — GitHub **Releases** में सीधा `.apk` download link बन जाएगा!

### B. Signed Release APK & Google Play AAB Enable करें (Optional)
GitHub Repo → **Settings → Secrets and variables → Actions** में ये 3 Secrets जोड़ें (कभी भी `.jks` या password GitHub पर commit न करें):
- `RELEASE_KEYSTORE_BASE64` — आपकी `my-upload-key.jks` फ़ाइल का base64 text (`base64 -w 0 my-upload-key.jks`)
- `STORE_PASSWORD` — Keystore का password
- `KEY_PASSWORD` — `upload` alias का password
- *(Optional)* `GOOGLE_SERVICES_JSON_BASE64` — यदि `app/google-services.json` repo में नहीं है।

Secrets जुड़ने के बाद **Run workflow** चलाते ही आपको **Signed Release APK** और **Google Play AAB (`app-release.aab`)** दोनों के download links मिल जाएँगे।

---

## 5. PWABuilder URL कैसे पाएँ (Vercel Free Deploy Checklist)

AI Studio के preview URLs login-protected होते हैं इसलिए **PWABuilder** में काम नहीं करते। असली public HTTPS URL पाने के लिए:

1. नीचे चैट में दिए गए **GitHub** बटन से यह प्रोजेक्ट अपने GitHub repo में push करें।
2. [vercel.com](https://vercel.com) खोलें → **Add New → Project** → अपना GitHub repo चुनें (`vercel.json` अपने-आप `web-export/`, `/manifest.json`, `/sw.js` headers और `/api/ai-tutor` सेट कर देगा)।
3. **Environment Variables** में `GEMINI_API_KEY` जोड़ें और **Deploy** पर क्लिक करें।
4. Vercel से मिलने वाला live URL (`https://<your-project>.vercel.app/`) कॉपी करें और सीधे [pwabuilder.com](https://www.pwabuilder.com) में paste करके अपना Android/Store package तैयार करें!

---

## Content Disclaimer / सामग्री सूचना

All preloaded chapters, model papers, marks blueprints, and exam guides are clearly labelled as **Sample / Practice Content** for study purposes. Always verify official exam dates, syllabus updates, eligibility rules, and notifications from official MP Board (`mpbse.nic.in`), CBSE, SSC, Railway, MPPSC, or respective government portals.
