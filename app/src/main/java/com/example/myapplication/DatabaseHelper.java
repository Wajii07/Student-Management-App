package com.example.myapplication;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "StudentHub.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_STUDENTS = "students";
    private static final String COL_ID = "student_id";
    private static final String COL_NAME = "name";
    private static final String COL_DEPARTMENT = "department";
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
    // Create database table
    @Override
    public void onCreate(SQLiteDatabase db) {
        String query = "CREATE TABLE " + TABLE_STUDENTS + " (" +
                COL_ID + " TEXT PRIMARY KEY NOT NULL, " +
                COL_NAME + " TEXT NOT NULL, " +
                COL_DEPARTMENT + " TEXT NOT NULL)";

        db.execSQL(query);

        // Insert initial sample students
        insertInitialStudent(db, "STU-101",
                "Ali Ahmed", "Artificial Intelligence");

        insertInitialStudent(db, "STU-102",
                "Sara Khan", "Computer Science");

        insertInitialStudent(db, "STU-103",
                "Usman Ali", "Software Engineering");

        insertInitialStudent(db, "STU-104",
                "Ayesha Malik", "Data Science");

        insertInitialStudent(db, "STU-105",
                "Hamza Raza", "Artificial Intelligence");
    }

    // Insert initial sample records
    private void insertInitialStudent(SQLiteDatabase db,
                                      String id,
                                      String name,
                                      String department) {

        ContentValues values = new ContentValues();

        values.put(COL_ID, id);
        values.put(COL_NAME, name);
        values.put(COL_DEPARTMENT, department);

        db.insertOrThrow(TABLE_STUDENTS, null, values);
    }

    // Handle future database upgrades
    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion,
                          int newVersion) {

        // Add database migration code here
        // when the database version changes.
    }

    // CREATE - Insert new student
    public boolean insertStudent(Student student) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COL_ID, student.getStudentId());
        values.put(COL_NAME, student.getName());
        values.put(COL_DEPARTMENT, student.getDepartment());

        long result = db.insert(TABLE_STUDENTS, null, values);

        return result != -1;
    }

    // READ - Retrieve all students
    public ArrayList<Student> getAllStudents() {

        ArrayList<Student> students = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        try (Cursor cursor = db.query(
                TABLE_STUDENTS,
                null,
                null,
                null,
                null,
                null,
                COL_ID + " ASC")) {

            while (cursor.moveToNext()) {

                String id = cursor.getString(
                        cursor.getColumnIndexOrThrow(COL_ID));

                String name = cursor.getString(
                        cursor.getColumnIndexOrThrow(COL_NAME));

                String department = cursor.getString(
                        cursor.getColumnIndexOrThrow(COL_DEPARTMENT));

                students.add(new Student(name, id, department));
            }
        }

        return students;
    }

    // UPDATE - Modify existing student
    public boolean updateStudent(Student student) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COL_NAME, student.getName());
        values.put(COL_DEPARTMENT, student.getDepartment());

        int result = db.update(
                TABLE_STUDENTS,
                values,
                COL_ID + " = ?",
                new String[]{student.getStudentId()}
        );

        return result > 0;
    }

    // DELETE - Remove student
    public boolean deleteStudent(String studentId) {

        SQLiteDatabase db = getWritableDatabase();

        int result = db.delete(
                TABLE_STUDENTS,
                COL_ID + " = ?",
                new String[]{studentId}
        );

        return result > 0;
    }
}
