# Changelog

## [1.0.0] — Final Production Release (Phases 3–10)
- **Phase 3**: Asset Inventory CRUD, duplicate serial check, straight-line depreciation, search/filter, CSV & PDF export (`ReportExporter` + `FileProvider`).
- **Phase 4**: Multi-meter Electricity dashboard, meter-reset validation, configurable slab tariff engine, MPAndroidChart BarChart, actual vs. estimated bills.
- **Phase 5**: Appliance registry & recurring preventive maintenance with automatic next-occurrence generation and linked expense creation.
- **Phase 6**: Repair history tracking, technician/parts/labour cost totals, repeated failure analytics.
- **Phase 7**: Household task manager with deterministic recurring occurrence IDs preventing sync duplication.
- **Phase 8**: Expense manager with anti-double-counting aggregator, MPAndroidChart PieChart, CSV export, and secure Firebase Storage document repository.
- **Phase 9**: Live Active-Home Dashboard KPIs, Reports & Analytics PDF export, FCM `SmartHomeMessagingService`, offline `ReminderWorker`, Notification Center, and Firebase Cloud Functions (`transferHomeOwnership`, `dispatchScheduledReminders`).
- **Phase 10**: Room v3 (`MIGRATION_2_3`), hardened ProGuard/R8 rules, 12 JUnit 4 test suites, `RELEASE_GUIDE.md`, `USER_GUIDE.md`, and `PRIVACY_POLICY.md`.

## [1.0.0-phase2] — Phase 2: Multi-Home & Family Management
- Room v2 (`MIGRATION_1_2`), Multi-Home CRUD, Switcher, Floors & Rooms, Family Invitations & RBAC, Activity Logs.

## [1.0.0-phase1] — Phase 1: Project Foundation & Authentication
- Java 17 Android foundation, Firebase Auth + Credential Manager Google Sign-In, Firestore `users/{uid}`, Room v1, WorkManager sync queue, Material 3 themes, and production Firebase rules.
