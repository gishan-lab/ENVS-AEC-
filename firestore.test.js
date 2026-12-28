const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated user: denied all reads and writes", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").get());
  await assertFails(
    unauth.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Unauthorized",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("aiNotes").get());
});

test("User profile: owner create, partial update, immutable guards, shadow field & future timestamp rejected", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 10000);
  const now = new Date(Date.now() - 1000);
  const future = new Date(Date.now() + 60000);

  // Valid Kotlin-mirrored create payload (no @DocumentId id field, optional nulls omitted)
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Rahul Gazi",
      email: "rgazi6184@gmail.com",
      studentId: "CU-2026-001",
      subjectName: "ENVS",
      subjectCode: "CVAC-ENVS01",
      courseCode: "BA",
      semesterTitle: "1st Semester",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Valid owner read
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).get());

  // List on /users collection is denied (PII isolation)
  await assertFails(alice.collection("users").get());

  // Valid partial update preserving createdAt
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      studentId: "CU-2026-002",
      subjectCode: "AEC1",
      updatedAt: now,
    })
  );

  // Reject mutating immutable createdAt
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject shadow/ghost field (privilege escalation attempt)
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      role: "SUPER_ADMIN",
      updatedAt: now,
    })
  );

  // Reject future timestamp
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      displayName: "Tampered",
      updatedAt: future,
    })
  );

  // Cross-user read & write denied
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(bob.collection("users").doc(ALICE_UID).update({ displayName: "Hijacked", updatedAt: now }));
  await assertFails(bob.collection("users").doc(ALICE_UID).delete());
});

test("Bookmarks subcollection: owner CRUD + list succeeds; cross-user & invalid ID/payload rejected", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);
  const now = new Date(Date.now() - 1000);

  // Empty list allowed for owner
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("bookmarks").get());

  // Valid bookmark create (no id field)
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("bookmarks").doc("bm_envs_1").set({
      userId: ALICE_UID,
      title: "CVAC ENVS01 Notes",
      subtitle: "ENVS",
      chapterId: "ch_envs_cvac01_pdf",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Reject bookmark containing forbidden @DocumentId `id` field
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("bookmarks").doc("bm_bad").set({
      id: "bm_bad",
      userId: ALICE_UID,
      title: "Bad Bookmark",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Reject bookmark update with oversized title
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("bookmarks").doc("bm_envs_1").update({
      title: "x".repeat(161),
      updatedAt: now,
    })
  );

  // Reject cross-user list/get/delete
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("bookmarks").doc("bm_envs_1").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("bookmarks").doc("bm_envs_1").delete());

  // Valid owner delete
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("bookmarks").doc("bm_envs_1").delete());
});

test("Saved AI Notes subcollection: owner create/list/delete succeeds; cross-user & ghost fields rejected", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("aiNotes").doc("note_1").set({
      userId: ALICE_UID,
      question: "স্থিতিশীল উন্নয়ন কাকে বলে?",
      answer: "ভবিষ্যৎ প্রজন্মের নিজস্ব চাহিদা পূরণের সক্ষমতা অক্ষুণ্ণ রেখে বর্তমান প্রজন্মের চাহিদা পূরণ।",
      subjectTag: "ENVS",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Owner list matches Kotlin query
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("aiNotes").get());

  // Reject ghost field
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("aiNotes").doc("note_2").set({
      userId: ALICE_UID,
      question: "Valid?",
      answer: "Yes",
      isAdmin: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Cross-user isolation
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("aiNotes").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("aiNotes").doc("note_1").get());
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("aiNotes").doc("note_1").delete());
});

