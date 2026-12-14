package com.example.citizencomplainmanagementsystembyandroid.network;

import com.example.citizencomplainmanagementsystembyandroid.model.*;
import java.util.List;
import java.util.Map;
import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {

    // Auth
    @POST("api/auth/login")
    Call<AuthResponse> login(@Body LoginRequest request);

    @POST("api/auth/register")
    Call<AuthResponse> register(@Body RegisterRequest request);

    @GET("api/auth/me")
    Call<User> getMe();

    // Categories
    @GET("api/categories")
    Call<List<Category>> getCategories();

    // Citizen Complaints
    @GET("api/complaints/mine")
    Call<List<Complaint>> getMyComplaints();

    @POST("api/complaints")
    Call<Complaint> createComplaint(@Body CreateComplaintRequest request);

    @GET("api/complaints/{id}")
    Call<Complaint> getComplaintDetail(@Path("id") String complaintId);

    @POST("api/complaints/{id}/followup")
    Call<ComplaintUpdate> addFollowUp(@Path("id") String complaintId, @Body Map<String, String> body);

    @Multipart
    @POST("api/complaints/{id}/evidence")
    Call<Evidence> uploadEvidence(@Path("id") String complaintId, @Part MultipartBody.Part file);

    // Staff / Officer APIs
    @GET("api/staff/intake")
    Call<List<Complaint>> getIntakeQueue();

    @PATCH("api/complaints/{id}/intake")
    Call<Complaint> reviewIntake(@Path("id") String complaintId, @Body Map<String, Object> body);

    @GET("api/staff/cases")
    Call<List<Complaint>> getStaffCases();

    @POST("api/complaints/{id}/assignments")
    Call<Assignment> assignCase(@Path("id") String complaintId, @Body Map<String, String> body);

    @POST("api/complaints/{id}/updates")
    Call<ComplaintUpdate> addCaseUpdate(@Path("id") String complaintId, @Body Map<String, Object> body);

    @PATCH("api/complaints/{id}/status")
    Call<Complaint> updateStatus(@Path("id") String complaintId, @Body Map<String, String> body);

    // Feedback
    @POST("api/complaints/{id}/feedback")
    Call<Feedback> submitFeedback(@Path("id") String complaintId, @Body Feedback feedback);

    // Notifications
    @GET("api/notifications")
    Call<List<NotificationItem>> getNotifications();

    @POST("api/notifications/{id}/read")
    Call<Map<String, Boolean>> markNotificationRead(@Path("id") String notificationId);

    // Dashboard Stats
    @GET("api/dashboard/stats")
    Call<DashboardStats> getDashboardStats();

    @GET("api/dashboard/overdue")
    Call<List<Complaint>> getOverdueCases();
}
