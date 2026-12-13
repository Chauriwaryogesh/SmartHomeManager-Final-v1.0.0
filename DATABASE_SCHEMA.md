# Firestore & Room Database Schema

## Multi-Tenant Firestore Hierarchy
Every home forms an isolated tenant boundary under `homes/{homeId}` enforced by `firebase/firestore.rules`. Monetary values are stored in integer minor units (paise) from Phase 3 onward.

### Active in Phase 1
- `users/{userId}`: `uid`, `name`, `email`, `phone`, `photoUrl`, `accountStatus`, `termsAccepted`, `createdAt` (serverTimestamp), `updatedAt` (serverTimestamp)
- `users/{userId}/deviceTokens/{tokenId}` (schema reserved for FCM)
- `users/{userId}/preferences/{prefId}` (schema reserved for notification preferences)

### Planned & Rule-Protected (Phases 2–9)
- `homes/{homeId}`
- `homes/{homeId}/members/{userId}`
- `homes/{homeId}/floors/{floorId}`
- `homes/{homeId}/rooms/{roomId}`
- `homes/{homeId}/assets/{assetId}`
- `homes/{homeId}/meters/{meterId}` and `homes/{homeId}/meters/{meterId}/readings/{readingId}`
- `homes/{homeId}/electricityBills/{billId}`
- `homes/{homeId}/appliances/{applianceId}`
- `homes/{homeId}/maintenance/{maintenanceId}`
- `homes/{homeId}/repairs/{repairId}`
- `homes/{homeId}/tasks/{taskId}`
- `homes/{homeId}/expenses/{expenseId}`
- `homes/{homeId}/documents/{documentId}`
- `homes/{homeId}/notifications/{notificationId}`
- `homes/{homeId}/activityLogs/{logId}`
- `invitations/{invitationId}`

## Room Local Database (`smart_home_manager.db`, v1)
- `users`: local offline cache of `UserEntity` with `syncStatus` (`SYNCED`, `PENDING_SYNC`, `SYNC_FAILED`).
- `sync_queue`: persistent idempotent mutation queue (`operationId`, `entityType`, `entityId`, `operationType`, `payloadJson`, `status`, `retryCount`, `lastError`, `createdAt`, `updatedAt`).
