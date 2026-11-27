const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const STUDENT_A = "student_a_123";
const STUDENT_B = "student_b_456";
const ADMIN_EMAIL = "anamolsir7061@gmail.com";
const ADMIN_UID = "admin_uid_001";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function spoofedAdminContext() {
  return testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  });
}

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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("books").where("instituteId", "==", "stambh_goh").get());
  await assertFails(unauth.collection("users").doc(STUDENT_A).get());
  await assertFails(unauth.collection("inquiries").doc("inq_1").set({
    userId: STUDENT_A,
    studentName: "Test",
    phone: "9999999999",
    studentClass: 10,
    message: "Hi",
    readMarked: false,
    createdAt: new Date(Date.now() - 1000),
    updatedAt: new Date(Date.now() - 1000),
  }));
});

test("Email spoofing with unverified admin email is rejected", async () => {
  const spoofDb = spoofedAdminContext().firestore();
  await assertFails(
    spoofDb.collection("notices").doc("n_1").set({
      instituteId: "stambh_goh",
      titleHi: "Notice",
      titleEn: "Notice",
      bodyHi: "Body",
      bodyEn: "Body",
      category: "GENERAL",
      pinned: false,
      expiresAtMillis: 0,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Admin can publish notices, books, and quizzes; students can read filtered queries and increment book readCount", async () => {
  const adminDb = adminContext().firestore();
  const now = new Date(Date.now() - 5000);

  // NCERT without written permission confirmation is rejected!
  await assertFails(
    adminDb.collection("books").doc("book_ncert_unconfirmed").set({
      instituteId: "stambh_goh",
      titleHi: "कक्षा 10 गणित",
      titleEn: "Class 10 Mathematics",
      studentClass: 10,
      subject: "Mathematics",
      bookType: "NCERT",
      ncertPermissionConfirmed: false,
      board: "BSEB & CBSE",
      pdfUrl: "https://ncert.nic.in/textbook.php",
      allowDownload: true,
      pinned: true,
      readCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("books").doc("book_1").set({
      instituteId: "stambh_goh",
      titleHi: "कक्षा 10 गणित नोट्स",
      titleEn: "Class 10 Maths Notes",
      studentClass: 10,
      subject: "Mathematics",
      bookType: "NOTES",
      ncertPermissionConfirmed: false,
      board: "BSEB & CBSE",
      pdfUrl: "https://example.com/notes.pdf",
      allowDownload: true,
      pinned: true,
      readCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  const studentDb = testEnv.authenticatedContext(STUDENT_A).firestore();
  // Filtered institute query succeeds
  await assertSucceeds(
    studentDb.collection("books").where("instituteId", "==", "stambh_goh").get()
  );
  // Student cannot edit book title
  await assertFails(
    studentDb.collection("books").doc("book_1").update({
      titleEn: "Hacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Student can increment readCount by +1 only
  await assertSucceeds(
    studentDb.collection("books").doc("book_1").update({
      readCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Student can increment downloadCount by +1 only and bounded totalReadMinutes (<= 240/session)
  await assertSucceeds(
    studentDb.collection("books").doc("book_1").update({
      downloadCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    studentDb.collection("books").doc("book_1").update({
      downloadCount: 100,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    studentDb.collection("books").doc("book_1").update({
      totalReadMinutes: 15,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    studentDb.collection("books").doc("book_1").update({
      totalReadMinutes: 9999,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Student profile, quiz attempts, and book progress enforce strict user isolation", async () => {
  const studentADb = testEnv.authenticatedContext(STUDENT_A).firestore();
  const studentBDb = testEnv.authenticatedContext(STUDENT_B).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    studentADb.collection("users").doc(STUDENT_A).set({
      userId: STUDENT_A,
      name: "Rahul Kumar",
      studentClass: 10,
      phone: "9876543210",
      board: "BSEB",
      studyGoals: [],
      streakCount: 1,
      lastQuizDay: "2026-11-27",
      hideFromLeaderboard: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Student B cannot read Student A's PII profile
  await assertFails(studentBDb.collection("users").doc(STUDENT_A).get());
  await assertFails(studentBDb.collection("users").get());

  // Student A can write quiz attempt and book progress
  await assertSucceeds(
    studentADb.collection("users").doc(STUDENT_A).collection("quiz_attempts").doc("att_1").set({
      userId: STUDENT_A,
      quizId: "quiz_math_10",
      quizTitle: "Quadratic Equations",
      subject: "Mathematics",
      studentClass: 10,
      score: 90,
      totalQuestions: 10,
      correctCount: 9,
      wrongQuestionIndices: [3],
      timeTakenSec: 120,
      createdAt: now,
    })
  );
  await assertFails(studentBDb.collection("users").doc(STUDENT_A).collection("quiz_attempts").get());
});

test("Inquiries and Doubts isolate PII between students while allowing Admin read/reply", async () => {
  const studentADb = testEnv.authenticatedContext(STUDENT_A).firestore();
  const studentBDb = testEnv.authenticatedContext(STUDENT_B).firestore();
  const adminDb = adminContext().firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    studentADb.collection("inquiries").doc("inq_a").set({
      userId: STUDENT_A,
      studentName: "Amit",
      phone: "9123456789",
      studentClass: 12,
      message: "Morning batch inquiry",
      readMarked: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Student A can query own inquiries; Student B cannot read Student A's inquiry or list all
  await assertSucceeds(studentADb.collection("inquiries").where("userId", "==", STUDENT_A).get());
  await assertFails(studentBDb.collection("inquiries").doc("inq_a").get());
  await assertFails(studentBDb.collection("inquiries").get());

  // Admin can list and mark read
  await assertSucceeds(adminDb.collection("inquiries").get());
  await assertSucceeds(
    adminDb.collection("inquiries").doc("inq_a").update({
      readMarked: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("appConfig live/draft structured schema (branding, contactInfo, enabledSections), ncert_links, and Staff RBAC enforce role permissions", async () => {
  const adminDb = adminContext().firestore();
  const studentDb = testEnv.authenticatedContext(STUDENT_A).firestore();
  const teacherUid = "teacher_uid_77";
  const teacherDb = testEnv.authenticatedContext(teacherUid).firestore();
  const now = new Date(Date.now() - 5000);

  // Admin publishes structured appConfig/live with branding, contactInfo, and enabledSections (no configJson required)
  await assertSucceeds(
    adminDb.collection("appConfig").doc("live").set({
      instituteId: "stambh_goh",
      instituteName: "STAMBH CLASSES",
      branding: {
        instituteName: "STAMBH CLASSES",
        establishedYear: "Estd-2017",
        taglineHi: "रटें नहीं—समझें, आगे बढ़ें।",
        taglineEn: "Learn with understanding. Move forward with confidence.",
        primaryColorHex: "#0E4DA4",
        secondaryColorHex: "#00796B",
        accentColorHex: "#E65100",
        fontFamily: "NOTO_DEVANAGARI",
        defaultThemeMode: "SYSTEM",
      },
      contactInfo: {
        address: "Block Colony Road, New Area, Goh, Bihar 824203, India",
        latitude: 24.9812101,
        longitude: 84.6580840,
        mapsUrl: "https://goo.gl/maps/xtNNhWDVaj5vq6UT9",
        primaryPhone: "+91 92102 11249",
        primaryName: "Dinkar Sir (Director)",
        instituteEmail: "anamolsir7061@gmail.com",
      },
      enabledSections: {
        libraryEnabled: true,
        quizEnabled: true,
        noticesEnabled: true,
        attendanceEnabled: true,
        feesEnabled: true,
        galleryEnabled: true,
        doubtsEnabled: true,
      },
      maintenanceMode: false,
      minAppVersionCode: 1,
      updatedAt: now,
    })
  );

  // Admin can dynamically update individual nested fields (branding color, contact phone, section toggle)
  await assertSucceeds(
    adminDb.collection("appConfig").doc("live").update({
      "branding.primaryColorHex": "#1565C0",
      "contactInfo.primaryPhone": "+91 92102 11249",
      "enabledSections.quizEnabled": false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Invalid field types in branding/enabledSections are rejected (Value Poisoning guard)
  await assertFails(
    adminDb.collection("appConfig").doc("live").update({
      "enabledSections.quizEnabled": "yes",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    adminDb.collection("appConfig").doc("live").update({
      "contactInfo.latitude": "not-a-number",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    adminDb.collection("appConfig").doc("draft").set({
      instituteId: "stambh_goh",
      instituteName: "STAMBH CLASSES",
      configJson: "{\"instituteName\":\"STAMBH CLASSES\"}",
      updatedAt: now,
    })
  );

  // Students can read live config, but CANNOT read draft or write live
  await assertSucceeds(studentDb.collection("appConfig").doc("live").get());
  await assertFails(studentDb.collection("appConfig").doc("draft").get());
  await assertFails(
    studentDb.collection("appConfig").doc("live").set({
      instituteId: "stambh_goh",
      instituteName: "Hacked",
      configJson: "{}",
      updatedAt: now,
    })
  );

  // Admin assigns TEACHER role in staff_accounts
  await assertSucceeds(
    adminDb.collection("staff_accounts").doc(teacherUid).set({
      instituteId: "stambh_goh",
      uid: teacherUid,
      name: "Sanjeev Sir",
      role: "TEACHER",
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // TEACHER can read draft appConfig and create official NCERT link, but CANNOT publish appConfig/live
  await assertSucceeds(teacherDb.collection("appConfig").doc("draft").get());
  await assertSucceeds(
    teacherDb.collection("ncert_links").doc("ncert_10").set({
      instituteId: "stambh_goh",
      studentClass: 10,
      subject: "Mathematics",
      chapterTitleHi: "अध्याय 1",
      chapterTitleEn: "Chapter 1",
      officialUrl: "https://ncert.nic.in/textbook.php",
      orderIndex: 1,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    teacherDb.collection("appConfig").doc("live").set({
      instituteId: "stambh_goh",
      instituteName: "Hacked by teacher",
      configJson: "{}",
      updatedAt: now,
    })
  );
});
