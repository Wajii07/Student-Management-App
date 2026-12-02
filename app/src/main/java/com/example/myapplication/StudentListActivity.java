package com.example.myapplication;
import android.os.Bundle;
import android.content.Intent;
import android.view.Menu;
import android.view.MenuItem;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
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
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_list);
        recyclerViewStudents = findViewById(R.id.recyclerViewStudents);
        studentTabs = findViewById(R.id.studentTabs);
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        studentToolbar = findViewById(R.id.studentToolbar);
        setSupportActionBar(studentToolbar);
        studentToolbar.setNavigationIcon(android.R.drawable.ic_menu_sort_by_size);
        studentToolbar.setNavigationOnClickListener(v -> {
            drawerLayout.openDrawer(android.view.Gravity.START);
        });
        studentList = new ArrayList<>();
        studentList.add(new Student("Ali Ahmed", "STU-101", "Artificial Intelligence"));
        studentList.add(new Student("Sara Khan", "STU-102", "Computer Science"));
        studentList.add(new Student("Usman Ali", "STU-103", "Software Engineering"));
        studentList.add(new Student("Ayesha Malik", "STU-104", "Data Science"));
        studentList.add(new Student("Hamza Raza", "STU-105", "Artificial Intelligence"));
        studentAdapter = new StudentAdapter(new ArrayList<>(studentList));
        recyclerViewStudents.setAdapter(studentAdapter);
        studentTabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                int position = tab.getPosition();
                ArrayList<Student> filteredList = new ArrayList<>();
                for (Student student : studentList) {
                    if (position == 0) {
                        filteredList.add(student);
                    } else if (position == 1 &&
                            student.getDepartment().equals("Artificial Intelligence")) {
                        filteredList.add(student);
                    } else if (position == 2 &&
                            student.getDepartment().equals("Computer Science")) {
                        filteredList.add(student);
                    }
                }
                studentAdapter.filterStudents(filteredList);
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        navigationView.setNavigationItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.navDashboard) {
                finish();

            } else if (id == R.id.navStudents) {
                drawerLayout.closeDrawers();

            } else if (id == R.id.navProfile) {
                startActivity(new Intent(
                        StudentListActivity.this, ProfileActivity.class));

            } else if (id == R.id.navLogout) {
                Intent intent = new Intent(
                        StudentListActivity.this, LoginActivity.class);

                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK);

                startActivity(intent);
            }

            drawerLayout.closeDrawers();
            return true;
        });
    }

    // Options Menu
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.student_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();

        if (id == R.id.menuDashboard) {
            finish();
            return true;

        } else if (id == R.id.menuProfile) {
            startActivity(new Intent(
                    StudentListActivity.this, ProfileActivity.class));
            return true;

        } else if (id == R.id.menuLogout) {
            Intent intent = new Intent(
                    StudentListActivity.this, LoginActivity.class);

            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}