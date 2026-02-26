package com.example.emergencyapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import java.util.List;
import java.util.Map;

public class AlertAdapter extends RecyclerView.Adapter<AlertAdapter.AlertViewHolder> {

    private final List<Map<String, Object>> alerts;

    public AlertAdapter(List<Map<String, Object>> alerts) {
        this.alerts = alerts;
    }

    @NonNull
    @Override
    public AlertViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_alert, parent, false);
        return new AlertViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AlertViewHolder holder, int position) {
        Map<String, Object> alert = alerts.get(position);
        holder.tvType.setText((String) alert.get("type"));
        holder.tvMessage.setText((String) alert.get("message"));
        holder.tvTime.setText((String) alert.get("timestamp")); // We might want to format this later

        String status = (String) alert.get("status");
        holder.tvStatus.setText(status);

        // Simple status color logic
        if ("active".equalsIgnoreCase(status)) {
            holder.statusCard.setCardBackgroundColor(0xFFE8F5E9);
            holder.tvStatus.setTextColor(0xFF2E7D32);
        } else if ("resolved".equalsIgnoreCase(status)) {
            holder.statusCard.setCardBackgroundColor(0xFFE3F2FD);
            holder.tvStatus.setTextColor(0xFF1976D2);
        } else {
            holder.statusCard.setCardBackgroundColor(0xFFF5F5F5);
            holder.tvStatus.setTextColor(0xFF757575);
        }
    }

    @Override
    public int getItemCount() {
        return alerts.size();
    }

    static class AlertViewHolder extends RecyclerView.ViewHolder {
        TextView tvType, tvMessage, tvTime, tvStatus;
        MaterialCardView statusCard;

        public AlertViewHolder(@NonNull View itemView) {
            super(itemView);
            tvType = itemView.findViewById(R.id.alertType);
            tvMessage = itemView.findViewById(R.id.alertMessage);
            tvTime = itemView.findViewById(R.id.alertTime);
            tvStatus = itemView.findViewById(R.id.statusText);
            statusCard = itemView.findViewById(R.id.statusCard);
        }
    }
}
