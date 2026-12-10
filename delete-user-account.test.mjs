import test from "node:test";
import assert from "node:assert/strict";
import {
  assertOwnershipVerified,
  processAccountDeletionRequest,
  USER_SUBCOLLECTIONS
} from "./delete-user-account.mjs";

function createFakeFirestore(initialUsers = {}) {
  // Deep-clone user docs & subcollections: users[uid] = { root: {...}|null, subcollections: { clients: { id: {...} }, ... } }
  const store = new Map();
  for (const [uid, data] of Object.entries(initialUsers)) {
    const subs = new Map();
    for (const sub of USER_SUBCOLLECTIONS) {
      const docs = new Map(Object.entries(data.subcollections?.[sub] || {}));
      subs.set(sub, docs);
    }
    store.set(uid, {
      root: data.root ?? null,
      subcollections: subs
    });
  }

  function makeUserDocRef(uid) {
    return {
      id: uid,
      collection(subName) {
        return {
          async get() {
            const userEntry = store.get(uid);
            const docsMap = userEntry?.subcollections.get(subName) || new Map();
            const docs = Array.from(docsMap.entries()).map(([docId, docData]) => ({
              id: docId,
              data: () => docData,
              ref: {
                async delete() {
                  docsMap.delete(docId);
                }
              }
            }));
            return {
              size: docs.length,
              docs
            };
          }
        };
      },
      async get() {
        const userEntry = store.get(uid);
        return {
          exists: Boolean(userEntry?.root)
        };
      },
      async delete() {
        const userEntry = store.get(uid);
        if (userEntry) {
          userEntry.root = null;
        }
      },
      async listCollections() {
        const userEntry = store.get(uid);
        if (!userEntry) return [];
        const nonEmpty = [];
        for (const [subName, docsMap] of userEntry.subcollections.entries()) {
          if (docsMap.size > 0) {
            nonEmpty.push(makeUserDocRef(uid).collection(subName));
          }
        }
        return nonEmpty;
      }
    };
  }

  return {
    store,
    collection(name) {
      assert.equal(name, "users");
      return {
        doc(uid) {
          return makeUserDocRef(uid);
        }
      };
    },
    async recursiveDelete(docRef) {
      const userEntry = store.get(docRef.id);
      if (!userEntry) return;
      userEntry.root = null;
      for (const docsMap of userEntry.subcollections.values()) {
        docsMap.clear();
      }
    }
  };
}

function createFakeAuth(usersByEmail = {}) {
  const emailToUser = new Map();
  const uidToUser = new Map();
  for (const [email, uid] of Object.entries(usersByEmail)) {
    const record = { uid, email };
    emailToUser.set(email.toLowerCase(), record);
    uidToUser.set(uid, record);
  }

  return {
    deletedUids: [],
    async getUserByEmail(email) {
      const found = emailToUser.get(email.toLowerCase());
      if (!found) {
        const err = new Error("User not found");
        err.code = "auth/user-not-found";
        throw err;
      }
      return found;
    },
    async getUser(uid) {
      const found = uidToUser.get(uid);
      if (!found) {
        const err = new Error("User not found");
        err.code = "auth/user-not-found";
        throw err;
      }
      return found;
    },
    async deleteUser(uid) {
      const existing = uidToUser.get(uid);
      if (existing) {
        uidToUser.delete(uid);
        emailToUser.delete(existing.email.toLowerCase());
      }
      this.deletedUids.push(uid);
    }
  };
}

test("assertOwnershipVerified rejects mismatched or missing sender emails", () => {
  assert.throws(() => assertOwnershipVerified("", "user@test.com"), /obligatorio/);
  assert.throws(() => assertOwnershipVerified("user@test.com", ""), /--verified-sender-email/);
  assert.throws(
    () => assertOwnershipVerified("victim@test.com", "attacker@test.com"),
    /Verificación de titularidad rechazada/
  );
  assert.doesNotThrow(() =>
    assertOwnershipVerified("TestUser@Gmail.com", "testuser@gmail.com")
  );
});

