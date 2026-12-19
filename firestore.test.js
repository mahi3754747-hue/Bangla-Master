const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_bm_123";
const BOB_UID = "bob_bm_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid) {
  const ts = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "SK Rafi",
    email: "rafi@example.com",
    photoUrl: "",
    ign: "SK_RAFI",
    ffUid: "1948273645",
    teamName: "Team Bangla",
    walletBalance: 100,
    depositBalance: 100,
    winningBalance: 0,
    totalMatches: 0,
    totalKills: 0,
    totalWins: 0,
    totalEarnings: 0,
    referralCode: "BMALIC12",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validRegistration(uid, tournamentId = "bm_br_mega_01") {
  const ts = new Date(Date.now() - 2000);
  return {
    userId: uid,
    tournamentId,
    tournamentTitle: "Bangla Master Grand Cup #48",
    gameMode: "BR Match",
    mapName: "Bermuda",
    matchType: "Squad",
    entryFee: 40,
    prizePool: 5000,
    perKill: 25,
    scheduleLabel: "Today • 09:00 PM",
    slotNumber: 12,
    ign: "SK_RAFI",
    ffUid: "1948273645",
    status: "REGISTERED",
    roomId: "84920173",
    roomPassword: "BM48",
    createdAt: ts,
    updatedAt: ts,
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write profiles or registrations", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));
  await assertFails(db.collection("users").doc(ALICE_UID).collection("registrations").get());
});

test("Owner can create and partially update profile while immutable fields are guarded", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(db.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));
  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).update({
      ign: "BM_RAFI_PRO",
      ffUid: "9988776655",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Reject changing referralCode or email
  await assertFails(
    db.collection("users").doc(ALICE_UID).update({
      email: "spoof@example.com",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Reject shadow ghost field
  await assertFails(
    db.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Reject future timestamp
  await assertFails(
    db.collection("users").doc(ALICE_UID).update({
      ign: "FUTURE",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user access to profile, registrations, and transactions is denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminDb = ctx.firestore();
    await adminDb.collection("users").doc(BOB_UID).set(validProfile(BOB_UID));
    await adminDb
      .collection("users")
      .doc(BOB_UID)
      .collection("registrations")
      .doc("bm_br_mega_01")
      .set(validRegistration(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("registrations").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("transactions").get()
  );
});

test("Owner can join tournament, list registrations, create wallet tx, and create top-up order", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 1000);

  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("registrations").doc("bm_br_mega_01").set(
      validRegistration(ALICE_UID, "bm_br_mega_01")
    )
  );
  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("registrations").get()
  );

  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").set({
      userId: ALICE_UID,
      type: "DEPOSIT",
      amount: 500,
      method: "bKash",
      accountNumber: "01712345678",
      trxId: "BK99AA12",
      status: "PENDING",
      note: "bKash deposit request",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  // Ledger entries are immutable
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").update({
      status: "COMPLETED",
    })
  );

  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("topupOrders").doc("ord_1").set({
      userId: ALICE_UID,
      packageName: "115 Diamonds",
      diamonds: 115,
      price: 85,
      playerUid: "1948273645",
      method: "Wallet",
      status: "PENDING",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("videoPromos").doc("vp_1").set({
      userId: ALICE_UID,
      videoUrl: "https://vt.tiktok.com/ZS123456/",
      platform: "TikTok",
      status: "PENDING",
      rewardAmount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("videoPromos").get()
  );
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("videoPromos").doc("vp_1").update({
      status: "APPROVED",
    })
  );
});

test("Profile supports mobileNumber and invoiceId on transactions while cross-user videoPromos are denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validProfile(ALICE_UID),
      mobileNumber: "01728354562",
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_inv").set({
      userId: ALICE_UID,
      type: "DEPOSIT",
      amount: 100,
      method: "Upay",
      accountNumber: "01811000000",
      trxId: "UP123456",
      invoiceId: "INV261219052057",
      status: "PENDING",
      note: "Upay deposit request",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("videoPromos").get()
  );
});

test("Verified admin can manage queues and appConfig while unverified or regular users are denied", async () => {
  const adminDb = testEnv
    .authenticatedContext("admin_uid_1", {
      email: "mahi3754747@gmail.com",
      email_verified: true,
    })
    .firestore();
  const spoofAdminDb = testEnv
    .authenticatedContext("spoof_uid_2", {
      email: "mahi3754747@gmail.com",
      email_verified: false,
    })
    .firestore();
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, {
      email: "alice@example.com",
      email_verified: true,
    })
    .firestore();
  const ts = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("dep_1").set({
      userId: ALICE_UID,
      type: "DEPOSIT",
      amount: 200,
      method: "bKash",
      accountNumber: "01711111111",
      trxId: "TRX999",
      status: "PENDING",
      note: "Deposit pending",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("topupOrders").doc("ord_a").set({
      userId: ALICE_UID,
      packageName: "50 Diamonds",
      diamonds: 50,
      price: 45,
      playerUid: "123456789",
      method: "Wallet",
      status: "PENDING",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("videoPromos").doc("vp_a").set({
      userId: ALICE_UID,
      videoUrl: "https://vt.tiktok.com/abc123/",
      platform: "TikTok",
      status: "PENDING",
      rewardAmount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Admin can list all users and collection groups
  await assertSucceeds(adminDb.collection("users").get());
  await assertSucceeds(adminDb.collectionGroup("transactions").get());
  await assertSucceeds(adminDb.collectionGroup("topupOrders").get());
  await assertSucceeds(adminDb.collectionGroup("videoPromos").get());

  // Admin can approve deposit, deliver top-up, approve video promo
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).collection("transactions").doc("dep_1").update({
      status: "COMPLETED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).collection("topupOrders").doc("ord_a").update({
      status: "DELIVERED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).collection("videoPromos").doc("vp_a").update({
      status: "APPROVED",
      rewardAmount: 90,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Admin can write /appConfig/settings, signed-in user can read, non-admin cannot write
  const settingsPayload = {
    sendMoneyNumber: "01812345678",
    marqueeText: "কম দামে ডায়মন্ড টপ আপ করুন!",
    popupTitle: "Bangla Master Notice",
    popupBody: "Deposit 299 Tk = 50 Tk Bonus",
    popupEnabled: true,
    minWithdraw: 100,
    updatedAt: ts,
  };
  await assertSucceeds(adminDb.collection("appConfig").doc("settings").set(settingsPayload));
  await assertSucceeds(aliceDb.collection("appConfig").doc("settings").get());
  await assertFails(aliceDb.collection("appConfig").doc("settings").set(settingsPayload));

  // Unverified email spoof & regular user cannot access admin queues
  await assertFails(spoofAdminDb.collection("users").get());
  await assertFails(spoofAdminDb.collectionGroup("transactions").get());
  await assertFails(aliceDb.collection("users").get());
  await assertFails(aliceDb.collectionGroup("topupOrders").get());
});

