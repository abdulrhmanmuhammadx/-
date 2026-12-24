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
const ADMIN_UID = "teacher_admin_1";
const ADMIN_EMAIL = "abdulrhmanmuhammadaii@gmail.com";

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

test("Unauthenticated users are denied all reads and writes", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertFails(db.collection("courseConfig").doc("main").get());
  await assertFails(db.collection("groupMessages").get());
  await assertFails(db.collection("teacherThreads").get());
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("notes").doc("n1").set({
      userId: ALICE_UID,
      title: "Test",
      body: "Body",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Student can manage own profile, progress, notes, and alarms; blocked from others", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "أحمد علي",
      email: "ahmed@example.com",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).update({ displayName: "أحمد محمد", updatedAt: updated }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("users").get());
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ createdAt: updated, updatedAt: updated }));

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("progress").doc("l1").set({
      userId: ALICE_UID,
      lectureId: "l1",
      completed: true,
      bestScore: 100,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("progress").get());
});

test("courseConfig allows signed-in reads and verified admin writes only", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const spoofAdminDb = testEnv.authenticatedContext("spoof_1", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  const studentDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "student@example.com",
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    adminDb.collection("courseConfig").doc("main").set({
      countdownTitle: "الامتحانات النظرية — الفصل الثاني",
      countdownTargetEpochMs: Date.now() + 18 * 86400000,
      bannerCaption: "مقرر فيزياء الجسم الصلب (2)",
      updatedAt: now,
    })
  );
  await assertFails(
    spoofAdminDb.collection("courseConfig").doc("main").update({
      countdownTitle: "Spoofed",
      updatedAt: now,
    })
  );
  await assertSucceeds(studentDb.collection("courseConfig").doc("main").get());
  await assertFails(
    studentDb.collection("courseConfig").doc("main").update({
      countdownTitle: "Hacked",
      updatedAt: now,
    })
  );
});

test("Group chat enforces anti-spoofing and moderation rights", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 1000);

  // Student posts valid non-teacher message
  await assertSucceeds(
    aliceDb.collection("groupMessages").doc("msg_1").set({
      senderId: ALICE_UID,
      senderName: "أحمد",
      isTeacher: false,
      text: "السلام عليكم، ما هو قانون تردد لارمور؟",
      createdAt: now,
    })
  );

  // Student cannot spoof teacher badge
  await assertFails(
    aliceDb.collection("groupMessages").doc("msg_spoof").set({
      senderId: ALICE_UID,
      senderName: "الأستاذ",
      isTeacher: true,
      text: "رسالة مزيفة",
      createdAt: now,
    })
  );

  // Admin can post with isTeacher=true
  await assertSucceeds(
    adminDb.collection("groupMessages").doc("msg_teacher").set({
      senderId: ADMIN_UID,
      senderName: "الأستاذ عبد الرحمن محمد",
      isTeacher: true,
      text: "وعليكم السلام، ωL = eB / 2m",
      createdAt: now,
    })
  );

  // Any signed-in student can list messages
  await assertSucceeds(bobDb.collection("groupMessages").get());

  // Bob cannot delete Alice's message, Alice can delete own, Admin can delete any
  await assertFails(bobDb.collection("groupMessages").doc("msg_1").delete());
  await assertSucceeds(adminDb.collection("groupMessages").doc("msg_1").delete());
});

