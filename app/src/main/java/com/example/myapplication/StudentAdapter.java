package com.example.myapplication;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.PopupMenu;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {
    private ArrayList<Student> studentList;
    public StudentAdapter(ArrayList<Student> studentList) {
        this.studentList = studentList;
    }
    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student, parent, false);
        return new StudentViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student student = studentList.get(position);
        holder.txtStudentName.setText(student.getName());
        holder.txtStudentId.setText(student.getStudentId());
        holder.txtDepartment.setText(student.getDepartment());
        // POPUP MENU - Three dots click
        holder.btnStudentMenu.setOnClickListener(v -> {
            PopupMenu popupMenu = new PopupMenu(v.getContext(), holder.btnStudentMenu);
            popupMenu.getMenu().add("Edit Student");
            popupMenu.getMenu().add("Delete Student");
            popupMenu.getMenu().add("View Details");

            popupMenu.setOnMenuItemClickListener(item -> {

                int currentPosition = holder.getBindingAdapterPosition();

                if (currentPosition == RecyclerView.NO_POSITION) {
                    return false;
                }

                if (item.getTitle().equals("Edit Student")) {

                    Toast.makeText(v.getContext(),
                            "Edit Student Selected",
                            Toast.LENGTH_SHORT).show();

                } else if (item.getTitle().equals("Delete Student")) {

                    studentList.remove(currentPosition);
                    notifyItemRemoved(currentPosition);

                    Toast.makeText(v.getContext(),
                            "Student Deleted",
                            Toast.LENGTH_SHORT).show();

                } else if (item.getTitle().equals("View Details")) {

                    Student selectedStudent = studentList.get(currentPosition);

                    Toast.makeText(v.getContext(),
                            selectedStudent.getName() + "\n" +
                                    selectedStudent.getStudentId() + "\n" +
                                    selectedStudent.getDepartment(),
                            Toast.LENGTH_LONG).show();
                }

                return true;
            });

            popupMenu.show();
        });

        // CONTEXT MENU - Long press on student
        holder.itemView.setOnLongClickListener(v -> {

            int currentPosition = holder.getBindingAdapterPosition();

            if (currentPosition == RecyclerView.NO_POSITION) {
                return true;
            }

            PopupMenu contextMenu = new PopupMenu(v.getContext(), v);

            contextMenu.getMenu().add("Edit Student");
            contextMenu.getMenu().add("Delete Student");
            contextMenu.getMenu().add("View Details");

            contextMenu.setOnMenuItemClickListener(item -> {

                int selectedPosition = holder.getBindingAdapterPosition();

                if (selectedPosition == RecyclerView.NO_POSITION) {
                    return false;
                }

                if (item.getTitle().equals("Edit Student")) {

                    Toast.makeText(v.getContext(),
                            "Edit Student Selected",
                            Toast.LENGTH_SHORT).show();

                } else if (item.getTitle().equals("Delete Student")) {

                    studentList.remove(selectedPosition);
                    notifyItemRemoved(selectedPosition);

                    Toast.makeText(v.getContext(),
                            "Student Deleted",
                            Toast.LENGTH_SHORT).show();

                } else if (item.getTitle().equals("View Details")) {

                    Student selectedStudent = studentList.get(selectedPosition);

                    Toast.makeText(v.getContext(),
                            selectedStudent.getName() + "\n" +
                                    selectedStudent.getStudentId() + "\n" +
                                    selectedStudent.getDepartment(),
                            Toast.LENGTH_LONG).show();
                }

                return true;
            });

            contextMenu.show();

            return true;
        });
    }

    public void filterStudents(ArrayList<Student> filteredList) {
        studentList.clear();
        studentList.addAll(filteredList);
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    public static class StudentViewHolder extends RecyclerView.ViewHolder {

        TextView txtStudentName, txtStudentId, txtDepartment, btnStudentMenu;

        public StudentViewHolder(@NonNull View itemView) {
            super(itemView);

            txtStudentName = itemView.findViewById(R.id.txtStudentName);
            txtStudentId = itemView.findViewById(R.id.txtStudentId);
            txtDepartment = itemView.findViewById(R.id.txtDepartment);
            btnStudentMenu = itemView.findViewById(R.id.btnStudentMenu);
        }
    }
}
