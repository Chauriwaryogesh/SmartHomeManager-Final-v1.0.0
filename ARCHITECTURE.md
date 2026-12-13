# Architecture — Smart Home Manager

## Architectural Pattern
Layered **MVVM + Clean Architecture** implemented in **Java 17** with manual constructor-based dependency injection via `AppContainer` and `ViewModelFactory` (avoids Kotlin KAPT/KSP overhead while preserving full testability).

## Layers
1. **Presentation Layer** (`presentation/`):
   - Activities (`SplashActivity`, `AuthActivity`, `MainActivity`), Fragments, `ViewModel`s, `LiveData`, ViewBinding, and Material Design 3 XML layouts.
   - Zero business or Firestore logic inside Activities/Fragments.
2. **Domain Layer** (`domain/`):
   - Pure Java models (`UserProfile`, `SyncStatus`), deterministic validators (`AuthValidator`, `ValidationResult`), and single-responsibility Use Cases (`LoginUseCase`, `RegisterUseCase`, `GoogleSignInUseCase`, `ResetPasswordUseCase`, `UpdateProfileUseCase`, `ChangePasswordUseCase`, `DeleteAccountUseCase`).
3. **Data Layer** (`data/`):
   - Repositories (`AuthRepository`, `UserRepository`) coordinating Firebase remote data sources (`FirebaseAuthDataSource`, `FirestoreUserDataSource`, `FirebaseStorageDataSource`) and Room local persistence (`AppDatabase`, `UserDao`, `SyncQueueDao`).
4. **Synchronization Layer** (`sync/`):
   - Offline-first queue (`sync_queue` table in Room) with deterministic operation IDs (idempotent writes), `SyncWorker`, and `SyncScheduler` using WorkManager with `NetworkType.CONNECTED` constraints and exponential backoff.
5. **Notification Layer** (`notification/` — expanded in Phases 5, 7, 9):
   - FCM push notifications + WorkManager local reminders + scheduled Cloud Functions for server-side deadlines.
