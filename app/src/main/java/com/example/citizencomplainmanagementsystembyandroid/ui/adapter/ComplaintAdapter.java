package com.example.citizencomplainmanagementsystembyandroid.ui.adapter;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.citizencomplainmanagementsystembyandroid.R;
import com.example.citizencomplainmanagementsystembyandroid.model.Complaint;

import java.util.List;

public class ComplaintAdapter extends RecyclerView.Adapter<ComplaintAdapter.ViewHolder> {
    public interface OnComplaintClickListener {
        void onComplaintClick(Complaint complaint);
    }

    private final Context context;
    private List<Complaint> complaints;
    private final OnComplaintClickListener listener;

    public ComplaintAdapter(Context context, List<Complaint> complaints, OnComplaintClickListener listener) {
        this.context = context;
        this.complaints = complaints;
        this.listener = listener;
    }

    public void updateList(List<Complaint> newList) {
        this.complaints = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_complaint, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Complaint item = complaints.get(position);
        holder.tvRefCode.setText(item.getReferenceCode() != null ? item.getReferenceCode() : "MTCA");
        holder.tvTitle.setText(item.getTitle());
        holder.tvCategory.setText(item.getCategoryName() != null ? item.getCategoryName() : "General Service");
        holder.tvTargetOffice.setText(item.getTargetOffice() != null ? item.getTargetOffice() : "Mizan-Tepi City Admin");
        holder.tvDate.setText(item.getSubmittedAt() != null ? item.getSubmittedAt() : "");

        String priority = item.getPriority() != null ? item.getPriority().toUpperCase() : "MEDIUM";
        holder.tvPriority.setText(priority + " PRIORITY");

        if ("HIGH".equalsIgnoreCase(priority) || "URGENT".equalsIgnoreCase(priority) || "CRITICAL".equalsIgnoreCase(priority)) {
            holder.tvPriority.setTextColor(Color.parseColor("#EF4444"));
        } else if ("MEDIUM".equalsIgnoreCase(priority)) {
            holder.tvPriority.setTextColor(Color.parseColor("#F59E0B"));
        } else {
            holder.tvPriority.setTextColor(Color.parseColor("#10B981"));
        }

        String status = item.getStatus() != null ? item.getStatus().toUpperCase() : "SUBMITTED";
        holder.tvStatus.setText("• " + status.replace("_", " "));

        int[] colors = getStatusColors(status);
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(24f);
        drawable.setColor(colors[0]); // Background Tint
        holder.tvStatus.setBackground(drawable);
        holder.tvStatus.setTextColor(colors[1]); // Text Color

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onComplaintClick(item);
        });
    }

    @Override
    public int getItemCount() {
        return complaints != null ? complaints.size() : 0;
    }

    private int[] getStatusColors(String status) {
        switch (status.toUpperCase()) {
            case "SUBMITTED":
                return new int[]{Color.parseColor("#E0F2FE"), Color.parseColor("#0369A1")};
            case "UNDER_REVIEW":
            case "UNDER REVIEW":
                return new int[]{Color.parseColor("#FEF3C7"), Color.parseColor("#B45309")};
            case "ASSIGNED":
                return new int[]{Color.parseColor("#EDE9FE"), Color.parseColor("#6D28D9")};
            case "IN_PROGRESS":
            case "IN PROGRESS":
                return new int[]{Color.parseColor("#E0F2FE"), Color.parseColor("#0284C7")};
            case "RESOLVED":
                return new int[]{Color.parseColor("#D1FAE5"), Color.parseColor("#047857")};
            case "REJECTED":
                return new int[]{Color.parseColor("#FEE2E2"), Color.parseColor("#B91C1C")};
            default:
                return new int[]{Color.parseColor("#F1F5F9"), Color.parseColor("#475569")};
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRefCode, tvStatus, tvTitle, tvCategory, tvPriority, tvTargetOffice, tvDate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRefCode = itemView.findViewById(R.id.tvRefCode);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvPriority = itemView.findViewById(R.id.tvPriority);
            tvTargetOffice = itemView.findViewById(R.id.tvTargetOffice);
            tvDate = itemView.findViewById(R.id.tvDate);
        }
    }
}
