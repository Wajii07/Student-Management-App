package com.example.myapplication;
import android.os.Handler;
import android.os.Looper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import retrofit2.Response;
public class SyncManager {
    private final DatabaseHelper databaseHelper;
    private final ApiService apiService;
    private static final ExecutorService executor =
            Executors.newSingleThreadExecutor();
    private final Handler mainHandler =
            new Handler(Looper.getMainLooper());
    public SyncManager(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
        this.apiService = RetrofitClient.getApiService();
    }
    public interface SyncCallback {
        void onSuccess(String message);
        void onError(String message);
    }
    public void syncStudents(SyncCallback callback) {
        executor.execute(() -> {
            try {
                // Retrieve local SQLite records
                ArrayList<Student> localStudents =
                        databaseHelper.getAllStudents();
                // GET - Retrieve online records
                Response<List<ApiStudent>> response =
                        apiService.getStudents().execute();
                if (!response.isSuccessful()
                        || response.body() == null) {
                    throw new Exception(
                            "Unable to retrieve online records: "
                                    + response.code()
                    );
                }
                List<ApiStudent> onlineStudents =
                        response.body();
                Map<String, ApiStudent> onlineMap =
                        new HashMap<>();
                Set<String> localIds = new HashSet<>();
                int added = 0;
                int updated = 0;
                int deleted = 0;
                // Map online records using studentId
                for (ApiStudent student : onlineStudents) {
                    if (student.getStudentId() == null
                            || onlineMap.containsKey(
                            student.getStudentId())) {
                        throw new Exception(
                                "Invalid or duplicate online student ID"
                        );
                    }
                    onlineMap.put(
                            student.getStudentId(),
                            student
                    );
                }

                // Upload local records
                for (Student student : localStudents) {

                    localIds.add(student.getStudentId());

                    ApiStudent apiStudent = new ApiStudent(
                            student.getStudentId(),
                            student.getName(),
                            student.getDepartment()
                    );

                    ApiStudent existingStudent =
                            onlineMap.get(student.getStudentId());

                    if (existingStudent == null) {

                        // POST - Add missing student
                        Response<ApiStudent> addResponse =
                                apiService.addStudent(apiStudent)
                                        .execute();

                        if (!addResponse.isSuccessful()) {

                            throw new Exception(
                                    "Upload failed: "
                                            + addResponse.code()
                            );
                        }

                        added++;

                    } else if (
                            !student.getName().equals(
                                    existingStudent.getName())
                                    ||
                                    !student.getDepartment().equals(
                                            existingStudent.getDepartment())) {

                        // PUT - Update modified student
                        Response<ApiStudent> updateResponse =
                                apiService.updateStudent(
                                        existingStudent.getId(),
                                        apiStudent
                                ).execute();

                        if (!updateResponse.isSuccessful()) {

                            throw new Exception(
                                    "Update failed: "
                                            + updateResponse.code()
                            );
                        }

                        updated++;
                    }
                }

                // DELETE - Remove records missing locally
                for (ApiStudent onlineStudent : onlineStudents) {

                    if (!localIds.contains(
                            onlineStudent.getStudentId())) {

                        Response<ApiStudent> deleteResponse =
                                apiService.deleteStudent(
                                        onlineStudent.getId()
                                ).execute();

                        if (!deleteResponse.isSuccessful()) {

                            throw new Exception(
                                    "Deletion failed: "
                                            + deleteResponse.code()
                            );
                        }

                        deleted++;
                    }
                }

                String message =
                        "Synchronization successful!"
                                + "\nAdded: " + added
                                + "\nUpdated: " + updated
                                + "\nDeleted: " + deleted;

                mainHandler.post(() ->
                        callback.onSuccess(message));

            } catch (Exception e) {

                mainHandler.post(() ->
                        callback.onError(
                                "Sync failed: " + e.getMessage()
                        ));
            }
        });
    }
}
