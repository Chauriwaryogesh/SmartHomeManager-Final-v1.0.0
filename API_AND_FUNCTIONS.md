# Trusted Backend & Cloud Functions Specification

Operations that cannot be safely executed solely on the Android client (to be deployed via Firebase Cloud Functions in Phases 2, 8, and 9):
1. **Ownership Transfer (`transferHomeOwnership`)**: Atomically swaps `homes/{homeId}.ownerId` and updates member roles after verifying current owner identity.
2. **Invitation Expiry & Cleanup (`expireInvitations`)**: Scheduled function marking expired invitations as `EXPIRED`.
3. **Notification Scheduler (`dispatchScheduledReminders`)**: Daily scheduled function scanning upcoming warranty expiries (30d/7d), bill due dates (3d), maintenance due/overdue, and tasks due/overdue, writing idempotent notification documents and sending FCM messages.
4. **Cascade Home Archival / Safe Deletion (`archiveOrDeleteHome`)**: Cleans up subcollections and Storage objects safely.
5. **Account Deletion Cleanup (`onAuthUserDeleted`)**: Removes orphaned user tokens and anonymizes historical activity logs.

No service account credentials or Admin SDK keys are ever bundled inside the Android APK.
