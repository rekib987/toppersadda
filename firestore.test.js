const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_001";
const BOB_UID = "bob_uid_002";
const CHARLIE_UID = "charlie_uid_003";
const CODE = "TF7K9M2P";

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

function makeGroupPayload(ownerUid, ownerName, code = CODE, overrides = {}) {
  const ts = new Date(Date.now() - 5000);
  return {
    inviteCode: code,
    name: "Class 12 Physics Toppers",
    targetClass: "Class 12",
    description: "Daily Pomodoro check-ins & PYQ sprints",
    ownerId: ownerUid,
    memberUids: [ownerUid],
    memberNames: { [ownerUid]: ownerName },
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

test("Unauthenticated users cannot read, list, or create study groups", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("study_groups").doc(CODE).get());
  await assertFails(unauthDb.collection("study_groups").get());
  await assertFails(
    unauthDb.collection("study_groups").doc(CODE).set(makeGroupPayload(ALICE_UID, "Alice"))
  );
});

test("Owner can create a valid group, list own groups, and update details", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("study_groups").doc(CODE).set(makeGroupPayload(ALICE_UID, "Alice"))
  );

  // Matches Kotlin query: .whereArrayContains("memberUids", uid)
  await assertSucceeds(
    aliceDb.collection("study_groups").where("memberUids", "array-contains", ALICE_UID).get()
  );

  // Unfiltered list must fail
  await assertFails(aliceDb.collection("study_groups").get());

  // Partial update of group details succeeds
  await assertSucceeds(
    aliceDb.collection("study_groups").doc(CODE).update({
      name: "Class 12 JEE Physics Squad",
      description: "Target 99+ percentile",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable field tamper (ownerId or createdAt) fails
  await assertFails(
    aliceDb.collection("study_groups").doc(CODE).update({
      ownerId: BOB_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Shadow field injection fails
  await assertFails(
    aliceDb.collection("study_groups").doc("TFNEW001").set(
      makeGroupPayload(ALICE_UID, "Alice", "TFNEW001", { isVerified: true })
    )
  );
});

test("Friend can look up group by invite code, join themselves, and cannot hijack others", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("study_groups").doc(CODE).set(makeGroupPayload(ALICE_UID, "Alice"))
  );

  // Bob can get group doc using exact invite code
  await assertSucceeds(bobDb.collection("study_groups").doc(CODE).get());

  // Bob cannot list Alice's groups before joining
  await assertFails(
    bobDb.collection("study_groups").where("memberUids", "array-contains", ALICE_UID).get()
  );

  // Bob cannot join by adding Charlie instead
  await assertFails(
    bobDb.collection("study_groups").doc(CODE).update({
      memberUids: [ALICE_UID, CHARLIE_UID],
      memberNames: { [ALICE_UID]: "Alice", [CHARLIE_UID]: "Charlie" },
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob validly joins by adding ONLY himself
  await assertSucceeds(
    bobDb.collection("study_groups").doc(CODE).update({
      memberUids: [ALICE_UID, BOB_UID],
      memberNames: { [ALICE_UID]: "Alice", [BOB_UID]: "Bob" },
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot delete Alice's group
  await assertFails(bobDb.collection("study_groups").doc(CODE).delete());

  // Bob can leave the group cleanly
  await assertSucceeds(
    bobDb.collection("study_groups").doc(CODE).update({
      memberUids: [ALICE_UID],
      memberNames: { [ALICE_UID]: "Alice" },
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Non-member Charlie cannot post a message into Alice's group
  await assertFails(
    charlieDb
      .collection("study_groups")
      .doc(CODE)
      .collection("messages")
      .doc("msg_1")
      .set({
        groupCode: CODE,
        senderId: CHARLIE_UID,
        senderName: "Charlie",
        text: "Spam message",
        memberUids: [ALICE_UID],
        createdAt: new Date(Date.now() - 500),
      })
  );
});

test("Group members can post and list messages; future timestamps and updates are blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("study_groups").doc(CODE).set(makeGroupPayload(ALICE_UID, "Alice"))
  );
  await assertSucceeds(
    bobDb.collection("study_groups").doc(CODE).update({
      memberUids: [ALICE_UID, BOB_UID],
      memberNames: { [ALICE_UID]: "Alice", [BOB_UID]: "Bob" },
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Alice sends a check-in message with denormalized memberUids
  await assertSucceeds( 
    aliceDb
      .collection("study_groups")
      .doc(CODE)
      .collection("messages")
      .doc("msg_001")
      .set({
        groupCode: CODE,
        senderId: ALICE_UID,
        senderName: "Alice",
        text: "Finished 2 hours of Electrostatics!",
        memberUids: [ALICE_UID, BOB_UID],
        createdAt: new Date(Date.now() - 1000),
      })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb
      .collection("study_groups")
      .doc(CODE)
      .collection("messages")
      .doc("msg_future")
      .set({
        groupCode: CODE,
        senderId: ALICE_UID,
        senderName: "Alice",
        text: "Future message",
        memberUids: [ALICE_UID, BOB_UID],
        createdAt: new Date(Date.now() + 60000),
      })
  );

  // Bob lists messages with matching array-contains filter
  await assertSucceeds(
    bobDb
      .collection("study_groups")
      .doc(CODE)
      .collection("messages")
      .where("memberUids", "array-contains", BOB_UID)
      .get()
  );

  // Messages are immutable (update denied)
  await assertFails(
    aliceDb
      .collection("study_groups")
      .doc(CODE)
      .collection("messages")
      .doc("msg_001")
      .update({ text: "Edited text" })
  );

  // Owner can delete group
  await assertSucceeds(aliceDb.collection("study_groups").doc(CODE).delete());
});
