
package com.example.myapplication;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

public class NotificationActivity extends AppCompatActivity {

    private EditText notificationTitleInput;
    private EditText notificationMessageInput;

    private String pendingTitle;
    private String pendingMessage;

    // Handle notification permission result
    private final ActivityResultLauncher<String>
            permissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {

                if (isGranted) {

                    if (pendingTitle != null &&
                            pendingMessage != null) {

                        displayNotification(
                                pendingTitle,
                                pendingMessage
                        );
                    }

                } else {

                    Toast.makeText(
                            this,
                            "Notification permission denied",
                            Toast.LENGTH_LONG
                    ).show();
                }

                pendingTitle = null;
                pendingMessage = null;
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        // Restore pending notification after recreation
        if (savedInstanceState != null) {

            pendingTitle =
                    savedInstanceState.getString("pendingTitle");

            pendingMessage =
                    savedInstanceState.getString("pendingMessage");
        }

        // Initialize notification channel
        NotificationHelper.createNotificationChannel(this);

        // Connect XML views with Java
        Button assignmentButton =
                findViewById(R.id.assignmentAlertButton);

        Button examButton =
                findViewById(R.id.examAlertButton);

        Button attendanceButton =
                findViewById(R.id.attendanceAlertButton);

        Button sendButton =
                findViewById(R.id.sendNotificationButton);

        notificationTitleInput =
                findViewById(R.id.notificationTitleInput);

        notificationMessageInput =
                findViewById(R.id.notificationMessageInput);

        // Assignment reminder
        assignmentButton.setOnClickListener(v -> {

            sendAlert(
                    "Assignment Reminder",
                    "Your Mobile Application Development assignment is due tomorrow."
            );
        });

        // Exam reminder
        examButton.setOnClickListener(v -> {

            sendAlert(
                    "Exam Reminder",
                    "Your upcoming exam is tomorrow. Start preparing!"
            );
        });

        // Attendance alert
        attendanceButton.setOnClickListener(v -> {

            sendAlert(
                    "Attendance Alert",
                    "Please check your attendance and attend your upcoming classes."
            );
        });

        // Custom notification
        sendButton.setOnClickListener(v -> {

            String title = notificationTitleInput
                    .getText().toString().trim();

            String message = notificationMessageInput
                    .getText().toString().trim();

            if (title.isEmpty()) {

                notificationTitleInput.setError(
                        "Enter notification title"
                );

                return;
            }

            if (message.isEmpty()) {

                notificationMessageInput.setError(
                        "Enter notification message"
                );

                return;
            }

            sendAlert(title, message);
        });
    }

    // Check runtime permission before sending notification
    private void sendAlert(String title, String message) {

        if (Build.VERSION.SDK_INT >=
                Build.VERSION_CODES.TIRAMISU) {

            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED) {

                pendingTitle = title;
                pendingMessage = message;

                permissionLauncher.launch(
                        Manifest.permission.POST_NOTIFICATIONS
                );

                return;
            }
        }

        displayNotification(title, message);
    }

    // Display system notification and in-app alert
    private void displayNotification(
            String title, String message) {

        boolean sent = NotificationHelper.showNotification(
                this,
                title,
                message
        );

        if (sent) {

            new AlertDialog.Builder(this)
                    .setTitle(title)
                    .setMessage(
                            message +
                                    "\n\nNotification sent successfully."
                    )
                    .setPositiveButton("OK", null)
                    .show();

        } else {

            new AlertDialog.Builder(this)
                    .setTitle("Notification Unavailable")
                    .setMessage(
                            "Please enable notifications for Student Hub in your device settings."
                    )
                    .setPositiveButton("OK", null)
                    .show();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {

        outState.putString("pendingTitle", pendingTitle);
        outState.putString("pendingMessage", pendingMessage);

        super.onSaveInstanceState(outState);
    }
}
