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

function nowPast() {
  return new Date(Date.now() - 2000);
}

test("Unauthenticated users cannot read or write any SM GYAN user data", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("timetable").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Sneaky",
      language: "EN",
      preferredTrack: "SCHOOL",
      streakCount: 0,
      createdAt: nowPast(),
      updatedAt: nowPast(),
    })
  );
});

test("Profile CRUD enforces schema, immutability, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = nowPast();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Aarav Sharma",
      language: "EN",
      preferredTrack: "SCHOOL",
      streakCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      language: "HI",
      streakCount: 3,
      lastQuizDate: "2026-12-24",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field, invalid enum, and future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: nowPast(),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      language: "FR",
      updatedAt: nowPast(),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: nowPast(),
      updatedAt: nowPast(),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
});

test("Chapter progress supports valid create, partial update, list, and rejects ID field", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ref = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("chapterProgress")
    .doc("sch_10_math_1");

  await assertSucceeds(
    ref.set({
      userId: ALICE_UID,
      chapterId: "sch_10_math_1",
      track: "SCHOOL",
      subject: "Mathematics",
      completed: true,
      bookmarked: false,
      createdAt: nowPast(),
      updatedAt: nowPast(),
    })
  );

  await assertSucceeds(
    ref.update({
      bookmarked: true,
      updatedAt: nowPast(),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chapterProgress").get()
  );

  // Reject cross-user list and @DocumentId key injection
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("chapterProgress").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("chapterProgress")
      .doc("sch_10_math_2")
      .set({
        id: "sch_10_math_2",
        userId: ALICE_UID,
        chapterId: "sch_10_math_2",
        track: "SCHOOL",
        subject: "Mathematics",
        completed: false,
        bookmarked: true,
        createdAt: nowPast(),
        updatedAt: nowPast(),
      })
  );
});

test("Quiz attempts reject impossible scores and updates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("quizAttempts")
    .doc("attempt_1");

  await assertSucceeds(
    ref.set({
      userId: ALICE_UID,
      track: "SSC",
      score: 4,
      totalQuestions: 5,
      accuracyPercent: 80,
      language: "HI",
      dateKey: "2026-12-24",
      createdAt: nowPast(),
    })
  );

  await assertFails(ref.update({ score: 5 }));
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("quizAttempts")
      .doc("attempt_bad")
      .set({
        userId: ALICE_UID,
        track: "SSC",
        score: 8,
        totalQuestions: 5,
        accuracyPercent: 100,
        language: "EN",
        dateKey: "2026-12-24",
        createdAt: nowPast(),
      })
  );
});

test("Timetable CRUD, Solved Doubts, and AI Messages enforce ownership and bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  const slotRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("timetable")
    .doc("slot_1");

  await assertSucceeds(
    slotRef.set({
      userId: ALICE_UID,
      title: "Quadratic Equations Practice",
      subject: "Mathematics",
      track: "MP_BOARD",
      dayOfWeek: 0,
      startTime: "06:30 AM",
      endTime: "07:30 AM",
      completed: false,
      createdAt: nowPast(),
      updatedAt: nowPast(),
    })
  );
  await assertSucceeds(slotRef.update({ completed: true, updatedAt: nowPast() }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("timetable").doc("slot_1").delete());
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("timetable").doc("slot_bad").set({
      userId: ALICE_UID,
      title: "Bad day",
      subject: "Math",
      track: "SCHOOL",
      dayOfWeek: 9,
      startTime: "08:00 AM",
      endTime: "09:00 AM",
      completed: false,
      createdAt: nowPast(),
      updatedAt: nowPast(),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("solvedDoubts").doc("doubt_1").set({
      userId: ALICE_UID,
      source: "PHOTO",
      track: "SCHOOL",
      questionText: "Solve 2x + 4 = 10",
      solutionText: "Step 1: 2x = 6\nStep 2: x = 3",
      language: "EN",
      createdAt: nowPast(),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("aiMessages").doc("msg_1").set({
      userId: ALICE_UID,
      role: "USER",
      text: "Explain Newton's second law in Hindi",
      trackContext: "SCHOOL",
      language: "HI",
      createdAt: nowPast(),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("aiMessages").orderBy("createdAt").get()
  );
});

test("Future timestamp injection is denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("aiMessages").doc("msg_future").set({
      userId: ALICE_UID,
      role: "USER",
      text: "Time travel",
      trackContext: "SCHOOL",
      language: "EN",
      createdAt: new Date(Date.now() + 60000),
    })
  );
});
