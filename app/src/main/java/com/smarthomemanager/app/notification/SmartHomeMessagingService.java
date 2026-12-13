package com.smarthomemanager.app.notification;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.smarthomemanager.app.R;
import com.smarthomemanager.app.data.local.AppDatabase;
import com.smarthomemanager.app.data.local.entity.NotificationEntity;
import com.smarthomemanager.app.data.remote.FirestoreOperationsDataSource;
import com.smarthomemanager.app.presentation.main.MainActivity;

import java.util.UUID;

public class SmartHomeMessagingService extends FirebaseMessagingService {

    public static final String CHANNEL_ID = "smart_home_alerts";

    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            new FirestoreOperationsDataSource(FirebaseFirestore.getInstance())
                    .registerFcmToken(user.getUid(), "android_primary", token);
        }
    }

    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
        String title = remoteMessage.getNotification() != null && remoteMessage.getNotification().getTitle() != null
                ? remoteMessage.getNotification().getTitle()
                : "Smart Home Alert";
        String body = remoteMessage.getNotification() != null && remoteMessage.getNotification().getBody() != null
                ? remoteMessage.getNotification().getBody()
                : "You have a new household notification.";
        String homeId = remoteMessage.getData().getOrDefault("homeId", "");
        String type = remoteMessage.getData().getOrDefault("type", "GENERAL");
        String entityId = remoteMessage.getData().get("entityId");
        String notifId = remoteMessage.getData().getOrDefault("eventId", UUID.randomUUID().toString());

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        String uid = user != null ? user.getUid() : "";

        AppDatabase.getInstance(getApplicationContext()).operationsDao().upsertNotification(
                new NotificationEntity(notifId, homeId, title, body, type, entityId, uid,
                        false, System.currentTimeMillis(), System.currentTimeMillis())
        );

        showLocalNotification(notifId.hashCode(), title, body);
    }

    private void showLocalNotification(int id, String title, String body) {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (nm == null) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID, "Household Reminders", NotificationManager.IMPORTANCE_HIGH);
            nm.createNotificationChannel(ch);
        }
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(
                this, id, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_app_logo)
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .setContentIntent(pi);
        nm.notify(id, builder.build());
    }
}
