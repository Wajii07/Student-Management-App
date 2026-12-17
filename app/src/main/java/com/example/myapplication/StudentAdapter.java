
package com.example.myapplication;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class StudentAdapter extends
        RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    private ArrayList<Student> studentList;
    private StudentListActivity activity;

    public StudentAdapter(ArrayList<Student> studentList) {
        this.studentList = studentList;
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        activity = (StudentListActivity) parent.getContext();

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student, parent, false);

        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull StudentViewHolder holder, int position) {

        Student student = studentList.get(position);

        holder.txtStudentName.setText(student.getName());
        holder.txtStudentId.setText(student.getStudentId());
        holder.txtDepartment.setText(student.getDepartment());

        // Popup Menu - Three dots
        holder.btnStudentMenu.setOnClickListener(v -> {

            int currentPosition = holder.getBindingAdapterPosition();

            if (currentPosition == RecyclerView.NO_POSITION) {
                return;
            }

            Student selectedStudent = studentList.get(currentPosition);

            PopupMenu popupMenu = new PopupMenu(
                    v.getContext(), holder.btnStudentMenu);

            popupMenu.getMenu().add("Edit Student");
            popupMenu.getMenu().add("Delete Student");
            popupMenu.getMenu().add("View Details");

            popupMenu.setOnMenuItemClickListener(item -> {

                String action = item.getTitle().toString();

                switch (action) {

                    case "Edit Student":
                        editStudent(selectedStudent);
                        return true;

                    case "Delete Student":
                        deleteStudent(selectedStudent);
                        return true;

                    case "View Details":
                        viewStudentDetails(selectedStudent);
                        return true;
                }

                return false;
            });

            popupMenu.show();
        });

        // Native Context Menu - Long press
        holder.itemView.setOnCreateContextMenuListener(
                (menu, v, menuInfo) -> {

                    int currentPosition = holder.getBindingAdapterPosition();

                    if (currentPosition == RecyclerView.NO_POSITION) {
                        return;
                    }

                    Student selectedStudent = studentList.get(currentPosition);

                    menu.setHeaderTitle("Student Actions");

                    menu.add("Edit Student")
                            .setOnMenuItemClickListener(item -> {
                                editStudent(selectedStudent);
                                return true;
                            });

                    menu.add("Delete Student")
                            .setOnMenuItemClickListener(item -> {
                                deleteStudent(selectedStudent);
                                return true;
                            });

                    menu.add("View Details")
                            .setOnMenuItemClickListener(item -> {
                                viewStudentDetails(selectedStudent);
                                return true;
                            });
                });

        holder.itemView.setLongClickable(true);
    }

    // UPDATE - Edit student in SQLite
    private void editStudent(Student student) {

        Context context = activity;

        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);

        int padding = (int) (20 *
                context.getResources().getDisplayMetrics().density);

        layout.setPadding(padding, padding, padding, padding);

        EditText nameInput = new EditText(context);
        nameInput.setHint("Student Name");
        nameInput.setText(student.getName());

        EditText departmentInput = new EditText(context);
        departmentInput.setHint("Department");
        departmentInput.setText(student.getDepartment());

        layout.addView(nameInput);
        layout.addView(departmentInput);

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle("Edit Student")
                .setView(layout)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String newName =
                                nameInput.getText().toString().trim();

                        String newDepartment =
                                departmentInput.getText().toString().trim();

                        if (newName.isEmpty()) {
                            nameInput.setError("Enter student name");
                            return;
                        }

                        if (newDepartment.isEmpty()) {
                            departmentInput.setError("Enter department");
                            return;
                        }

                        Student updatedStudent = new Student(
                                newName,
                                student.getStudentId(),
                                newDepartment
                        );

                        boolean updated = activity.databaseHelper
                                .updateStudent(updatedStudent);

                        if (updated) {

                            activity.refreshStudents();

                            Toast.makeText(context,
                                    "Student updated successfully",
                                    Toast.LENGTH_SHORT).show();

                            dialog.dismiss();

                        } else {

                            Toast.makeText(context,
                                    "Update failed",
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        dialog.show();
    }

    // DELETE - Permanently remove student from SQLite
    private void deleteStudent(Student student) {

        new AlertDialog.Builder(activity)
                .setTitle("Delete Student")
                .setMessage("Are you sure you want to delete "
                        + student.getName() + "?")

                .setPositiveButton("Delete", (dialog, which) -> {

                    boolean deleted = activity.databaseHelper
                            .deleteStudent(student.getStudentId());

                    if (deleted) {

                        activity.refreshStudents();

                        Toast.makeText(activity,
                                "Student deleted successfully",
                                Toast.LENGTH_SHORT).show();

                    } else {

                        Toast.makeText(activity,
                                "Deletion failed",
                                Toast.LENGTH_SHORT).show();
                    }
                })

                .setNegativeButton("Cancel", null)
                .show();
    }

    // Display complete student information
    private void viewStudentDetails(Student student) {

        new AlertDialog.Builder(activity)
                .setTitle("Student Details")
                .setMessage(
                        "Name: " + student.getName() +
                                "\n\nStudent ID: " + student.getStudentId() +
                                "\n\nDepartment: " + student.getDepartment()
                )
                .setPositiveButton("OK", null)
                .show();
    }

    // Update displayed records
    public void filterStudents(ArrayList<Student> filteredList) {

        studentList.clear();
        studentList.addAll(filteredList);

        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    public static class StudentViewHolder
            extends RecyclerView.ViewHolder {

        TextView txtStudentName;
        TextView txtStudentId;
        TextView txtDepartment;
        TextView btnStudentMenu;

        public StudentViewHolder(@NonNull View itemView) {

            super(itemView);

            txtStudentName =
                    itemView.findViewById(R.id.txtStudentName);

            txtStudentId =
                    itemView.findViewById(R.id.txtStudentId);

            txtDepartment =
                    itemView.findViewById(R.id.txtDepartment);

            btnStudentMenu =
                    itemView.findViewById(R.id.btnStudentMenu);
        }
    }
}
