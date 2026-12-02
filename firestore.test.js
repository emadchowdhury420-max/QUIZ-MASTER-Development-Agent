const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_user_01";
const BOB_UID = "bob_user_02";
const ADMIN_UID = "admin_super_01";
const ADMIN_EMAIL = "emadchowdhury420@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msOffset = 5000) {
  return new Date(Date.now() - msOffset);
}

function futureDate(msOffset = 60000) {
  return new Date(Date.now() + msOffset);
}

function validUserPayload(uid, email = "alice@example.com", overrides = {}) {
  const ts = pastDate();
  return {
    userId: uid,
    fullName: "Alice Scholar",
    email,
    mobileNumber: "+8801711111111",
    mobileVerified: false,
    accountVerificationStatus: "unverified",
    role: "user",
    status: "active",
    age18PlusConfirmed: true,
    termsAccepted: true,
    termsVersion: "v1.0",
    referralCode: "ALICE123",
    lastLoginAt: ts,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function validProfilePayload(uid, overrides = {}) {
  const ts = pastDate();
  return {
    userId: uid,
    displayName: "Alice Scholar",
    mobileNumberMasked: "+88017••••1111",
    preferredLanguage: "bn",
    dailyXp: 0,
    weeklyXp: 0,
    referralXp: 0,
    totalXp: 0,
    currentLevel: 1,
    quizzesCompleted: 0,
    winStreak: 0,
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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("user_profiles").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("quiz_modes").where("active", "==", true).get());
  await assertFails(unauthDb.collection("quiz_categories").where("active", "==", true).get());
  await assertFails(unauthDb.collection("questions").where("status", "==", "published").where("active", "==", true).get());
  await assertFails(unauthDb.collection("wallets").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("app_settings").doc("global").get());
});

test("Server-only auth security collections deny all client reads and writes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const superAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  await assertFails(aliceDb.collection("auth_credentials").doc(ALICE_UID).get());
  await assertFails(superAdminDb.collection("auth_credentials").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("mobile_directory").doc("+8801711111111").get());
  await assertFails(aliceDb.collection("otp_challenges").doc("chal_1").get());
});

