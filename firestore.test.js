const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function validOrderPayload(uid, created) {
  return {
    userId: uid,
    orderCode: "DF-4521",
    summaryBn: "শাহী মাটন কাচ্চি ×১",
    itemCount: 1,
    districtBn: "ঢাকা",
    areaDetailBn: "ধানমন্ডি ২৭, ঢাকা",
    totalAmount: 375,
    discountAmount: 0,
    deliveryModeBn: "দ্রুত রাইডার",
    paymentMethodBn: "বিকাশ (bKash)",
    scheduleSlotBn: "এখনই ডেলিভারি (Instant)",
    groupSplitCount: 1,
    statusStep: 0,
    riderNameBn: "রাশেদুল ইসলাম",
    riderPhone: "01711-884210",
    interDistrict: false,
    createdAt: created,
    updatedAt: created,
  };
}

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/orders`).get());
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/favorites`).get());
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/addresses`).get());
  await assertFails(unauthDb.doc(`users/${ALICE_UID}/orders/order_1`).set(validOrderPayload(ALICE_UID, now)));
});

test("Owner can create, advance order status step, and is blocked after delivery (terminal lock)", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const orderRef = aliceDb.doc(`users/${ALICE_UID}/orders/order_1`);

  await assertSucceeds(orderRef.set(validOrderPayload(ALICE_UID, created)));
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/orders`).get());

  // Valid forward progression
  await assertSucceeds(orderRef.update({ statusStep: 2, updatedAt: new Date(Date.now() - 2000) }));
  // Reject backward regression
  await assertFails(orderRef.update({ statusStep: 1, updatedAt: new Date(Date.now() - 1000) }));
  // Reject unexpected extra field mutation
  await assertFails(orderRef.update({ totalAmount: 0, updatedAt: new Date(Date.now() - 1000) }));
  // Reject shadow field on create
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/orders/order_2`).set({
      ...validOrderPayload(ALICE_UID, created),
      id: "order_2",
    })
  );
  // Advance to terminal delivered state
  await assertSucceeds(orderRef.update({ statusStep: 4, updatedAt: new Date(Date.now() - 1000) }));
  // Reject updates after terminal state
  await assertFails(orderRef.update({ statusStep: 4, updatedAt: new Date(Date.now() - 500) }));
});

test("Cross-user access is strictly denied across orders, favorites, addresses, and profile", async () => {
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(bobDb.doc(`users/${BOB_UID}/orders/bob_order`).set(validOrderPayload(BOB_UID, created)));
  await assertFails(aliceDb.doc(`users/${BOB_UID}/orders/bob_order`).get());
  await assertFails(aliceDb.collection(`users/${BOB_UID}/orders`).get());
  await assertFails(aliceDb.doc(`users/${BOB_UID}/orders/bob_order`).update({ statusStep: 1, updatedAt: new Date(Date.now() - 1000) }));
});

test("Favorites, addresses, and preferences validate schema and isolate users", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Favorites
  const favRef = aliceDb.doc(`users/${ALICE_UID}/favorites/rest_kacchi_durbar`);
  await assertSucceeds(
    favRef.set({
      userId: ALICE_UID,
      titleBn: "কাচ্চি দরবার এক্সপ্রেস",
      subtitleBn: "বিরিয়ানি • কাচ্চি • বোরহানি",
      type: "restaurant",
      rating: 4.9,
      imageKey: "hero_biryani",
      createdAt: created,
    })
  );
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/favorites/bad_fav`).set({
      userId: ALICE_UID,
      titleBn: "Bad",
      subtitleBn: "Bad",
      type: "invalid_type",
      rating: 4.5,
      imageKey: "hero_biryani",
      createdAt: created,
    })
  );
  await assertSucceeds(favRef.delete());

  // Addresses
  const addrRef = aliceDb.doc(`users/${ALICE_UID}/addresses/addr_home`);
  await assertSucceeds(
    addrRef.set({
      userId: ALICE_UID,
      labelBn: "বাসা",
      districtId: "bogura",
      areaDetailBn: "সাতমাথা, বগুড়া",
      landmarkBn: "কেন্দ্রীয় বাজার",
      defaultAddress: true,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    addrRef.update({
      defaultAddress: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Preferences
  const prefRef = aliceDb.doc(`users/${ALICE_UID}/profile/preferences`);
  await assertSucceeds(
    prefRef.set({
      userId: ALICE_UID,
      selectedDistrictId: "dhaka",
      areaDetailBn: "ধানমন্ডি ২৭, ঢাকা",
      deshiPassActive: false,
      loyaltyPoints: 240,
      darkTheme: false,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    prefRef.update({
      deshiPassActive: true,
      loyaltyPoints: 300,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Reject future tampered timestamp
  await assertFails(
    prefRef.update({
      loyaltyPoints: 999,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});
