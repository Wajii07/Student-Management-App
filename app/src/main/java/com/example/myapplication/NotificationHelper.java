package com.example.myapplication;
import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import java.util.concurrent.atomic.AtomicInteger;
public class NotificationHelper {
    private static final String CHANNEL_ID =
            "student_hub_alerts";
    private static final String CHANNEL_NAME =
            "Academic Alerts";
    private static final AtomicInteger notificationId =
            new AtomicInteger((int) System.currentTimeMillis());
    // Create notification channel
    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel =
                    new NotificationChannel(
                            CHANNEL_ID,
                            CHANNEL_NAME,
                            NotificationManager.IMPORTANCE_HIGH
                    );

            channel.setDescription(
                    "Assignment, exam and attendance alerts"
            );

            NotificationManager manager =
                    context.getSystemService(
                            NotificationManager.class
                    );

            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    // Reusable notification function
    public static boolean showNotification(
            Context context,
            String title,
            String message) {

        createNotificationChannel(context);

        // Check whether notifications are enabled
        NotificationManagerCompat manager =
                NotificationManagerCompat.from(context);

        if (!manager.areNotificationsEnabled()) {
            return false;
        }

        // Check notification channel settings
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationManager systemManager =
                    context.getSystemService(
                            NotificationManager.class
                    );

            if (systemManager != null) {

                NotificationChannel channel =
                        systemManager.getNotificationChannel(
                                CHANNEL_ID
                        );

                if (channel != null &&
                        channel.getImportance() ==
                                NotificationManager.IMPORTANCE_NONE) {

                    return false;
                }
            }
        }

        // Open application when notification is tapped
        Intent intent = new Intent(
                context,
                SplashActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        // Generate unique notification ID
        int id = notificationId.incrementAndGet();

        PendingIntent pendingIntent =
                PendingIntent.getActivity(
                        context,
                        id,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT |
                                PendingIntent.FLAG_IMMUTABLE
                );

        // Build notification
        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(
                        context,
                        CHANNEL_ID
                )
                        .setSmallIcon(
                                android.R.drawable.ic_dialog_info
                        )
                        .setContentTitle(title)
                        .setContentText(message)
                        .setStyle(
                                new NotificationCompat.BigTextStyle()
                                        .bigText(message)
                        )
                        .setPriority(
                                NotificationCompat.PRIORITY_HIGH
                        )
                        .setContentIntent(pendingIntent)
                        .setAutoCancel(true);

        // Check runtime permission on Android 13 and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED) {

            return false;
        }

        // Display notification
        try {

            manager.notify(id, builder.build());

            return true;

        } catch (SecurityException e) {

            return false;
        }
    }
}