test("Registrations: student creates PENDING, submits UTR, blocked from self-PAID or listing; Admin approves & salted SHA-256 6-digit code unlocks", async () => {
  const crypto = require("node:crypto");
  const ADMIN_UID = "admin_owner_1";
  const admin = testEnv
    .authenticatedContext(ADMIN_UID, { email: "rgazi6184@gmail.com", email_verified: true })
    .firestore();
  const spoofAdmin = testEnv
    .authenticatedContext("spoof_999", { email: "rgazi6184@gmail.com", email_verified: false })
    .firestore();
  const student = testEnv
    .authenticatedContext(ALICE_UID, { email: "student1@gmail.com", email_verified: true })
    .firestore();
  const other = testEnv
    .authenticatedContext(BOB_UID, { email: "other@gmail.com", email_verified: true })
    .firestore();
  const unauth = testEnv.unauthenticatedContext().firestore();

  const past = new Date(Date.now() - 10000);
  const now = new Date(Date.now() - 1000);

  // Unauthenticated denied
  await assertFails(unauth.collection("registrations").doc(ALICE_UID).get());
  await assertFails(unauth.collection("registrations").get());

  // Student CANNOT self-create as PAID
  await assertFails(
    student.collection("registrations").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Cheater",
      email: "student1@gmail.com",
      feeAmount: 20,
      paymentStatus: "PAID",
      createdAt: past,
      lastActiveAt: past,
      updatedAt: past,
    })
  );

  // Student CAN create PENDING_PAYMENT record with own verified email
  await assertSucceeds(
    student.collection("registrations").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Ananya Das",
      email: "student1@gmail.com",
      phone: "9876543210",
      studentId: "CU-2026-101",
      courseCode: "BA",
      semesterTitle: "1st Semester",
      feeAmount: 20,
      paymentStatus: "PENDING_PAYMENT",
      completedChapters: 2,
      quizAttempts: 1,
      createdAt: past,
      lastActiveAt: past,
      updatedAt: past,
    })
  );

  // Student CANNOT list all registrations (PII protection)
  await assertFails(student.collection("registrations").get());
  // Spoofed unverified admin email CANNOT list registrations
  await assertFails(spoofAdmin.collection("registrations").get());
  // Other student CANNOT read Alice's registration
  await assertFails(other.collection("registrations").doc(ALICE_UID).get());

  // Student submits UTR proof -> AWAITING_VERIFICATION
  await assertSucceeds(
    student.collection("registrations").doc(ALICE_UID).update({
      utr: "412345678901",
      paymentStatus: "AWAITING_VERIFICATION",
      paymentSubmittedAt: now,
      lastActiveAt: now,
      updatedAt: now,
    })
  );

  // Student updates live activity stats cleanly
  await assertSucceeds(
    student.collection("registrations").doc(ALICE_UID).update({
      completedChapters: 4,
      quizAttempts: 2,
      lastActiveAt: now,
      updatedAt: now,
    })
  );

  // Student CANNOT self-mark PAID without matching hash
  await assertFails(
    student.collection("registrations").doc(ALICE_UID).update({
      paymentStatus: "PAID",
      approvedAt: now,
      approvedBy: "code_verified",
      submittedCode: "123456",
      lastActiveAt: now,
      updatedAt: now,
    })
  );

  // Admin CAN list all registrations
  await assertSucceeds(admin.collection("registrations").get());

  // Admin generates salted SHA-256 hash for 6-digit code "482917"
  const salt = "a1b2c3d4e5f60718293a4b5c6d7e8f90";
  const secretCode = "482917";
  const hash = crypto.createHash("sha256").update(`${salt}:${secretCode}`, "utf8").digest("hex");

  await assertSucceeds(
    admin.collection("registrations").doc(ALICE_UID).update({
      unlockCodeSalt: salt,
      unlockCodeHash: hash,
      updatedAt: now,
    })
  );

  // Student submitting WRONG 6-digit code is DENIED
  await assertFails(
    student.collection("registrations").doc(ALICE_UID).update({
      submittedCode: "000000",
      paymentStatus: "PAID",
      approvedAt: now,
      approvedBy: "code_verified",
      lastActiveAt: now,
      updatedAt: now,
    })
  );

  // Student submitting CORRECT 6-digit code "482917" SUCCEEDS and unlocks PAID
  await assertSucceeds(
    student.collection("registrations").doc(ALICE_UID).update({
      submittedCode: secretCode,
      paymentStatus: "PAID",
      approvedAt: now,
      approvedBy: "code_verified",
      lastActiveAt: now,
      updatedAt: now,
    })
  );

  // Admin can directly approve Bob
  await assertSucceeds(
    other.collection("registrations").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Sourav Roy",
      email: "other@gmail.com",
      feeAmount: 20,
      paymentStatus: "PENDING_PAYMENT",
      createdAt: past,
      lastActiveAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    admin.collection("registrations").doc(BOB_UID).update({
      paymentStatus: "PAID",
      approvedAt: now,
      approvedBy: "rgazi6184@gmail.com",
      updatedAt: now,
    })
  );
});

