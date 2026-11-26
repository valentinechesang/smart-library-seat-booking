package com.example.seatbooking.ui.student;

import android.graphics.Color;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.seatbooking.data.entity.NotificationItem;
import com.example.seatbooking.databinding.ItemNotificationCardBinding;

import java.util.ArrayList;
import java.util.List;

public class NotificationsAdapter extends RecyclerView.Adapter<NotificationsAdapter.NotificationViewHolder> {

    private List<NotificationItem> notificationList = new ArrayList<>();

    public void setNotifications(List<NotificationItem> notifications) {
        this.notificationList = notifications;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemNotificationCardBinding binding = ItemNotificationCardBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new NotificationViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        holder.bind(notificationList.get(position));
    }

    @Override
    public int getItemCount() {
        return notificationList != null ? notificationList.size() : 0;
    }

    static class NotificationViewHolder extends RecyclerView.ViewHolder {
        private final ItemNotificationCardBinding binding;

        public NotificationViewHolder(ItemNotificationCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(NotificationItem item) {
            binding.tvNotifTitle.setText(item.getTitle());
            binding.tvNotifMessage.setText(item.getMessage());

            String type = item.getType() != null ? item.getType().toUpperCase() : "";
            String title = item.getTitle() != null ? item.getTitle().toLowerCase() : "";

            if (type.contains("CONFIRM") || title.contains("confirm")) {
                binding.tvNotifIcon.setText("🎟️");
            } else if (type.contains("REMIND") || title.contains("remind") || title.contains("grace")) {
                binding.tvNotifIcon.setText("⏰");
            } else if (title.contains("cancel") || title.contains("expire")) {
                binding.tvNotifIcon.setText("⚠️");
            } else {
                binding.tvNotifIcon.setText("📢");
            }

            binding.viewUnreadDot.setVisibility(item.isRead() ? View.GONE : View.VISIBLE);
            if (!item.isRead()) {
                binding.cardNotif.setCardBackgroundColor(Color.parseColor("#FFFFFF"));
                binding.cardNotif.setStrokeColor(Color.parseColor("#FFC700"));
            } else {
                binding.cardNotif.setCardBackgroundColor(Color.parseColor("#FAFAFA"));
                binding.cardNotif.setStrokeColor(Color.parseColor("#E2E8F0"));
            }

            CharSequence timeAgo = DateUtils.getRelativeTimeSpanString(item.getTimestamp(), System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS);
            binding.tvNotifTime.setText(timeAgo);
        }
    }
}
