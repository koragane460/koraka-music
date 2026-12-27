import { test, before, after, beforeEach } from "node:test";
import assert from "node:assert/strict";
import fs from "node:fs";
import {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails
} from "@firebase/rules-unit-testing";
import { doc, getDoc, setDoc, deleteDoc, serverTimestamp } from "firebase/firestore";

const PROJECT_ID = "koraka-rules-test";
let testEnv;

before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules: fs.readFileSync("firestore.rules", "utf8"),
      host: "127.0.0.1",
      port: 8080
    }
  });
});

beforeEach(async () => {
  await testEnv.clearFirestore();
});

after(async () => {
  await testEnv.cleanup();
});

test("owner can write and read likedTracks", async () => {
  const db = testEnv.authenticatedContext("user_a").firestore();
  const ref = doc(db, "users", "user_a", "likedTracks", "audius_123");
  await assertSucceeds(setDoc(ref, {
    userId: "user_a",
    trackId: "audius_123",
    title: "Midnight Run",
    artist: "SynthWave",
    sourceLabel: "Audius",
    isFullTrack: true,
    durationMs: 210000,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  }));
  await assertSucceeds(getDoc(ref));
});

test("unauthenticated or cross-user access is denied", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const other = testEnv.authenticatedContext("user_b").firestore();
  const refUnauth = doc(unauth, "users", "user_a", "likedTracks", "audius_123");
  const refOther = doc(other, "users", "user_a", "likedTracks", "audius_123");

  await assertFails(getDoc(refUnauth));
  await assertFails(getDoc(refOther));
  await assertFails(deleteDoc(refOther));
});

test("owner can save valid audio settings and reject invalid speed", async () => {
  const db = testEnv.authenticatedContext("user_a").firestore();
  const ref = doc(db, "users", "user_a", "settings", "audio");

  await assertSucceeds(setDoc(ref, {
    userId: "user_a",
    playbackSpeed: 1.25,
    autoPlayNext: true,
    bassBoostStrength: 400,
    equalizerPreset: "Bass",
    updatedAt: serverTimestamp()
  }));

  await assertFails(setDoc(ref, {
    userId: "user_a",
    playbackSpeed: 5.0,
    autoPlayNext: true,
    bassBoostStrength: 400,
    equalizerPreset: "Bass",
    updatedAt: serverTimestamp()
  }));
});
