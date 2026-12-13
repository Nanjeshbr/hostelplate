// Cloud Functions for HostelPlate (needs the Firebase Blaze plan).
// 1) new listing  -> push to all NGOs (FCM topic "ngos")
// 2) claim change -> push to the mess (new claim) or to the NGO (accepted / completed)
// 3) every 15 min -> mark unclaimed listings past their safe-until time as "expired"
const { onDocumentCreated, onDocumentUpdated } = require("firebase-functions/v2/firestore");
const { onSchedule } = require("firebase-functions/v2/scheduler");
const admin = require("firebase-admin");
admin.initializeApp();
const db = admin.firestore();

async function pushToUser(uid, title, body) {
  const snap = await db.collection("users").doc(uid).get();
  const token = snap.exists ? snap.get("fcmToken") : null;
  if (token) await admin.messaging().send({ token, notification: { title, body } });
}

exports.onListingCreated = onDocumentCreated("listings/{id}", async (event) => {
  const l = event.data.data();
  await admin.messaging().send({
    topic: "ngos",
    notification: {
      title: "New surplus food nearby",
      body: `${l.plates} plates of ${l.title} at ${l.messName}`,
    },
  });
});

exports.onClaimCreated = onDocumentCreated("claims/{id}", async (event) => {
  const c = event.data.data();
  await pushToUser(c.messId, "New claim request", `${c.ngoName} wants ${c.listingTitle}`);
});

exports.onClaimUpdated = onDocumentUpdated("claims/{id}", async (event) => {
  const before = event.data.before.data();
  const after = event.data.after.data();
  if (before.status === after.status) return;
  if (after.status === "accepted")
    await pushToUser(after.ngoId, "Claim accepted", `Your Pickup PIN for ${after.listingTitle} is ready.`);
  if (after.status === "rejected")
    await pushToUser(after.ngoId, "Claim declined", `${after.listingTitle} is no longer available for you.`);
  if (after.status === "completed")
    await pushToUser(after.ngoId, "Pickup completed", `${after.plates} plates rescued. Please rate the donation.`);
});

exports.expireListings = onSchedule("every 15 minutes", async () => {
  const snap = await db.collection("listings")
    .where("status", "==", "available")
    .where("safeUntil", "<", Date.now()).get();
  const batch = db.batch();
  snap.forEach((d) => batch.update(d.ref, { status: "expired" }));
  await batch.commit();
});
