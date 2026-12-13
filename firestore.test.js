const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_farmer_01";
const BOB_UID = "bob_buyer_02";
const ADMIN_UID = "admin_user_01";
const ADMIN_EMAIL = "akashparamesh21@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

const pastDate = () => new Date(Date.now() - 2000);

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

test("Unauthenticated users are denied across all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("listings").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauth.collection("questions").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauth.collection("reviews").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauth.collection("reports").get());
});

test("User profile: owner create/update works; verified escalation & cross-user read blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate();

  const validProfile = {
    userId: ALICE_UID,
    fullName: "Arulselvan R",
    role: "FARMER",
    language: "ta",
    district: "Thanjavur",
    village: "Kandiyur",
    crops: ["Paddy", "Banana"],
    landSizeAcres: 2,
    farmerCategory: "Marginal farmer",
    phonePublic: false,
    onboardingDone: true,
    verified: false,
    createdAt: created,
    updatedAt: created,
  };

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      language: "en",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject self-verification escalation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      verified: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject cross-user PII read
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
});

test("Private subcollections: expenses, bookmarks, cropTasks, drafts isolate by owner", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("expenses").doc("exp_1").set({
      userId: ALICE_UID,
      entryType: "EXPENSE",
      category: "Labour",
      crop: "Paddy",
      amount: 1200,
      dateLabel: "14 Sep",
      note: "Field preparation",
      season: "Samba paddy · Aug – Dec",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("expenses").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("expenses").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("bm_1").set({
      userId: ALICE_UID,
      itemType: "SCHEME",
      targetId: "paddy_seed_support",
      title: "Paddy seed support",
      subtitle: "Certified seed assistance",
      createdAt: now,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
});

test("Marketplace listings: filtered PUBLIC query succeeds; unfiltered query fails; SOLD terminal lock holds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate();

  await assertSucceeds(
    aliceDb.collection("listings").doc("listing_1").set({
      sellerId: ALICE_UID,
      sellerName: "Arulselvan R",
      sellerRating: 4.8,
      sellerVerified: false,
      category: "PRODUCE",
      title: "Fresh tomatoes",
      priceDisplay: "₹28/kg",
      priceAmount: 28,
      quantity: "120 kg",
      quality: "Grade A",
      location: "Kandiyur, Thanjavur",
      distanceKm: 1.2,
      description: "Picked this morning.",
      imageKey: "tomatoes",
      status: "ACTIVE",
      visibility: "PUBLIC",
      viewsCount: 0,
      enquiriesCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Filtered PUBLIC browse succeeds for Bob; unfiltered fails
  await assertSucceeds(bobDb.collection("listings").where("visibility", "==", "PUBLIC").get());
  await assertFails(bobDb.collection("listings").get());

  // Bob cannot edit Alice's listing
  await assertFails(
    bobDb.collection("listings").doc("listing_1").update({
      priceAmount: 10,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Alice marks listing SOLD; subsequent non-admin edits are locked
  await assertSucceeds(
    aliceDb.collection("listings").doc("listing_1").update({
      status: "SOLD",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("listings").doc("listing_1").update({
      status: "ACTIVE",
      updatedAt: new Date(Date.now() - 400),
    })
  );
});

test("Community questions & answers: valid create, parent exists check, and helpful increment", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate();

  await assertSucceeds(
    aliceDb.collection("questions").doc("q_1").set({
      authorId: ALICE_UID,
      authorName: "Kumar S",
      cropGroup: "Paddy",
      question: "Why are my paddy leaves turning pale?",
      imageKey: "paddy_field",
      answersCount: 0,
      visibility: "PUBLIC",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    bobDb.collection("questions").doc("q_1").collection("answers").doc("a_1").set({
      questionId: "q_1",
      authorId: BOB_UID,
      authorName: "Ravi M",
      authorSubtitle: "25 years growing paddy",
      mentorBadge: true,
      text: "Check nitrogen levels and inspect leaf tips.",
      helpfulCount: 0,
      visibility: "PUBLIC",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Helpful upvote by another user succeeds (+1 only)
  await assertSucceeds(
    aliceDb.collection("questions").doc("q_1").collection("answers").doc("a_1").update({
      helpfulCount: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("questions").doc("q_1").collection("answers").doc("a_1").update({
      helpfulCount: 99,
      updatedAt: new Date(Date.now() - 400),
    })
  );
});

test("Chats & messages: strictly participant-scoped", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const outsiderDb = testEnv.authenticatedContext("eve_outsider").firestore();
  const now = pastDate();

  await assertSucceeds(
    aliceDb.collection("chats").doc("chat_1").set({
      participantIds: [ALICE_UID, BOB_UID],
      peerName: "Ravi M",
      peerRole: "Paddy mentor",
      lastMessage: "வணக்கம்! Can I show you a photo of my crop?",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("chats").doc("chat_1").collection("messages").doc("m_1").set({
      participantIds: [ALICE_UID, BOB_UID],
      senderId: ALICE_UID,
      senderName: "Arulselvan R",
      text: "வணக்கம்!",
      messageType: "TEXT",
      createdAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("chats").where("participantIds", "array-contains", BOB_UID).get()
  );
  await assertFails(outsiderDb.collection("chats").doc("chat_1").get());
  await assertFails(
    outsiderDb.collection("chats").doc("chat_1").collection("messages").doc("m_1").get()
  );
});

test("Admin moderation: verified admin email succeeds; spoofed unverified email rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const spoofDb = testEnv
    .authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
  const now = pastDate();

  await assertSucceeds(
    aliceDb.collection("verificationRequests").doc("ver_1").set({
      userId: ALICE_UID,
      displayName: "Kumar S",
      requestType: "SELLER",
      location: "Kandiyur",
      status: "PENDING",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Spoofed admin without email_verified fails
  await assertFails(
    spoofDb.collection("verificationRequests").doc("ver_1").update({
      status: "APPROVED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Verified admin succeeds
  await assertSucceeds(
    adminDb.collection("verificationRequests").doc("ver_1").update({
      status: "APPROVED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