test("Phase 2 registration, 18+ gate, profile XP lock, and suspension enforcement", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set(
      validUserPayload(ALICE_UID, "alice@example.com", { age18PlusConfirmed: false })
    )
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set(
      validUserPayload(ALICE_UID, "alice@example.com", { mobileVerified: true })
    )
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID))
  );
  await assertSucceeds(
    aliceDb.collection("user_profiles").doc(ALICE_UID).set(validProfilePayload(ALICE_UID))
  );
  await assertFails(
    aliceDb.collection("user_profiles").doc(ALICE_UID).update({
      weeklyXp: 999,
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
});

test("Phase 3 quiz engine, published questions, isolated answer keys, and terminal attempt lock", async () => {
  const superAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertSucceeds(
    superAdminDb.collection("quiz_categories").doc("cat_bd_history").set({
      slug: "bangladesh-history",
      title: "History of Bangladesh",
      titleBn: "বাংলাদেশের ইতিহাস",
      description: "বাংলাদেশের ইতিহাস ও ঐতিহ্য",
      iconKey: "history",
      accentHex: "#F5B82E",
      sortOrder: 1,
      active: true,
      questionCount: 1,
      createdAt: pastDate(10000),
      updatedAt: pastDate(10000),
    })
  );

  await assertSucceeds(
    superAdminDb.collection("questions").doc("q_pub").set({
      categoryId: "cat_bd_history",
      promptBn: "১৯৫২ সালের ভাষা আন্দোলন কোন মাসে সংঘটিত হয়?",
      optionsBn: ["জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "ডিসেম্বর"],
      difficulty: "easy",
      historicalPeriod: "১৯৫২",
      sourceReference: "বাংলাপিডিয়া",
      status: "published",
      xpReward: 10,
      timeLimitSeconds: 20,
      active: true,
      createdByAdminId: ADMIN_UID,
      approvedByAdminId: ADMIN_UID,
      createdAt: pastDate(8000),
      updatedAt: pastDate(8000),
    })
  );

  await assertSucceeds(
    superAdminDb.collection("question_answer_keys").doc("q_pub").set({
      questionId: "q_pub",
      correctOptionIndex: 1,
      explanationBn: "১৯৫২ সালের ২১ ফেব্রুয়ারি রাষ্ট্রভাষা বাংলা দাবিতে ভাষা আন্দোলন চূড়ান্ত রূপ নেয়।",
      sourceReference: "বাংলাপিডিয়া",
      updatedAt: pastDate(7000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("questions").where("status", "==", "published").where("active", "==", true).get()
  );
  await assertFails(aliceDb.collection("question_answer_keys").doc("q_pub").get());

  const started = pastDate(4000);
  await assertSucceeds(
    aliceDb.collection("quiz_attempts").doc("att_1").set({
      userId: ALICE_UID,
      categoryId: "cat_bd_history",
      mode: "quick",
      status: "in_progress",
      questionIds: ["q_pub"],
      selectedOptions: [-1],
      answersCount: 0,
      timedOut: false,
      durationSeconds: 0,
      expiresAt: futureDate(60000),
      startedAt: started,
      updatedAt: started,
    })
  );

  await assertSucceeds(
    aliceDb.collection("quiz_attempts").doc("att_1").update({
      selectedOptions: [1],
      answersCount: 1,
      timedOut: false,
      durationSeconds: 7,
      status: "submitted",
      submittedAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );

  await assertFails(
    aliceDb.collection("quiz_attempts").doc("att_1").update({
      selectedOptions: [0],
      status: "submitted",
      updatedAt: pastDate(500),
    })
  );
});

test("Phase 4 XP separation, BDT budget cap on rewards, and referral qualification", async () => {
  const superAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID));
  });

  // Referral XP must NEVER have countsTowardWeekly=true
  await assertFails(
    superAdminDb.collection("xp_transactions").doc("tx_bad_ref").set({
      userId: ALICE_UID,
      amount: 20,
      bucket: "referral_xp",
      sourceType: "referral_bonus",
      referenceId: "ref_1",
      countsTowardWeekly: true,
      balanceAfter: 20,
      createdAt: pastDate(),
    })
  );

  await assertSucceeds(
    superAdminDb.collection("xp_transactions").doc("tx_good_ref").set({
      userId: ALICE_UID,
      amount: 20,
      bucket: "referral_xp",
      sourceType: "referral_bonus",
      referenceId: "ref_1",
      countsTowardWeekly: false,
      balanceAfter: 20,
      createdAt: pastDate(),
    })
  );

  // Reward pool cannot exceed available budget
  await assertFails(
    superAdminDb.collection("weekly_rewards").doc("week_over").set({
      weekKey: "2026-W49",
      title: "Overbudget Weekly",
      prizePoolPaisa: 180000,
      availableBudgetPaisa: 100000,
      prizeTiersPaisa: [100000, 50000, 30000],
      topWinnersCount: 3,
      minQuizzesRequired: 5,
      announcementDay: "Friday",
      status: "active",
      startsAt: pastDate(10000),
      endsAt: futureDate(600000),
      createdAt: pastDate(10000),
      updatedAt: pastDate(10000),
    })
  );

  await assertSucceeds(
    superAdminDb.collection("weekly_rewards").doc("week_ok").set({
      weekKey: "2026-W49",
      title: "Weekly Championship",
      prizePoolPaisa: 180000,
      availableBudgetPaisa: 250000,
      prizeTiersPaisa: [100000, 50000, 30000],
      topWinnersCount: 3,
      minQuizzesRequired: 5,
      announcementDay: "Friday",
      status: "active",
      startsAt: pastDate(10000),
      endsAt: futureDate(600000),
      createdAt: pastDate(10000),
      updatedAt: pastDate(10000),
    })
  );

  await assertSucceeds(aliceDb.collection("weekly_rewards").where("status", "==", "active").get());
});

test("Phase 5 BDT wallet, ৳100 minimum bKash/Nagad withdrawal, admin approval, and audit logs", async () => {
  const superAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID));
  });

  await assertSucceeds(
    superAdminDb.collection("app_settings").doc("global").set({
      minAgeYears: 18,
      maintenanceMode: false,
      minWithdrawalPaisa: 10000,
      maxDailyWithdrawalPaisa: 500000,
      referralCommissionPaisa: 500,
      xpPerCorrectAnswer: 10,
      termsVersion: "v1.0",
      updatedByAdminId: ADMIN_UID,
      updatedAt: pastDate(10000),
    })
  );

  await assertSucceeds(
    superAdminDb.collection("wallets").doc(ALICE_UID).set({
      userId: ALICE_UID,
      cashRewardsPaisa: 15000,
      referralCommissionPaisa: 500,
      pendingBalancePaisa: 0,
      availableBalancePaisa: 15500,
      totalWithdrawnPaisa: 0,
      currency: "BDT",
      frozen: false,
      createdAt: pastDate(10000),
      updatedAt: pastDate(10000),
    })
  );

  // Below ৳100 (10000 paisa) rejected
  await assertFails(
    aliceDb.collection("withdrawals").doc("wd_small").set({
      userId: ALICE_UID,
      amountPaisa: 5000,
      method: "bkash",
      paymentNumber: "01711111111",
      status: "pending",
      createdAt: pastDate(2000),
      updatedAt: pastDate(2000),
    })
  );

  // Unsupported method rejected
  await assertFails(
    aliceDb.collection("withdrawals").doc("wd_bad_method").set({
      userId: ALICE_UID,
      amountPaisa: 10000,
      method: "paypal",
      paymentNumber: "01711111111",
      status: "pending",
      createdAt: pastDate(2000),
      updatedAt: pastDate(2000),
    })
  );

  // Valid bKash withdrawal >= ৳100 within balance succeeds
  await assertSucceeds(
    aliceDb.collection("withdrawals").doc("wd_bkash_1").set({
      userId: ALICE_UID,
      amountPaisa: 12000,
      method: "bkash",
      paymentNumber: "01711111111",
      status: "pending",
      createdAt: pastDate(2000),
      updatedAt: pastDate(2000),
    })
  );

  // Admin marks paid with transactionId; regular user cannot self-pay
  await assertFails(
    aliceDb.collection("withdrawals").doc("wd_bkash_1").update({
      status: "paid",
      transactionId: "FAKE_TX",
      updatedAt: pastDate(500),
    })
  );

  await assertSucceeds(
    superAdminDb.collection("withdrawals").doc("wd_bkash_1").update({
      status: "paid",
      transactionId: "BKASH_TXN_998877",
      reviewedByAdminId: ADMIN_UID,
      reviewNote: "Verified and settled",
      paidAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  await assertSucceeds(
    superAdminDb.collection("audit_logs").doc("log_wd_1").set({
      actorId: ADMIN_UID,
      actorRole: "super_admin",
      action: "SETTLE_WITHDRAWAL",
      targetCollection: "withdrawals",
      targetDocumentId: "wd_bkash_1",
      summary: "Paid ৳120 via bKash",
      createdAt: pastDate(400),
    })
  );
  await assertFails(aliceDb.collection("audit_logs").get());
  await assertFails(superAdminDb.collection("audit_logs").doc("log_wd_1").delete());
});
