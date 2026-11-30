const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_1";
const BOB_UID = "bob_student_2";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

const pastDate = (offsetMs = 5000) => new Date(Date.now() - offsetMs);
const futureDate = () => new Date(Date.now() + 60000);

test("Unauthenticated users cannot read or write any Study Mission 16+ collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").set({
      userId: ALICE_UID,
      title: "भूगोल नोट्स",
      content: "जलवायु विज्ञान",
      folder: "भूगोल (Geography)",
      topic: "मानसून",
      importantPoints: ["एल नीनो प्रभाव"],
      imageUris: [],
      bookmarked: false,
      diaryEntry: false,
      dateKey: "2026-11-29",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("UserProfile: owner create/update succeeds; cross-user, ghost fields, and future timestamps fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "शिवम कुमार",
      email: "shivam@example.com",
      examGoal: "UGC NET/JRF भूगोल + UPSC",
      dailyTargetHours: 16,
      language: "hi",
      darkThemeMode: "system",
      notificationsEnabled: true,
      focusDndEnabled: false,
      streakDays: 1,
      lastStudyDate: "2026-11-29",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update of settings succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      darkThemeMode: "dark",
      dailyTargetHours: 16,
      focusDndEnabled: true,
      updatedAt: pastDate(1000),
    })
  );

  // Ghost field injection fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastDate(500),
    })
  );

  // Immutable createdAt change fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  // Cross-user PII read fails
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());

  // Listing /users collection fails
  await assertFails(aliceDb.collection("users").get());

  // Future timestamp rejected
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      email: "bob@example.com",
      examGoal: "UPSC",
      dailyTargetHours: 12,
      language: "hi",
      darkThemeMode: "light",
      notificationsEnabled: true,
      focusDndEnabled: false,
      streakDays: 0,
      lastStudyDate: "",
      createdAt: futureDate(),
      updatedAt: futureDate(),
    })
  );
});

test("StudyNote: owner CRUD & list succeeds; cross-user and @DocumentId 'id' payload fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_geo_1").set({
      userId: ALICE_UID,
      title: "भू-आकृति विज्ञान: डेविस का अपरदन चक्र",
      content: "तरुणावस्था, प्रौढ़ावस्था एवं वृद्धावस्था का विस्तृत विश्लेषण।",
      folder: "भूगोल (Geography)",
      topic: "Geomorphology",
      importantPoints: ["संरचना, प्रक्रम और अवस्था", "पेनीप्लेन निर्माण"],
      imageUris: [],
      bookmarked: true,
      diaryEntry: false,
      dateKey: "2026-11-29",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("notes").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_geo_1").update({
      bookmarked: false,
      updatedAt: pastDate(1000),
    })
  );

  // Including @DocumentId "id" key fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_geo_2").set({
      id: "note_geo_2",
      userId: ALICE_UID,
      title: "Bad Note",
      content: "Extra id",
      folder: "भूगोल (Geography)",
      topic: "Test",
      importantPoints: [],
      imageUris: [],
      bookmarked: false,
      diaryEntry: false,
      dateKey: "2026-11-29",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Cross-user read/list/delete fails
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_geo_1").delete());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_geo_1").delete()
  );
});

test("StudySession, TestAttempt, CalendarTask, SavedLearningItem: owner valid payloads succeed and bounds enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(8000);

  // StudySession
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("study_sessions").doc("sess_1").set({
      userId: ALICE_UID,
      subject: "भूगोल (Geography)",
      focusSeconds: 5400,
      breakSeconds: 600,
      dateKey: "2026-11-29",
      focusModeUsed: true,
      summary: "जलवायु विज्ञान और कोपेन वर्गीकरण",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("study_sessions").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("study_sessions").get());

  // TestAttempt (immutable after create)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("test_attempts").doc("att_1").set({
      userId: ALICE_UID,
      testId: "net_geo_daily_1",
      testTitle: "UGC NET/JRF भूगोल दैनिक अभ्यास",
      category: "NET/JRF Geography",
      subject: "भूगोल (Geography)",
      totalQuestions: 10,
      correctCount: 8,
      incorrectCount: 2,
      unansweredCount: 0,
      negativeMarking: 0.33,
      score: 7.34,
      accuracyPercent: 80,
      durationSeconds: 420,
      weakTopics: ["समुद्र विज्ञान", "मानचित्रकला"],
      dateKey: "2026-11-29",
      createdAt: created,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("test_attempts").doc("att_1").update({
      score: 10.0,
    })
  );

  // CalendarTask
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("calendar_tasks").doc("cal_1").set({
      userId: ALICE_UID,
      title: "UGC NET भूगोल मॉक टेस्ट",
      category: "TEST",
      subject: "भूगोल (Geography)",
      dateKey: "2026-11-30",
      timeLabel: "08:00 PM",
      completed: false,
      reminderEnabled: true,
      notes: "अपरदन चक्र व भौगोलिक चिंतन दोहराना",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("calendar_tasks").doc("cal_1").update({
      completed: true,
      updatedAt: pastDate(1000),
    })
  );

  // SavedLearningItem
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saved_items").doc("sav_1").set({
      userId: ALICE_UID,
      itemType: "LECTURE",
      refId: "drishti_geo_01",
      title: "भारत का भौतिक भूगोल - मैराथन कक्षा",
      subtitle: "Drishti IAS",
      category: "भूगोल (Geography)",
      externalUrl: "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
      favorite: true,
      progressPercent: 45,
      videoNote: "हिमालय का प्रादेशिक विभाजन - सिडनी बुरार्ड",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saved_items").doc("sav_1").update({
      progressPercent: 80,
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("saved_items").get());
});

