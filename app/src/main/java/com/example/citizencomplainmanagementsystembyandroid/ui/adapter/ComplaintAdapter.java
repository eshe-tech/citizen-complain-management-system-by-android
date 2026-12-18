package com.example.citizencomplainmanagementsystembyandroid.ui.adapter;

import android.content.Context;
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
        holder.tvRefCode.setText(item.getReferenceCode() != null ? item.getReferenceCode() : "N/A");
        holder.tvTitle.setText(item.getTitle());
        holder.tvCategory.setText(item.getCategoryName() != null ? item.getCategoryName() : "General Issue");
        holder.tvTargetOffice.setText(item.getTargetOffice() != null ? item.getTargetOffice() : "City Administration");
        holder.tvDate.setText(item.getSubmittedAt() != null ? item.getSubmittedAt() : "");

        String priority = item.getPriority() != null ? item.getPriority().toUpperCase() : "MEDIUM";
        holder.tvPriority.setText(priority);

        String status = item.getStatus() != null ? item.getStatus().toUpperCase() : "SUBMITTED";
        holder.tvStatus.setText(status.replace("_", " "));

        int color = getStatusColor(status);
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(24f);
        drawable.setColor(color);
        holder.tvStatus.setBackground(drawable);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onComplaintClick(item);
        });
    }

    @Override
    public int getItemCount() {
        return complaints != null ? complaints.size() : 0;
    }

    private int getStatusColor(String status) {
        switch (status.toUpperCase()) {
            case "SUBMITTED": return context.getColor(R.color.status_submitted);
            case "UNDER_REVIEW":
            case "UNDER REVIEW": return context.getColor(R.color.status_under_review);
            case "ASSIGNED": return context.getColor(R.color.status_assigned);
            case "IN_PROGRESS":
            case "IN PROGRESS": return context.getColor(R.color.status_in_progress);
            case "RESOLVED": return context.getColor(R.color.status_resolved);
            case "REJECTED": return context.getColor(R.color.status_rejected);
            default: return context.getColor(R.color.status_unknown);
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
