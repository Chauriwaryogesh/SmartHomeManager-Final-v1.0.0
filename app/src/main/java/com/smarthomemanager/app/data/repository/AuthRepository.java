package com.smarthomemanager.app.data.repository;

import androidx.annotation.Nullable;

import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.smarthomemanager.app.core.preferences.AppPreferences;
import com.smarthomemanager.app.core.result.Resource;
import com.smarthomemanager.app.data.local.AppDatabase;
import com.smarthomemanager.app.data.remote.FirebaseAuthDataSource;
import com.smarthomemanager.app.domain.model.SyncStatus;
import com.smarthomemanager.app.domain.model.UserProfile;

import java.util.concurrent.ExecutorService;

public class AuthRepository {

    private final FirebaseAuthDataSource authDataSource;
    private final UserRepository userRepository;
    private final AppPreferences preferences;
    private final AppDatabase database;
    private final ExecutorService ioExecutor;

    public AuthRepository(
            FirebaseAuthDataSource authDataSource,
            UserRepository userRepository,
            AppPreferences preferences,
            AppDatabase database,
            ExecutorService ioExecutor
    ) {
        this.authDataSource = authDataSource;
        this.userRepository = userRepository;
        this.preferences = preferences;
        this.database = database;
        this.ioExecutor = ioExecutor;
    }

    @Nullable
    public FirebaseUser getCurrentFirebaseUser() {
        return authDataSource.getCurrentUser();
    }

    public boolean isUserSignedIn() {
        return authDataSource.getCurrentUser() != null;
    }

