package com.example.emergencyapp;

import android.content.Context;
import android.content.SharedPreferences;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {
    private static Retrofit retrofit = null;
    private static ApiService apiService = null;
    private static Context applicationContext = null;
    private static final String BASE_URL = "http://10.0.2.2:8000/";

    // Method to initialize the RetrofitClient with application context
    public static void initialize(Context context) {
        applicationContext = context.getApplicationContext();
    }

    public static Context getContext() {
        return applicationContext;
    }

    public static ApiService getApiService() {
        if (apiService == null) { // Check if apiService is already created
            if (applicationContext == null) {
                throw new IllegalStateException("RetrofitClient not initialized. Call initialize(Context) first.");
            }

            // Create a logging interceptor
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

            // Create an authentication interceptor
            Interceptor authInterceptor = chain -> {
                Request.Builder builder = chain.request().newBuilder();
                SharedPreferences prefs = applicationContext.getSharedPreferences("prefs", Context.MODE_PRIVATE);
                String token = prefs.getString("jwt_token", null);

                if (token != null) {
                    builder.addHeader("Authorization", "Bearer " + token);
                }
                return chain.proceed(builder.build());
            };

            // Build OkHttpClient with both interceptors
            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(authInterceptor)
                    .addInterceptor(loggingInterceptor)
                    .build();

            // Build Retrofit instance
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(client)
                    .build();

            // Create ApiService instance
            apiService = retrofit.create(ApiService.class);
        }
        return apiService;
    }
}
