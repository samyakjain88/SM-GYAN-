# SM GYAN — Synced Web App (`web-export/`)

यह **SM GYAN** (*"Learn Smart. Achieve More."*) का अपडेटेड द्विभाषी (**Hindi + English**) वेब संस्करण है, जो Android ऐप की नई **Blue, White & Purple** थीम (**Light डिफ़ॉल्ट + Dark मोड टॉगल**) के साथ सिंक है।

## शामिल सुविधाएँ
- **5-टैब नेविगेशन:** Home, Learn, AI Teacher, Tests & Planner, Profile
- **Class 10 Syllabus Tracker:** सभी 6 विषयों के चेकबॉक्स, प्रगति बार और सैंपल अंक भार
- **Notes, Formulas & Print-to-PDF:** बुकमार्क, खोज बार, सैंपल पेपर और प्रिंट/PDF सपोर्ट
- **Govt Exams Sample Guides:** SSC, Railway, Banking, Police, MP Patwari, MPPSC व Other
- **Timed / Untimed Quizzes:** टाइमर, व्याख्या, कमज़ोर विषय विश्लेषण और गलत प्रश्न पुनः प्रयास
- **Smart Study Planner:** साप्ताहिक टाइमटेबल और परीक्षा तिथि लक्ष्य
- **6-Mode AI Teacher Proxy:** `/api/ai-tutor` के ज़रिए सुरक्षित Gemini AI (Vercel/Netlify पर)
- **XP, Levels & Badges:** स्थानीय ब्राउज़र स्टोरेज में सुरक्षित (साफ़ करने के विकल्प सहित)

## Local Test
`fetch("./data/...")` के लिए लोकल HTTP सर्वर से चलाएँ (`file://` पर नहीं):
```bash
cd web-export
npx serve .
```