test("Payment config: signed-in users can read, only verified Admin rgazi6184@gmail.com can edit", async () => {
  const admin = testEnv
    .authenticatedContext("admin_owner_1", { email: "rgazi6184@gmail.com", email_verified: true })
    .firestore();
  const student = testEnv
    .authenticatedContext(ALICE_UID, { email: "student1@gmail.com", email_verified: true })
    .firestore();
  const unauth = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauth.collection("appConfig").doc("payment").get());
  await assertFails(
    student.collection("appConfig").doc("payment").set({
      ownerUpiId: "evil@upi",
      feeAmount: 0,
      updatedAt: now,
    })
  );

  // Invalid UPI rejected even for admin
  await assertFails(
    admin.collection("appConfig").doc("payment").set({
      ownerUpiId: "not-a-valid-upi",
      feeAmount: 20,
      updatedAt: now,
    })
  );

  // Valid config saved by Admin
  await assertSucceeds(
    admin.collection("appConfig").doc("payment").set({
      ownerUpiId: "envsstudy@okaxis",
      ownerWhatsApp: "919000000000",
      payeeName: "ENVS AEC",
      feeAmount: 20,
      instructionsNote: "Pay ₹20 and enter UTR to receive your 6-digit code on Gmail.",
      updatedAt: now,
    })
  );

  // Student can read config
  await assertSucceeds(student.collection("appConfig").doc("payment").get());
  // Nobody can list appConfig
  await assertFails(student.collection("appConfig").get());
  await assertFails(admin.collection("appConfig").get());
});

test("Helpline email rahulgazi844@gmail.com is blocked from creating/updating /users and /registrations", async () => {
  const helplineAuth = testEnv
    .authenticatedContext("helpline_uid_1", { email: "RahulGazi844@gmail.com", email_verified: true })
    .firestore();
  const normalAuth = testEnv
    .authenticatedContext("normal_uid_2", { email: "student2@gmail.com", email_verified: true })
    .firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(
    helplineAuth.collection("users").doc("helpline_uid_1").set({
      userId: "helpline_uid_1",
      displayName: "Helpline User",
      email: "rahulgazi844@gmail.com",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(
    helplineAuth.collection("registrations").doc("helpline_uid_1").set({
      userId: "helpline_uid_1",
      displayName: "Helpline User",
      email: "rahulgazi844@gmail.com",
      feeAmount: 20,
      paymentStatus: "PENDING_PAYMENT",
      createdAt: now,
      lastActiveAt: now,
      updatedAt: now,
    })
  );

  // Even a different UID cannot spoof the helpline email in payload
  await assertFails(
    normalAuth.collection("users").doc("normal_uid_2").set({
      userId: "normal_uid_2",
      displayName: "Spoof User",
      email: "rahulgazi844@gmail.com",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    normalAuth.collection("registrations").doc("normal_uid_2").set({
      userId: "normal_uid_2",
      displayName: "Spoof User",
      email: "rahulgazi844@gmail.com",
      feeAmount: 20,
      paymentStatus: "PENDING_PAYMENT",
      createdAt: now,
      lastActiveAt: now,
      updatedAt: now,
    })
  );
});

test("Master 6-digit FREE secret code hash on /appConfig/payment unlocks registration with free_code_verified", async () => {
  const crypto = require("node:crypto");
  const admin = testEnv
    .authenticatedContext("admin_owner_1", { email: "rgazi6184@gmail.com", email_verified: true })
    .firestore();
  const student = testEnv
    .authenticatedContext("free_student_1", { email: "freestudent@gmail.com", email_verified: true })
    .firestore();
  const past = new Date(Date.now() - 10000);
  const now = new Date(Date.now() - 1000);

  const masterSalt = "0f1e2d3c4b5a69788796a5b4c3d2e1f0";
  const masterCode = "739154";
  const masterHash = crypto.createHash("sha256").update(`${masterSalt}:${masterCode}`, "utf8").digest("hex");

  await assertSucceeds(
    admin.collection("appConfig").doc("payment").set({
      ownerUpiId: "edunova@okaxis",
      payeeName: "EduNova",
      feeAmount: 20,
      secretCodeSalt: masterSalt,
      secretCodeHash: masterHash,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    student.collection("registrations").doc("free_student_1").set({
      userId: "free_student_1",
      displayName: "Free Student",
      email: "freestudent@gmail.com",
      feeAmount: 20,
      paymentStatus: "PENDING_PAYMENT",
      createdAt: past,
      lastActiveAt: past,
      updatedAt: past,
    })
  );

  // Wrong code rejected
  await assertFails(
    student.collection("registrations").doc("free_student_1").update({
      submittedCode: "111111",
      paymentStatus: "PAID",
      approvedAt: now,
      approvedBy: "free_code_verified",
      lastActiveAt: now,
      updatedAt: now,
    })
  );

  // Valid master 6-digit code unlocks FREE registration
  await assertSucceeds(
    student.collection("registrations").doc("free_student_1").update({
      submittedCode: masterCode,
      paymentStatus: "PAID",
      approvedAt: now,
      approvedBy: "free_code_verified",
      lastActiveAt: now,
      updatedAt: now,
    })
  );
});
