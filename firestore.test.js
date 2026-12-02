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

test("Unauthenticated users cannot read or write any user profile or subcollections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("projects").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Hacker",
      email: "hacker@example.com",
      profileRole: "STUDENT",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("UserProfile: owner create/read/update succeeds; cross-user & privilege escalation fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Aarav Sharma",
      email: "aarav@example.edu",
      profileRole: "STUDENT",
      collegeName: "NIT Surathkal",
      interests: ["Artificial Intelligence", "Full Stack"],
      dailyLearningMinutes: 90,
      onboardingDone: true,
      streakDays: 7,
      learningHours: 42,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      selectedCareer: "AI Engineer",
      streakDays: 8,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt modification & invalid role escalation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      profileRole: "ADMIN",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject cross-user read/write
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      fullName: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Subcollections: roadmapStages, skills, projects, applications, resumes, interviews, learningItems", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  // Roadmap stage create, list, update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("roadmapStages").doc("stage_1").set({
      userId: ALICE_UID,
      orderIndex: 1,
      title: "Python & Data Structures",
      status: "IN_PROGRESS",
      objectives: ["Master Pythonic idioms"],
      tasks: [{ id: "t1", title: "Solve 20 array problems", completed: false }],
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("roadmapStages").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("roadmapStages").doc("stage_1").update({
      status: "COMPLETED",
      updatedAt: updated,
    })
  );

  // Skill create & update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("skills").doc("skill_py").set({
      userId: ALICE_UID,
      name: "Python",
      category: "Programming",
      proficiency: 75,
      targetLevel: 90,
      priority: "HIGH",
      selfReported: true,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("skills").doc("skill_bad").set({
      id: "skill_bad", // Forbidden @DocumentId key
      userId: ALICE_UID,
      name: "Python",
      category: "Programming",
      proficiency: 75,
      targetLevel: 90,
      priority: "HIGH",
      selfReported: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Project create & delete
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("projects").doc("proj_1").set({
      userId: ALICE_UID,
      title: "Neural Resume Matcher",
      category: "AI and Machine Learning",
      status: "COMPLETED",
      publicVisible: true,
      techStack: ["Kotlin", "Python", "Gemini"],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Application create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("applications").doc("app_1").set({
      userId: ALICE_UID,
      opportunityId: "demo_opp_1",
      title: "AI Engineering Intern (Sample)",
      organization: "NovaLabs AI (Demo)",
      category: "Internships",
      status: "SAVED",
      demoSample: true,
      matchScore: 88,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Resume create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("resumes").doc("res_1").set({
      userId: ALICE_UID,
      versionName: "AI Engineer v1",
      templateStyle: "MODERN",
      fullName: "Aarav Sharma",
      lastAiScore: 84,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Interview create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("interviews").doc("int_1").set({
      userId: ALICE_UID,
      targetRole: "AI Engineer",
      category: "Technical",
      difficulty: "INTERMEDIATE",
      communicationScore: 82,
      technicalScore: 79,
      relevanceScore: 85,
      structureScore: 80,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Learning item create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("learningItems").doc("learn_1").set({
      userId: ALICE_UID,
      title: "Transformers Attention Quiz",
      category: "Artificial Intelligence",
      itemType: "QUIZ_RESULT",
      completed: true,
      scorePercent: 90,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Cross-user denial across subcollections
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("projects").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("resumes").doc("res_1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("skills").doc("skill_py").delete());
});
