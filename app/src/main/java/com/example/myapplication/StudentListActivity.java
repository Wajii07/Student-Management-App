
package com.example.myapplication;

import android.os.Bundle;
import android.content.Intent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import android.widget.ProgressBar;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;

public class StudentListActivity extends AppCompatActivity {

    RecyclerView recyclerViewStudents;
    TabLayout studentTabs;
    DrawerLayout drawerLayout;
    NavigationView navigationView;
    Toolbar studentToolbar;

    ArrayList<Student> studentList;
    StudentAdapter studentAdapter;
    DatabaseHelper databaseHelper;

    private AlertDialog loadingDialog;
    private boolean syncInProgress = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_list);

        // Connect XML views with Java
        recyclerViewStudents = findViewById(R.id.recyclerViewStudents);
        studentTabs = findViewById(R.id.studentTabs);
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        studentToolbar = findViewById(R.id.studentToolbar);

        // Setup Toolbar
        setSupportActionBar(studentToolbar);

        studentToolbar.setNavigationIcon(
                android.R.drawable.ic_menu_sort_by_size
        );

        studentToolbar.setNavigationOnClickListener(v -> {
            drawerLayout.openDrawer(GravityCompat.START);
        });

        // Initialize SQLite Database
        databaseHelper = new DatabaseHelper(this);

        // Retrieve student records from SQLite
        studentList = databaseHelper.getAllStudents();

        // Setup RecyclerView and Custom Adapter
        studentAdapter = new StudentAdapter(
                new ArrayList<>(studentList)
        );

        recyclerViewStudents.setAdapter(studentAdapter);

        // Tab Navigation
        studentTabs.addOnTabSelectedListener(
                new TabLayout.OnTabSelectedListener() {

                    @Override
                    public void onTabSelected(TabLayout.Tab tab) {
                        filterStudentsByTab(tab.getPosition());
                    }

                    @Override
                    public void onTabUnselected(TabLayout.Tab tab) {
                    }

                    @Override
                    public void onTabReselected(TabLayout.Tab tab) {
                    }
                });

        // Navigation Drawer
        navigationView.setNavigationItemSelectedListener(item -> {

            int id = item.getItemId();

            drawerLayout.closeDrawers();

            if (id == R.id.navDashboard) {

                finish();

            } else if (id == R.id.navStudents) {

                drawerLayout.closeDrawers();

            } else if (id == R.id.navProfile) {

                startActivity(new Intent(
                        StudentListActivity.this,
                        ProfileActivity.class
                ));

            } else if (id == R.id.navLogout) {

                logoutUser();

            } else {

                return false;
            }

            return true;
        });
    }

    // Filter students according to selected tab
    private void filterStudentsByTab(int position) {

        ArrayList<Student> filteredList = new ArrayList<>();

        for (Student student : studentList) {

            if (position == 0) {

                filteredList.add(student);

            } else if (position == 1 &&
                    student.getDepartment().equalsIgnoreCase(
                            "Artificial Intelligence")) {

                filteredList.add(student);

            } else if (position == 2 &&
                    student.getDepartment().equalsIgnoreCase(
                            "Computer Science")) {

                filteredList.add(student);
            }
        }

        studentAdapter.filterStudents(filteredList);
    }

    // Refresh student records from SQLite
    public void refreshStudents() {

        studentList = databaseHelper.getAllStudents();

        int selectedTab = studentTabs.getSelectedTabPosition();

        if (selectedTab < 0) {
            selectedTab = 0;
        }

        filterStudentsByTab(selectedTab);
    }

    // Create Options Menu
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        getMenuInflater().inflate(R.menu.student_menu, menu);

        return true;
    }

    // Handle Options Menu selections
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();

        if (id == R.id.menuAddStudent) {

            showAddStudentDialog();
            return true;

        } else if (id == R.id.menuSyncCloud) {

            syncToCloud();
            return true;

        } else if (id == R.id.menuDashboard) {

            finish();
            return true;

        } else if (id == R.id.menuProfile) {

            startActivity(new Intent(
                    StudentListActivity.this,
                    ProfileActivity.class
            ));

            return true;

        } else if (id == R.id.menuLogout) {

            logoutUser();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // Clear saved session and logout
    private void logoutUser() {

        SessionManager sessionManager =
                new SessionManager(StudentListActivity.this);

        sessionManager.logout();

        Intent intent = new Intent(
                StudentListActivity.this,
                LoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    // CREATE - Add new student to SQLite
    private void showAddStudentDialog() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        int padding = (int) (20 *
                getResources().getDisplayMetrics().density);

        layout.setPadding(padding, padding, padding, padding);

        // Student name input
        EditText nameInput = new EditText(this);
        nameInput.setHint("Student Name");

        // Student ID input
        EditText idInput = new EditText(this);
        idInput.setHint("Student ID");

        // Department input
        EditText departmentInput = new EditText(this);
        departmentInput.setHint("Department");

        layout.addView(nameInput);
        layout.addView(idInput);
        layout.addView(departmentInput);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Add New Student")
                .setView(layout)
                .setPositiveButton("Add", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String name =
                                nameInput.getText().toString().trim();

                        String id =
                                idInput.getText().toString().trim();

                        String department =
                                departmentInput.getText().toString().trim();

                        // Input validation
                        if (name.isEmpty()) {
                            nameInput.setError("Enter student name");
                            return;
                        }

                        if (id.isEmpty()) {
                            idInput.setError("Enter student ID");
                            return;
                        }

                        if (department.isEmpty()) {
                            departmentInput.setError("Enter department");
                            return;
                        }

                        // Create new student object
                        Student student = new Student(
                                name, id, department
                        );

                        // Insert student into SQLite
                        boolean inserted =
                                databaseHelper.insertStudent(student);

                        if (inserted) {

                            refreshStudents();

                            Toast.makeText(
                                    StudentListActivity.this,
                                    "Student added successfully",
                                    Toast.LENGTH_SHORT
                            ).show();

                            dialog.dismiss();

                        } else {

                            Toast.makeText(
                                    StudentListActivity.this,
                                    "Unable to add student. ID may already exist.",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    });
        });

        dialog.show();
    }

    // Synchronize SQLite records with MockAPI
    private void syncToCloud() {

        if (syncInProgress) {

            Toast.makeText(
                    this,
                    "Synchronization is already running",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Confirm synchronization
        new AlertDialog.Builder(this)
                .setTitle("Sync to Cloud")
                .setMessage(
                        "Upload local student records to MockAPI? "
                                + "Online records missing from SQLite "
                                + "will be deleted. Use fictional student data only."
                )
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Sync", (dialog, which) -> {

                    syncInProgress = true;

                    // Create loading indicator
                    ProgressBar progressBar =
                            new ProgressBar(this);

                    LinearLayout layout =
                            new LinearLayout(this);

                    layout.setGravity(Gravity.CENTER);

                    int padding = (int) (24 *
                            getResources()
                                    .getDisplayMetrics().density);

                    layout.setPadding(
                            padding,
                            padding,
                            padding,
                            padding
                    );

                    layout.addView(progressBar);

                    // Display loading dialog
                    loadingDialog =
                            new AlertDialog.Builder(this)
                                    .setTitle("Synchronizing...")
                                    .setMessage("Please wait")
                                    .setView(layout)
                                    .setCancelable(false)
                                    .create();

                    loadingDialog.show();

                    // Separate database helper for background sync
                    DatabaseHelper syncDatabase =
                            new DatabaseHelper(
                                    getApplicationContext()
                            );

                    SyncManager syncManager =
                            new SyncManager(syncDatabase);

                    // Start synchronization
                    syncManager.syncStudents(
                            new SyncManager.SyncCallback() {

                                @Override
                                public void onSuccess(String message) {

                                    syncDatabase.close();
                                    syncInProgress = false;

                                    if (isFinishing() || isDestroyed()) {
                                        return;
                                    }

                                    dismissLoadingDialog();

                                    new AlertDialog.Builder(
                                            StudentListActivity.this)
                                            .setTitle("Sync Successful")
                                            .setMessage(message)
                                            .setPositiveButton("OK", null)
                                            .show();
                                }

                                @Override
                                public void onError(String message) {

                                    syncDatabase.close();
                                    syncInProgress = false;

                                    if (isFinishing() || isDestroyed()) {
                                        return;
                                    }

                                    dismissLoadingDialog();

                                    new AlertDialog.Builder(
                                            StudentListActivity.this)
                                            .setTitle("Sync Failed")
                                            .setMessage(message)
                                            .setPositiveButton("OK", null)
                                            .show();
                                }
                            });
                })
                .show();
    }

    // Close synchronization loading dialog
    private void dismissLoadingDialog() {

        if (loadingDialog != null) {

            if (loadingDialog.isShowing()) {
                loadingDialog.dismiss();
            }

            loadingDialog = null;
        }
    }

    // Release resources when Activity is destroyed
    @Override
    protected void onDestroy() {

        dismissLoadingDialog();

        if (databaseHelper != null) {
            databaseHelper.close();
        }

        super.onDestroy();
    }
}
