package com.example.emergencyapp;

import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AlertHistoryActivity extends AppCompatActivity {

    private androidx.recyclerview.widget.RecyclerView recyclerView;
    private AlertAdapter adapter;
    private java.util.List<java.util.Map<String, Object>> alertList = new java.util.ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_alert_history);

        findViewById(R.id.backBtn).setOnClickListener(v -> finish());

        recyclerView = findViewById(R.id.alertsRecyclerView);
        recyclerView.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this));
        adapter = new AlertAdapter(alertList);
        recyclerView.setAdapter(adapter);

        fetchAlerts();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void fetchAlerts() {
        new UserRepository()
                .getAlerts(new UserRepository.OnDataListener<java.util.List<java.util.Map<String, Object>>>() {
                    @Override
                    public void onSuccess(java.util.List<java.util.Map<String, Object>> data) {
                        alertList.clear();
                        alertList.addAll(data);
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onFailure(String error) {
                        android.widget.Toast.makeText(AlertHistoryActivity.this, "Error: " + error,
                                android.widget.Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
