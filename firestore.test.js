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
const DATABASE_ID = "ai-studio-android-novacobr-de1dd1a5-32ae-4add-89ab-da8a5dac263b";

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

test("Unauthenticated user: cannot read client data", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("clients").get());
});

test("Alice can create and read her own clients", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const clientRef = aliceDb.collection("users").doc(ALICE_UID).collection("clients").doc("client_1");
  await assertSucceeds(
    clientRef.set({
      userId: ALICE_UID,
      localId: 1,
      name: "Juan Perez",
      phone: "809-555-1234",
      membershipType: "MENSUAL",
      membershipFee: 500,
      paidAmount: 500,
      status: "ACTIVO",
      isPaidToday: true
    })
  );
  await assertSucceeds(clientRef.get());
});

test("Bob cannot read or write Alice's clients", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(ALICE_UID).collection("clients").doc("client_1").set({
      userId: ALICE_UID,
      name: "Juan Perez",
      membershipType: "MENSUAL",
      membershipFee: 500,
      status: "ACTIVO"
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("clients").doc("client_1").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("clients").doc("client_1").set({
      userId: BOB_UID,
      name: "Hacked",
      membershipType: "MENSUAL",
      membershipFee: 500,
      status: "ACTIVO"
    })
  );
});

test("Alice can record payments under her account", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const paymentRef = aliceDb.collection("users").doc(ALICE_UID).collection("payments").doc("payment_1");
  await assertSucceeds(
    paymentRef.set({
      userId: ALICE_UID,
      localId: 1,
      clientId: 1,
      clientName: "Juan Perez",
      amount: 1000,
      date: Date.now(),
      membershipType: "MENSUAL",
      paymentMethod: "EFECTIVO"
    })
  );
});

test("Bob cannot read Alice's payments", async () => {
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("payments").get());
});

test("Alice can save and restore full backup snapshots", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const backupRef = aliceDb.collection("users").doc(ALICE_UID).collection("backups").doc("backup_1");
  await assertSucceeds(
    backupRef.set({
      userId: ALICE_UID,
      clientsCount: 10,
      paymentsCount: 25,
      measurementsCount: 5,
      timestamp: Date.now(),
      backupDataJson: JSON.stringify({ version: 1, clients: [] }),
      status: "EXITOSO"
    })
  );
  await assertSucceeds(backupRef.get());
});

test("Alice can delete her own Firestore data across subcollections and root user doc", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const aliceUserRef = aliceDb.collection("users").doc(ALICE_UID);
  const clientRef = aliceUserRef.collection("clients").doc("client_del");
  const settingsRef = aliceUserRef.collection("settings").doc("preferences");

  await assertSucceeds(aliceUserRef.set({ uid: ALICE_UID }));
  await assertSucceeds(clientRef.set({
    userId: ALICE_UID,
    name: "Cliente Temporal",
    membershipType: "MENSUAL",
    membershipFee: 500,
    status: "ACTIVO"
  }));
  await assertSucceeds(settingsRef.set({ userId: ALICE_UID, gymName: "Test Gym" }));

  await assertSucceeds(clientRef.delete());
  await assertSucceeds(settingsRef.delete());
  await assertSucceeds(aliceUserRef.delete());
});

test("Bob cannot delete Alice's Firestore documents or backups", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const aliceUser = context.firestore().collection("users").doc(ALICE_UID);
    await aliceUser.set({ uid: ALICE_UID });
    await aliceUser.collection("clients").doc("client_protected").set({
      userId: ALICE_UID,
      name: "Socio Protegido",
      membershipType: "MENSUAL",
      membershipFee: 1000,
      status: "ACTIVO"
    });
    await aliceUser.collection("backups").doc("backup_protected").set({
      userId: ALICE_UID,
      clientsCount: 1,
      paymentsCount: 0,
      measurementsCount: 0,
      backupDataJson: "{\"version\":1}"
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).delete());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("clients").doc("client_protected").delete());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("backups").doc("backup_protected").delete());
});

