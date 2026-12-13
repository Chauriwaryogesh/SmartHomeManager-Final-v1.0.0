package com.smarthomemanager.app.core.di;

import android.content.Context;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreSettings;
import com.google.firebase.firestore.PersistentCacheSettings;
import com.google.firebase.storage.FirebaseStorage;
import com.smarthomemanager.app.core.network.NetworkMonitor;
import com.smarthomemanager.app.core.preferences.AppPreferences;
import com.smarthomemanager.app.data.local.AppDatabase;
import com.smarthomemanager.app.data.remote.FirebaseAuthDataSource;
import com.smarthomemanager.app.data.remote.FirebaseStorageDataSource;
import com.smarthomemanager.app.data.remote.FirestoreFamilyDataSource;
import com.smarthomemanager.app.data.remote.FirestoreHomeDataSource;
import com.smarthomemanager.app.data.remote.FirestoreOperationsDataSource;
import com.smarthomemanager.app.data.remote.FirestoreUserDataSource;
import com.smarthomemanager.app.data.repository.AssetRepository;
import com.smarthomemanager.app.data.repository.AuthRepository;
import com.smarthomemanager.app.data.repository.ElectricityRepository;
import com.smarthomemanager.app.data.repository.FamilyRepository;
import com.smarthomemanager.app.data.repository.HomeRepository;
import com.smarthomemanager.app.data.repository.OperationsRepository;
import com.smarthomemanager.app.data.repository.UserRepository;
import com.smarthomemanager.app.domain.usecase.ChangePasswordUseCase;
import com.smarthomemanager.app.domain.usecase.CreateHomeUseCase;
import com.smarthomemanager.app.domain.usecase.DeleteAccountUseCase;
import com.smarthomemanager.app.domain.usecase.GoogleSignInUseCase;
import com.smarthomemanager.app.domain.usecase.InviteMemberUseCase;
import com.smarthomemanager.app.domain.usecase.LoginUseCase;
import com.smarthomemanager.app.domain.usecase.RegisterUseCase;
import com.smarthomemanager.app.domain.usecase.ResetPasswordUseCase;
import com.smarthomemanager.app.domain.usecase.UpdateProfileUseCase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AppContainer {

    public final AppPreferences appPreferences;
    public final NetworkMonitor networkMonitor;
    public final ExecutorService ioExecutor;
    public final AppDatabase database;

    public final FirebaseAuthDataSource authDataSource;
    public final FirestoreUserDataSource userDataSource;
    public final FirebaseStorageDataSource storageDataSource;
    public final FirestoreHomeDataSource homeDataSource;
    public final FirestoreFamilyDataSource familyDataSource;
    public final FirestoreOperationsDataSource operationsDataSource;

    public final AuthRepository authRepository;
    public final UserRepository userRepository;
    public final HomeRepository homeRepository;
    public final FamilyRepository familyRepository;
    public final AssetRepository assetRepository;
    public final ElectricityRepository electricityRepository;
    public final OperationsRepository operationsRepository;

    public final LoginUseCase loginUseCase;
    public final RegisterUseCase registerUseCase;
    public final GoogleSignInUseCase googleSignInUseCase;
    public final ResetPasswordUseCase resetPasswordUseCase;
    public final UpdateProfileUseCase updateProfileUseCase;
    public final ChangePasswordUseCase changePasswordUseCase;
    public final DeleteAccountUseCase deleteAccountUseCase;
    public final CreateHomeUseCase createHomeUseCase;
    public final InviteMemberUseCase inviteMemberUseCase;

    public AppContainer(Context context, AppPreferences preferences) {
        Context appContext = context.getApplicationContext();
        this.appPreferences = preferences;
        this.networkMonitor = new NetworkMonitor(appContext);
        this.ioExecutor = Executors.newFixedThreadPool(4);
        this.database = AppDatabase.getInstance(appContext);

        FirebaseAuth firebaseAuth = FirebaseAuth.getInstance();
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
        FirebaseFirestoreSettings settings = new FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                .build();
        firestore.setFirestoreSettings(settings);
        FirebaseStorage storage = FirebaseStorage.getInstance();

        this.authDataSource = new FirebaseAuthDataSource(firebaseAuth);
        this.userDataSource = new FirestoreUserDataSource(firestore);
        this.storageDataSource = new FirebaseStorageDataSource(storage);
        this.homeDataSource = new FirestoreHomeDataSource(firestore);
        this.familyDataSource = new FirestoreFamilyDataSource(firestore);
        this.operationsDataSource = new FirestoreOperationsDataSource(firestore);

        this.userRepository = new UserRepository(
                appContext, userDataSource, storageDataSource,
                database.userDao(), database.syncQueueDao(), ioExecutor
        );
        this.authRepository = new AuthRepository(
                authDataSource, userRepository, preferences, database, ioExecutor
        );
        this.homeRepository = new HomeRepository(
                homeDataSource, storageDataSource, database.homeDao(), database.floorDao(),
                database.roomDao(), database.activityLogDao(), preferences, ioExecutor
        );
        this.familyRepository = new FamilyRepository(
                familyDataSource, homeRepository, database.memberDao(), database.invitationDao(), ioExecutor
        );
        this.assetRepository = new AssetRepository(
                operationsDataSource, storageDataSource, database.assetDao(), homeRepository, ioExecutor
        );
        this.electricityRepository = new ElectricityRepository(
                operationsDataSource, database.electricityDao(), ioExecutor
        );
        this.operationsRepository = new OperationsRepository(
                operationsDataSource, storageDataSource, database.operationsDao(), ioExecutor
        );

        this.loginUseCase = new LoginUseCase(authRepository);
        this.registerUseCase = new RegisterUseCase(authRepository);
        this.googleSignInUseCase = new GoogleSignInUseCase(authRepository);
        this.resetPasswordUseCase = new ResetPasswordUseCase(authRepository);
        this.updateProfileUseCase = new UpdateProfileUseCase(userRepository);
        this.changePasswordUseCase = new ChangePasswordUseCase(authRepository);
        this.deleteAccountUseCase = new DeleteAccountUseCase(authRepository);
        this.createHomeUseCase = new CreateHomeUseCase(homeRepository);
        this.inviteMemberUseCase = new InviteMemberUseCase(familyRepository);
    }
}
