# SM GYAN — Standalone Android App & APK Build Plan

SM GYAN is already a native Kotlin & Jetpack Compose Android application (`SM GYAN`, version `1.0`, `com.aistudio.smgyan.kqvtxm`) with custom adaptive launcher icons, splash screen, edge-to-edge full-screen UI, Firebase Auth/Firestore/AI Logic, and local offline storage. This plan audits all 16 requested features without rebuilding or removing any module, hardens offline mode/retry and Back button behavior, aligns splash and Play Store readiness settings, builds a real installable Debug APK, and provides a clear guide for generating a signed Release APK & AAB.

### User Review & Critical Decisions

> [!IMPORTANT]
> **Confirmed Choices from Phase 1:**
> - **Build Target:** Build a real, installable **Debug APK** right now and provide an exact **signed Release APK / Google Play AAB guide** (this environment does not hold your private upload keystore, so we will never claim a signed Release APK or Play Store AAB was built here unless the file actually exists).
> - **Version & Identity:** Keep `versionName = "1.0"`, `versionCode = 1`, app name **SM GYAN**, and the existing package ID (`com.aistudio.smgyan.kqvtxm`).
> - **Audit Depth:** Complete audit across all 16 requested features, offline access, and Android system Back navigation.
> - **Offline Polish:** Enable a strict offline status banner with live **Check Connection / Retry** action, quick shortcut to **Offline Saved Notes**, and explicit offline retry states in the Daily AI Digest.

> [!NOTE]
> All existing Firebase AI Logic, Firestore, Google Sign-In, signing configurations, Web companion code, and student data remain untouched and preserved.

---

### 1. Overview & Core Concept

- **What It Does:** Delivers a verified, full-screen standalone Android experience for **SM GYAN** covering School Education (**Classes 1–12**, MP Board / CBSE / State Boards), **11 Government Exam hubs** (UPSC, MPPSC, SSC, Railway, Banking, Police, Army, Patwari, MP Group 2 & 4, Teaching, Other), AI Teacher, AI Doubt Solver (Photo/Voice/Text), Smart Notes Generator, Practice Tests & Unlimited Quizzes, Previous Year Question Papers, Daily Current Affairs, GK & Vocabulary, Study Planner, Progress Tracker, Bilingual Hindi/English UI, Student Profile & Login, Bookmarks & Saved Notes, Dark Mode, and a Professional Dashboard.
- **Target Audience:** Indian school students (Classes 1–12) and government exam aspirants installing SM GYAN directly on Android phones and tablets, including low-connectivity environments.
- **Key Value:** Native full-screen reliability (no browser bar, seamless cold-start splash, adaptive icons, persistent offline study library, honest connectivity retry states, and predictable system Back navigation).

---

### 2. User Experience & Visual Design

- **Key User Flows to Verify & Harden:**
  - *Cold Launch → Splash → Home:* Seamless `#10152F` Deep Navy window background matching the animated in-app splash so there is zero color flash on launch.
  - *Offline Detection & Recovery:* When internet drops, a prominent banner appears across the app with two working actions: **Retry** (re-validates live network status immediately) and **Saved Notes** (jumps straight into offline-downloaded chapters, bookmarks, and saved notes).
  - *Daily AI Digest Offline State:* Displays cached affairs/GK/vocabulary immediately when offline, and shows a clear offline notice with a working **Retry** button instead of silently disabling controls.
  - *Predictable System Back Navigation:* Secondary routes pop cleanly back to their parent view, and pressing Back on non-Home bottom tabs (`Subjects`, `AI Teacher`, `Tests`, `Profile`) returns smoothly to **Home** before exiting the app.
  - *All 16 Core Modules:* Verified end-to-end with light/dark mode, Hindi/English switching, responsive layout (`Compact` phone bottom dock with elevated AI button vs `Medium/Expanded` navigation rail), and minimum `48.dp` touch targets.
- **Visual Identity & Theme:** Preserves the established SM GYAN palette — Deep Navy (`#10152F`), Royal Purple (`#6D28D9`), Electric Blue (`#2563EB`), Soft Background (`#F5F7FC`), and White Cards (`#FFFFFF`) with full dark-mode contrast, rounded `18.dp` cards, and `Noto Sans Devanagari` / `Plus Jakarta Sans` typography.
- **Interactive Feedback & Motion:** Subtle fade transitions across bottom tabs, animated offline banner visibility, immediate loading/error/retry banners for every AI task, and clear confirmation snackbars on offline saves and connection checks.

---

### 3. Key Product Decisions & Trade-Offs

