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
import com.example.citizencomplainmanagementsystembyandroid.model.StatusHistory;

import java.util.List;

public class StatusTimelineAdapter extends RecyclerView.Adapter<StatusTimelineAdapter.ViewHolder> {
    private final Context context;
    private final List<StatusHistory> historyList;

    public StatusTimelineAdapter(Context context, List<StatusHistory> historyList) {
        this.context = context;
        this.historyList = historyList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_timeline, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StatusHistory item = historyList.get(position);

        String newStatus = item.getNewStatus() != null ? item.getNewStatus().toUpperCase().replace("_", " ") : "UPDATED";
        holder.tvTimelineStatus.setText("Status Changed: " + newStatus);

        if (item.getReason() != null && !item.getReason().isEmpty()) {
            holder.tvTimelineReason.setText(item.getReason());
            holder.tvTimelineReason.setVisibility(View.VISIBLE);
        } else {
            holder.tvTimelineReason.setVisibility(View.GONE);
        }

        String author = item.getChangedByName() != null ? item.getChangedByName() : "System";
        String date = item.getChangedAt() != null ? item.getChangedAt() : "";
        holder.tvTimelineMeta.setText("By " + author + " • " + date);

        if (position == historyList.size() - 1) {
            holder.viewLine.setVisibility(View.GONE);
        } else {
            holder.viewLine.setVisibility(View.VISIBLE);
        }

        GradientDrawable dot = new GradientDrawable();
        dot.setShape(GradientDrawable.OVAL);
        dot.setColor(Color.parseColor("#00A86B"));
        holder.viewDot.setBackground(dot);
    }

    @Override
    public int getItemCount() {
        return historyList != null ? historyList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTimelineStatus, tvTimelineReason, tvTimelineMeta;
        View viewDot, viewLine;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTimelineStatus = itemView.findViewById(R.id.tvTimelineStatus);
            tvTimelineReason = itemView.findViewById(R.id.tvTimelineReason);
            tvTimelineMeta = itemView.findViewById(R.id.tvTimelineMeta);
            viewDot = itemView.findViewById(R.id.viewIndicatorDot);
            viewLine = itemView.findViewById(R.id.viewLine);
        }
    }
}
