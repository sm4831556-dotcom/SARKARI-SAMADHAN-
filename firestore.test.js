const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_citizen_1";
const BOB_UID = "bob_citizen_2";
const ADMIN_UID = "admin_officer_1";
const ADMIN_EMAIL = "surajmahato7059@gmail.com";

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

function sampleComplaintPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    referenceCode: "SK-2026-1001",
    title: "Broken main road near Sector 4 market",
    description: "Potholes and unfinished culvert work blocking ambulances and buses.",
    sector: "GOVERNMENT",
    state: "Uttar Pradesh",
    department: "Roads & PWD",
    location: "Sector 4 Main Road, Noida",
    priority: "HIGH",
    status: "SUBMITTED",
    escalationLevel: "DEPARTMENT",
    assignedOfficerName: "PWD Executive Engineer",
    hasPhotoEvidence: true,
    videoEvidenceLabel: "road_clip_12s.mp4",
    smsAlertRequested: true,
    publicVisible: true,
    inquiryStarted: false,
    rewardEligible: false,
    latestRemark: "Registered with 29-hour mandatory inquiry SLA.",
    slaDeadlineEpochMs: Date.now() + 29 * 3600 * 1000,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

test("Unauthenticated user cannot read or write complaints or profiles", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("complaints").where("publicVisible", "==", true).get());
  await assertFails(unauthDb.collection("complaints").doc("cmp_1").set(sampleComplaintPayload(ALICE_UID)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
});

test("User profile PII isolation and role-escalation guard", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Valid citizen create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Devi",
      email: "alice@example.com",
      phone: "9876543210",
      state: "Bihar",
      role: "CITIZEN",
      preferredLanguage: "hi",
      pushAlertsEnabled: true,
      smsAlertsEnabled: true,
      rewardAmountTotal: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cannot self-assign MINISTER role
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      role: "MINISTER",
      preferredLanguage: "en",
      pushAlertsEnabled: true,
      smsAlertsEnabled: false,
      rewardAmountTotal: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot read Alice's PII profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  // Bob cannot list users collection
  await assertFails(bobDb.collection("users").get());
});

test("Complaint creation, public query alignment, and cross-user tampering denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  // Valid complaint create (no @DocumentId `id` field)
  await assertSucceeds(aliceDb.collection("complaints").doc("cmp_101").set(sampleComplaintPayload(ALICE_UID)));

  // Reject ghost `id` field
  await assertFails(aliceDb.collection("complaints").doc("cmp_bad").set(sampleComplaintPayload(ALICE_UID, { id: "cmp_bad" })));

  // Public filtered query succeeds; unfiltered fails
  await assertSucceeds(bobDb.collection("complaints").where("publicVisible", "==", true).get());
  await assertSucceeds(aliceDb.collection("complaints").where("userId", "==", ALICE_UID).get());

  // Bob cannot tamper with Alice's complaint
  await assertFails(
    bobDb.collection("complaints").doc("cmp_101").update({
      status: "RESOLVED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Unverified spoofed admin email MUST fail
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  await assertFails(
    spoofDb.collection("complaints").doc("cmp_101").update({
      status: "VERIFIED",
      rewardEligible: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Verified admin can start inquiry & verify complaint for ₹1,000 reward
  await assertSucceeds(
    adminDb.collection("complaints").doc("cmp_101").update({
      status: "VERIFIED",
      inquiryStarted: true,
      rewardEligible: true,
      latestRemark: "Site inspected and verified. ₹1,000 reward approved.",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Terminal state lock: owner cannot mutate after VERIFIED
  await assertFails(
    aliceDb.collection("complaints").doc("cmp_101").update({
      title: "Changed after verification",
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Alert contacts (SMS PII), notifications, and immutable timeline rules", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1500);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("alert_contacts").doc("cmp_101").set({
      userId: ALICE_UID,
      phoneNumber: "+919876543210",
      referenceCode: "SK-2026-1001",
      smsOptIn: true,
      createdAt: now,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("alert_contacts").doc("cmp_101").get());

  await assertSucceeds(
    aliceDb.collection("complaints").doc("cmp_101").collection("timeline").doc("evt_1").set({
      complaintOwnerId: ALICE_UID,
      actorUid: ALICE_UID,
      actorLabel: "Citizen",
      eventType: "SUBMITTED",
      remark: "Complaint filed online with evidence.",
      escalationLevel: "DEPARTMENT",
      publicVisible: true,
      createdAt: now,
    })
  );
  // Timeline is immutable
  await assertFails(
    aliceDb.collection("complaints").doc("cmp_101").collection("timeline").doc("evt_1").update({
      remark: "Tampered",
    })
  );
  // Bob can read public timeline via aligned filter
  await assertSucceeds(
    bobDb.collection("complaints").doc("cmp_101").collection("timeline").where("publicVisible", "==", true).get()
  );
});

test("Minister messages enforce owner & admin privacy", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 1500);

  await assertSucceeds(
    aliceDb.collection("minister_messages").doc("msg_1").set({
      userId: ALICE_UID,
      senderName: "Alice Devi",
      ministerId: "min_road",
      ministerName: "Shri Nitin Gadkari",
      department: "Road Transport & Highways",
      state: "All India",
      subject: "NH-44 unfinished bridge lighting",
      message: "Please inspect the highway stretch between km 14 and km 22.",
      priority: "HIGH",
      status: "SENT",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot read Alice's message
  await assertFails(bobDb.collection("minister_messages").doc("msg_1").get());
  // Alice's scoped query succeeds
  await assertSucceeds(aliceDb.collection("minister_messages").where("userId", "==", ALICE_UID).get());
  // Admin can reply
  await assertSucceeds(
    adminDb.collection("minister_messages").doc("msg_1").update({
      status: "REPLIED",
      replyText: "Inspection team assigned within 29 hours.",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
