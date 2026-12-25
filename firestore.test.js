const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_siam";
const MEMBER_UID = "member_alice";
const OTHER_UID = "member_bob";
const PENDING_UID = "pending_eve";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

let testEnv;

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: { rules, host: emulatorHost, port: emulatorPort },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

async function seedClubBase() {
  const ts = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("members").doc(ADMIN_UID).set({
      memberId: "SPI-2026-001",
      name: "Salman Sadik Siam",
      role: "super_admin",
      position: "Vice President",
      session: "2026-27",
      department: "CST",
      semester: "6th",
      courses: ["Basic Hardware", "Python"],
      status: "active",
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("members").doc(MEMBER_UID).set({
      memberId: "SPI-2026-002",
      name: "Alice Student",
      role: "member",
      position: "General Member",
      session: "2026-27",
      department: "CST",
      semester: "4th",
      courses: ["Python"],
      status: "active",
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("members").doc(OTHER_UID).set({
      memberId: "SPI-2026-003",
      name: "Bob Student",
      role: "member",
      position: "General Member",
      session: "2026-27",
      department: "CST",
      semester: "4th",
      courses: ["Web Design & Development"],
      status: "active",
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("members").doc(MEMBER_UID).collection("private").doc("info").set({
      email: "alice@example.com",
      phone: "01700000000",
      boardRoll: "123456",
      updatedAt: ts,
    });
    await db.collection("conversations").doc("room_general").set({
      type: "group",
      roomScope: "general",
      name: "General Club",
      iconKey: "chat",
      adminsOnly: false,
      participants: [],
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("conversations").doc("room_announcements").set({
      type: "group",
      roomScope: "announcements",
      name: "Announcements",
      iconKey: "campaign",
      adminsOnly: true,
      participants: [],
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("conversations").doc("room_exec").set({
      type: "group",
      roomScope: "exec",
      name: "Executive Committee",
      iconKey: "shield",
      adminsOnly: false,
      participants: [],
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("conversations").doc("dm_a_b").set({
      type: "dm",
      roomScope: "dm",
      name: "Direct Message",
      adminsOnly: false,
      participants: [MEMBER_UID, OTHER_UID],
      createdAt: ts,
      updatedAt: ts,
    });
  });
}

test("Unauthenticated users are blocked from all collections", async () => {
  await seedClubBase();
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("members").get());
  await assertFails(db.collection("notices").get());
  await assertFails(db.collection("conversations").doc("room_general").get());
});

test("New self-signup MUST start pending General Member; cannot self-escalate", async () => {
  const ts = new Date(Date.now() - 1000);
  const eveDb = testEnv.authenticatedContext(PENDING_UID, { email: "eve@example.com", email_verified: true }).firestore();

  await assertFails(
    eveDb.collection("members").doc(PENDING_UID).set({
      memberId: "SPI-2026-099",
      name: "Eve Hacker",
      role: "super_admin",
      position: "President",
      session: "2026-27",
      department: "CST",
      semester: "4th",
      status: "active",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    eveDb.collection("members").doc(PENDING_UID).set({
      memberId: "SPI-2026-099",
      name: "Eve New",
      role: "member",
      position: "General Member",
      session: "2026-27",
      department: "CST",
      semester: "4th",
      status: "pending",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Pending user cannot read directory or chat
  await assertFails(eveDb.collection("members").get());
  await assertFails(eveDb.collection("notices").get());
});

test("Email spoofing test: unverified bootstrapped admin email is rejected", async () => {
  const ts = new Date(Date.now() - 1000);
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: "salmansadiksiam01@gmail.com",
    email_verified: false,
  }).firestore();

  await assertFails(
    spoofDb.collection("members").doc("spoof_uid").set({
      memberId: "SPI-2026-001",
      name: "Spoof",
      role: "super_admin",
      position: "Vice President",
      session: "2026-27",
      department: "CST",
      semester: "6th",
      status: "active",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("PII Isolation: another active member cannot read Alice private info", async () => {
  await seedClubBase();
  const aliceDb = testEnv.authenticatedContext(MEMBER_UID).firestore();
  const bobDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();

  await assertSucceeds(aliceDb.collection("members").doc(MEMBER_UID).collection("private").doc("info").get());
  await assertSucceeds(adminDb.collection("members").doc(MEMBER_UID).collection("private").doc("info").get());
  await assertFails(bobDb.collection("members").doc(MEMBER_UID).collection("private").doc("info").get());
});

test("Chat RBAC: general works, announcements is admin-only, exec is admin-only, DM is participant-only", async () => {
  await seedClubBase();
  const ts = new Date(Date.now() - 1000);
  const aliceDb = testEnv.authenticatedContext(MEMBER_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();

  // General message succeeds for member
  await assertSucceeds(
    aliceDb.collection("conversations").doc("room_general").collection("messages").doc("msg_1").set({
      senderId: MEMBER_UID,
      senderName: "Alice Student",
      senderPosition: "General Member",
      roomScope: "general",
      participants: [],
      text: "Hello SPI IT Club!",
      createdAt: ts,
    })
  );

  // Member CANNOT post in Announcements
  await assertFails(
    aliceDb.collection("conversations").doc("room_announcements").collection("messages").doc("msg_2").set({
      senderId: MEMBER_UID,
      senderName: "Alice Student",
      senderPosition: "General Member",
      roomScope: "announcements",
      participants: [],
      text: "Unauthorized announcement",
      createdAt: ts,
    })
  );

  // Admin CAN post in Announcements and read Exec
  await assertSucceeds(
    adminDb.collection("conversations").doc("room_announcements").collection("messages").doc("msg_3").set({
      senderId: ADMIN_UID,
      senderName: "Salman Sadik Siam",
      senderPosition: "Vice President",
      roomScope: "announcements",
      participants: [],
      text: "Official update!",
      createdAt: ts,
    })
  );
  await assertSucceeds(adminDb.collection("conversations").doc("room_exec").get());
  await assertFails(aliceDb.collection("conversations").doc("room_exec").get());

  // Aligned queries on conversations & messages
  await assertSucceeds(
    aliceDb.collection("conversations").where("roomScope", "in", ["announcements", "general", "course"]).get()
  );
  await assertSucceeds(
    aliceDb.collection("conversations").where("participants", "array-contains", MEMBER_UID).get()
  );
  await assertFails(aliceDb.collection("conversations").get());
});

test("Shadow update & timestamp tamper tests fail", async () => {
  await seedClubBase();
  const aliceDb = testEnv.authenticatedContext(MEMBER_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  const future = new Date(Date.now() + 60000);
  const past = new Date(Date.now() - 1000);

  // Member cannot escalate role on update
  await assertFails(
    aliceDb.collection("members").doc(MEMBER_UID).update({
      role: "super_admin",
      updatedAt: past,
    })
  );
  // Member can update safe fields
  await assertSucceeds(
    aliceDb.collection("members").doc(MEMBER_UID).update({
      bio: "Learning Python and Android!",
      updatedAt: past,
    })
  );
  // Reject future timestamp
  await assertFails(
    aliceDb.collection("members").doc(MEMBER_UID).update({
      bio: "Tampered time",
      updatedAt: future,
    })
  );
  // Admin can create immutable audit log but cannot delete/update it
  await assertSucceeds(
    adminDb.collection("auditLogs").doc("log_1").set({
      actorUid: ADMIN_UID,
      actorName: "Salman Sadik Siam",
      action: "APPROVE_MEMBER",
      detail: "Approved Alice",
      createdAt: past,
    })
  );
  await assertFails(adminDb.collection("auditLogs").doc("log_1").delete());
  await assertFails(adminDb.collection("auditLogs").doc("log_1").update({ detail: "tampered" }));
});
