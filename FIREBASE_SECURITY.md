# Firebase Security Architecture

## Enforced Controls (`firebase/firestore.rules` & `firebase/storage.rules`)
- **Authentication Required**: Default deny (`allow read, write: if false`) on all paths.
- **User Isolation**: `users/{userId}` readable/writable only by `request.auth.uid == userId`; `uid` and `createdAt` immutable on update.
- **Multi-Tenant Home Isolation**: Every subcollection under `homes/{homeId}` checks `isActiveHomeMember(homeId)`.
- **Role-Based Access Control (RBAC)**: Roles (`OWNER`, `FAMILY_MEMBER`, `CARETAKER`, `VIEWER`) and granular permission flags (`canManageAssets`, `canManageElectricity`, `canAddElectricityReadings`, `canViewFinancials`, `canManageExpenses`, `canManageMaintenance`, `canManageRepairs`, `canUploadDocuments`) enforced server-side.
- **Anti-Escalation**: Members cannot modify their own role or permissions; ownership transfer is blocked from direct client updates and must run via a trusted Cloud Function.
- **Immutable Audit Logs**: `activityLogs` allows append-only `create` and forbids `update`/`delete`.
- **Storage Validation**: Profile avatars limited to JPEG/PNG/WebP <= 5 MB; home documents limited to images/PDF <= 15 MB under `homes/{homeId}/{category}/{fileName}`.
- **Firebase App Check**: Play Integrity in release builds, Debug provider in debug builds.
