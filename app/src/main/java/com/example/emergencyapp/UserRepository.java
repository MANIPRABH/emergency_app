package com.example.emergencyapp;

import android.net.Uri;
import java.util.HashMap;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserRepository {
    private final ApiService apiService;
    private static int currentUserId = -1; // Temporary storage for session

    public UserRepository() {
        this.apiService = RetrofitClient.getApiService();
        if (currentUserId == -1) {
            currentUserId = RetrofitClient.getContext()
                    .getSharedPreferences("prefs", android.content.Context.MODE_PRIVATE)
                    .getInt("user_id", -1);
        }
    }

    public void register(String username, String password, String email, String role, final OnAuthListener listener) {
        Map<String, Object> data = new HashMap<>();
        data.put("username", username);
        data.put("password", password);
        data.put("email", email);
        data.put("role", role);

        apiService.register(data).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Object userIdObj = response.body().get("user_id");
                    if (userIdObj instanceof Double) {
                        currentUserId = ((Double) userIdObj).intValue();
                    } else if (userIdObj instanceof Integer) {
                        currentUserId = (Integer) userIdObj;
                    }
                    listener.onSuccess("Registration successful");
                } else {
                    listener.onFailure("Registration failed");
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                listener.onFailure(t.getMessage());
            }
        });
    }

    public void login(String username, String password, final OnAuthListener listener) {
        Map<String, Object> data = new HashMap<>();
        data.put("username", username);
        data.put("password", password);

        apiService.login(data).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> body = response.body();

                    // Persistent storage for User ID and Token
                    android.content.SharedPreferences prefs = RetrofitClient.getContext().getSharedPreferences("prefs",
                            android.content.Context.MODE_PRIVATE);
                    android.content.SharedPreferences.Editor editor = prefs.edit();

                    if (body.containsKey("user_id")) {
                        Object userIdObj = body.get("user_id");
                        if (userIdObj instanceof Double) {
                            currentUserId = ((Double) userIdObj).intValue();
                        } else if (userIdObj instanceof Integer) {
                            currentUserId = (Integer) userIdObj;
                        }
                        editor.putInt("user_id", currentUserId);
                    }
                    if (body.containsKey("access")) {
                        editor.putString("jwt_token", (String) body.get("access"));
                    }
                    editor.apply();

                    listener.onSuccess("Login successful");
                } else {
                    listener.onFailure("Invalid credentials");
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                listener.onFailure(t.getMessage());
            }
        });
    }

    public void saveUserDetail(String key, Object value) {
        if (currentUserId == -1)
            return;
        Map<String, Object> data = new HashMap<>();
        data.put(key, value);
        apiService.updateProfile(currentUserId, data).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                android.util.Log.e("UserRepository", "saveUserDetail failed: " + t.getMessage());
            }
        });
    }

    public void saveUserDetails(Map<String, Object> details) {
        if (currentUserId == -1)
            return;
        apiService.updateProfile(currentUserId, details).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                android.util.Log.e("UserRepository", "saveUserDetails failed: " + t.getMessage());
            }
        });
    }

    public void createAlert(String type, String message, double lat, double lon) {
        if (currentUserId == -1)
            return;
        Map<String, Object> data = new HashMap<>();
        data.put("user", currentUserId);
        data.put("type", type);
        data.put("message", message);
        data.put("latitude", lat);
        data.put("longitude", lon);

        apiService.createAlert(data).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                android.util.Log.e("UserRepository", "createAlert failed: " + t.getMessage());
            }
        });
    }

    public void uploadFile(String folder, android.net.Uri fileUri, String fileName, final OnUploadListener listener) {
        // Real implementation using Retrofit and multipart
        try {
            java.io.InputStream inputStream = RetrofitClient.getContext().getContentResolver().openInputStream(fileUri);
            byte[] bytes = new byte[inputStream.available()];
            inputStream.read(bytes);

            okhttp3.RequestBody requestFile = okhttp3.RequestBody.create(
                    okhttp3.MediaType.parse(RetrofitClient.getContext().getContentResolver().getType(fileUri)),
                    bytes);

            okhttp3.MultipartBody.Part body = okhttp3.MultipartBody.Part.createFormData("file", fileName, requestFile);
            okhttp3.RequestBody name = okhttp3.RequestBody.create(okhttp3.MultipartBody.FORM, fileName);
            okhttp3.RequestBody user = okhttp3.RequestBody.create(okhttp3.MultipartBody.FORM,
                    String.valueOf(currentUserId));

            apiService.uploadDocument(body, name, user).enqueue(new retrofit2.Callback<Void>() {
                @Override
                public void onResponse(retrofit2.Call<Void> call, retrofit2.Response<Void> response) {
                    if (response.isSuccessful()) {
                        listener.onSuccess("File uploaded");
                    } else {
                        listener.onFailure("Upload failed: " + response.code());
                    }
                }

                @Override
                public void onFailure(retrofit2.Call<Void> call, Throwable t) {
                    listener.onFailure(t.getMessage());
                }
            });
        } catch (Exception e) {
            listener.onFailure(e.getMessage());
        }
    }

    public void getAlerts(final OnDataListener<java.util.List<Map<String, Object>>> listener) {
        apiService.getAlerts().enqueue(new Callback<java.util.List<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<java.util.List<Map<String, Object>>> call,
                    Response<java.util.List<Map<String, Object>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listener.onSuccess(response.body());
                } else {
                    listener.onFailure("Failed to fetch alerts");
                }
            }

            @Override
            public void onFailure(Call<java.util.List<Map<String, Object>>> call, Throwable t) {
                listener.onFailure(t.getMessage());
            }
        });
    }

    public void getProfile(final OnDataListener<Map<String, Object>> listener) {
        apiService.getProfile().enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listener.onSuccess(response.body());
                } else {
                    listener.onFailure("Failed to fetch profile");
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                listener.onFailure(t.getMessage());
            }
        });
    }

    public interface OnAuthListener {
        void onSuccess(String message);

        void onFailure(String error);
    }

    public interface OnUploadListener {
        void onSuccess(String url);

        void onFailure(String error);
    }

    public interface OnDataListener<T> {
        void onSuccess(T data);

        void onFailure(String error);
    }
}
