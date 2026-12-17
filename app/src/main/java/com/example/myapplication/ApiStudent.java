
package com.example.myapplication;

public class ApiStudent {

    private String id;
    private String studentId;
    private String name;
    private String department;

    public ApiStudent(String studentId, String name,
                      String department) {

        this.studentId = studentId;
        this.name = name;
        this.department = department;
    }

    public String getId() {
        return id;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }
}
