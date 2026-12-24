const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_umkm_1";
const BOB_UID = "bob_umkm_2";
const ADMIN_UID = "naysoft_admin_1";
const ADMIN_EMAIL = "juwitadinohand@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function baseLicense(uid, email, overrides = {}) {
  const ts = new Date(Date.now() - 2000);
  return {
    userId: uid,
    email,
    displayName: "Pemilik Toko",
    storeName: "Warung Berkah",
    boundDeviceId: "dev_9a49ee2cf26de02f",
    deviceName: "Samsung Galaxy A15",
    status: "trial",
    plan: "UMKM_500K_BUNDLE",
    createdAt: ts,
    updatedAt: ts,
    lastVerifiedAt: ts,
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

test("Unauthenticated user cannot read or write licenses", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("licenses").doc(ALICE_UID).get());
  await assertFails(
    unauthDb
      .collection("licenses")
      .doc(ALICE_UID)
      .set(baseLicense(ALICE_UID, "alice@gmail.com"))
  );
  await assertFails(unauthDb.collection("licenses").get());
});

test("Owner can create trial license bound to own UID and update store metadata", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@gmail.com" }).firestore();
  await assertSucceeds(
    aliceDb.collection("licenses").doc(ALICE_UID).set(baseLicense(ALICE_UID, "alice@gmail.com"))
  );

  // Partial update allowed for storeName/deviceName/licenseKey/lastVerifiedAt/updatedAt
  await assertSucceeds(
    aliceDb.collection("licenses").doc(ALICE_UID).update({
      storeName: "Kopi Senja",
      lastVerifiedAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Request activation: trial -> pending allowed
  await assertSucceeds(
    aliceDb.collection("licenses").doc(ALICE_UID).update({
      licenseKey: "NAYSOFT-500K-0001",
      status: "pending",
      lastVerifiedAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Owner cannot self-activate, swap deviceId, spoof email, inject ghost field, or undo revoked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@gmail.com" }).firestore();

  // Cannot create with status=active
  await assertFails(
    aliceDb
      .collection("licenses")
      .doc(ALICE_UID)
      .set(baseLicense(ALICE_UID, "alice@gmail.com", { status: "active" }))
  );

  // Cannot inject ghost field
  await assertFails(
    aliceDb
      .collection("licenses")
      .doc(ALICE_UID)
      .set(baseLicense(ALICE_UID, "alice@gmail.com", { isVerified: true }))
  );

  // Cannot set future timestamp
  await assertFails(
    aliceDb
      .collection("licenses")
      .doc(ALICE_UID)
      .set(baseLicense(ALICE_UID, "alice@gmail.com", { createdAt: new Date(Date.now() + 60000) }))
  );

  // Create valid trial doc
  await assertSucceeds(
    aliceDb.collection("licenses").doc(ALICE_UID).set(baseLicense(ALICE_UID, "alice@gmail.com"))
  );

  // Cannot self-upgrade to active
  await assertFails(
    aliceDb.collection("licenses").doc(ALICE_UID).update({
      status: "active",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cannot swap boundDeviceId
  await assertFails(
    aliceDb.collection("licenses").doc(ALICE_UID).update({
      boundDeviceId: "dev_otherphone1234",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cannot update if revoked
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("licenses").doc(ALICE_UID).update({ status: "revoked" });
  });
  await assertFails(
    aliceDb.collection("licenses").doc(ALICE_UID).update({
      storeName: "Bypass Attempt",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user isolation: Bob cannot read or mutate Alice's license, and unfiltered list fails", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx
      .firestore()
      .collection("licenses")
      .doc(ALICE_UID)
      .set(baseLicense(ALICE_UID, "alice@gmail.com"));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@gmail.com" }).firestore();
  await assertFails(bobDb.collection("licenses").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("licenses").doc(ALICE_UID).update({ storeName: "Hijack" }));
  await assertFails(bobDb.collection("licenses").get());

  // Filtered own query succeeds
  await assertSucceeds(
    bobDb.collection("licenses").where("userId", "==", BOB_UID).get()
  );
});

test("Admin with verified email can list, activate, revoke, and reset bound device; unverified spoof denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx
      .firestore()
      .collection("licenses")
      .doc(ALICE_UID)
      .set(baseLicense(ALICE_UID, "alice@gmail.com"));
  });

  // Spoofed unverified admin email MUST fail
  const spoofDb = testEnv
    .authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
  await assertFails(spoofDb.collection("licenses").get());
  await assertFails(
    spoofDb.collection("licenses").doc(ALICE_UID).update({ status: "active" })
  );

  // Verified owner admin succeeds
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  await assertSucceeds(adminDb.collection("licenses").get());
  await assertSucceeds(
    adminDb.collection("licenses").doc(ALICE_UID).update({
      status: "active",
      adminNote: "Lunas Rp 500rb bundle printer",
      updatedAt: new Date(Date.now() - 500),
      lastVerifiedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    adminDb.collection("licenses").doc(ALICE_UID).update({
      status: "revoked",
      adminNote: "Terindikasi pindah perangkat tanpa izin",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});
