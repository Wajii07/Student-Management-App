package com.example.myapplication;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.DELETE;
import retrofit2.http.Path;
public interface ApiService {
    // GET - Retrieve all students
    @GET("students")
    Call<List<ApiStudent>> getStudents();
    // POST - Add a new student
    @POST("students")
    Call<ApiStudent> addStudent(
            @Body ApiStudent student
    );
    // PUT - Update an existing student
    @PUT("students/{id}")
    Call<ApiStudent> updateStudent(
            @Path("id") String id,
            @Body ApiStudent student
    );
    // DELETE - Delete a student
    @DELETE("students/{id}")
    Call<ApiStudent> deleteStudent(
            @Path("id") String id
    );
}