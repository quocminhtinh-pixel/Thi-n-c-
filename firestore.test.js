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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write profiles or readings", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("profiles").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("readings").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("profiles").doc("p1").set({
      userId: ALICE_UID,
      displayName: "Minh",
      birthYear: 1995,
      birthMonth: 8,
      birthDay: 15,
      birthHourIndex: 4,
      birthMinute: 30,
      gender: "MALE",
      primaryProfile: true,
      createdAt: new Date(Date.now() - 2000),
      updatedAt: new Date(Date.now() - 2000),
    })
  );
});

test("Owner can create, list, update, and delete birth profile; cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  const profileRef = aliceDb.collection("users").doc(ALICE_UID).collection("profiles").doc("profile_1");
  await assertSucceeds(
    profileRef.set({
      userId: ALICE_UID,
      displayName: "Nguyễn Minh",
      birthYear: 1996,
      birthMonth: 5,
      birthDay: 20,
      birthHourIndex: 3,
      birthMinute: 15,
      gender: "MALE",
      birthPlace: "Hà Nội",
      primaryProfile: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("profiles").get());
  await assertSucceeds(
    profileRef.update({
      displayName: "Nguyễn Minh Anh",
      birthPlace: "TP.HCM",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt cannot be overwritten
  await assertFails(
    profileRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Ghost field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("profiles").doc("profile_2").set({
      userId: ALICE_UID,
      id: "profile_2",
      displayName: "Test",
      birthYear: 1996,
      birthMonth: 5,
      birthDay: 20,
      birthHourIndex: 3,
      birthMinute: 15,
      gender: "FEMALE",
      primaryProfile: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("profiles").doc("profile_3").set({
      userId: ALICE_UID,
      displayName: "Future",
      birthYear: 1996,
      birthMonth: 5,
      birthDay: 20,
      birthHourIndex: 3,
      birthMinute: 15,
      gender: "FEMALE",
      primaryProfile: false,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user access denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("profiles").doc("profile_1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("profiles").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("profiles").doc("profile_1").delete());

  await assertSucceeds(profileRef.delete());
});

test("Owner can manage readings with bounded symbols and valid categories", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  const readingRef = aliceDb.collection("users").doc(ALICE_UID).collection("readings").doc("reading_1");
  await assertSucceeds(
    readingRef.set({
      userId: ALICE_UID,
      category: "TAROT",
      title: "Trải bài Quá khứ – Hiện tại – Tương lai",
      question: "Sự nghiệp quý tới của tôi?",
      summary: "Thời điểm chuyển giao mạnh mẽ và đầy cơ hội.",
      details: "Lá 1: The Fool... Lá 2: The Magician... Lá 3: The Star...",
      symbols: ["The Fool (Xuôi)", "The Magician (Xuôi)", "The Star (Xuôi)"],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("readings").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("readings").doc("reading_1").get());

  // Invalid category rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("readings").doc("reading_bad").set({
      userId: ALICE_UID,
      category: "UNKNOWN_TYPE",
      title: "Bad",
      summary: "Bad summary",
      symbols: [],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(readingRef.delete());
});