    public void loginWithEmail(String email, String password, RepositoryCallback<UserProfile> callback) {
        authDataSource.signInWithEmail(email.trim(), password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = authResult.getUser();
                    if (user == null) {
                        callback.onResult(Resource.error("Authentication failed. Please try again.", null));
                        return;
                    }
                    userRepository.fetchAndCacheUserProfile(user.getUid(), user.isEmailVerified(), result -> {
                        if (result.isSuccess() && result.getData() != null) {
                            callback.onResult(result);
                        } else {
                            UserProfile fallback = buildProfileFromFirebaseUser(user, preferences.hasAcceptedTerms());
                            userRepository.createOrSyncUserProfile(fallback, callback);
                        }
                    });
                })
                .addOnFailureListener(e -> callback.onResult(Resource.error(mapAuthError(e), null)));
    }

    public void registerWithEmail(
            String fullName,
            String email,
            String password,
            RepositoryCallback<UserProfile> callback
    ) {
        authDataSource.registerWithEmail(email.trim(), password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = authResult.getUser();
                    if (user == null) {
                        callback.onResult(Resource.error("Registration failed. Please try again.", null));
                        return;
                    }
                    preferences.setTermsAccepted();
                    authDataSource.updateDisplayName(user, fullName.trim());
                    authDataSource.sendEmailVerification(user);

                    long now = System.currentTimeMillis();
                    UserProfile profile = new UserProfile(
                            user.getUid(),
                            fullName.trim(),
                            email.trim(),
                            "",
                            "",
                            "ACTIVE",
                            false,
                            true,
                            now,
                            now,
                            SyncStatus.PENDING_SYNC
                    );
                    userRepository.createOrSyncUserProfile(profile, callback);
                })
                .addOnFailureListener(e -> callback.onResult(Resource.error(mapAuthError(e), null)));
    }

    public void signInWithGoogleIdToken(String idToken, RepositoryCallback<UserProfile> callback) {
        authDataSource.signInWithGoogleIdToken(idToken)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = authResult.getUser();
                    if (user == null) {
                        callback.onResult(Resource.error("Google Sign-In failed.", null));
                        return;
                    }
                    userRepository.fetchAndCacheUserProfile(user.getUid(), user.isEmailVerified(), result -> {
                        if (result.isSuccess() && result.getData() != null) {
                            callback.onResult(result);
                        } else {
                            preferences.setTermsAccepted();
                            UserProfile profile = buildProfileFromFirebaseUser(user, true);
                            userRepository.createOrSyncUserProfile(profile, callback);
                        }
                    });
                })
                .addOnFailureListener(e -> callback.onResult(Resource.error(mapAuthError(e), null)));
    }

    public void sendPasswordReset(String email, RepositoryCallback<Void> callback) {
        authDataSource.sendPasswordResetEmail(email.trim())
                .addOnSuccessListener(unused -> callback.onResult(Resource.success(null)))
                .addOnFailureListener(e -> callback.onResult(Resource.error(mapAuthError(e), null)));
    }

    public void resendEmailVerification(RepositoryCallback<Void> callback) {
        FirebaseUser user = authDataSource.getCurrentUser();
        if (user == null) {
            callback.onResult(Resource.error("No active user session.", null));
            return;
        }
        authDataSource.sendEmailVerification(user)
                .addOnSuccessListener(unused -> callback.onResult(Resource.success(null)))
                .addOnFailureListener(e -> callback.onResult(Resource.error(mapAuthError(e), null)));
    }

    public void refreshEmailVerificationStatus(RepositoryCallback<Boolean> callback) {
        FirebaseUser user = authDataSource.getCurrentUser();
        if (user == null) {
            callback.onResult(Resource.error("No active user session.", false));
            return;
        }
        authDataSource.reloadUser(user)
                .addOnSuccessListener(unused -> {
                    boolean verified = user.isEmailVerified();
                    userRepository.fetchAndCacheUserProfile(user.getUid(), verified, r -> {});
                    callback.onResult(Resource.success(verified));
                })
                .addOnFailureListener(e -> callback.onResult(Resource.error(mapAuthError(e), false)));
    }

    public void changePassword(
            String currentPassword,
            String newPassword,
            RepositoryCallback<Void> callback
    ) {
        FirebaseUser user = authDataSource.getCurrentUser();
        if (user == null) {
            callback.onResult(Resource.error("You must be signed in to change your password.", null));
            return;
        }
        authDataSource.reauthenticateEmailUser(user, currentPassword)
                .addOnSuccessListener(unused -> authDataSource.updatePassword(user, newPassword)
                        .addOnSuccessListener(v -> callback.onResult(Resource.success(null)))
                        .addOnFailureListener(e -> callback.onResult(Resource.error(mapAuthError(e), null))))
                .addOnFailureListener(e -> callback.onResult(Resource.error(
                        "Current password is incorrect.", null)));
    }

    public void deleteAccount(String currentPassword, RepositoryCallback<Void> callback) {
        FirebaseUser user = authDataSource.getCurrentUser();
        if (user == null) {
            callback.onResult(Resource.error("No active user session.", null));
            return;
        }
        String uid = user.getUid();
        Runnable deleteAction = () -> userRepository.deleteUserProfile(uid, profileResult ->
                authDataSource.deleteCurrentUser(user)
                        .addOnSuccessListener(unused -> {
                            clearLocalData();
                            callback.onResult(Resource.success(null));
                        })
                        .addOnFailureListener(e -> callback.onResult(
                                Resource.error("Account deletion failed: " + mapAuthError(e), null)))
        );

        if (currentPassword != null && !currentPassword.isEmpty()) {
            authDataSource.reauthenticateEmailUser(user, currentPassword)
                    .addOnSuccessListener(unused -> deleteAction.run())
                    .addOnFailureListener(e -> callback.onResult(
                            Resource.error("Password verification failed.", null)));
        } else {
            deleteAction.run();
        }
    }

    public void logout() {
        authDataSource.signOut();
        clearLocalData();
    }

    private void clearLocalData() {
        preferences.clearSessionData();
        ioExecutor.execute(() -> {
            database.userDao().clearAll();
            database.syncQueueDao().clearAll();
            database.homeDao().clearAll();
            database.floorDao().clearAll();
            database.roomDao().clearAll();
            database.memberDao().clearAll();
            database.invitationDao().clearAll();
            database.activityLogDao().clearAll();
            database.assetDao().clearAll();
            database.electricityDao().clearMeters();
            database.electricityDao().clearReadings();
            database.electricityDao().clearBills();
            database.operationsDao().clearAppliances();
            database.operationsDao().clearMaintenance();
            database.operationsDao().clearRepairs();
            database.operationsDao().clearTasks();
            database.operationsDao().clearExpenses();
            database.operationsDao().clearDocuments();
            database.operationsDao().clearNotifications();
        });
    }

    private UserProfile buildProfileFromFirebaseUser(FirebaseUser user, boolean termsAccepted) {
        long now = System.currentTimeMillis();
        String displayName = user.getDisplayName() != null && !user.getDisplayName().isEmpty()
                ? user.getDisplayName()
                : "Home Member";
        String email = user.getEmail() != null ? user.getEmail() : "";
        String photo = user.getPhotoUrl() != null ? user.getPhotoUrl().toString() : "";
        return new UserProfile(
                user.getUid(),
                displayName,
                email,
                user.getPhoneNumber() != null ? user.getPhoneNumber() : "",
                photo,
                "ACTIVE",
                user.isEmailVerified(),
                termsAccepted,
                now,
                now,
                SyncStatus.PENDING_SYNC
        );
    }

    private String mapAuthError(Exception e) {
        if (e instanceof FirebaseAuthInvalidCredentialsException) {
            return "Invalid email or password. Please check your credentials.";
        }
        if (e instanceof FirebaseAuthInvalidUserException) {
            return "No account found with this email address.";
        }
        if (e instanceof FirebaseAuthUserCollisionException) {
            return "An account with this email already exists.";
        }
        return "Authentication error occurred. Please check your connection and try again.";
    }
}