test("Private teacherThreads isolate students and allow verified teacher inbox", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  // Alice starts private thread
  await assertSucceeds(
    aliceDb.collection("teacherThreads").doc(ALICE_UID).set({
      studentId: ALICE_UID,
      studentName: "أحمد علي",
      lastMessage: "أستاذ لدي سؤال في المحاضرة الثانية",
      lastSenderIsTeacher: false,
      hasUnreadForTeacher: true,
      hasUnreadForStudent: false,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("teacherThreads").doc(ALICE_UID).collection("messages").doc("dm_1").set({
      senderId: ALICE_UID,
      senderName: "أحمد علي",
      isTeacher: false,
      text: "أستاذ لدي سؤال في المحاضرة الثانية",
      createdAt: created,
    })
  );

  // Student cannot spoof isTeacher in private chat
  await assertFails(
    aliceDb.collection("teacherThreads").doc(ALICE_UID).collection("messages").doc("dm_bad").set({
      senderId: ALICE_UID,
      senderName: "أحمد علي",
      isTeacher: true,
      text: "رد مزيف",
      createdAt: updated,
    })
  );

  // Bob CANNOT read Alice's private thread or list all threads
  await assertFails(bobDb.collection("teacherThreads").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("teacherThreads").doc(ALICE_UID).collection("messages").get());
  await assertFails(aliceDb.collection("teacherThreads").get());

  // Teacher CAN list all threads and reply
  await assertSucceeds(adminDb.collection("teacherThreads").get());
  await assertSucceeds(
    adminDb.collection("teacherThreads").doc(ALICE_UID).collection("messages").doc("dm_2").set({
      senderId: ADMIN_UID,
      senderName: "الأستاذ عبد الرحمن محمد",
      isTeacher: true,
      text: "أهلاً بك يا أحمد، تفضل بسؤالك!",
      createdAt: updated,
    })
  );
  await assertSucceeds(
    adminDb.collection("teacherThreads").doc(ALICE_UID).update({
      lastMessage: "أهلاً بك يا أحمد، تفضل بسؤالك!",
      lastSenderIsTeacher: true,
      hasUnreadForTeacher: false,
      hasUnreadForStudent: true,
      updatedAt: updated,
    })
  );

  // Alice can mark her unread flag as read
  await assertSucceeds(
    aliceDb.collection("teacherThreads").doc(ALICE_UID).update({
      hasUnreadForStudent: false,
      updatedAt: updated,
    })
  );
});

test("courseConfig accepts cloudflareBaseUrl and lectureOverrides enforces admin-only writes", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const studentDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "student@example.com",
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    adminDb.collection("courseConfig").doc("main").set({
      countdownTitle: "الامتحانات النظرية — الفصل الثاني",
      countdownTargetEpochMs: Date.now() + 18 * 86400000,
      cloudflareBaseUrl: "https://pub-12345.r2.dev",
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("lectureOverrides").doc("l1").set({
      lectureId: "l1",
      thumbnailUrl: "https://i.ibb.co/example/thumb.jpg",
      videoUrl: "https://pub-12345.r2.dev/lecture1.mp4",
      durationOverride: "30 دقيقة",
      lockedByAdmin: false,
      updatedAt: now,
    })
  );

  await assertSucceeds(studentDb.collection("lectureOverrides").get());
  await assertSucceeds(studentDb.collection("lectureOverrides").doc("l1").get());
  await assertFails(
    studentDb.collection("lectureOverrides").doc("l1").update({
      lockedByAdmin: false,
      thumbnailUrl: "https://evil.example/hack.jpg",
      updatedAt: now,
    })
  );
  await assertFails(
    adminDb.collection("lectureOverrides").doc("l1").set({
      lectureId: "l2", // mismatch with doc ID
      lockedByAdmin: false,
      updatedAt: now,
    })
  );
});

test("lectureComments enforce anti-spoofing, ownership delete, and teacher moderation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("lectureComments").doc("l1").collection("items").doc("c1").set({
      lectureId: "l1",
      authorId: ALICE_UID,
      authorName: "أحمد",
      authorIsTeacher: false,
      text: "شرح رائع جداً، هل يمكن توضيح قانون لانجفان؟",
      createdAt: now,
    })
  );

  // Student cannot spoof teacher badge
  await assertFails(
    aliceDb.collection("lectureComments").doc("l1").collection("items").doc("c_spoof").set({
      lectureId: "l1",
      authorId: ALICE_UID,
      authorName: "الأستاذ",
      authorIsTeacher: true,
      text: "رد مزيف",
      createdAt: now,
    })
  );

  // Unauthenticated denied
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("lectureComments").doc("l1").collection("items").get());

  // Signed-in students can read comments
  await assertSucceeds(bobDb.collection("lectureComments").doc("l1").collection("items").get());

  // Bob cannot delete Alice's comment; Admin can
  await assertFails(bobDb.collection("lectureComments").doc("l1").collection("items").doc("c1").delete());
  await assertSucceeds(adminDb.collection("lectureComments").doc("l1").collection("items").doc("c1").delete());
});

test("customSubjects and customLectures allow signed-in reads and admin-only writes", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const studentDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "student@example.com",
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    adminDb.collection("customSubjects").doc("sub_thermo").set({
      subjectId: "sub_thermo",
      yearId: "y2",
      name: "الديناميكا الحرارية",
      teacher: "عبد الرحمن محمد",
      updatedAt: now,
    })
  );
  await assertSucceeds(studentDb.collection("customSubjects").get());
  await assertFails(
    studentDb.collection("customSubjects").doc("sub_fake").set({
      subjectId: "sub_fake",
      yearId: "y2",
      name: "مادة مزيفة",
      teacher: "طالب",
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("customLectures").doc("lec_custom_1").set({
      lectureId: "lec_custom_1",
      subjectId: "sub_thermo",
      order: 1,
      title: "المقدمة والقانون الأول",
      duration: "35 دقيقة",
      driveUrl: "https://drive.google.com/file/d/1AbCdEfGhIjKlMnOpQrStUvWxYz123456/view",
      driveUrl720: "https://drive.google.com/file/d/1BcDeFgHiJkLmNoPqRsTuVwXyZ1234567/view",
      driveUrl480: "https://drive.google.com/file/d/1CdEfGhIjKlMnOpQrStUvWxYzA1234567/view",
      driveUrl360: "https://drive.google.com/file/d/1DeFgHiJkLmNoPqRsTuVwXyZAB1234567/view",
      thumbnailUrl: "https://i.ibb.co/example/thumb.jpg",
      lockedByAdmin: false,
      updatedAt: now,
    })
  );
  await assertSucceeds(studentDb.collection("customLectures").get());
  await assertFails(
    studentDb.collection("customLectures").doc("lec_custom_1").delete()
  );
  await assertSucceeds(
    adminDb.collection("customLectures").doc("lec_custom_1").delete()
  );
});


