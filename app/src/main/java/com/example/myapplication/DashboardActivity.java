
package com.example.myapplication;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

public class DashboardActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Connect dashboard cards with Java
        TextView attendance = findViewById(R.id.attendanceCard);
        TextView courses = findViewById(R.id.coursesCard);
        TextView marks = findViewById(R.id.marksCard);
        TextView timetable = findViewById(R.id.timetableCard);
        TextView assignments = findViewById(R.id.assignmentsCard);
        TextView profile = findViewById(R.id.profileCard);
        TextView studentsCard = findViewById(R.id.studentsCard);
        TextView browserCard = findViewById(R.id.browserCard);
        TextView mapCard = findViewById(R.id.mapCard);
        TextView notificationCard = findViewById(R.id.notificationCard);
        TextView ocrCard = findViewById(R.id.ocrCard);

        // Manage Students
        studentsCard.setOnClickListener(v -> {

            Intent intent = new Intent(
                    DashboardActivity.this,
                    StudentListActivity.class
            );

            startActivity(intent);
        });

        // Mini Browser
        browserCard.setOnClickListener(v -> {

            Intent intent = new Intent(
                    DashboardActivity.this,
                    BrowserActivity.class
            );

            startActivity(intent);
        });

        // Campus Map
        mapCard.setOnClickListener(v -> {

            Intent intent = new Intent(
                    DashboardActivity.this,
                    MapActivity.class
            );

            startActivity(intent);
        });

        // Academic Alerts and Notifications
        notificationCard.setOnClickListener(v -> {

            Intent intent = new Intent(
                    DashboardActivity.this,
                    NotificationActivity.class
            );

            startActivity(intent);
        });

        // AI Text Scanner
        ocrCard.setOnClickListener(v -> {

            Intent intent = new Intent(
                    DashboardActivity.this,
                    OCRActivity.class
            );

            startActivity(intent);
        });

        // Profile
        profile.setOnClickListener(v -> {

            Intent intent = new Intent(
                    DashboardActivity.this,
                    ProfileActivity.class
            );

            startActivity(intent);
        });

        // Common listener for academic modules
        View.OnClickListener moduleListener = v -> {

            String moduleName = ((TextView) v)
                    .getText()
                    .toString();

            String[] parts = moduleName.split("\n");

            moduleName = parts[parts.length - 1];

            Intent intent = new Intent(
                    DashboardActivity.this,
                    ModuleActivity.class
            );

            intent.putExtra("module", moduleName);

            startActivity(intent);
        };

        // Assign listeners to academic cards
        attendance.setOnClickListener(moduleListener);
        courses.setOnClickListener(moduleListener);
        marks.setOnClickListener(moduleListener);
        timetable.setOnClickListener(moduleListener);
        assignments.setOnClickListener(moduleListener);
    }
}
