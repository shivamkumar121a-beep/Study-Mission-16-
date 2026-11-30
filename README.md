# Study Mission 16+ — Ultimate Hindi Education Super App

**Study Mission 16+** is an Android-first, distraction-free Hindi-medium digital university and personal study companion designed for financially disadvantaged and self-study students preparing for **UPSC Civil Services, UGC NET/JRF (Paper 1 & Geography Paper 2), MA Geography, UPPCS / State PCS, and RRB / Railway exams**.

---

## Core Modules

1. **Guest Mode & Google Sign-In**:
   - Students can immediately start free offline/on-device learning in **Guest Mode** (zero unauthenticated Firestore calls).
   - Sign in with **Google (Jetpack Credential Manager)** to unlock private Firebase Firestore cloud sync, Study Community, broken-link reporting, and multi-device backup.
2. **Distraction-Free Official Classes & Teacher Library**:
   - Official Hindi educational channels (Drishti IAS, Khan Sir, Sanskriti IAS, StudyIQ IAS, Vision IAS, Utkarsh Classes, Unacademy, UGC/NCERT) with embedded `youtube-nocookie.com` playback, video progress tracking, video bookmarks, free alternatives for paid batches, and broken-link reporting.
3. **Super Hindi AI Personal Teacher, Voice Teacher & Reasoning Engine**:
   - Powered by **Firebase AI Logic (Gemini 2.5 Flash)** with App Check (no hardcoded API keys).
   - 9 Teaching Modes including **"विशेषज्ञ की तरह सोचें" (Think Like an Expert)**, optional 11-point structured teaching format, Hindi Speech-to-Text input, Android Hindi Text-to-Speech (Normal & 0.75x Slow speed + Repeat), PDF/photo multimodal Q&A, AI Flashcards, and offline fallback notes.
4. **Mains & MA Geography Answer Writing Evaluation**:
   - Evaluate typed answers or uploaded handwritten answer-sheet photos across 8 transparent rubric criteria with a clear non-official practice score notice.
5. **Complete PDF University & Offline PDF Reader**:
   - Built-in Android `PdfRenderer` reader with multi-page zoom, page bookmarks, highlights/annotations, annotation search, AI page summary, export to notes, and verified open-access directories (NCERT, IGNOU eGyanKosh, e-PG Pathshala, Constitution of India, UPSC/NTA PYQs, PIB).
6. **Geography Map & Atlas Lab + Diagram Lab**:
   - Interactive Compose Canvas maps (India Physical/Rivers, Resources/Agriculture, World Physical/Ocean Currents) with tap-able facts and a "Locate on Map" quiz, plus 6 interactive vector geography diagrams.
7. **Mock Tests, Verified PYQ Bank, Wrong-Answer Notebook & PDF Reports**:
   - Clear distinction between `आधिकारिक PYQ`, `अभ्यास प्रश्न`, and `AI अभ्यास (PYQ नहीं)` — never fabricating PYQs.
   - Configurable negative marking, countdown timer, Question Bookmarking, automatic Wrong-Answer Notebook with one-tap reattempt, and PDF result export.
8. **16-Hour Study Tracker, Focus Mode, Planner, Spaced Repetition & Analytics**:
   - Live 16-hour stopwatch, full-screen Focus Mode with break intervals, AI timetable generator, automatic missed-task rescheduling, 1-3-7-15-30 day spaced repetition queue, and Compose Canvas analytics charts.
9. **Scholarships, Study Community & Admin Content Panel**:
   - Verified government scholarship & free coaching portals (NSP, UGC JRF, UP Abhyudaya, SWAYAM, DACE), authenticated Study Community with moderation reporting, transparent Feature Status Dashboard, and role-gated Admin Panel.
10. **Privacy, Data Export & Account Deletion**:
    - Zero-Trust Firestore security rules, in-app Privacy Policy & Terms viewer, one-tap personal backup export, and self-service Account & Cloud Data Deletion.

---

## Building with GitHub Actions

This repository includes `.github/workflows/android-apk.yml`:
- Every push / pull request automatically builds `app/build/outputs/apk/debug/app-debug.apk` and uploads it as a GitHub Actions artifact.
- To enable signed release APK/AAB builds, add GitHub repository secrets: `KEYSTORE_BASE64`, `STORE_PASSWORD`, `KEY_PASSWORD`, and (optionally) `GOOGLE_SERVICES_JSON_BASE64`.

## Local Build

```bash
gradle :app:assembleDebug
```

## Free-Tier Service Notes
- **Firebase Spark Plan**: Generous free tier for Firebase Authentication, Firestore, and Firebase AI Logic (subject to Google Cloud/Firebase Spark quotas).
- **Zero Paid Third-Party SDKs**: Uses native Android `PdfRenderer`, `TextToSpeech`, `RecognizerIntent`, `PickVisualMedia`, `OpenDocument`, and official public YouTube Atom RSS feeds.