- **Debug APK Here, Signed Release APK/AAB via User Keystore:**
  - *Chosen Approach:* Generate and verify an actual installable Debug APK directly in this environment, leave release signing configuration completely untouched, and provide exact instructions to export a signed Release APK / Play Store AAB via AI Studio's export menu or local Android Studio.
  - *Why:* Protects your signing identity and obeys strict honesty—only claiming build artifacts that are actually generated and verified on disk.
  - *Alternatives Considered:* Creating a throwaway unsigned/dummy release keystore (rejected — unsafe for future Play Store updates and violates signing config rules).
- **Safe ProGuard / R8 Readiness Rules:**
  - *Chosen Approach:* Add protective ProGuard rules for Firebase, Google Sign-In / Credential Manager, and data serialization so your future minified AAB builds cleanly when enabled.
  - *Why:* Prevents runtime crashes in release builds while keeping current build behavior stable.
- **Strict Offline Banner + Active Re-check:**
  - *Chosen Approach:* Upgrade the existing global offline banner with a real **Retry** network probe and a **Saved Notes** shortcut, plus explicit offline retry messaging inside the Daily Digest card.
  - *Why:* Gives students immediate confidence about what works offline and one-tap recovery when signal returns.

---

### 4. Technical Architecture & Verification Strategy *(Technical Reference)*

```
┌──────────────────────────────────────────────────────────────────────┐
│                      SM GYAN Standalone Android                      │
│  ┌─────────────────────┐   ┌──────────────────────────────────────┐  │
│  │ Cold-Start Splash & │──►│ App Check + Edge-to-Edge Compose UI  │  │
│  │ Adaptive App Icons  │   │ (Phone Dock / Tablet Rail + BackNav) │  │
│  └─────────────────────┘   └──────────────────┬───────────────────┘  │
│                                               │                      │
│        ┌──────────────────────────────────────┼────────────────┐     │
│        ▼                                      ▼                ▼     │
│  ┌──────────────────┐   ┌───────────────────────┐   ┌──────────────┐ │
│  │ Connectivity &   │   │ 16 Verified Modules   │   │ Local + Cloud│ │
│  │ Strict Offline   │◄──┤ Home • Classes 1–12 • │──►│ Persistence  │ │
│  │ Banner + Retry   │   │ 11 Govt • AI Teacher  │   │ (Offline JSON│ │
│  │ + Saved Shortcut │   │ & Doubt • Notes • PYQ │   │ + Firestore) │ │
│  └──────────────────┘   │ Daily Digest • Quiz • │   └──────────────┘ │
│                         │ Planner • Profile     │                    │
│                         └───────────────────────┘                    │
│                                                                      │
│  Build Output & Play Readiness:                                      │
│  • Verified Debug APK built & size-checked on disk                   │
│  • Play Policy check (icon, permissions, metadata, ProGuard rules)   │
│  • Exact Signed Release APK & Play Store AAB export instructions     │
└──────────────────────────────────────────────────────────────────────┘
```

- **State & Data Integrity:** Preserves `LocalGyanStore` offline snapshot (chapters, bookmarks, saved AI notes, saved AI answers, Daily Digest cache, quizzes, planner, profile, referral code) alongside optional Google Sign-In + Firebase Firestore sync and Firebase AI Logic (`Firebase.ai` with App Check, zero exposed API keys).
- **Interactive Handler Mapping:**
  - *Offline Banner Retry* → invokes ViewModel connectivity re-check and notifies the user whether internet is restored or still offline.
  - *Offline Banner Saved Notes* → switches directly to the Learning Library (offline chapters, bookmarks, and saved notes).
  - *Daily Digest Offline Retry* → displays honest offline error notice when disconnected and triggers real Gemini generation once online.
  - *Tab-Level Back Navigation* → returns from `Subjects`, `AI Teacher`, `Tests`, or `Profile` to `Home` before allowing app exit.
- **Verification Pipeline (Before Claiming Completion):**
  1. Run unit & Robolectric tests covering offline persistence, connectivity retry, all 16 feature modules, Classes 1–12, 11 Govt Exam hubs, Dark Mode, Hindi/English switching, and Back/state transitions.
  2. Run `compile_applet` to validate full Android compilation.
  3. Build the actual installable Debug APK (`:app:assembleDebug`), confirm the `.apk` file exists on disk with its exact path, size, and SHA-256 digest.
  4. Audit Google Play compliance (title ≤ 30 chars, clean permissions without broad storage access, custom adaptive PNG launcher icons across all densities with no legacy `.webp` duplicates, zero dynamic code loading).
  5. Deliver honest build status, clear step-by-step instructions for generating the signed Release APK & AAB via AI Studio export or Android Studio, and preserve all existing project files.
