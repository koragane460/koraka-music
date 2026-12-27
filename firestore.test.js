const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const OWNER_UID = "uid_owner_rii";
const OWNER_EMAIL = "inspiration9102@gmail.com";
const FRIEND_UID = "uid_friend_2";
const FRIEND_EMAIL = "friend2@example.com";
const OUTSIDER_UID = "uid_outsider";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

let testEnv;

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

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

const pastTs = () => new Date(Date.now() - 1500);
const futureTs = () => new Date(Date.now() + 60000);

test("owner can write and read likedTracks", async () => {
  const db = testEnv.authenticatedContext("user_a").firestore();
  const ref = db
    .collection("users")
    .doc("user_a")
    .collection("likedTracks")
    .doc("audius_123");
  const ts = pastTs();

  await assertSucceeds(
    ref.set({
      userId: "user_a",
      trackId: "audius_123",
      title: "Midnight Run",
      artist: "SynthWave",
      sourceLabel: "Audius",
      isFullTrack: true,
      durationMs: 210000,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(ref.get());
});

test("unauthenticated or cross-user access is denied", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const other = testEnv.authenticatedContext("user_b").firestore();
  const refUnauth = unauth
    .collection("users")
    .doc("user_a")
    .collection("likedTracks")
    .doc("audius_123");
  const refOther = other
    .collection("users")
    .doc("user_a")
    .collection("likedTracks")
    .doc("audius_123");

  await assertFails(refUnauth.get());
  await assertFails(refOther.get());
  await assertFails(refOther.delete());
});

test("owner can save valid audio settings and reject invalid speed", async () => {
  const db = testEnv.authenticatedContext("user_a").firestore();
  const ref = db
    .collection("users")
    .doc("user_a")
    .collection("settings")
    .doc("audio");

  await assertSucceeds(
    ref.set({
      userId: "user_a",
      playbackSpeed: 1.25,
      autoPlayNext: true,
      bassBoostStrength: 400,
      equalizerPreset: "Bass",
      updatedAt: pastTs(),
    })
  );

  await assertFails(
    ref.set({
      userId: "user_a",
      playbackSpeed: 5.0,
      autoPlayNext: true,
      bassBoostStrength: 400,
      equalizerPreset: "Bass",
      updatedAt: pastTs(),
    })
  );
});

test("KR-1 owner profile + counter + owner-locked appConfig/updates enforced", async () => {
  const ownerDb = testEnv
    .authenticatedContext(OWNER_UID, { email: OWNER_EMAIL })
    .firestore();
  const friendDb = testEnv
    .authenticatedContext(FRIEND_UID, { email: FRIEND_EMAIL })
    .firestore();
  const ts = pastTs();

  await assertSucceeds(
    ownerDb.collection("meta").doc("korakaCounter").set({
      nextNumber: 2,
      ownerUid: OWNER_UID,
    })
  );
  await assertSucceeds(
    ownerDb.collection("korakaIds").doc("KR-1").set({
      uid: OWNER_UID,
      korakaId: "KR-1",
      korakaNumber: 1,
      createdAt: ts,
    })
  );
  await assertSucceeds(
    ownerDb.collection("users").doc(OWNER_UID).set({
      userId: OWNER_UID,
      korakaId: "KR-1",
      korakaNumber: 1,
      displayName: "Rii",
      displayNameLower: "rii",
      photoUrl: "",
      isOwner: true,
      isOnline: true,
      lastActiveAt: ts,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Non-owner cannot escalate isOwner = true
  await assertFails(
    friendDb.collection("users").doc(FRIEND_UID).set({
      userId: FRIEND_UID,
      korakaId: "KR-1",
      korakaNumber: 1,
      displayName: "FakeOwner",
      displayNameLower: "fakeowner",
      isOwner: true,
      isOnline: true,
      lastActiveAt: ts,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid KR-2 friend registration succeeds
  await assertSucceeds(
    friendDb.collection("meta").doc("korakaCounter").update({
      nextNumber: 3,
    })
  );
  await assertSucceeds(
    friendDb.collection("korakaIds").doc("KR-2").set({
      uid: FRIEND_UID,
      korakaId: "KR-2",
      korakaNumber: 2,
      createdAt: ts,
    })
  );
  await assertSucceeds(
    friendDb.collection("users").doc(FRIEND_UID).set({
      userId: FRIEND_UID,
      korakaId: "KR-2",
      korakaNumber: 2,
      displayName: "Alya",
      displayNameLower: "alya",
      isOwner: false,
      isOnline: true,
      lastActiveAt: ts,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Owner updates presence cleanly, cannot tamper korakaId or createdAt
  await assertSucceeds(
    ownerDb.collection("users").doc(OWNER_UID).update({
      isOnline: false,
      lastActiveAt: pastTs(),
      updatedAt: pastTs(),
    })
  );
  await assertFails(
    friendDb.collection("users").doc(FRIEND_UID).update({
      isOwner: true,
      updatedAt: pastTs(),
    })
  );

  // Owner can write /appConfig/updates; friend can read it, cannot write it
  const updatesRefOwner = ownerDb.collection("appConfig").doc("updates");
  const updatesRefFriend = friendDb.collection("appConfig").doc("updates");
  await assertSucceeds(
    updatesRefOwner.set({
      githubRepoSlug: "rii/koraka",
      autoCheckUpdates: true,
      updatedByUid: OWNER_UID,
      updatedAt: pastTs(),
    })
  );
  await assertSucceeds(updatesRefFriend.get());
  await assertFails(
    updatesRefFriend.set({
      githubRepoSlug: "hacker/evil",
      autoCheckUpdates: true,
      updatedByUid: FRIEND_UID,
      updatedAt: pastTs(),
    })
  );
});

test("friends list and real-time chat with WhatsApp-style receipt ticks enforced", async () => {
  const ownerDb = testEnv
    .authenticatedContext(OWNER_UID, { email: OWNER_EMAIL })
    .firestore();
  const friendDb = testEnv
    .authenticatedContext(FRIEND_UID, { email: FRIEND_EMAIL })
    .firestore();
  const outsiderDb = testEnv.authenticatedContext(OUTSIDER_UID).firestore();
  const chatId = `${FRIEND_UID}__${OWNER_UID}`;
  const ts = pastTs();

  // Owner adds friend
  await assertSucceeds(
    ownerDb
      .collection("users")
      .doc(OWNER_UID)
      .collection("friends")
      .doc(FRIEND_UID)
      .set({
        userId: OWNER_UID,
        friendUid: FRIEND_UID,
        friendKorakaId: "KR-2",
        friendName: "Alya",
        chatId,
        createdAt: ts,
        updatedAt: ts,
      })
  );
  // Cross-user cannot delete owner's friend link
  await assertFails(
    friendDb
      .collection("users")
      .doc(OWNER_UID)
      .collection("friends")
      .doc(FRIEND_UID)
      .delete()
  );

  // Participant creates chat room
  await assertSucceeds(
    ownerDb.collection("chats").doc(chatId).set({
      participantUids: [FRIEND_UID, OWNER_UID],
      typingByUid: { [OWNER_UID]: false, [FRIEND_UID]: false },
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Filtered participant query succeeds, unfiltered fails
  await assertSucceeds(
    friendDb
      .collection("chats")
      .where("participantUids", "array-contains", FRIEND_UID)
      .get()
  );
  await assertFails(outsiderDb.collection("chats").get());

  // Owner sends message
  const msgRefOwner = ownerDb
    .collection("chats")
    .doc(chatId)
    .collection("messages")
    .doc("msg_1");
  await assertSucceeds(
    msgRefOwner.set({
      senderUid: OWNER_UID,
      recipientUid: FRIEND_UID,
      participantUids: [FRIEND_UID, OWNER_UID],
      text: "Halo Alya, cek lagu ini",
      createdAt: ts,
    })
  );

  // Reject future tampered timestamp
  await assertFails(
    ownerDb
      .collection("chats")
      .doc(chatId)
      .collection("messages")
      .doc("msg_future")
      .set({
        senderUid: OWNER_UID,
        recipientUid: FRIEND_UID,
        participantUids: [FRIEND_UID, OWNER_UID],
        text: "Back to the future",
        createdAt: futureTs(),
      })
  );

  // Sender CANNOT fake blue ticks (readAt)
  await assertFails(
    msgRefOwner.update({
      readAt: pastTs(),
    })
  );

  // Recipient CAN stamp deliveredAt (double grey tick) & readAt (double blue tick)
  const msgRefFriend = friendDb
    .collection("chats")
    .doc(chatId)
    .collection("messages")
    .doc("msg_1");
  await assertSucceeds(
    msgRefFriend.update({
      deliveredAt: pastTs(),
    })
  );
  await assertSucceeds(
    msgRefFriend.update({
      readAt: pastTs(),
    })
  );

  // Recipient CANNOT alter original message text while marking read
  await assertFails(
    msgRefFriend.update({
      text: "Edited text",
      readAt: pastTs(),
    })
  );

  // Outsider cannot read chat messages
  await assertFails(
    outsiderDb.collection("chats").doc(chatId).collection("messages").get()
  );
});