test("RevisionCard, QuestionBookmark, and PdfLibraryDoc: owner CRUD succeeds and cross-user fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(8000);

  // RevisionCard
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("revision_cards").doc("rev_1").set({
      userId: ALICE_UID,
      title: "डेविस का अपरदन चक्र",
      content: "संरचना, प्रक्रम और अवस्था",
      subject: "भूगोल (Geography)",
      sourceType: "NOTE",
      intervalDays: 1,
      repetitions: 0,
      nextReviewDateKey: "2026-11-30",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("revision_cards").doc("rev_1").update({
      intervalDays: 3,
      repetitions: 1,
      nextReviewDateKey: "2026-12-03",
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("revision_cards").get());

  // QuestionBookmark
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("question_bookmarks").doc("q_1").set({
      userId: ALICE_UID,
      questionId: "q_1",
      question: "एकरूपतावाद सिद्धांत किसने दिया?",
      options: ["वेगनर", "जेम्स हटन", "पेंक", "डेविस"],
      correctIndex: 1,
      explanation: "जेम्स हटन ने 1785 में दिया।",
      topic: "भू-आकृति विज्ञान",
      examTag: "UGC NET Geography",
      wrongAnswer: true,
      bookmarked: true,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("question_bookmarks").get());

  // PdfLibraryDoc
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("pdf_library").doc("pdf_1").set({
      userId: ALICE_UID,
      title: "NCERT भौतिक भूगोल के मूल सिद्धांत",
      uriString: "content://com.android.providers.downloads/doc/1",
      category: "भूगोल (Geography)",
      totalPages: 120,
      lastPage: 12,
      bookmarkedPages: ["4", "12"],
      annotations: ["पृष्ठ 12: प्लेट विवर्तनिकी के मुख्य बिंदु"],
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("pdf_library").get());
});

test("CommunityPost, ContentReport, and Admin CuratedResource authorization", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext("admin_uid", {
    email: "shivamkumar121a@gmail.com",
    email_verified: true,
  }).firestore();
  const created = pastDate(8000);

  // Community post create & like increment
  await assertSucceeds(
    aliceDb.collection("community_posts").doc("post_1").set({
      authorId: ALICE_UID,
      authorName: "शिवम",
      groupTag: "UGC NET/JRF भूगोल",
      title: "भौगोलिक चिंतन के लिए सर्वश्रेष्ठ रणनीति",
      body: "हम्बोल्ट, रिटर और मात्रात्मक क्रांति को तुलनात्मक तालिका से याद करें।",
      likesCount: 0,
      createdAt: created,
    })
  );
  await assertSucceeds(bobDb.collection("community_posts").get());
  await assertSucceeds(
    bobDb.collection("community_posts").doc("post_1").update({
      likesCount: 1,
    })
  );
  // Bob cannot delete Alice's post
  await assertFails(bobDb.collection("community_posts").doc("post_1").delete());
  // Admin can moderate/delete
  await assertSucceeds(adminDb.collection("community_posts").doc("post_1").delete());

  // ContentReport: Bob reports a broken link
  await assertSucceeds(
    bobDb.collection("content_reports").doc("rep_1").set({
      reporterId: BOB_UID,
      targetType: "BROKEN_LINK",
      targetRef: "cur_geo_climatology",
      reason: "लिंक नहीं खुल रहा है",
      status: "OPEN",
      createdAt: created,
    })
  );
  // Alice cannot read Bob's report; Admin can read and resolve
  await assertFails(aliceDb.collection("content_reports").doc("rep_1").get());
  await assertSucceeds(adminDb.collection("content_reports").doc("rep_1").get());
  await assertSucceeds(
    adminDb.collection("content_reports").doc("rep_1").update({ status: "RESOLVED" })
  );

  // CuratedResource: Only admin can create; signed-in students can read
  await assertFails(
    aliceDb.collection("curated_resources").doc("res_1").set({
      createdBy: ALICE_UID,
      resourceType: "TEACHER",
      title: "Unauthorized",
      subtitle: "Not admin",
      category: "UPSC",
      url: "https://example.com",
      pricingType: "FREE",
      verified: true,
      createdAt: created,
    })
  );
  await assertSucceeds(
    adminDb.collection("curated_resources").doc("res_1").set({
      createdBy: "admin_uid",
      resourceType: "PDF",
      title: "IGNOU MA भूगोल निःशुल्क सामग्री",
      subtitle: "eGyanKosh आधिकारिक ओपन कोर्सवेयर",
      category: "MA भूगोल",
      url: "https://egyankosh.ac.in",
      pricingType: "FREE",
      verified: true,
      createdAt: created,
    })
  );
  await assertSucceeds(aliceDb.collection("curated_resources").get());
});

