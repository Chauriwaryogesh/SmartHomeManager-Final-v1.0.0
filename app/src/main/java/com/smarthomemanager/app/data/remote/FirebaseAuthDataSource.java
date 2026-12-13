package com.smarthomemanager.app.data.remote;

import androidx.annotation.Nullable;

import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.auth.UserProfileChangeRequest;

public class FirebaseAuthDataSource {

    private final FirebaseAuth firebaseAuth;

    public FirebaseAuthDataSource(FirebaseAuth firebaseAuth) {
        this.firebaseAuth = firebaseAuth;
    }

    @Nullable
    public FirebaseUser getCurrentUser() {
        return firebaseAuth.getCurrentUser();
    }

    public Task<AuthResult> signInWithEmail(String email, String password) {
        return firebaseAuth.signInWithEmailAndPassword(email, password);
    }

    public Task<AuthResult> registerWithEmail(String email, String password) {
        return firebaseAuth.createUserWithEmailAndPassword(email, password);
    }

    public Task<AuthResult> signInWithGoogleIdToken(String idToken) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        return firebaseAuth.signInWithCredential(credential);
    }

    public Task<Void> sendPasswordResetEmail(String email) {
        return firebaseAuth.sendPasswordResetEmail(email);
    }

    public Task<Void> sendEmailVerification(FirebaseUser user) {
        return user.sendEmailVerification();
    }

    public Task<Void> reloadUser(FirebaseUser user) {
        return user.reload();
    }

    public Task<Void> updateDisplayName(FirebaseUser user, String name) {
        UserProfileChangeRequest request = new UserProfileChangeRequest.Builder()
                .setDisplayName(name)
                .build();
        return user.updateProfile(request);
    }

    public Task<Void> reauthenticateEmailUser(FirebaseUser user, String currentPassword) {
        String email = user.getEmail();
        if (email == null) {
            throw new IllegalStateException("Email is unavailable for re-authentication.");
        }
        AuthCredential credential = EmailAuthProvider.getCredential(email, currentPassword);
        return user.reauthenticate(credential);
    }

    public Task<Void> updatePassword(FirebaseUser user, String newPassword) {
        return user.updatePassword(newPassword);
    }

    public Task<Void> deleteCurrentUser(FirebaseUser user) {
        return user.delete();
    }

    public void signOut() {
        firebaseAuth.signOut();
    }
}
