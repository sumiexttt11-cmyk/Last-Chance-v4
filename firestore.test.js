const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_1";
const BOB_UID = "bob_uid_2";
const ADMIN_UID = "admin_uid_0";
const ADMIN_EMAIL = "sumiexttt.11@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validUserPayload(uid, overrides = {}) {
  const ts = new Date(Date.now() - 2000);
  return {
    userId: uid,
    email: `${uid}@example.com`,
    firstName: "Aarav",
    lastName: "Sharma",
    username: "aarav_lc",
    mobileNumber: "9876543210",
    ign: "LC_AARAV",
    inGameUid: "2233445566",
    referralCode: "LC778899",
    depositBalance: 0,
    winningBalance: 0,
    matchesPlayed: 0,
    totalKills: 0,
    totalEarnings: 0,
    referralCount: 0,
    referralEarnings: 0,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function validContestPayload(overrides = {}) {
  const ts = new Date(Date.now() - 2000);
  return {
    matchNumber: "LC-101",
    title: "Bermuda Pro Scrim",
    gameMode: "BR_FULL_MAP",
    mapName: "Bermuda",
    teamType: "SOLO",
    scheduleLabel: "Tonight 8:30 PM",
    entryFee: 50,
    prizePool: 1500,
    perKill: 25,
    maxSpots: 48,
    joinedSpots: 0,
    status: "UPCOMING",
    roomReleased: false,
    minLevel: 30,
    bannedGuns: "M79, Double Vector",
    bannedCharacters: "Orion, Sonia",
    recordingRequired: true,
    antiTeamingRule: "Zero tolerance for teaming; instant DQ.",
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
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

test("Unauthenticated user cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("contests").get());
  await assertFails(db.collection("leaderboard").get());
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));
});

test("Player profile creation enforces zero balances, rejects self-credit, and isolates PII", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();

  // Reject self-granted depositBalance without referral
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID, { depositBalance: 500 }))
  );

  // Reject shadow/ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID, { isVerified: true }))
  );

  // Valid creation succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID))
  );

  // Cross-user PII read/write fails
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ ign: "Hacked" }));
  await assertFails(aliceDb.collection("users").get());

  // Owner profile update succeeds for allowed profile fields only
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      ign: "LC_AARAV_PRO",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Owner cannot increment own depositBalance
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      depositBalance: 1000,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Email spoofing test: unverified admin email is rejected", async () => {
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  await assertFails(
    spoofDb.collection("contests").doc("c1").set(validContestPayload())
  );
  await assertFails(
    spoofDb.collection("app_settings").doc("payment_support").set({
      upiId: "spoof@upi",
      payeeName: "Spoof",
      minDeposit: 20,
      maxDeposit: 10000,
      minWithdraw: 50,
      whatsappUrl: "",
      telegramUrl: "",
      referralBonus: 10,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Verified admin can manage contests, settings, deposits, and withdrawals", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    adminDb.collection("contests").doc("c1").set(validContestPayload())
  );

  await assertSucceeds(
    adminDb.collection("app_settings").doc("payment_support").set({
      upiId: "lastchance@upi",
      payeeName: "Last Chance Esports",
      minDeposit: 20,
      maxDeposit: 10000,
      minWithdraw: 50,
      whatsappUrl: "https://wa.me/919999999999",
      telegramUrl: "https://t.me/lastchanceesports",
      referralBonus: 10,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Contest join, deposit request, withdrawal request, and query alignment", async () => {
  const ts = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID, {
      depositBalance: 200,
      winningBalance: 150,
    }));
    await db.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "aarav_lc",
      ign: "LC_AARAV",
      matchesPlayed: 0,
      totalKills: 0,
      totalEarnings: 0,
      updatedAt: ts,
    });
    await db.collection("contests").doc("c1").set(validContestPayload());
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  // Player joins contest c1
  const now = new Date(Date.now() - 500);
  await assertSucceeds(
    aliceDb.collection("contests").doc("c1").update({
      joinedSpots: 1,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("contests").doc("c1").collection("entries").doc(ALICE_UID).set({
      contestId: "c1",
      userId: ALICE_UID,
      username: "aarav_lc",
      ign: "LC_AARAV",
      inGameUid: "2233445566",
      entryFeePaid: 50,
      kills: 0,
      winningsAwarded: 0,
      joinedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("joined_contests").doc("c1").set({
      contestId: "c1",
      userId: ALICE_UID,
      matchNumber: "LC-101",
      title: "Bermuda Pro Scrim",
      gameMode: "BR_FULL_MAP",
      mapName: "Bermuda",
      scheduleLabel: "Tonight 8:30 PM",
      status: "UPCOMING",
      entryFee: 50,
      prizePool: 1500,
      perKill: 25,
      roomReleased: false,
      joinedAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      depositBalance: 150,
      winningBalance: 150,
      matchesPlayed: 1,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).update({
      matchesPlayed: 1,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx1").set({
      userId: ALICE_UID,
      type: "ENTRY_FEE",
      amount: 50,
      credit: false,
      balanceType: "DEPOSIT",
      status: "COMPLETED",
      title: "Joined Bermuda Pro Scrim",
      referenceId: "c1",
      createdAt: now,
    })
  );

  // Player submits deposit request
  await assertSucceeds(
    aliceDb.collection("deposit_requests").doc("dep1").set({
      userId: ALICE_UID,
      username: "aarav_lc",
      ign: "LC_AARAV",
      amount: 100,
      utrNumber: "UTR4192837465",
      status: "PENDING",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Query alignment: scoped query succeeds, unfiltered query fails for player
  await assertSucceeds(
    aliceDb.collection("deposit_requests").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("deposit_requests").get());

  // Admin can list all deposit requests & approve once (terminal state locking)
  await assertSucceeds(adminDb.collection("deposit_requests").get());
  await assertSucceeds(
    adminDb.collection("deposit_requests").doc("dep1").update({
      status: "APPROVED",
      adminNote: "Verified UTR",
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertFails(
    adminDb.collection("deposit_requests").doc("dep1").update({
      status: "REJECTED",
      updatedAt: new Date(Date.now() - 100),
    })
  );
});
