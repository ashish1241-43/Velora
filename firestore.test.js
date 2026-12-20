const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_velora_1";
const BOB_UID = "bob_velora_2";
const ADMIN_UID = "admin_velora_0";
const ADMIN_EMAIL = "pavanraj60273@gmail.com";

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

function validUserPayload(uid, extra = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    username: "NeonPlayer",
    avatarId: "crown",
    email: "player@example.com",
    role: "USER",
    suspended: false,
    soundEnabled: true,
    animationsEnabled: true,
    notificationsEnabled: true,
    privacyPublicProfile: true,
    vipLevel: "BRONZE",
    xp: 0,
    createdAt: now,
    updatedAt: now,
    ...extra,
  };
}

function validWalletPayload(uid, extra = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    balance: 10000,
    totalEarned: 10000,
    totalBonusClaimed: 10000,
    totalSpentInGames: 0,
    lastDailyClaimDay: "",
    dailyStreak: 0,
    createdAt: now,
    updatedAt: now,
    ...extra,
  };
}

test("Unauthenticated users cannot read or write VELORA collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("virtualWallets").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("games").where("enabled", "==", true).get());
  await assertFails(unauthDb.collection("leaderboards").where("publicVisible", "==", true).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));
});

test("User bootstrap, starting 10k wallet, and anti-escalation bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("virtualWallets").doc(ALICE_UID).set(validWalletPayload(ALICE_UID)));

  // Reject self-assigned ADMIN role on create or update
  await assertFails(aliceDb.collection("users").doc(BOB_UID).set(validUserPayload(BOB_UID, { role: "ADMIN" })));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({
    role: "ADMIN",
    updatedAt: new Date(Date.now() - 1000),
  }));

  // Reject starting wallet with rigged balance
  await assertFails(
    testEnv.authenticatedContext(BOB_UID).firestore()
      .collection("virtualWallets").doc(BOB_UID)
      .set(validWalletPayload(BOB_UID, { balance: 999999 }))
  );

  // Valid partial profile update succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).update({
    username: "VeloraAce",
    avatarId: "emerald",
    updatedAt: new Date(Date.now() - 1000),
  }));
});

test("Cross-user isolation protects PII, wallets, and filtered queries", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).set(validUserPayload(BOB_UID, { email: "bob@secret.com" }));
    await db.collection("virtualWallets").doc(BOB_UID).set(validWalletPayload(BOB_UID));
    await db.collection("virtualTransactions").doc("tx_bob_1").set({
      userId: BOB_UID,
      type: "WELCOME_BONUS",
      amount: 10000,
      balanceAfter: 10000,
      description: "Welcome",
      gameId: "",
      createdAt: new Date(Date.now() - 2000),
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").get());
  await assertFails(aliceDb.collection("virtualWallets").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("virtualTransactions").get()); // unfiltered list fails
  await assertSucceeds(aliceDb.collection("virtualTransactions").where("userId", "==", ALICE_UID).get());
});

test("Daily reward claim prevents duplicate same-day claims and normal users cannot forge ADMIN_GRANT", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const claimId = `${ALICE_UID}_2026-12-19`;
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(aliceDb.collection("dailyRewards").doc(claimId).set({
    userId: ALICE_UID,
    dayKey: "2026-12-19",
    streakDay: 1,
    coinsAwarded: 500,
    xpAwarded: 85,
    createdAt: now,
  }));

  // Update/overwrite blocked
  await assertFails(aliceDb.collection("dailyRewards").doc(claimId).update({ coinsAwarded: 5000 }));

  // Normal user cannot write ADMIN_GRANT transaction
  await assertFails(aliceDb.collection("virtualTransactions").doc("tx_fake_grant").set({
    userId: ALICE_UID,
    type: "ADMIN_GRANT",
    amount: 5000,
    balanceAfter: 15000,
    description: "Fake admin grant",
    gameId: "",
    createdAt: now,
  }));
});

test("Admin authorization works with verified email and blocks spoofed unverified email", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID));
  });

  // Unverified spoofed email must fail
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  await assertFails(spoofAdminDb.collection("users").get());

  // Verified admin succeeds
  const realAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  await assertSucceeds(realAdminDb.collection("users").get());
  await assertSucceeds(realAdminDb.collection("games").doc("slots").set({
    slug: "slots",
    title: "Neon Crown Slots",
    category: "SLOTS",
    description: "3-reel and 5-reel slots",
    badge: "HOT",
    enabled: true,
    minStake: 25,
    maxStake: 5000,
    sortOrder: 1,
    updatedAt: new Date(Date.now() - 1000),
  }));
});

test("Support ticket & filtered catalog queries match Kotlin repository queries", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("games").doc("slots").set({
      slug: "slots",
      title: "Neon Crown Slots",
      category: "SLOTS",
      description: "Slots",
      badge: "HOT",
      enabled: true,
      minStake: 25,
      maxStake: 5000,
      sortOrder: 1,
      updatedAt: new Date(Date.now() - 2000),
    });
    await db.collection("leaderboards").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "Alice",
      avatarId: "crown",
      vipLevel: "BRONZE",
      xp: 0,
      virtualPoints: 10000,
      dailyPoints: 0,
      weeklyPoints: 0,
      monthlyPoints: 0,
      gamesPlayed: 0,
      publicVisible: true,
      updatedAt: new Date(Date.now() - 2000),
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.collection("games").where("enabled", "==", true).get());
  await assertSucceeds(aliceDb.collection("leaderboards").where("publicVisible", "==", true).get());

  const now = new Date(Date.now() - 1000);
  await assertSucceeds(aliceDb.collection("supportTickets").doc("tkt_1").set({
    userId: ALICE_UID,
    username: "Alice",
    category: "Account",
    subject: "Daily bonus question",
    status: "OPEN",
    lastMessage: "How do streaks work?",
    createdAt: now,
    updatedAt: now,
  }));
  await assertSucceeds(aliceDb.collection("supportTickets").doc("tkt_1").collection("messages").doc("msg_1").set({
    ticketOwnerId: ALICE_UID,
    senderId: ALICE_UID,
    senderName: "Alice",
    senderRole: "USER",
    body: "How do streaks work?",
    createdAt: now,
  }));
  await assertSucceeds(
    aliceDb.collection("supportTickets").doc("tkt_1").collection("messages")
      .where("ticketOwnerId", "==", ALICE_UID).get()
  );
});