test("processAccountDeletionRequest in dryRun or without confirmExecute does not delete", async () => {
  const uid = "test_uid_1";
  const auth = createFakeAuth({ "testuser@gmail.com": uid });
  const firestore = createFakeFirestore({
    [uid]: {
      root: { email: "testuser@gmail.com" },
      subcollections: {
        clients: { c_1: { name: "Socio 1" } },
        payments: { p_1: { amount: 1500 } },
        measurements: { m_1: { weight: 75 } },
        backups: { b_1: { status: "EXITOSO" } },
        settings: { preferences: { gymName: "Test Gym" } }
      }
    }
  });

  const dryRes = await processAccountDeletionRequest({
    auth,
    firestore,
    targetEmail: "testuser@gmail.com",
    verifiedSenderEmail: "testuser@gmail.com",
    dryRun: true,
    confirmExecute: false
  });
  assert.equal(dryRes.status, "DRY_RUN");
  assert.equal(dryRes.deleted, false);
  assert.equal(dryRes.subcollectionCounts.clients, 1);
  assert.equal(auth.deletedUids.length, 0);

  const noConfirmRes = await processAccountDeletionRequest({
    auth,
    firestore,
    targetEmail: "testuser@gmail.com",
    verifiedSenderEmail: "testuser@gmail.com",
    dryRun: false,
    confirmExecute: false
  });
  assert.equal(noConfirmRes.status, "CONFIRMATION_REQUIRED");
  assert.equal(noConfirmRes.deleted, false);
  assert.equal(auth.deletedUids.length, 0);
});

test("processAccountDeletionRequest recursively deletes Firestore, deletes Auth user, isolates other accounts, and verifies 0 remaining", async () => {
  const uidA = "test_uid_delete";
  const uidB = "test_uid_keep";
  const auth = createFakeAuth({
    "delete.me@gmail.com": uidA,
    "keep.me@gmail.com": uidB
  });
  const firestore = createFakeFirestore({
    [uidA]: {
      root: { email: "delete.me@gmail.com" },
      subcollections: {
        clients: { c_1: { name: "Cliente Borrar" } },
        payments: { p_1: { amount: 1000 } },
        measurements: { m_1: { weight: 80 } },
        backups: { backup_1: { status: "EXITOSO" } },
        settings: { preferences: { gymName: "Gym Borrar" } }
      }
    },
    [uidB]: {
      root: { email: "keep.me@gmail.com" },
      subcollections: {
        clients: { c_1: { name: "Cliente Intacto" } },
        payments: { p_1: { amount: 2500 } }
      }
    }
  });

  const result = await processAccountDeletionRequest({
    auth,
    firestore,
    targetEmail: "delete.me@gmail.com",
    verifiedSenderEmail: "delete.me@gmail.com",
    dryRun: false,
    confirmExecute: true
  });

  assert.equal(result.status, "DELETED_AND_VERIFIED");
  assert.equal(result.uid, uidA);
  assert.equal(result.remainingDocs, 0);
  assert.equal(result.authDeleted, true);
  assert.equal(result.deleted, true);

  // Auth user A deleted, Auth user B untouched
  assert.deepEqual(auth.deletedUids, [uidA]);
  await assert.rejects(() => auth.getUser(uidA), { code: "auth/user-not-found" });
  const intactUser = await auth.getUser(uidB);
  assert.equal(intactUser.uid, uidB);

  // Firestore user B untouched
  assert.equal(firestore.store.get(uidB).subcollections.get("clients").size, 1);
  assert.equal(firestore.store.get(uidB).subcollections.get("payments").size, 1);
});

test("processAccountDeletionRequest rejects unauthorized third-party deletion attempt before touching Firebase", async () => {
  const uid = "test_uid_victim";
  let authLookupCalled = false;
  const auth = {
    async getUserByEmail() {
      authLookupCalled = true;
      return { uid };
    }
  };
  const firestore = createFakeFirestore();

  await assert.rejects(
    () =>
      processAccountDeletionRequest({
        auth,
        firestore,
        targetEmail: "victim@gmail.com",
        verifiedSenderEmail: "thirdparty@gmail.com",
        confirmExecute: true
      }),
    /Verificación de titularidad rechazada/
  );
  assert.equal(authLookupCalled, false);
});
