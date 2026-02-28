package com.example.emergencyapp;

import java.util.Map;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Multipart;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;

public interface ApiService {
    @POST("api/auth/register/")
    Call<Map<String, Object>> register(@Body Map<String, Object> data);

    @POST("api/auth/login/")
    Call<Map<String, Object>> login(@Body Map<String, Object> data);

    @POST("api/alerts/")
    Call<Map<String, Object>> createAlert(@Body Map<String, Object> data);

    @GET("api/alerts/")
    Call<java.util.List<Map<String, Object>>> getAlerts();

    @GET("api/profiles/me/")
    Call<Map<String, Object>> getProfile();

    @Multipart
    @POST("api/documents/")
    Call<Void> uploadDocument(
            @Part MultipartBody.Part file,
            @Part("name") RequestBody name,
            @Part("user") RequestBody userId);

    @PATCH("api/profiles/{id}/")
    Call<Map<String, Object>> updateProfile(@Path("id") int id, @Body Map<String, Object> data);
}
