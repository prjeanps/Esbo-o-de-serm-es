const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_pastor_uid";
const BOB_UID = "bob_other_uid";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validSermonPayload(uid, now = new Date(Date.now() - 5000)) {
  return {
    userId: uid,
    title: "A Excelência da Palavra de Deus",
    church: "Igreja Evangélica Assembleia de Deus",
    date: "21/11/2026",
    time: "19:30",
    location: "Templo Central",
    scriptureText: "2 Timóteo 4:1-5",
    introduction: "Introdução ao sermão.",
    topics: [
      {
        id: "topic_1",
        title: "I. O Mandamento Solene",
        content: "Pregue a palavra a tempo e fora de tempo.",
      },
    ],
    conclusion: "Conclusão bíblica.",
    appeal: "Apelo ao altar.",
    createdAt: now,
    updatedAt: now,
  };
}

function validSecurityPayload(uid, lockEnabled = true, now = new Date(Date.now() - 5000)) {
  return {
    userId: uid,
    lockEnabled,
    passwordHash: lockEnabled ? "a".repeat(64) : "",
    passwordSalt: lockEnabled ? "0123456789abcdef0123456789abcdef" : "",
    hint: "Versículo favorito",
    createdAt: now,
    updatedAt: now,
  };
}

function validWorkspacePayload(uid, now = new Date(Date.now() - 5000)) {
  return {
    userId: uid,
    activeSermonId: "sermon_1",
    selectedNavIndex: 0,
    bibleTab: 1,
    bibleSearchQuery: "João",
    bibleSelectedTheme: "Todos",
    bibleSelectedBookId: "joao",
    bibleSelectedChapter: 3,
    selectedPortalId: "pregue_a_palavra",
    portalCurrentUrl: "https://pregueapalavra.simdif.com",
    timerMinutes: 35,
    deviceSessionId: "session_abc_123",
    createdAt: now,
    updatedAt: now,
  };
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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user: denied all reads and writes on sermons and settings", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("sermons").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("sermons").doc("sermon_1").set(
      validSermonPayload(ALICE_UID)
    )
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("settings").doc("security").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("settings").doc("workspace").set(
      validWorkspacePayload(ALICE_UID)
    )
  );
});

test("Authenticated owner: valid sermon create, list, get, partial update, and delete succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const sermonsCol = aliceDb.collection("users").doc(ALICE_UID).collection("sermons");

  await assertSucceeds(sermonsCol.doc("sermon_1").set(validSermonPayload(ALICE_UID)));
  await assertSucceeds(sermonsCol.doc("sermon_1").get());
  await assertSucceeds(sermonsCol.get());

  await assertSucceeds(
    sermonsCol.doc("sermon_1").update({
      title: "Título Atualizado no Computador",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(sermonsCol.doc("sermon_1").delete());
});

test("Cross-user isolation: Bob cannot read, list, create, update, or delete Alice's sermons or settings", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).collection("sermons").doc("alice_sermon").set(
      validSermonPayload(ALICE_UID)
    );
    await db.collection("users").doc(ALICE_UID).collection("settings").doc("security").set(
      validSecurityPayload(ALICE_UID)
    );
    await db.collection("users").doc(ALICE_UID).collection("settings").doc("workspace").set(
      validWorkspacePayload(ALICE_UID)
    );
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("sermons").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("sermons").doc("alice_sermon").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("sermons").doc("bob_inject").set(
      validSermonPayload(BOB_UID)
    )
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("sermons").doc("alice_sermon").update({
      title: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("sermons").doc("alice_sermon").delete()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("settings").doc("security").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("settings").doc("workspace").get()
  );
});

test("Schema & Red Team checks: rejects id field, ghost fields, immutable createdAt/userId updates, future timestamps, oversized fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const sermonsCol = aliceDb.collection("users").doc(ALICE_UID).collection("sermons");

  // 1. Reject explicit 'id' field (@DocumentId parity)
  await assertFails(
    sermonsCol.doc("sermon_with_id").set({
      id: "sermon_with_id",
      ...validSermonPayload(ALICE_UID),
    })
  );

  // 2. Reject ghost field
  await assertFails(
    sermonsCol.doc("sermon_ghost").set({
      ...validSermonPayload(ALICE_UID),
      isAdmin: true,
    })
  );

  // 3. Reject future timestamp
  await assertFails(
    sermonsCol.doc("sermon_future").set(
      validSermonPayload(ALICE_UID, new Date(Date.now() + 120000))
    )
  );

  // 4. Reject oversized title (>300)
  await assertFails(
    sermonsCol.doc("sermon_long").set({
      ...validSermonPayload(ALICE_UID),
      title: "x".repeat(301),
    })
  );

  // 5. Reject immutable createdAt or userId change on update
  await assertSucceeds(sermonsCol.doc("sermon_immutable").set(validSermonPayload(ALICE_UID)));
  await assertFails(
    sermonsCol.doc("sermon_immutable").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    sermonsCol.doc("sermon_immutable").update({
      userId: BOB_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Security & Workspace settings: owner can configure security password and sync workspace state; invalid payloads rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const settingsCol = aliceDb.collection("users").doc(ALICE_UID).collection("settings");

  // Unknown setting doc ID rejected on create
  await assertFails(settingsCol.doc("other").set(validSecurityPayload(ALICE_UID)));

  // Enabled lock with empty/short hash rejected
  await assertFails(
    settingsCol.doc("security").set({
      ...validSecurityPayload(ALICE_UID, true),
      passwordHash: "short",
    })
  );

  // Valid password lock creation and disable update succeed
  await assertSucceeds(settingsCol.doc("security").set(validSecurityPayload(ALICE_UID, true)));
  await assertSucceeds(settingsCol.doc("security").get());
  await assertSucceeds(
    settingsCol.doc("security").update({
      lockEnabled: false,
      passwordHash: "",
      passwordSalt: "",
      hint: "",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Workspace invalid nav index / bibleTab / timer minutes rejected
  await assertFails(
    settingsCol.doc("workspace").set({
      ...validWorkspacePayload(ALICE_UID),
      selectedNavIndex: 99,
    })
  );
  await assertFails(
    settingsCol.doc("workspace").set({
      ...validWorkspacePayload(ALICE_UID),
      bibleTab: 4,
    })
  );
  await assertFails(
    settingsCol.doc("workspace").set({
      ...validWorkspacePayload(ALICE_UID),
      timerMinutes: 500,
    })
  );

  // Valid workspace create and partial update succeed
  await assertSucceeds(settingsCol.doc("workspace").set(validWorkspacePayload(ALICE_UID)));
  await assertSucceeds(settingsCol.doc("workspace").get());
  await assertSucceeds(
    settingsCol.doc("workspace").update({
      selectedNavIndex: 5,
      bibleTab: 3,
      selectedPortalId: "rec_online",
      portalCurrentUrl: "https://reconline.simdif.com",
      deviceSessionId: "session_pc_456",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt on workspace update rejected
  await assertFails(
    settingsCol.doc("workspace").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
