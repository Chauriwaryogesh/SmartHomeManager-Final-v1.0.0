const { onCall, HttpsError } = require("firebase-functions/v2/https");
const { onSchedule } = require("firebase-functions/v2/scheduler");
const admin = require("firebase-admin");

admin.initializeApp();
const db = admin.firestore();

/**
 * Trusted server-side ownership transfer (blocked on direct client writes).
 */
exports.transferHomeOwnership = onCall(async (request) => {
  if (!request.auth) throw new HttpsError("unauthenticated", "Sign in required.");
  const { homeId, newOwnerUid } = request.data || {};
  if (!homeId || !newOwnerUid) throw new HttpsError("invalid-argument", "homeId and newOwnerUid required.");

  const homeRef = db.collection("homes").doc(homeId);
  await db.runTransaction(async (tx) => {
    const homeSnap = await tx.get(homeRef);
    if (!homeSnap.exists) throw new HttpsError("not-found", "Home not found.");
    if (homeSnap.data().ownerId !== request.auth.uid) {
      throw new HttpsError("permission-denied", "Only the current owner can transfer ownership.");
    }
    const newOwnerMemberRef = homeRef.collection("members").doc(newOwnerUid);
    const newOwnerSnap = await tx.get(newOwnerMemberRef);
    if (!newOwnerSnap.exists || newOwnerSnap.data().invitationStatus !== "ACCEPTED") {
      throw new HttpsError("failed-precondition", "Target user must be an active member.");
    }
    tx.update(homeRef, { ownerId: newOwnerUid, updatedAt: admin.firestore.FieldValue.serverTimestamp() });
    tx.update(homeRef.collection("members").doc(request.auth.uid), { role: "FAMILY_MEMBER" });
    tx.update(newOwnerMemberRef, { role: "OWNER" });
  });
  return { transferred: true };
});

/**
 * Daily scheduled reminder & invitation expiry engine with idempotent event IDs.
 */
exports.dispatchScheduledReminders = onSchedule("every 24 hours", async () => {
  const now = Date.now();
  const epochDay = Math.floor(now / 86400000);

  // 1. Expire old invitations
  const expiredInvites = await db.collection("invitations")
    .where("status", "==", "PENDING")
    .where("expiresAt", "<", now)
    .limit(200)
    .get();
  const batch = db.batch();
  expiredInvites.forEach((doc) => batch.update(doc.ref, { status: "EXPIRED" }));
  if (!expiredInvites.empty) await batch.commit();

  // 2. Scan homes for upcoming/overdue electricity bills & maintenance
  const homes = await db.collection("homes").where("status", "==", "ACTIVE").limit(500).get();
  for (const homeDoc of homes.docs) {
    const homeId = homeDoc.id;
    const ownerId = homeDoc.data().ownerId;
    const threeDaysAhead = now + 3 * 86400000;

    const bills = await homeDoc.ref.collection("electricityBills")
      .where("paymentStatus", "==", "UNPAID")
      .where("dueDate", "<=", threeDaysAhead)
      .limit(20)
      .get();

    for (const bill of bills.docs) {
      const eventId = `bill_due_${bill.id}_${epochDay}`;
      const notifRef = homeDoc.ref.collection("notifications").doc(eventId);
      const exists = await notifRef.get();
      if (!exists.exists) {
        await notifRef.set({
          title: "Electricity Bill Due Soon",
          message: `Bill #${bill.data().billNumber || ""} is due soon.`,
          notificationType: "BILL_DUE",
          relatedEntityId: bill.id,
          recipientId: ownerId,
          isRead: false,
          scheduledAt: now,
          createdAt: admin.firestore.FieldValue.serverTimestamp()
        });
      }
    }
  }
});
