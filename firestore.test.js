const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_esteban";
const ADMIN_EMAIL = "estebanpotosi2005@gmail.com";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

const pastDate = (ms = 5000) => new Date(Date.now() - ms);

function adminContext(verified = true) {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: verified,
  });
}

function userProfilePayload(uid, email, role = "user") {
  const now = pastDate(10000);
  return {
    userId: uid,
    displayName: "Usuario YSHDD",
    email,
    photoUrl: "",
    role,
    createdAt: now,
    updatedAt: now,
  };
}

function songPayload(published = true) {
  const now = pastDate(10000);
  return {
    title: "[DEMO] Pista Instrumental 01",
    artistId: "artist_yshdd",
    artistName: "YSHDD",
    albumId: "album_demo_01",
    albumTitle: "[DEMO] Espacio de Álbum 01",
    genreId: "genre_trap",
    genreName: "Trap",
    releaseDate: "DEMO",
    description: "Pista de demostración sin lanzamiento real.",
    coverUrl: "",
    audioUrl: "",
    externalUrl: "",
    durationSeconds: 95,
    demo: true,
    featured: true,
    published,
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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("songs").where("published", "==", true).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("songs").doc("song_1").set(songPayload(true)));
});

test("Users can manage their own profile but cannot escalate role or read other users PII", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();

  // Self-assigned admin blocked
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set(userProfilePayload(ALICE_UID, "alice@example.com", "admin"))
  );

  // Regular user creation succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(userProfilePayload(ALICE_UID, "alice@example.com", "user"))
  );

  // Cross-user PII read blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());

  // Role escalation on update blocked
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: pastDate(1000),
    })
  );

  // Allowed profile update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Updated",
      updatedAt: pastDate(1000),
    })
  );
});

test("Email spoofing with unverified email does NOT grant admin privileges", async () => {
  const spoofedDb = adminContext(false).firestore();
  await assertFails(spoofedDb.collection("songs").doc("song_spoof").set(songPayload(true)));
  await assertFails(spoofedDb.collection("users").get());
});

test("Verified bootstrap admin can create, update, and list catalog items", async () => {
  const admDb = adminContext(true).firestore();
  await assertSucceeds(
    admDb.collection("users").doc(ADMIN_UID).set(userProfilePayload(ADMIN_UID, ADMIN_EMAIL, "admin"))
  );
  await assertSucceeds(admDb.collection("songs").doc("song_demo_1").set(songPayload(true)));
  await assertSucceeds(
    admDb.collection("songs").doc("song_demo_1").update({
      title: "[DEMO] Pista Editada",
      featured: false,
      updatedAt: pastDate(1000),
    })
  );
  // Shadow field injection rejected
  await assertFails(
    admDb.collection("songs").doc("song_bad").set({
      ...songPayload(true),
      id: "song_bad",
    })
  );
  // Future timestamp rejected
  await assertFails(
    admDb.collection("songs").doc("song_future").set({
      ...songPayload(true),
      createdAt: new Date(Date.now() + 120000),
    })
  );
  // Admin list users succeeds
  await assertSucceeds(admDb.collection("users").get());
});

test("Regular user can query published songs only and cannot write catalog", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("songs").doc("song_pub").set(songPayload(true));
    await db.collection("songs").doc("song_draft").set(songPayload(false));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.collection("songs").where("published", "==", true).get());
  await assertFails(aliceDb.collection("songs").get());
  await assertFails(aliceDb.collection("songs").doc("song_draft").get());
  await assertFails(aliceDb.collection("songs").doc("song_new").set(songPayload(true)));
});

test("User favorites subcollection is strictly isolated per user", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  const favPayload = {
    targetId: "song_demo_1",
    targetType: "song",
    title: "[DEMO] Pista 01",
    subtitle: "YSHDD",
    coverUrl: "",
    createdAt: pastDate(1000),
  };

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").doc("song_song_demo_1").set(favPayload)
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("favorites").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("favorites").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("favorites").doc("song_song_demo_1").delete()
  );
});

test("Playlists respect owner and public visibility queries", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate(5000);

  await assertSucceeds(
    aliceDb.collection("playlists").doc("pl_pub").set({
      ownerId: ALICE_UID,
      title: "Mi selección urbana",
      description: "Playlist de prueba",
      coverUrl: "",
      visibility: "public",
      songIds: ["song_demo_1"],
      demo: false,
      featured: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Non-admin cannot mark playlist featured
  await assertFails(
    aliceDb.collection("playlists").doc("pl_feat").set({
      ownerId: ALICE_UID,
      title: "Intento destacado",
      description: "",
      coverUrl: "",
      visibility: "public",
      songIds: [],
      demo: false,
      featured: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(bobDb.collection("playlists").where("visibility", "==", "public").get());
  await assertSucceeds(aliceDb.collection("playlists").where("ownerId", "==", ALICE_UID).get());
  await assertFails(bobDb.collection("playlists").get());
  await assertFails(bobDb.collection("playlists").doc("pl_pub").update({ title: "Hijacked", updatedAt: pastDate(1000) }));
});
